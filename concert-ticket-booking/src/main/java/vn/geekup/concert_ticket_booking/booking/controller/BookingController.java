package vn.geekup.concert_ticket_booking.booking.controller;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import vn.geekup.concert_ticket_booking.booking.dto.request.BookingCreateRequest;
import vn.geekup.concert_ticket_booking.booking.dto.response.BookingResponse;
import vn.geekup.concert_ticket_booking.booking.service.BookingService;
import vn.geekup.concert_ticket_booking.common.dto.response.ApiResponse;
import vn.geekup.concert_ticket_booking.common.exception.AppException;
import vn.geekup.concert_ticket_booking.common.exception.ErrorCode;
import vn.geekup.concert_ticket_booking.user.entity.User;
import vn.geekup.concert_ticket_booking.user.repository.UserRepository;

import java.util.List;

@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BookingController {

    BookingService bookingService;
    UserRepository userRepository;

    // Customer API: Tạo booking mới
    @PostMapping
    public ApiResponse<BookingResponse> createBooking(@RequestBody @Valid BookingCreateRequest request) {
        Long userId = getCurrentUserId();
        return ApiResponse.success(bookingService.createBooking(userId, request));
    }

    // Customer API: Xem booking của mình
    @GetMapping("/my")
    public ApiResponse<List<BookingResponse>> getMyBookings() {
        Long userId = getCurrentUserId();
        return ApiResponse.success(bookingService.getBookingsByUserId(userId));
    }

    // Customer API: Xem chi tiết booking
    @GetMapping("/{id}")
    public ApiResponse<BookingResponse> getBookingById(@PathVariable Long id) {
        return ApiResponse.success(bookingService.getBookingById(id));
    }

    // Customer API: Xác nhận booking (sau khi thanh toán)
    @PostMapping("/{id}/confirm")
    public ApiResponse<BookingResponse> confirmBooking(@PathVariable Long id) {
        return ApiResponse.success(bookingService.confirmBooking(id));
    }

    // Customer API: Hủy booking
    @PostMapping("/{id}/cancel")
    public ApiResponse<BookingResponse> cancelBooking(@PathVariable Long id) {
        return ApiResponse.success(bookingService.cancelBooking(id));
    }

    // OPS API: Xem tất cả bookings
    @GetMapping
    @PreAuthorize("hasRole('OPS')")
    public ApiResponse<List<BookingResponse>> getAllBookings() {
        return ApiResponse.success(bookingService.getAllBookings());
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        return user.getId();
    }
}
