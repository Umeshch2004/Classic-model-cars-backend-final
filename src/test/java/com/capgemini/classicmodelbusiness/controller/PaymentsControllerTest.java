package com.capgemini.classicmodelbusiness.controller;

import com.capgemini.classicmodelbusiness.dto.PaymentsDTO;
import com.capgemini.classicmodelbusiness.exception.InvalidParameterException;
import com.capgemini.classicmodelbusiness.exception.ResourceNotFoundException;
import com.capgemini.classicmodelbusiness.exception.SuccessResponse;
import com.capgemini.classicmodelbusiness.service.IPaymentsService;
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
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Payments Controller Tests")
class PaymentsControllerTest {

    @Mock(strictness = Mock.Strictness.LENIENT)
    private IPaymentsService paymentsService;

    @InjectMocks
    private PaymentsController paymentsController;

    private PaymentsDTO testPaymentDTO;

    @BeforeEach
    void setUp() {
        testPaymentDTO = new PaymentsDTO();
        testPaymentDTO.setCheckNumber("CHK001");
        testPaymentDTO.setCustomerNumber(103);
        testPaymentDTO.setPaymentDate(LocalDate.now());
        testPaymentDTO.setAmount(BigDecimal.valueOf(5000));
    }

    @Test
    @DisplayName("Should retrieve payments by customer number successfully")
    void testGetPaymentsByCustomerNumber_Success() {
        List<PaymentsDTO> payments = Collections.singletonList(testPaymentDTO);
        when(paymentsService.getPaymentsByCustomerNumber(103)).thenReturn(payments);

        ResponseEntity<List<PaymentsDTO>> response = paymentsController.getPaymentsByCustomerNumber(103);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(paymentsService, times(1)).getPaymentsByCustomerNumber(103);
    }

    @Test
    @DisplayName("Should throw exception for invalid customer number")
    void testGetPaymentsByCustomerNumber_InvalidNumber() {
        assertThrows(InvalidParameterException.class, () ->
            paymentsController.getPaymentsByCustomerNumber(-1)
        );
    }

    @Test
    @DisplayName("Should throw exception when no payments found")
    void testGetPaymentsByCustomerNumber_NotFound() {
        when(paymentsService.getPaymentsByCustomerNumber(999)).thenReturn(Collections.emptyList());

        assertThrows(ResourceNotFoundException.class, () ->
            paymentsController.getPaymentsByCustomerNumber(999)
        );
    }

    @Test
    @DisplayName("Should retrieve payments by date successfully")
    void testGetPaymentsByDate_Success() {
        List<PaymentsDTO> payments = Collections.singletonList(testPaymentDTO);
        when(paymentsService.getPaymentsByDate(any(LocalDate.class))).thenReturn(payments);

        ResponseEntity<List<PaymentsDTO>> response = paymentsController.getPaymentsByDate("2025-12-03");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(paymentsService, times(1)).getPaymentsByDate(any(LocalDate.class));
    }

    @Test
    @DisplayName("Should throw exception for invalid date format")
    void testGetPaymentsByDate_InvalidFormat() {
        assertThrows(InvalidParameterException.class, () ->
            paymentsController.getPaymentsByDate("invalid-date")
        );
    }

    @Test
    @DisplayName("Should throw exception when no payments found for date")
    void testGetPaymentsByDate_NotFound() {
        when(paymentsService.getPaymentsByDate(any(LocalDate.class))).thenReturn(Collections.emptyList());

        assertThrows(ResourceNotFoundException.class, () ->
            paymentsController.getPaymentsByDate("2025-12-03")
        );
    }

    @Test
    @DisplayName("Should update check number successfully")
    void testUpdateCheckNumber_Success() {
        when(paymentsService.updateCheckNumberByCustomerNumber(103, "CHK002")).thenReturn(testPaymentDTO);

        ResponseEntity<SuccessResponse> response = paymentsController.updateCheckNumberByCustomerNumber("CHK002", 103);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(paymentsService, times(1)).updateCheckNumberByCustomerNumber(103, "CHK002");
    }

    @Test
    @DisplayName("Should throw exception when check number is empty")
    void testUpdateCheckNumber_EmptyCheckNumber() {
        assertThrows(InvalidParameterException.class, () ->
            paymentsController.updateCheckNumberByCustomerNumber("", 103)
        );
    }

    @Test
    @DisplayName("Should throw exception for invalid customer number in update")
    void testUpdateCheckNumber_InvalidCustomerNumber() {
        assertThrows(InvalidParameterException.class, () ->
            paymentsController.updateCheckNumberByCustomerNumber("CHK002", -1)
        );
    }

    @Test
    @DisplayName("Should add payment successfully")
    void testAddPayment_Success() {
        when(paymentsService.addPayment(any(PaymentsDTO.class))).thenReturn(testPaymentDTO);

        PaymentsDTO response = paymentsController.addPayment(testPaymentDTO);

        assertNotNull(response);
        verify(paymentsService, times(1)).addPayment(any(PaymentsDTO.class));
    }

    @Test
    @DisplayName("Should retrieve get all payments successfully")
    void testGetAllPayments_Success() {
        List<PaymentsDTO> payments = Collections.singletonList(testPaymentDTO);
        when(paymentsService.getAllPayments()).thenReturn(payments);

        List<PaymentsDTO> response = paymentsController.getAllPayments();

        assertNotNull(response);
        assertEquals(1, response.size());
        verify(paymentsService, times(1)).getAllPayments();
    }

    @Test
    @DisplayName("Should retrieve total amount by customer")
    void testGetTotalAmount_Success() {
        when(paymentsService.getTotalAmountByCustomer(103)).thenReturn(BigDecimal.valueOf(5000));

        ResponseEntity<?> response = paymentsController.getTotalAmount(103);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(paymentsService, times(1)).getTotalAmountByCustomer(103);
    }

    @Test
    @DisplayName("Should update payment amount successfully")
    void testUpdatePaymentAmount_Success() {
        when(paymentsService.updatePaymentAmount("CHK001", BigDecimal.valueOf(6000))).thenReturn(true);

        ResponseEntity<?> response = paymentsController.updatePaymentAmount(BigDecimal.valueOf(6000), "CHK001");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(paymentsService, times(1)).updatePaymentAmount("CHK001", BigDecimal.valueOf(6000));
    }

    @Test
    @DisplayName("Should return not found when updating non-existent payment")
    void testUpdatePaymentAmount_NotFound() {
        when(paymentsService.updatePaymentAmount("INVALID", BigDecimal.valueOf(6000))).thenReturn(false);

        ResponseEntity<?> response = paymentsController.updatePaymentAmount(BigDecimal.valueOf(6000), "INVALID");

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
}

