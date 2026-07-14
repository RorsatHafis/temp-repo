package com.juwaicambodia.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum NotificationType {

    NEW_MATCH("New Match Found"),
    LISTING_EXPIRY("Listing Expiring Soon"),
    APPROVAL_STATUS("Account Status Updated"),
    NEW_INQUIRY("New Inquiry Added");
 
    private final String displayName;
    
}
