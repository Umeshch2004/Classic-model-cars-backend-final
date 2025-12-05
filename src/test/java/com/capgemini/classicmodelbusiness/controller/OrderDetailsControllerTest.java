package com.capgemini.classicmodelbusiness.controller;

import com.capgemini.classicmodelbusiness.dto.OrderDetailsDTO;
import com.capgemini.classicmodelbusiness.exception.InvalidParameterException;
import com.capgemini.classicmodelbusiness.service.IOrderDetailsService;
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
@DisplayName("Order Details Controller Tests")
class OrderDetailsControllerTest {

    @Mock(strictness = Mock.Strictness.LENIENT)
    private IOrderDetailsService orderDetailsService;

    @InjectMocks
    private OrderDetailsController orderDetailsController;

    private OrderDetailsDTO testOrderDetailDTO;

    @BeforeEach
    void setUp() {
        testOrderDetailDTO = new OrderDetailsDTO();
        testOrderDetailDTO.setOrderNumber(1);
        testOrderDetailDTO.setProductCode("S10_1949");
        testOrderDetailDTO.setQuantityOrdered(10);
        testOrderDetailDTO.setPriceEach(BigDecimal.valueOf(50.0));
        testOrderDetailDTO.setOrderLineNumber(1);
    }

    @Test
    @DisplayName("Should retrieve all order details successfully")
    void testGetAllOrderDetails_Success() {
        List<OrderDetailsDTO> orderDetails = Collections.singletonList(testOrderDetailDTO);
        when(orderDetailsService.getAllOrderDetails()).thenReturn(orderDetails);

        ResponseEntity<List<OrderDetailsDTO>> response = orderDetailsController.getAllOrderDetails();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(orderDetailsService, times(1)).getAllOrderDetails();
    }

    @Test
    @DisplayName("Should retrieve order details by order number successfully")
    void testGetOrderDetailsByOrderNumber_Success() {
        List<OrderDetailsDTO> orderDetails = Collections.singletonList(testOrderDetailDTO);
        when(orderDetailsService.getOrderDetailsByOrderNumber(1)).thenReturn(orderDetails);

        ResponseEntity<List<OrderDetailsDTO>> response = orderDetailsController.getOrderDetailsByOrderNumber(1);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(orderDetailsService, times(1)).getOrderDetailsByOrderNumber(1);
    }

    @Test
    @DisplayName("Should throw exception for invalid order number")
    void testGetOrderDetailsByOrderNumber_InvalidNumber() {
        assertThrows(InvalidParameterException.class, () ->
            orderDetailsController.getOrderDetailsByOrderNumber(-1)
        );
    }

    @Test
    @DisplayName("Should retrieve specific order details successfully")
    void testGetOrderDetails_Success() {
        when(orderDetailsService.getOrderDetails(1, "S10_1949")).thenReturn(testOrderDetailDTO);

        ResponseEntity<OrderDetailsDTO> response = orderDetailsController.getOrderDetails(1, "S10_1949");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(orderDetailsService, times(1)).getOrderDetails(1, "S10_1949");
    }

    @Test
    @DisplayName("Should throw exception for invalid order number in get details")
    void testGetOrderDetails_InvalidOrderNumber() {
        assertThrows(InvalidParameterException.class, () ->
            orderDetailsController.getOrderDetails(-1, "S10_1949")
        );
    }

    @Test
    @DisplayName("Should throw exception for empty product code")
    void testGetOrderDetails_EmptyProductCode() {
        assertThrows(InvalidParameterException.class, () ->
            orderDetailsController.getOrderDetails(1, "")
        );
    }

    @Test
    @DisplayName("Should retrieve total order amount successfully")
    void testGetTotalOrderAmount_Success() {
        when(orderDetailsService.getTotalOrderAmountByOrderNumber(1)).thenReturn(500.0);

        ResponseEntity<Map<String, Object>> response = orderDetailsController.getTotalOrderAmount(1);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(orderDetailsService, times(1)).getTotalOrderAmountByOrderNumber(1);
    }

    @Test
    @DisplayName("Should throw exception for invalid order number in amount calculation")
    void testGetTotalOrderAmount_InvalidNumber() {
        assertThrows(InvalidParameterException.class, () ->
            orderDetailsController.getTotalOrderAmount(-1)
        );
    }

    @Test
    @DisplayName("Should retrieve total sales successfully")
    void testGetTotalSales_Success() {
        when(orderDetailsService.getTotalSalesAllOrderDetails()).thenReturn(50000.0);

        ResponseEntity<Map<String, Object>> response = orderDetailsController.getTotalSales();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(orderDetailsService, times(1)).getTotalSalesAllOrderDetails();
    }

    @Test
    @DisplayName("Should add order details successfully")
    void testAddOrderDetails_Success() {
        ResponseEntity<Map<String, String>> response = orderDetailsController.addOrderDetails(testOrderDetailDTO);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(orderDetailsService, times(1)).addOrderDetails(any(OrderDetailsDTO.class));
    }

    @Test
    @DisplayName("Should handle validation error in add order details")
    void testAddOrderDetails_ValidationError() {
        doThrow(new IllegalArgumentException("Invalid data")).when(orderDetailsService).addOrderDetails(any(OrderDetailsDTO.class));

        ResponseEntity<Map<String, String>> response = orderDetailsController.addOrderDetails(testOrderDetailDTO);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    @DisplayName("Should handle exception in add order details")
    void testAddOrderDetails_Exception() {
        doThrow(new RuntimeException("Database error")).when(orderDetailsService).addOrderDetails(any(OrderDetailsDTO.class));

        ResponseEntity<Map<String, String>> response = orderDetailsController.addOrderDetails(testOrderDetailDTO);

        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    @DisplayName("Should verify service is called for order details")
    void testGetOrderDetailsByOrderNumber_VerifyService() {
        List<OrderDetailsDTO> orderDetails = Collections.singletonList(testOrderDetailDTO);
        when(orderDetailsService.getOrderDetailsByOrderNumber(1)).thenReturn(orderDetails);

        orderDetailsController.getOrderDetailsByOrderNumber(1);

        verify(orderDetailsService, times(1)).getOrderDetailsByOrderNumber(1);
    }
}

