package com.shoppass.security;

import com.shoppass.model.Role;
import com.shoppass.model.UserAccount;
import com.shoppass.repo.UserAccountRepository;
import com.shoppass.web.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class AuthSupport {

    private final UserAccountRepository users;

    public AuthSupport(UserAccountRepository users) {
        this.users = users;
    }

    public UserPrincipal requirePrincipal() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserPrincipal principal)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Please sign in.");
        }
        return principal;
    }

    public UserAccount requireUser() {
        UserPrincipal principal = requirePrincipal();
        return users.findById(principal.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Please sign in."));
    }

    public void requireRole(Role... roles) {
        UserPrincipal principal = requirePrincipal();
        for (Role role : roles) {
            if (principal.getRole() == role) {
                return;
            }
        }
        throw new ApiException(HttpStatus.FORBIDDEN, "You are not allowed to do that.");
    }
}
