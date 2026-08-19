package vn.geekup.concert_ticket_booking.booking.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;
import vn.geekup.concert_ticket_booking.booking.enums.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BookingResponse {
    Long id;
    Long userId;
    String userEmail;
    BookingStatus status;
    String idempotencyKey;
    BigDecimal totalAmount;
    BigDecimal discountAmount;
    String voucherCode;
    LocalDateTime expiresAt;
    List<BookingItemResponse> items;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
