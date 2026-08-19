package vn.geekup.concert_ticket_booking.voucher.controller;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import vn.geekup.concert_ticket_booking.common.exception.AppException;
import vn.geekup.concert_ticket_booking.voucher.dto.request.VoucherCreateRequest;
import vn.geekup.concert_ticket_booking.voucher.dto.request.VoucherUpdateRequest;
import vn.geekup.concert_ticket_booking.voucher.dto.response.VoucherResponse;
import vn.geekup.concert_ticket_booking.voucher.enums.VoucherStatus;
import vn.geekup.concert_ticket_booking.voucher.enums.VoucherType;
import vn.geekup.concert_ticket_booking.voucher.service.VoucherService;

@Controller
@RequestMapping("/admin/vouchers")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class VoucherAdminController {

    VoucherService voucherService;

    @GetMapping
    public String listVouchers(Model model) {
        model.addAttribute("vouchers", voucherService.getAllVouchers());
        model.addAttribute("voucherRequest", new VoucherCreateRequest());
        model.addAttribute("voucherTypes", VoucherType.values());
        model.addAttribute("voucherStatuses", VoucherStatus.values());
        return "admin/vouchers";
    }

    @PostMapping
    public String createVoucher(@ModelAttribute("voucherRequest") @Valid VoucherCreateRequest request,
                                BindingResult bindingResult,
                                Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("vouchers", voucherService.getAllVouchers());
            model.addAttribute("voucherTypes", VoucherType.values());
            model.addAttribute("voucherStatuses", VoucherStatus.values());
            return "admin/vouchers";
        }

        try {
            voucherService.createVoucher(request);
            return "redirect:/admin/vouchers?success";
        } catch (AppException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("vouchers", voucherService.getAllVouchers());
            model.addAttribute("voucherTypes", VoucherType.values());
            model.addAttribute("voucherStatuses", VoucherStatus.values());
            return "admin/vouchers";
        }
    }

    @GetMapping("/edit/{id}")
    public String editVoucherForm(@PathVariable Long id, Model model) {
        VoucherResponse voucher = voucherService.getVoucherById(id);

        VoucherUpdateRequest updateRequest = VoucherUpdateRequest.builder()
                .code(voucher.getCode())
                .type(voucher.getType())
                .value(voucher.getValue())
                .maxDiscountValue(voucher.getMaxDiscountValue())
                .minOrderValue(voucher.getMinOrderValue())
                .totalQuantity(voucher.getTotalQuantity())
                .usageLimitPerUser(voucher.getUsageLimitPerUser())
                .validFrom(voucher.getValidFrom())
                .validTo(voucher.getValidTo())
                .status(voucher.getStatus())
                .build();

        model.addAttribute("voucher", voucher);
        model.addAttribute("updateRequest", updateRequest);
        model.addAttribute("voucherTypes", VoucherType.values());
        model.addAttribute("voucherStatuses", VoucherStatus.values());
        return "admin/voucher-edit";
    }

    @PostMapping("/edit/{id}")
    public String updateVoucher(@PathVariable Long id,
                                @ModelAttribute("updateRequest") @Valid VoucherUpdateRequest request,
                                BindingResult bindingResult,
                                Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("voucher", voucherService.getVoucherById(id));
            model.addAttribute("voucherTypes", VoucherType.values());
            model.addAttribute("voucherStatuses", VoucherStatus.values());
            return "admin/voucher-edit";
        }

        try {
            voucherService.updateVoucher(id, request);
            return "redirect:/admin/vouchers?success";
        } catch (AppException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("voucher", voucherService.getVoucherById(id));
            model.addAttribute("voucherTypes", VoucherType.values());
            model.addAttribute("voucherStatuses", VoucherStatus.values());
            return "admin/voucher-edit";
        }
    }
}
