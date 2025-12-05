package com.capgemini.classicmodelbusiness.service;

import com.capgemini.classicmodelbusiness.dto.ProductLineDTO;
import com.capgemini.classicmodelbusiness.entity.ProductLine;

import java.util.List;

public interface IProductLineService {
    //List<ProductLineDTO> getAllProductLines();
    ProductLineDTO getProductLineById(String productLine);
    ProductLineDTO saveProductLine(ProductLineDTO productLineDto);
    List<ProductLineDTO> getAllProductLines();
    ProductLine addProductLine(ProductLine productLine);



}
