package com.shoppass.web.dto;

import com.shoppass.model.*;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class Dtos {
    private Dtos() {}

    public record RegisterRequest(
            @NotBlank String name,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 8, message = "Password must be at least 8 characters.") String password
    ) {}

    public record LoginRequest(
            @NotBlank String email,
            @NotBlank String password
    ) {}

    public record AuthResponse(String token, UserDto user) {}

    public record UserDto(Long id, String name, String email, Role role, boolean active) {
        public static UserDto from(UserAccount u) {
            return new UserDto(u.getId(), u.getName(), u.getEmail(), u.getRole(), u.isActive());
        }
    }

    public record ToolDto(Long id, String name, String requiredCertificationType) {
        public static ToolDto from(Tool t) {
            return new ToolDto(t.getId(), t.getName(), t.getRequiredCertificationType());
        }
    }

    public record BayDto(Long id, String name, String location, boolean active, boolean blocked,
                         String blockReason, List<ToolDto> tools) {
        public static BayDto from(Bay b) {
            List<ToolDto> tools = b.getTools().stream().map(ToolDto::from).toList();
            return new BayDto(b.getId(), b.getName(), b.getLocation(), b.isActive(), b.isBlocked(),
                    b.getBlockReason(), tools);
        }
    }

    public record BayRequest(@NotBlank String name, @NotBlank String location) {}

    public record ToolRequest(
            @NotBlank String name,
            @NotBlank String requiredCertificationType
    ) {}

    public record CertificationDto(Long id, Long memberId, String memberName, String certificationType,
                                   LocalDate grantedOn, LocalDate expiresOn, CertStatus status,
                                   String revokeReason) {
        public static CertificationDto from(Certification c) {
            return new CertificationDto(
                    c.getId(),
                    c.getMember().getId(),
                    c.getMember().getName(),
                    c.getCertificationType(),
                    c.getGrantedOn(),
                    c.getExpiresOn(),
                    c.statusOn(LocalDate.now()),
                    c.getRevokeReason()
            );
        }
    }

    public record GrantCertRequest(
            @NotNull Long memberId,
            @NotBlank String certificationType,
            @NotNull LocalDate expiresOn
    ) {}

    public record RevokeCertRequest(@NotBlank String reason) {}

    public record BookingRequest(
            @NotNull Long bayId,
            @NotNull LocalDateTime startAt,
            @NotNull LocalDateTime endAt
    ) {}

    public record BookingDto(Long id, Long bayId, String bayName, Long memberId, String memberName,
                             LocalDateTime startAt, LocalDateTime endAt, BookingStatus status,
                             String cancelReason, boolean clearanceStillValid) {
        public static BookingDto from(Booking b, boolean clearanceStillValid) {
            return new BookingDto(
                    b.getId(),
                    b.getBay().getId(),
                    b.getBay().getName(),
                    b.getMember().getId(),
                    b.getMember().getName(),
                    b.getStartAt(),
                    b.getEndAt(),
                    b.getStatus(),
                    b.getCancelReason(),
                    clearanceStillValid
            );
        }
    }

    public record BlockRequest(@NotBlank String reason) {}

    public record CreateStaffRequest(
            @NotBlank String name,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 8) String password,
            @NotNull Role role
    ) {}

    public record NoticeDto(Long id, String message, boolean read, Instant createdAt) {
        public static NoticeDto from(Notice n) {
            return new NoticeDto(n.getId(), n.getMessage(), n.isReadFlag(), n.getCreatedAt());
        }
    }

    public record ProfileDto(UserDto user, List<CertificationDto> certifications, long unreadNotices) {}
}
