package com.juwaicambodia.entity;

import com.juwaicambodia.entity.base.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(
    name = "property_owners",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_property_owner_property_id", 
                        columnNames = "property_id"
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "property")
public class PropertyOwner extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "property_id", nullable = false)
    private Property property;
 
    @Column(name = "owner_name", nullable = false, length = 255)
    private String ownerName;

    @Column(length = 20)
    private String phone;
 
    @Column(length = 255)
    private String email;

    @Column(columnDefinition = "TEXT")
    private String notes;
    
}
