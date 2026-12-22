package com.sums.university.controller;

import com.sums.university.dto.classroom.ClassroomForm;
import com.sums.university.entity.Classroom;
import com.sums.university.entity.RoomType;
import com.sums.university.security.CurrentUserService;
import com.sums.university.service.ClassroomService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/classrooms")
@PreAuthorize("hasRole('ADMIN')")
public class ClassroomController {

    private final ClassroomService classroomService;
    private final CurrentUserService currentUserService;

    public ClassroomController(ClassroomService classroomService,
                               CurrentUserService currentUserService) {
        this.classroomService = classroomService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public String listClassrooms(Model model) {
        model.addAttribute("classrooms", classroomService.getAllClassrooms());
        model.addAttribute("activeNav", "classrooms");
        model.addAttribute("pageTitle", "Classroom Directory & Capacity");
        return "classrooms/list";
    }

    @GetMapping("/new")
    public String newClassroomForm(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new ClassroomForm());
        }
        model.addAttribute("roomTypes", RoomType.values());
        model.addAttribute("isEdit", false);
        model.addAttribute("activeNav", "classrooms");
        model.addAttribute("pageTitle", "Register New Classroom");
        return "classrooms/form";
    }

    @PostMapping
    public String createClassroom(@Valid @ModelAttribute("form") ClassroomForm form,
                                  BindingResult bindingResult,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("roomTypes", RoomType.values());
            model.addAttribute("isEdit", false);
            model.addAttribute("activeNav", "classrooms");
            model.addAttribute("pageTitle", "Register New Classroom");
            return "classrooms/form";
        }

        try {
            classroomService.createClassroom(form, currentUserService.getCurrentUsername());
            redirectAttributes.addFlashAttribute("successMessage", "Classroom " + form.getRoomCode() + " created successfully.");
            return "redirect:/admin/classrooms";
        } catch (Exception ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("roomTypes", RoomType.values());
            model.addAttribute("isEdit", false);
            model.addAttribute("activeNav", "classrooms");
            model.addAttribute("pageTitle", "Register New Classroom");
            return "classrooms/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editClassroomForm(@PathVariable Long id, Model model) {
        Classroom classroom = classroomService.getClassroomById(id);
        model.addAttribute("form", new ClassroomForm(classroom));
        model.addAttribute("roomTypes", RoomType.values());
        model.addAttribute("isEdit", true);
        model.addAttribute("classroomId", id);
        model.addAttribute("activeNav", "classrooms");
        model.addAttribute("pageTitle", "Edit Classroom: " + classroom.getFullDisplayName());
        return "classrooms/form";
    }

    @PostMapping("/{id}/edit")
    public String updateClassroom(@PathVariable Long id,
                                  @Valid @ModelAttribute("form") ClassroomForm form,
                                  BindingResult bindingResult,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("roomTypes", RoomType.values());
            model.addAttribute("isEdit", true);
            model.addAttribute("classroomId", id);
            model.addAttribute("activeNav", "classrooms");
            model.addAttribute("pageTitle", "Edit Classroom");
            return "classrooms/form";
        }

        try {
            classroomService.updateClassroom(id, form, currentUserService.getCurrentUsername());
            redirectAttributes.addFlashAttribute("successMessage", "Classroom " + form.getRoomCode() + " updated successfully.");
            return "redirect:/admin/classrooms";
        } catch (Exception ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("roomTypes", RoomType.values());
            model.addAttribute("isEdit", true);
            model.addAttribute("classroomId", id);
            model.addAttribute("activeNav", "classrooms");
            model.addAttribute("pageTitle", "Edit Classroom");
            return "classrooms/form";
        }
    }

    @PostMapping("/{id}/toggle")
    public String toggleStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            classroomService.toggleClassroomActive(id, currentUserService.getCurrentUsername());
            redirectAttributes.addFlashAttribute("successMessage", "Classroom status updated.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/classrooms";
    }
}
