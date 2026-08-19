package vn.geekup.concert_ticket_booking.concert.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.geekup.concert_ticket_booking.concert.entity.Concert;
import vn.geekup.concert_ticket_booking.concert.enums.ConcertStatus;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConcertRepository extends JpaRepository<Concert, Long> {
    List<Concert> findByStatus(ConcertStatus status);
    Optional<Concert> findByIdAndStatus(Long id, ConcertStatus status);
}
