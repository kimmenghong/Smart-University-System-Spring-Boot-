package com.sums.university.controller;

import com.sums.university.entity.AssignmentAttachment;
import com.sums.university.entity.User;
import com.sums.university.repository.AssignmentAttachmentRepository;
import com.sums.university.security.CurrentUserService;
import com.sums.university.service.AssignmentAttachmentService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/assignments/{assignmentId}/attachments")
public class AssignmentAttachmentController {

    private final AssignmentAttachmentService attachmentService;
    private final AssignmentAttachmentRepository attachmentRepository;
    private final CurrentUserService currentUserService;

    public AssignmentAttachmentController(AssignmentAttachmentService attachmentService,
                                          AssignmentAttachmentRepository attachmentRepository,
                                          CurrentUserService currentUserService) {
        this.attachmentService = attachmentService;
        this.attachmentRepository = attachmentRepository;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/{attachmentId}/download")
    @PreAuthorize("@academicAccess.canDownloadAttachment(authentication, #assignmentId, #attachmentId)")
    public ResponseEntity<Resource> downloadAttachment(@PathVariable Long assignmentId,
                                                       @PathVariable Long attachmentId) {
        User currentUser = currentUserService.getCurrentUser().orElse(null);
        Long studentId = currentUserService.getCurrentStudentId();

        AssignmentAttachment attachment = attachmentRepository.findById(attachmentId)
                .orElse(null);

        if (attachment == null || !attachment.getAssignment().getId().equals(assignmentId)) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = attachmentService.loadAttachmentResource(assignmentId, attachmentId, currentUser, studentId);

        String filename = attachment.getOriginalFilename();
        String contentType = attachment.getContentType();
        if (contentType == null || contentType.isBlank()) {
            contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, org.springframework.http.ContentDisposition.attachment()
                        .filename(filename, java.nio.charset.StandardCharsets.UTF_8).build().toString())
                .body(resource);
    }

    @PostMapping("/upload")
    @PreAuthorize("@academicAccess.canManageAssignment(authentication, #assignmentId)")
    public String uploadAttachment(@PathVariable Long assignmentId,
                                   @RequestParam("file") MultipartFile file,
                                   RedirectAttributes redirectAttributes) {
        User currentUser = currentUserService.getCurrentUser().orElse(null);
        try {
            attachmentService.uploadAttachment(assignmentId, file, currentUser);
            redirectAttributes.addFlashAttribute("successMessage", "Resource attachment uploaded successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/lecturer/assignments/" + assignmentId;
    }

    @PostMapping("/{attachmentId}/delete")
    @PreAuthorize("@academicAccess.canManageAssignment(authentication, #assignmentId)")
    public String deleteAttachment(@PathVariable Long assignmentId,
                                   @PathVariable Long attachmentId,
                                   RedirectAttributes redirectAttributes) {
        User currentUser = currentUserService.getCurrentUser().orElse(null);
        try {
            attachmentService.deleteAttachment(assignmentId, attachmentId, currentUser);
            redirectAttributes.addFlashAttribute("successMessage", "Attachment deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/lecturer/assignments/" + assignmentId;
    }
}

