package vn.geekup.concert_ticket_booking.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    UNCATEGORIZED_EXCEPTION(9999, "Uncategorized error", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_KEY(1001, "Invalid message key", HttpStatus.BAD_REQUEST),
    USER_EXISTED(1002, "User already exists", HttpStatus.BAD_REQUEST),
    USER_NOT_EXISTED(1005, "User not found", HttpStatus.NOT_FOUND),
    UNAUTHENTICATED(1006, "Unauthenticated", HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED(1007, "You do not have permission", HttpStatus.FORBIDDEN),
    CONCERT_NOT_EXISTED(1008, "Concert not found", HttpStatus.NOT_FOUND),
    TICKET_CATEGORY_NOT_EXISTED(1009, "Ticket category not found", HttpStatus.NOT_FOUND),
    OUT_OF_STOCK(1010, "Not enough tickets available (out of stock)", HttpStatus.BAD_REQUEST),
    CONCERT_NOT_PUBLISHED(1011, "Concert is not published for booking", HttpStatus.BAD_REQUEST),
    VOUCHER_CODE_EXISTED(1012, "Voucher code already exists", HttpStatus.BAD_REQUEST),
    VOUCHER_NOT_EXISTED(1013, "Voucher not found", HttpStatus.NOT_FOUND),
    VOUCHER_INACTIVE(1014, "Voucher is inactive", HttpStatus.BAD_REQUEST),
    VOUCHER_OUT_OF_USAGE(1015, "Voucher has been fully redeemed", HttpStatus.BAD_REQUEST),
    VOUCHER_EXPIRED(1016, "Voucher has expired or is not yet valid", HttpStatus.BAD_REQUEST),
    VOUCHER_MIN_ORDER_NOT_MET(1017, "Order total does not meet voucher minimum", HttpStatus.BAD_REQUEST),
    VOUCHER_ALREADY_USED(1018, "You have already used this voucher", HttpStatus.BAD_REQUEST),
    BOOKING_NOT_EXISTED(1019, "Booking not found", HttpStatus.NOT_FOUND),
    BOOKING_INVALID_STATUS(1020, "Booking status does not allow this action", HttpStatus.BAD_REQUEST),
    BOOKING_DUPLICATE(1021, "Duplicate booking (idempotency key already used)", HttpStatus.CONFLICT),
    PAYMENT_NOT_EXISTED(1022, "Payment transaction not found", HttpStatus.NOT_FOUND),
    PAYMENT_INVALID_STATUS(1023, "Payment status transition invalid", HttpStatus.BAD_REQUEST),
    PAYMENT_ALREADY_SUCCESS(1024, "Payment has already succeeded", HttpStatus.BAD_REQUEST);

    private final int code;
    private final String message;
    private final HttpStatus statusCode;

    ErrorCode(int code, String message, HttpStatus statusCode) {
        this.code = code;
        this.message = message;
        this.statusCode = statusCode;
    }
}
