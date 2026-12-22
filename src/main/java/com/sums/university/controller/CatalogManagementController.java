package com.sums.university.controller;

import com.sums.university.dto.catalog.CatalogForms.*;
import com.sums.university.entity.ClassSection;
import com.sums.university.entity.Course;
import com.sums.university.entity.User;
import com.sums.university.repository.*;
import com.sums.university.service.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.dao.DataIntegrityViolationException;
import java.security.Principal;
import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

@Controller
public class CatalogManagementController {
    private final CourseRepository courses; private final ClassSectionRepository sections;
    private final UserRepository users; private final StudentRepository students;
    private final EnrollmentRepository enrollments; private final CatalogManagementService service;
    private final EnrollmentService enrollmentService;
    public CatalogManagementController(CourseRepository courses,ClassSectionRepository sections,UserRepository users,
            StudentRepository students,EnrollmentRepository enrollments,CatalogManagementService service,EnrollmentService enrollmentService) {
        this.courses=courses;this.sections=sections;this.users=users;this.students=students;this.enrollments=enrollments;this.service=service;this.enrollmentService=enrollmentService;
    }
    private String directory(Model model, String title, String nav, Map<String, Long> counts, String manageUrl, String description) {
        model.addAttribute("directoryTitle", title);
        model.addAttribute("activeNav", nav);
        model.addAttribute("values", counts.keySet().stream().toList());
        model.addAttribute("counts", counts);
        model.addAttribute("manageUrl", manageUrl);
        model.addAttribute("directoryHelp", description);
        return "catalog/directory";
    }

    @GetMapping("/departments") @PreAuthorize("hasAnyRole('ADMIN','LECTURER','STUDENT')")
    public String departments(Model model) {
        var counts = new TreeMap<String, Long>(String.CASE_INSENSITIVE_ORDER);
        for (Course course : courses.findAll()) {
            if (course.getDepartment() != null && !course.getDepartment().isBlank()) {
                counts.merge(course.getDepartment().trim(), 1L, Long::sum);
            }
        }
        return directory(model, "Departments", "departments", counts, "/courses",
                "Browse the academic departments represented in the course catalog.");
    }

    @GetMapping("/academic-years") @PreAuthorize("hasRole('ADMIN')")
    public String academicYears(Model model) {
        var counts = new TreeMap<String, Long>(Comparator.reverseOrder());
        for (ClassSection section : sections.findAll()) {
            if (section.getAcademicYear() != null && !section.getAcademicYear().isBlank()) {
                counts.merge(section.getAcademicYear(), 1L, Long::sum);
            }
        }
        return directory(model, "Academic years", "academic-years", counts, "/sections",
                "See which academic years have class offerings and how many sections each year contains.");
    }

    @GetMapping("/semesters") @PreAuthorize("hasRole('ADMIN')")
    public String semesters(Model model) {
        var counts = new TreeMap<String, Long>(Comparator.reverseOrder());
        for (ClassSection section : sections.findAll()) {
            if (section.getAcademicYear() != null && !section.getAcademicYear().isBlank()
                    && section.getSemester() != null && !section.getSemester().isBlank()) {
                counts.merge(section.getAcademicYear() + " / " + section.getSemester(), 1L, Long::sum);
            }
        }
        return directory(model, "Semesters", "semesters", counts, "/sections",
                "Browse semester offerings by academic year. Terms reflect the class sections on record.");
    }

    @GetMapping("/lecturers") @PreAuthorize("hasAnyRole('ADMIN','LECTURER','STUDENT')")
    public String lecturers(Model model) {
        var lecturers = users.findByRoleName("ROLE_LECTURER").stream()
                .sorted(Comparator.comparing(User::getFullName, String.CASE_INSENSITIVE_ORDER)).toList();
        var teachingAreas = new java.util.HashMap<Long, TreeSet<String>>();
        var sectionCounts = new java.util.HashMap<Long, Integer>();
        for (ClassSection section : sections.findAllWithDetails()) {
            if (section.getLecturer() == null) continue;
            long lecturerId = section.getLecturer().getId();
            sectionCounts.merge(lecturerId, 1, Integer::sum);
            String department = section.getCourse().getDepartment();
            if (department != null && !department.isBlank()) {
                teachingAreas.computeIfAbsent(lecturerId, ignored -> new TreeSet<>()).add(department.trim());
            }
        }
        var lecturerAreas = new java.util.HashMap<Long, String>();
        teachingAreas.forEach((id, areas) -> lecturerAreas.put(id, String.join(", ", areas)));
        model.addAttribute("lecturers", lecturers);
        model.addAttribute("lecturerAreas", lecturerAreas);
        model.addAttribute("lecturerSections", sectionCounts);
        model.addAttribute("activeNav", "lecturers");
        return "catalog/lecturers";
    }

    @GetMapping({"/courses","/classes"}) @PreAuthorize("hasAnyRole('ADMIN','LECTURER','STUDENT')")
    public String courses(@RequestParam(defaultValue="") String keyword, Model model) {
        String search = keyword.trim();
        var results = search.isBlank() ? courses.findAll() : courses.searchCourses(search);
        model.addAttribute("courses", results.stream()
                .sorted(Comparator.comparing(Course::getCode, String.CASE_INSENSITIVE_ORDER)).toList());
        model.addAttribute("keyword", search);
        model.addAttribute("activeNav", "courses");
        return "catalog/courses";
    }
    @GetMapping("/courses/new") @PreAuthorize("hasRole('ADMIN')")
    public String newCourse(Model model) {model.addAttribute("courseForm",new CourseForm(null,"","",3,"",""));return "catalog/course-form";}
    @GetMapping("/courses/{id}/edit") @PreAuthorize("hasRole('ADMIN')")
    public String editCourse(@PathVariable Long id,Model model) {
        var c=courses.findById(id).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
        model.addAttribute("courseForm",new CourseForm(c.getId(),c.getCode(),c.getTitle(),c.getCredits(),c.getDepartment(),c.getDescription()));return "catalog/course-form";
    }
    @PostMapping("/courses/save") @PreAuthorize("hasRole('ADMIN')")
    public String saveCourse(@Valid @ModelAttribute("courseForm") CourseForm form,BindingResult errors,RedirectAttributes flash) {
        if(errors.hasErrors())return "catalog/course-form";
        try {service.saveCourse(form);}catch(IllegalArgumentException e){errors.reject("invalid",e.getMessage());return "catalog/course-form";}
        catch(DataIntegrityViolationException e){errors.reject("conflict","Course code conflicts with an existing record.");return "catalog/course-form";}
        flash.addFlashAttribute("successMessage","Course saved.");return "redirect:/courses";
    }
    @GetMapping("/sections") @PreAuthorize("hasRole('ADMIN')")
    public String sections(Model model){model.addAttribute("sections",sections.findAllWithDetails());model.addAttribute("activeNav","sections");return "catalog/sections";}
    private void choices(Model model){model.addAttribute("courses",courses.findAll());model.addAttribute("lecturers",users.findByRoleName("ROLE_LECTURER"));}
    @GetMapping("/sections/new") @PreAuthorize("hasRole('ADMIN')")
    public String newSection(Model model){choices(model);model.addAttribute("sectionForm",new SectionForm(null,null,null,"","","",30,""));return "catalog/section-form";}
    @GetMapping("/sections/{id}/edit") @PreAuthorize("hasRole('ADMIN')")
    public String editSection(@PathVariable Long id,Model model){
        var s=sections.findByIdWithDetails(id).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));choices(model);
        model.addAttribute("sectionForm",new SectionForm(s.getId(),s.getCourse().getId(),s.getLecturer()==null?null:s.getLecturer().getId(),s.getSectionCode(),s.getAcademicYear(),s.getSemester(),s.getCapacity(),s.getClassroom()));return "catalog/section-form";
    }
    @PostMapping("/sections/save") @PreAuthorize("hasRole('ADMIN')")
    public String saveSection(@Valid @ModelAttribute("sectionForm") SectionForm form,BindingResult errors,Model model,RedirectAttributes flash){
        choices(model);if(errors.hasErrors())return "catalog/section-form";
        try{service.saveSection(form);}catch(IllegalArgumentException e){errors.reject("invalid",e.getMessage());return "catalog/section-form";}
        catch(DataIntegrityViolationException e){errors.reject("conflict","Section conflicts with existing academic records.");return "catalog/section-form";}
        flash.addFlashAttribute("successMessage","Class section saved.");return "redirect:/sections";
    }
    @PostMapping("/courses/{id}/delete") @PreAuthorize("hasRole('ADMIN')")
    public String deleteCourse(@PathVariable Long id,RedirectAttributes flash){try{service.deleteCourse(id);flash.addFlashAttribute("successMessage","Unreferenced course deleted.");}catch(IllegalArgumentException|DataIntegrityViolationException e){flash.addFlashAttribute("errorMessage","Course could not be deleted. Preserve referenced academic records.");}return "redirect:/courses";}
    @PostMapping("/sections/{id}/delete") @PreAuthorize("hasRole('ADMIN')")
    public String deleteSection(@PathVariable Long id,RedirectAttributes flash){try{service.deleteSection(id);flash.addFlashAttribute("successMessage","Unreferenced section deleted.");}catch(IllegalArgumentException|DataIntegrityViolationException e){flash.addFlashAttribute("errorMessage","Section could not be deleted. Preserve referenced academic records.");}return "redirect:/sections";}
    @GetMapping("/enrollments") @PreAuthorize("hasRole('ADMIN')")
    public String enrollments(Model model){model.addAttribute("enrollments",enrollments.findCatalogRecords());model.addAttribute("students",students.findAll());model.addAttribute("sections",sections.findAllWithDetails());model.addAttribute("activeNav","enrollments");if(!model.containsAttribute("enrollmentForm"))model.addAttribute("enrollmentForm",new EnrollmentForm(null,null));return "catalog/enrollments";}
    @PostMapping("/enrollments/save") @PreAuthorize("hasRole('ADMIN')")
    public String enroll(@Valid @ModelAttribute("enrollmentForm") EnrollmentForm form,BindingResult errors,Model model,Principal principal,RedirectAttributes flash){
        if(errors.hasErrors())return enrollments(model);
        try{enrollmentService.enrollStudent(form.studentId(),form.classSectionId(),principal.getName());}
        catch(IllegalArgumentException|IllegalStateException e){errors.reject("invalid",e.getMessage());return enrollments(model);}
        catch(DataIntegrityViolationException e){errors.reject("conflict","Enrollment conflicts with an existing record.");return enrollments(model);}
        flash.addFlashAttribute("successMessage","Student enrolled.");return "redirect:/enrollments";
    }
    @PostMapping("/enrollments/{id}/drop") @PreAuthorize("hasRole('ADMIN')")
    public String drop(@PathVariable Long id,Principal principal,RedirectAttributes flash){enrollmentService.dropEnrollment(id,principal.getName());flash.addFlashAttribute("successMessage","Enrollment marked dropped; history retained.");return "redirect:/enrollments";}
}
