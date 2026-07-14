package com.juwaicambodia.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.juwaicambodia.entity.Province;

public interface ProvinceRepository extends JpaRepository<Province, Long> {

    Optional<Province> findByNameIgnoreCase(String name);

    Optional<Province> findByCode(String code);

    List<Province> findAllByOrderByNameAsc();

    boolean existsByNameIgnoreCase(String name);
    
}
