package com.tarek.spring_boot_deep_drive.phase_02_data_retrieval.pagination.validation;

import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
@Component
public class ProductParamtoSort {

    private final static Set<String> Allowed_SORT_FIELD= Set.of("category","price","stock" ,"quantity","name");
    public Sort paramToSort(List<String> sortList)
    {
        List<Sort.Order> orders=new ArrayList<>();
        if(sortList!=null) {

            for(String sortParam: sortList) {


                // collect the parts
                String[] parts= sortParam.split(",");

                //valid format
                 if(parts.length!=2)
                 {
                     System.out.println("parts length is "+parts.length);
                     throw  new IllegalArgumentException("Invalid sorting format");
                 }
                //extract the field and direct
                String field = parts[0].trim();
                 String direction= parts[1].trim();
                // allowed filed
                if(!Allowed_SORT_FIELD.contains(field))
                {
                    throw new IllegalArgumentException("Not allowed sorting field: "+field);
                }
                //default asc if not valid direction
              Sort.Direction sortDirection= direction.equalsIgnoreCase("desc")
                      ? Sort.Direction.DESC
                        : Sort.Direction.ASC;

                //add in orders
                orders.add(new Sort.Order(sortDirection,field));
            }
        }
        Sort sort = orders.isEmpty()?
            Sort.by("id").ascending()
            :Sort.by(orders);
        return sort;
    }
}
