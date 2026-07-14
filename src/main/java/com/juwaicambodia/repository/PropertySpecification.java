package com.juwaicambodia.repository;

import java.math.BigDecimal;

import org.springframework.data.jpa.domain.Specification;

import com.juwaicambodia.entity.Property;
import com.juwaicambodia.enums.ListingType;
import com.juwaicambodia.enums.PropertyStatus;
import com.juwaicambodia.enums.PropertyType;

public final class PropertySpecification {

    private PropertySpecification() {}

    public static Specification<Property> withFilters(
            Long provinceId,
            PropertyType propertyType,
            ListingType listingType,
            String district,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Integer minBedrooms,
            BigDecimal minLandSize
    ) {

        return Specification
                .where(hasProvinceId(provinceId))
                .and(hasPropertyType(propertyType))
                .and(hasListingType(listingType))
                .and(hasDistrict(district))
                .and(hasPriceGreaterThanOrEqual(minPrice))
                .and(hasPriceLessThanOrEqual(maxPrice))
                .and(hasBedroomsGreaterThanOrEqual(minBedrooms))
                .and(hasLandSizeGreaterThanOrEqual(minLandSize))
                .and(isActive()); 

    }

    private static Specification<Property> hasDistrict(String district) {
        return (root, query, cb) -> district == null || district.isBlank() ? null
                : cb.equal(cb.lower(root.get("district")), district.trim().toLowerCase());
    }

    private static Specification<Property> hasProvinceId(Long provinceId) {

        return (root, query, cb) ->
                provinceId == null ? null
                        : cb.equal(root.get("province").get("id"), provinceId);

    }

    private static Specification<Property> hasLandSizeGreaterThanOrEqual(BigDecimal minLandSize) {
        return (root, query, cb) -> minLandSize == null ? null
                : cb.greaterThanOrEqualTo(root.get("landSize"), minLandSize);
    }

    private static Specification<Property> hasPropertyType(PropertyType propertyType) {

        return (root, query, cb) ->
                propertyType == null ? null
                        : cb.equal(root.get("propertyType"), propertyType);

    }

    private static Specification<Property> hasListingType(ListingType listingType) {

        return (root, query, cb) ->
                listingType == null ? null
                        : cb.equal(root.get("listingType"), listingType);

    }
    
    private static Specification<Property> hasPriceGreaterThanOrEqual(BigDecimal minPrice) {

        return (root, query, cb) ->
                minPrice == null ? null
                        : cb.greaterThanOrEqualTo(root.get("price"), minPrice);

    }

    private static Specification<Property> hasPriceLessThanOrEqual(BigDecimal maxPrice) {

        return (root, query, cb) ->
                maxPrice == null ? null
                        : cb.lessThanOrEqualTo(root.get("price"), maxPrice);
                        
    }

    private static Specification<Property> hasBedroomsGreaterThanOrEqual(Integer minBedrooms) {

        return (root, query, cb) ->
                minBedrooms == null ? null
                        : cb.greaterThanOrEqualTo(root.get("bedrooms"), minBedrooms);

    }

    private static Specification<Property> isActive() {

        return (root, query, cb) ->
                cb.equal(root.get("status"), PropertyStatus.ACTIVE);

    }

}
