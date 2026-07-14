package com.juwaicambodia.service.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.juwaicambodia.enums.MediaType;
import com.juwaicambodia.exception.FileUploadException;
import com.juwaicambodia.service.FileStorageService;

import lombok.extern.slf4j.Slf4j;

@Service
@Profile("dev")
@Slf4j
public class LocalFileStorageServiceImpl implements FileStorageService {

    private static final Set<String> ALLOWED_IMAGE_TYPES =
            Set.of("image/jpeg", "image/png", "image/webp", "image/gif");
 
    private static final Set<String> ALLOWED_VIDEO_TYPES =
            Set.of("video/mp4", "video/quicktime", "video/x-msvideo");
 
    private static final Set<String> ALLOWED_DOCUMENT_TYPES =
            Set.of("application/pdf", "image/jpeg", "image/png");

    @Value("${app.upload.dir}")
    private String uploadDir;

    @Override
    public String storePropertyMedia (MultipartFile file, MediaType mediaType) {

        validateFile(file);
        validateActualMimeType(file, mediaType);
 
        String subDir = "properties";
        return store(file, subDir);

    }

    @Override
    public String storeAgentDocument (MultipartFile file, Long agentId) {

        validateFile(file);

        String contentType = file.getContentType();

        if (contentType == null || !ALLOWED_DOCUMENT_TYPES.contains(contentType)) {

            throw new FileUploadException(
                    "Invalid document type. Allowed: PDF, JPEG, PNG"
            );

        }

        String subDir = "agents/" + agentId;
        return store(file, subDir);

    }

    @Override
    public void delete (String fileUrl) {

        try {

            Path filePath = Paths.get(fileUrl);
            Files.deleteIfExists(filePath);
            log.debug("Deleted file: {}", fileUrl);

        } catch (IOException e) {

            log.warn("Could not delete file: {}", fileUrl, e);

        }

    }

    private String store (MultipartFile file, String subDir) {

        try {

            Path uploadPath = Paths.get(uploadDir).resolve(subDir).toAbsolutePath().normalize();
            Files.createDirectories(uploadPath);

            String extension = getExtension(file.getOriginalFilename());
            String storedFilename = UUID.randomUUID() + extension;

            Path targetPath = uploadPath.resolve(storedFilename);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            String fileUrl = subDir + "/" + storedFilename;
            log.debug("Stored file: {}", fileUrl);
            return fileUrl;

        } catch (IOException e) {

            throw new FileUploadException("Failed to store file. Please try again.", e);

        }

    }

    private void validateFile (MultipartFile file) {

        if (file == null || file.isEmpty()) {

            throw new FileUploadException("File cannot be empty");

        }

    }

    /*
    private void validateMimeType (MultipartFile file, MediaType mediaType) {

        String contentType = file.getContentType();

        if (contentType == null) {

            throw new FileUploadException("Cannot determine file type");

        }

        boolean valid = switch (mediaType) {
            case PHOTO    -> ALLOWED_IMAGE_TYPES.contains(contentType);
            case VIDEO    -> ALLOWED_VIDEO_TYPES.contains(contentType);
            case DOCUMENT -> ALLOWED_DOCUMENT_TYPES.contains(contentType);
        };

        if (!valid) {

            throw new FileUploadException(
                    "Invalid file type '" + contentType + "' for media type " + mediaType.getDisplayName()
            );

        }

    }
    */

    private void validateActualMimeType (MultipartFile file, MediaType mediaType) {

        try {

            Tika tika = new Tika();
            // Tika reads file BYTES — not the header the client claims
            String detectedType = tika.detect(file.getInputStream());

            boolean valid = switch (mediaType) {
                case PHOTO    -> ALLOWED_IMAGE_TYPES.contains(detectedType);
                case VIDEO    -> ALLOWED_VIDEO_TYPES.contains(detectedType);
                case DOCUMENT -> ALLOWED_DOCUMENT_TYPES.contains(detectedType);
            };

            if (!valid) {

                throw new FileUploadException(
                    "Detected file type '" + detectedType +
                    "' is not allowed for " + mediaType.getDisplayName()
                );

            }

        } catch (IOException ex) {

            throw new FileUploadException("Cannot read file for validation.", ex);
            
        }

    }

    private String getExtension (String filename) {

        if (!StringUtils.hasText(filename) || !filename.contains(".")) {

            return "";

        }

        return "." + StringUtils.getFilenameExtension(filename);
    }
    
}
