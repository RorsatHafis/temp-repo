package com.juwaicambodia.entity;

import com.juwaicambodia.entity.base.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(
    name = "provinces",
    indexes = {
        @Index(name = "idx_prvovines_name", columnList = "name")
    },
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_provinces_name", columnNames = "name")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Province extends BaseEntity {

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "name_kh", length = 100)
    private String nameKh;

    @Column(length = 10)
    private String code;
    
}
