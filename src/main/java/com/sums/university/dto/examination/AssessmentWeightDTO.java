package com.sums.university.dto.examination;

import com.sums.university.entity.AssessmentType;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class AssessmentWeightDTO {

    public static class AssessmentWeightItemDTO {
        private Long assessmentId;
        private String title;
        private AssessmentType type;
        private String typeDisplayName;
        private BigDecimal maxScore;
        private BigDecimal weightPercentage;
        private String status;

        public AssessmentWeightItemDTO() {}

        public AssessmentWeightItemDTO(Long assessmentId, String title, AssessmentType type,
                                       BigDecimal maxScore, BigDecimal weightPercentage, String status) {
            this.assessmentId = assessmentId;
            this.title = title;
            this.type = type;
            this.typeDisplayName = type != null ? type.getDisplayName() : "Assessment";
            this.maxScore = maxScore;
            this.weightPercentage = weightPercentage;
            this.status = status;
        }

        public Long getAssessmentId() {
            return assessmentId;
        }

        public void setAssessmentId(Long assessmentId) {
            this.assessmentId = assessmentId;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public AssessmentType getType() {
            return type;
        }

        public void setType(AssessmentType type) {
            this.type = type;
        }

        public String getTypeDisplayName() {
            return typeDisplayName;
        }

        public void setTypeDisplayName(String typeDisplayName) {
            this.typeDisplayName = typeDisplayName;
        }

        public BigDecimal getMaxScore() {
            return maxScore;
        }

        public void setMaxScore(BigDecimal maxScore) {
            this.maxScore = maxScore;
        }

        public BigDecimal getWeightPercentage() {
            return weightPercentage;
        }

        public void setWeightPercentage(BigDecimal weightPercentage) {
            this.weightPercentage = weightPercentage;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }

    private Long classSectionId;
    private String sectionCode;
    private String courseCode;
    private String courseTitle;
    private String semester;
    private String academicYear;
    private String lecturerName;

    private List<AssessmentWeightItemDTO> items = new ArrayList<>();
    private BigDecimal totalWeightPercentage = BigDecimal.ZERO;
    private BigDecimal remainingWeightPercentage = new BigDecimal("100.00");
    private boolean validTotal = false;

    public AssessmentWeightDTO() {}

    public Long getClassSectionId() {
        return classSectionId;
    }

    public void setClassSectionId(Long classSectionId) {
        this.classSectionId = classSectionId;
    }

    public String getSectionCode() {
        return sectionCode;
    }

    public void setSectionCode(String sectionCode) {
        this.sectionCode = sectionCode;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public void setCourseTitle(String courseTitle) {
        this.courseTitle = courseTitle;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }

    public String getLecturerName() {
        return lecturerName;
    }

    public void setLecturerName(String lecturerName) {
        this.lecturerName = lecturerName;
    }

    public List<AssessmentWeightItemDTO> getItems() {
        return items;
    }

    public void setItems(List<AssessmentWeightItemDTO> items) {
        this.items = items;
    }

    public BigDecimal getTotalWeightPercentage() {
        return totalWeightPercentage;
    }

    public void setTotalWeightPercentage(BigDecimal totalWeightPercentage) {
        this.totalWeightPercentage = totalWeightPercentage;
        if (totalWeightPercentage != null) {
            this.remainingWeightPercentage = new BigDecimal("100.00").subtract(totalWeightPercentage);
            this.validTotal = totalWeightPercentage.compareTo(new BigDecimal("100.00")) == 0;
        }
    }

    public BigDecimal getRemainingWeightPercentage() {
        return remainingWeightPercentage;
    }

    public void setRemainingWeightPercentage(BigDecimal remainingWeightPercentage) {
        this.remainingWeightPercentage = remainingWeightPercentage;
    }

    public boolean isValidTotal() {
        return validTotal;
    }

    public void setValidTotal(boolean validTotal) {
        this.validTotal = validTotal;
    }
}
