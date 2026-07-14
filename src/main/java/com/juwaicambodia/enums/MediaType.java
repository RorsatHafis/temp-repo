package com.juwaicambodia.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MediaType {

    PHOTO("Photo"),
    VIDEO("Video"),
    DOCUMENT("Document");
 
    private final String displayName;
    
}
