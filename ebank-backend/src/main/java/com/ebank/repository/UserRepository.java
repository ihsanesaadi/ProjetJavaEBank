package com.ebank.repository;

import com.ebank.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByLogin(String login);
    Optional<User> findByEmail(String email);
    Optional<User> findByNumeroIdentite(String numeroIdentite);
    boolean existsByEmail(String email);
    boolean existsByNumeroIdentite(String numeroIdentite);
}
