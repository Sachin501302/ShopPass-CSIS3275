package com.shoppass.web;

import com.shoppass.model.Role;
import com.shoppass.security.AuthSupport;
import com.shoppass.service.BayService;
import com.shoppass.web.dto.Dtos.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/bays")
public class BayController {

    private final BayService bayService;
    private final AuthSupport auth;

    public BayController(BayService bayService, AuthSupport auth) {
        this.bayService = bayService;
        this.auth = auth;
    }

    @GetMapping
    public List<BayDto> list(@RequestParam(required = false) String tool) {
        auth.requireUser();
        return bayService.listForMembers(tool);
    }

    @GetMapping("/all")
    public List<BayDto> all() {
        auth.requireRole(Role.ADMINISTRATOR, Role.SUPERVISOR);
        return bayService.listAll();
    }

    @PostMapping
    public BayDto create(@Valid @RequestBody BayRequest request) {
        auth.requireRole(Role.ADMINISTRATOR);
        return bayService.createBay(request);
    }

    @PutMapping("/{id}")
    public BayDto update(@PathVariable Long id, @Valid @RequestBody BayRequest request) {
        auth.requireRole(Role.ADMINISTRATOR);
        return bayService.updateBay(id, request);
    }

    @PatchMapping("/{id}/active")
    public BayDto setActive(@PathVariable Long id, @RequestParam boolean active) {
        auth.requireRole(Role.ADMINISTRATOR);
        return bayService.setActive(id, active);
    }

    @PostMapping("/{id}/tools")
    public ToolDto addTool(@PathVariable Long id, @Valid @RequestBody ToolRequest request) {
        auth.requireRole(Role.ADMINISTRATOR);
        return bayService.addTool(id, request);
    }

    @PostMapping("/{id}/block")
    public BayDto block(@PathVariable Long id, @Valid @RequestBody BlockRequest request) {
        auth.requireRole(Role.SUPERVISOR, Role.ADMINISTRATOR);
        return bayService.block(id, request.reason());
    }

    @PostMapping("/{id}/unblock")
    public BayDto unblock(@PathVariable Long id) {
        auth.requireRole(Role.SUPERVISOR, Role.ADMINISTRATOR);
        return bayService.unblock(id);
    }
}
