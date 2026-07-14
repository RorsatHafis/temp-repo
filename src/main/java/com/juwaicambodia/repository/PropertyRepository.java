package com.juwaicambodia.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.juwaicambodia.entity.Property;
import com.juwaicambodia.enums.PropertyStatus;

public interface PropertyRepository 
        extends JpaRepository<Property, Long>, JpaSpecificationExecutor<Property> {

    Page<Property> findByAgentId(Long agentId, Pageable pageable);

    Page<Property> findByAgentIdAndStatus(Long agentId, PropertyStatus status, Pageable pageable);

    @Query("SELECT p FROM Property p " +
            "JOIN FETCH p.agent " +
            "JOIN FETCH p.province " +
            "WHERE p.id = :id")
    Optional<Property> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT p FROM Property p " +
            "WHERE p.expiresAt < :now " +
            "AND p.status = :status")
    List<Property> findExpiring(
            @Param("now") LocalDateTime now,
            @Param("status") PropertyStatus status
    );

    long countByStatus(PropertyStatus status);

    long countByAgentIdAndStatus(Long agentId, PropertyStatus status);

    long countByAgentId(Long agentId);

    long countByAgentBranchId(Long branchId);

    long countByAgentBranchIdAndStatus(Long branchId, PropertyStatus status);
    
}
