package vn.geekup.concert_ticket_booking.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import vn.geekup.concert_ticket_booking.common.exception.ErrorCode;

import java.io.IOException;

public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException)
            throws IOException {
        String uri = request.getRequestURI();

        // Chuyển hướng các request HTML truy cập /admin về trang đăng nhập admin
        if (uri.startsWith(request.getContextPath() + "/admin")) {
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return;
        }

        // Trả về phản hồi lỗi định dạng JSON cho các request REST API
        ErrorCode errorCode = ErrorCode.UNAUTHENTICATED;
        response.setStatus(errorCode.getStatusCode().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        String body = String.format("{\"code\":%d,\"message\":\"%s\"}", errorCode.getCode(), errorCode.getMessage());
        response.getWriter().write(body);
    }
}
