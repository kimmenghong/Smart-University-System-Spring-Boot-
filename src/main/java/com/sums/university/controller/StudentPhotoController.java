package com.sums.university.controller;

import com.sums.university.repository.StudentRepository;
import com.sums.university.security.AcademicAccessService;
import com.sums.university.service.StudentPhotoService;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StudentPhotoController {
    private final AcademicAccessService academicAccess;
    private final StudentRepository students;
    private final StudentPhotoService photos;

    public StudentPhotoController(AcademicAccessService academicAccess, StudentRepository students, StudentPhotoService photos) {
        this.academicAccess = academicAccess;
        this.students = students;
        this.photos = photos;
    }

    @GetMapping("/student-photos/{studentId}")
    public ResponseEntity<byte[]> photo(@PathVariable Long studentId, Authentication authentication) {
        if (!academicAccess.canViewStudent(authentication, studentId) || !students.existsById(studentId)) {
            return ResponseEntity.status(404).cacheControl(CacheControl.noStore()).build();
        }
        var portrait = photos.readPhoto(studentId);
        if (portrait.isEmpty()) return ResponseEntity.status(404).cacheControl(CacheControl.noStore()).build();
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .contentType(MediaType.IMAGE_JPEG)
                .header("X-Content-Type-Options", "nosniff")
                .header("Cross-Origin-Resource-Policy", "same-origin")
                .body(portrait.get());
    }
}
