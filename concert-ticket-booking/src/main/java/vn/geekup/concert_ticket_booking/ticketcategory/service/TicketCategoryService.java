package vn.geekup.concert_ticket_booking.ticketcategory.service;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.geekup.concert_ticket_booking.common.exception.AppException;
import vn.geekup.concert_ticket_booking.common.exception.ErrorCode;
import vn.geekup.concert_ticket_booking.concert.entity.Concert;
import vn.geekup.concert_ticket_booking.concert.repository.ConcertRepository;
import vn.geekup.concert_ticket_booking.ticketcategory.dto.request.TicketCategoryCreateRequest;
import vn.geekup.concert_ticket_booking.ticketcategory.dto.response.TicketCategoryResponse;
import vn.geekup.concert_ticket_booking.ticketcategory.entity.TicketCategory;
import vn.geekup.concert_ticket_booking.ticketcategory.repository.TicketCategoryRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TicketCategoryService {

    TicketCategoryRepository ticketCategoryRepository;
    ConcertRepository concertRepository;

    @Transactional
    public TicketCategoryResponse createTicketCategory(TicketCategoryCreateRequest request) {
        Concert concert = concertRepository.findById(request.getConcertId())
                .orElseThrow(() -> new AppException(ErrorCode.CONCERT_NOT_EXISTED));

        TicketCategory category = TicketCategory.builder()
                .concert(concert)
                .name(request.getName())
                .price(request.getPrice())
                .totalQuantity(request.getTotalQuantity())
                .availableQuantity(request.getTotalQuantity()) // Ban đầu vé còn lại = tổng phát hành
                .build();

        return toTicketCategoryResponse(ticketCategoryRepository.save(category));
    }

    public List<TicketCategoryResponse> getCategoriesByConcertId(Long concertId) {
        return ticketCategoryRepository.findByConcertId(concertId).stream()
                .map(this::toTicketCategoryResponse)
                .toList();
    }

    public TicketCategoryResponse getCategoryById(Long id) {
        TicketCategory category = ticketCategoryRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.TICKET_CATEGORY_NOT_EXISTED));
        return toTicketCategoryResponse(category);
    }

    // Phương thức atomic deduct số lượng vé dùng cho Booking / Flash Sale
    @Transactional
    public void deductQuantity(Long categoryId, int quantity) {
        TicketCategory category = ticketCategoryRepository.findById(categoryId)
                .orElseThrow(() -> new AppException(ErrorCode.TICKET_CATEGORY_NOT_EXISTED));

        if (category.getConcert().getStatus() != vn.geekup.concert_ticket_booking.concert.enums.ConcertStatus.PUBLISHED) {
            throw new AppException(ErrorCode.CONCERT_NOT_PUBLISHED);
        }

        int rowsUpdated = ticketCategoryRepository.deductAvailableQuantity(categoryId, quantity);
        if (rowsUpdated == 0) {
            throw new AppException(ErrorCode.OUT_OF_STOCK);
        }
    }

    // Phương thức atomic hoàn trả lại số lượng vé
    @Transactional
    public void restoreQuantity(Long categoryId, int quantity) {
        ticketCategoryRepository.restoreAvailableQuantity(categoryId, quantity);
    }

    private TicketCategoryResponse toTicketCategoryResponse(TicketCategory category) {
        return TicketCategoryResponse.builder()
                .id(category.getId())
                .concertId(category.getConcert().getId())
                .concertName(category.getConcert().getName())
                .name(category.getName())
                .price(category.getPrice())
                .totalQuantity(category.getTotalQuantity())
                .availableQuantity(category.getAvailableQuantity())
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .build();
    }
}
