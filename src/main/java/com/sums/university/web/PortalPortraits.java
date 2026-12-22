package com.sums.university.web;

import com.sums.university.security.CustomUserDetails;
import com.sums.university.service.StudentPhotoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import java.util.Locale;

/** Illustrative portraits for the explicit local practice launch only, never real account photos. */
@Component
public final class PortalPortraits {
    private static final String ROOT = "/images/practice-portraits/";
    private final boolean enabled;
    private final StudentPhotoService photos;

    public PortalPortraits(@Value("${sums.practice.portraits:false}") boolean enabled,
                           StudentPhotoService photos) {
        this.enabled = enabled;
        this.photos = photos;
    }

    public String current() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) return null;
        if (authentication.getPrincipal() instanceof CustomUserDetails user && hasUpload(user.getStudentId())) {
            return photoUrl(user.getStudentId());
        }
        return account(authentication.getName());
    }

    public String account(String username) {
        if (!enabled || username == null) return null;
        String name = username.strip().toLowerCase(Locale.ROOT);
        if (name.matches("practice-faculty-[1-6]")) return ROOT + "faculty-" + name.charAt(name.length() - 1) + ".svg";
        return switch (name) {
            case "admin" -> ROOT + "admin.svg";
            case "lecturer" -> ROOT + "lecturer.svg";
            case "dara sok", "menghong" -> ROOT + "student-000.svg";
            default -> null;
        };
    }

    public boolean hasUpload(Long studentId) {
        return studentId != null && photos.hasPhoto(studentId);
    }

    public String student(Long studentId, String code) {
        return hasUpload(studentId) ? photoUrl(studentId) : student(code);
    }

    private String photoUrl(Long studentId) {
        return "/student-photos/" + studentId;
    }

    public String student(String code) {
        if (!enabled || code == null) return null;
        if ("SUMS001".equals(code)) return ROOT + "student-000.svg";
        if (!code.matches("AGU-P0[0-9]{2}")) return null;
        int index = Integer.parseInt(code.substring(5));
        return index >= 1 && index <= 24 ? ROOT + "student-" + code.substring(5) + ".svg" : null;
    }
}
