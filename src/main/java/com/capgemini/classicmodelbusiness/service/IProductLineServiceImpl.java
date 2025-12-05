package com.capgemini.classicmodelbusiness.service;

import com.capgemini.classicmodelbusiness.dto.ProductLineDTO;
import com.capgemini.classicmodelbusiness.entity.ProductLine;
import com.capgemini.classicmodelbusiness.repository.IProductLineRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class IProductLineServiceImpl implements IProductLineService {
    private final IProductLineRepository productLineRepository;
    private final ModelMapper modelMapper;



    @Override
    public ProductLineDTO getProductLineById(String productLine) {
        ProductLine pl = productLineRepository.findById(productLine)
                .orElseThrow(() -> new RuntimeException("ProductLineController not found"));
        return mapToDTO(pl);
    }
    @Override
    public ProductLine addProductLine(ProductLine productLine) {
        return productLineRepository.save(productLine);
    }

    @Override
    public ProductLineDTO saveProductLine(ProductLineDTO productLineDto) {
        ProductLine pl = new ProductLine(
                productLineDto.getProductLine(),
                productLineDto.getTextDescription(),
                productLineDto.getHtmlDescription(),
                productLineDto.getImage(),
                null // products list handled separately
        );
        productLineRepository.save(pl);
        return productLineDto;
    }

    private ProductLineDTO mapToDTO(ProductLine pl) {
        return new ProductLineDTO(
                pl.getProductLine(),
                pl.getTextDescription(),
                pl.getHtmlDescription(),
                pl.getImage()
        );
    }
    public List<ProductLineDTO> getAllProductLines() {
        return productLineRepository.findAll().stream()
                .map(pl -> modelMapper.map(pl, ProductLineDTO.class))
                .collect(Collectors.toList());
    }

}
