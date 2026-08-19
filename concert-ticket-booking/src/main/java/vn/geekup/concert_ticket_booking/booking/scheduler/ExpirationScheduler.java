package vn.geekup.concert_ticket_booking.booking.scheduler;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.geekup.concert_ticket_booking.booking.service.BookingService;
import vn.geekup.concert_ticket_booking.payment.service.PaymentService;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ExpirationScheduler {

    BookingService bookingService;
    PaymentService paymentService;

    /**
     * Tự động quét các Booking/Payment hết hạn mỗi 30 giây.
     * 1. Chuyển trạng thái Payment từ INITIATED -> FAILED nếu quá 5 phút chưa thanh toán.
     * 2. Chuyển trạng thái Booking từ PENDING -> EXPIRED.
     * 3. Tự động hoàn trả vé về ticket_category.available_quantity.
     * 4. Tự động xóa lịch sử voucher_usage và hoàn trả voucher.remaining_quantity.
     */
    @Scheduled(fixedRate = 30000)
    public void cleanupExpiredBookingsAndPayments() {
        try {
            int expiredPayments = paymentService.processExpiredPayments();
            int expiredBookings = bookingService.processExpiredBookings();

            if (expiredPayments > 0 || expiredBookings > 0) {
                log.info("[Scheduler] Successfully processed {} expired payments and {} expired bookings.",
                        expiredPayments, expiredBookings);
            }
        } catch (Exception e) {
            log.error("[Scheduler] Error processing expired bookings and payments: {}", e.getMessage(), e);
        }
    }
}
