package vn.geekup.concert_ticket_booking.voucher.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;
import vn.geekup.concert_ticket_booking.voucher.enums.VoucherStatus;
import vn.geekup.concert_ticket_booking.voucher.enums.VoucherType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class VoucherResponse {
    Long id;
    String code;
    VoucherType type;
    BigDecimal value;
    BigDecimal maxDiscountValue;
    BigDecimal minOrderValue;
    Integer totalQuantity;
    Integer remainingQuantity;
    Integer usageLimitPerUser;
    LocalDateTime validFrom;
    LocalDateTime validTo;
    VoucherStatus status;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
