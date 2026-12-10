package com.tarek.spring_boot_deep_drive.phase_02_data_retrieval.pagination.validation;

import com.tarek.spring_boot_deep_drive.customExpection.BadRequestException;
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



    public static void pageValidator(Pageable pageable, Set<String> ALLOWED_SORT_FIELD) {

        if (pageable.getPageSize() >20) {
            System.out.println("max page size"+pageable.getPageSize());
            throw new BadRequestException("Requested page size "+ pageable.getPageSize()+" is not allowed. Maximum page size 20! ");
        }
        for (Sort.Order sort : pageable.getSort()) {



            {
                if (!ALLOWED_SORT_FIELD.contains(sort.getProperty())) {
                    throw new BadRequestException("sort field is not allow: " +sort.getProperty());
                }


            }


        }

    }
}
