package com.sums.university.support;

import com.sums.university.dto.assignments.AssignmentForm;
import com.sums.university.dto.gpa.GradingPolicyForm;
import com.sums.university.dto.gpa.GradingScaleEntryForm;
import com.sums.university.dto.submissions.SubmissionFeedbackForm;
import com.sums.university.entity.*;
import com.sums.university.repository.AssignmentSubmissionAttemptRepository;
import com.sums.university.repository.ClassSectionRepository;
import com.sums.university.repository.EnrollmentRepository;
import com.sums.university.repository.UserRepository;
import com.sums.university.service.*;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** Opt-in practice records on the disposable AGU launcher datasource only. */
final class PracticeWorkflowData {
    private PracticeWorkflowData() {}

    private static final String MARKER_POLICY = "PRACTICE-ALL-ATTEMPTS";
    private record Work(String title, String prompt, String answer) {}
    private static final Map<String, Work> COURSEWORK = Map.ofEntries(
            Map.entry("CS211", new Work("Choosing a Data Structure", "Compare a queue and a stack using one real example for each.", "A queue preserves arrival order in a print service; a stack lets an editor undo the most recent action first.")),
            Map.entry("CS325", new Work("Accessible Form Review", "Find two improvements for a university registration form.", "Label each field explicitly and keep error messages next to the relevant field.")),
            Map.entry("BA210", new Work("Team Planning Brief", "Give two actions a team lead can take to clarify responsibilities.", "Set one owner per deliverable and use a short weekly review to record blockers.")),
            Map.entry("EC225", new Work("Supply and Demand Note", "Explain what happens when more students want a fixed number of dormitory places.", "With capacity unchanged, extra demand increases pressure on prices or waiting lists.")),
            Map.entry("CE230", new Work("Structural Load Reflection", "Explain how a simply supported beam carries a central load.", "Both supports contribute reactions. For a symmetric central load, the two vertical reactions are equal.")),
            Map.entry("EE215", new Work("Logic Gate Analysis", "Describe when a two-input AND gate produces a high output.", "The output is high only when both inputs are high.")),
            Map.entry("DS220", new Work("Sampling Design", "Choose a sampling approach for comparing student commute times.", "Stratify by campus or program so smaller groups appear in the comparison.")),
            Map.entry("EV240", new Work("Campus Resource Observation", "Propose a repeatable campus observation that compares two locations.", "Count marked recycling bins and record contamination observations at fixed times in both locations.")),
            Map.entry("ED212", new Work("Designing a Rubric", "Draft two criteria for scoring a short technical explanation.", "Score accuracy of the central idea and quality of the supporting example separately.")),
            Map.entry("ED319", new Work("Digital Learning Reflection", "Suggest two features of a lesson that support accessible review.", "Provide captions and a downloadable text summary so learners can review the same content in another form.")),
            Map.entry("EN217", new Work("Source Comparison Note", "Explain how you would compare the quality of two academic sources.", "Check who wrote each source, when it was published, and what evidence supports the claim.")),
            Map.entry("HS240", new Work("Primary Source Reflection", "Name two questions to ask before interpreting a historical document.", "Ask who produced it and for what audience. The answers help explain what the document emphasizes or omits."))
    );

    static void install(ConfigurableApplicationContext context) throws SQLException {
        PracticeCatalogData.requireIsolatedDataSource(context.getBean(DataSource.class));
        var sections = context.getBean(ClassSectionRepository.class);
        var enrollments = context.getBean(EnrollmentRepository.class);
        var users = context.getBean(UserRepository.class);
        var attempts = context.getBean(AssignmentSubmissionAttemptRepository.class);
        var assignments = context.getBean(AssignmentService.class);
        var submissions = context.getBean(SubmissionService.class);
        var reviews = context.getBean(SubmissionReviewService.class);
        var policies = context.getBean(GradingPolicyService.class);
        var notifications = context.getBean(NotificationService.class);
        var tx = new TransactionTemplate(context.getBean(PlatformTransactionManager.class));

        tx.executeWithoutResult(ignored -> {
            if (policies.findByCode(MARKER_POLICY).isPresent()) return;
            var now = LocalDateTime.now(SubmissionDeadlineService.UNIVERSITY_ZONE).withSecond(0).withNano(0);
            var lecturer = users.findByUsername("lecturer").orElseThrow();
            int n = 0;

            for (ClassSection section : sections.findAllWithDetails().stream()
                    .filter(section -> section.getLecturer() != null)
                    .sorted(Comparator.comparing(ClassSection::getId)).toList()) {
                boolean mainLecturer = lecturer.getId().equals(section.getLecturer().getId());
                boolean practiceSection = section.getSectionCode().startsWith("PRA-");
                if (!mainLecturer && !practiceSection) continue;

                var roster = enrollments.findByClassSectionIdAndStatus(section.getId(), EnrollmentStatus.ENROLLED)
                        .stream().sorted(Comparator.comparing(e -> e.getStudent().getId())).toList();
                if (roster.isEmpty()) continue;

                var work = COURSEWORK.getOrDefault(section.getCourse().getCode(),
                        new Work("Course Concepts Reflection",
                                "Explain one important concept from today's class, then show it with a practical example.",
                                "I described the steps, gave one worked example, and checked whether the outcome matched the original requirements."));
                boolean lateExample = n % 5 == 3;
                var title = work.title() + " · " + section.getSectionCode();
                var published = assignments.createAssignment(
                        form(section, title, work.prompt(), now, n, lateExample, AssignmentStatus.PUBLISHED),
                        section.getLecturer());
                var student = roster.get(0).getStudent();
                var saved = submissions.submitWork(student.getId(), published.getId(), work.answer(), List.of(), false, true);

                if (n % 3 == 0 || mainLecturer) {
                    var attempt = attempts.findTopBySubmissionIdOrderByAttemptNumberDesc(saved.getId()).orElseThrow();
                    var feedback = new SubmissionFeedbackForm(attempt.getId());
                    feedback.setGeneralFeedback("Clear explanation with a relevant example. In your next answer, briefly explain why the approach works.");
                    feedback.setStrengths("Connects the idea to a concrete use case.");
                    feedback.setAreasForImprovement("Explain one assumption behind the example.");
                    feedback.setStudentVisible(true);
                    reviews.saveFeedback(saved.getId(), attempt.getId(), feedback,
                            section.getLecturer().getId(), section.getLecturer().getDisplayName());
                }

                if (mainLecturer) {
                    var draftAssignment = assignments.createAssignment(form(section,
                            "Case Study Outline · " + section.getCourse().getCode(),
                            "Draft a structured outline for a course-related case study and identify one useful source.",
                            now, n, false, AssignmentStatus.PUBLISHED), lecturer);
                    submissions.saveDraft(student.getId(), draftAssignment.getId(),
                            "Working outline: question, evidence, comparison and conclusion.", List.of());
                    users.findByStudentId(student.getId()).ifPresent(account ->
                            notifications.createNotification(account.getId(), "Practice assignment available",
                                    draftAssignment.getTitle() + " is open for an online-text submission.",
                                    "ASSIGNMENT", "/student/assignments/" + draftAssignment.getId()));
                }
                n++;
            }

            var admin = users.findByUsername("admin").orElseThrow();
            notifications.createNotification(admin.getId(), "Catalog practice data is ready",
                    "Open Courses or Class Sections to review the fictional academic catalog.", "ACADEMIC", "/courses");
            notifications.createNotification(admin.getId(), "Grading-policy examples are available",
                    "Compare inactive repeat-course policy examples without changing the active grading rules.",
                    "ACADEMIC", "/admin/grading-policies");
            notifications.createNotification(lecturer.getId(), "Assignment practice is ready",
                    "Your assigned classes include submitted work and a student draft.", "ASSIGNMENT", "/lecturer/assignments");

            notifications.createNotification(lecturer.getId(), "Assessment readiness checklist",
                    "Review your assigned classroom, timetable and published examination details before sharing course instructions.",
                    "CAMPUS_ANNOUNCEMENT", "/announcements");
            notifications.createNotification(lecturer.getId(), "Attendance closeout",
                    "Check that completed sessions have final attendance marks and documented corrections.",
                    "CAMPUS_ANNOUNCEMENT", "/announcements");
            notifications.createNotification(lecturer.getId(), "Coursework review reminder",
                    "Open your assignment queue to review submitted work and save student-visible feedback.",
                    "CAMPUS_ANNOUNCEMENT", "/announcements");

            var active = policies.getActivePolicy();
            // Persist the exact existing fallback scale so the practice policy list
            // shows which standard is active. Never alter a persisted active policy.
            if (active.getId() == null && policies.findByCode(active.getPolicyCode()).isEmpty()) {
                savePolicy(policies, active.getEffectiveStartDate(), admin, active,
                        active.getPolicyCode(), active.getPolicyName(), active.getRepeatPolicy(), true);
            }
            savePolicy(policies, now.toLocalDate(), admin, active, "PRACTICE-HIGHEST",
                    "Practice policy · highest attempt", RepeatCoursePolicy.HIGHEST_ATTEMPT_COUNTS, false);
            savePolicy(policies, now.toLocalDate(), admin, active, "PRACTICE-FIRST",
                    "Practice policy · first attempt", RepeatCoursePolicy.FIRST_ATTEMPT_COUNTS, false);
            savePolicy(policies, now.toLocalDate(), admin, active, MARKER_POLICY,
                    "Practice policy · all attempts", RepeatCoursePolicy.ALL_ATTEMPTS_COUNT, false);
        });
    }

    private static AssignmentForm form(ClassSection section, String title, String prompt, LocalDateTime now,
                                       int ordinal, boolean lateExample, AssignmentStatus status) {
        var form = new AssignmentForm();
        form.setClassSectionId(section.getId());
        form.setTitle(title);
        form.setDescription(prompt);
        form.setInstructions(prompt + " Write a short paragraph that includes one concrete example.");
        form.setAssignmentType(AssignmentType.COURSEWORK);
        form.setSubmissionType(SubmissionType.ONLINE_TEXT);
        form.setOpeningAt(now.minusDays(4));
        form.setDueAt(lateExample ? now.minusHours(4) : now.plusDays(3 + ordinal % 7));
        form.setClosingAt(form.getDueAt().plusDays(2));
        form.setMaxScore(new BigDecimal("20.00"));
        form.setAllowLateSubmission(lateExample);
        form.setStatus(status);
        return form;
    }

    private static void savePolicy(GradingPolicyService service, java.time.LocalDate effectiveStart, User admin,
                                   GradingPolicy source, String code, String name, RepeatCoursePolicy repeatPolicy, boolean active) {
        var form = new GradingPolicyForm();
        form.setPolicyCode(code);
        form.setPolicyName(name);
        form.setEffectiveStartDate(effectiveStart);
        form.setRepeatPolicy(repeatPolicy);
        form.setActive(active);
        form.setWithdrawalExemptFromGpa(source.isWithdrawalExemptFromGpa());
        form.setIncompleteExemptFromGpa(source.isIncompleteExemptFromGpa());
        form.setTransferCreditsExemptFromGpa(source.isTransferCreditsExemptFromGpa());
        form.setMinPassingGradePoint(source.getMinPassingGradePoint());
        form.setEntries(source.getScaleEntries().stream().map(entry -> new GradingScaleEntryForm(
                entry.getGradeLetter(), entry.getMinPercentage(), entry.getMaxPercentage(),
                entry.getGradePoint(), entry.isPassingGrade(), entry.getDescription())).toList());
        service.savePolicy(form, admin.getUsername());
    }
}
