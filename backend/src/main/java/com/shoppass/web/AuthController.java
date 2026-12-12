package com.shoppass.web;

import com.shoppass.model.UserAccount;
import com.shoppass.security.AuthSupport;
import com.shoppass.service.AuthService;
import com.shoppass.service.CertificationService;
import com.shoppass.web.dto.Dtos.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final AuthSupport auth;
    private final CertificationService certifications;

    public AuthController(AuthService authService, AuthSupport auth, CertificationService certifications) {
        this.authService = authService;
        this.auth = auth;
        this.certifications = certifications;
    }

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public ProfileDto me() {
        UserAccount user = auth.requireUser();
        return authService.profile(user);
    }

    @GetMapping("/warnings")
    public Map<String, List<String>> warnings() {
        UserAccount user = auth.requireUser();
        return Map.of("warnings", certifications.expiringWarnings(user.getId()));
    }
}
