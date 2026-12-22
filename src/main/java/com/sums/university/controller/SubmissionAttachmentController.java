package com.sums.university.controller;

import com.sums.university.entity.SubmissionAttachment;
import com.sums.university.exception.SubmissionNotFoundException;
import com.sums.university.repository.SubmissionAttachmentRepository;
import com.sums.university.service.SubmissionFileService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/submissions")
public class SubmissionAttachmentController {

    private final SubmissionAttachmentRepository attachmentRepository;
    private final SubmissionFileService fileService;

    public SubmissionAttachmentController(SubmissionAttachmentRepository attachmentRepository,
                                        SubmissionFileService fileService) {
        this.attachmentRepository = attachmentRepository;
        this.fileService = fileService;
    }

    @GetMapping("/{submissionId}/attachments/{attachmentId}/download")
    @PreAuthorize("@academicAccess.canDownloadSubmissionAttachment(authentication, #submissionId, #attachmentId)")
    public ResponseEntity<Resource> downloadAttachment(@PathVariable Long submissionId,
                                                      @PathVariable Long attachmentId) {
        SubmissionAttachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new SubmissionNotFoundException("Attachment not found with ID: " + attachmentId));

        Resource resource = fileService.loadFileAsResource(attachment.getStoredFilename());
        String contentType = attachment.getDetectedContentType() != null
                ? attachment.getDetectedContentType()
                : MediaType.APPLICATION_OCTET_STREAM_VALUE;

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, org.springframework.http.ContentDisposition.attachment()
                        .filename(attachment.getOriginalFilename(), java.nio.charset.StandardCharsets.UTF_8).build().toString())
                .body(resource);
    }
}

