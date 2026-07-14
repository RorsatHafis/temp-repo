package com.juwaicambodia.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.juwaicambodia.entity.Branch;

public interface BranchRepository extends JpaRepository<Branch, Long> {
    Optional<Branch> findByCodeIgnoreCase(String code);
    List<Branch> findAllByOrderByNameAsc();
}
