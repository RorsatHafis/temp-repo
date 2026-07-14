package com.juwaicambodia.dto.response.province;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProvinceResponse {

    private Long id;
    private String name;
    private String nameKh;
    private String code;
    
}
