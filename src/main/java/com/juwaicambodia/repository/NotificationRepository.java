package com.juwaicambodia.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.juwaicambodia.entity.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Page<Notification> findByAgentIdOrderByCreatedAtDesc(Long agentId, Pageable pageable);

    long countByAgentIdAndIsReadFalse(Long agentId);

    Optional<Notification> findByIdAndAgentId(Long id, Long agentId);

    @Modifying(clearAutomatically = true)
    @Transactional
    @Query("UPDATE Notification n SET n.isRead = true " +
            "WHERE n.agent.id = :agentId AND n.isRead = false")
    int markAllAsReadByAgentId(@Param("agentId") Long agentId);
    
}
