package com.capgemini.classicmodelbusiness.service;

import com.capgemini.classicmodelbusiness.dto.CustomersDTO;
import com.capgemini.classicmodelbusiness.entity.Customers;
import com.capgemini.classicmodelbusiness.exception.ResourceNotFoundException;
import com.capgemini.classicmodelbusiness.repository.ICustomersRepository;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomersServiceTest {

    @Mock
    private ICustomersRepository customersRepository;

    @Mock
    private IEmployeeService employeeService;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private CustomersServiceImpl customersService;

    private CustomersDTO customersDTO;
    private Customers customer;

    @BeforeEach
    void setUp() {
        customersDTO = CustomersDTO.builder()
                .customerNumber(1)
                .customerName("Test Customer")
                .contactFirstName("John")
                .contactLastName("Doe")
                .phone("555-1234")
                .addressLine1("123 Main St")
                .city("New York")
                .state("NY")
                .postalCode("10001")
                .country("USA")
                .creditLimit(new BigDecimal("50000.00"))
                .build();

        customer = new Customers();
        customer.setCustomerNumber(1);
        customer.setCustomerName("Test Customer");
        customer.setContactFirstName("John");
        customer.setContactLastName("Doe");
        customer.setPhone("555-1234");
        customer.setCity("New York");
        customer.setState("NY");
        customer.setPostalCode("10001");
        customer.setCountry("USA");
        customer.setCreditLimit(new BigDecimal("50000.00"));
    }

    @Test
    void testAddCustomer() {
        // Arrange
        when(modelMapper.map(customersDTO, Customers.class)).thenReturn(customer);
        when(customersRepository.save(any(Customers.class))).thenReturn(customer);
        when(modelMapper.map(customer, CustomersDTO.class)).thenReturn(customersDTO);

        // Act
        CustomersDTO result = customersService.addCustomer(customersDTO);

        // Assert
        assertNotNull(result);
        assertEquals(customersDTO.getCustomerNumber(), result.getCustomerNumber());
        assertEquals(customersDTO.getCustomerName(), result.getCustomerName());
        verify(customersRepository, times(1)).save(any(Customers.class));
    }

    @Test
    void testGetCustomerById() {
        // Arrange
        when(customersRepository.findById(1)).thenReturn(Optional.of(customer));
        when(modelMapper.map(customer, CustomersDTO.class)).thenReturn(customersDTO);

        // Act
        CustomersDTO result = customersService.getCustomerById(1);

        // Assert
        assertNotNull(result);
        assertEquals(customersDTO.getCustomerNumber(), result.getCustomerNumber());
        verify(customersRepository, times(1)).findById(1);
    }

    @Test
    void testGetCustomerByIdThrowsException() {
        // Arrange
        when(customersRepository.findById(anyInt())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            customersService.getCustomerById(999);
        });
        verify(customersRepository, times(1)).findById(999);
    }

    @Test
    void testGetAllCustomers() {
        // Arrange
        List<Customers> customersList = Arrays.asList(customer);
        when(customersRepository.findAll()).thenReturn(customersList);
        when(modelMapper.map(customer, CustomersDTO.class)).thenReturn(customersDTO);

        // Act
        List<CustomersDTO> result = customersService.getAllCustomers();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(customersDTO.getCustomerNumber(), result.get(0).getCustomerNumber());
        verify(customersRepository, times(1)).findAll();
    }

    @Test
    void testGetCustomersByCountry() {
        // Arrange
        List<Customers> customersList = Arrays.asList(customer);
        when(customersRepository.findByCountry("USA")).thenReturn(customersList);
        when(modelMapper.map(customer, CustomersDTO.class)).thenReturn(customersDTO);

        // Act
        List<CustomersDTO> result = customersService.getCustomersByCountry("USA");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("USA", result.get(0).getCountry());
        verify(customersRepository, times(1)).findByCountry("USA");
    }

    @Test
    void testDeleteCustomer() {
        // Arrange
        Integer customerNumber = 1;

        // Act
        customersService.deleteCustomer(customerNumber);

        // Assert
        verify(customersRepository, times(1)).deleteById(customerNumber);
    }

    @Test
    void testGetCustomersByCity() {
        // Arrange
        List<Customers> customersList = Arrays.asList(customer);
        when(customersRepository.findByCity("New York")).thenReturn(customersList);
        when(modelMapper.map(customer, CustomersDTO.class)).thenReturn(customersDTO);

        // Act
        List<CustomersDTO> result = customersService.getCustomersByCity("New York");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("New York", result.get(0).getCity());
    }

    @Test
    void testGetCustomersByCustomerName() {
        // Arrange
        List<Customers> customersList = Arrays.asList(customer);
        when(customersRepository.findByCustomerNameContainingIgnoreCase("Test")).thenReturn(customersList);
        when(modelMapper.map(customer, CustomersDTO.class)).thenReturn(customersDTO);

        // Act
        List<CustomersDTO> result = customersService.getCustomersByCustomerName("Test");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(customersRepository, times(1)).findByCustomerNameContainingIgnoreCase("Test");
    }

    @Test
    void testGetCustomersByCreditLimitGreaterThan() {
        // Arrange
        List<Customers> customersList = Arrays.asList(customer);
        BigDecimal creditLimit = new BigDecimal("40000.00");
        when(customersRepository.findByCreditLimitGreaterThan(creditLimit)).thenReturn(customersList);
        when(modelMapper.map(customer, CustomersDTO.class)).thenReturn(customersDTO);

        // Act
        List<CustomersDTO> result = customersService.getCustomersByCreditLimitGreaterThan(creditLimit);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getCreditLimit().compareTo(creditLimit) > 0);
    }

    @Test
    void testGetCustomersByCreditLimitLessThan() {
        // Arrange
        List<Customers> customersList = Arrays.asList(customer);
        BigDecimal creditLimit = new BigDecimal("60000.00");
        when(customersRepository.findByCreditLimitLessThan(creditLimit)).thenReturn(customersList);
        when(modelMapper.map(customer, CustomersDTO.class)).thenReturn(customersDTO);

        // Act
        List<CustomersDTO> result = customersService.getCustomersByCreditLimitLessThan(creditLimit);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getCreditLimit().compareTo(creditLimit) < 0);
    }
}