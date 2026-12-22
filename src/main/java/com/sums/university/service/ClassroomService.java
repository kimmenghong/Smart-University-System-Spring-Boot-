package com.sums.university.service;

import com.sums.university.dto.classroom.ClassroomDTO;
import com.sums.university.dto.classroom.ClassroomForm;
import com.sums.university.entity.AcademicAuditLog;
import com.sums.university.entity.Classroom;
import com.sums.university.repository.AcademicAuditLogRepository;
import com.sums.university.repository.ClassroomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class ClassroomService {

    private final ClassroomRepository classroomRepository;
    private final AcademicAuditLogRepository auditLogRepository;

    public ClassroomService(ClassroomRepository classroomRepository,
                            AcademicAuditLogRepository auditLogRepository) {
        this.classroomRepository = classroomRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional(readOnly = true)
    public List<ClassroomDTO> getAllClassrooms() {
        return classroomRepository.findAllByOrderByBuildingNameAscRoomCodeAsc().stream()
                .map(ClassroomDTO::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ClassroomDTO> getActiveRooms() {
        return classroomRepository.findByActiveTrueOrderByRoomCodeAsc().stream()
                .map(ClassroomDTO::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Classroom getClassroomById(Long id) {
        return classroomRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Classroom not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public Optional<Classroom> findByRoomCode(String roomCode) {
        if (roomCode == null || roomCode.isBlank()) {
            return Optional.empty();
        }
        return classroomRepository.findByRoomCode(roomCode.trim());
    }

    public Classroom createClassroom(ClassroomForm form, String operatorUsername) {
        String building = form.getBuildingName().trim();
        String code = form.getRoomCode().trim();

        if (classroomRepository.existsByBuildingNameAndRoomCode(building, code)) {
            throw new IllegalArgumentException("A classroom with code '" + code + "' in building '" + building + "' already exists.");
        }

        if (form.getCapacity() == null || form.getCapacity() < 1) {
            throw new IllegalArgumentException("Room capacity must be at least 1 student seat.");
        }

        Classroom classroom = new Classroom(
                building,
                code,
                form.getRoomName() != null ? form.getRoomName().trim() : null,
                form.getCapacity(),
                form.getRoomType()
        );
        classroom.setActive(form.isActive());

        Classroom saved = classroomRepository.save(classroom);

        auditLogRepository.save(new AcademicAuditLog(
                operatorUsername != null ? operatorUsername : "SYSTEM",
                "CLASSROOM_CREATED",
                "Classroom",
                saved.getId(),
                "Created classroom " + saved.getFullDisplayName() + " with capacity " + saved.getCapacity(),
                "127.0.0.1"
        ));

        return saved;
    }

    public Classroom updateClassroom(Long id, ClassroomForm form, String operatorUsername) {
        Classroom classroom = getClassroomById(id);
        String building = form.getBuildingName().trim();
        String code = form.getRoomCode().trim();

        Optional<Classroom> existing = classroomRepository.findByBuildingNameAndRoomCode(building, code);
        if (existing.isPresent() && !existing.get().getId().equals(id)) {
            throw new IllegalArgumentException("A classroom with code '" + code + "' in building '" + building + "' already exists.");
        }

        if (form.getCapacity() == null || form.getCapacity() < 1) {
            throw new IllegalArgumentException("Room capacity must be at least 1 student seat.");
        }

        classroom.setBuildingName(building);
        classroom.setRoomCode(code);
        classroom.setRoomName(form.getRoomName() != null ? form.getRoomName().trim() : null);
        classroom.setCapacity(form.getCapacity());
        classroom.setRoomType(form.getRoomType());
        classroom.setActive(form.isActive());

        Classroom updated = classroomRepository.save(classroom);

        auditLogRepository.save(new AcademicAuditLog(
                operatorUsername != null ? operatorUsername : "SYSTEM",
                "CLASSROOM_UPDATED",
                "Classroom",
                updated.getId(),
                "Updated classroom " + updated.getFullDisplayName() + " (capacity " + updated.getCapacity() + ")",
                "127.0.0.1"
        ));

        return updated;
    }

    public void toggleClassroomActive(Long id, String operatorUsername) {
        Classroom classroom = getClassroomById(id);
        classroom.setActive(!classroom.isActive());
        classroomRepository.save(classroom);

        auditLogRepository.save(new AcademicAuditLog(
                operatorUsername != null ? operatorUsername : "SYSTEM",
                "CLASSROOM_STATUS_TOGGLED",
                "Classroom",
                id,
                "Toggled classroom " + classroom.getFullDisplayName() + " active status to " + classroom.isActive(),
                "127.0.0.1"
        ));
    }

    public void validateClassroomForScheduling(Classroom classroom, int requiredCapacity) {
        if (classroom == null) {
            throw new IllegalArgumentException("Classroom cannot be null.");
        }
        if (!classroom.isActive()) {
            throw new IllegalStateException("Classroom '" + classroom.getFullDisplayName() + "' is inactive and cannot receive new schedules.");
        }
        if (requiredCapacity > 0 && classroom.getCapacity() < requiredCapacity) {
            throw new IllegalArgumentException("Classroom capacity (" + classroom.getCapacity() +
                    ") is insufficient for class section capacity requirement (" + requiredCapacity + ").");
        }
    }
}
