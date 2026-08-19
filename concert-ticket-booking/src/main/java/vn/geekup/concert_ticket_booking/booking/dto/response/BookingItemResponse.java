package vn.geekup.concert_ticket_booking.booking.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BookingItemResponse {
    Long id;
    Long ticketCategoryId;
    String ticketCategoryName;
    String concertName;
    Integer quantity;
    BigDecimal unitPrice;
    BigDecimal subtotal; // unitPrice * quantity
}
