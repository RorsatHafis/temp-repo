package com.juwaicambodia.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.SQLRestriction;

import com.juwaicambodia.entity.base.AuditableEntity;
import com.juwaicambodia.enums.ListingType;
import com.juwaicambodia.enums.PropertyStatus;
import com.juwaicambodia.enums.PropertyType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(
    name = "properties",
    indexes = {
        @Index(name = "idx_properties_agent_id",
                columnList = "agent_id"),
        @Index(name = "idx_properties_status",
                columnList = "status"),
        @Index(name = "idx_properties_search",
                columnList = "province_id, property_type, listing_type, price"),
        @Index(name = "idx_properties_expires_at",
                columnList = "expires_at")
    }
)
@SQLRestriction("deleted_at is NULL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"agent", "province"})
public class Property extends AuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "province_id", nullable = false)
    private Province province;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;
 
    @Enumerated(EnumType.STRING)
    @Column(name = "property_type", nullable = false, length = 30)
    private PropertyType propertyType;
 
    @Enumerated(EnumType.STRING)
    @Column(name = "listing_type", nullable = false, length = 10)
    private ListingType listingType;
 
    @Column(length = 100)
    private String district;
 
    @Column(length = 100)
    private String commune;

    @Column(length = 100)
    private String village;
 
    @Column(length = 255)
    private String street;

    @Column(name = "google_map_url", length = 500)
    private String googleMapUrl;

    @Column(name = "land_size", precision = 10, scale = 2)
    private BigDecimal landSize;
 
    @Column(name = "floor_size", precision = 10, scale = 2)
    private BigDecimal floorSize;
 
    @Column
    private Integer bedrooms;
 
    @Column
    private Integer bathrooms;
 
    @Column
    private Integer floors;

    @Column(name = "parking_spaces")
    private Integer parkingSpaces;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal price;

    @Column(length = 5)
    private String currency = "USD";

    @Column(name = "commission_rate", precision = 5, scale = 2)
    private BigDecimal commissionRate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PropertyStatus status = PropertyStatus.ACTIVE;

    @Column(name = "views_count", nullable = false)
    private Integer viewsCount = 0;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

}
