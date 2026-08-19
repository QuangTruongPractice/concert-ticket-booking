package vn.geekup.concert_ticket_booking.concert.controller;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import vn.geekup.concert_ticket_booking.common.dto.response.ApiResponse;
import vn.geekup.concert_ticket_booking.concert.dto.request.ConcertCreateRequest;
import vn.geekup.concert_ticket_booking.concert.dto.request.ConcertUpdateRequest;
import vn.geekup.concert_ticket_booking.concert.dto.response.ConcertResponse;
import vn.geekup.concert_ticket_booking.concert.service.ConcertService;

import java.util.List;

@RestController
@RequestMapping("/concerts")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ConcertController {

    ConcertService concertService;

    // Public / Customer API: Chỉ xem các concert đã PUBLISHED
    @GetMapping
    public ApiResponse<List<ConcertResponse>> getPublishedConcerts() {
        return ApiResponse.success(concertService.getPublishedConcerts());
    }

    @GetMapping("/{concertId}")
    public ApiResponse<ConcertResponse> getPublishedConcertById(@PathVariable Long concertId) {
        return ApiResponse.success(concertService.getPublishedConcertById(concertId));
    }

    // OPS API: Tạo concert mới (mặc định DRAFT)
    @PostMapping
    @PreAuthorize("hasRole('OPS')")
    public ApiResponse<ConcertResponse> createConcert(@RequestBody @Valid ConcertCreateRequest request) {
        return ApiResponse.success(concertService.createConcert(request));
    }

    // OPS API: Lấy toàn bộ concert (DRAFT, PUBLISHED, CANCELLED)
    @GetMapping("/all")
    @PreAuthorize("hasRole('OPS')")
    public ApiResponse<List<ConcertResponse>> getAllConcerts() {
        return ApiResponse.success(concertService.getAllConcerts());
    }

    // OPS API: Cập nhật thông tin concert / Đổi status
    @PutMapping("/{concertId}")
    @PreAuthorize("hasRole('OPS')")
    public ApiResponse<ConcertResponse> updateConcert(@PathVariable Long concertId,
                                                      @RequestBody ConcertUpdateRequest request) {
        return ApiResponse.success(concertService.updateConcert(concertId, request));
    }

    // OPS API: Publish concert nhanh
    @PatchMapping("/{concertId}/publish")
    @PreAuthorize("hasRole('OPS')")
    public ApiResponse<ConcertResponse> publishConcert(@PathVariable Long concertId) {
        return ApiResponse.success(concertService.publishConcert(concertId));
    }
}
