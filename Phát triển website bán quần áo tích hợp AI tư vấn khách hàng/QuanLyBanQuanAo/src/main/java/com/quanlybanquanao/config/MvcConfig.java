package com.quanlybanquanao.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;
import java.nio.file.Path;

@Configuration
public class MvcConfig implements WebMvcConfigurer {
    @Value("${app.upload-dir}") private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry r) {
        String duongDan = Path.of(uploadDir).toAbsolutePath().toUri().toString();
        r.addResourceHandler("/uploads/**").addResourceLocations(duongDan.endsWith("/") ? duongDan : duongDan + "/");
    }
}
