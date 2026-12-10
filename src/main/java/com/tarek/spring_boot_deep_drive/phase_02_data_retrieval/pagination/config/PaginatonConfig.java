package com.tarek.spring_boot_deep_drive.phase_02_data_retrieval.pagination.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.data.web.config.PageableHandlerMethodArgumentResolverCustomizer;

import java.util.Set;
@Configuration
public class PaginatonConfig {

    @Bean
    public PageableHandlerMethodArgumentResolverCustomizer pageableCustomizer()
    {
        return  resolver-> {
            resolver.setMaxPageSize(30);
            resolver.setFallbackPageable(
                    PageRequest.of(0,10)
            );

        };
    }
}
