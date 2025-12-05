package com.capgemini.classicmodelbusiness.service;

import com.capgemini.classicmodelbusiness.dto.PaymentsDTO;
import com.capgemini.classicmodelbusiness.entity.Customers;
import com.capgemini.classicmodelbusiness.entity.Payments;
import com.capgemini.classicmodelbusiness.repository.ICustomersRepository;
import com.capgemini.classicmodelbusiness.repository.IPaymentsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentsServiceTest {

    @Mock
    private IPaymentsRepository paymentsRepository;

    @Mock
    private ICustomersRepository customersRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private PaymentsServiceImp paymentsService;

    private Payments payment;
    private PaymentsDTO paymentsDTO;
    private Customers customer;

    @BeforeEach
    void setUp() {
        // Setup customer
        customer = new Customers();
        customer.setCustomerNumber(1);
        customer.setCustomerName("Test Customer");

        // Setup payment
        payment = new Payments();
        payment.setCheckNumber("CHK001");
        payment.setPaymentDate(LocalDate.of(2024, 1, 15));
        payment.setAmount(new BigDecimal("5000.00"));
        payment.setCustomer(customer);

        paymentsDTO = new PaymentsDTO();
        paymentsDTO.setCheckNumber("CHK001");
        paymentsDTO.setPaymentDate(LocalDate.of(2024, 1, 15));
        paymentsDTO.setAmount(new BigDecimal("5000.00"));
        paymentsDTO.setCustomerNumber(1);
    }

    @Test
    void testAddPayment() {
        // Arrange
        when(customersRepository.findById(1)).thenReturn(Optional.of(customer));
        when(modelMapper.map(paymentsDTO, Payments.class)).thenReturn(payment);
        when(paymentsRepository.save(any(Payments.class))).thenReturn(payment);
        when(modelMapper.map(payment, PaymentsDTO.class)).thenReturn(paymentsDTO);

        // Act
        PaymentsDTO result = paymentsService.addPayment(paymentsDTO);

        // Assert
        assertNotNull(result);
        assertEquals(paymentsDTO.getCheckNumber(), result.getCheckNumber());
        assertEquals(new BigDecimal("5000.00"), result.getAmount());
        verify(paymentsRepository, times(1)).save(any(Payments.class));
        verify(customersRepository, times(1)).findById(1);
    }

    @Test
    void testGetPaymentByCheckNumber() {
        // Arrange
        when(paymentsRepository.findById("CHK001")).thenReturn(Optional.of(payment));
        when(modelMapper.map(payment, PaymentsDTO.class)).thenReturn(paymentsDTO);

        // Act
        PaymentsDTO result = paymentsService.getPaymentByCheckNumber("CHK001");

        // Assert
        assertNotNull(result);
        assertEquals("CHK001", result.getCheckNumber());
        verify(paymentsRepository, times(1)).findById("CHK001");
    }

    @Test
    void testGetAllPayments() {
        // Arrange
        List<Payments> paymentsList = Arrays.asList(payment);
        when(paymentsRepository.findAll()).thenReturn(paymentsList);
        when(modelMapper.map(payment, PaymentsDTO.class)).thenReturn(paymentsDTO);

        // Act
        List<PaymentsDTO> result = paymentsService.getAllPayments();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("CHK001", result.get(0).getCheckNumber());
        verify(paymentsRepository, times(1)).findAll();
    }

    @Test
    void testGetPaymentsByAmountGreaterThan() {
        // Arrange
        BigDecimal amount = new BigDecimal("4000.00");
        List<Payments> paymentsList = Arrays.asList(payment);
        when(paymentsRepository.findByAmountGreaterThan(amount)).thenReturn(paymentsList);
        when(modelMapper.map(payment, PaymentsDTO.class)).thenReturn(paymentsDTO);

        // Act
        List<PaymentsDTO> result = paymentsService.getPaymentsByAmountGreaterThan(amount);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getAmount().compareTo(amount) > 0);
        verify(paymentsRepository, times(1)).findByAmountGreaterThan(amount);
    }

    @Test
    void testGetPaymentsByDate() {
        // Arrange
        LocalDate paymentDate = LocalDate.of(2024, 1, 15);
        List<Payments> paymentsList = Arrays.asList(payment);
        when(paymentsRepository.findByPaymentDate(paymentDate)).thenReturn(paymentsList);
        when(modelMapper.map(payment, PaymentsDTO.class)).thenReturn(paymentsDTO);

        // Act
        List<PaymentsDTO> result = paymentsService.getPaymentsByDate(paymentDate);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(paymentDate, result.get(0).getPaymentDate());
        verify(paymentsRepository, times(1)).findByPaymentDate(paymentDate);
    }

    @Test
    void testDeletePayment() {
        // Arrange
        String checkNumber = "CHK001";
        when(paymentsRepository.findById(checkNumber)).thenReturn(Optional.of(payment));

        // Act
        paymentsService.deletePayment(checkNumber);

        // Assert
        verify(paymentsRepository, times(1)).delete(payment);
    }

    @Test
    void testGetPaymentsByAmountLessThan() {
        // Arrange
        BigDecimal amount = new BigDecimal("6000.00");
        List<Payments> paymentsList = Arrays.asList(payment);
        when(paymentsRepository.findByAmountLessThan(amount)).thenReturn(paymentsList);
        when(modelMapper.map(payment, PaymentsDTO.class)).thenReturn(paymentsDTO);

        // Act
        List<PaymentsDTO> result = paymentsService.getPaymentsByAmountLessThan(amount);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getAmount().compareTo(amount) < 0);
    }

    @Test
    void testGetPaymentsByAmountBetween() {
        // Arrange
        BigDecimal minAmount = new BigDecimal("4000.00");
        BigDecimal maxAmount = new BigDecimal("6000.00");
        List<Payments> paymentsList = Arrays.asList(payment);
        when(paymentsRepository.findByAmountBetween(minAmount, maxAmount)).thenReturn(paymentsList);
        when(modelMapper.map(payment, PaymentsDTO.class)).thenReturn(paymentsDTO);

        // Act
        List<PaymentsDTO> result = paymentsService.getPaymentsByAmountBetween(minAmount, maxAmount);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getAmount().compareTo(minAmount) >= 0);
        assertTrue(result.get(0).getAmount().compareTo(maxAmount) <= 0);
    }

    @Test
    void testUpdatePaymentAmount() {
        // Arrange
        String checkNumber = "CHK001";
        BigDecimal newAmount = new BigDecimal("6000.00");
        when(paymentsRepository.findByCheckNumber(checkNumber)).thenReturn(Optional.of(payment));
        when(paymentsRepository.save(any(Payments.class))).thenReturn(payment);

        // Act
        boolean result = paymentsService.updatePaymentAmount(checkNumber, newAmount);

        // Assert
        assertTrue(result);
        verify(paymentsRepository, times(1)).save(any(Payments.class));
    }

    @Test
    void testUpdatePayment() {
        // Arrange
        String checkNumber = "CHK001";
        paymentsDTO.setAmount(new BigDecimal("7000.00"));
        when(paymentsRepository.findById(checkNumber)).thenReturn(Optional.of(payment));
        when(customersRepository.findById(paymentsDTO.getCustomerNumber())).thenReturn(Optional.of(customer));
        when(paymentsRepository.save(any(Payments.class))).thenReturn(payment);
        when(modelMapper.map(payment, PaymentsDTO.class)).thenReturn(paymentsDTO);

        // Act
        PaymentsDTO result = paymentsService.updatePayment(checkNumber, paymentsDTO);

        // Assert
        assertNotNull(result);
        verify(paymentsRepository, times(1)).save(any(Payments.class));
    }
}