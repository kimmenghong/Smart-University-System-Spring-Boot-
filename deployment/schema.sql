-- AGU SUMS schema snapshot generated from the existing JPA model on disposable MySQL 8.0.
-- NEW EMPTY DATABASES ONLY. No accounts or academic records are included.
CREATE TABLE `academic_audit_logs` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `action` varchar(60) NOT NULL,
  `details` text,
  `ip_address` varchar(50) DEFAULT NULL,
  `operator_username` varchar(50) NOT NULL,
  `target_entity` varchar(60) NOT NULL,
  `target_entity_id` bigint DEFAULT NULL,
  `timestamp` datetime(6) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_acad_audit_operator` (`operator_username`),
  KEY `idx_acad_audit_action` (`action`),
  KEY `idx_acad_audit_target` (`target_entity`,`target_entity_id`),
  KEY `idx_acad_audit_time` (`timestamp`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `academic_standing_policies` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `action_required` varchar(255) DEFAULT NULL,
  `active` bit(1) NOT NULL,
  `max_cgpa` decimal(4,2) NOT NULL,
  `min_cgpa` decimal(4,2) NOT NULL,
  `min_completed_credits` int DEFAULT NULL,
  `policy_name` varchar(100) NOT NULL,
  `standing` enum('ACADEMIC_PROBATION','ACADEMIC_SUSPENSION','ACADEMIC_WARNING','DEANS_LIST','GOOD_STANDING','HONORS','PENDING_EVALUATION') NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `audit_logs` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `action` varchar(100) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `details` varchar(1000) DEFAULT NULL,
  `ip_address` varchar(50) DEFAULT NULL,
  `user_id` bigint DEFAULT NULL,
  `username` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_audit_created_at` (`created_at`),
  KEY `idx_audit_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `classrooms` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `building_name` varchar(80) NOT NULL,
  `capacity` int NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `room_code` varchar(30) NOT NULL,
  `room_name` varchar(100) DEFAULT NULL,
  `room_type` enum('AUDITORIUM','COMPUTER_LAB','LECTURE_ROOM','SCIENCE_LAB','SEMINAR_ROOM') NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_classroom_building_code` (`building_name`,`room_code`),
  KEY `idx_classroom_building_code` (`building_name`,`room_code`),
  KEY `idx_classroom_active` (`active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `courses` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `code` varchar(30) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `credits` int NOT NULL,
  `department` varchar(100) DEFAULT NULL,
  `description` text,
  `title` varchar(150) NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_courses_code` (`code`),
  KEY `idx_courses_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `grade_audit_logs` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `action` varchar(50) NOT NULL,
  `assessment_score_id` bigint DEFAULT NULL,
  `changed_at` datetime(6) NOT NULL,
  `changed_by` varchar(100) NOT NULL,
  `class_section_id` bigint DEFAULT NULL,
  `correlation_id` varchar(100) DEFAULT NULL,
  `course_grade_summary_id` bigint DEFAULT NULL,
  `ip_address` varchar(45) DEFAULT NULL,
  `new_value` text,
  `old_value` text,
  `publication_id` bigint DEFAULT NULL,
  `reason` text,
  PRIMARY KEY (`id`),
  KEY `idx_grade_audit_action` (`action`),
  KEY `idx_grade_audit_section` (`class_section_id`),
  KEY `idx_grade_audit_score` (`assessment_score_id`),
  KEY `idx_grade_audit_pub` (`publication_id`),
  KEY `idx_grade_audit_changed_at` (`changed_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `grading_policies` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `created_by` varchar(100) DEFAULT NULL,
  `effective_end_date` date DEFAULT NULL,
  `effective_start_date` date DEFAULT NULL,
  `incomplete_exempt_from_gpa` bit(1) NOT NULL,
  `min_passing_grade_point` decimal(4,2) DEFAULT NULL,
  `policy_code` varchar(50) NOT NULL,
  `policy_name` varchar(150) NOT NULL,
  `repeat_policy` enum('ALL_ATTEMPTS_COUNT','FIRST_ATTEMPT_COUNTS','HIGHEST_ATTEMPT_COUNTS','LATEST_ATTEMPT_COUNTS') NOT NULL,
  `transfer_credits_exempt_from_gpa` bit(1) NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `version` bigint NOT NULL,
  `withdrawal_exempt_from_gpa` bit(1) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_grading_policies_code` (`policy_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `grading_scale_entries` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `description` varchar(100) DEFAULT NULL,
  `grade_letter` varchar(10) NOT NULL,
  `grade_point` decimal(4,2) NOT NULL,
  `max_percentage` decimal(5,2) NOT NULL,
  `min_percentage` decimal(5,2) NOT NULL,
  `passing_grade` bit(1) NOT NULL,
  `sort_order` int DEFAULT NULL,
  `policy_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_scale_entries_policy_letter` (`policy_id`,`grade_letter`),
  KEY `idx_scale_entries_policy` (`policy_id`),
  CONSTRAINT `FK6i6vmefvtbapjdb0v1ohscxdd` FOREIGN KEY (`policy_id`) REFERENCES `grading_policies` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `grading_scales` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `description` varchar(100) DEFAULT NULL,
  `grade_letter` varchar(10) NOT NULL,
  `grade_point` decimal(4,2) NOT NULL,
  `max_score` decimal(5,2) NOT NULL,
  `min_score` decimal(5,2) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_grading_scale_letter` (`grade_letter`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `roles` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `description` varchar(255) DEFAULT NULL,
  `name` varchar(50) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_roles_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `students` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `email` varchar(190) NOT NULL,
  `first_name` varchar(100) NOT NULL,
  `last_name` varchar(100) NOT NULL,
  `phone` varchar(30) DEFAULT NULL,
  `student_code` varchar(30) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_students_student_code` (`student_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `account_locked` bit(1) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `display_name` varchar(100) DEFAULT NULL,
  `email` varchar(120) NOT NULL,
  `email_verified` bit(1) NOT NULL,
  `enabled` bit(1) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `username` varchar(50) NOT NULL,
  `role_id` bigint NOT NULL,
  `student_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_users_username` (`username`),
  UNIQUE KEY `uk_users_email` (`email`),
  UNIQUE KEY `UKqh3otyipv2k9hqte4a1abcyhq` (`student_id`),
  KEY `idx_users_username` (`username`),
  KEY `idx_users_email` (`email`),
  KEY `FKp56c1712k691lhsyewcssf40f` (`role_id`),
  CONSTRAINT `FKc8nfkx91xbh5fv7a02092q1ip` FOREIGN KEY (`student_id`) REFERENCES `students` (`id`),
  CONSTRAINT `FKp56c1712k691lhsyewcssf40f` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `academic_standing_records` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `academic_year` varchar(30) NOT NULL,
  `action_required` varchar(255) DEFAULT NULL,
  `cumulative_gpa` decimal(4,2) DEFAULT NULL,
  `evaluated_at` datetime(6) NOT NULL,
  `evaluated_by` varchar(100) DEFAULT NULL,
  `semester` varchar(50) NOT NULL,
  `semester_gpa` decimal(4,2) DEFAULT NULL,
  `standing` enum('ACADEMIC_PROBATION','ACADEMIC_SUSPENSION','ACADEMIC_WARNING','DEANS_LIST','GOOD_STANDING','HONORS','PENDING_EVALUATION') NOT NULL,
  `student_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_standing_student_period` (`student_id`,`academic_year`,`semester`),
  KEY `idx_standing_records_student` (`student_id`),
  KEY `idx_standing_records_period` (`academic_year`,`semester`),
  CONSTRAINT `FKacdpmts7788cf2lamr0hw281j` FOREIGN KEY (`student_id`) REFERENCES `students` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `account_activation_tokens` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `expires_at` datetime(6) NOT NULL,
  `token_hash` varchar(128) NOT NULL,
  `used_at` datetime(6) DEFAULT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_aat_token_hash` (`token_hash`),
  KEY `FK9yaorit4f4db5tuvkblr7q3ow` (`user_id`),
  CONSTRAINT `FK9yaorit4f4db5tuvkblr7q3ow` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `class_sections` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `academic_year` varchar(30) NOT NULL,
  `capacity` int NOT NULL,
  `classroom` varchar(100) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `section_code` varchar(30) NOT NULL,
  `semester` varchar(50) NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `course_id` bigint NOT NULL,
  `lecturer_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_section_course_code_sem` (`course_id`,`section_code`,`semester`,`academic_year`),
  KEY `idx_sections_course` (`course_id`),
  KEY `idx_sections_lecturer` (`lecturer_id`),
  CONSTRAINT `FK695u7g15n5nfnaskhw3nhnsbw` FOREIGN KEY (`course_id`) REFERENCES `courses` (`id`),
  CONSTRAINT `FKpk6r3lpkrnvik4ctschg2wjj3` FOREIGN KEY (`lecturer_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `course_grade_summaries` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `calculated_at` datetime(6) DEFAULT NULL,
  `calculation_policy_version` varchar(50) DEFAULT NULL,
  `calculation_status` enum('CALCULATED','EXEMPT','INCOMPLETE','POLICY_VIOLATION') NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `final_percentage` decimal(5,2) DEFAULT NULL,
  `grade_points` decimal(4,2) DEFAULT NULL,
  `letter_grade` varchar(10) DEFAULT NULL,
  `missing_components` text,
  `updated_at` datetime(6) DEFAULT NULL,
  `version` bigint NOT NULL,
  `class_section_id` bigint NOT NULL,
  `student_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_grade_summary_section_student` (`class_section_id`,`student_id`),
  KEY `idx_summary_section` (`class_section_id`),
  KEY `idx_summary_student` (`student_id`),
  CONSTRAINT `FKjt0abbgqpa12hw9kpo2emd2q` FOREIGN KEY (`student_id`) REFERENCES `students` (`id`),
  CONSTRAINT `FKqshijjou44ht2lc79o0tef3jk` FOREIGN KEY (`class_section_id`) REFERENCES `class_sections` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `enrollments` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `enrollment_date` date NOT NULL,
  `status` enum('COMPLETED','DROPPED','ENROLLED','TRANSFERRED','WITHDRAWN') NOT NULL,
  `class_section_id` bigint NOT NULL,
  `student_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_enrollment_student_section` (`student_id`,`class_section_id`),
  KEY `idx_enrollments_student` (`student_id`),
  KEY `idx_enrollments_section` (`class_section_id`),
  CONSTRAINT `FK8kf1u1857xgo56xbfmnif2c51` FOREIGN KEY (`student_id`) REFERENCES `students` (`id`),
  CONSTRAINT `FK9xglt4dyymhq2wo3iywgbl3gy` FOREIGN KEY (`class_section_id`) REFERENCES `class_sections` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `gpa_snapshots` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `academic_year` varchar(30) NOT NULL,
  `attempted_credits` int NOT NULL,
  `calculated_at` datetime(6) NOT NULL,
  `calculation_status` varchar(30) NOT NULL,
  `cumulative_gpa` decimal(4,2) DEFAULT NULL,
  `earned_credits` int NOT NULL,
  `gpa_credits` int NOT NULL,
  `grading_policy_version` varchar(50) DEFAULT NULL,
  `published_at` datetime(6) DEFAULT NULL,
  `semester` varchar(50) NOT NULL,
  `semester_gpa` decimal(4,2) DEFAULT NULL,
  `source_grade_revision` bigint DEFAULT NULL,
  `total_quality_points` decimal(8,2) DEFAULT NULL,
  `version` bigint NOT NULL,
  `student_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_gpa_snapshot_student_period` (`student_id`,`academic_year`,`semester`),
  KEY `idx_gpa_snapshots_student` (`student_id`),
  KEY `idx_gpa_snapshots_period` (`academic_year`,`semester`),
  CONSTRAINT `FKa6p19txfiukgjnl1i0b8ghx85` FOREIGN KEY (`student_id`) REFERENCES `students` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `grade_publications` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `academic_period_id` bigint DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `published_at` datetime(6) DEFAULT NULL,
  `published_by_username` varchar(100) DEFAULT NULL,
  `rejection_reason` text,
  `remarks` varchar(500) DEFAULT NULL,
  `reviewed_at` datetime(6) DEFAULT NULL,
  `reviewed_by` varchar(100) DEFAULT NULL,
  `status` enum('APPROVED','ARCHIVED','DRAFT','PUBLISHED','REJECTED','SUBMITTED','SUPERSEDED','UNDER_REVIEW') NOT NULL,
  `submitted_at` datetime(6) DEFAULT NULL,
  `submitted_by` varchar(100) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `version` bigint NOT NULL,
  `class_section_id` bigint NOT NULL,
  `published_by_user_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_gradepubs_section` (`class_section_id`),
  KEY `idx_gradepubs_status` (`status`),
  KEY `FKpetct9frtmll5ydi2qjuhk6m0` (`published_by_user_id`),
  CONSTRAINT `FKmo5u82rdobhbyulc0nxrymmyo` FOREIGN KEY (`class_section_id`) REFERENCES `class_sections` (`id`),
  CONSTRAINT `FKpetct9frtmll5ydi2qjuhk6m0` FOREIGN KEY (`published_by_user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `notifications` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `category` varchar(50) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `is_read` bit(1) NOT NULL,
  `message` varchar(1000) NOT NULL,
  `read_at` datetime(6) DEFAULT NULL,
  `target_url` varchar(255) DEFAULT NULL,
  `title` varchar(150) NOT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_notifications_user_id` (`user_id`),
  KEY `idx_notifications_is_read` (`is_read`),
  CONSTRAINT `FK9y21adhxn0ayjhfocscqox7bh` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `password_reset_tokens` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `expires_at` datetime(6) NOT NULL,
  `token_hash` varchar(128) NOT NULL,
  `used_at` datetime(6) DEFAULT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_prt_token_hash` (`token_hash`),
  KEY `FKk3ndxg5xp6v7wd4gjyusp15gq` (`user_id`),
  CONSTRAINT `FKk3ndxg5xp6v7wd4gjyusp15gq` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `assessments` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `assessment_code` varchar(50) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `created_by` varchar(80) DEFAULT NULL,
  `description` text,
  `due_date` datetime(6) DEFAULT NULL,
  `instructions` text,
  `max_score` decimal(6,2) NOT NULL,
  `result_publication_status` enum('PUBLISHED','UNPUBLISHED') NOT NULL,
  `published` bit(1) NOT NULL,
  `assessment_status` enum('ACTIVE','ARCHIVED','CANCELLED','COMPLETED','DRAFT','SCHEDULED') NOT NULL,
  `title` varchar(150) NOT NULL,
  `type` enum('ASSIGNMENT','FINAL','MIDTERM','OTHER','PRACTICAL','PROJECT','QUIZ') NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `version` bigint NOT NULL,
  `weight_percentage` decimal(5,2) NOT NULL,
  `class_section_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_assessments_section` (`class_section_id`),
  KEY `idx_assessments_type` (`type`),
  KEY `idx_assessments_status` (`assessment_status`),
  KEY `idx_assessments_pub_status` (`result_publication_status`),
  CONSTRAINT `FK4q12s84jp53hclk5uy53mj9po` FOREIGN KEY (`class_section_id`) REFERENCES `class_sections` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `assignments` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `allow_late_submission` bit(1) NOT NULL,
  `assignment_type` enum('COURSEWORK','HOMEWORK','LAB_WORK','OTHER','PRACTICAL','PRESENTATION','PROJECT','READING','RESEARCH') NOT NULL,
  `closing_at` datetime(6) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` text,
  `due_at` datetime(6) NOT NULL,
  `instructions` text,
  `late_policy_code` varchar(50) DEFAULT NULL,
  `max_score` decimal(6,2) NOT NULL,
  `opening_at` datetime(6) DEFAULT NULL,
  `published_at` datetime(6) DEFAULT NULL,
  `status` enum('ARCHIVED','CANCELLED','CLOSED','DRAFT','PUBLISHED','SCHEDULED') NOT NULL,
  `submission_type` enum('BOTH','EXTERNAL','FILE_UPLOAD','NO_SUBMISSION','ONLINE_TEXT') NOT NULL,
  `title` varchar(200) NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `version` bigint NOT NULL,
  `assessment_id` bigint DEFAULT NULL,
  `class_section_id` bigint NOT NULL,
  `created_by_user_id` bigint DEFAULT NULL,
  `published_by` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_assignments_section` (`class_section_id`),
  KEY `idx_assignments_status` (`status`),
  KEY `idx_assignments_type` (`assignment_type`),
  KEY `FKjxvcwqpvo6bx7pogrgawqryaj` (`assessment_id`),
  KEY `FKg1pdwy4nqwp69jtnk4rb00nrr` (`created_by_user_id`),
  KEY `FKkcfnwa0sjisbwpdt9uk4lxg6l` (`published_by`),
  CONSTRAINT `FKe4h4hfupgw5bo7q2n31m0250w` FOREIGN KEY (`class_section_id`) REFERENCES `class_sections` (`id`),
  CONSTRAINT `FKg1pdwy4nqwp69jtnk4rb00nrr` FOREIGN KEY (`created_by_user_id`) REFERENCES `users` (`id`),
  CONSTRAINT `FKjxvcwqpvo6bx7pogrgawqryaj` FOREIGN KEY (`assessment_id`) REFERENCES `assessments` (`id`),
  CONSTRAINT `FKkcfnwa0sjisbwpdt9uk4lxg6l` FOREIGN KEY (`published_by`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `class_schedules` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `classroom` varchar(80) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `created_by` varchar(50) DEFAULT NULL,
  `day_of_week` enum('FRIDAY','MONDAY','SATURDAY','SUNDAY','THURSDAY','TUESDAY','WEDNESDAY') NOT NULL,
  `effective_end_date` date DEFAULT NULL,
  `effective_start_date` date DEFAULT NULL,
  `end_time` time NOT NULL,
  `start_time` time NOT NULL,
  `status` enum('ACTIVE','CANCELLED','DEACTIVATED') NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `updated_by` varchar(50) DEFAULT NULL,
  `version` bigint NOT NULL,
  `class_section_id` bigint NOT NULL,
  `classroom_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_schedules_section` (`class_section_id`),
  KEY `idx_schedules_day_time` (`day_of_week`,`start_time`,`end_time`),
  KEY `idx_schedules_classroom` (`classroom`),
  KEY `FKb98pjke30m35glxswkjfg158q` (`classroom_id`),
  CONSTRAINT `FKb98pjke30m35glxswkjfg158q` FOREIGN KEY (`classroom_id`) REFERENCES `classrooms` (`id`),
  CONSTRAINT `FKl3icmuitx83funi6iimwkha6o` FOREIGN KEY (`class_section_id`) REFERENCES `class_sections` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `examination_schedules` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `classroom` varchar(80) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `end_time` time NOT NULL,
  `exam_date` date NOT NULL,
  `examination_mode` enum('HYBRID','IN_PERSON','ONLINE') NOT NULL,
  `special_instructions` text,
  `start_time` time NOT NULL,
  `status` enum('CANCELLED','COMPLETED','IN_PROGRESS','POSTPONED','SCHEDULED') NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `version` bigint NOT NULL,
  `assessment_id` bigint NOT NULL,
  `classroom_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKip3q8dnoqil4lfnm7dwv4vc9b` (`assessment_id`),
  KEY `idx_exam_sched_assessment` (`assessment_id`),
  KEY `idx_exam_sched_date` (`exam_date`,`start_time`,`end_time`),
  KEY `idx_exam_sched_status` (`status`),
  KEY `idx_exam_sched_mode` (`examination_mode`),
  KEY `FK2518u34sveh1papdh4bfchdtu` (`classroom_id`),
  CONSTRAINT `FK2518u34sveh1papdh4bfchdtu` FOREIGN KEY (`classroom_id`) REFERENCES `classrooms` (`id`),
  CONSTRAINT `FKpa2hr1fh0mj3g4ox9m8chv4l1` FOREIGN KEY (`assessment_id`) REFERENCES `assessments` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `assessment_scores` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `feedback` text,
  `graded_at` datetime(6) DEFAULT NULL,
  `graded_by` varchar(50) DEFAULT NULL,
  `grading_status` varchar(30) DEFAULT NULL,
  `published_at` datetime(6) DEFAULT NULL,
  `score` decimal(6,2) DEFAULT NULL,
  `version` bigint NOT NULL,
  `assessment_id` bigint NOT NULL,
  `student_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_score_assessment_student` (`assessment_id`,`student_id`),
  KEY `idx_scores_assessment` (`assessment_id`),
  KEY `idx_scores_student` (`student_id`),
  CONSTRAINT `FK24mcv6bl13g7wcm0t3j3m6orh` FOREIGN KEY (`student_id`) REFERENCES `students` (`id`),
  CONSTRAINT `FKonfg2ixjv6on8av7rsh9w25pd` FOREIGN KEY (`assessment_id`) REFERENCES `assessments` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `assignment_attachments` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `attachment_status` varchar(50) NOT NULL,
  `checksum` varchar(100) DEFAULT NULL,
  `content_type` varchar(100) DEFAULT NULL,
  `file_size` bigint NOT NULL,
  `original_filename` varchar(255) NOT NULL,
  `scan_status` varchar(50) NOT NULL,
  `storage_key` varchar(255) NOT NULL,
  `stored_filename` varchar(255) NOT NULL,
  `uploaded_at` datetime(6) NOT NULL,
  `assignment_id` bigint NOT NULL,
  `uploaded_by` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_attachment_assignment` (`assignment_id`),
  KEY `FKcpufvupeow2q4p0r2u04108w1` (`uploaded_by`),
  CONSTRAINT `FKcpufvupeow2q4p0r2u04108w1` FOREIGN KEY (`uploaded_by`) REFERENCES `users` (`id`),
  CONSTRAINT `FKlb839qd5wnspbndu06gb31adp` FOREIGN KEY (`assignment_id`) REFERENCES `assignments` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `assignment_extensions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `approved_at` datetime(6) NOT NULL,
  `approved_by` varchar(100) NOT NULL,
  `extended_closing_at` datetime(6) DEFAULT NULL,
  `extended_due_at` datetime(6) NOT NULL,
  `reason` varchar(500) DEFAULT NULL,
  `assignment_id` bigint NOT NULL,
  `student_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_assignment_student_extension` (`assignment_id`,`student_id`),
  KEY `idx_ext_assignment` (`assignment_id`),
  KEY `idx_ext_student` (`student_id`),
  CONSTRAINT `FK2y4s5vc40ad9gjo82bodldlfc` FOREIGN KEY (`assignment_id`) REFERENCES `assignments` (`id`),
  CONSTRAINT `FK98dn0e7s4fyenr20eeqovay16` FOREIGN KEY (`student_id`) REFERENCES `students` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `assignment_submissions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `content_type` varchar(100) DEFAULT NULL,
  `current_attempt_number` int NOT NULL,
  `feedback` text,
  `file_path` varchar(255) DEFAULT NULL,
  `file_size_bytes` bigint DEFAULT NULL,
  `first_submitted_at` datetime(6) DEFAULT NULL,
  `grade` decimal(6,2) DEFAULT NULL,
  `graded_at` datetime(6) DEFAULT NULL,
  `graded_by` varchar(50) DEFAULT NULL,
  `is_late` bit(1) NOT NULL,
  `last_submitted_at` datetime(6) DEFAULT NULL,
  `original_file_name` varchar(200) DEFAULT NULL,
  `returned_at` datetime(6) DEFAULT NULL,
  `status` enum('CANCELLED','DRAFT','GRADED','LATE','LATE_SUBMITTED','NOT_SUBMITTED','RETURNED','RETURNED_FOR_REVISION','SUBMITTED','UNDER_REVIEW') NOT NULL,
  `submission_text` text,
  `submitted_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `assignment_id` bigint NOT NULL,
  `student_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_submission_assignment_student` (`assignment_id`,`student_id`),
  KEY `idx_submissions_assignment` (`assignment_id`),
  KEY `idx_submissions_student` (`student_id`),
  CONSTRAINT `FKix5j5yhosm3rle137aqkm6wgn` FOREIGN KEY (`student_id`) REFERENCES `students` (`id`),
  CONSTRAINT `FKm7i7ubgh7y2n6mvg8muw62oax` FOREIGN KEY (`assignment_id`) REFERENCES `assignments` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `attendance_sessions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `created_by` varchar(50) DEFAULT NULL,
  `end_time` time DEFAULT NULL,
  `finalized_at` datetime(6) DEFAULT NULL,
  `finalized_by` varchar(50) DEFAULT NULL,
  `session_date` date NOT NULL,
  `start_time` time DEFAULT NULL,
  `status` enum('CANCELLED','COMPLETED','DRAFT','FINALIZED','OPEN','SCHEDULED') NOT NULL,
  `topic` varchar(200) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `version` bigint NOT NULL,
  `class_schedule_id` bigint DEFAULT NULL,
  `class_section_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_att_sess_section` (`class_section_id`),
  KEY `idx_att_sess_date` (`session_date`),
  KEY `idx_att_sess_schedule` (`class_schedule_id`),
  KEY `idx_att_sess_status` (`status`),
  CONSTRAINT `FK87s3774nsf98rxxh9pbklsld8` FOREIGN KEY (`class_schedule_id`) REFERENCES `class_schedules` (`id`),
  CONSTRAINT `FKh9g7i6145bonawbqhd3u0kdri` FOREIGN KEY (`class_section_id`) REFERENCES `class_sections` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `assignment_submission_attempts` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `attempt_number` int NOT NULL,
  `attempt_status` enum('CANCELLED','DRAFT','GRADED','LATE_SUBMITTED','RETURNED_FOR_REVISION','SUBMITTED','UNDER_REVIEW') NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `deadline_snapshot` datetime(6) DEFAULT NULL,
  `is_late` bit(1) NOT NULL,
  `score` decimal(6,2) DEFAULT NULL,
  `submitted_at` datetime(6) DEFAULT NULL,
  `submitted_text` longtext,
  `updated_at` datetime(6) DEFAULT NULL,
  `version` bigint NOT NULL,
  `submission_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_submission_attempt_number` (`submission_id`,`attempt_number`),
  KEY `idx_attempt_submission` (`submission_id`),
  KEY `idx_attempt_status` (`attempt_status`),
  CONSTRAINT `FK7ts0f9lg6w3hl40ji13d27u8t` FOREIGN KEY (`submission_id`) REFERENCES `assignment_submissions` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `attendance_records` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `recorded_at` datetime(6) NOT NULL,
  `recorded_by` varchar(50) DEFAULT NULL,
  `remarks` varchar(255) DEFAULT NULL,
  `status` enum('ABSENT','EXCUSED','LATE','PRESENT','UNMARKED') NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `version` bigint NOT NULL,
  `attendance_session_id` bigint NOT NULL,
  `student_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_att_rec_session_student` (`attendance_session_id`,`student_id`),
  KEY `idx_att_rec_session` (`attendance_session_id`),
  KEY `idx_att_rec_student` (`student_id`),
  KEY `idx_att_rec_status` (`status`),
  CONSTRAINT `FKb5ijilkgrgx66qn66iajdkyb9` FOREIGN KEY (`student_id`) REFERENCES `students` (`id`),
  CONSTRAINT `FKbeajy0xxweanmk3g7aujtf5bj` FOREIGN KEY (`attendance_session_id`) REFERENCES `attendance_sessions` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `submission_attachments` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `attachment_status` varchar(30) NOT NULL,
  `checksum_sha256` varchar(64) DEFAULT NULL,
  `detected_content_type` varchar(100) DEFAULT NULL,
  `file_size_bytes` bigint NOT NULL,
  `original_filename` varchar(255) NOT NULL,
  `scan_status` varchar(30) NOT NULL,
  `storage_key` varchar(255) NOT NULL,
  `stored_filename` varchar(255) NOT NULL,
  `uploaded_at` datetime(6) NOT NULL,
  `uploaded_by` varchar(100) DEFAULT NULL,
  `attempt_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_sub_att_attempt` (`attempt_id`),
  CONSTRAINT `FKfivubnx9o14tr0gen3peosav9` FOREIGN KEY (`attempt_id`) REFERENCES `assignment_submission_attempts` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `submission_feedback` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `areas_for_improvement` text,
  `created_at` datetime(6) NOT NULL,
  `general_feedback` longtext,
  `internal_notes` text,
  `is_student_visible` bit(1) NOT NULL,
  `lecturer_id` bigint DEFAULT NULL,
  `lecturer_name` varchar(100) DEFAULT NULL,
  `revision_instructions` text,
  `strengths` text,
  `updated_at` datetime(6) DEFAULT NULL,
  `attempt_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_feedback_attempt` (`attempt_id`),
  CONSTRAINT `FKoga1g4cgdjeqxvcgik7ce2ij8` FOREIGN KEY (`attempt_id`) REFERENCES `assignment_submission_attempts` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `attendance_change_logs` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `changed_at` datetime(6) NOT NULL,
  `changed_by` varchar(50) NOT NULL,
  `correction_reason` varchar(500) NOT NULL,
  `new_status` enum('ABSENT','EXCUSED','LATE','PRESENT','UNMARKED') NOT NULL,
  `previous_status` enum('ABSENT','EXCUSED','LATE','PRESENT','UNMARKED') DEFAULT NULL,
  `attendance_record_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_att_log_record` (`attendance_record_id`),
  KEY `idx_att_log_changed_at` (`changed_at`),
  KEY `idx_att_log_changed_by` (`changed_by`),
  CONSTRAINT `FKcyg6a4tmrxncnxlw3ehscb6ct` FOREIGN KEY (`attendance_record_id`) REFERENCES `attendance_records` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

