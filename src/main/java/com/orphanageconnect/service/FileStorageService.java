package com.orphanageconnect.service;

import com.orphanageconnect.exception.FileStorageException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class FileStorageService {

    @Value("${app.upload.dir:./uploads}")
    private String uploadDir;

    private Path publicStorageLocation;
    private Path privateStorageLocation;

    private static final List<String> ALLOWED_IMAGE_EXTENSIONS = Arrays.asList("jpg", "jpeg", "png", "webp");
    private static final List<String> ALLOWED_DOC_EXTENSIONS = Arrays.asList("pdf", "jpg", "jpeg", "png");

    @PostConstruct
    public void init() {
        try {
            this.publicStorageLocation = Paths.get(uploadDir, "public").toAbsolutePath().normalize();
            this.privateStorageLocation = Paths.get(uploadDir, "private").toAbsolutePath().normalize();
            Files.createDirectories(this.publicStorageLocation);
            Files.createDirectories(this.privateStorageLocation);
        } catch (Exception ex) {
            throw new FileStorageException("Could not initialize upload storage directories", ex);
        }
    }

    public String storePublicImage(MultipartFile file) {
        return storeFile(file, publicStorageLocation, ALLOWED_IMAGE_EXTENSIONS, "image");
    }

    public String storePrivateDocument(MultipartFile file) {
        return storeFile(file, privateStorageLocation, ALLOWED_DOC_EXTENSIONS, "document");
    }

    private String storeFile(MultipartFile file, Path targetDir, List<String> allowedExtensions, String fileTypeLabel) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        String originalFilename = StringUtils.cleanPath(
                file.getOriginalFilename() != null ? file.getOriginalFilename() : "file"
        );

        if (originalFilename.contains("..")) {
            throw new FileStorageException("Filename contains invalid path sequence: " + originalFilename);
        }

        String extension = "";
        int dotIndex = originalFilename.lastIndexOf('.');
        if (dotIndex > 0 && dotIndex < originalFilename.length() - 1) {
            extension = originalFilename.substring(dotIndex + 1).toLowerCase();
        }

        if (!allowedExtensions.contains(extension)) {
            throw new FileStorageException(
                    "Invalid file type for " + fileTypeLabel + ". Allowed formats: " + String.join(", ", allowedExtensions)
            );
        }

        // Generate safe unique filename
        String storedFilename = UUID.randomUUID() + (extension.isEmpty() ? "" : "." + extension);

        try {
            Path targetLocation = targetDir.resolve(storedFilename);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            return storedFilename;
        } catch (IOException ex) {
            throw new FileStorageException("Failed to store file " + originalFilename, ex);
        }
    }

    public Resource loadPrivateDocumentAsResource(String filename) {
        try {
            Path filePath = this.privateStorageLocation.resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new FileStorageException("Document not found: " + filename);
            }
        } catch (MalformedURLException ex) {
            throw new FileStorageException("Invalid file URL for document: " + filename, ex);
        }
    }

    public Path getPublicStorageLocation() {
        return publicStorageLocation;
    }

    public Path getPrivateStorageLocation() {
        return privateStorageLocation;
    }
}
