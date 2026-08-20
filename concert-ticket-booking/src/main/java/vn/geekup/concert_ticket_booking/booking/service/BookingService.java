package vn.geekup.concert_ticket_booking.booking.service;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.geekup.concert_ticket_booking.booking.dto.request.BookingCreateRequest;
import vn.geekup.concert_ticket_booking.booking.dto.request.BookingItemRequest;
import vn.geekup.concert_ticket_booking.booking.dto.response.BookingItemResponse;
import vn.geekup.concert_ticket_booking.booking.dto.response.BookingResponse;
import vn.geekup.concert_ticket_booking.booking.entity.Booking;
import vn.geekup.concert_ticket_booking.booking.entity.BookingItem;
import vn.geekup.concert_ticket_booking.booking.enums.BookingStatus;
import vn.geekup.concert_ticket_booking.booking.repository.BookingRepository;
import vn.geekup.concert_ticket_booking.common.exception.AppException;
import vn.geekup.concert_ticket_booking.common.exception.ErrorCode;
import vn.geekup.concert_ticket_booking.ticketcategory.entity.TicketCategory;
import vn.geekup.concert_ticket_booking.ticketcategory.repository.TicketCategoryRepository;
import vn.geekup.concert_ticket_booking.user.entity.User;
import vn.geekup.concert_ticket_booking.user.repository.UserRepository;
import vn.geekup.concert_ticket_booking.voucher.entity.Voucher;
import vn.geekup.concert_ticket_booking.voucher.entity.VoucherUsage;
import vn.geekup.concert_ticket_booking.voucher.enums.VoucherStatus;
import vn.geekup.concert_ticket_booking.voucher.enums.VoucherType;
import vn.geekup.concert_ticket_booking.voucher.repository.VoucherRepository;
import vn.geekup.concert_ticket_booking.voucher.repository.VoucherUsageRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BookingService {

    BookingRepository bookingRepository;
    TicketCategoryRepository ticketCategoryRepository;
    UserRepository userRepository;
    VoucherRepository voucherRepository;
    VoucherUsageRepository voucherUsageRepository;

    // Thời hạn giữ chỗ / thanh toán mặc định: 100 phút (đồng bộ với MoMo Sandbox)
    private static final int HOLD_MINUTES = 100;

    /**
     * Tạo booking mới (Customer flow).
     * Flow:
     * 1. Check idempotency_key — nếu đã tồn tại thì trả lại booking cũ (chống duplicate).
     * 2. Validate user.
     * 3. Với mỗi item: validate ticket_category, check concert PUBLISHED, snapshot giá,
     *    rồi deduct (atomic conditional UPDATE).
     * 4. Tính tổng tiền gốc (subtotal).
     * 5. Nếu có voucher code: validate voucher → tính discount → deduct voucher remaining.
     * 6. total_amount = subtotal - discount.
     * 7. Set expires_at = now + HOLD_MINUTES.
     * 8. Persist Booking + BookingItems.
     */
    @Transactional
    public BookingResponse createBooking(Long userId, BookingCreateRequest request) {
        // 1. Idempotency check
        Optional<Booking> existingBooking = bookingRepository.findByIdempotencyKey(request.getIdempotencyKey());
        if (existingBooking.isPresent()) {
            return toBookingResponse(existingBooking.get());
        }

        // 2. Validate user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        // 3. Process items: validate, snapshot price, deduct stock
        List<BookingItem> bookingItems = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;

        for (BookingItemRequest itemReq : request.getItems()) {
            TicketCategory category = ticketCategoryRepository.findById(itemReq.getTicketCategoryId())
                    .orElseThrow(() -> new AppException(ErrorCode.TICKET_CATEGORY_NOT_EXISTED));

            // Check concert is PUBLISHED
            if (category.getConcert().getStatus() != vn.geekup.concert_ticket_booking.concert.enums.ConcertStatus.PUBLISHED) {
                throw new AppException(ErrorCode.CONCERT_NOT_PUBLISHED);
            }

            // Snapshot giá tại thời điểm đặt
            BigDecimal unitPrice = category.getPrice();

            // Atomic deduct stock (conditional UPDATE)
            int rowsUpdated = ticketCategoryRepository.deductAvailableQuantity(
                    category.getId(), itemReq.getQuantity());
            if (rowsUpdated == 0) {
                throw new AppException(ErrorCode.OUT_OF_STOCK);
            }

            BigDecimal itemSubtotal = unitPrice.multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            subtotal = subtotal.add(itemSubtotal);

            BookingItem bookingItem = BookingItem.builder()
                    .ticketCategory(category)
                    .quantity(itemReq.getQuantity())
                    .unitPrice(unitPrice)
                    .build();
            bookingItems.add(bookingItem);
        }

        // 4 & 5. Voucher processing
        BigDecimal discountAmount = BigDecimal.ZERO;
        Voucher voucher = null;

        if (request.getVoucherCode() != null && !request.getVoucherCode().isBlank()) {
            voucher = voucherRepository.findByCode(request.getVoucherCode().toUpperCase())
                    .orElseThrow(() -> new AppException(ErrorCode.VOUCHER_NOT_EXISTED));

            // Check anti-abuse ở tầng Service/DB (UNIQUE (voucher_id, user_id))
            if (voucherUsageRepository.existsByVoucherIdAndUserId(voucher.getId(), user.getId())) {
                throw new AppException(ErrorCode.VOUCHER_ALREADY_USED);
            }

            // Validate voucher status
            if (voucher.getStatus() != VoucherStatus.ACTIVE) {
                throw new AppException(ErrorCode.VOUCHER_INACTIVE);
            }

            LocalDateTime now = LocalDateTime.now();
            if (now.isBefore(voucher.getValidFrom()) || now.isAfter(voucher.getValidTo())) {
                throw new AppException(ErrorCode.VOUCHER_EXPIRED);
            }

            if (subtotal.compareTo(voucher.getMinOrderValue()) < 0) {
                throw new AppException(ErrorCode.VOUCHER_MIN_ORDER_NOT_MET);
            }

            // Tính discount
            if (voucher.getType() == VoucherType.PERCENTAGE) {
                discountAmount = subtotal.multiply(voucher.getValue())
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                // Áp trần giảm giá nếu có
                if (voucher.getMaxDiscountValue() != null
                        && discountAmount.compareTo(voucher.getMaxDiscountValue()) > 0) {
                    discountAmount = voucher.getMaxDiscountValue();
                }
            } else {
                // FIXED_AMOUNT
                discountAmount = voucher.getValue();
            }

            // Discount không được vượt quá subtotal
            if (discountAmount.compareTo(subtotal) > 0) {
                discountAmount = subtotal;
            }

            // Atomic deduct remaining voucher usage
            int voucherRows = voucherRepository.deductRemainingQuantity(voucher.getId(), 1);
            if (voucherRows == 0) {
                throw new AppException(ErrorCode.VOUCHER_OUT_OF_USAGE);
            }
        }

        // 6. Calculate total
        BigDecimal totalAmount = subtotal.subtract(discountAmount);

        // 7. Build and save Booking
        Booking booking = Booking.builder()
                .user(user)
                .status(BookingStatus.PENDING)
                .idempotencyKey(request.getIdempotencyKey())
                .totalAmount(totalAmount)
                .discountAmount(discountAmount)
                .voucher(voucher)
                .expiresAt(LocalDateTime.now().plusMinutes(HOLD_MINUTES))
                .items(new ArrayList<>())
                .build();

        // Set bidirectional relationship
        for (BookingItem item : bookingItems) {
            item.setBooking(booking);
            booking.getItems().add(item);
        }

        booking = bookingRepository.save(booking);

        // 8. Nếu có áp dụng voucher -> Ghi nhận voucher_usage để kích hoạt UNIQUE constraint ở DB
        if (voucher != null) {
            VoucherUsage usage = VoucherUsage.builder()
                    .voucher(voucher)
                    .user(user)
                    .booking(booking)
                    .usedAt(LocalDateTime.now())
                    .build();
            try {
                voucherUsageRepository.save(usage);
            } catch (DataIntegrityViolationException e) {
                throw new AppException(ErrorCode.VOUCHER_ALREADY_USED);
            }
        }

        return toBookingResponse(booking);
    }

    /**
     * Xác nhận booking (PENDING → CONFIRMED).
     * Thường được gọi sau khi thanh toán thành công.
     */
    @Transactional
    public BookingResponse confirmBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new AppException(ErrorCode.BOOKING_NOT_EXISTED));

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new AppException(ErrorCode.BOOKING_INVALID_STATUS);
        }

        booking.setStatus(BookingStatus.CONFIRMED);
        return toBookingResponse(bookingRepository.save(booking));
    }

    /**
     * Hủy booking (PENDING → CANCELLED).
     * Hoàn lại vé cho ticket_category và xóa voucher_usage + restore quantity.
     */
    @Transactional
    public BookingResponse cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new AppException(ErrorCode.BOOKING_NOT_EXISTED));

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new AppException(ErrorCode.BOOKING_INVALID_STATUS);
        }

        // Hoàn lại vé
        for (BookingItem item : booking.getItems()) {
            ticketCategoryRepository.restoreAvailableQuantity(
                    item.getTicketCategory().getId(), item.getQuantity());
        }

        // Hoàn lại voucher usage nếu có
        if (booking.getVoucher() != null) {
            voucherUsageRepository.deleteByBookingId(booking.getId());
            voucherRepository.restoreRemainingQuantity(booking.getVoucher().getId(), 1);
        }

        booking.setStatus(BookingStatus.CANCELLED);
        return toBookingResponse(bookingRepository.save(booking));
    }

    /**
     * Xử lý các booking PENDING hết hạn — dùng cho scheduled job.
     * Hoàn lại vé + voucher cho từng booking hết hạn.
     */
    @Transactional
    public int processExpiredBookings() {
        List<Booking> expiredBookings = bookingRepository.findExpiredPendingBookings(LocalDateTime.now());
        for (Booking booking : expiredBookings) {
            // Hoàn lại vé
            for (BookingItem item : booking.getItems()) {
                ticketCategoryRepository.restoreAvailableQuantity(
                        item.getTicketCategory().getId(), item.getQuantity());
            }

            // Hoàn lại voucher usage
            if (booking.getVoucher() != null) {
                voucherUsageRepository.deleteByBookingId(booking.getId());
                voucherRepository.restoreRemainingQuantity(booking.getVoucher().getId(), 1);
            }

            booking.setStatus(BookingStatus.EXPIRED);
            bookingRepository.save(booking);
        }
        return expiredBookings.size();
    }

    public BookingResponse getBookingById(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new AppException(ErrorCode.BOOKING_NOT_EXISTED));
        return toBookingResponse(booking);
    }

    public List<BookingResponse> getBookingsByUserId(Long userId) {
        return bookingRepository.findByUserId(userId).stream()
                .map(this::toBookingResponse)
                .toList();
    }

    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll().stream()
                .map(this::toBookingResponse)
                .toList();
    }

    // ---------- Mapper ----------

    private BookingResponse toBookingResponse(Booking booking) {
        List<BookingItemResponse> itemResponses = booking.getItems().stream()
                .map(this::toBookingItemResponse)
                .toList();

        return BookingResponse.builder()
                .id(booking.getId())
                .userId(booking.getUser().getId())
                .userEmail(booking.getUser().getEmail())
                .status(booking.getStatus())
                .idempotencyKey(booking.getIdempotencyKey())
                .totalAmount(booking.getTotalAmount())
                .discountAmount(booking.getDiscountAmount())
                .voucherCode(booking.getVoucher() != null ? booking.getVoucher().getCode() : null)
                .expiresAt(booking.getExpiresAt())
                .items(itemResponses)
                .createdAt(booking.getCreatedAt())
                .updatedAt(booking.getUpdatedAt())
                .build();
    }

    private BookingItemResponse toBookingItemResponse(BookingItem item) {
        return BookingItemResponse.builder()
                .id(item.getId())
                .ticketCategoryId(item.getTicketCategory().getId())
                .ticketCategoryName(item.getTicketCategory().getName())
                .concertName(item.getTicketCategory().getConcert().getName())
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .subtotal(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .build();
    }
}
