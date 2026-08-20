package vn.geekup.concert_ticket_booking.booking.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import vn.geekup.concert_ticket_booking.booking.dto.request.BookingCreateRequest;
import vn.geekup.concert_ticket_booking.booking.dto.request.BookingItemRequest;
import vn.geekup.concert_ticket_booking.booking.dto.response.BookingResponse;
import vn.geekup.concert_ticket_booking.booking.entity.Booking;
import vn.geekup.concert_ticket_booking.booking.entity.BookingItem;
import vn.geekup.concert_ticket_booking.booking.enums.BookingStatus;
import vn.geekup.concert_ticket_booking.booking.repository.BookingRepository;
import vn.geekup.concert_ticket_booking.common.exception.AppException;
import vn.geekup.concert_ticket_booking.common.exception.ErrorCode;
import vn.geekup.concert_ticket_booking.concert.entity.Concert;
import vn.geekup.concert_ticket_booking.concert.enums.ConcertStatus;
import vn.geekup.concert_ticket_booking.ticketcategory.entity.TicketCategory;
import vn.geekup.concert_ticket_booking.ticketcategory.repository.TicketCategoryRepository;
import vn.geekup.concert_ticket_booking.user.entity.User;
import vn.geekup.concert_ticket_booking.user.enums.Role;
import vn.geekup.concert_ticket_booking.user.repository.UserRepository;
import vn.geekup.concert_ticket_booking.voucher.entity.Voucher;
import vn.geekup.concert_ticket_booking.voucher.enums.VoucherStatus;
import vn.geekup.concert_ticket_booking.voucher.enums.VoucherType;
import vn.geekup.concert_ticket_booking.voucher.repository.VoucherRepository;
import vn.geekup.concert_ticket_booking.voucher.repository.VoucherUsageRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock BookingRepository bookingRepository;
    @Mock TicketCategoryRepository ticketCategoryRepository;
    @Mock UserRepository userRepository;
    @Mock VoucherRepository voucherRepository;
    @Mock VoucherUsageRepository voucherUsageRepository;

    @InjectMocks BookingService bookingService;

    User mockUser;
    Concert mockConcert;
    TicketCategory mockVipCategory;
    Booking mockBooking;

    @BeforeEach
    void setUp() {
        mockUser = User.builder()
                .id(1L)
                .email("user@domain.com")
                .fullName("Nguyen Van User")
                .role(Role.CUSTOMER)
                .build();

        mockConcert = Concert.builder()
                .id(10L)
                .name("Anh Trai Say Hi")
                .status(ConcertStatus.PUBLISHED)
                .build();

        mockVipCategory = TicketCategory.builder()
                .id(100L)
                .concert(mockConcert)
                .name("VIP")
                .price(BigDecimal.valueOf(500000))
                .totalQuantity(200)
                .availableQuantity(150)
                .build();

        mockBooking = Booking.builder()
                .id(1000L)
                .user(mockUser)
                .status(BookingStatus.PENDING)
                .idempotencyKey("unique-key-123")
                .totalAmount(BigDecimal.valueOf(1000000))
                .discountAmount(BigDecimal.ZERO)
                .expiresAt(LocalDateTime.now().plusMinutes(100))
                .items(new ArrayList<>())
                .build();
    }

    // ==================== createBooking ====================

    @Test
    void createBooking_Success_WithoutVoucher() {
        BookingCreateRequest request = BookingCreateRequest.builder()
                .idempotencyKey("new-key-456")
                .items(List.of(
                        BookingItemRequest.builder()
                                .ticketCategoryId(100L)
                                .quantity(2)
                                .build()
                ))
                .build();

        when(bookingRepository.findByIdempotencyKey("new-key-456")).thenReturn(Optional.empty());
        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(ticketCategoryRepository.findById(100L)).thenReturn(Optional.of(mockVipCategory));
        when(ticketCategoryRepository.deductAvailableQuantity(100L, 2)).thenReturn(1);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> {
            Booking saved = invocation.getArgument(0);
            saved.setId(2000L);
            return saved;
        });

        BookingResponse response = bookingService.createBooking(1L, request);

        assertNotNull(response);
        assertEquals(BookingStatus.PENDING, response.getStatus());
        assertEquals(BigDecimal.valueOf(1000000), response.getTotalAmount());
        verify(ticketCategoryRepository, times(1)).deductAvailableQuantity(100L, 2);
    }

    @Test
    void createBooking_IdempotencyKey_ReturnExisting() {
        BookingCreateRequest request = BookingCreateRequest.builder()
                .idempotencyKey("unique-key-123")
                .build();

        when(bookingRepository.findByIdempotencyKey("unique-key-123")).thenReturn(Optional.of(mockBooking));

        BookingResponse response = bookingService.createBooking(1L, request);

        assertNotNull(response);
        assertEquals(1000L, response.getId());
        // Không gọi thêm bất kỳ logic nào khác — đây là idempotent response
        verify(userRepository, never()).findById(anyLong());
        verify(ticketCategoryRepository, never()).deductAvailableQuantity(anyLong(), anyInt());
    }

    @Test
    void createBooking_UserNotFound_ThrowsException() {
        BookingCreateRequest request = BookingCreateRequest.builder()
                .idempotencyKey("key-999")
                .items(List.of())
                .build();

        when(bookingRepository.findByIdempotencyKey("key-999")).thenReturn(Optional.empty());
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        AppException exception = assertThrows(AppException.class,
                () -> bookingService.createBooking(99L, request));
        assertEquals(ErrorCode.USER_NOT_EXISTED, exception.getErrorCode());
    }

    @Test
    void createBooking_ConcertNotPublished_ThrowsException() {
        mockConcert.setStatus(ConcertStatus.DRAFT);

        BookingCreateRequest request = BookingCreateRequest.builder()
                .idempotencyKey("key-draft")
                .items(List.of(
                        BookingItemRequest.builder()
                                .ticketCategoryId(100L)
                                .quantity(1)
                                .build()
                ))
                .build();

        when(bookingRepository.findByIdempotencyKey("key-draft")).thenReturn(Optional.empty());
        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(ticketCategoryRepository.findById(100L)).thenReturn(Optional.of(mockVipCategory));

        AppException exception = assertThrows(AppException.class,
                () -> bookingService.createBooking(1L, request));
        assertEquals(ErrorCode.CONCERT_NOT_PUBLISHED, exception.getErrorCode());
    }

    @Test
    void createBooking_OutOfStock_ThrowsException() {
        BookingCreateRequest request = BookingCreateRequest.builder()
                .idempotencyKey("key-oos")
                .items(List.of(
                        BookingItemRequest.builder()
                                .ticketCategoryId(100L)
                                .quantity(999)
                                .build()
                ))
                .build();

        when(bookingRepository.findByIdempotencyKey("key-oos")).thenReturn(Optional.empty());
        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(ticketCategoryRepository.findById(100L)).thenReturn(Optional.of(mockVipCategory));
        when(ticketCategoryRepository.deductAvailableQuantity(100L, 999)).thenReturn(0);

        AppException exception = assertThrows(AppException.class,
                () -> bookingService.createBooking(1L, request));
        assertEquals(ErrorCode.OUT_OF_STOCK, exception.getErrorCode());
    }

    @Test
    void createBooking_WithVoucher_FixedAmount_Success() {
        Voucher voucher = Voucher.builder()
                .id(50L)
                .code("GIAM100K")
                .type(VoucherType.FIXED_AMOUNT)
                .value(BigDecimal.valueOf(100000))
                .minOrderValue(BigDecimal.valueOf(200000))
                .totalQuantity(10)
                .remainingQuantity(10)
                .validFrom(LocalDateTime.now().minusDays(1))
                .validTo(LocalDateTime.now().plusDays(10))
                .status(VoucherStatus.ACTIVE)
                .build();

        BookingCreateRequest request = BookingCreateRequest.builder()
                .idempotencyKey("key-voucher")
                .voucherCode("GIAM100K")
                .items(List.of(
                        BookingItemRequest.builder()
                                .ticketCategoryId(100L)
                                .quantity(2)
                                .build()
                ))
                .build();

        when(bookingRepository.findByIdempotencyKey("key-voucher")).thenReturn(Optional.empty());
        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(ticketCategoryRepository.findById(100L)).thenReturn(Optional.of(mockVipCategory));
        when(ticketCategoryRepository.deductAvailableQuantity(100L, 2)).thenReturn(1);
        when(voucherRepository.findByCode("GIAM100K")).thenReturn(Optional.of(voucher));
        when(voucherUsageRepository.existsByVoucherIdAndUserId(50L, 1L)).thenReturn(false);
        when(voucherRepository.deductRemainingQuantity(50L, 1)).thenReturn(1);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> {
            Booking saved = invocation.getArgument(0);
            saved.setId(3000L);
            return saved;
        });

        BookingResponse response = bookingService.createBooking(1L, request);

        assertNotNull(response);
        // subtotal = 500000 * 2 = 1000000, discount = 100000, total = 900000
        assertEquals(BigDecimal.valueOf(900000), response.getTotalAmount());
        assertEquals(BigDecimal.valueOf(100000), response.getDiscountAmount());
    }

    @Test
    void createBooking_VoucherAlreadyUsed_ThrowsException() {
        Voucher voucher = Voucher.builder()
                .id(50L)
                .code("GIAM100K")
                .type(VoucherType.FIXED_AMOUNT)
                .value(BigDecimal.valueOf(100000))
                .status(VoucherStatus.ACTIVE)
                .build();

        BookingCreateRequest request = BookingCreateRequest.builder()
                .idempotencyKey("key-used")
                .voucherCode("GIAM100K")
                .items(List.of(
                        BookingItemRequest.builder()
                                .ticketCategoryId(100L)
                                .quantity(2)
                                .build()
                ))
                .build();

        when(bookingRepository.findByIdempotencyKey("key-used")).thenReturn(Optional.empty());
        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(ticketCategoryRepository.findById(100L)).thenReturn(Optional.of(mockVipCategory));
        when(ticketCategoryRepository.deductAvailableQuantity(100L, 2)).thenReturn(1);
        when(voucherRepository.findByCode("GIAM100K")).thenReturn(Optional.of(voucher));
        when(voucherUsageRepository.existsByVoucherIdAndUserId(50L, 1L)).thenReturn(true);

        AppException exception = assertThrows(AppException.class,
                () -> bookingService.createBooking(1L, request));
        assertEquals(ErrorCode.VOUCHER_ALREADY_USED, exception.getErrorCode());
    }

    // ==================== confirmBooking ====================

    @Test
    void confirmBooking_Success() {
        when(bookingRepository.findById(1000L)).thenReturn(Optional.of(mockBooking));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BookingResponse response = bookingService.confirmBooking(1000L);

        assertEquals(BookingStatus.CONFIRMED, response.getStatus());
    }

    @Test
    void confirmBooking_NotPending_ThrowsException() {
        mockBooking.setStatus(BookingStatus.CONFIRMED);
        when(bookingRepository.findById(1000L)).thenReturn(Optional.of(mockBooking));

        AppException exception = assertThrows(AppException.class,
                () -> bookingService.confirmBooking(1000L));
        assertEquals(ErrorCode.BOOKING_INVALID_STATUS, exception.getErrorCode());
    }

    @Test
    void confirmBooking_NotFound_ThrowsException() {
        when(bookingRepository.findById(999L)).thenReturn(Optional.empty());

        AppException exception = assertThrows(AppException.class,
                () -> bookingService.confirmBooking(999L));
        assertEquals(ErrorCode.BOOKING_NOT_EXISTED, exception.getErrorCode());
    }

    // ==================== cancelBooking ====================

    @Test
    void cancelBooking_Success_RestoresStockAndVoucher() {
        TicketCategory category = TicketCategory.builder()
                .id(100L)
                .concert(mockConcert)
                .name("VIP")
                .build();

        BookingItem item = BookingItem.builder()
                .id(1L)
                .ticketCategory(category)
                .quantity(3)
                .unitPrice(BigDecimal.valueOf(500000))
                .booking(mockBooking)
                .build();
        mockBooking.setItems(List.of(item));

        Voucher voucher = Voucher.builder().id(50L).code("GIAM100K").build();
        mockBooking.setVoucher(voucher);

        when(bookingRepository.findById(1000L)).thenReturn(Optional.of(mockBooking));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BookingResponse response = bookingService.cancelBooking(1000L);

        assertEquals(BookingStatus.CANCELLED, response.getStatus());
        // Kiểm tra hoàn vé
        verify(ticketCategoryRepository, times(1)).restoreAvailableQuantity(100L, 3);
        // Kiểm tra hoàn voucher
        verify(voucherUsageRepository, times(1)).deleteByBookingId(1000L);
        verify(voucherRepository, times(1)).restoreRemainingQuantity(50L, 1);
    }

    @Test
    void cancelBooking_NotPending_ThrowsException() {
        mockBooking.setStatus(BookingStatus.CANCELLED);
        when(bookingRepository.findById(1000L)).thenReturn(Optional.of(mockBooking));

        AppException exception = assertThrows(AppException.class,
                () -> bookingService.cancelBooking(1000L));
        assertEquals(ErrorCode.BOOKING_INVALID_STATUS, exception.getErrorCode());
    }

    // ==================== processExpiredBookings ====================

    @Test
    void processExpiredBookings_ExpiresAndRestoresStock() {
        TicketCategory category = TicketCategory.builder()
                .id(100L)
                .concert(mockConcert)
                .name("VIP")
                .build();

        BookingItem item = BookingItem.builder()
                .id(1L)
                .ticketCategory(category)
                .quantity(2)
                .unitPrice(BigDecimal.valueOf(500000))
                .booking(mockBooking)
                .build();
        mockBooking.setItems(List.of(item));
        mockBooking.setExpiresAt(LocalDateTime.now().minusMinutes(5));

        when(bookingRepository.findExpiredPendingBookings(any(LocalDateTime.class)))
                .thenReturn(List.of(mockBooking));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));

        int count = bookingService.processExpiredBookings();

        assertEquals(1, count);
        assertEquals(BookingStatus.EXPIRED, mockBooking.getStatus());
        verify(ticketCategoryRepository, times(1)).restoreAvailableQuantity(100L, 2);
    }

    @Test
    void processExpiredBookings_NoExpiredBookings_ReturnsZero() {
        when(bookingRepository.findExpiredPendingBookings(any(LocalDateTime.class)))
                .thenReturn(List.of());

        int count = bookingService.processExpiredBookings();

        assertEquals(0, count);
        verify(ticketCategoryRepository, never()).restoreAvailableQuantity(anyLong(), anyInt());
    }

    // ==================== getBookingById ====================

    @Test
    void getBookingById_Success() {
        when(bookingRepository.findById(1000L)).thenReturn(Optional.of(mockBooking));

        BookingResponse response = bookingService.getBookingById(1000L);

        assertNotNull(response);
        assertEquals(1000L, response.getId());
    }

    @Test
    void getBookingById_NotFound_ThrowsException() {
        when(bookingRepository.findById(999L)).thenReturn(Optional.empty());

        AppException exception = assertThrows(AppException.class,
                () -> bookingService.getBookingById(999L));
        assertEquals(ErrorCode.BOOKING_NOT_EXISTED, exception.getErrorCode());
    }
}
