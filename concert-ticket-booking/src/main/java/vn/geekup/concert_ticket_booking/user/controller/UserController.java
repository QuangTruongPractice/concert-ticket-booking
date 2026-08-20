package vn.geekup.concert_ticket_booking.user.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;
import vn.geekup.concert_ticket_booking.common.dto.response.ApiResponse;
import vn.geekup.concert_ticket_booking.user.dto.request.UserCreateRequest;
import vn.geekup.concert_ticket_booking.user.dto.response.UserResponse;
import vn.geekup.concert_ticket_booking.user.service.UserService;

@Tag(name = "User Controller", description = "Các API đăng ký và quản lý tài khoản Khách hàng")
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserController {
    UserService userService;

    @Operation(summary = "Đăng ký tài khoản Khách hàng mới", description = "Đăng ký người dùng mới với vai trò mặc định CUSTOMER.")
    @PostMapping
    public ApiResponse<UserResponse> createUser(@RequestBody @Valid UserCreateRequest request) {
        return ApiResponse.success(userService.createUser(request));
    }

    @GetMapping("/{userId}")
    public ApiResponse<UserResponse> getUser(@PathVariable Long userId) {
        return ApiResponse.success(userService.getUser(userId));
    }
}
