package com.juwaicambodia.entity;

import java.time.LocalDate;

import com.juwaicambodia.entity.base.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(
        name = "follow_ups",
        indexes = {
                @Index(name = "idx_follow_ups_inquiry_id",        columnList = "inquiry_id"),
                @Index(name = "idx_follow_ups_next_follow_up_date", columnList = "next_follow_up_date")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "inquiry")
public class FollowUp extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inquiry_id", nullable = false)
    private Inquiry inquiry;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String notes;

    @Column(name = "contact_date")
    private LocalDate contactDate;

    @Column(name = "next_follow_up_date")
    private LocalDate nextFollowUpDate;
    
}
