package com.capgemini.classicmodelbusiness.controller;

import com.capgemini.classicmodelbusiness.dto.OrderDetailsDTO;
import com.capgemini.classicmodelbusiness.exception.InvalidParameterException;
import com.capgemini.classicmodelbusiness.service.IOrderDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/v1/orderdetails")
public class OrderDetailsController {

    @Autowired
    private IOrderDetailsService orderDetailsService;

    @GetMapping("/all")
    public ResponseEntity<List<OrderDetailsDTO>> getAllOrderDetails() {
        List<OrderDetailsDTO> orderDetails = orderDetailsService.getAllOrderDetails();
        return ResponseEntity.ok(orderDetails);
    }

    @GetMapping("/{order_number}")
    public ResponseEntity<List<OrderDetailsDTO>> getOrderDetailsByOrderNumber(
            @PathVariable Integer order_number) {

        if (order_number == null || order_number <= 0) {
            throw new InvalidParameterException("Order number must be greater than 0");
        }

        List<OrderDetailsDTO> orderDetails = orderDetailsService.getOrderDetailsByOrderNumber(order_number);
        return ResponseEntity.ok(orderDetails);
    }

    @GetMapping("/{order_number}/{product_code}")
    public ResponseEntity<OrderDetailsDTO> getOrderDetails(
            @PathVariable Integer order_number,
            @PathVariable String product_code) {

        if (order_number == null || order_number <= 0) {
            throw new InvalidParameterException("Order number must be greater than 0");
        }
        if (product_code == null || product_code.trim().isEmpty()) {
            throw new InvalidParameterException("ProductController code cannot be null or empty");
        }

        OrderDetailsDTO orderDetails = orderDetailsService.getOrderDetails(order_number, product_code);
        return ResponseEntity.ok(orderDetails);
    }

    @GetMapping("/total_orders/{order_number}")
    public ResponseEntity<Map<String, Object>> getTotalOrderAmount(
            @PathVariable Integer order_number) {

        if (order_number == null || order_number <= 0) {
            throw new InvalidParameterException("Order number must be greater than 0");
        }

        Double totalAmount = orderDetailsService.getTotalOrderAmountByOrderNumber(order_number);

        Map<String, Object> response = new HashMap<>();
        response.put("order_number", order_number);
        response.put("total_amount", totalAmount);
        response.put("timeStamp", LocalDateTime.now().toString());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/total_sales")
    public ResponseEntity<Map<String, Object>> getTotalSales() {
        Double totalSales = orderDetailsService.getTotalSalesAllOrderDetails();

        Map<String, Object> response = new HashMap<>();
        response.put("total_sales", totalSales);
        response.put("timeStamp", LocalDateTime.now().toString());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/add")
    public ResponseEntity<Map<String, String>> addOrderDetails(@RequestBody OrderDetailsDTO dto) {
        Map<String, String> response = new HashMap<>();
        try {
            orderDetailsService.addOrderDetails(dto);

            response.put("timeStamp", LocalDateTime.now().toString());
            response.put("message", "Order details added successfully");
            return ResponseEntity.ok(response);

        } catch (NoSuchElementException | IllegalArgumentException ex) {
            // Handle specific validation errors
            response.put("timeStamp", LocalDateTime.now().toString());
            response.put("message", "Validation failed");
            return ResponseEntity.badRequest().body(response);

        } catch (Exception ex) {
            // Handle unexpected errors
            response.put("timeStamp", LocalDateTime.now().toString());
            response.put("message", "Validation failed");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}


