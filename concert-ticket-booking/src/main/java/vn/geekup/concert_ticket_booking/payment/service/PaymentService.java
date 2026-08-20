package vn.geekup.concert_ticket_booking.payment.service;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.geekup.concert_ticket_booking.booking.entity.Booking;
import vn.geekup.concert_ticket_booking.booking.enums.BookingStatus;
import vn.geekup.concert_ticket_booking.booking.repository.BookingRepository;
import vn.geekup.concert_ticket_booking.common.exception.AppException;
import vn.geekup.concert_ticket_booking.common.exception.ErrorCode;
import vn.geekup.concert_ticket_booking.payment.dto.request.CreatePaymentRequest;
import vn.geekup.concert_ticket_booking.payment.dto.request.MomoCallbackRequest;
import vn.geekup.concert_ticket_booking.payment.dto.response.PaymentResponse;
import vn.geekup.concert_ticket_booking.payment.entity.Payment;
import vn.geekup.concert_ticket_booking.payment.enums.PaymentStatus;
import vn.geekup.concert_ticket_booking.payment.repository.PaymentRepository;
import vn.geekup.concert_ticket_booking.ticketcategory.repository.TicketCategoryRepository;
import vn.geekup.concert_ticket_booking.voucher.repository.VoucherRepository;
import vn.geekup.concert_ticket_booking.voucher.repository.VoucherUsageRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import vn.geekup.concert_ticket_booking.payment.utils.HMACUtil;

import java.util.*;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PaymentService {

    final PaymentRepository paymentRepository;
    final BookingRepository bookingRepository;
    final TicketCategoryRepository ticketCategoryRepository;
    final VoucherRepository voucherRepository;
    final VoucherUsageRepository voucherUsageRepository;

    @Value("${momo.endpoint}")
    String momoEndpoint;

    @Value("${momo.partnerCode}")
    String partnerCode;

    @Value("${momo.accessKey}")
    String accessKey;

    @Value("${momo.secretKey}")
    String secretKey;

    @Value("${momo.redirectUrl}")
    String redirectUrl;

    @Value("${momo.ipnUrl}")
    String ipnUrl;

    /**
     * Bước 1: Khởi tạo giao dịch thanh toán MoMo Sandbox (State: INITIATED).
     * Sinh chữ ký HMAC SHA256 và gọi MoMo API để lấy payUrl / qrCodeUrl.
     */
    @Transactional
    public PaymentResponse createPayment(CreatePaymentRequest request) {
        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new AppException(ErrorCode.BOOKING_NOT_EXISTED));

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new AppException(ErrorCode.BOOKING_INVALID_STATUS);
        }

        String requestId = "REQ_" + System.currentTimeMillis();
        String momoOrderId = "MOMO_" + System.currentTimeMillis();
        long amount = booking.getTotalAmount().longValue();
        String orderInfo = "Thanh toan ve concert booking #" + booking.getId();
        String extraData = "";
        String requestType = "captureWallet";

        // Tạo chuỗi raw signature theo đúng thứ tự MoMo API v2 chuẩn
        String rawSignature = "accessKey=" + accessKey +
                "&amount=" + amount +
                "&extraData=" + extraData +
                "&ipnUrl=" + ipnUrl +
                "&orderId=" + momoOrderId +
                "&orderInfo=" + orderInfo +
                "&partnerCode=" + partnerCode +
                "&redirectUrl=" + redirectUrl +
                "&requestId=" + requestId +
                "&requestType=" + requestType;

        String signature = HMACUtil.calculateHMAC(rawSignature, secretKey);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("partnerCode", partnerCode);
        requestBody.put("partnerName", "ConcertBooking");
        requestBody.put("storeId", "MomoStore");
        requestBody.put("requestId", requestId);
        requestBody.put("amount", amount);
        requestBody.put("orderId", momoOrderId);
        requestBody.put("orderInfo", orderInfo);
        requestBody.put("redirectUrl", redirectUrl);
        requestBody.put("ipnUrl", ipnUrl);
        requestBody.put("lang", "vi");
        requestBody.put("extraData", extraData);
        requestBody.put("requestType", requestType);
        requestBody.put("signature", signature);

        String payUrl = null;
        String qrCodeUrl = null;
        String rawResponse = null;

        try {
            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(momoEndpoint, entity, Map.class);
            if (response.getBody() != null) {
                Map respMap = response.getBody();
                rawResponse = respMap.toString();
                if (respMap.containsKey("payUrl")) {
                    payUrl = (String) respMap.get("payUrl");
                }
                if (respMap.containsKey("qrCodeUrl")) {
                    qrCodeUrl = (String) respMap.get("qrCodeUrl");
                }
            }
        } catch (Exception e) {
            rawResponse = "MoMo API Call Exception: " + e.getMessage();
        }

        Payment payment = Payment.builder()
                .booking(booking)
                .momoOrderId(momoOrderId)
                .amount(booking.getTotalAmount())
                .status(PaymentStatus.INITIATED)
                .rawResponse(rawResponse)
                .build();

        Payment savedPayment = paymentRepository.save(payment);
        PaymentResponse responseDto = toPaymentResponse(savedPayment);
        responseDto.setPayUrl(payUrl);
        responseDto.setQrCodeUrl(qrCodeUrl);

        return responseDto;
    }

    /**
     * Bước 2: Xử lý Webhook / Callback / IPN từ MoMo.
     * State Machine:
     * - INITIATED → SUCCESS: tự động chuyển Booking sang CONFIRMED, lưu momoTransactionId.
     * - INITIATED → FAILED: chuyển Booking sang CANCELLED, tự động hoàn trả vé & voucher.
     * - Tránh duplicate IPN nếu đã SUCCESS/FAILED trước đó.
     */
    @Transactional
    public PaymentResponse handleMomoCallback(MomoCallbackRequest request) {
        String orderId = request.getEffectiveOrderId();
        Payment payment = paymentRepository.findByMomoOrderId(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.PAYMENT_NOT_EXISTED));

        // Idempotency IPN check: Nếu đã ở trạng thái cuối (SUCCESS / FAILED), trả về ngay
        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            return toPaymentResponse(payment);
        }

        payment.setRawResponse(request.getRawResponse() != null ? request.getRawResponse() : request.getMessage());

        if (request.getResultCode() == 0) {
            // Thanh toán THÀNH CÔNG (SUCCESS)
            payment.setMomoTransactionId(request.getEffectiveTransactionId());
            payment.setStatus(PaymentStatus.SUCCESS);

            // Chuyển Booking sang CONFIRMED
            Booking booking = payment.getBooking();
            if (booking.getStatus() == BookingStatus.PENDING) {
                booking.setStatus(BookingStatus.CONFIRMED);
                bookingRepository.save(booking);
            }
        } else {
            // Thanh toán THẤT BẠI (FAILED)
            payment.setStatus(PaymentStatus.FAILED);

            // Chuyển Booking sang CANCELLED & Hoàn trả vé + Voucher
            Booking booking = payment.getBooking();
            if (booking.getStatus() == BookingStatus.PENDING) {
                booking.setStatus(BookingStatus.CANCELLED);
                bookingRepository.save(booking);

                // Hoàn vé
                booking.getItems().forEach(item ->
                        ticketCategoryRepository.restoreAvailableQuantity(
                                item.getTicketCategory().getId(), item.getQuantity())
                );

                // Hoàn voucher
                if (booking.getVoucher() != null) {
                    voucherUsageRepository.deleteByBookingId(booking.getId());
                    voucherRepository.restoreRemainingQuantity(booking.getVoucher().getId(), 1);
                }
            }
        }

        return toPaymentResponse(paymentRepository.save(payment));
    }

    /**
     * Tự động quét các giao dịch INITIATED thuộc Booking đã quá hạn (expiresAt <= now).
     * Chuyển trạng thái Payment sang FAILED và lưu log rawResponse.
     */
    @Transactional
    public int processExpiredPayments() {
        List<Payment> initiatedPayments = paymentRepository.findByStatus(PaymentStatus.INITIATED);
        int expiredCount = 0;
        LocalDateTime now = LocalDateTime.now();

        for (Payment payment : initiatedPayments) {
            Booking booking = payment.getBooking();
            if (booking.getExpiresAt() != null && booking.getExpiresAt().isBefore(now)) {
                payment.setStatus(PaymentStatus.FAILED);
                payment.setRawResponse("Expired by Scheduled Job: Exceeded 100 minutes payment time limit.");
                paymentRepository.save(payment);
                expiredCount++;
            }
        }

        return expiredCount;
    }

    public PaymentResponse getPaymentById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PAYMENT_NOT_EXISTED));
        return toPaymentResponse(payment);
    }

    public List<PaymentResponse> getPaymentsByBookingId(Long bookingId) {
        return paymentRepository.findByBookingId(bookingId).stream()
                .map(this::toPaymentResponse)
                .toList();
    }

    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAll().stream()
                .map(this::toPaymentResponse)
                .toList();
    }

    private PaymentResponse toPaymentResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .bookingId(payment.getBooking().getId())
                .momoOrderId(payment.getMomoOrderId())
                .momoTransactionId(payment.getMomoTransactionId())
                .amount(payment.getAmount())
                .status(payment.getStatus())
                .rawResponse(payment.getRawResponse())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }
}
