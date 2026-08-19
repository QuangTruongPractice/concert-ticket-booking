package vn.geekup.concert_ticket_booking.ticketcategory.controller;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import vn.geekup.concert_ticket_booking.common.exception.AppException;
import vn.geekup.concert_ticket_booking.concert.service.ConcertService;
import vn.geekup.concert_ticket_booking.ticketcategory.dto.request.TicketCategoryCreateRequest;
import vn.geekup.concert_ticket_booking.ticketcategory.service.TicketCategoryService;

@Controller
@RequestMapping("/admin/ticket-categories")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TicketCategoryAdminController {

    TicketCategoryService ticketCategoryService;
    ConcertService concertService;

    @GetMapping
    public String listCategories(@RequestParam(value = "concertId", required = false) Long concertId, Model model) {
        model.addAttribute("concerts", concertService.getAllConcerts());
        model.addAttribute("selectedConcertId", concertId);

        if (concertId != null) {
            model.addAttribute("categories", ticketCategoryService.getCategoriesByConcertId(concertId));
        }

        TicketCategoryCreateRequest categoryRequest = new TicketCategoryCreateRequest();
        if (concertId != null) {
            categoryRequest.setConcertId(concertId);
        }
        model.addAttribute("categoryRequest", categoryRequest);

        return "admin/ticket-categories";
    }

    @PostMapping
    public String createCategory(@ModelAttribute("categoryRequest") @Valid TicketCategoryCreateRequest request,
                                 BindingResult bindingResult,
                                 Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("concerts", concertService.getAllConcerts());
            model.addAttribute("selectedConcertId", request.getConcertId());
            if (request.getConcertId() != null) {
                model.addAttribute("categories", ticketCategoryService.getCategoriesByConcertId(request.getConcertId()));
            }
            return "admin/ticket-categories";
        }

        try {
            ticketCategoryService.createTicketCategory(request);
            return "redirect:/admin/ticket-categories?concertId=" + request.getConcertId() + "&success";
        } catch (AppException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("concerts", concertService.getAllConcerts());
            model.addAttribute("selectedConcertId", request.getConcertId());
            if (request.getConcertId() != null) {
                model.addAttribute("categories", ticketCategoryService.getCategoriesByConcertId(request.getConcertId()));
            }
            return "admin/ticket-categories";
        }
    }
}
