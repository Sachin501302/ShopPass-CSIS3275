package com.shoppass.web;

import com.shoppass.model.Role;
import com.shoppass.model.UserAccount;
import com.shoppass.repo.UserAccountRepository;
import com.shoppass.security.AuthSupport;
import com.shoppass.service.AuthService;
import com.shoppass.service.BookingService;
import com.shoppass.service.NoticeService;
import com.shoppass.web.ApiException;
import com.shoppass.web.dto.Dtos.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AuthService authService;
    private final BookingService bookingService;
    private final NoticeService noticeService;
    private final UserAccountRepository users;
    private final AuthSupport auth;

    public AdminController(AuthService authService,
                           BookingService bookingService,
                           NoticeService noticeService,
                           UserAccountRepository users,
                           AuthSupport auth) {
        this.authService = authService;
        this.bookingService = bookingService;
        this.noticeService = noticeService;
        this.users = users;
        this.auth = auth;
    }

    @GetMapping("/users")
    public List<UserDto> users() {
        auth.requireRole(Role.ADMINISTRATOR);
        return authService.listUsers();
    }

    @GetMapping("/members")
    public List<UserDto> members(@RequestParam(required = false) String q) {
        auth.requireRole(Role.SUPERVISOR, Role.ADMINISTRATOR);
        return authService.searchMembers(q);
    }

    @PostMapping("/staff")
    public UserDto createStaff(@Valid @RequestBody CreateStaffRequest request) {
        auth.requireRole(Role.ADMINISTRATOR);
        return authService.createStaff(request);
    }

    @PostMapping("/users/{id}/deactivate")
    public UserDto deactivate(@PathVariable Long id) {
        auth.requireRole(Role.ADMINISTRATOR);
        UserAccount actor = auth.requireUser();
        UserAccount target = users.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));
        UserDto dto = authService.deactivate(id, actor.getId());
        if (target.getRole() == Role.MEMBER) {
            bookingService.cancelFutureForMember(target, "Account deactivated");
            noticeService.notify(target, "Your account was deactivated. Future bookings were cancelled.");
        }
        return dto;
    }
}
