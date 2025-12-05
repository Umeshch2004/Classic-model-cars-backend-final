package com.capgemini.classicmodelbusiness.controller;

import com.capgemini.classicmodelbusiness.dto.OrdersDTO;
import com.capgemini.classicmodelbusiness.exception.InvalidParameterException;
import com.capgemini.classicmodelbusiness.service.IOrdersService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Orders Controller Tests")
class OrdersControllerTest {

    @Mock(strictness = Mock.Strictness.LENIENT)
    private IOrdersService ordersService;

    @InjectMocks
    private OrdersController ordersController;

    private OrdersDTO testOrderDTO;

    @BeforeEach
    void setUp() {
        testOrderDTO = new OrdersDTO();
        testOrderDTO.setOrderNumber(1);
        testOrderDTO.setCustomerNumber(103);
        testOrderDTO.setOrderDate(LocalDate.now());
        testOrderDTO.setRequiredDate(LocalDate.now().plusDays(5));
        testOrderDTO.setStatus("Pending");
    }

    @Test
    @DisplayName("Should add order successfully")
    void testAddOrder_Success() {
        when(ordersService.addOrder(any(OrdersDTO.class))).thenReturn(testOrderDTO);

        ResponseEntity<?> response = ordersController.addOrder(testOrderDTO);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(ordersService, times(1)).addOrder(any(OrdersDTO.class));
    }

    @Test
    @DisplayName("Should throw exception when adding null order")
    void testAddOrder_NullOrder() {
        assertThrows(InvalidParameterException.class, () ->
            ordersController.addOrder(null)
        );
    }

    @Test
    @DisplayName("Should throw exception for invalid customer number")
    void testAddOrder_InvalidCustomerNumber() {
        testOrderDTO.setCustomerNumber(-1);
        assertThrows(InvalidParameterException.class, () ->
            ordersController.addOrder(testOrderDTO)
        );
    }

    @Test
    @DisplayName("Should throw exception when order date is null")
    void testAddOrder_NullOrderDate() {
        testOrderDTO.setOrderDate(null);
        assertThrows(InvalidParameterException.class, () ->
            ordersController.addOrder(testOrderDTO)
        );
    }

    @Test
    @DisplayName("Should retrieve orders by status successfully")
    void testGetOrdersByStatus_Success() {
        List<OrdersDTO> orders = Collections.singletonList(testOrderDTO);
        when(ordersService.getOrdersByStatus("Pending")).thenReturn(orders);

        ResponseEntity<List<OrdersDTO>> response = ordersController.getOrdersByStatus("Pending");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(ordersService, times(1)).getOrdersByStatus("Pending");
    }

    @Test
    @DisplayName("Should throw exception for empty status")
    void testGetOrdersByStatus_EmptyStatus() {
        assertThrows(InvalidParameterException.class, () ->
            ordersController.getOrdersByStatus("")
        );
    }

    @Test
    @DisplayName("Should update shipped date successfully")
    void testUpdateShippedDate_Success() {
        when(ordersService.updateShippedDate(1, LocalDate.now())).thenReturn(testOrderDTO);

        ResponseEntity<OrdersDTO> response = ordersController.updateShippedDate(1, LocalDate.now().toString());

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(ordersService, times(1)).updateShippedDate(1, LocalDate.now());
    }

    @Test
    @DisplayName("Should throw exception for invalid order number")
    void testUpdateShippedDate_InvalidOrderNumber() {
        assertThrows(InvalidParameterException.class, () ->
            ordersController.updateShippedDate(-1, LocalDate.now().toString())
        );
    }

    @Test
    @DisplayName("Should throw exception for invalid date format")
    void testUpdateShippedDate_InvalidDateFormat() {
        assertThrows(InvalidParameterException.class, () ->
            ordersController.updateShippedDate(1, "invalid-date")
        );
    }

    @Test
    @DisplayName("Should retrieve orders by customer and status")
    void testGetOrdersByCustomerAndStatus_Success() {
        List<OrdersDTO> orders = Collections.singletonList(testOrderDTO);
        when(ordersService.getOrdersByCustomerAndStatus(103, "Pending")).thenReturn(orders);

        ResponseEntity<?> response = ordersController.getOrdersByCustomerAndStatus(103, "Pending");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(ordersService, times(1)).getOrdersByCustomerAndStatus(103, "Pending");
    }

    @Test
    @DisplayName("Should return not found when no orders found")
    void testGetOrdersByCustomerAndStatus_NotFound() {
        when(ordersService.getOrdersByCustomerAndStatus(999, "Pending")).thenReturn(Collections.emptyList());

        ResponseEntity<?> response = ordersController.getOrdersByCustomerAndStatus(999, "Pending");

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    @DisplayName("Should retrieve shipped orders with products")
    void testGetShippedOrdersWithProducts_Success() {
        List<OrdersDTO> orders = Collections.singletonList(testOrderDTO);
        when(ordersService.getShippedOrdersWithProducts()).thenReturn(orders);

        List<OrdersDTO> response = ordersController.getShippedOrdersWithProducts();

        assertNotNull(response);
        assertEquals(1, response.size());
        verify(ordersService, times(1)).getShippedOrdersWithProducts();
    }

    @Test
    @DisplayName("Should update order status successfully")
    void testUpdateOrderStatus_Success() {
        when(ordersService.updateOrderStatus(1, "Shipped")).thenReturn(true);

        ResponseEntity<Map<String, String>> response = ordersController.updateOrderStatus(1, "Shipped");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(ordersService, times(1)).updateOrderStatus(1, "Shipped");
    }

    @Test
    @DisplayName("Should return not found when updating non-existent order")
    void testUpdateOrderStatus_NotFound() {
        when(ordersService.updateOrderStatus(999, "Shipped")).thenReturn(false);

        ResponseEntity<Map<String, String>> response = ordersController.updateOrderStatus(999, "Shipped");

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    @DisplayName("Should retrieve all orders successfully")
    void testGetAllOrders_Success() {
        List<OrdersDTO> orders = Collections.singletonList(testOrderDTO);
        when(ordersService.getAllOrders()).thenReturn(orders);

        ResponseEntity<Map<String, Object>> response = ordersController.getAllOrders();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(ordersService, times(1)).getAllOrders();
    }

    @Test
    @DisplayName("Should retrieve order by order number")
    void testGetOrderByOrderNumber_Success() {
        when(ordersService.getOrderByOrderNumber(1)).thenReturn(testOrderDTO);

        OrdersDTO response = ordersController.getOrderByOrderNumber(1);

        assertNotNull(response);
        verify(ordersService, times(1)).getOrderByOrderNumber(1);
    }
}

