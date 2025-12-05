package com.capgemini.classicmodelbusiness.service;

import com.capgemini.classicmodelbusiness.dto.OrdersDTO;
import com.capgemini.classicmodelbusiness.dto.OrdersDTO;
import com.capgemini.classicmodelbusiness.entity.Customers;
import com.capgemini.classicmodelbusiness.entity.Orders;
import com.capgemini.classicmodelbusiness.repository.IOrdersRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrdersServiceTest {

    @Mock
    private IOrdersRepository ordersRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private OrdersServiceImpl ordersService;

    private Orders order;
    private OrdersDTO ordersDTO;

    @BeforeEach
    void setUp() {
        order = new Orders();
        order.setOrderNumber(1);
        order.setOrderDate(LocalDate.of(2024, 1, 15));
        order.setRequiredDate(LocalDate.of(2024, 1, 25));
        order.setShippedDate(LocalDate.of(2024, 1, 20));
        order.setStatus("Shipped");
        order.setComments("Fragile items");
        // Set customer to avoid NullPointerException
        Customers customer = new Customers();
        customer.setCustomerNumber(1);
        customer.setCustomerName("Test Customer");
        order.setCustomer(customer);

        ordersDTO = new OrdersDTO();
        ordersDTO.setOrderNumber(1);
        ordersDTO.setOrderDate(LocalDate.of(2024, 1, 15));
        ordersDTO.setRequiredDate(LocalDate.of(2024, 1, 25));
        ordersDTO.setShippedDate(LocalDate.of(2024, 1, 20));
        ordersDTO.setStatus("Shipped");
        ordersDTO.setComments("Fragile items");
        ordersDTO.setCustomerNumber(1);
    }

    @Test
    void testAddOrder() {
        // Arrange
        when(ordersRepository.save(any(Orders.class))).thenReturn(order);

        // Act
        OrdersDTO result = ordersService.addOrder(ordersDTO);

        // Assert
        assertNotNull(result);
        assertEquals(ordersDTO.getOrderNumber(), result.getOrderNumber());
        assertEquals("Shipped", result.getStatus());
        verify(ordersRepository, times(1)).save(any(Orders.class));
    }

    @Test
    void testGetOrderByOrderNumber() {
        // Arrange
        OrdersDTO dtoWithCustomer = new OrdersDTO();
        dtoWithCustomer.setOrderNumber(1);
        dtoWithCustomer.setOrderDate(LocalDate.of(2024, 1, 15));
        dtoWithCustomer.setRequiredDate(LocalDate.of(2024, 1, 25));
        dtoWithCustomer.setShippedDate(LocalDate.of(2024, 1, 20));
        dtoWithCustomer.setStatus("Shipped");
        dtoWithCustomer.setComments("Fragile items");
        dtoWithCustomer.setCustomerNumber(1);

        when(ordersRepository.findById(1)).thenReturn(Optional.of(order));
        when(modelMapper.map(order, OrdersDTO.class)).thenReturn(dtoWithCustomer);

        // Act
        OrdersDTO result = ordersService.getOrderByOrderNumber(1);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getOrderNumber());
        assertEquals(1, result.getCustomerNumber());
        verify(ordersRepository, times(1)).findById(1);
    }

    @Test
    void testGetOrdersByStatus() {
        // Arrange
        List<Orders> ordersList = Arrays.asList(order);
        when(ordersRepository.findByStatusIgnoreCase("Shipped")).thenReturn(ordersList);

        // Act
        List<OrdersDTO> result = ordersService.getOrdersByStatus("Shipped");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Shipped", result.get(0).getStatus());
        verify(ordersRepository, times(1)).findByStatusIgnoreCase("Shipped");
    }

    @Test
    void testGetAllOrders() {
        // Arrange
        List<Orders> ordersList = Arrays.asList(order);
        when(ordersRepository.findAll()).thenReturn(ordersList);

        // Act
        List<OrdersDTO> result = ordersService.getAllOrders();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(ordersRepository, times(1)).findAll();
    }

    @Test
    void testGetOrdersByOrderDate() {
        // Arrange
        LocalDate orderDate = LocalDate.of(2024, 1, 15);
        List<Orders> ordersList = Arrays.asList(order);
        OrdersDTO dtoWithCustomer = new OrdersDTO();
        dtoWithCustomer.setOrderNumber(1);
        dtoWithCustomer.setOrderDate(orderDate);
        dtoWithCustomer.setRequiredDate(LocalDate.of(2024, 1, 25));
        dtoWithCustomer.setShippedDate(LocalDate.of(2024, 1, 20));
        dtoWithCustomer.setStatus("Shipped");
        dtoWithCustomer.setCustomerNumber(1);

        when(ordersRepository.findByOrderDate(orderDate)).thenReturn(ordersList);
        when(modelMapper.map(order, OrdersDTO.class)).thenReturn(dtoWithCustomer);

        // Act
        List<OrdersDTO> result = ordersService.getOrdersByOrderDate(orderDate);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(orderDate, result.get(0).getOrderDate());
        verify(ordersRepository, times(1)).findByOrderDate(orderDate);
    }

    @Test
    void testGetOrdersByShippedDate() {
        // Arrange
        LocalDate shippedDate = LocalDate.of(2024, 1, 20);
        List<Orders> ordersList = Arrays.asList(order);
        OrdersDTO dtoWithCustomer = new OrdersDTO();
        dtoWithCustomer.setOrderNumber(1);
        dtoWithCustomer.setOrderDate(LocalDate.of(2024, 1, 15));
        dtoWithCustomer.setRequiredDate(LocalDate.of(2024, 1, 25));
        dtoWithCustomer.setShippedDate(shippedDate);
        dtoWithCustomer.setStatus("Shipped");
        dtoWithCustomer.setCustomerNumber(1);

        when(ordersRepository.findByShippedDate(shippedDate)).thenReturn(ordersList);
        when(modelMapper.map(order, OrdersDTO.class)).thenReturn(dtoWithCustomer);

        // Act
        List<OrdersDTO> result = ordersService.getOrdersByShippedDate(shippedDate);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(shippedDate, result.get(0).getShippedDate());
        verify(ordersRepository, times(1)).findByShippedDate(shippedDate);
    }

    @Test
    void testGetOrdersByCustomerNumber() {
        // Arrange
        List<Orders> ordersList = Arrays.asList(order);
        when(ordersRepository.findByCustomerCustomerNumber(1)).thenReturn(ordersList);
        when(modelMapper.map(order, OrdersDTO.class)).thenReturn(ordersDTO);

        // Act
        List<OrdersDTO> result = ordersService.getOrdersByCustomerNumber(1);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(ordersRepository, times(1)).findByCustomerCustomerNumber(1);
    }

    @Test
    void testUpdateShippedDate() {
        // Arrange
        LocalDate newDate = LocalDate.of(2024, 1, 21);
        order.setShippedDate(newDate);
        OrdersDTO resultDTO = new OrdersDTO();
        resultDTO.setOrderNumber(1);
        resultDTO.setOrderDate(LocalDate.of(2024, 1, 15));
        resultDTO.setRequiredDate(LocalDate.of(2024, 1, 25));
        resultDTO.setShippedDate(newDate);
        resultDTO.setStatus("Shipped");
        resultDTO.setCustomerNumber(1);

        when(ordersRepository.findById(1)).thenReturn(Optional.of(order));
        when(ordersRepository.save(any(Orders.class))).thenReturn(order);

        // Act
        OrdersDTO result = ordersService.updateShippedDate(1, newDate);

        // Assert
        assertNotNull(result);
        assertEquals(newDate, result.getShippedDate());
        verify(ordersRepository, times(1)).findById(1);
        verify(ordersRepository, times(1)).save(any(Orders.class));
    }

    @Test
    void testUpdateOrderStatus() {
        // Arrange
        when(ordersRepository.findById(1)).thenReturn(Optional.of(order));
        when(ordersRepository.save(any(Orders.class))).thenReturn(order);

        // Act
        boolean result = ordersService.updateOrderStatus(1, "Delivered");

        // Assert
        assertTrue(result);
        verify(ordersRepository, times(1)).save(any(Orders.class));
    }

    @Test
    void testGetOrdersByRequiredDate() {
        // Arrange
        LocalDate requiredDate = LocalDate.of(2024, 1, 25);
        List<Orders> ordersList = Arrays.asList(order);
        when(ordersRepository.findByRequiredDate(requiredDate)).thenReturn(ordersList);

        // Act
        List<OrdersDTO> result = ordersService.getOrdersByRequiredDate(requiredDate);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(requiredDate, result.get(0).getRequiredDate());
        verify(ordersRepository, times(1)).findByRequiredDate(requiredDate);
    }
}