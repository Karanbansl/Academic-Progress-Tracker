package com.courseprogress.tracker.repository;

import com.courseprogress.tracker.entity.LocalAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LocalAccountRepository extends JpaRepository<LocalAccount, Long> {

    Optional<LocalAccount> findByUsernameIgnoreCase(String username);
}
