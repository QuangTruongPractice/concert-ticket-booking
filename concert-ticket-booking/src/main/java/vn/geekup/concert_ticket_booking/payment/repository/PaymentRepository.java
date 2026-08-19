package vn.geekup.concert_ticket_booking.payment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.geekup.concert_ticket_booking.payment.entity.Payment;
import vn.geekup.concert_ticket_booking.payment.enums.PaymentStatus;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByMomoOrderId(String momoOrderId);

    Optional<Payment> findByMomoTransactionId(String momoTransactionId);

    List<Payment> findByBookingId(Long bookingId);

    List<Payment> findByStatus(PaymentStatus status);
}
