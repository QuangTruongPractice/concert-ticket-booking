package vn.geekup.concert_ticket_booking.payment.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import vn.geekup.concert_ticket_booking.booking.entity.Booking;
import vn.geekup.concert_ticket_booking.common.entity.BaseEntity;
import vn.geekup.concert_ticket_booking.payment.enums.PaymentStatus;

import java.math.BigDecimal;

@Entity
@Table(
    name = "payments",
    indexes = {
        @Index(name = "idx_momo_order_id", columnList = "momo_order_id"),
        @Index(name = "idx_momo_transaction_id", columnList = "momo_transaction_id", unique = true)
    }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Payment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    Booking booking;

    @Column(name = "momo_order_id", nullable = false, length = 100)
    String momoOrderId;

    @Column(name = "momo_transaction_id", unique = true, length = 100)
    String momoTransactionId;

    @Column(nullable = false, precision = 12, scale = 2)
    BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    PaymentStatus status = PaymentStatus.INITIATED;

    @Column(name = "raw_response", columnDefinition = "TEXT")
    String rawResponse;
}
