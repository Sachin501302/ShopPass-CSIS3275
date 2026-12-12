package com.shoppass.service;

import com.shoppass.model.*;
import com.shoppass.repo.BayRepository;
import com.shoppass.repo.BookingRepository;
import com.shoppass.repo.CertificationRepository;
import com.shoppass.repo.UserAccountRepository;
import com.shoppass.web.ApiException;
import com.shoppass.web.dto.Dtos.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class CertificationService {

    private final CertificationRepository certifications;
    private final UserAccountRepository users;
    private final BookingRepository bookings;
    private final BayRepository bays;
    private final NoticeService notices;

    public CertificationService(CertificationRepository certifications,
                                UserAccountRepository users,
                                BookingRepository bookings,
                                BayRepository bays,
                                NoticeService notices) {
        this.certifications = certifications;
        this.users = users;
        this.bookings = bookings;
        this.bays = bays;
        this.notices = notices;
    }

    @Transactional(readOnly = true)
    public List<CertificationDto> forMember(Long memberId) {
        return certifications.findByMemberIdOrderByExpiresOnAsc(memberId)
                .stream().map(CertificationDto::from).toList();
    }

    @Transactional(readOnly = true)
    public List<String> expiringWarnings(Long memberId) {
        LocalDate today = LocalDate.now();
        LocalDate limit = today.plusDays(14);
        List<String> warnings = new ArrayList<>();
        for (Certification c : certifications.findByMemberIdOrderByExpiresOnAsc(memberId)) {
            if (!c.isRevoked() && !c.getExpiresOn().isBefore(today) && !c.getExpiresOn().isAfter(limit)) {
                warnings.add(c.getCertificationType() + " expires on " + c.getExpiresOn());
            }
        }
        return warnings;
    }

    @Transactional
    public CertificationDto grant(GrantCertRequest request, UserAccount supervisor) {
        if (request.expiresOn().isBefore(LocalDate.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Expiry date must be today or a future date.");
        }
        UserAccount member = users.findById(request.memberId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Member not found."));
        if (member.getRole() != Role.MEMBER) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Certifications are granted to members only.");
        }
        Certification cert = new Certification();
        cert.setMember(member);
        cert.setCertificationType(request.certificationType().trim());
        cert.setGrantedOn(LocalDate.now());
        cert.setExpiresOn(request.expiresOn());
        cert.setGrantedBy(supervisor);
        certifications.save(cert);
        return CertificationDto.from(cert);
    }

    @Transactional
    public CertificationDto revoke(Long certId, String reason) {
        Certification cert = certifications.findById(certId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Certification not found."));
        cert.setRevoked(true);
        cert.setRevokeReason(reason.trim());

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        List<Booking> future = bookings.findByMemberIdAndStatusAndStartAtAfter(
                cert.getMember().getId(), BookingStatus.CONFIRMED, LocalDateTime.now());
        for (Booking booking : future) {
            Bay bay = bays.findByIdWithTools(booking.getBay().getId()).orElse(booking.getBay());
            List<String> missing = missingClearance(booking.getMember(), bay,
                    booking.getStartAt(), booking.getEndAt());
            if (missing.stream().anyMatch(m -> m.toLowerCase().startsWith(cert.getCertificationType().toLowerCase()))) {
                booking.setStatus(BookingStatus.CANCELLED);
                booking.setCancelReason("Certification revoked: " + cert.getCertificationType());
                notices.notify(booking.getMember(),
                        "Your booking for " + booking.getBay().getName() + " ("
                                + booking.getStartAt().format(fmt) + " – "
                                + booking.getEndAt().format(fmt)
                                + ") was cancelled because " + cert.getCertificationType()
                                + " was revoked. " + reason.trim());
            }
        }
        return CertificationDto.from(cert);
    }

    public List<String> missingClearance(UserAccount member, Bay bay, LocalDateTime start, LocalDateTime end) {
        Set<String> required = new LinkedHashSet<>();
        for (Tool tool : bay.getTools()) {
            required.add(tool.getRequiredCertificationType());
        }
        if (required.isEmpty()) {
            return List.of();
        }

        Set<LocalDate> dates = new LinkedHashSet<>();
        LocalDate d = start.toLocalDate();
        LocalDate endDate = end.toLocalDate();
        // Session that ends exactly at midnight still only touches the start date for clearance
        // if end is 00:00 next day and length > 0, it touches both — use dates until day of (end-1ns)
        LocalDate last = end.toLocalTime().equals(java.time.LocalTime.MIDNIGHT) && end.isAfter(start)
                ? endDate.minusDays(1)
                : endDate;
        if (last.isBefore(d)) {
            last = d;
        }
        while (!d.isAfter(last)) {
            dates.add(d);
            d = d.plusDays(1);
        }

        List<Certification> owned = certifications.findByMemberIdOrderByExpiresOnAsc(member.getId());
        List<String> missing = new ArrayList<>();
        for (String type : required) {
            for (LocalDate date : dates) {
                boolean ok = owned.stream().anyMatch(c ->
                        c.getCertificationType().equalsIgnoreCase(type)
                                && c.statusOn(date) == CertStatus.VALID);
                if (!ok) {
                    Certification match = owned.stream()
                            .filter(c -> c.getCertificationType().equalsIgnoreCase(type))
                            .findFirst().orElse(null);
                    if (match == null) {
                        missing.add(type);
                    } else {
                        missing.add(type + " (" + match.statusOn(date).name().toLowerCase() + ")");
                    }
                    break;
                }
            }
        }
        return missing;
    }

    public boolean clearanceStillValid(Booking booking) {
        List<String> missing = missingClearance(booking.getMember(), booking.getBay(),
                booking.getStartAt(), booking.getEndAt());
        // For floor view "today", check validity as of now through booking end
        if (booking.getStartAt().toLocalDate().equals(LocalDate.now())
                || (!booking.getStartAt().isAfter(LocalDateTime.now()) && booking.getEndAt().isAfter(LocalDateTime.now()))) {
            missing = missingClearance(booking.getMember(), booking.getBay(),
                    LocalDateTime.now().isAfter(booking.getStartAt()) ? LocalDateTime.now() : booking.getStartAt(),
                    booking.getEndAt());
        }
        return missing.isEmpty();
    }
}
