package com.juwaicambodia.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Role {
    
    ADMIN("Administrator"),
    BRANCH_MANAGER("Branch Manager"),
    AGENT("Agent");

    private final String displayName;
    
}
