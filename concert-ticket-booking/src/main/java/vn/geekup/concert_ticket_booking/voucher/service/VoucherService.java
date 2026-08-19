package vn.geekup.concert_ticket_booking.voucher.service;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.geekup.concert_ticket_booking.common.exception.AppException;
import vn.geekup.concert_ticket_booking.common.exception.ErrorCode;
import vn.geekup.concert_ticket_booking.voucher.dto.request.VoucherCreateRequest;
import vn.geekup.concert_ticket_booking.voucher.dto.request.VoucherUpdateRequest;
import vn.geekup.concert_ticket_booking.voucher.dto.response.VoucherResponse;
import vn.geekup.concert_ticket_booking.voucher.entity.Voucher;
import vn.geekup.concert_ticket_booking.voucher.enums.VoucherStatus;
import vn.geekup.concert_ticket_booking.voucher.repository.VoucherRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class VoucherService {

    VoucherRepository voucherRepository;

    @Transactional
    public VoucherResponse createVoucher(VoucherCreateRequest request) {
        if (voucherRepository.existsByCode(request.getCode())) {
            throw new AppException(ErrorCode.VOUCHER_CODE_EXISTED);
        }

        Voucher voucher = Voucher.builder()
                .code(request.getCode().toUpperCase())
                .type(request.getType())
                .value(request.getValue())
                .maxDiscountValue(request.getMaxDiscountValue())
                .minOrderValue(request.getMinOrderValue() != null ? request.getMinOrderValue() : BigDecimal.ZERO)
                .totalQuantity(request.getTotalQuantity())
                .remainingQuantity(request.getTotalQuantity()) // Ban đầu remaining = total
                .usageLimitPerUser(request.getUsageLimitPerUser() != null ? request.getUsageLimitPerUser() : 1)
                .validFrom(request.getValidFrom())
                .validTo(request.getValidTo())
                .status(VoucherStatus.ACTIVE)
                .build();

        return toVoucherResponse(voucherRepository.save(voucher));
    }

    @Transactional
    public VoucherResponse updateVoucher(Long id, VoucherUpdateRequest request) {
        Voucher voucher = voucherRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.VOUCHER_NOT_EXISTED));

        // Nếu đổi code, kiểm tra trùng
        if (!voucher.getCode().equals(request.getCode().toUpperCase())
                && voucherRepository.existsByCode(request.getCode().toUpperCase())) {
            throw new AppException(ErrorCode.VOUCHER_CODE_EXISTED);
        }

        // Tính toán chênh lệch total_quantity để điều chỉnh remaining_quantity tương ứng
        int quantityDiff = request.getTotalQuantity() - voucher.getTotalQuantity();
        int newRemaining = voucher.getRemainingQuantity() + quantityDiff;
        if (newRemaining < 0) {
            newRemaining = 0;
        }

        voucher.setCode(request.getCode().toUpperCase());
        voucher.setType(request.getType());
        voucher.setValue(request.getValue());
        voucher.setMaxDiscountValue(request.getMaxDiscountValue());
        voucher.setMinOrderValue(request.getMinOrderValue() != null ? request.getMinOrderValue() : BigDecimal.ZERO);
        voucher.setTotalQuantity(request.getTotalQuantity());
        voucher.setRemainingQuantity(newRemaining);
        voucher.setUsageLimitPerUser(request.getUsageLimitPerUser() != null ? request.getUsageLimitPerUser() : 1);
        voucher.setValidFrom(request.getValidFrom());
        voucher.setValidTo(request.getValidTo());
        voucher.setStatus(request.getStatus());

        return toVoucherResponse(voucherRepository.save(voucher));
    }

    public List<VoucherResponse> getAllVouchers() {
        return voucherRepository.findAll().stream()
                .map(this::toVoucherResponse)
                .toList();
    }

    public VoucherResponse getVoucherById(Long id) {
        Voucher voucher = voucherRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.VOUCHER_NOT_EXISTED));
        return toVoucherResponse(voucher);
    }

    public VoucherResponse getVoucherByCode(String code) {
        Voucher voucher = voucherRepository.findByCode(code.toUpperCase())
                .orElseThrow(() -> new AppException(ErrorCode.VOUCHER_NOT_EXISTED));
        return toVoucherResponse(voucher);
    }

    // Phương thức atomic deduct lượt dùng voucher
    @Transactional
    public void deductQuantity(Long voucherId, int quantity) {
        Voucher voucher = voucherRepository.findById(voucherId)
                .orElseThrow(() -> new AppException(ErrorCode.VOUCHER_NOT_EXISTED));

        if (voucher.getStatus() != VoucherStatus.ACTIVE) {
            throw new AppException(ErrorCode.VOUCHER_INACTIVE);
        }

        int rowsUpdated = voucherRepository.deductRemainingQuantity(voucherId, quantity);
        if (rowsUpdated == 0) {
            throw new AppException(ErrorCode.VOUCHER_OUT_OF_USAGE);
        }
    }

    // Phương thức atomic hoàn trả lượt dùng khi hủy booking
    @Transactional
    public void restoreQuantity(Long voucherId, int quantity) {
        voucherRepository.restoreRemainingQuantity(voucherId, quantity);
    }

    private VoucherResponse toVoucherResponse(Voucher voucher) {
        return VoucherResponse.builder()
                .id(voucher.getId())
                .code(voucher.getCode())
                .type(voucher.getType())
                .value(voucher.getValue())
                .maxDiscountValue(voucher.getMaxDiscountValue())
                .minOrderValue(voucher.getMinOrderValue())
                .totalQuantity(voucher.getTotalQuantity())
                .remainingQuantity(voucher.getRemainingQuantity())
                .usageLimitPerUser(voucher.getUsageLimitPerUser())
                .validFrom(voucher.getValidFrom())
                .validTo(voucher.getValidTo())
                .status(voucher.getStatus())
                .createdAt(voucher.getCreatedAt())
                .updatedAt(voucher.getUpdatedAt())
                .build();
    }
}
