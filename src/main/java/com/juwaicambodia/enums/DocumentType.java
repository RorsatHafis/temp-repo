package com.juwaicambodia.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum DocumentType {

    NATIONAL_ID("National ID"),
    APPOINTMENT_LETTER("Appointment Letter"),
    PHOTO("Profile Photo"),
    EDUCATION_CERTIFICATE("Education Certificate"),
    /** Kept for documents uploaded before EDUCATION_CERTIFICATE was introduced. */
    CERTIFICATE("Real Estate Certificate"),
    CV("Curriculum Vitae");
 
    private final String displayName;
    
}
