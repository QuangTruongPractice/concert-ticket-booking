package vn.geekup.concert_ticket_booking.ticketcategory.controller;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import vn.geekup.concert_ticket_booking.common.dto.response.ApiResponse;
import vn.geekup.concert_ticket_booking.ticketcategory.dto.request.TicketCategoryCreateRequest;
import vn.geekup.concert_ticket_booking.ticketcategory.dto.response.TicketCategoryResponse;
import vn.geekup.concert_ticket_booking.ticketcategory.service.TicketCategoryService;

import java.util.List;

@RestController
@RequestMapping("/ticket-categories")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TicketCategoryController {

    TicketCategoryService ticketCategoryService;

    // Public API: Lấy các loại vé theo concertId
    @GetMapping("/concert/{concertId}")
    public ApiResponse<List<TicketCategoryResponse>> getCategoriesByConcertId(@PathVariable Long concertId) {
        return ApiResponse.success(ticketCategoryService.getCategoriesByConcertId(concertId));
    }

    // Public API: Lấy chi tiết loại vé theo ID
    @GetMapping("/{id}")
    public ApiResponse<TicketCategoryResponse> getCategoryById(@PathVariable Long id) {
        return ApiResponse.success(ticketCategoryService.getCategoryById(id));
    }

    // OPS API: Tạo loại vé mới cho concert
    @PostMapping
    @PreAuthorize("hasRole('OPS')")
    public ApiResponse<TicketCategoryResponse> createTicketCategory(@RequestBody @Valid TicketCategoryCreateRequest request) {
        return ApiResponse.success(ticketCategoryService.createTicketCategory(request));
    }
}
