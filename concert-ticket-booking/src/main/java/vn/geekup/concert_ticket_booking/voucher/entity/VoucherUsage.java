package vn.geekup.concert_ticket_booking.voucher.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import vn.geekup.concert_ticket_booking.booking.entity.Booking;
import vn.geekup.concert_ticket_booking.common.entity.BaseEntity;
import vn.geekup.concert_ticket_booking.user.entity.User;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "voucher_usages",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_voucher_user", columnNames = {"voucher_id", "user_id"})
    }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class VoucherUsage extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "voucher_id", nullable = false)
    Voucher voucher;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    Booking booking;

    @Column(name = "used_at", nullable = false)
    LocalDateTime usedAt;

    @PrePersist
    @Override
    protected void onCreate() {
        super.onCreate();
        if (usedAt == null) {
            usedAt = LocalDateTime.now();
        }
    }
}
