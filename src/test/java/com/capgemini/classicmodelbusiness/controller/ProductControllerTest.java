package com.capgemini.classicmodelbusiness.controller;

import com.capgemini.classicmodelbusiness.dto.ProductDTO;
import com.capgemini.classicmodelbusiness.exception.InvalidParameterException;
import com.capgemini.classicmodelbusiness.exception.SuccessResponse;
import com.capgemini.classicmodelbusiness.service.IProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Product Controller Tests")
class ProductControllerTest {

    @Mock(strictness = Mock.Strictness.LENIENT)
    private IProductService productService;

    @InjectMocks
    private ProductController productController;

    private ProductDTO testProductDTO;

    @BeforeEach
    void setUp() {
        testProductDTO = new ProductDTO();
        testProductDTO.setProductCode("S10_1949");
        testProductDTO.setProductName("1952 Alpine Renault 1300");
        testProductDTO.setProductScale("1:10");
        testProductDTO.setProductVendor("Vendor A");
        testProductDTO.setProductDescription("High quality model");
        testProductDTO.setBuyPrice(BigDecimal.valueOf(48.54));
        testProductDTO.setMsrp(BigDecimal.valueOf(72.56));
    }

    @Test
    @DisplayName("Should retrieve product by name successfully")
    void testGetProductByName_Success() {
        when(productService.getProductByName("1952 Alpine Renault 1300")).thenReturn(testProductDTO);

        ResponseEntity<ProductDTO> response = productController.getProductByName("1952 Alpine Renault 1300");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(productService, times(1)).getProductByName("1952 Alpine Renault 1300");
    }

    @Test
    @DisplayName("Should throw exception for empty product name")
    void testGetProductByName_EmptyName() {
        assertThrows(InvalidParameterException.class, () ->
            productController.getProductByName("")
        );
    }

    @Test
    @DisplayName("Should retrieve products by vendor successfully")
    void testGetProductsByVendor_Success() {
        List<ProductDTO> products = Collections.singletonList(testProductDTO);
        when(productService.getProductsByVendor("Vendor A")).thenReturn(products);

        ResponseEntity<List<ProductDTO>> response = productController.getProductsByVendor("Vendor A");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(productService, times(1)).getProductsByVendor("Vendor A");
    }

    @Test
    @DisplayName("Should throw exception for empty vendor name")
    void testGetProductsByVendor_EmptyVendor() {
        assertThrows(InvalidParameterException.class, () ->
            productController.getProductsByVendor("")
        );
    }

    @Test
    @DisplayName("Should add product successfully")
    void testAddProduct_Success() {
        when(productService.saveProduct(any(ProductDTO.class))).thenReturn(testProductDTO);

        ResponseEntity<SuccessResponse> response = productController.addProduct(testProductDTO);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(productService, times(1)).saveProduct(any(ProductDTO.class));
    }

    @Test
    @DisplayName("Should throw exception when adding null product")
    void testAddProduct_NullProduct() {
        assertThrows(InvalidParameterException.class, () ->
            productController.addProduct(null)
        );
    }

    @Test
    @DisplayName("Should update product vendor successfully")
    void testUpdateProductVendor_Success() {
        when(productService.updateProductVendor("S10_1949", "Vendor B")).thenReturn(testProductDTO);

        ResponseEntity<SuccessResponse> response = productController.updateProductVendor("S10_1949", "Vendor B");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(productService, times(1)).updateProductVendor("S10_1949", "Vendor B");
    }

    @Test
    @DisplayName("Should throw exception for empty product code in vendor update")
    void testUpdateProductVendor_EmptyCode() {
        assertThrows(InvalidParameterException.class, () ->
            productController.updateProductVendor("", "Vendor B")
        );
    }

    @Test
    @DisplayName("Should throw exception for empty vendor in update")
    void testUpdateProductVendor_EmptyVendor() {
        assertThrows(InvalidParameterException.class, () ->
            productController.updateProductVendor("S10_1949", "")
        );
    }

    @Test
    @DisplayName("Should retrieve all products successfully")
    void testGetAllProducts_Success() {
        List<ProductDTO> products = Collections.singletonList(testProductDTO);
        when(productService.getAllProducts()).thenReturn(products);

        ResponseEntity<?> response = productController.getAllProducts();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(productService, times(1)).getAllProducts();
    }

    @Test
    @DisplayName("Should retrieve product by code successfully")
    void testGetProductByCode_Success() {
        when(productService.getProductByCode("S10_1949")).thenReturn(testProductDTO);

        ResponseEntity<ProductDTO> response = productController.getProductByCode("S10_1949");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(productService, times(1)).getProductByCode("S10_1949");
    }

    @Test
    @DisplayName("Should retrieve total ordered quantity successfully")
    void testGetTotalOrderedQuantity_Success() {
        when(productService.getTotalOrderedQuantityByProductCode("S10_1949")).thenReturn(100);

        ResponseEntity<Map<String, Object>> response = productController.getTotalOrderedQuantity("S10_1949");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(productService, times(1)).getTotalOrderedQuantityByProductCode("S10_1949");
    }

    @Test
    @DisplayName("Should throw exception for empty product code in quantity check")
    void testGetTotalOrderedQuantity_EmptyCode() {
        assertThrows(InvalidParameterException.class, () ->
            productController.getTotalOrderedQuantity("")
        );
    }

    @Test
    @DisplayName("Should retrieve total sales by product successfully")
    void testGetTotalSalesByProductCode_Success() {
        when(productService.getTotalSalesByProductCode("S10_1949")).thenReturn(5000.0);

        ResponseEntity<Map<String, Object>> response = productController.getTotalSalesByProductCode("S10_1949");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(productService, times(1)).getTotalSalesByProductCode("S10_1949");
    }

    @Test
    @DisplayName("Should update product MSRP successfully")
    void testUpdateProductMsrp_Success() {
        when(productService.updateProductMsrp("S10_1949", BigDecimal.valueOf(80.0))).thenReturn(testProductDTO);

        ResponseEntity<?> response = productController.updateProductMsrp("S10_1949", BigDecimal.valueOf(80.0));

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(productService, times(1)).updateProductMsrp("S10_1949", BigDecimal.valueOf(80.0));
    }

    @Test
    @DisplayName("Should update product quantity successfully")
    void testUpdateQuantityInStock_Success() {
        when(productService.updateQuantityInStock("S10_1949", 150)).thenReturn(testProductDTO);

        ResponseEntity<ProductDTO> response = productController.updateQuantityInStock("S10_1949", 150);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(productService, times(1)).updateQuantityInStock("S10_1949", 150);
    }

    @Test
    @DisplayName("Should update product name successfully")
    void testUpdateProductName_Success() {
        when(productService.updateProductName("S10_1949", "New Product Name")).thenReturn(testProductDTO);

        ResponseEntity<ProductDTO> response = productController.updateProductName("S10_1949", "New Product Name");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(productService, times(1)).updateProductName("S10_1949", "New Product Name");
    }
}

