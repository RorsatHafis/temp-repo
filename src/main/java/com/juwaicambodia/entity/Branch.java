package com.juwaicambodia.entity;

import com.juwaicambodia.entity.base.AuditableEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "branches", indexes = @Index(name = "idx_branches_province_id", columnList = "province_id"),
        uniqueConstraints = {@UniqueConstraint(name = "uk_branches_code", columnNames = "code")})
@Getter
@Setter
public class Branch extends AuditableEntity {

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 30)
    private String code;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "province_id")
    private Province province;

    @Column(length = 100)
    private String district;

    @Column(length = 500)
    private String address;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;
    
}
