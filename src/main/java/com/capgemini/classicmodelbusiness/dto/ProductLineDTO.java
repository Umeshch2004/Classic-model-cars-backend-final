package com.capgemini.classicmodelbusiness.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class ProductLineDTO {
    private String productLine;
    private String textDescription;
    private String htmlDescription;
    private byte[] image;

}
