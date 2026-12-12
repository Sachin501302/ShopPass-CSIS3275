package com.shoppass.service;

import com.shoppass.model.Role;
import com.shoppass.model.UserAccount;
import com.shoppass.repo.CertificationRepository;
import com.shoppass.repo.UserAccountRepository;
import com.shoppass.security.JwtService;
import com.shoppass.web.ApiException;
import com.shoppass.web.dto.Dtos.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class AuthService {

    private final UserAccountRepository users;
    private final CertificationRepository certifications;
    private final NoticeService notices;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthService(UserAccountRepository users,
                       CertificationRepository certifications,
                       NoticeService notices,
                       PasswordEncoder encoder,
                       JwtService jwtService) {
        this.users = users;
        this.certifications = certifications;
        this.notices = notices;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (!email.contains("@")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Enter a valid email address.");
        }
        if (request.password() == null || request.password().length() < 8) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Password must be at least 8 characters.");
        }
        if (request.name() == null || request.name().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Name is required.");
        }
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "That email is already registered.");
        }
        UserAccount user = new UserAccount();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPasswordHash(encoder.encode(request.password()));
        user.setRole(Role.MEMBER);
        users.save(user);
        return tokenFor(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        UserAccount user = users.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Sign-in was not recognized."));
        if (!user.isActive()) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "This account is inactive.");
        }
        if (!encoder.matches(request.password(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Sign-in was not recognized.");
        }
        return tokenFor(user);
    }

    @Transactional(readOnly = true)
    public ProfileDto profile(UserAccount user) {
        List<CertificationDto> certs = certifications.findByMemberIdOrderByExpiresOnAsc(user.getId())
                .stream().map(CertificationDto::from).toList();
        return new ProfileDto(UserDto.from(user), certs, notices.unreadCount(user.getId()));
    }

    @Transactional
    public UserDto createStaff(CreateStaffRequest request) {
        if (request.role() != Role.SUPERVISOR && request.role() != Role.ADMINISTRATOR) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Staff role must be SUPERVISOR or ADMINISTRATOR.");
        }
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "That email is already registered.");
        }
        UserAccount user = new UserAccount();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPasswordHash(encoder.encode(request.password()));
        user.setRole(request.role());
        users.save(user);
        return UserDto.from(user);
    }

    @Transactional
    public UserDto deactivate(Long userId, Long actorId) {
        if (userId.equals(actorId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You cannot deactivate the account you are using.");
        }
        UserAccount user = users.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));
        user.setActive(false);
        return UserDto.from(user);
    }

    @Transactional(readOnly = true)
    public List<UserDto> searchMembers(String q) {
        if (q == null || q.isBlank()) {
            return users.findByRole(Role.MEMBER).stream().map(UserDto::from).toList();
        }
        return users.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(q.trim(), q.trim())
                .stream()
                .filter(u -> u.getRole() == Role.MEMBER)
                .map(UserDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<UserDto> listUsers() {
        return users.findAll().stream().map(UserDto::from).toList();
    }

    private AuthResponse tokenFor(UserAccount user) {
        String token = jwtService.generate(user.getId(), user.getEmail(), user.getRole().name());
        return new AuthResponse(token, UserDto.from(user));
    }
}
