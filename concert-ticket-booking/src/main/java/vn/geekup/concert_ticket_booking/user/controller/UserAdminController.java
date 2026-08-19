package vn.geekup.concert_ticket_booking.user.controller;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import vn.geekup.concert_ticket_booking.common.exception.AppException;
import vn.geekup.concert_ticket_booking.user.dto.request.UserCreateRequest;
import vn.geekup.concert_ticket_booking.user.service.UserService;

@Controller
@RequestMapping("/admin/users")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserAdminController {

    UserService userService;

    @GetMapping
    public String listUsers(Model model) {
        model.addAttribute("users", userService.getUsers());
        model.addAttribute("userRequest", new UserCreateRequest());
        return "admin/users";
    }

    @PostMapping
    public String createUser(@ModelAttribute("userRequest") @Valid UserCreateRequest request,
                             BindingResult bindingResult,
                             Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("users", userService.getUsers());
            return "admin/users";
        }

        try {
            userService.createUser(request);
            return "redirect:/admin/users?success";
        } catch (AppException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("users", userService.getUsers());
            return "admin/users";
        }
    }
}
