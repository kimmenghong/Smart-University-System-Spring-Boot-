package com.sums.university.service;

import com.sums.university.dto.catalog.CatalogForms.*;
import com.sums.university.entity.*;
import com.sums.university.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.Objects;

@Service
@org.springframework.validation.annotation.Validated
@Transactional
@PreAuthorize("hasRole('ADMIN')")
public class CatalogManagementService {
    private final CourseRepository courses;
    private final ClassSectionRepository sections;
    private final UserRepository users;
    private final EnrollmentRepository enrollments;
    public CatalogManagementService(CourseRepository courses, ClassSectionRepository sections,
            UserRepository users, EnrollmentRepository enrollments) {
        this.courses=courses; this.sections=sections; this.users=users; this.enrollments=enrollments;
    }
    public Course saveCourse(@jakarta.validation.Valid CourseForm form) {
        Course c=form.id()==null ? new Course() : courses.findById(form.id()).orElseThrow(() -> new IllegalArgumentException("Course not found."));
        courses.findByCodeIgnoreCase(form.code().trim()).filter(other -> !Objects.equals(other.getId(), c.getId()))
                .ifPresent(other -> {throw new IllegalArgumentException("Course code already exists.");});
        // Credits affect historical GPA; changing a course already used by a section requires a reviewed correction.
        if (c.getId()!=null && !Objects.equals(c.getCredits(),form.credits()) && !sections.findByCourseIdOrderByIdAsc(c.getId()).isEmpty())
            throw new IllegalArgumentException("Credits cannot change while this course has class sections. Preserve historical results.");
        c.setCode(form.code().trim()); c.setTitle(form.title().trim()); c.setCredits(form.credits());
        c.setDepartment(form.department()==null ? null : form.department().trim()); c.setDescription(form.description());
        return courses.saveAndFlush(c);
    }
    public ClassSection saveSection(@jakarta.validation.Valid SectionForm form) {
        Course course=courses.findById(form.courseId()).orElseThrow(() -> new IllegalArgumentException("Select an existing course."));
        User lecturer=users.findById(form.lecturerId()).filter(u -> u.getRole()!=null && "ROLE_LECTURER".equals(u.getRole().getName()) && u.isEnabled())
                .orElseThrow(() -> new IllegalArgumentException("Select an enabled lecturer account."));
        ClassSection s=form.id()==null ? new ClassSection() : sections.findById(form.id()).orElseThrow(() -> new IllegalArgumentException("Section not found."));
        String code=form.sectionCode().trim(), year=form.academicYear().trim(), term=form.semester().trim();
        for (ClassSection existing:sections.findByCourseIdOrderByIdAsc(course.getId()))
            if (!Objects.equals(existing.getId(),s.getId()) && code.equals(existing.getSectionCode()) && year.equals(existing.getAcademicYear()) && term.equals(existing.getSemester()))
                throw new IllegalArgumentException("This course/section/academic period already exists.");
        if(s.getId()!=null) {
            boolean structural=!Objects.equals(s.getCourse().getId(),course.getId()) || !Objects.equals(s.getLecturer()==null?null:s.getLecturer().getId(),lecturer.getId())
                    || !Objects.equals(s.getAcademicYear(),year) || !Objects.equals(s.getSemester(),term);
            if(structural) throw new IllegalArgumentException("Existing section course, lecturer and academic period are preserved. Create a separate section for a new offering.");
            if(form.capacity()<enrollments.countByClassSectionIdAndStatus(s.getId(),EnrollmentStatus.ENROLLED))
                throw new IllegalArgumentException("Capacity cannot be below current enrolled students.");
        }
        s.setCourse(course); s.setLecturer(lecturer); s.setSectionCode(code); s.setAcademicYear(year);
        s.setSemester(term); s.setCapacity(form.capacity()); s.setClassroom(form.classroom());
        return sections.saveAndFlush(s);
    }
    public void deleteCourse(Long id) {
        if(!sections.findByCourseIdOrderByIdAsc(id).isEmpty()) throw new IllegalArgumentException("This course has sections and cannot be deleted.");
        courses.delete(courses.findById(id).orElseThrow(() -> new IllegalArgumentException("Course not found."))); courses.flush();
    }
    public void deleteSection(Long id) {
        if(!enrollments.findByClassSectionId(id).isEmpty()) throw new IllegalArgumentException("This section has enrollment history and cannot be deleted.");
        sections.delete(sections.findById(id).orElseThrow(() -> new IllegalArgumentException("Section not found."))); sections.flush();
    }
}
