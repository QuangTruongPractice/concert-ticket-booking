package vn.geekup.concert_ticket_booking.auth.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.nimbusds.jose.JOSEException;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;
import vn.geekup.concert_ticket_booking.auth.dto.request.AuthenticationRequest;
import vn.geekup.concert_ticket_booking.auth.dto.request.IntrospectRequest;
import vn.geekup.concert_ticket_booking.auth.dto.response.AuthenticationResponse;
import vn.geekup.concert_ticket_booking.auth.dto.response.IntrospectResponse;
import vn.geekup.concert_ticket_booking.auth.service.AuthenticationService;
import vn.geekup.concert_ticket_booking.common.dto.response.ApiResponse;

import java.text.ParseException;

@Tag(name = "Authentication Controller", description = "Các API xác thực tài khoản, Đăng nhập và Kiểm tra JWT Token")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationController {

    AuthenticationService authenticationService;

    @PostMapping("/login")
    public ApiResponse<AuthenticationResponse> login(@RequestBody @Valid AuthenticationRequest request) {
        AuthenticationResponse result = authenticationService.authenticate(request);
        return ApiResponse.success(result);
    }

    @PostMapping("/token")
    public ApiResponse<AuthenticationResponse> authenticate(@RequestBody @Valid AuthenticationRequest request) {
        AuthenticationResponse result = authenticationService.authenticate(request);
        return ApiResponse.success(result);
    }

    @PostMapping("/introspect")
    public ApiResponse<IntrospectResponse> introspect(@RequestBody IntrospectRequest request)
            throws ParseException, JOSEException {
        IntrospectResponse result = authenticationService.introspect(request);
        return ApiResponse.success(result);
    }
}
