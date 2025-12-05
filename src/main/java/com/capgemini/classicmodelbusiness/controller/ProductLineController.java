package com.capgemini.classicmodelbusiness.controller;

import com.capgemini.classicmodelbusiness.dto.ProductLineDTO;
import com.capgemini.classicmodelbusiness.entity.ProductLine;
import com.capgemini.classicmodelbusiness.service.IProductLineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/productlines")
public class ProductLineController {

    @Autowired
    private IProductLineService productLineService;

    @GetMapping("/all")
    public ResponseEntity<?> getAllProductLines() {
        List<ProductLineDTO> productLines = productLineService.getAllProductLines();

        if (productLines == null || productLines.isEmpty()) {
            Map<String, String> response = new HashMap<>();
            response.put("timeStamp", LocalDateTime.now().toString());
            response.put("message", "validation failed");
            return ResponseEntity.status(404).body(response);
        }

        return ResponseEntity.ok(productLines);
    }
    @PostMapping("/add")
    public ResponseEntity<Map<String, Object>> addProductLine(@RequestBody ProductLineDTO productLineDTO) {
        // ✅ Convert DTO to Entity using setters
        ProductLine productLine = new ProductLine();
        productLine.setProductLine(productLineDTO.getProductLine());
        productLine.setTextDescription(productLineDTO.getTextDescription());
        productLine.setHtmlDescription(productLineDTO.getHtmlDescription());
        productLine.setImage(productLineDTO.getImage());

        // ✅ Save entity
        productLineService.addProductLine(productLine);

        // ✅ Prepare response
        Map<String, Object> response = new HashMap<>();
        response.put("timeStamp", LocalDateTime.now());
        response.put("message", "ProductLine details added successfully");
        response.put("productLine", productLineDTO); // Return DTO

        return ResponseEntity.ok(response);
    }
}