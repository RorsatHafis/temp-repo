package com.juwaicambodia.config;

import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.juwaicambodia.entity.Province;
import com.juwaicambodia.repository.ProvinceRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements ApplicationRunner {

    private final ProvinceRepository provinceRepository;
 
    @Override
    @Transactional
    public void run(ApplicationArguments args) {

        seedProvinces();
        
    }

    private void seedProvinces () {

        if (provinceRepository.count() > 0) {

            log.info("Province data already exists — skipping seed.");
            return;

        }
 
        List<Province> provinces = buildProvinceList();
        provinceRepository.saveAll(provinces);
        log.info("Seeded {} provinces successfully.", provinces.size());

    }

    private List<Province> buildProvinceList () {

        return List.of(
                province("Phnom Penh",         "ភ្នំពេញ",      "PP"),
                province("Banteay Meanchey",   "បន្ទាយមានជ័យ", "BMC"),
                province("Battambang",         "បាត់ដំបង",     "BTB"),
                province("Kampong Cham",       "កំពង់ចាម",     "KPC"),
                province("Kampong Chhnang",    "កំពង់ឆ្នាំង",   "KCH"),
                province("Kampong Speu",       "កំពង់ស្ពឺ",    "KSP"),
                province("Kampong Thom",       "កំពង់ធំ",      "KTH"),
                province("Kampot",             "កំពត",         "KAM"),
                province("Kandal",             "កណ្ដាល",      "KDL"),
                province("Kep",                "កែប",          "KEP"),
                province("Koh Kong",           "កោះកុង",      "KOK"),
                province("Kratié",             "ក្រចេះ",       "KRT"),
                province("Mondulkiri",         "មណ្ឌលគិរី",   "MON"),
                province("Oddar Meanchey",     "ឧត្ដរមានជ័យ", "ODM"),
                province("Pailin",             "ប៉ៃលិន",      "PAI"),
                province("Preah Sihanouk",     "ព្រះសីហនុ",   "PSN"),
                province("Preah Vihear",       "ព្រះវិហារ",   "PVH"),
                province("Prey Veng",          "ព្រៃវែង",     "PVG"),
                province("Pursat",             "ពោធិ៍សាត់",   "PUR"),
                province("Ratanakiri",         "រតនគិរី",     "RTK"),
                province("Siem Reap",          "សៀមរាប",      "SRP"),
                province("Stung Treng",        "ស្ទឹងត្រែង",  "STG"),
                province("Svay Rieng",         "ស្វាយរៀង",    "SVR"),
                province("Takéo",              "តាកែវ",       "TKO"),
                province("Tboung Khmum",       "ត្បូងឃ្មុំ",  "TBK")
        );

    }
 
    private Province province(String name, String nameKh, String code) {

        Province p = new Province();

        p.setName(name);
        p.setNameKh(nameKh);
        p.setCode(code);
        
        return p;

    }
    
}
