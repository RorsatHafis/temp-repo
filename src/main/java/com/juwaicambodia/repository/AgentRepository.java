package com.juwaicambodia.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.juwaicambodia.entity.Agent;
import com.juwaicambodia.entity.User;
import com.juwaicambodia.enums.AgentStatus;

public interface AgentRepository extends JpaRepository<Agent, Long> {

    Optional<Agent> findByUserId(Long userId);

    Optional<Agent> findByUser(User user);

    Page<Agent> findByStatus(AgentStatus status, Pageable pageable);

    Page<Agent> findByProvinceId(Long provinceId, Pageable pageable);

    Page<Agent> findByBranchId(Long branchId, Pageable pageable);

    Page<Agent> findByBranchIdAndStatus(Long branchId, AgentStatus status, Pageable pageable);

    List<Agent> findByExpiryDateBeforeAndStatus(LocalDate date, AgentStatus status);

    long countByStatus(AgentStatus status);

    long countByBranchId(Long branchId);

    long countByBranchIdAndStatus(Long branchId, AgentStatus status);

    boolean existsByUserId(Long userId);

    @Query("SELECT a FROM Agent a JOIN FETCH a.user JOIN FETCH a.province WHERE a.id = :id")
    Optional<Agent> findByIdWithDetails(@Param("id") Long id);
    
}
