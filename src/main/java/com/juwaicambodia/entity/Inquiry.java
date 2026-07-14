package com.juwaicambodia.entity;

import java.math.BigDecimal;

import org.hibernate.annotations.SQLRestriction;

import com.juwaicambodia.entity.base.AuditableEntity;
import com.juwaicambodia.enums.InquiryStatus;
import com.juwaicambodia.enums.ListingType;
import com.juwaicambodia.enums.PropertyType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
        name = "inquiries",
        indexes = {
                @Index(name = "idx_inquiries_agent_id",   columnList = "agent_id"),
                @Index(name = "idx_inquiries_status",      columnList = "status"),
                @Index(name = "idx_inquiries_province_id", columnList = "province_id")
        }
)
@SQLRestriction("deleted_at IS NULL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"agent", "province"})
public class Inquiry extends AuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @Column(name = "customer_name", nullable = false, length = 255)
    private String customerName;
 
    @Column(name = "customer_phone", nullable = false, length = 20)
    private String customerPhone;
 
    @Column(name = "customer_email", length = 255)
    private String customerEmail;

    @Enumerated(EnumType.STRING)
    @Column(name = "property_type", length = 30)
    private PropertyType propertyType;

    @Enumerated(EnumType.STRING)
    @Column(name = "listing_type", length = 10)
    private ListingType listingType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "province_id")
    private Province province;
 
    @Column(name = "preferred_district", length = 100)
    private String preferredDistrict;

    @Column(name = "min_budget", precision = 15, scale = 2)
    private BigDecimal minBudget;
 
    @Column(name = "max_budget", precision = 15, scale = 2)
    private BigDecimal maxBudget;

    @Column(name = "min_size", precision = 10, scale = 2)
    private BigDecimal minSize;
 
    @Column(name = "min_bedrooms")
    private Integer minBedrooms;
 
    @Column(columnDefinition = "TEXT")
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InquiryStatus status = InquiryStatus.NEW;
    
}
