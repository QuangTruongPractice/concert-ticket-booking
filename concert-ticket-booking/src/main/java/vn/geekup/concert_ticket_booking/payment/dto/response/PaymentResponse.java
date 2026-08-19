package vn.geekup.concert_ticket_booking.payment.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;
import vn.geekup.concert_ticket_booking.payment.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PaymentResponse {
    Long id;
    Long bookingId;
    String momoOrderId;
    String momoTransactionId;
    BigDecimal amount;
    PaymentStatus status;
    String payUrl;
    String qrCodeUrl;
    String rawResponse;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
