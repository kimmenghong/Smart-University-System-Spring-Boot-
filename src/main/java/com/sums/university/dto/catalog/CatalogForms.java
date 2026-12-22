package com.sums.university.dto.catalog;

import jakarta.validation.constraints.*;

public final class CatalogForms {
    private CatalogForms() {}
    public record CourseForm(Long id, @NotBlank @Size(max=30) String code,
            @NotBlank @Size(max=150) String title, @NotNull @Min(0) @Max(60) Integer credits,
            @Size(max=100) String department, @Size(max=10000) String description) {}
    public record SectionForm(Long id, @NotNull Long courseId, @NotNull Long lecturerId,
            @NotBlank @Size(max=30) String sectionCode, @NotBlank @Size(max=30) String academicYear,
            @NotBlank @Size(max=50) String semester, @NotNull @Min(1) @Max(1000) Integer capacity,
            @Size(max=100) String classroom) {}
    public record EnrollmentForm(@NotNull Long studentId, @NotNull Long classSectionId) {}
}
