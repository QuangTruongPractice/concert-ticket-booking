package vn.geekup.concert_ticket_booking.ticketcategory.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import vn.geekup.concert_ticket_booking.common.exception.AppException;
import vn.geekup.concert_ticket_booking.common.exception.ErrorCode;
import vn.geekup.concert_ticket_booking.concert.entity.Concert;
import vn.geekup.concert_ticket_booking.concert.enums.ConcertStatus;
import vn.geekup.concert_ticket_booking.concert.repository.ConcertRepository;
import vn.geekup.concert_ticket_booking.ticketcategory.dto.request.TicketCategoryCreateRequest;
import vn.geekup.concert_ticket_booking.ticketcategory.dto.response.TicketCategoryResponse;
import vn.geekup.concert_ticket_booking.ticketcategory.entity.TicketCategory;
import vn.geekup.concert_ticket_booking.ticketcategory.repository.TicketCategoryRepository;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketCategoryServiceTest {

    @Mock
    TicketCategoryRepository ticketCategoryRepository;

    @Mock
    ConcertRepository concertRepository;

    @InjectMocks
    TicketCategoryService ticketCategoryService;

    Concert mockConcert;
    TicketCategory mockCategory;

    @BeforeEach
    void setUp() {
        mockConcert = Concert.builder()
                .id(1L)
                .name("Anh Trai Vượt Ngàn Chông Gai")
                .status(ConcertStatus.PUBLISHED)
                .build();

        mockCategory = TicketCategory.builder()
                .id(10L)
                .concert(mockConcert)
                .name("VIP")
                .price(BigDecimal.valueOf(1500000))
                .totalQuantity(100)
                .availableQuantity(100)
                .build();
    }

    @Test
    void createTicketCategory_Success() {
        TicketCategoryCreateRequest request = TicketCategoryCreateRequest.builder()
                .concertId(1L)
                .name("VIP")
                .price(BigDecimal.valueOf(1500000))
                .totalQuantity(100)
                .build();

        when(concertRepository.findById(1L)).thenReturn(Optional.of(mockConcert));
        when(ticketCategoryRepository.save(any(TicketCategory.class))).thenReturn(mockCategory);

        TicketCategoryResponse response = ticketCategoryService.createTicketCategory(request);

        assertNotNull(response);
        assertEquals("VIP", response.getName());
        assertEquals(100, response.getAvailableQuantity());
    }

    @Test
    void deductQuantity_Success() {
        when(ticketCategoryRepository.findById(10L)).thenReturn(Optional.of(mockCategory));
        when(ticketCategoryRepository.deductAvailableQuantity(10L, 2)).thenReturn(1);

        assertDoesNotThrow(() -> ticketCategoryService.deductQuantity(10L, 2));
        verify(ticketCategoryRepository, times(1)).deductAvailableQuantity(10L, 2);
    }

    @Test
    void deductQuantity_ConcertNotPublished_ThrowsException() {
        mockConcert.setStatus(ConcertStatus.DRAFT);
        when(ticketCategoryRepository.findById(10L)).thenReturn(Optional.of(mockCategory));

        AppException exception = assertThrows(AppException.class,
                () -> ticketCategoryService.deductQuantity(10L, 2));
        assertEquals(ErrorCode.CONCERT_NOT_PUBLISHED, exception.getErrorCode());
    }

    @Test
    void deductQuantity_OutOfStock_ThrowsException() {
        when(ticketCategoryRepository.findById(10L)).thenReturn(Optional.of(mockCategory));
        when(ticketCategoryRepository.deductAvailableQuantity(10L, 2)).thenReturn(0);

        AppException exception = assertThrows(AppException.class,
                () -> ticketCategoryService.deductQuantity(10L, 2));
        assertEquals(ErrorCode.OUT_OF_STOCK, exception.getErrorCode());
    }
}
