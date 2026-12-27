package com.history.evidence.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import org.springframework.beans.factory.annotation.Value;

import javax.annotation.Resource;
import java.io.File;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Resource
    private AuthInterceptor authInterceptor;

    /** 与 MaterialController 共用同一上传目录配置，保证 /files/** 能读到真实文件 */
    @Value("${app.upload-dir:./files}")
    private String uploadDirConfig;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor).addPathPatterns("/api/**");
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        File base = new File(uploadDirConfig);
        if (!base.isAbsolute()) {
            base = new File(System.getProperty("user.dir"), uploadDirConfig);
        }
        String uploadDir = base.getAbsolutePath();
        registry.addResourceHandler("/files/**")
                .addResourceLocations("file:" + uploadDir + File.separator);
    }
}
