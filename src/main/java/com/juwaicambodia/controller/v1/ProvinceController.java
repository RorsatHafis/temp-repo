package com.juwaicambodia.controller.v1;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.juwaicambodia.dto.response.common.ApiResponse;
import com.juwaicambodia.dto.response.province.ProvinceResponse;
import com.juwaicambodia.repository.ProvinceRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/provinces")
@RequiredArgsConstructor
public class ProvinceController {

    private final ProvinceRepository provinceRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProvinceResponse>>> getAllProvinces () {

        List<ProvinceResponse> provinces = provinceRepository.findAllByOrderByNameAsc()
                .stream()
                .map(p -> ProvinceResponse.builder()
                        .id(p.getId())
                        .name(p.getName())
                        .nameKh(p.getNameKh())
                        .code(p.getCode())
                        .build())
                .toList();
 
        return ResponseEntity.ok(ApiResponse.ok(provinces));

    }
    
}
