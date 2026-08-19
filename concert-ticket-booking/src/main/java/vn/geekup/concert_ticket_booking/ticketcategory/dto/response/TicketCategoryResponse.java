package vn.geekup.concert_ticket_booking.ticketcategory.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TicketCategoryResponse {
    Long id;
    Long concertId;
    String concertName;
    String name;
    BigDecimal price;
    Integer totalQuantity;
    Integer availableQuantity;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
