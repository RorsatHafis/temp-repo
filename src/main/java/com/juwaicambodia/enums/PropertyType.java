package com.juwaicambodia.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PropertyType {

    HOUSE("House"),
    CONDO("Condo"),
    APARTMENT("Apartment"),
    LAND("Land"),
    COMMERCIAL("Commercial"),
    VILLA("Villa");
 
    private final String displayName;
    
}
