package com.sums.university.controller;

import com.sums.university.dto.auth.AuthenticatedUserDTO;
import com.sums.university.security.CurrentUserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Global controller advice to inject authenticated user details into the Thymeleaf model across all controllers.
 */
@ControllerAdvice
public class GlobalControllerAdvice {

    private final CurrentUserService currentUserService;

    public GlobalControllerAdvice(CurrentUserService currentUserService) {
        this.currentUserService = currentUserService;
    }

    @ModelAttribute("currentUser")
    public AuthenticatedUserDTO populateCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            return null;
        }
        return currentUserService.getAuthenticatedUserDTO();
    }
}
