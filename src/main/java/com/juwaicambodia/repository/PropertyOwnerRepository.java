package com.juwaicambodia.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.juwaicambodia.entity.PropertyOwner;

public interface PropertyOwnerRepository extends JpaRepository<PropertyOwner, Long> {

    Optional<PropertyOwner> findByPropertyId(Long propertyId);

    boolean existsByPropertyId(Long propertyId);

    
}