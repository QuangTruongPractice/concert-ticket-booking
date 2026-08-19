package vn.geekup.concert_ticket_booking.ticketcategory.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.geekup.concert_ticket_booking.ticketcategory.entity.TicketCategory;
import vn.geekup.concert_ticket_booking.concert.enums.ConcertStatus;

import java.util.List;

@Repository
public interface TicketCategoryRepository extends JpaRepository<TicketCategory, Long> {

    List<TicketCategory> findByConcertId(Long concertId);

    // Conditional UPDATE để chống oversell tuyệt đối & chỉ cho phép đặt vé của Concert đã PUBLISHED
    @Modifying
    @Query("UPDATE TicketCategory tc " +
           "SET tc.availableQuantity = tc.availableQuantity - :qty " +
           "WHERE tc.id = :id AND tc.availableQuantity >= :qty AND tc.concert.status = 'PUBLISHED'")
    int deductAvailableQuantity(@Param("id") Long id, @Param("qty") int qty);

    // Hỗ trợ hoàn lại số lượng vé khi hủy booking / hết hạn thanh toán
    @Modifying
    @Query("UPDATE TicketCategory tc " +
           "SET tc.availableQuantity = tc.availableQuantity + :qty " +
           "WHERE tc.id = :id AND (tc.availableQuantity + :qty) <= tc.totalQuantity")
    int restoreAvailableQuantity(@Param("id") Long id, @Param("qty") int qty);
}
