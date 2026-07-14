package com.juwaicambodia.entity;

import com.juwaicambodia.entity.base.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(
        name = "matches",
        indexes = {
                @Index(name = "idx_matches_inquiry_id",  columnList = "inquiry_id"),
                @Index(name = "idx_matches_property_id", columnList = "property_id"),
                @Index(name = "idx_matches_score",       columnList = "match_score")
        },
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_matches_inquiry_property",
                        columnNames = {"inquiry_id", "property_id"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"inquiry", "property"})
public class Match extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inquiry_id", nullable = false)
    private Inquiry inquiry;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "property_id", nullable = false)
    private Property property;

    @Column(name = "match_score", nullable = false)
    private Integer matchScore;

    @Column(name = "is_viewed", nullable = false)
    private Boolean isViewed = false;
    
}
