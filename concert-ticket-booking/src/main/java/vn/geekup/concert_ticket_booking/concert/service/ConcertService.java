package vn.geekup.concert_ticket_booking.concert.service;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import vn.geekup.concert_ticket_booking.common.exception.AppException;
import vn.geekup.concert_ticket_booking.common.exception.ErrorCode;
import vn.geekup.concert_ticket_booking.concert.dto.request.ConcertCreateRequest;
import vn.geekup.concert_ticket_booking.concert.dto.request.ConcertUpdateRequest;
import vn.geekup.concert_ticket_booking.concert.dto.response.ConcertResponse;
import vn.geekup.concert_ticket_booking.concert.entity.Concert;
import vn.geekup.concert_ticket_booking.concert.enums.ConcertStatus;
import vn.geekup.concert_ticket_booking.concert.repository.ConcertRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ConcertService {

    ConcertRepository concertRepository;

    // dành cho OPS tạo mới Concert (mặc định DRAFT)
    public ConcertResponse createConcert(ConcertCreateRequest request) {
        Concert concert = Concert.builder()
                .name(request.getName())
                .venue(request.getVenue())
                .description(request.getDescription())
                .eventDate(request.getEventDate())
                .status(ConcertStatus.DRAFT)
                .build();

        return toConcertResponse(concertRepository.save(concert));
    }

    // dành cho Customer: Chỉ lấy các Concert đã PUBLISHED
    public List<ConcertResponse> getPublishedConcerts() {
        return concertRepository.findByStatus(ConcertStatus.PUBLISHED).stream()
                .map(this::toConcertResponse)
                .toList();
    }

    // dành cho Customer: Lấy chi tiết Concert PUBLISHED
    public ConcertResponse getPublishedConcertById(Long id) {
        Concert concert = concertRepository.findByIdAndStatus(id, ConcertStatus.PUBLISHED)
                .orElseThrow(() -> new AppException(ErrorCode.CONCERT_NOT_EXISTED));
        return toConcertResponse(concert);
    }

    // dành cho OPS: Lấy tất cả Concert (gồm DRAFT, PUBLISHED, CANCELLED)
    public List<ConcertResponse> getAllConcerts() {
        return concertRepository.findAll().stream()
                .map(this::toConcertResponse)
                .toList();
    }

    // dành cho OPS: Lấy chi tiết Concert bất kỳ
    public ConcertResponse getConcertById(Long id) {
        Concert concert = concertRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.CONCERT_NOT_EXISTED));
        return toConcertResponse(concert);
    }

    // dành cho OPS: Cập nhật thông tin / Đổi trạng thái status (PUBLISHED, CANCELLED,...)
    public ConcertResponse updateConcert(Long id, ConcertUpdateRequest request) {
        Concert concert = concertRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.CONCERT_NOT_EXISTED));

        if (request.getName() != null) concert.setName(request.getName());
        if (request.getVenue() != null) concert.setVenue(request.getVenue());
        if (request.getDescription() != null) concert.setDescription(request.getDescription());
        if (request.getEventDate() != null) concert.setEventDate(request.getEventDate());
        if (request.getStatus() != null) concert.setStatus(request.getStatus());

        return toConcertResponse(concertRepository.save(concert));
    }

    // dành cho OPS: Publish nhanh concert
    public ConcertResponse publishConcert(Long id) {
        Concert concert = concertRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.CONCERT_NOT_EXISTED));
        concert.setStatus(ConcertStatus.PUBLISHED);
        return toConcertResponse(concertRepository.save(concert));
    }

    private ConcertResponse toConcertResponse(Concert concert) {
        return ConcertResponse.builder()
                .id(concert.getId())
                .name(concert.getName())
                .venue(concert.getVenue())
                .description(concert.getDescription())
                .eventDate(concert.getEventDate())
                .status(concert.getStatus())
                .createdAt(concert.getCreatedAt())
                .updatedAt(concert.getUpdatedAt())
                .build();
    }
}
