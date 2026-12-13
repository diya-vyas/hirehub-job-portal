package com.jobportal.util;

import com.jobportal.exception.BadRequestException;
import com.jobportal.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final long MAX_SIZE = 2L * 1024 * 1024; // 2MB
    private static final Set<String> ALLOWED = Set.of("pdf", "docx");

    private final Path root;

    public FileStorageService(@Value("${app.upload.dir}") String uploadDir) throws IOException {
        this.root = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(root);
    }

    /** Validates and stores the file under a random UUID name. Returns the stored file name. */
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please select a file to upload");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new BadRequestException("File too large. Maximum size is 2MB");
        }
        String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "" : file.getOriginalFilename());
        String ext = StringUtils.getFilenameExtension(original);
        if (ext == null || !ALLOWED.contains(ext.toLowerCase())) {
            throw new BadRequestException("Only PDF and DOCX files are allowed");
        }
        String stored = UUID.randomUUID() + "." + ext.toLowerCase();
        try {
            Files.copy(file.getInputStream(), root.resolve(stored), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("Could not store file", e);
        }
        return stored;
    }

    public Resource load(String filename) {
        try {
            Path file = root.resolve(filename).normalize();
            if (!file.startsWith(root)) {
                throw new BadRequestException("Invalid file path");
            }
            Resource resource = new UrlResource(file.toUri());
            if (!resource.exists()) {
                throw new ResourceNotFoundException("Resume file not found");
            }
            return resource;
        } catch (MalformedURLException e) {
            throw new ResourceNotFoundException("Resume file not found");
        }
    }
}
