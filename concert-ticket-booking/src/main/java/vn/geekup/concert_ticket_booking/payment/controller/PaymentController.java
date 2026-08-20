package vn.geekup.concert_ticket_booking.payment.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import vn.geekup.concert_ticket_booking.common.dto.response.ApiResponse;
import vn.geekup.concert_ticket_booking.payment.dto.request.CreatePaymentRequest;
import vn.geekup.concert_ticket_booking.payment.dto.request.MomoCallbackRequest;
import vn.geekup.concert_ticket_booking.payment.dto.response.PaymentResponse;
import vn.geekup.concert_ticket_booking.payment.service.PaymentService;

import java.util.List;

@Tag(name = "Payment Controller", description = "Các API khởi tạo và xử lý Thanh toán MoMo Sandbox")
@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaymentController {

    PaymentService paymentService;

    // Customer API: Khởi tạo thanh toán MoMo cho 1 booking
    @Operation(summary = "Khởi tạo thanh toán MoMo Sandbox", description = "Tạo đơn thanh toán MoMo, sinh chữ ký HMAC SHA256 và lấy payUrl / qrCodeUrl để quét mã.")
    @PostMapping("/initiate")
    public ApiResponse<PaymentResponse> createPayment(@RequestBody @Valid CreatePaymentRequest request) {
        return ApiResponse.success(paymentService.createPayment(request));
    }

    // Public Webhook / Callback API: MoMo gọi về (IPN)
    @Operation(summary = "IPN Webhook Callback từ MoMo", description = "Endpoint công khai để MoMo Server callback về sau khi người dùng quét mã thanh toán.")
    @PostMapping("/momo/callback")
    public ApiResponse<PaymentResponse> handleMomoCallback(@RequestBody @Valid MomoCallbackRequest request) {
        return ApiResponse.success(paymentService.handleMomoCallback(request));
    }

    // Customer / OPS API: Xem lịch sử thanh toán của booking
    @GetMapping("/booking/{bookingId}")
    public ApiResponse<List<PaymentResponse>> getPaymentsByBookingId(@PathVariable Long bookingId) {
        return ApiResponse.success(paymentService.getPaymentsByBookingId(bookingId));
    }

    // OPS API: Xem tất cả thanh toán
    @GetMapping
    @PreAuthorize("hasRole('OPS')")
    public ApiResponse<List<PaymentResponse>> getAllPayments() {
        return ApiResponse.success(paymentService.getAllPayments());
    }
}
