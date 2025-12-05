package com.capgemini.classicmodelbusiness.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetailsDTO {

    private String productCode;
    private Integer orderNumber;
    private Integer quantityOrdered;
    private BigDecimal priceEach;
    private Integer orderLineNumber;

    public OrderDetailsDTO(String productCode, Integer quantityOrdered, BigDecimal priceEach, Integer orderLineNumber) {
    }
}