package com.capgemini.classicmodelbusiness.controller;

import com.capgemini.classicmodelbusiness.dto.OrderDetailsDTO;
import com.capgemini.classicmodelbusiness.dto.OrdersDTO;

import com.capgemini.classicmodelbusiness.dto.ProductDTO;
import com.capgemini.classicmodelbusiness.entity.Orders;
import com.capgemini.classicmodelbusiness.exception.InvalidParameterException;
import com.capgemini.classicmodelbusiness.service.IOrdersService;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/orders")
@Tag(name = "Orders", description = "Endpoints for managing orders")
public class OrdersController {

    @Autowired
    private IOrdersService ordersService;

    @PostMapping("/add")
    @Operation(summary = "Add new Order", description = "Create a new order for a customer")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order created successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = OrdersDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid order data"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Map<String, Object>> addOrder(
            @RequestBody
            @Parameter(description = "The order details (customerNumber, orderDate, requiredDate, status, comments required)")
            OrdersDTO ordersDTO) {

        if (ordersDTO == null) {
            throw new InvalidParameterException("Order data cannot be null");
        }

        if (ordersDTO.getCustomerNumber() == null || ordersDTO.getCustomerNumber() <= 0) {
            throw new InvalidParameterException("Customer number must be greater than 0");
        }

        if (ordersDTO.getOrderDate() == null) {
            throw new InvalidParameterException("Order date is required");
        }

        if (ordersDTO.getRequiredDate() == null) {
            throw new InvalidParameterException("Required date is required");
        }

        try {
            OrdersDTO createdOrder = ordersService.addOrder(ordersDTO);

            Map<String, Object> response = new HashMap<>();
            response.put("timeStamp", LocalDateTime.now().toString());
            response.put("message", "Order created successfully");
            response.put("order", createdOrder);

            return ResponseEntity.ok(response);
        } catch (InvalidParameterException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new RuntimeException("Error creating order: " + ex.getMessage(), ex);
        }
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<OrdersDTO>> getOrdersByStatus(
            @PathVariable String status) {

        if (status == null || status.trim().isEmpty()) {
            throw new InvalidParameterException("Status cannot be null or empty");
        }

        List<OrdersDTO> orders = ordersService.getOrdersByStatus(status);
        return ResponseEntity.ok(orders);
    }

    @PutMapping("/{order_number}/{shipped_date}")
    public ResponseEntity<OrdersDTO> updateShippedDate(
            @PathVariable Integer order_number,
            @PathVariable String shipped_date) {

        if (order_number == null || order_number <= 0) {
            throw new InvalidParameterException("Order number must be greater than 0");
        }
        if (shipped_date == null || shipped_date.trim().isEmpty()) {
            throw new InvalidParameterException("Shipped date cannot be null or empty");
        }

        try {
            LocalDate shippedDateParsed = LocalDate.parse(shipped_date);

            OrdersDTO updatedOrder = ordersService.updateShippedDate(order_number, shippedDateParsed);
            return ResponseEntity.ok(updatedOrder);
        } catch (java.time.format.DateTimeParseException ex) {
            throw new InvalidParameterException(
                    "Invalid date format. Use ISO 8601 format (yyyy-MM-dd). Provided: " + shipped_date);
        }
    }
    @GetMapping("/{customerNumber}/{status}")
    public ResponseEntity<?> getOrdersByCustomerAndStatus(
            @PathVariable Integer customerNumber,
            @PathVariable String status) {

        List<OrdersDTO> orders = ordersService.getOrdersByCustomerAndStatus(customerNumber, status);
        if (orders == null || orders.isEmpty()) {
            Map<String, String> response = new HashMap<>();
            response.put("timeStamp", LocalDateTime.now().toString());
            response.put("message", "validation failed");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        return ResponseEntity.ok(orders);
    }
    @GetMapping("/products_shipped_details")
    public List<OrdersDTO> getShippedOrdersWithProducts() {
        return ordersService.getShippedOrdersWithProducts();
    }
    @PutMapping("/{orderNumber}/status/{status}")
    public ResponseEntity<Map<String, String>> updateOrderStatus(
            @PathVariable Integer orderNumber,
            @PathVariable String status) {

        boolean updated = ordersService.updateOrderStatus(orderNumber, status);

        Map<String, String> response = new HashMap<>();
        response.put("timeStamp", LocalDateTime.now().toString());

        if (!updated) {
            response.put("message", "validation failed");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        response.put("message", "Order status updated successfully");
        return ResponseEntity.ok(response);
    }
    @GetMapping("/customer/{customerNumber}")
    public ResponseEntity<?> getOrdersByCustomerNumber(@PathVariable Integer customerNumber) {
        List<OrdersDTO> orders = ordersService.getOrdersByCustomerNumber(customerNumber);
        if (orders == null || orders.isEmpty()) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("timestamp", LocalDateTime.now());
            errorResponse.put("message", "validation failed");
            errorResponse.put("customerNumber", customerNumber);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }

        return ResponseEntity.ok(orders);
    }
    public OrdersController(IOrdersService ordersService) {
        this.ordersService = ordersService;
    }

    @GetMapping("/{orderNumber}")
    public OrdersDTO getOrderByOrderNumber(@PathVariable int orderNumber) {
        return ordersService.getOrderByOrderNumber(orderNumber);
    }

    @GetMapping("/order_date/{orderDate}")
    public ResponseEntity<List<OrdersDTO>> getOrdersByOrderDate(@PathVariable LocalDate orderDate) {
        List<OrdersDTO> orders = ordersService.getOrdersByOrderDate(orderDate);
        if (orders.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/shipped_date/{shippedDate}")
    public ResponseEntity<List<OrdersDTO>> getOrdersByShippedDate(@PathVariable LocalDate shippedDate) {
        List<OrdersDTO> orders = ordersService.getOrdersByShippedDate(shippedDate);
        if (orders.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/products_details/{orderNumber}")
    public ResponseEntity<List<ProductDTO>> getProductsByOrderNumber(@PathVariable int orderNumber) {
        List<ProductDTO> products = ordersService.getProductsByOrderNumber(orderNumber);
        if (products.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(products);
    }


    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> getAllOrders() {
        List<OrdersDTO> ordersList = ordersService.getAllOrders(); // No need to map

        Map<String, Object> response = new HashMap<>();
        response.put("timeStamp", LocalDateTime.now());
        response.put("message", ordersList.isEmpty() ? "No orders found" : "Orders fetched successfully");
        response.put("orders", ordersList);

        return ResponseEntity.ok(response);
    }


    @GetMapping("/required_date/{requiredDate}")
    public ResponseEntity<Map<String, Object>> getOrdersByRequiredDate(@PathVariable String requiredDate) {
        LocalDate date = LocalDate.parse(requiredDate);
        List<OrdersDTO> ordersList = ordersService.getOrdersByRequiredDate(date);

        Map<String, Object> response = new HashMap<>();
        response.put("timeStamp", LocalDateTime.now());
        response.put("message", ordersList.isEmpty() ? "No orders found" : "Orders fetched successfully");
        response.put("orders", ordersList);

        return ResponseEntity.ok(response);
    }




    // ✅ Conversion method inside controller
        private OrdersDTO convertToDTO(Orders order) {
            OrdersDTO dto = new OrdersDTO();
            dto.setOrderNumber(order.getOrderNumber());
            dto.setOrderDate(order.getOrderDate());
            dto.setRequiredDate(order.getRequiredDate());
            dto.setShippedDate(order.getShippedDate());
            dto.setStatus(order.getStatus());
            dto.setComments(order.getComments());
            dto.setCustomerNumber(order.getCustomer() != null ? order.getCustomer().getCustomerNumber() : null);

            // ✅ Map order details to OrderDetailsDTO
            dto.setOrderDetails(order.getOrderDetails().stream()
                    .map(detail -> new OrderDetailsDTO(
                            detail.getProduct().getProductCode(),
                            detail.getQuantityOrdered(),
                            detail.getPriceEach(),
                            detail.getOrderLineNumber()
                    ))
                    .toList());

            return dto;
        }
    }

