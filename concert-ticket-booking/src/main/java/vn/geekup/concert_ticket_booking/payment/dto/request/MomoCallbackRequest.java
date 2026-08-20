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

    String orderId;
    String momoOrderId;

    Long transId;
    String momoTransactionId;

    int resultCode; // 0: Thành công, khác 0: Thất bại

    String message;

    String rawResponse;

    public String getEffectiveOrderId() {
        if (orderId != null && !orderId.isBlank()) {
            return orderId;
        }
        return momoOrderId;
    }

    public String getEffectiveTransactionId() {
        if (transId != null) {
            return String.valueOf(transId);
        }
        if (momoTransactionId != null && !momoTransactionId.isBlank()) {
            return momoTransactionId;
        }
        return null;
    }
}
