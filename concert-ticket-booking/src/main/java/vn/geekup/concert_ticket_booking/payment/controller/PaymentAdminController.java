package vn.geekup.concert_ticket_booking.payment.controller;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import vn.geekup.concert_ticket_booking.payment.enums.PaymentStatus;
import vn.geekup.concert_ticket_booking.payment.service.PaymentService;

@Controller
@RequestMapping("/admin/payments")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaymentAdminController {

    PaymentService paymentService;

    @GetMapping
    public String listPayments(Model model) {
        model.addAttribute("payments", paymentService.getAllPayments());
        model.addAttribute("statuses", PaymentStatus.values());
        return "admin/payments";
    }

    @GetMapping("/{id}")
    public String paymentDetail(@PathVariable Long id, Model model) {
        model.addAttribute("payment", paymentService.getPaymentById(id));
        return "admin/payment-detail";
    }
}
