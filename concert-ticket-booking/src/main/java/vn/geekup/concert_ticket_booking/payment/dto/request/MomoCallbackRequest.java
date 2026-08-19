package vn.geekup.concert_ticket_booking.payment.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MomoCallbackRequest {

    @NotBlank(message = "momoOrderId is required")
    String momoOrderId;

    String momoTransactionId;

    int resultCode; // 0: Success, others: Failed

    String message;

    String rawResponse;
}
