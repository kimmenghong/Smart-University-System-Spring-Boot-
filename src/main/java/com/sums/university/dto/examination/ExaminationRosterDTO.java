package com.sums.university.dto.examination;

import com.sums.university.entity.AssessmentScore;
import com.sums.university.entity.Student;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ExaminationRosterDTO {

    public static class RosterStudentItem {
        private Long studentId;
        private String studentCode;
        private String firstName;
        private String lastName;
        private String email;
        private String enrollmentStatus;
        private Long scoreId;
        private BigDecimal score;
        private BigDecimal percentage;
        private String gradingStatus;
        private String feedback;
        private String gradedBy;
        private LocalDateTime gradedAt;
        private boolean published;

        public RosterStudentItem() {}

        public RosterStudentItem(Student student, AssessmentScore scoreEntity, boolean assessmentPublished) {
            if (student != null) {
                this.studentId = student.getId();
                this.studentCode = student.getStudentCode();
                this.firstName = student.getFirstName();
                this.lastName = student.getLastName();
                this.email = student.getEmail();
                this.enrollmentStatus = "ENROLLED";
            }
            if (scoreEntity != null) {
                this.scoreId = scoreEntity.getId();
                this.score = scoreEntity.getScore();
                this.percentage = scoreEntity.getPercentage();
                this.gradingStatus = scoreEntity.getGradingStatus();
                this.feedback = scoreEntity.getFeedback();
                this.gradedBy = scoreEntity.getGradedBy();
                this.gradedAt = scoreEntity.getGradedAt();
                this.published = scoreEntity.isPublished() || assessmentPublished;
            } else {
                this.gradingStatus = "UNGRADED";
                this.published = false;
            }
        }

        public Long getStudentId() {
            return studentId;
        }

        public void setStudentId(Long studentId) {
            this.studentId = studentId;
        }

        public String getStudentCode() {
            return studentCode;
        }

        public void setStudentCode(String studentCode) {
            this.studentCode = studentCode;
        }

        public String getFirstName() {
            return firstName;
        }

        public void setFirstName(String firstName) {
            this.firstName = firstName;
        }

        public String getLastName() {
            return lastName;
        }

        public void setLastName(String lastName) {
            this.lastName = lastName;
        }

        public String getFullName() {
            return (firstName != null ? firstName : "") + " " + (lastName != null ? lastName : "");
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getEnrollmentStatus() {
            return enrollmentStatus;
        }

        public void setEnrollmentStatus(String enrollmentStatus) {
            this.enrollmentStatus = enrollmentStatus;
        }

        public Long getScoreId() {
            return scoreId;
        }

        public void setScoreId(Long scoreId) {
            this.scoreId = scoreId;
        }

        public BigDecimal getScore() {
            return score;
        }

        public void setScore(BigDecimal score) {
            this.score = score;
        }

        public BigDecimal getPercentage() {
            return percentage;
        }

        public void setPercentage(BigDecimal percentage) {
            this.percentage = percentage;
        }

        public String getGradingStatus() {
            return gradingStatus;
        }

        public void setGradingStatus(String gradingStatus) {
            this.gradingStatus = gradingStatus;
        }

        public String getFeedback() {
            return feedback;
        }

        public void setFeedback(String feedback) {
            this.feedback = feedback;
        }

        public String getGradedBy() {
            return gradedBy;
        }

        public void setGradedBy(String gradedBy) {
            this.gradedBy = gradedBy;
        }

        public LocalDateTime getGradedAt() {
            return gradedAt;
        }

        public void setGradedAt(LocalDateTime gradedAt) {
            this.gradedAt = gradedAt;
        }

        public boolean isPublished() {
            return published;
        }

        public void setPublished(boolean published) {
            this.published = published;
        }
    }

    private Long assessmentId;
    private String assessmentCode;
    private String assessmentTitle;
    private String assessmentType;
    private BigDecimal maxScore;
    private BigDecimal weightPercentage;
    private Long classSectionId;
    private String sectionName;
    private String courseName;
    private String lecturerName;

    private java.util.List<RosterStudentItem> students = new java.util.ArrayList<>();
    private long totalEnrolled = 0;
    private long totalGraded = 0;
    private BigDecimal averageScore = BigDecimal.ZERO;
    private BigDecimal highestScore = BigDecimal.ZERO;
    private BigDecimal lowestScore = BigDecimal.ZERO;

    public ExaminationRosterDTO() {}

    public Long getAssessmentId() {
        return assessmentId;
    }

    public void setAssessmentId(Long assessmentId) {
        this.assessmentId = assessmentId;
    }

    public String getAssessmentCode() {
        return assessmentCode;
    }

    public void setAssessmentCode(String assessmentCode) {
        this.assessmentCode = assessmentCode;
    }

    public String getAssessmentTitle() {
        return assessmentTitle;
    }

    public void setAssessmentTitle(String assessmentTitle) {
        this.assessmentTitle = assessmentTitle;
    }

    public String getAssessmentType() {
        return assessmentType;
    }

    public void setAssessmentType(String assessmentType) {
        this.assessmentType = assessmentType;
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

    public Long getClassSectionId() {
        return classSectionId;
    }

    public void setClassSectionId(Long classSectionId) {
        this.classSectionId = classSectionId;
    }

    public String getSectionName() {
        return sectionName;
    }

    public void setSectionName(String sectionName) {
        this.sectionName = sectionName;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getLecturerName() {
        return lecturerName;
    }

    public void setLecturerName(String lecturerName) {
        this.lecturerName = lecturerName;
    }

    public java.util.List<RosterStudentItem> getStudents() {
        return students;
    }

    public void setStudents(java.util.List<RosterStudentItem> students) {
        this.students = students;
    }

    public long getTotalEnrolled() {
        return totalEnrolled;
    }

    public void setTotalEnrolled(long totalEnrolled) {
        this.totalEnrolled = totalEnrolled;
    }

    public long getTotalGraded() {
        return totalGraded;
    }

    public void setTotalGraded(long totalGraded) {
        this.totalGraded = totalGraded;
    }

    public BigDecimal getAverageScore() {
        return averageScore;
    }

    public void setAverageScore(BigDecimal averageScore) {
        this.averageScore = averageScore;
    }

    public BigDecimal getHighestScore() {
        return highestScore;
    }

    public void setHighestScore(BigDecimal highestScore) {
        this.highestScore = highestScore;
    }

    public BigDecimal getLowestScore() {
        return lowestScore;
    }

    public void setLowestScore(BigDecimal lowestScore) {
        this.lowestScore = lowestScore;
    }
}
