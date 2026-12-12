package com.shoppass.service;

import com.shoppass.model.*;
import com.shoppass.repo.BayRepository;
import com.shoppass.repo.BookingRepository;
import com.shoppass.web.ApiException;
import com.shoppass.web.dto.Dtos.BookingDto;
import com.shoppass.web.dto.Dtos.BookingRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookings;
    private final BayRepository bays;
    private final CertificationService certificationService;

    public BookingService(BookingRepository bookings,
                          BayRepository bays,
                          CertificationService certificationService) {
        this.bookings = bookings;
        this.bays = bays;
        this.certificationService = certificationService;
    }

    @Transactional
    public BookingDto create(UserAccount member, BookingRequest request) {
        if (member.getRole() != Role.MEMBER) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only members can reserve a bay.");
        }
        Bay bay = bays.findByIdWithTools(request.bayId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Bay not found."));

        LocalDateTime start = request.startAt();
        LocalDateTime end = request.endAt();
        LocalDateTime now = LocalDateTime.now();

        if (!end.isAfter(start)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "End time must be after start time.");
        }
        if (!start.isAfter(now)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Start time must be in the future.");
        }
        Duration length = Duration.between(start, end);
        if (length.isZero() || length.isNegative()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Session length must be greater than zero.");
        }
        if (length.compareTo(Duration.ofHours(3)) > 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Session length cannot exceed 3 hours.");
        }
        if (!bay.isActive()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "That bay is not available.");
        }
        if (bay.isBlocked()) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "That bay is blocked. Reason: " + bay.getBlockReason());
        }

        if (!bookings.findBayOverlaps(bay.getId(), start, end).isEmpty()) {
            throw new ApiException(HttpStatus.CONFLICT, "That bay is already reserved in that period.");
        }
        if (!bookings.findMemberOverlaps(member.getId(), start, end).isEmpty()) {
            throw new ApiException(HttpStatus.CONFLICT, "You already have a booking in that period.");
        }

        List<String> missing = certificationService.missingClearance(member, bay, start, end);
        if (!missing.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Missing or invalid clearance: " + String.join(", ", missing) + ".");
        }

        Booking booking = new Booking();
        booking.setMember(member);
        booking.setBay(bay);
        booking.setStartAt(start);
        booking.setEndAt(end);
        booking.setStatus(BookingStatus.CONFIRMED);
        bookings.save(booking);
        return BookingDto.from(booking, true);
    }

    @Transactional
    public BookingDto cancelOwn(Long bookingId, UserAccount member) {
        Booking booking = bookings.findById(bookingId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Booking not found."));
        if (!booking.getMember().getId().equals(member.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "That booking belongs to someone else.");
        }
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only a confirmed booking can be cancelled.");
        }
        if (!booking.getStartAt().isAfter(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only a future booking can be cancelled.");
        }
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancelReason("Cancelled by member");
        return BookingDto.from(booking, true);
    }

    @Transactional(readOnly = true)
    public List<BookingDto> mine(UserAccount member, String view) {
        LocalDateTime now = LocalDateTime.now();
        return bookings.findDetailedByMember(member.getId()).stream()
                .filter(b -> {
                    if ("past".equalsIgnoreCase(view)) {
                        return b.getEndAt().isBefore(now);
                    }
                    if ("upcoming".equalsIgnoreCase(view)) {
                        return !b.getEndAt().isBefore(now);
                    }
                    return true;
                })
                .sorted((a, b) -> {
                    boolean aUp = !a.getEndAt().isBefore(now) && a.getStatus() == BookingStatus.CONFIRMED;
                    boolean bUp = !b.getEndAt().isBefore(now) && b.getStatus() == BookingStatus.CONFIRMED;
                    if (aUp != bUp) return aUp ? -1 : 1;
                    return b.getStartAt().compareTo(a.getStartAt());
                })
                .map(b -> BookingDto.from(b, certificationService.clearanceStillValid(b)))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BookingDto> floorToday() {
        LocalDate today = LocalDate.now();
        LocalDateTime dayStart = today.atStartOfDay();
        LocalDateTime dayEnd = today.plusDays(1).atStartOfDay();
        return bookings.findFloorSchedule(dayStart, dayEnd).stream()
                .map(b -> BookingDto.from(b, certificationService.clearanceStillValid(b)))
                .toList();
    }

    @Transactional
    public void cancelFutureForMember(UserAccount member, String reason) {
        List<Booking> future = bookings.findByMemberIdAndStatusAndStartAtAfter(
                member.getId(), BookingStatus.CONFIRMED, LocalDateTime.now());
        for (Booking booking : future) {
            booking.setStatus(BookingStatus.CANCELLED);
            booking.setCancelReason(reason);
        }
    }
}
