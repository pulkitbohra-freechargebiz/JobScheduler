package com.JobSchedulingNotification.JobSchedulingProject.repository;

import com.JobSchedulingNotification.JobSchedulingProject.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByUserId(UUID userId);
    Optional<User> findByEmail(String email);
}
