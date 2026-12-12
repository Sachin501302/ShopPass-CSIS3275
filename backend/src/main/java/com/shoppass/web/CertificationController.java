package com.shoppass.web;

import com.shoppass.model.Role;
import com.shoppass.model.UserAccount;
import com.shoppass.security.AuthSupport;
import com.shoppass.service.CertificationService;
import com.shoppass.web.dto.Dtos.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/certifications")
public class CertificationController {

    private final CertificationService certificationService;
    private final AuthSupport auth;

    public CertificationController(CertificationService certificationService, AuthSupport auth) {
        this.certificationService = certificationService;
        this.auth = auth;
    }

    @GetMapping("/mine")
    public List<CertificationDto> mine() {
        UserAccount user = auth.requireUser();
        return certificationService.forMember(user.getId());
    }

    @GetMapping("/member/{memberId}")
    public List<CertificationDto> forMember(@PathVariable Long memberId) {
        auth.requireRole(Role.SUPERVISOR, Role.ADMINISTRATOR);
        return certificationService.forMember(memberId);
    }

    @PostMapping
    public CertificationDto grant(@Valid @RequestBody GrantCertRequest request) {
        auth.requireRole(Role.SUPERVISOR, Role.ADMINISTRATOR);
        return certificationService.grant(request, auth.requireUser());
    }

    @PostMapping("/{id}/revoke")
    public CertificationDto revoke(@PathVariable Long id, @Valid @RequestBody RevokeCertRequest request) {
        auth.requireRole(Role.SUPERVISOR, Role.ADMINISTRATOR);
        return certificationService.revoke(id, request.reason());
    }
}
