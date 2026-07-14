package com.juwaicambodia.dto.response.branch;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class BranchResponse {
    private Long id;
    private String name;
    private String code;
    private Long provinceId;
    private String provinceName;
    private String district;
    private String address;
    private boolean active;
}
