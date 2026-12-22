package com.sums.university.dto.submissions;

import com.sums.university.entity.SubmissionAttachment;
import java.time.LocalDateTime;

public class SubmissionAttachmentDTO {

    private Long id;
    private Long attemptId;
    private String storageKey;
    private String originalFilename;
    private String storedFilename;
    private String detectedContentType;
    private Long fileSizeBytes;
    private String formattedFileSize;
    private String checksumSha256;
    private LocalDateTime uploadedAt;
    private String uploadedBy;

    public SubmissionAttachmentDTO() {}

    public SubmissionAttachmentDTO(SubmissionAttachment attachment) {
        if (attachment != null) {
            this.id = attachment.getId();
            this.attemptId = attachment.getAttempt() != null ? attachment.getAttempt().getId() : null;
            this.storageKey = attachment.getStorageKey();
            this.originalFilename = attachment.getOriginalFilename();
            this.storedFilename = attachment.getStoredFilename();
            this.detectedContentType = attachment.getDetectedContentType();
            this.fileSizeBytes = attachment.getFileSizeBytes();
            this.formattedFileSize = attachment.getFormattedFileSize();
            this.checksumSha256 = attachment.getChecksumSha256();
            this.uploadedAt = attachment.getUploadedAt();
            this.uploadedBy = attachment.getUploadedBy();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAttemptId() {
        return attemptId;
    }

    public void setAttemptId(Long attemptId) {
        this.attemptId = attemptId;
    }

    public String getStorageKey() {
        return storageKey;
    }

    public void setStorageKey(String storageKey) {
        this.storageKey = storageKey;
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

    public String getDetectedContentType() {
        return detectedContentType;
    }

    public void setDetectedContentType(String detectedContentType) {
        this.detectedContentType = detectedContentType;
    }

    public Long getFileSizeBytes() {
        return fileSizeBytes;
    }

    public void setFileSizeBytes(Long fileSizeBytes) {
        this.fileSizeBytes = fileSizeBytes;
    }

    public String getFormattedFileSize() {
        return formattedFileSize;
    }

    public void setFormattedFileSize(String formattedFileSize) {
        this.formattedFileSize = formattedFileSize;
    }

    public String getChecksumSha256() {
        return checksumSha256;
    }

    public void setChecksumSha256(String checksumSha256) {
        this.checksumSha256 = checksumSha256;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    public String getUploadedBy() {
        return uploadedBy;
    }

    public void setUploadedBy(String uploadedBy) {
        this.uploadedBy = uploadedBy;
    }
}

