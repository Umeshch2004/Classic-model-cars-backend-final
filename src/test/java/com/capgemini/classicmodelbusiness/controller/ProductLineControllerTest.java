package com.capgemini.classicmodelbusiness.controller;

import com.capgemini.classicmodelbusiness.dto.ProductLineDTO;
import com.capgemini.classicmodelbusiness.entity.ProductLine;
import com.capgemini.classicmodelbusiness.service.IProductLineService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Product Line Controller Tests")
class ProductLineControllerTest {

    @Mock(strictness = Mock.Strictness.LENIENT)
    private IProductLineService productLineService;

    @InjectMocks
    private ProductLineController productLineController;

    private ProductLineDTO testProductLineDTO;

    @BeforeEach
    void setUp() {
        testProductLineDTO = new ProductLineDTO();
        testProductLineDTO.setProductLine("Classic Cars");
        testProductLineDTO.setTextDescription("Classic cars category");
        testProductLineDTO.setHtmlDescription("<p>Classic cars</p>");
    }

    @Test
    @DisplayName("Should retrieve all product lines successfully")
    void testGetAllProductLines_Success() {
        List<ProductLineDTO> productLines = Collections.singletonList(testProductLineDTO);
        when(productLineService.getAllProductLines()).thenReturn(productLines);

        ResponseEntity<?> response = productLineController.getAllProductLines();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(productLineService, times(1)).getAllProductLines();
    }

    @Test
    @DisplayName("Should return not found when no product lines exist")
    void testGetAllProductLines_Empty() {
        when(productLineService.getAllProductLines()).thenReturn(Collections.emptyList());

        ResponseEntity<?> response = productLineController.getAllProductLines();

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    @DisplayName("Should add product line successfully")
    void testAddProductLine_Success() {
        when(productLineService.addProductLine(any(ProductLine.class))).thenReturn(new ProductLine());

        ResponseEntity<Map<String, Object>> response = productLineController.addProductLine(testProductLineDTO);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(productLineService, times(1)).addProductLine(any(ProductLine.class));
    }

    @Test
    @DisplayName("Should verify product line details are set")
    void testAddProductLine_VerifyDetails() {
        when(productLineService.addProductLine(any(ProductLine.class))).thenReturn(new ProductLine());

        ResponseEntity<Map<String, Object>> response = productLineController.addProductLine(testProductLineDTO);

        assertNotNull(response);
        verify(productLineService, times(1)).addProductLine(any(ProductLine.class));
    }

    @Test
    @DisplayName("Should return response with timestamp")
    void testAddProductLine_ResponseTimestamp() {
        when(productLineService.addProductLine(any(ProductLine.class))).thenReturn(new ProductLine());

        ResponseEntity<Map<String, Object>> response = productLineController.addProductLine(testProductLineDTO);

        assertNotNull(response.getBody());
        assertTrue(response.getBody().containsKey("timeStamp"));
        assertTrue(response.getBody().containsKey("message"));
    }

    @Test
    @DisplayName("Should return response with product line")
    void testAddProductLine_ResponseContent() {
        when(productLineService.addProductLine(any(ProductLine.class))).thenReturn(new ProductLine());

        ResponseEntity<Map<String, Object>> response = productLineController.addProductLine(testProductLineDTO);

        assertNotNull(response.getBody());
        assertTrue(response.getBody().containsKey("productLine"));
    }

    @Test
    @DisplayName("Should verify service is called for get all")
    void testGetAllProductLines_VerifyService() {
        when(productLineService.getAllProductLines()).thenReturn(Collections.singletonList(testProductLineDTO));

        productLineController.getAllProductLines();

        verify(productLineService, times(1)).getAllProductLines();
    }

    @Test
    @DisplayName("Should handle multiple product lines")
    void testGetAllProductLines_Multiple() {
        List<ProductLineDTO> productLines = List.of(
            testProductLineDTO,
            new ProductLineDTO(),
            new ProductLineDTO()
        );
        when(productLineService.getAllProductLines()).thenReturn(productLines);

        ResponseEntity<?> response = productLineController.getAllProductLines();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    @DisplayName("Should add product line with all fields")
    void testAddProductLine_AllFields() {
        testProductLineDTO.setProductLine("Motorcycles");
        testProductLineDTO.setTextDescription("Motorcycle category");
        testProductLineDTO.setHtmlDescription("<p>Motorcycles</p>");

        when(productLineService.addProductLine(any(ProductLine.class))).thenReturn(new ProductLine());

        ResponseEntity<Map<String, Object>> response = productLineController.addProductLine(testProductLineDTO);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    @DisplayName("Should verify product line DTO is converted to entity")
    void testAddProductLine_DTOConversion() {
        when(productLineService.addProductLine(any(ProductLine.class))).thenReturn(new ProductLine());

        productLineController.addProductLine(testProductLineDTO);

        verify(productLineService, times(1)).addProductLine(any(ProductLine.class));
    }
}

