package vn.geekup.concert_ticket_booking.voucher.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.geekup.concert_ticket_booking.voucher.entity.Voucher;
import vn.geekup.concert_ticket_booking.voucher.enums.VoucherStatus;

import java.util.Optional;

@Repository
public interface VoucherRepository extends JpaRepository<Voucher, Long> {

    Optional<Voucher> findByCode(String code);

    boolean existsByCode(String code);

    // Conditional UPDATE để chống oversell voucher — giống pattern ticket_category
    @Modifying
    @Query("UPDATE Voucher v " +
           "SET v.remainingQuantity = v.remainingQuantity - :qty " +
           "WHERE v.id = :id AND v.remainingQuantity >= :qty AND v.status = 'ACTIVE'")
    int deductRemainingQuantity(@Param("id") Long id, @Param("qty") int qty);

    // Hoàn trả lại lượt dùng khi hủy booking
    @Modifying
    @Query("UPDATE Voucher v " +
           "SET v.remainingQuantity = v.remainingQuantity + :qty " +
           "WHERE v.id = :id AND (v.remainingQuantity + :qty) <= v.totalQuantity")
    int restoreRemainingQuantity(@Param("id") Long id, @Param("qty") int qty);
}
