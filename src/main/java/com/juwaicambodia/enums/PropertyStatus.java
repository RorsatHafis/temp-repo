package com.juwaicambodia.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PropertyStatus {

    ACTIVE("Active"),
    RESERVED("Reserved"),
    SOLD("Sold"),
    RENTED("Rented"),
    INACTIVE("Inactive");
 
    private final String displayName;
    
}
