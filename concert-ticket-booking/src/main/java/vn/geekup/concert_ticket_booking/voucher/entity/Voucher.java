package vn.geekup.concert_ticket_booking.voucher.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.Check;
import vn.geekup.concert_ticket_booking.common.entity.BaseEntity;
import vn.geekup.concert_ticket_booking.voucher.enums.VoucherStatus;
import vn.geekup.concert_ticket_booking.voucher.enums.VoucherType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "vouchers")
@Check(constraints = "remaining_quantity >= 0 AND remaining_quantity <= total_quantity")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Voucher extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false, unique = true, length = 50)
    String code;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    VoucherType type;

    @Column(name = "`value`", nullable = false, precision = 12, scale = 2)
    BigDecimal value;

    @Column(name = "max_discount_value", precision = 12, scale = 2)
    BigDecimal maxDiscountValue;

    @Column(name = "min_order_value", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    BigDecimal minOrderValue = BigDecimal.ZERO;

    @Column(name = "total_quantity", nullable = false)
    Integer totalQuantity;

    @Column(name = "remaining_quantity", nullable = false)
    Integer remainingQuantity;

    @Column(name = "usage_limit_per_user", nullable = false)
    @Builder.Default
    Integer usageLimitPerUser = 1;

    @Column(name = "valid_from", nullable = false)
    LocalDateTime validFrom;

    @Column(name = "valid_to", nullable = false)
    LocalDateTime validTo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    @Builder.Default
    VoucherStatus status = VoucherStatus.ACTIVE;
}
