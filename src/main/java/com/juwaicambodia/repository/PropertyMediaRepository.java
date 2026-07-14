package com.juwaicambodia.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import com.juwaicambodia.entity.PropertyMedia;
import com.juwaicambodia.enums.MediaType;

public interface PropertyMediaRepository extends JpaRepository <PropertyMedia, Long> {

    List<PropertyMedia> findByPropertyIdOrderByDisplayOrderAsc(Long propertyId);

    List<PropertyMedia> findByPropertyIdAndMediaTypeOrderByDisplayOrderAsc(
            Long propertyId, MediaType mediaType
    );

    Optional<PropertyMedia> findByPropertyIdAndIsCoverTrue(Long propertyId);

    long countByPropertyId(Long propertyId);

    @Modifying(clearAutomatically = true)
    @Transactional
    @Query("UPDATE PropertyMedia m SET m.isCover = false WHERE m.property.id = :propertyId")
    void clearCoverPhotoByPropertyId(@Param("propertyId") Long propertyId);

    @Query("SELECT m FROM PropertyMedia m WHERE m.property.id IN :propertyIds AND m.isCover = true")
    List<PropertyMedia> findCoverPhotosByPropertyIds(@Param("propertyIds") List<Long> propertyIds);

    void deleteByPropertyId(Long propertyId);
    
}
