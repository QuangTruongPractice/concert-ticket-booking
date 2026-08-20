package vn.geekup.concert_ticket_booking.voucher.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import vn.geekup.concert_ticket_booking.common.exception.AppException;
import vn.geekup.concert_ticket_booking.common.exception.ErrorCode;
import vn.geekup.concert_ticket_booking.voucher.dto.request.VoucherCreateRequest;
import vn.geekup.concert_ticket_booking.voucher.dto.response.VoucherResponse;
import vn.geekup.concert_ticket_booking.voucher.entity.Voucher;
import vn.geekup.concert_ticket_booking.voucher.enums.VoucherStatus;
import vn.geekup.concert_ticket_booking.voucher.enums.VoucherType;
import vn.geekup.concert_ticket_booking.voucher.repository.VoucherRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VoucherServiceTest {

    @Mock
    VoucherRepository voucherRepository;

    @InjectMocks
    VoucherService voucherService;

    Voucher mockVoucher;

    @BeforeEach
    void setUp() {
        mockVoucher = Voucher.builder()
                .id(1L)
                .code("SALE50")
                .type(VoucherType.FIXED_AMOUNT)
                .value(BigDecimal.valueOf(50000))
                .minOrderValue(BigDecimal.valueOf(200000))
                .totalQuantity(50)
                .remainingQuantity(50)
                .validFrom(LocalDateTime.now().minusDays(1))
                .validTo(LocalDateTime.now().plusDays(10))
                .status(VoucherStatus.ACTIVE)
                .build();
    }

    @Test
    void createVoucher_Success() {
        VoucherCreateRequest request = VoucherCreateRequest.builder()
                .code("SALE50")
                .type(VoucherType.FIXED_AMOUNT)
                .value(BigDecimal.valueOf(50000))
                .totalQuantity(50)
                .validFrom(LocalDateTime.now().minusDays(1))
                .validTo(LocalDateTime.now().plusDays(10))
                .build();

        when(voucherRepository.existsByCode("SALE50")).thenReturn(false);
        when(voucherRepository.save(any(Voucher.class))).thenReturn(mockVoucher);

        VoucherResponse response = voucherService.createVoucher(request);

        assertNotNull(response);
        assertEquals("SALE50", response.getCode());
    }

    @Test
    void createVoucher_CodeExisted_ThrowsException() {
        VoucherCreateRequest request = VoucherCreateRequest.builder()
                .code("SALE50")
                .build();

        when(voucherRepository.existsByCode("SALE50")).thenReturn(true);

        AppException exception = assertThrows(AppException.class,
                () -> voucherService.createVoucher(request));
        assertEquals(ErrorCode.VOUCHER_CODE_EXISTED, exception.getErrorCode());
    }

    @Test
    void getVoucherByCode_Success() {
        when(voucherRepository.findByCode("SALE50")).thenReturn(Optional.of(mockVoucher));

        VoucherResponse response = voucherService.getVoucherByCode("SALE50");

        assertNotNull(response);
        assertEquals("SALE50", response.getCode());
    }

    @Test
    void getVoucherByCode_NotFound_ThrowsException() {
        when(voucherRepository.findByCode("NOTFOUND")).thenReturn(Optional.empty());

        AppException exception = assertThrows(AppException.class,
                () -> voucherService.getVoucherByCode("NOTFOUND"));
        assertEquals(ErrorCode.VOUCHER_NOT_EXISTED, exception.getErrorCode());
    }
}
