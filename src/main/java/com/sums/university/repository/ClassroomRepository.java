package com.sums.university.repository;

import com.sums.university.entity.Classroom;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClassroomRepository extends JpaRepository<Classroom, Long> {

    List<Classroom> findByActiveTrueOrderByRoomCodeAsc();

    List<Classroom> findAllByOrderByBuildingNameAscRoomCodeAsc();

    Optional<Classroom> findByBuildingNameAndRoomCode(String buildingName, String roomCode);

    Optional<Classroom> findByRoomCode(String roomCode);

    boolean existsByBuildingNameAndRoomCode(String buildingName, String roomCode);

    long countByActiveTrue();
}
