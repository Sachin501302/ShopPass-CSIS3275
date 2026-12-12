package com.shoppass.web;

import com.shoppass.model.Role;
import com.shoppass.model.UserAccount;
import com.shoppass.security.AuthSupport;
import com.shoppass.service.BookingService;
import com.shoppass.web.dto.Dtos.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final AuthSupport auth;

    public BookingController(BookingService bookingService, AuthSupport auth) {
        this.bookingService = bookingService;
        this.auth = auth;
    }

    @PostMapping
    public BookingDto create(@Valid @RequestBody BookingRequest request) {
        return bookingService.create(auth.requireUser(), request);
    }

    @GetMapping("/mine")
    public List<BookingDto> mine(@RequestParam(required = false, defaultValue = "all") String view) {
        return bookingService.mine(auth.requireUser(), view);
    }

    @PostMapping("/{id}/cancel")
    public BookingDto cancel(@PathVariable Long id) {
        return bookingService.cancelOwn(id, auth.requireUser());
    }

    @GetMapping("/floor")
    public List<BookingDto> floor() {
        auth.requireRole(Role.SUPERVISOR, Role.ADMINISTRATOR);
        return bookingService.floorToday();
    }
}
