package com.sums.university.dto.dashboard;

public class StudyMaterialDTO {
    private String title;
    private String course;
    private String fileType;
    private String fileSize;
    private String uploadDate;
    private String downloadUrl;
    private boolean fileExists;

    public StudyMaterialDTO() {}

    public StudyMaterialDTO(String title, String course, String fileType, String fileSize,
                            String uploadDate, String downloadUrl, boolean fileExists) {
        this.title = title;
        this.course = course;
        this.fileType = fileType;
        this.fileSize = fileSize;
        this.uploadDate = uploadDate;
        this.downloadUrl = downloadUrl;
        this.fileExists = fileExists;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }

    public String getFileSize() { return fileSize; }
    public void setFileSize(String fileSize) { this.fileSize = fileSize; }

    public String getUploadDate() { return uploadDate; }
    public void setUploadDate(String uploadDate) { this.uploadDate = uploadDate; }

    public String getDownloadUrl() { return downloadUrl; }
    public void setDownloadUrl(String downloadUrl) { this.downloadUrl = downloadUrl; }

    public boolean isFileExists() { return fileExists; }
    public void setFileExists(boolean fileExists) { this.fileExists = fileExists; }
}
