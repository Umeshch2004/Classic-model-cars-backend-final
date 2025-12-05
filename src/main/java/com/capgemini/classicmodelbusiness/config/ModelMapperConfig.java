package com.capgemini.classicmodelbusiness.config;

import com.capgemini.classicmodelbusiness.dto.EmployeeDTO;
import com.capgemini.classicmodelbusiness.dto.OrderDetailsDTO;
import com.capgemini.classicmodelbusiness.entity.Employee;
import com.capgemini.classicmodelbusiness.entity.OrderDetails;
import org.modelmapper.ModelMapper;
import org.modelmapper.PropertyMap;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.hibernate.Hibernate.map;

@Configuration
public class ModelMapperConfig {

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper modelMapper = new ModelMapper();

        modelMapper.addMappings(new PropertyMap<OrderDetails, OrderDetailsDTO>() {
            @Override
            protected void configure() {
                map().setOrderNumber(source.getId().getOrderNumber());
                map().setProductCode(source.getId().getProductCode());
            }
        });
        modelMapper.addMappings(new PropertyMap<Employee, EmployeeDTO>() {
            @Override
            protected void configure() {
                map(source.getOffice().getOfficeCode(), destination.getOfficeCode());
                map(source.getReportsTo() != null ? source.getReportsTo().getEmployeeNumber() : null,
                        destination.getReportsTo());
            }
        });

        return modelMapper;
    }


}