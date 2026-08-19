package vn.geekup.concert_ticket_booking.booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.geekup.concert_ticket_booking.booking.entity.Booking;
import vn.geekup.concert_ticket_booking.booking.enums.BookingStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByIdempotencyKey(String idempotencyKey);

    boolean existsByIdempotencyKey(String idempotencyKey);

    List<Booking> findByUserId(Long userId);

    List<Booking> findByStatus(BookingStatus status);

    // Tìm các booking PENDING đã hết hạn, dùng cho scheduled job release vé
    @Query("SELECT b FROM Booking b WHERE b.status = 'PENDING' AND b.expiresAt <= :now")
    List<Booking> findExpiredPendingBookings(@Param("now") LocalDateTime now);

    // Bulk update trạng thái EXPIRED cho các booking PENDING đã hết hạn
    @Modifying
    @Query("UPDATE Booking b SET b.status = 'EXPIRED' WHERE b.status = 'PENDING' AND b.expiresAt <= :now")
    int expirePendingBookings(@Param("now") LocalDateTime now);
}
