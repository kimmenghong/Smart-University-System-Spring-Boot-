package com.sums.university.controller;

import com.sums.university.dto.account.AccountForm;
import com.sums.university.dto.account.AccountSummaryDTO;
import com.sums.university.entity.Role;
import com.sums.university.entity.Student;
import com.sums.university.repository.RoleRepository;
import com.sums.university.repository.StudentRepository;
import com.sums.university.security.CurrentUserService;
import com.sums.university.security.CustomUserDetails;
import com.sums.university.service.UserManagementService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final UserManagementService userManagementService;
    private final RoleRepository roleRepository;
    private final StudentRepository studentRepository;
    private final CurrentUserService currentUserService;

    public AdminUserController(UserManagementService userManagementService,
                               RoleRepository roleRepository,
                               StudentRepository studentRepository,
                               CurrentUserService currentUserService) {
        this.userManagementService = userManagementService;
        this.roleRepository = roleRepository;
        this.studentRepository = studentRepository;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public String listUsers(@RequestParam(value = "query", required = false) String query,
                            @RequestParam(value = "role", required = false) String role,
                            @RequestParam(value = "page", defaultValue = "0") int page,
                            @RequestParam(value = "size", defaultValue = "10") int size,
                            Model model) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), Sort.by("id").descending());
        Page<AccountSummaryDTO> userPage = userManagementService.searchUsers(query, role, pageable);
        List<Role> roles = roleRepository.findAll();

        model.addAttribute("userPage", userPage);
        model.addAttribute("users", userPage.getContent());
        model.addAttribute("roles", roles);
        model.addAttribute("query", query != null ? query : "");
        model.addAttribute("selectedRole", role != null ? role : "ALL");
        model.addAttribute("currentUser", currentUserService.getCurrentUserDetails());
        model.addAttribute("activeNav", "users");

        return "admin/users/list";
    }

    @GetMapping("/new")
    public String showCreateUserForm(Model model) {
        if (!model.containsAttribute("accountForm")) {
            model.addAttribute("accountForm", new AccountForm());
        }
        populateFormReferenceData(model);
        model.addAttribute("isEdit", false);
        model.addAttribute("activeNav", "users");
        return "admin/users/form";
    }

    @PostMapping
    public String processCreateUser(@Valid @ModelAttribute("accountForm") AccountForm form,
                                    BindingResult bindingResult,
                                    RedirectAttributes redirectAttributes,
                                    Model model) {
        if (bindingResult.hasErrors()) {
            populateFormReferenceData(model);
            model.addAttribute("isEdit", false);
            model.addAttribute("activeNav", "users");
            return "admin/users/form";
        }

        String adminUsername = currentUserService.getCurrentUsername();
        try {
            AccountSummaryDTO created = userManagementService.createUser(form, adminUsername);
            redirectAttributes.addFlashAttribute("successMessage",
                    "User account '" + created.getUsername() + "' created successfully with role " + created.getRoleName() + ".");
            return "redirect:/admin/users";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            populateFormReferenceData(model);
            model.addAttribute("isEdit", false);
            model.addAttribute("activeNav", "users");
            return "admin/users/form";
        }
    }

    @GetMapping("/{id}")
    public String viewUserDetails(@PathVariable("id") Long id, Model model) {
        AccountSummaryDTO user = userManagementService.getUserSummaryById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + id));

        model.addAttribute("user", user);
        model.addAttribute("currentUser", currentUserService.getCurrentUserDetails());
        model.addAttribute("activeNav", "users");
        return "admin/users/details";
    }

    @GetMapping("/{id}/edit")
    public String showEditUserForm(@PathVariable("id") Long id, Model model) {
        AccountForm form = userManagementService.getAccountFormById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + id));

        model.addAttribute("accountForm", form);
        populateFormReferenceData(model);
        model.addAttribute("isEdit", true);
        model.addAttribute("activeNav", "users");
        return "admin/users/form";
    }

    @PostMapping("/{id}")
    public String processUpdateUser(@PathVariable("id") Long id,
                                    @Valid @ModelAttribute("accountForm") AccountForm form,
                                    BindingResult bindingResult,
                                    RedirectAttributes redirectAttributes,
                                    Model model) {
        if (bindingResult.hasErrors()) {
            form.setId(id);
            populateFormReferenceData(model);
            model.addAttribute("isEdit", true);
            model.addAttribute("activeNav", "users");
            return "admin/users/form";
        }

        String adminUsername = currentUserService.getCurrentUsername();
        try {
            AccountSummaryDTO updated = userManagementService.updateUser(id, form, adminUsername);
            redirectAttributes.addFlashAttribute("successMessage",
                    "User account '" + updated.getUsername() + "' updated successfully.");
            return "redirect:/admin/users/" + id;
        } catch (IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("errorMessage", e.getMessage());
            form.setId(id);
            populateFormReferenceData(model);
            model.addAttribute("isEdit", true);
            model.addAttribute("activeNav", "users");
            return "admin/users/form";
        }
    }

    @PostMapping("/{id}/enable")
    public String enableUser(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        Long currentAdminId = currentUserService.getCurrentUserId();
        String adminUsername = currentUserService.getCurrentUsername();

        try {
            userManagementService.enableUser(id, currentAdminId, adminUsername);
            redirectAttributes.addFlashAttribute("successMessage", "User account successfully enabled.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/disable")
    public String disableUser(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        Long currentAdminId = currentUserService.getCurrentUserId();
        String adminUsername = currentUserService.getCurrentUsername();

        try {
            userManagementService.disableUser(id, currentAdminId, adminUsername);
            redirectAttributes.addFlashAttribute("successMessage", "User account successfully disabled.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/lock")
    public String lockUser(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        Long currentAdminId = currentUserService.getCurrentUserId();
        String adminUsername = currentUserService.getCurrentUsername();

        try {
            userManagementService.lockUser(id, currentAdminId, adminUsername);
            redirectAttributes.addFlashAttribute("successMessage", "User account successfully locked.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/unlock")
    public String unlockUser(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        Long currentAdminId = currentUserService.getCurrentUserId();
        String adminUsername = currentUserService.getCurrentUsername();

        try {
            userManagementService.unlockUser(id, currentAdminId, adminUsername);
            redirectAttributes.addFlashAttribute("successMessage", "User account successfully unlocked.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    private void populateFormReferenceData(Model model) {
        List<Role> roles = roleRepository.findAll();
        List<Student> students = studentRepository.findAll();
        model.addAttribute("roles", roles);
        model.addAttribute("students", students);
        model.addAttribute("currentUser", currentUserService.getCurrentUserDetails());
    }
}
