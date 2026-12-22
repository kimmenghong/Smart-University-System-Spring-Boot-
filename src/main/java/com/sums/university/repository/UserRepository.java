package com.sums.university.repository;

import com.sums.university.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    @Query("SELECT u FROM User u WHERE LOWER(u.username) = LOWER(:identifier) " +
           "OR LOWER(u.email) = LOWER(:identifier) " +
           "OR LOWER(u.displayName) = LOWER(:identifier) " +
           "OR REPLACE(LOWER(u.username), ' ', '') = REPLACE(LOWER(:identifier), ' ', '')")
    Optional<User> findByUsernameOrEmail(@Param("identifier") String identifier);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    Optional<User> findByStudentId(Long studentId);

    long countByRoleName(String roleName);

    long countByEnabledTrue();

    long countByEnabledFalse();

    long countByAccountLockedTrue();

    long countByEmailVerifiedFalse();

    long countByStudentIsNull();

    long countByRoleNameAndStudentIsNull(String roleName);

    List<User> findByRoleName(String roleName);

    List<User> findByRoleNameAndStudentIsNull(String roleName);

    @Query("SELECT u FROM User u WHERE LOWER(u.username) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(u.displayName) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "ORDER BY u.id DESC")
    List<User> searchUsers(@Param("query") String query);

    @Query("SELECT u FROM User u WHERE LOWER(u.username) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(u.displayName) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<User> searchUsers(@Param("query") String query, Pageable pageable);

    Page<User> findByRoleName(String roleName, Pageable pageable);

    /** Recent-account cards need only six rows, ordered identically to the full directory. */
    List<User> findTop6ByOrderByIdDesc();

    List<User> findAllByOrderByIdDesc();
}
