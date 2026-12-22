package com.sums.university.dto.grades;

import com.sums.university.entity.AssessmentType;
import com.sums.university.entity.GradeCalculationStatus;
import com.sums.university.entity.PublicationStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GradebookMatrixDTO {

    public static class AssessmentHeaderDTO {
        private Long id;
        private String title;
        private AssessmentType type;
        private BigDecimal maxScore;
        private BigDecimal weightPercentage;
        private boolean published;

        public AssessmentHeaderDTO() {}

        public AssessmentHeaderDTO(Long id, String title, AssessmentType type, BigDecimal maxScore, BigDecimal weightPercentage, boolean published) {
            this.id = id;
            this.title = title;
            this.type = type;
            this.maxScore = maxScore;
            this.weightPercentage = weightPercentage;
            this.published = published;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public AssessmentType getType() { return type; }
        public void setType(AssessmentType type) { this.type = type; }
        public BigDecimal getMaxScore() { return maxScore; }
        public void setMaxScore(BigDecimal maxScore) { this.maxScore = maxScore; }
        public BigDecimal getWeightPercentage() { return weightPercentage; }
        public void setWeightPercentage(BigDecimal weightPercentage) { this.weightPercentage = weightPercentage; }
        public boolean isPublished() { return published; }
        public void setPublished(boolean published) { this.published = published; }
    }

    public static class ScoreItemDTO {
        private BigDecimal score;
        private BigDecimal maxScore;
        private BigDecimal weightPercentage;
        private BigDecimal contribution;
        private BigDecimal percentage;
        private String feedback;
        private String gradingStatus;

        public ScoreItemDTO() {}

        public ScoreItemDTO(BigDecimal score, BigDecimal maxScore, BigDecimal weightPercentage,
                            BigDecimal contribution, BigDecimal percentage, String feedback, String gradingStatus) {
            this.score = score;
            this.maxScore = maxScore;
            this.weightPercentage = weightPercentage;
            this.contribution = contribution;
            this.percentage = percentage;
            this.feedback = feedback;
            this.gradingStatus = gradingStatus;
        }

        public BigDecimal getScore() { return score; }
        public void setScore(BigDecimal score) { this.score = score; }
        public BigDecimal getMaxScore() { return maxScore; }
        public void setMaxScore(BigDecimal maxScore) { this.maxScore = maxScore; }
        public BigDecimal getWeightPercentage() { return weightPercentage; }
        public void setWeightPercentage(BigDecimal weightPercentage) { this.weightPercentage = weightPercentage; }
        public BigDecimal getContribution() { return contribution; }
        public void setContribution(BigDecimal contribution) { this.contribution = contribution; }
        public BigDecimal getPercentage() { return percentage; }
        public void setPercentage(BigDecimal percentage) { this.percentage = percentage; }
        public String getFeedback() { return feedback; }
        public void setFeedback(String feedback) { this.feedback = feedback; }
        public String getGradingStatus() { return gradingStatus; }
        public void setGradingStatus(String gradingStatus) { this.gradingStatus = gradingStatus; }
    }

    public static class StudentRowDTO {
        private Long studentId;
        private String studentCode;
        private String fullName;
        private Map<Long, ScoreItemDTO> scores = new HashMap<>();
        private BigDecimal totalPercentage;
        private String letterGrade;
        private BigDecimal gradePoint;
        private GradeCalculationStatus calculationStatus = GradeCalculationStatus.INCOMPLETE;

        public StudentRowDTO() {}

        public Long getStudentId() { return studentId; }
        public void setStudentId(Long studentId) { this.studentId = studentId; }
        public String getStudentCode() { return studentCode; }
        public void setStudentCode(String studentCode) { this.studentCode = studentCode; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public Map<Long, ScoreItemDTO> getScores() { return scores; }
        public void setScores(Map<Long, ScoreItemDTO> scores) { this.scores = scores; }
        public BigDecimal getTotalPercentage() { return totalPercentage; }
        public void setTotalPercentage(BigDecimal totalPercentage) { this.totalPercentage = totalPercentage; }
        public String getLetterGrade() { return letterGrade; }
        public void setLetterGrade(String letterGrade) { this.letterGrade = letterGrade; }
        public BigDecimal getGradePoint() { return gradePoint; }
        public void setGradePoint(BigDecimal gradePoint) { this.gradePoint = gradePoint; }
        public GradeCalculationStatus getCalculationStatus() { return calculationStatus; }
        public void setCalculationStatus(GradeCalculationStatus calculationStatus) { this.calculationStatus = calculationStatus; }
        public boolean isComplete() { return calculationStatus != null && calculationStatus.isComplete(); }
    }

    private Long classSectionId;
    private String sectionName;
    private String courseCode;
    private String courseTitle;
    private Integer credits;
    private String semester;
    private String academicYear;
    private String lecturerName;
    private Long lecturerId;

    private List<AssessmentHeaderDTO> assessments = new ArrayList<>();
    private BigDecimal totalWeight = BigDecimal.ZERO;
    private boolean weightValid = false;

    private List<StudentRowDTO> students = new ArrayList<>();

    private PublicationStatus publicationStatus = PublicationStatus.DRAFT;
    private Long publicationId;
    private String submittedBy;
    private LocalDateTime submittedAt;
    private String reviewedBy;
    private LocalDateTime reviewedAt;
    private String publishedBy;
    private LocalDateTime publishedAt;
    private String rejectionReason;
    private String remarks;

    private int totalEnrolled = 0;
    private int totalFullyGraded = 0;

    public GradebookMatrixDTO() {}

    public Long getClassSectionId() { return classSectionId; }
    public void setClassSectionId(Long classSectionId) { this.classSectionId = classSectionId; }
    public String getSectionName() { return sectionName; }
    public void setSectionName(String sectionName) { this.sectionName = sectionName; }
    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    public String getCourseTitle() { return courseTitle; }
    public void setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }
    public Integer getCredits() { return credits; }
    public void setCredits(Integer credits) { this.credits = credits; }
    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }
    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }
    public String getLecturerName() { return lecturerName; }
    public void setLecturerName(String lecturerName) { this.lecturerName = lecturerName; }
    public Long getLecturerId() { return lecturerId; }
    public void setLecturerId(Long lecturerId) { this.lecturerId = lecturerId; }
    public List<AssessmentHeaderDTO> getAssessments() { return assessments; }
    public void setAssessments(List<AssessmentHeaderDTO> assessments) { this.assessments = assessments; }
    public BigDecimal getTotalWeight() { return totalWeight; }
    public void setTotalWeight(BigDecimal totalWeight) { this.totalWeight = totalWeight; }
    public boolean isWeightValid() { return weightValid; }
    public void setWeightValid(boolean weightValid) { this.weightValid = weightValid; }
    public List<StudentRowDTO> getStudents() { return students; }
    public void setStudents(List<StudentRowDTO> students) { this.students = students; }
    public PublicationStatus getPublicationStatus() { return publicationStatus; }
    public void setPublicationStatus(PublicationStatus publicationStatus) { this.publicationStatus = publicationStatus; }
    public Long getPublicationId() { return publicationId; }
    public void setPublicationId(Long publicationId) { this.publicationId = publicationId; }
    public String getSubmittedBy() { return submittedBy; }
    public void setSubmittedBy(String submittedBy) { this.submittedBy = submittedBy; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }
    public String getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(String reviewedBy) { this.reviewedBy = reviewedBy; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }
    public String getPublishedBy() { return publishedBy; }
    public void setPublishedBy(String publishedBy) { this.publishedBy = publishedBy; }
    public LocalDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }
    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public int getTotalEnrolled() { return totalEnrolled; }
    public void setTotalEnrolled(int totalEnrolled) { this.totalEnrolled = totalEnrolled; }
    public int getTotalFullyGraded() { return totalFullyGraded; }
    public void setTotalFullyGraded(int totalFullyGraded) { this.totalFullyGraded = totalFullyGraded; }

    public boolean isAllGraded() {
        return totalEnrolled > 0 && totalFullyGraded == totalEnrolled;
    }

    public boolean isCanSubmit() {
        return (publicationStatus == PublicationStatus.DRAFT || publicationStatus == PublicationStatus.REJECTED)
                && isAllGraded() && weightValid;
    }

    public boolean isCanApprove() {
        return (publicationStatus == PublicationStatus.SUBMITTED || publicationStatus == PublicationStatus.UNDER_REVIEW)
                && isAllGraded() && weightValid;
    }

    public boolean isCanPublish() {
        return publicationStatus == PublicationStatus.APPROVED;
    }
}

