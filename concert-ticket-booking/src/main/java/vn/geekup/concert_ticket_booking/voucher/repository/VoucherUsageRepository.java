package vn.geekup.concert_ticket_booking.voucher.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.geekup.concert_ticket_booking.voucher.entity.VoucherUsage;

import java.util.Optional;

@Repository
public interface VoucherUsageRepository extends JpaRepository<VoucherUsage, Long> {

    boolean existsByVoucherIdAndUserId(Long voucherId, Long userId);

    Optional<VoucherUsage> findByBookingId(Long bookingId);

    void deleteByBookingId(Long bookingId);
}
