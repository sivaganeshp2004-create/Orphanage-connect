package com.orphanageconnect.config;

import com.orphanageconnect.service.FileStorageService;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final FileStorageService fileStorageService;

    public WebConfig(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path publicUploadsPath = fileStorageService.getPublicStorageLocation();
        String uploadUri = publicUploadsPath.toUri().toString();

        registry.addResourceHandler("/uploads/public/**")
                .addResourceLocations(uploadUri);

        registry.addResourceHandler("/static/**")
                .addResourceLocations("classpath:/static/");
    }
}
