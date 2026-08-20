package vn.geekup.concert_ticket_booking.concert.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import vn.geekup.concert_ticket_booking.common.exception.AppException;
import vn.geekup.concert_ticket_booking.concert.dto.request.ConcertCreateRequest;
import vn.geekup.concert_ticket_booking.concert.dto.request.ConcertUpdateRequest;
import vn.geekup.concert_ticket_booking.concert.dto.response.ConcertResponse;
import vn.geekup.concert_ticket_booking.concert.entity.Concert;
import vn.geekup.concert_ticket_booking.concert.enums.ConcertStatus;
import vn.geekup.concert_ticket_booking.concert.repository.ConcertRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConcertServiceTest {

    @Mock
    ConcertRepository concertRepository;

    @InjectMocks
    ConcertService concertService;

    Concert mockConcert;
    LocalDateTime now;

    @BeforeEach
    void setUp() {
        now = LocalDateTime.now().plusDays(10);
        mockConcert = Concert.builder()
                .id(1L)
                .name("Anh Trai Vượt Ngàn Chông Gai")
                .venue("Sân vận động Mỹ Đình")
                .description("Liveshow hoành tráng")
                .eventDate(now)
                .status(ConcertStatus.DRAFT)
                .build();
    }

    @Test
    void createConcert_Success() {
        ConcertCreateRequest request = ConcertCreateRequest.builder()
                .name("Anh Trai Vượt Ngàn Chông Gai")
                .venue("Sân vận động Mỹ Đình")
                .description("Liveshow hoành tráng")
                .eventDate(now)
                .build();

        when(concertRepository.save(any(Concert.class))).thenReturn(mockConcert);

        ConcertResponse response = concertService.createConcert(request);

        assertNotNull(response);
        assertEquals("Anh Trai Vượt Ngàn Chông Gai", response.getName());
        assertEquals(ConcertStatus.DRAFT, response.getStatus());
        verify(concertRepository, times(1)).save(any(Concert.class));
    }

    @Test
    void getPublishedConcerts_Success() {
        mockConcert.setStatus(ConcertStatus.PUBLISHED);
        when(concertRepository.findByStatus(ConcertStatus.PUBLISHED)).thenReturn(List.of(mockConcert));

        List<ConcertResponse> responses = concertService.getPublishedConcerts();

        assertEquals(1, responses.size());
        assertEquals(ConcertStatus.PUBLISHED, responses.get(0).getStatus());
    }

    @Test
    void getPublishedConcertById_Success() {
        mockConcert.setStatus(ConcertStatus.PUBLISHED);
        when(concertRepository.findByIdAndStatus(1L, ConcertStatus.PUBLISHED)).thenReturn(Optional.of(mockConcert));

        ConcertResponse response = concertService.getPublishedConcertById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
    }

    @Test
    void getPublishedConcertById_NotFound_ThrowsException() {
        when(concertRepository.findByIdAndStatus(99L, ConcertStatus.PUBLISHED)).thenReturn(Optional.empty());

        assertThrows(AppException.class, () -> concertService.getPublishedConcertById(99L));
    }

    @Test
    void publishConcert_Success() {
        when(concertRepository.findById(1L)).thenReturn(Optional.of(mockConcert));
        when(concertRepository.save(any(Concert.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ConcertResponse response = concertService.publishConcert(1L);

        assertEquals(ConcertStatus.PUBLISHED, response.getStatus());
        verify(concertRepository, times(1)).save(mockConcert);
    }

    @Test
    void publishConcert_NotFound_ThrowsException() {
        when(concertRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(AppException.class, () -> concertService.publishConcert(999L));
    }

    @Test
    void getConcertById_Success() {
        when(concertRepository.findById(1L)).thenReturn(Optional.of(mockConcert));

        ConcertResponse response = concertService.getConcertById(1L);

        assertNotNull(response);
        assertEquals("Anh Trai Vượt Ngàn Chông Gai", response.getName());
    }

    @Test
    void getConcertById_NotFound_ThrowsException() {
        when(concertRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(AppException.class, () -> concertService.getConcertById(999L));
    }

    @Test
    void getAllConcerts_ReturnsList() {
        Concert draft = Concert.builder().id(2L).name("Concert B").status(ConcertStatus.DRAFT).build();
        mockConcert.setStatus(ConcertStatus.PUBLISHED);
        when(concertRepository.findAll()).thenReturn(List.of(mockConcert, draft));

        List<ConcertResponse> responses = concertService.getAllConcerts();

        assertEquals(2, responses.size());
    }

    @Test
    void updateConcert_Success() {
        ConcertUpdateRequest updateRequest = ConcertUpdateRequest.builder()
                .name("Tên mới")
                .venue("Địa điểm mới")
                .build();

        when(concertRepository.findById(1L)).thenReturn(Optional.of(mockConcert));
        when(concertRepository.save(any(Concert.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ConcertResponse response = concertService.updateConcert(1L, updateRequest);

        assertEquals("Tên mới", response.getName());
        assertEquals("Địa điểm mới", response.getVenue());
    }

    @Test
    void getPublishedConcerts_EmptyList() {
        when(concertRepository.findByStatus(ConcertStatus.PUBLISHED)).thenReturn(List.of());

        List<ConcertResponse> responses = concertService.getPublishedConcerts();

        assertTrue(responses.isEmpty());
    }
}
