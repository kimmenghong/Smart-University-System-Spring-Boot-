package com.sums.university.security;

import com.sums.university.dto.auth.AuthenticatedUserDTO;
import com.sums.university.dto.auth.LecturerProfileDTO;
import com.sums.university.dto.auth.StudentProfileDTO;
import com.sums.university.entity.Student;
import com.sums.university.entity.User;
import com.sums.university.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Collections;
import java.util.Optional;

/**
 * Service to resolve verified identity and profile relationships
 * for the currently authenticated Spring Security session.
 */
@Service
public class CurrentUserService {

    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    public boolean isAuthenticated() {
        Authentication auth = getAuthentication();
        return auth != null && auth.isAuthenticated()
                && !"anonymousUser".equals(auth.getPrincipal());
    }

    public CustomUserDetails getCurrentUserDetails() {
        Authentication auth = getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CustomUserDetails cud) {
            return cud;
        }
        return null;
    }

    public Long getCurrentUserId() {
        CustomUserDetails cud = getCurrentUserDetails();
        return cud != null ? cud.getId() : null;
    }

    public String getCurrentUsername() {
        CustomUserDetails cud = getCurrentUserDetails();
        return cud != null ? cud.getUsername() : null;
    }

    public String getCurrentRoleName() {
        CustomUserDetails cud = getCurrentUserDetails();
        return cud != null ? cud.getRoleName() : null;
    }

    public Collection<? extends GrantedAuthority> getCurrentAuthorities() {
        Authentication auth = getAuthentication();
        return auth != null ? auth.getAuthorities() : Collections.emptyList();
    }

    public Long getCurrentStudentId() {
        CustomUserDetails cud = getCurrentUserDetails();
        if (cud != null && cud.getStudentId() != null) {
            return cud.getStudentId();
        }
        // Fallback to database lookup if user was recently linked during session
        return getCurrentUser()
                .map(User::getStudent)
                .map(Student::getId)
                .orElse(null);
    }

    public boolean isAdministrator() {
        return "ROLE_ADMIN".equals(getCurrentRoleName());
    }

    public boolean isLecturer() {
        return "ROLE_LECTURER".equals(getCurrentRoleName());
    }

    public boolean isStudent() {
        return "ROLE_STUDENT".equals(getCurrentRoleName());
    }

    public boolean isAccountEnabled() {
        CustomUserDetails cud = getCurrentUserDetails();
        return cud != null && cud.isEnabled();
    }

    public boolean isAccountNonLocked() {
        CustomUserDetails cud = getCurrentUserDetails();
        return cud != null && cud.isAccountNonLocked();
    }

    public boolean hasActiveProfileLink() {
        if (isStudent()) {
            return getCurrentStudentId() != null;
        }
        if (isLecturer() || isAdministrator()) {
            return true;
        }
        return false;
    }

    @Transactional(readOnly = true)
    public Optional<User> getCurrentUser() {
        Long id = getCurrentUserId();
        if (id == null) {
            return Optional.empty();
        }
        return userRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Student> getCurrentStudent() {
        return getCurrentUser().map(User::getStudent);
    }

    @Transactional(readOnly = true)
    public StudentProfileDTO getVerifiedStudentProfile() {
        Optional<User> userOpt = getCurrentUser();
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (user.getStudent() != null) {
                return new StudentProfileDTO(user.getStudent(), user);
            }
        }
        return null;
    }

    @Transactional(readOnly = true)
    public LecturerProfileDTO getVerifiedLecturerProfile() {
        Optional<User> userOpt = getCurrentUser();
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (user.getRole() != null && "ROLE_LECTURER".equals(user.getRole().getName())) {
                return new LecturerProfileDTO(user);
            }
        }
        return null;
    }

    @Transactional(readOnly = true)
    public AuthenticatedUserDTO getAuthenticatedUserDTO() {
        return getCurrentUser()
                .map(AuthenticatedUserDTO::new)
                .orElse(null);
    }
}
