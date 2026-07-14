package com.juwaicambodia.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.juwaicambodia.entity.User;
import com.juwaicambodia.enums.Role;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByRole(Role role);
    
}
