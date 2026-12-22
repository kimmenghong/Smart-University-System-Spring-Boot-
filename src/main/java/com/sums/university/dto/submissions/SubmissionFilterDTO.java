package com.sums.university.dto.submissions;

public class SubmissionFilterDTO {

    private String status;
    private String search;
    private Long sectionId;
    private Long courseId;

    public SubmissionFilterDTO() {}

    public SubmissionFilterDTO(String status, String search, Long sectionId, Long courseId) {
        this.status = status;
        this.search = search;
        this.sectionId = sectionId;
        this.courseId = courseId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSearch() {
        return search;
    }

    public void setSearch(String search) {
        this.search = search;
    }

    public Long getSectionId() {
        return sectionId;
    }

    public void setSectionId(Long sectionId) {
        this.sectionId = sectionId;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }
}

