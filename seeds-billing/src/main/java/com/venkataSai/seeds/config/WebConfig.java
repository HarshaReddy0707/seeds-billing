package com.venkataSai.seeds.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web configuration:
 * 1. Jackson: Serialize LocalDate as "2024-04-09" (not as array [2024, 4, 9])
 * 2. CORS: Allow all origins for local deployment (single-shop use)
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * Configure Jackson to handle Java 8 date/time types correctly.
     * Without this, LocalDate is serialized as an array: [2024, 4, 9]
     * With this, it's serialized as a string: "2024-04-09"
     */
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }

    /**
     * Allow requests from any origin.
     * This is intentionally open because the billing system runs locally
     * on the shop's own machine / local network — not exposed to the internet.
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .maxAge(3600);
    }
}
