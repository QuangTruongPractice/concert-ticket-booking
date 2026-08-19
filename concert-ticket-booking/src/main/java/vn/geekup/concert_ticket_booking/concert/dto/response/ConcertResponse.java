package vn.geekup.concert_ticket_booking.concert.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;
import vn.geekup.concert_ticket_booking.concert.enums.ConcertStatus;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConcertResponse {
    Long id;
    String name;
    String venue;
    String description;
    LocalDateTime eventDate;
    ConcertStatus status;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
