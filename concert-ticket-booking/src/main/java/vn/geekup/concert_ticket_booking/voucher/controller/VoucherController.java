package vn.geekup.concert_ticket_booking.voucher.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import vn.geekup.concert_ticket_booking.common.dto.response.ApiResponse;
import vn.geekup.concert_ticket_booking.voucher.dto.request.VoucherCreateRequest;
import vn.geekup.concert_ticket_booking.voucher.dto.request.VoucherUpdateRequest;
import vn.geekup.concert_ticket_booking.voucher.dto.response.VoucherResponse;
import vn.geekup.concert_ticket_booking.voucher.service.VoucherService;

import java.util.List;

@Tag(name = "Voucher Controller", description = "Các API quản lý và kiểm tra Mã giảm giá (Voucher)")
@RestController
@RequestMapping("/vouchers")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class VoucherController {

    VoucherService voucherService;

    // Public API: Lấy thông tin voucher qua mã code (user nhập để kiểm tra)
    @Operation(summary = "Kiểm tra mã Voucher (Public)", description = "Truy vấn thông tin mã giảm giá, số tiền giảm, điều kiện đơn tối thiểu và hạn sử dụng.")
    @GetMapping("/code/{code}")
    public ApiResponse<VoucherResponse> getVoucherByCode(@PathVariable String code) {
        return ApiResponse.success(voucherService.getVoucherByCode(code));
    }

    // OPS API: Lấy danh sách tất cả vouchers
    @GetMapping
    @PreAuthorize("hasRole('OPS')")
    public ApiResponse<List<VoucherResponse>> getAllVouchers() {
        return ApiResponse.success(voucherService.getAllVouchers());
    }

    // OPS API: Lấy chi tiết voucher
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('OPS')")
    public ApiResponse<VoucherResponse> getVoucherById(@PathVariable Long id) {
        return ApiResponse.success(voucherService.getVoucherById(id));
    }

    // OPS API: Tạo voucher mới
    @PostMapping
    @PreAuthorize("hasRole('OPS')")
    public ApiResponse<VoucherResponse> createVoucher(@RequestBody @Valid VoucherCreateRequest request) {
        return ApiResponse.success(voucherService.createVoucher(request));
    }

    // OPS API: Cập nhật voucher
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('OPS')")
    public ApiResponse<VoucherResponse> updateVoucher(@PathVariable Long id, @RequestBody @Valid VoucherUpdateRequest request) {
        return ApiResponse.success(voucherService.updateVoucher(id, request));
    }
}
