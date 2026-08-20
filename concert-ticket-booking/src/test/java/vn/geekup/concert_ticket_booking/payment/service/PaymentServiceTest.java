package vn.geekup.concert_ticket_booking.payment.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import vn.geekup.concert_ticket_booking.booking.entity.Booking;
import vn.geekup.concert_ticket_booking.booking.enums.BookingStatus;
import vn.geekup.concert_ticket_booking.booking.repository.BookingRepository;
import vn.geekup.concert_ticket_booking.common.exception.AppException;
import vn.geekup.concert_ticket_booking.common.exception.ErrorCode;
import vn.geekup.concert_ticket_booking.payment.dto.request.MomoCallbackRequest;
import vn.geekup.concert_ticket_booking.payment.dto.response.PaymentResponse;
import vn.geekup.concert_ticket_booking.payment.entity.Payment;
import vn.geekup.concert_ticket_booking.payment.enums.PaymentStatus;
import vn.geekup.concert_ticket_booking.payment.repository.PaymentRepository;
import vn.geekup.concert_ticket_booking.ticketcategory.repository.TicketCategoryRepository;
import vn.geekup.concert_ticket_booking.voucher.repository.VoucherRepository;
import vn.geekup.concert_ticket_booking.voucher.repository.VoucherUsageRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    PaymentRepository paymentRepository;

    @Mock
    BookingRepository bookingRepository;

    @Mock
    TicketCategoryRepository ticketCategoryRepository;

    @Mock
    VoucherRepository voucherRepository;

    @Mock
    VoucherUsageRepository voucherUsageRepository;

    @InjectMocks
    PaymentService paymentService;

    Booking mockBooking;
    Payment mockPayment;

    @BeforeEach
    void setUp() {
        mockBooking = Booking.builder()
                .id(100L)
                .status(BookingStatus.PENDING)
                .totalAmount(BigDecimal.valueOf(300000))
                .items(new ArrayList<>())
                .build();

        mockPayment = Payment.builder()
                .id(1L)
                .booking(mockBooking)
                .momoOrderId("MOMO_123456")
                .amount(BigDecimal.valueOf(300000))
                .status(PaymentStatus.INITIATED)
                .build();
    }

    @Test
    void handleMomoCallback_Success_ConfirmsBooking() {
        MomoCallbackRequest callbackRequest = MomoCallbackRequest.builder()
                .orderId("MOMO_123456")
                .transId(99999L)
                .resultCode(0)
                .message("Successful.")
                .build();

        when(paymentRepository.findByMomoOrderId("MOMO_123456")).thenReturn(Optional.of(mockPayment));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PaymentResponse response = paymentService.handleMomoCallback(callbackRequest);

        assertNotNull(response);
        assertEquals(PaymentStatus.SUCCESS, response.getStatus());
        assertEquals(BookingStatus.CONFIRMED, mockBooking.getStatus());
        verify(bookingRepository, times(1)).save(mockBooking);
    }

    @Test
    void handleMomoCallback_Failed_CancelsBooking() {
        MomoCallbackRequest callbackRequest = MomoCallbackRequest.builder()
                .orderId("MOMO_123456")
                .resultCode(1006) // User cancelled transaction
                .message("User denied payment.")
                .build();

        when(paymentRepository.findByMomoOrderId("MOMO_123456")).thenReturn(Optional.of(mockPayment));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PaymentResponse response = paymentService.handleMomoCallback(callbackRequest);

        assertNotNull(response);
        assertEquals(PaymentStatus.FAILED, response.getStatus());
        assertEquals(BookingStatus.CANCELLED, mockBooking.getStatus());
        verify(bookingRepository, times(1)).save(mockBooking);
    }

    @Test
    void handleMomoCallback_AlreadySuccess_IdempotentResponse() {
        mockPayment.setStatus(PaymentStatus.SUCCESS);
        MomoCallbackRequest callbackRequest = MomoCallbackRequest.builder()
                .orderId("MOMO_123456")
                .resultCode(0)
                .build();

        when(paymentRepository.findByMomoOrderId("MOMO_123456")).thenReturn(Optional.of(mockPayment));

        PaymentResponse response = paymentService.handleMomoCallback(callbackRequest);

        assertEquals(PaymentStatus.SUCCESS, response.getStatus());
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void handleMomoCallback_PaymentNotFound_ThrowsException() {
        MomoCallbackRequest callbackRequest = MomoCallbackRequest.builder()
                .orderId("MOMO_NOT_EXIST")
                .resultCode(0)
                .build();

        when(paymentRepository.findByMomoOrderId("MOMO_NOT_EXIST")).thenReturn(Optional.empty());

        AppException exception = assertThrows(AppException.class,
                () -> paymentService.handleMomoCallback(callbackRequest));
        assertEquals(ErrorCode.PAYMENT_NOT_EXISTED, exception.getErrorCode());
    }

    // ==================== processExpiredPayments ====================

    @Test
    void processExpiredPayments_ExpiresInitiatedPayments() {
        mockBooking.setExpiresAt(LocalDateTime.now().minusMinutes(5));

        when(paymentRepository.findByStatus(PaymentStatus.INITIATED))
                .thenReturn(List.of(mockPayment));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        int count = paymentService.processExpiredPayments();

        assertEquals(1, count);
        assertEquals(PaymentStatus.FAILED, mockPayment.getStatus());
        assertTrue(mockPayment.getRawResponse().contains("Expired by Scheduled Job"));
    }

    @Test
    void processExpiredPayments_NotExpiredYet_SkipsPayment() {
        mockBooking.setExpiresAt(LocalDateTime.now().plusMinutes(50));

        when(paymentRepository.findByStatus(PaymentStatus.INITIATED))
                .thenReturn(List.of(mockPayment));

        int count = paymentService.processExpiredPayments();

        assertEquals(0, count);
        assertEquals(PaymentStatus.INITIATED, mockPayment.getStatus());
        verify(paymentRepository, never()).save(any());
    }

    // ==================== getPaymentById ====================

    @Test
    void getPaymentById_Success() {
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(mockPayment));

        PaymentResponse response = paymentService.getPaymentById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("MOMO_123456", response.getMomoOrderId());
    }

    @Test
    void getPaymentById_NotFound_ThrowsException() {
        when(paymentRepository.findById(999L)).thenReturn(Optional.empty());

        AppException exception = assertThrows(AppException.class,
                () -> paymentService.getPaymentById(999L));
        assertEquals(ErrorCode.PAYMENT_NOT_EXISTED, exception.getErrorCode());
    }
}
