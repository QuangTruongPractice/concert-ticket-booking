package vn.geekup.concert_ticket_booking.ticketcategory.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.Check;
import vn.geekup.concert_ticket_booking.common.entity.BaseEntity;
import vn.geekup.concert_ticket_booking.concert.entity.Concert;

import java.math.BigDecimal;

@Entity
@Table(name = "ticket_categories")
@Check(constraints = "available_quantity >= 0 AND available_quantity <= total_quantity")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TicketCategory extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "concert_id", nullable = false)
    Concert concert;

    @Column(nullable = false, length = 100)
    String name;

    @Column(nullable = false, precision = 12, scale = 2)
    BigDecimal price;

    @Column(name = "total_quantity", nullable = false)
    Integer totalQuantity;

    @Column(name = "available_quantity", nullable = false)
    Integer availableQuantity;
}
