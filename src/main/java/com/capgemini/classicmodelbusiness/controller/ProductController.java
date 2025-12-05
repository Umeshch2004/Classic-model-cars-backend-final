package com.capgemini.classicmodelbusiness.controller;

import com.capgemini.classicmodelbusiness.dto.ProductDTO;
import com.capgemini.classicmodelbusiness.exception.InvalidParameterException;
import com.capgemini.classicmodelbusiness.exception.ResourceNotFoundException;
import com.capgemini.classicmodelbusiness.exception.SuccessResponse;
import com.capgemini.classicmodelbusiness.service.IProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/product")
@Tag(name = "Products", description = "Endpoints for managing products")
public class ProductController {

    @Autowired
    private IProductService productService;

    @GetMapping("/name/{product_name}")
    public ResponseEntity<ProductDTO> getProductByName(@PathVariable String product_name) {
        if (product_name == null || product_name.trim().isEmpty()) {
            throw new InvalidParameterException("ProductController name cannot be null or empty");
        }
        ProductDTO product = productService.getProductByName(product_name);
        return ResponseEntity.ok(product);
    }

    @GetMapping("/vendor/{product_vendor}")
    public ResponseEntity<List<ProductDTO>> getProductsByVendor(@PathVariable String product_vendor) {
        if (product_vendor == null || product_vendor.trim().isEmpty()) {
            throw new InvalidParameterException("ProductController vendor cannot be null or empty");
        }
        List<ProductDTO> products = productService.getProductsByVendor(product_vendor);
        return ResponseEntity.ok(products);
    }


    @PostMapping("/add")
    public ResponseEntity<SuccessResponse> addProduct(@RequestBody ProductDTO productDTO) {
        if (productDTO == null) {
            throw new InvalidParameterException("ProductController details cannot be null");
        }
        ProductDTO saved = productService.saveProduct(productDTO);
        SuccessResponse response = new SuccessResponse("ProductController details added successfully");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/vendor/{product_code}/{product_vendor}")
    public ResponseEntity<SuccessResponse> updateProductVendor(
            @PathVariable String product_code,
            @PathVariable String product_vendor) {

        if (product_code == null || product_code.trim().isEmpty()) {
            throw new InvalidParameterException("ProductController code cannot be null or empty");
        }
        if (product_vendor == null || product_vendor.trim().isEmpty()) {
            throw new InvalidParameterException("ProductController vendor cannot be null or empty");
        }

        ProductDTO updated = productService.updateProductVendor(product_code, product_vendor);
        SuccessResponse response = new SuccessResponse("Vendor details updated successfully");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllProducts() {
        List<ProductDTO> products = productService.getAllProducts();

        if (products == null || products.isEmpty()) {
            Map<String, String> response = new HashMap<>();
            response.put("timeStamp", LocalDateTime.now().toString());
            response.put("message", "validation failed");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        return ResponseEntity.ok(products);
    }


    @PutMapping("/scale/{productCode}/{productScale}")
    public ResponseEntity<?> updateProductScale(@PathVariable String productCode,
                                                @PathVariable String productScale) {
        ProductDTO updatedProduct = productService.updateProductScale(productCode, productScale);

        if (updatedProduct == null) {
            Map<String, String> response = new HashMap<>();
            response.put("timeStamp", LocalDateTime.now().toString());
            response.put("message", "validation failed");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        Map<String, String> response = new HashMap<>();
        response.put("timeStamp", LocalDateTime.now().toString());
        response.put("message", "Product scale updated successfully");
        return ResponseEntity.ok(response);
    }

    @PutMapping("/msrp/{productCode}/{msrp}")
    public ResponseEntity<?> updateProductMsrp(@PathVariable String productCode,
                                               @PathVariable BigDecimal msrp) {
        ProductDTO updatedProduct = productService.updateProductMsrp(productCode, msrp);

        if (updatedProduct == null) {
            Map<String, String> response = new HashMap<>();
            response.put("timeStamp", LocalDateTime.now().toString());
            response.put("message", "validation failed");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        Map<String, String> response = new HashMap<>();
        response.put("timeStamp", LocalDateTime.now().toString());
        response.put("message", "MSRP details updated successfully");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/total_ordered_qty/{product_code}")
    @Operation(summary = "Get Total Ordered Quantity", description = "Retrieve the total ordered quantity for a specific product")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Total ordered quantity retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid product code"),
            @ApiResponse(responseCode = "404", description = "Product not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Map<String, Object>> getTotalOrderedQuantity(
            @PathVariable("product_code")
            @Parameter(description = "The product code", example = "S10_1949")
            String product_code) {

        if (product_code == null || product_code.trim().isEmpty()) {
            throw new InvalidParameterException("Product code cannot be null or empty");
        }

        try {
            Integer totalQuantity = productService.getTotalOrderedQuantityByProductCode(product_code);

            Map<String, Object> response = new HashMap<>();
            response.put("product_code", product_code);
            response.put("total_ordered_quantity", totalQuantity);
            response.put("timeStamp", LocalDateTime.now().toString());

            return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException | InvalidParameterException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new RuntimeException("Error retrieving total ordered quantity: " + ex.getMessage(), ex);
        }
    }

    @GetMapping("/scale/{productScale}")
    public ResponseEntity<?> getProductsByScale(@PathVariable String productScale) {
        List<ProductDTO> products = productService.getProductsByScale(productScale);

        if (products == null || products.isEmpty()) {
            Map<String, String> response = new HashMap<>();
            response.put("timeStamp", LocalDateTime.now().toString());
            response.put("message", "Validation failed");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        return ResponseEntity.ok(products);
    }

    @PutMapping("/update_quantity/{productCode}/{quantityInStock}")
    public ResponseEntity<ProductDTO> updateQuantityInStock(
            @PathVariable String productCode,
            @PathVariable int quantityInStock) {
        ProductDTO updated = productService.updateQuantityInStock(productCode, quantityInStock);
        return ResponseEntity.ok(updated);
    }

    @PutMapping("/name/{productCode}/{productName}")
    public ResponseEntity<ProductDTO> updateProductName(
            @PathVariable String productCode,
            @PathVariable String productName) {
        ProductDTO updated = productService.updateProductName(productCode, productName);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/total_sale/{productCode}")
    public ResponseEntity<Map<String, Object>> getTotalSalesByProductCode(@PathVariable String productCode) {
        Double totalSales = productService.getTotalSalesByProductCode(productCode);
        Map<String, Object> response = new HashMap<>();
        response.put("totalSales", String.format("%.2f", totalSales));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{productCode}")
    public ResponseEntity<ProductDTO> getProductByCode(@PathVariable String productCode) {
        ProductDTO product = productService.getProductByCode(productCode);
        return ResponseEntity.ok(product);
    }


    @PutMapping("/products/{productCode}/{buyPrice}")
    public ResponseEntity<Map<String, Object>> updateBuyPrice(
            @PathVariable String productCode,
            @PathVariable double buyPrice) {
        ProductDTO updatedProduct = productService.updateBuyPrice(productCode, buyPrice);

        Map<String, Object> response = new HashMap<>();
        response.put("timeStamp", LocalDateTime.now().toString());
        response.put("message", "Product Buy Price updated successfully");
        response.put("product", updatedProduct);

        return ResponseEntity.ok(response);
    }

}

