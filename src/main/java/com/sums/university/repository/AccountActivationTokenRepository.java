package com.sums.university.repository;

import com.sums.university.entity.AccountActivationToken;
import com.sums.university.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountActivationTokenRepository extends JpaRepository<AccountActivationToken, Long> {
    Optional<AccountActivationToken> findByTokenHash(String tokenHash);
    Optional<AccountActivationToken> findTopByUserOrderByCreatedAtDesc(User user);
    void deleteByUser(User user);
}
