package vn.geekup.concert_ticket_booking.user.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;
import vn.geekup.concert_ticket_booking.user.enums.Role;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserResponse {
    Long id;
    String email;
    String fullName;
    Role role;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
