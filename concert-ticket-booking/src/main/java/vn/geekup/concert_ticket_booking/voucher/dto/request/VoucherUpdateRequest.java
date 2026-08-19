package vn.geekup.concert_ticket_booking.voucher.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.format.annotation.DateTimeFormat;
import vn.geekup.concert_ticket_booking.voucher.enums.VoucherStatus;
import vn.geekup.concert_ticket_booking.voucher.enums.VoucherType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class VoucherUpdateRequest {

    @NotBlank(message = "Voucher code is required")
    @Size(max = 50, message = "Voucher code must not exceed 50 characters")
    String code;

    @NotNull(message = "Voucher type is required")
    VoucherType type;

    @NotNull(message = "Value is required")
    @DecimalMin(value = "0.01", message = "Value must be greater than 0")
    BigDecimal value;

    @DecimalMin(value = "0.0", inclusive = true, message = "Max discount value must be >= 0")
    BigDecimal maxDiscountValue;

    @DecimalMin(value = "0.0", inclusive = true, message = "Min order value must be >= 0")
    BigDecimal minOrderValue;

    @NotNull(message = "Total quantity is required")
    @Min(value = 1, message = "Total quantity must be at least 1")
    Integer totalQuantity;

    @Min(value = 1, message = "Usage limit per user must be at least 1")
    Integer usageLimitPerUser;

    @NotNull(message = "Valid from date is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    LocalDateTime validFrom;

    @NotNull(message = "Valid to date is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    LocalDateTime validTo;

    @NotNull(message = "Status is required")
    VoucherStatus status;
}
