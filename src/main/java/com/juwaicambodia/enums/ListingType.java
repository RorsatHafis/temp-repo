package com.juwaicambodia.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ListingType {

    SALE("For Sale"),
    RENT("For Rent");
 
    private final String displayName;
    
}
