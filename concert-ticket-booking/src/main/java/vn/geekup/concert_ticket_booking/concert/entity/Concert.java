package vn.geekup.concert_ticket_booking.concert.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import vn.geekup.concert_ticket_booking.common.entity.BaseEntity;
import vn.geekup.concert_ticket_booking.concert.enums.ConcertStatus;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "concerts",
    indexes = {
        @Index(name = "idx_status_event_date", columnList = "status, event_date")
    }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Concert extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false)
    String name;

    @Column(nullable = false)
    String venue;

    @Column(columnDefinition = "TEXT")
    String description;

    @Column(name = "event_date", nullable = false)
    LocalDateTime eventDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    ConcertStatus status = ConcertStatus.DRAFT;
}
