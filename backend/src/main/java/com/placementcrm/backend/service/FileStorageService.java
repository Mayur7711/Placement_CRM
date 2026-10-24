package com.placementcrm.backend.service;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.placementcrm.backend.exception.ResourceNotFoundException;

@Service
public class FileStorageService {

    private static final long MAX_SIZE = 2 * 1024 * 1024;
    private final Path rootDir;

    public FileStorageService(@Value("${app.upload-dir}") String uploadDir) {
        this.rootDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    public String saveResume(Long userId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please choose a file");
        }
        String name = file.getOriginalFilename();
        boolean isPdf = name != null && name.toLowerCase().endsWith(".pdf")
                && "application/pdf".equals(file.getContentType());
        if (!isPdf) {
            throw new IllegalArgumentException("Only PDF files are allowed");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new IllegalArgumentException("File must be under 2 MB");
        }
        try {
            Path folder = rootDir.resolve("resumes");
            Files.createDirectories(folder);
            String fileName = "resume_" + userId + "_" + System.currentTimeMillis() + ".pdf";
            Files.copy(file.getInputStream(), folder.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            return "resumes/" + fileName;
        } catch (IOException e) {
            throw new IllegalStateException("Could not save the file", e);
        }
    }

    public Resource load(String relativePath) {
        try {
            Path file = rootDir.resolve(relativePath).normalize();
            if (!file.startsWith(rootDir) || !Files.exists(file)) {
                throw new ResourceNotFoundException("File not found");
            }
            return new UrlResource(file.toUri());
        } catch (MalformedURLException e) {
            throw new IllegalStateException("Could not read the file", e);
        }
    }
}
