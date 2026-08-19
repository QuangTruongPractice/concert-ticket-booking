package vn.geekup.concert_ticket_booking.concert.controller;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import vn.geekup.concert_ticket_booking.common.exception.AppException;
import vn.geekup.concert_ticket_booking.concert.dto.request.ConcertCreateRequest;
import vn.geekup.concert_ticket_booking.concert.enums.ConcertStatus;
import vn.geekup.concert_ticket_booking.concert.service.ConcertService;

@Controller
@RequestMapping("/admin/concerts")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ConcertAdminController {

    ConcertService concertService;

    @GetMapping
    public String listConcerts(Model model) {
        model.addAttribute("concerts", concertService.getAllConcerts());
        model.addAttribute("concertRequest", new ConcertCreateRequest());
        return "admin/concerts";
    }

    @PostMapping
    public String createConcert(@ModelAttribute("concertRequest") @Valid ConcertCreateRequest request,
                                BindingResult bindingResult,
                                Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("concerts", concertService.getAllConcerts());
            return "admin/concerts";
        }

        try {
            concertService.createConcert(request);
            return "redirect:/admin/concerts?success";
        } catch (AppException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("concerts", concertService.getAllConcerts());
            return "admin/concerts";
        }
    }

    @PostMapping("/{concertId}/publish")
    public String publishConcert(@PathVariable Long concertId) {
        concertService.publishConcert(concertId);
        return "redirect:/admin/concerts?published";
    }

    @GetMapping("/{concertId}/edit")
    public String showEditForm(@PathVariable Long concertId, Model model) {
        var concert = concertService.getConcertById(concertId);
        var updateRequest = vn.geekup.concert_ticket_booking.concert.dto.request.ConcertUpdateRequest.builder()
                .name(concert.getName())
                .venue(concert.getVenue())
                .description(concert.getDescription())
                .eventDate(concert.getEventDate())
                .status(concert.getStatus())
                .build();

        model.addAttribute("concerts", concertService.getAllConcerts());
        model.addAttribute("concertRequest", new ConcertCreateRequest());
        model.addAttribute("editConcertId", concertId);
        model.addAttribute("editRequest", updateRequest);
        model.addAttribute("statuses", ConcertStatus.values());
        return "admin/concerts";
    }

    @PostMapping("/{concertId}/edit")
    public String updateConcert(@PathVariable Long concertId,
                               @ModelAttribute("editRequest") vn.geekup.concert_ticket_booking.concert.dto.request.ConcertUpdateRequest request) {
        concertService.updateConcert(concertId, request);
        return "redirect:/admin/concerts?updated";
    }
}
