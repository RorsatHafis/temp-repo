package com.juwaicambodia.util;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

import com.juwaicambodia.entity.Inquiry;
import com.juwaicambodia.entity.Property;

@Component
public class MatchCalculator {

    private static final int TYPE_WEIGHT     = 40;
    private static final int PROVINCE_WEIGHT = 30;
    private static final int BUDGET_WEIGHT   = 20;
    private static final int SIZE_WEIGHT     = 10;

    public int score (Inquiry inquiry, Property property) {

        if (inquiry.getListingType() != null
                && !inquiry.getListingType().equals(property.getListingType())
            ) {

            return 0;

        }

        int score = 0;

        if (inquiry.getPropertyType() == null
                || inquiry.getPropertyType().equals(property.getPropertyType())
            ) {

            score += TYPE_WEIGHT;

        }

        if (inquiry.getProvince() == null
                || (property.getProvince() != null
                && inquiry.getProvince().getId().equals(property.getProvince().getId()))
            ) {

            score += PROVINCE_WEIGHT;

        }

        if (isWithinBudget(inquiry, property)) {

            score += BUDGET_WEIGHT;

        }

        if (meetsSizeRequirement(inquiry, property)) {

            score += SIZE_WEIGHT;

        }
 
        return score;

    }

    private boolean isWithinBudget (Inquiry inquiry, Property property) {

        if (inquiry.getMinBudget() == null && inquiry.getMaxBudget() == null) {

            return true;

        }

        if (property.getPrice() == null) {

            return false;

        }
 
        boolean withinMax = inquiry.getMaxBudget() == null
                || property.getPrice().compareTo(inquiry.getMaxBudget()) <= 0;
 
        boolean withinMin = inquiry.getMinBudget() == null
                || property.getPrice().compareTo(inquiry.getMinBudget()) >= 0;
 
        return withinMax && withinMin;

    }

    private boolean meetsSizeRequirement (Inquiry inquiry, Property property) {

        if (inquiry.getMinSize() == null) {

            return true;

        }

        BigDecimal propertySize = property.getFloorSize() != null
                ? property.getFloorSize()
                : property.getLandSize();
 
        if (propertySize == null) {

            return false;

        }
 
        return propertySize.compareTo(inquiry.getMinSize()) >= 0;

    }
    
}
