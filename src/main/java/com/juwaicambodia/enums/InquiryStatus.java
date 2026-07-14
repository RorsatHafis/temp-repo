package com.juwaicambodia.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum InquiryStatus {

    NEW("New"),
    CONTACTED("Contacted"),
    VIEWING("Viewing Scheduled"),
    NEGOTIATION("In Negotiation"),
    CLOSED("Closed - Won"),
    LOST("Closed - Lost");
 
    private final String displayName;
    
}
