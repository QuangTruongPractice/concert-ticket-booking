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

        // Redirect HTML requests to admin login page
        if (uri.startsWith(request.getContextPath() + "/admin")) {
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return;
        }

        // Return JSON error response for API requests
        ErrorCode errorCode = ErrorCode.UNAUTHENTICATED;
        response.setStatus(errorCode.getStatusCode().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        String body = String.format("{\"code\":%d,\"message\":\"%s\"}", errorCode.getCode(), errorCode.getMessage());
        response.getWriter().write(body);
    }
}
