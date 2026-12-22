package com.sums.university.controller;

import com.sums.university.dto.StudentForm;
import com.sums.university.entity.Student;
import com.sums.university.exception.StudentNotFoundException;
import com.sums.university.service.StudentService;
import com.sums.university.service.StudentPhotoService;

import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

import java.util.List;

@Controller
@RequestMapping("/students")
public class StudentController {

    private final StudentService service;
    private final StudentPhotoService photos;

    public StudentController(StudentService service, StudentPhotoService photos) {
        this.service = service;
        this.photos = photos;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public String list(
            @RequestParam(defaultValue = "") String keyword,
            Model model) {

        List<Student> students = service.getAllStudents(keyword);

        model.addAttribute("students", students);
        model.addAttribute("keyword", keyword);
        model.addAttribute("totalStudents", service.countStudents());

        return "students/list";
    }

    @GetMapping("/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String createForm(Model model) {
        model.addAttribute("studentForm", new StudentForm());
        model.addAttribute("pageTitle", "Add New Student");
        model.addAttribute("actionUrl", "/students");
        return "students/form";
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public String create(
            @Valid @ModelAttribute("studentForm") StudentForm form,
            BindingResult errors,
            Model model,
            RedirectAttributes redirect) {

        validateCode(form, null, errors);

        if (errors.hasErrors()) {
            setFormInfo(model, "Add New Student", "/students");
            return "students/form";
        }

        try {
            service.createStudent(form);
        } catch (DataIntegrityViolationException ex) {
            errors.rejectValue("studentCode", "duplicate", "Student code already exists.");
            setFormInfo(model, "Add New Student", "/students");
            return "students/form";
        }

        redirect.addFlashAttribute("success", "Student registered successfully!");
        return "redirect:/students";
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @academicAccess.canViewStudent(authentication, #id)")
    public String details(@PathVariable Long id, Model model) {
        model.addAttribute("student", service.getStudentById(id));
        return "students/details";
    }

    @GetMapping("/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String editForm(@PathVariable Long id, Model model) {
        Student student = service.getStudentById(id);

        model.addAttribute("studentForm", service.toForm(student));
        setEditFormInfo(model, id);

        return "students/form";
    }

    @PostMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("studentForm") StudentForm form,
            BindingResult errors,
            @RequestParam(value = "photoFile", required = false) MultipartFile photoFile,
            @RequestParam(value = "removePhoto", defaultValue = "false") boolean removePhoto,
            Model model,
            RedirectAttributes redirect) {

        service.getStudentById(id);
        validateCode(form, id, errors);

        if (errors.hasErrors()) {
            setEditFormInfo(model, id);
            return "students/form";
        }

        byte[] prepared = null;
        boolean selectedPhoto = photoFile != null && photos.selected(photoFile);
        if (selectedPhoto && removePhoto) {
            model.addAttribute("photoError", "Choose either a new photo or remove the current one.");
            setEditFormInfo(model, id);
            return "students/form";
        }
        if (selectedPhoto) {
            try {
                prepared = photos.prepare(photoFile);
            } catch (StudentPhotoService.InvalidPhotoException ex) {
                model.addAttribute("photoError", ex.getMessage());
                setEditFormInfo(model, id);
                return "students/form";
            }
        }

        try {
            service.updateStudent(id, form);
        } catch (DataIntegrityViolationException ex) {
            errors.rejectValue("studentCode", "duplicate", "Student code already exists.");
            setEditFormInfo(model, id);
            return "students/form";
        }

        try {
            if (prepared != null) photos.savePrepared(id, prepared);
            else if (removePhoto) photos.remove(id);
        } catch (IOException | RuntimeException ex) {
            redirect.addFlashAttribute("error", "Student details were saved, but the photo could not be changed.");
            return "redirect:/students/" + id + "/edit";
        }

        redirect.addFlashAttribute("success", "Student updated successfully!");
        return "redirect:/students";
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String delete(
            @PathVariable Long id,
            RedirectAttributes redirect) {

        try {
            service.deleteStudent(id);
            redirect.addFlashAttribute("success", "Student deleted successfully!");
        } catch (StudentNotFoundException ex) {
            redirect.addFlashAttribute("error", "Student was not found.");
        } catch (DataIntegrityViolationException ex) {
            redirect.addFlashAttribute("error",
                "Cannot delete this student because related academic records exist.");
        }

        return "redirect:/students";
    }

    @ExceptionHandler(StudentNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notFound(StudentNotFoundException ex, Model model) {
        model.addAttribute("errorMessage", ex.getMessage());
        return "students/error";
    }

    private void validateCode(StudentForm form, Long id, BindingResult errors) {
        if (form.getStudentCode() != null &&
                !form.getStudentCode().isBlank() &&
                service.codeExists(form.getStudentCode(), id)) {

            errors.rejectValue("studentCode", "duplicate", "Student code already exists.");
        }
    }

    private void setEditFormInfo(Model model, Long id) {
        model.addAttribute("photoStudentId", id);
        setFormInfo(model, "Edit Student", "/students/" + id);
    }

    private void setFormInfo(Model model, String title, String action) {
        model.addAttribute("pageTitle", title);
        model.addAttribute("actionUrl", action);
    }
}
