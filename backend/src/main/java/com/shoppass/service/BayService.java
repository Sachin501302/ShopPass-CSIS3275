package com.shoppass.service;

import com.shoppass.model.*;
import com.shoppass.repo.BayRepository;
import com.shoppass.repo.BookingRepository;
import com.shoppass.repo.ToolRepository;
import com.shoppass.web.ApiException;
import com.shoppass.web.dto.Dtos.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class BayService {

    private final BayRepository bays;
    private final ToolRepository tools;
    private final BookingRepository bookings;
    private final CertificationService certificationService;
    private final NoticeService notices;

    public BayService(BayRepository bays,
                      ToolRepository tools,
                      BookingRepository bookings,
                      CertificationService certificationService,
                      NoticeService notices) {
        this.bays = bays;
        this.tools = tools;
        this.bookings = bookings;
        this.certificationService = certificationService;
        this.notices = notices;
    }

    @Transactional(readOnly = true)
    public List<BayDto> listForMembers(String toolFilter) {
        List<Bay> list = bays.findActiveFiltered(toolFilter == null ? "" : toolFilter.trim());
        if (toolFilter != null && !toolFilter.isBlank() && list.isEmpty()) {
            return List.of();
        }
        return list.stream().map(BayDto::from).toList();
    }

    @Transactional(readOnly = true)
    public List<BayDto> listAll() {
        return bays.findAllWithTools().stream().map(BayDto::from).toList();
    }

    @Transactional
    public BayDto createBay(BayRequest request) {
        if (bays.existsByNameIgnoreCase(request.name().trim())) {
            throw new ApiException(HttpStatus.CONFLICT, "A bay with that name already exists.");
        }
        Bay bay = new Bay();
        bay.setName(request.name().trim());
        bay.setLocation(request.location().trim());
        bays.save(bay);
        return BayDto.from(bay);
    }

    @Transactional
    public BayDto updateBay(Long id, BayRequest request) {
        Bay bay = bays.findByIdWithTools(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Bay not found."));
        bays.findByNameIgnoreCase(request.name().trim()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new ApiException(HttpStatus.CONFLICT, "A bay with that name already exists.");
            }
        });
        bay.setName(request.name().trim());
        bay.setLocation(request.location().trim());
        return BayDto.from(bay);
    }

    @Transactional
    public BayDto setActive(Long id, boolean active) {
        Bay bay = bays.findByIdWithTools(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Bay not found."));
        bay.setActive(active);
        return BayDto.from(bay);
    }

    @Transactional
    public ToolDto addTool(Long bayId, ToolRequest request) {
        Bay bay = bays.findByIdWithTools(bayId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Bay not found."));
        Tool tool = new Tool();
        tool.setName(request.name().trim());
        tool.setRequiredCertificationType(request.requiredCertificationType().trim());
        tool.setBay(bay);
        bay.getTools().add(tool);
        tools.save(tool);

        // Re-check future bookings against new tool requirement
        List<Booking> future = bookings.findByBayIdAndStatusAndStartAtAfter(
                bayId, BookingStatus.CONFIRMED, LocalDateTime.now());
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (Booking booking : future) {
            List<String> missing = certificationService.missingClearance(booking.getMember(), bay, booking.getStartAt(), booking.getEndAt());
            if (!missing.isEmpty()) {
                booking.setStatus(BookingStatus.CANCELLED);
                booking.setCancelReason("New tool requires: " + String.join(", ", missing));
                notices.notify(booking.getMember(),
                        "Your booking for " + bay.getName() + " (" + booking.getStartAt().format(fmt)
                                + " – " + booking.getEndAt().format(fmt)
                                + ") was cancelled because a new tool requires: "
                                + String.join(", ", missing) + ".");
            }
        }
        return ToolDto.from(tool);
    }

    @Transactional
    public BayDto block(Long bayId, String reason) {
        Bay bay = bays.findByIdWithTools(bayId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Bay not found."));
        bay.setBlocked(true);
        bay.setBlockReason(reason.trim());
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        List<Booking> future = bookings.findByBayIdAndStatusAndStartAtAfter(
                bayId, BookingStatus.CONFIRMED, LocalDateTime.now());
        for (Booking booking : future) {
            booking.setStatus(BookingStatus.CANCELLED);
            booking.setCancelReason(reason.trim());
            notices.notify(booking.getMember(),
                    "Your booking for " + bay.getName() + " (" + booking.getStartAt().format(fmt)
                            + " – " + booking.getEndAt().format(fmt)
                            + ") was cancelled. Reason: " + reason.trim());
        }
        return BayDto.from(bay);
    }

    @Transactional
    public BayDto unblock(Long bayId) {
        Bay bay = bays.findByIdWithTools(bayId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Bay not found."));
        bay.setBlocked(false);
        bay.setBlockReason(null);
        return BayDto.from(bay);
    }
}
