package com.sums.university.service;

import com.sums.university.entity.Assignment;
import com.sums.university.entity.AssignmentAttachment;
import com.sums.university.entity.User;
import com.sums.university.exception.AssignmentAccessDeniedException;
import com.sums.university.exception.AssignmentNotFoundException;
import com.sums.university.exception.AssignmentValidationException;
import com.sums.university.repository.AssignmentAttachmentRepository;
import com.sums.university.repository.AssignmentRepository;
import com.sums.university.repository.EnrollmentRepository;
import com.sums.university.storage.StorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class AssignmentAttachmentService {

    private static final Logger log = LoggerFactory.getLogger(AssignmentAttachmentService.class);

    public static final long MAX_FILE_SIZE_BYTES = 15 * 1024 * 1024; // 15 Megabytes
    public static final int MAX_ATTACHMENTS_PER_ASSIGNMENT = 10;
    public static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "pdf", "docx", "pptx", "xlsx", "png", "jpg", "jpeg", "txt"
    );

    private final AssignmentAttachmentRepository attachmentRepository;
    private final AssignmentRepository assignmentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final StorageService storageService;

    public AssignmentAttachmentService(AssignmentAttachmentRepository attachmentRepository,
                                       AssignmentRepository assignmentRepository,
                                       EnrollmentRepository enrollmentRepository,
                                       StorageService storageService) {
        this.attachmentRepository = attachmentRepository;
        this.assignmentRepository = assignmentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.storageService = storageService;
    }

    public AssignmentAttachment uploadAttachment(Long assignmentId, MultipartFile file, User uploader) {
        if (file == null || file.isEmpty()) {
            throw new AssignmentValidationException("Cannot upload empty file.");
        }

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new AssignmentNotFoundException("Assignment not found with ID: " + assignmentId));

        long currentCount = attachmentRepository.countActiveByAssignmentId(assignmentId);
        if (currentCount >= MAX_ATTACHMENTS_PER_ASSIGNMENT) {
            throw new AssignmentValidationException("Maximum attachment limit of " + MAX_ATTACHMENTS_PER_ASSIGNMENT + " reached for this assignment.");
        }

        // 1. File size check
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new AssignmentValidationException("File size exceeds 15MB limit (uploaded: " + (file.getSize() / 1024 / 1024) + "MB).");
        }

        // 2. Filename safety & Path Traversal check
        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename() != null ? file.getOriginalFilename() : "attachment");
        validateFilename(originalFilename);

        // 3. Extension check
        String extension = getFileExtension(originalFilename);
        if (!ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new AssignmentValidationException("Disallowed file type: '." + extension + "'. Allowed types: " + ALLOWED_EXTENSIONS);
        }

        try {
            com.sums.university.storage.UploadContentValidator.validate(file, extension);
        } catch (IllegalArgumentException ex) {
            throw new AssignmentValidationException(ex.getMessage());
        }

        // 4. Compute Checksum
        String checksum;
        try (InputStream is = file.getInputStream()) {
            checksum = DigestUtils.md5DigestAsHex(is);
        } catch (IOException e) {
            checksum = null;
        }

        // 5. Store physical file outside webroot
        String storedFilename = storageService.store(file, "assignments");

        // 6. Save metadata record
        AssignmentAttachment attachment = new AssignmentAttachment(
                assignment,
                storedFilename,
                originalFilename,
                storedFilename,
                "application/octet-stream",
                file.getSize(),
                checksum,
                uploader
        );

        AssignmentAttachment saved = attachmentRepository.save(attachment);
        log.info("Uploaded assignment attachment '{}' (ID: {}) for assignment ID: {}", originalFilename, saved.getId(), assignmentId);
        return saved;
    }

    @Transactional(readOnly = true)
    public Resource loadAttachmentResource(Long assignmentId, Long attachmentId, User currentUser, Long studentId) {
        AssignmentAttachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new AssignmentNotFoundException("Attachment not found with ID: " + attachmentId));

        if (!attachment.getAssignment().getId().equals(assignmentId)) {
            throw new AssignmentValidationException("Attachment does not belong to specified assignment.");
        }

        Assignment assignment = attachment.getAssignment();

        // Security check
        boolean isAdmin = currentUser != null && currentUser.getRole() != null && "ROLE_ADMIN".equals(currentUser.getRole().getName());
        boolean isLecturer = currentUser != null && currentUser.getRole() != null && "ROLE_LECTURER".equals(currentUser.getRole().getName());
        boolean isStudent = currentUser != null && currentUser.getRole() != null && "ROLE_STUDENT".equals(currentUser.getRole().getName());

        if (isAdmin) {
            // Admin has institution-wide read access
        } else if (isLecturer) {
            if (assignment.getClassSection() != null && assignment.getClassSection().getLecturer() != null) {
                if (!assignment.getClassSection().getLecturer().getId().equals(currentUser.getId())) {
                    throw new AssignmentAccessDeniedException("You are not the designated lecturer for this class section.");
                }
            }
        } else if (isStudent) {
            if (!assignment.getStatus().isStudentVisible()) {
                throw new AssignmentAccessDeniedException("This assignment is not yet published.");
            }
            if (studentId == null || !enrollmentRepository.existsByStudentIdAndClassSectionId(studentId, assignment.getClassSection().getId())) {
                throw new AssignmentAccessDeniedException("You are not enrolled in the class section for this assignment.");
            }
        } else {
            throw new AssignmentAccessDeniedException("Anonymous users cannot download assignment attachments.");
        }

        return storageService.loadAsResource(attachment.getStoredFilename(), "assignments");
    }

    public void deleteAttachment(Long assignmentId, Long attachmentId, User currentUser) {
        AssignmentAttachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new AssignmentNotFoundException("Attachment not found with ID: " + attachmentId));

        if (!attachment.getAssignment().getId().equals(assignmentId)) {
            throw new AssignmentValidationException("Attachment does not belong to specified assignment.");
        }

        Assignment assignment = attachment.getAssignment();
        boolean isAdmin = currentUser != null && currentUser.getRole() != null && "ROLE_ADMIN".equals(currentUser.getRole().getName());
        boolean isOwnerLecturer = currentUser != null && assignment.getClassSection() != null
                && assignment.getClassSection().getLecturer() != null
                && assignment.getClassSection().getLecturer().getId().equals(currentUser.getId());

        if (!isAdmin && !isOwnerLecturer) {
            throw new AssignmentAccessDeniedException("You are not authorized to delete attachments for this assignment.");
        }

        String storedFilename = attachment.getStoredFilename();
        attachmentRepository.delete(attachment);
        storageService.delete(storedFilename, "assignments");
        log.info("Deleted attachment ID: {} for assignment ID: {}", attachmentId, assignmentId);
    }

    @Transactional(readOnly = true)
    public List<AssignmentAttachment> getAttachmentsForAssignment(Long assignmentId) {
        return attachmentRepository.findByAssignmentIdAndAttachmentStatusOrderByUploadedAtAsc(assignmentId, "ACTIVE");
    }

    private void validateFilename(String filename) {
        if (filename == null || filename.isBlank()) {
            throw new AssignmentValidationException("Filename cannot be blank.");
        }
        if (filename.contains("..") || filename.contains("/") || filename.contains("\\") || filename.contains("\0")) {
            throw new AssignmentValidationException("Path traversal attempt blocked: invalid filename.");
        }
    }

    private String getFileExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        return dot > 0 ? filename.substring(dot + 1).toLowerCase() : "";
    }
}

