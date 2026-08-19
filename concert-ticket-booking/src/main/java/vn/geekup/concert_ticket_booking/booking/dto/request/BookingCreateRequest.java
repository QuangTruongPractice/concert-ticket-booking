package vn.geekup.concert_ticket_booking.booking.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BookingCreateRequest {

    @NotBlank(message = "Idempotency key is required")
    @Size(max = 64, message = "Idempotency key must not exceed 64 characters")
    String idempotencyKey;

    @NotEmpty(message = "At least one booking item is required")
    @Valid
    List<BookingItemRequest> items;

    // Mã voucher (optional) — user nhập vào để áp dụng giảm giá
    String voucherCode;
}
