package com.juwaicambodia.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ReferenceType {

    PROPERTY("Property"),
    INQUIRY("Inquiry"),
    MATCH("Match");
 
    private final String displayName;
    
}
