package com.capgemini.classicmodelbusiness.service;

import com.capgemini.classicmodelbusiness.dto.ProductLineDTO;
import com.capgemini.classicmodelbusiness.entity.ProductLine;
import com.capgemini.classicmodelbusiness.repository.IProductLineRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductLineServiceTest {

    @Mock
    private IProductLineRepository productLineRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private IProductLineServiceImpl productLineService;

    private ProductLine productLine;
    private ProductLineDTO productLineDTO;

    @BeforeEach
    void setUp() {
        productLine = new ProductLine();
        productLine.setProductLine("Cars");
        productLine.setTextDescription("Classic Cars");
        productLine.setHtmlDescription("<p>Classic Cars</p>");

        productLineDTO = new ProductLineDTO();
        productLineDTO.setProductLine("Cars");
        productLineDTO.setTextDescription("Classic Cars");
        productLineDTO.setHtmlDescription("<p>Classic Cars</p>");
    }

    @Test
    void testGetProductLineById() {
        // Arrange
        when(productLineRepository.findById("Cars")).thenReturn(Optional.of(productLine));

        // Act
        ProductLineDTO result = productLineService.getProductLineById("Cars");

        // Assert
        assertNotNull(result);
        assertEquals("Cars", result.getProductLine());
        assertEquals("Classic Cars", result.getTextDescription());
        verify(productLineRepository, times(1)).findById("Cars");
    }

    @Test
    void testSaveProductLine() {
        // Arrange
        when(productLineRepository.save(any(ProductLine.class))).thenReturn(productLine);

        // Act
        ProductLineDTO result = productLineService.saveProductLine(productLineDTO);

        // Assert
        assertNotNull(result);
        assertEquals("Cars", result.getProductLine());
        verify(productLineRepository, times(1)).save(any(ProductLine.class));
    }

    @Test
    void testGetAllProductLines() {
        // Arrange
        List<ProductLine> productLineList = Arrays.asList(productLine);
        when(productLineRepository.findAll()).thenReturn(productLineList);
        when(modelMapper.map(productLine, ProductLineDTO.class)).thenReturn(productLineDTO);

        // Act
        List<ProductLineDTO> result = productLineService.getAllProductLines();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Cars", result.get(0).getProductLine());
        verify(productLineRepository, times(1)).findAll();
    }

    @Test
    void testAddProductLine() {
        // Arrange
        when(productLineRepository.save(any(ProductLine.class))).thenReturn(productLine);

        // Act
        ProductLine result = productLineService.addProductLine(productLine);

        // Assert
        assertNotNull(result);
        assertEquals("Cars", result.getProductLine());
        verify(productLineRepository, times(1)).save(any(ProductLine.class));
    }

    @Test
    void testGetAllProductLinesMultiple() {
        // Arrange
        ProductLine productLine2 = new ProductLine();
        productLine2.setProductLine("Trucks");
        productLine2.setTextDescription("Classic Trucks");

        ProductLineDTO productLineDTO2 = new ProductLineDTO();
        productLineDTO2.setProductLine("Trucks");
        productLineDTO2.setTextDescription("Classic Trucks");

        List<ProductLine> productLineList = Arrays.asList(productLine, productLine2);
        when(productLineRepository.findAll()).thenReturn(productLineList);
        when(modelMapper.map(productLine, ProductLineDTO.class)).thenReturn(productLineDTO);
        when(modelMapper.map(productLine2, ProductLineDTO.class)).thenReturn(productLineDTO2);

        // Act
        List<ProductLineDTO> result = productLineService.getAllProductLines();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Cars", result.get(0).getProductLine());
        assertEquals("Trucks", result.get(1).getProductLine());
        verify(productLineRepository, times(1)).findAll();
    }

    @Test
    void testSaveProductLineWithHtmlDescription() {
        // Arrange
        ProductLineDTO newDTO = new ProductLineDTO();
        newDTO.setProductLine("Motorcycles");
        newDTO.setTextDescription("Classic Motorcycles");
        newDTO.setHtmlDescription("<p>Classic Motorcycles</p>");

        ProductLine newProductLine = new ProductLine();
        newProductLine.setProductLine("Motorcycles");
        newProductLine.setTextDescription("Classic Motorcycles");
        newProductLine.setHtmlDescription("<p>Classic Motorcycles</p>");

        when(productLineRepository.save(any(ProductLine.class))).thenReturn(newProductLine);

        // Act
        ProductLineDTO result = productLineService.saveProductLine(newDTO);

        // Assert
        assertNotNull(result);
        assertEquals("Motorcycles", result.getProductLine());
        assertEquals("<p>Classic Motorcycles</p>", result.getHtmlDescription());
        verify(productLineRepository, times(1)).save(any(ProductLine.class));
    }
}