package com.sums.university.dto;

public class StudyMaterialDTO {
    private String title;
    private String subject;
    private String fileType; // "PDF", "DOCX", "PPTX", "ZIP"
    private String fileSize;
    private String uploadDate;
    private String downloadUrl;

    public StudyMaterialDTO() {}

    public StudyMaterialDTO(String title, String subject, String fileType, String fileSize, String uploadDate, String downloadUrl) {
        this.title = title;
        this.subject = subject;
        this.fileType = fileType;
        this.fileSize = fileSize;
        this.uploadDate = uploadDate;
        this.downloadUrl = downloadUrl;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public String getFileSize() {
        return fileSize;
    }

    public void setFileSize(String fileSize) {
        this.fileSize = fileSize;
    }

    public String getUploadDate() {
        return uploadDate;
    }

    public void setUploadDate(String uploadDate) {
        this.uploadDate = uploadDate;
    }

    public String getDownloadUrl() {
        return downloadUrl;
    }

    public void setDownloadUrl(String downloadUrl) {
        this.downloadUrl = downloadUrl;
    }
}
