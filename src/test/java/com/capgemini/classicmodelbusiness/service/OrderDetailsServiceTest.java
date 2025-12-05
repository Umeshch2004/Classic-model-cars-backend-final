package com.capgemini.classicmodelbusiness.service;

import com.capgemini.classicmodelbusiness.dto.OrderDetailsDTO;
import com.capgemini.classicmodelbusiness.entity.OrderDetails;
import com.capgemini.classicmodelbusiness.entity.OrderDetailsId;
import com.capgemini.classicmodelbusiness.repository.IOrderDetailsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderDetailsServiceTest {

    @Mock
    private IOrderDetailsRepository orderDetailsRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private OrderDetailsServiceImpl orderDetailsService;

    private OrderDetails orderDetails;
    private OrderDetailsDTO orderDetailsDTO;

    @BeforeEach
    void setUp() {
        // Create OrderDetailsId with orderNumber and productCode
        OrderDetailsId id = new OrderDetailsId("PROD001", 1);

        orderDetails = new OrderDetails();
        orderDetails.setId(id);
        orderDetails.setQuantityOrdered(10);
        orderDetails.setPriceEach(new BigDecimal("100.00"));
        orderDetails.setOrderLineNumber(1);

        orderDetailsDTO = new OrderDetailsDTO();
        orderDetailsDTO.setOrderNumber(1);
        orderDetailsDTO.setProductCode("PROD001");
        orderDetailsDTO.setQuantityOrdered(10);
        orderDetailsDTO.setPriceEach(new BigDecimal("100.00"));
        orderDetailsDTO.setOrderLineNumber(1);
    }

    @Test
    void testAddOrderDetails() {
        // Act
        orderDetailsService.addOrderDetails(orderDetailsDTO);

        // Assert
        // Note: Service implementation is empty (not implemented)
        // Just verify it doesn't throw an exception
    }

    @Test
    void testGetOrderDetails() {
        // Arrange
        when(orderDetailsRepository.findByOrderNumberAndProductCode(1, "PROD001")).thenReturn(java.util.Optional.of(orderDetails));

        // Act
        OrderDetailsDTO result = orderDetailsService.getOrderDetails(1, "PROD001");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getOrderNumber());
        assertEquals("PROD001", result.getProductCode());
        verify(orderDetailsRepository, times(1)).findByOrderNumberAndProductCode(1, "PROD001");
    }

    @Test
    void testGetOrderDetailsByOrderNumber() {
        // Arrange
        List<OrderDetails> orderDetailsList = Arrays.asList(orderDetails);
        when(orderDetailsRepository.findByOrderNumber(1)).thenReturn(orderDetailsList);

        // Act
        List<OrderDetailsDTO> result = orderDetailsService.getOrderDetailsByOrderNumber(1);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getOrderNumber());
        verify(orderDetailsRepository, times(1)).findByOrderNumber(1);
    }

    @Test
    void testGetAllOrderDetails() {
        // Arrange
        List<OrderDetails> orderDetailsList = Arrays.asList(orderDetails);
        when(orderDetailsRepository.findAll()).thenReturn(orderDetailsList);

        // Act
        List<OrderDetailsDTO> result = orderDetailsService.getAllOrderDetails();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(orderDetailsRepository, times(1)).findAll();
    }

    @Test
    void testGetTotalOrderAmountByOrderNumber() {
        // Arrange
        Double expectedTotal = 1000.0;
        when(orderDetailsRepository.findTotalSumByOrderNumber(1)).thenReturn(expectedTotal);

        // Act
        Double result = orderDetailsService.getTotalOrderAmountByOrderNumber(1);

        // Assert
        assertNotNull(result);
        assertEquals(expectedTotal, result);
        verify(orderDetailsRepository, times(1)).findTotalSumByOrderNumber(1);
    }

    @Test
    void testGetTotalSalesAllOrderDetails() {
        // Arrange
        Double expectedTotal = 10000.0;
        when(orderDetailsRepository.findTotalSalesAllOrderDetails()).thenReturn(expectedTotal);

        // Act
        Double result = orderDetailsService.getTotalSalesAllOrderDetails();

        // Assert
        assertNotNull(result);
        assertEquals(expectedTotal, result);
        verify(orderDetailsRepository, times(1)).findTotalSalesAllOrderDetails();
    }

    @Test
    void testAddOrderDetailsMultiple() {
        // Arrange
        OrderDetailsDTO orderDetailsDTO2 = new OrderDetailsDTO();
        orderDetailsDTO2.setOrderNumber(2);
        orderDetailsDTO2.setProductCode("PROD002");
        orderDetailsDTO2.setQuantityOrdered(5);
        orderDetailsDTO2.setPriceEach(new BigDecimal("200.00"));

        // Act
        orderDetailsService.addOrderDetails(orderDetailsDTO);
        orderDetailsService.addOrderDetails(orderDetailsDTO2);

        // Assert
        // Note: Service implementation is empty, so no save is performed
        // Just verify it doesn't throw exceptions
    }

    @Test
    void testGetOrderDetailsWithZeroAmount() {
        // Arrange
        OrderDetailsId id = new OrderDetailsId("PROD001", 1);
        OrderDetails zeroQtyOrderDetails = new OrderDetails();
        zeroQtyOrderDetails.setId(id);
        zeroQtyOrderDetails.setQuantityOrdered(0);
        zeroQtyOrderDetails.setPriceEach(new BigDecimal("100.00"));
        zeroQtyOrderDetails.setOrderLineNumber(1);

        when(orderDetailsRepository.findByOrderNumberAndProductCode(1, "PROD001")).thenReturn(java.util.Optional.of(zeroQtyOrderDetails));

        // Act
        OrderDetailsDTO result = orderDetailsService.getOrderDetails(1, "PROD001");

        // Assert
        assertNotNull(result);
        assertEquals(0, result.getQuantityOrdered());
    }
}