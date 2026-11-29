package com.tarek.spring_boot_deep_drive.phase_02_data_retrieval.pagination.validation;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.data.web.config.PageableHandlerMethodArgumentResolverCustomizer;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class PageableValidator {

    private static final Set<String> ALLOWED_SORT_FIELD= Set.of("category", "price", "stock","companyName");

    public void pageValidator(Pageable pageable) {

        if (pageable.getPageSize() >20) {
            System.out.println("max page size"+pageable.getPageSize());
            throw new IllegalArgumentException("Max page size is only 20");
        }
        for (Sort.Order sort : pageable.getSort()) {



            {
                if (!ALLOWED_SORT_FIELD.contains(sort.getProperty())) {
                    throw new IllegalArgumentException("Sorting by " + sort.getProperty() +
                            " is not allowed");
                }


            }


        }

    }
}
