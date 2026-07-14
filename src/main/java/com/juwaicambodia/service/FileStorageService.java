package com.juwaicambodia.service;

import org.springframework.web.multipart.MultipartFile;

import com.juwaicambodia.enums.MediaType;

public interface FileStorageService {
    
    String storePropertyMedia(MultipartFile file, MediaType mediaType);

    String storeAgentDocument(MultipartFile file, Long agentId);

    void delete(String fileUrl);

}
