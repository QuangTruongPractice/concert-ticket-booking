package vn.geekup.concert_ticket_booking.booking.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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

@Tag(name = "Booking Controller", description = "Các API quản lý Đặt vé Concert cho Khách hàng")
@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BookingController {

    BookingService bookingService;
    UserRepository userRepository;

    // Customer API: Tạo booking mới
    @Operation(summary = "Tạo đơn đặt vé mới (Customer)", description = "Đặt vé concert với cơ chế chống oversell nguyên tử và áp dụng Voucher giảm giá nếu có.")
    @PostMapping
    public ApiResponse<BookingResponse> createBooking(@RequestBody @Valid BookingCreateRequest request) {
        Long userId = getCurrentUserId();
        return ApiResponse.success(bookingService.createBooking(userId, request));
    }

    // Customer API: Xem booking của mình
    @Operation(summary = "Lấy danh sách đơn đặt vé của tôi", description = "Trả về danh sách các booking thuộc về user đang đăng nhập.")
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
