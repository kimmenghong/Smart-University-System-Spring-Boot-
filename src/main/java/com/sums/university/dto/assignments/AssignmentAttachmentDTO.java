package com.sums.university.dto.assignments;

import com.sums.university.entity.AssignmentAttachment;
import java.time.LocalDateTime;

public class AssignmentAttachmentDTO {

    private Long id;
    private Long assignmentId;
    private String originalFilename;
    private String storedFilename;
    private String contentType;
    private Long fileSize;
    private String formattedFileSize;
    private String fileExtension;
    private LocalDateTime uploadedAt;
    private String scanStatus;
    private String uploaderName;

    public AssignmentAttachmentDTO() {}

    public AssignmentAttachmentDTO(AssignmentAttachment a) {
        if (a != null) {
            this.id = a.getId();
            this.assignmentId = a.getAssignment() != null ? a.getAssignment().getId() : null;
            this.originalFilename = a.getOriginalFilename();
            this.storedFilename = a.getStoredFilename();
            this.contentType = a.getContentType();
            this.fileSize = a.getFileSize();
            this.formattedFileSize = a.getFormattedFileSize();
            this.fileExtension = a.getFileExtension();
            this.uploadedAt = a.getUploadedAt();
            this.scanStatus = a.getScanStatus();
            this.uploaderName = a.getUploadedBy() != null ? a.getUploadedBy().getFullName() : "Faculty Staff";
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(Long assignmentId) {
        this.assignmentId = assignmentId;
    }

    public String getOriginalFilename() {
        return originalFilename;
    }

    public void setOriginalFilename(String originalFilename) {
        this.originalFilename = originalFilename;
    }

    public String getStoredFilename() {
        return storedFilename;
    }

    public void setStoredFilename(String storedFilename) {
        this.storedFilename = storedFilename;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public String getFormattedFileSize() {
        return formattedFileSize;
    }

    public void setFormattedFileSize(String formattedFileSize) {
        this.formattedFileSize = formattedFileSize;
    }

    public String getFileExtension() {
        return fileExtension;
    }

    public void setFileExtension(String fileExtension) {
        this.fileExtension = fileExtension;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    public String getScanStatus() {
        return scanStatus;
    }

    public void setScanStatus(String scanStatus) {
        this.scanStatus = scanStatus;
    }

    public String getUploaderName() {
        return uploaderName;
    }

    public void setUploaderName(String uploaderName) {
        this.uploaderName = uploaderName;
    }
}

