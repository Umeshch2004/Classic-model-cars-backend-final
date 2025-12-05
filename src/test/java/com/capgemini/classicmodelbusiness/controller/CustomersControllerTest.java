package com.capgemini.classicmodelbusiness.controller;

import com.capgemini.classicmodelbusiness.dto.CustomersDTO;
import com.capgemini.classicmodelbusiness.entity.Customers;
import com.capgemini.classicmodelbusiness.entity.Employee;
import com.capgemini.classicmodelbusiness.exception.InvalidParameterException;
import com.capgemini.classicmodelbusiness.exception.ResourceNotFoundException;
import com.capgemini.classicmodelbusiness.service.ICustomersService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Customers Controller Tests")
@ActiveProfiles("test")
class CustomersControllerTest {

    @Mock(strictness = Mock.Strictness.LENIENT)
    private ICustomersService customersService;

    @InjectMocks
    private CustomersController customersController;

    private CustomersDTO testCustomerDTO;
    private Customers testCustomer;
    private Employee testEmployee;

    @BeforeEach
    void setUp() {
        // Initialize test data
        testEmployee = new Employee();
        testEmployee.setEmployeeNumber(1001);
        testEmployee.setFirstName("John");
        testEmployee.setLastName("Doe");

        testCustomerDTO = new CustomersDTO();
        testCustomerDTO.setCustomerNumber(103);
        testCustomerDTO.setCustomerName("Atelier graphique");
        testCustomerDTO.setContactFirstName("Frédéric");
        testCustomerDTO.setContactLastName("Cavaglieri");
        testCustomerDTO.setPhone("40.32.2555");
        testCustomerDTO.setAddressLine1("54, rue Royale");
        testCustomerDTO.setCity("Nantes");
        testCustomerDTO.setState("NW");
        testCustomerDTO.setCountry("France");
        testCustomerDTO.setPostalCode("44000");
        testCustomerDTO.setCreditLimit(BigDecimal.valueOf(21000));
        testCustomerDTO.setSalesRepEmployeeNumber(1001);

        testCustomer = new Customers();
        testCustomer.setCustomerNumber(103);
        testCustomer.setCustomerName("Atelier graphique");
        testCustomer.setContactFirstName("Frédéric");
        testCustomer.setContactLastName("Cavaglieri");
        testCustomer.setPhone("40.32.2555");
        testCustomer.setAddressLine1("54, rue Royale");
        testCustomer.setCity("Nantes");
        testCustomer.setState("NW");
        testCustomer.setCountry("France");
        testCustomer.setPostalCode("44000");
        testCustomer.setCreditLimit(BigDecimal.valueOf(21000));
        testCustomer.setSalesRepEmployee(testEmployee);
    }

    // ============================================================
    // GET ALL CUSTOMERS TESTS
    // ============================================================

    @Test
    @DisplayName("Should retrieve all customers successfully")
    void testGetAllCustomers_Success() {
        // Arrange
        List<CustomersDTO> customerList = Collections.singletonList(testCustomerDTO);
        when(customersService.getAllCustomers()).thenReturn(customerList);

        // Act
        ResponseEntity<List<CustomersDTO>> response = customersController.getAllCustomers();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("Atelier graphique", response.getBody().get(0).getCustomerName());
        verify(customersService, times(1)).getAllCustomers();
    }

    @Test
    @DisplayName("Should return empty list when no customers exist")
    void testGetAllCustomers_EmptyList() {
        // Arrange
        when(customersService.getAllCustomers()).thenReturn(new ArrayList<>());

        // Act
        ResponseEntity<List<CustomersDTO>> response = customersController.getAllCustomers();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
        verify(customersService, times(1)).getAllCustomers();
    }

    // ============================================================
    // GET CUSTOMER BY NUMBER TESTS
    // ============================================================

    @Test
    @DisplayName("Should retrieve customer by number successfully")
    void testGetCustomerByNumber_Success() {
        // Arrange
        when(customersService.getCustomerById(103)).thenReturn(testCustomerDTO);

        // Act
        ResponseEntity<CustomersDTO> response = customersController.getCustomerByNumber(103);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(103, response.getBody().getCustomerNumber());
        assertEquals("Atelier graphique", response.getBody().getCustomerName());
        verify(customersService, times(1)).getCustomerById(103);
    }

    @Test
    @DisplayName("Should throw exception when customer number is invalid")
    void testGetCustomerByNumber_InvalidNumber() {
        // Act & Assert
        assertThrows(InvalidParameterException.class, () -> {
            customersController.getCustomerByNumber(-1);
        });
        verify(customersService, never()).getCustomerById(anyInt());
    }

    @Test
    @DisplayName("Should throw exception when customer not found")
    void testGetCustomerByNumber_NotFound() {
        // Arrange
        when(customersService.getCustomerById(999)).thenReturn(null);

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            customersController.getCustomerByNumber(999);
        });
        verify(customersService, times(1)).getCustomerById(999);
    }

    // ============================================================
    // GET CUSTOMERS BY OFFICE TESTS
    // ============================================================

    @Test
    @DisplayName("Should retrieve customers by office code successfully")
    void testGetCustomersByOffice_Success() {
        // Arrange
        List<CustomersDTO> customerList = Arrays.asList(testCustomerDTO);
        when(customersService.getCustomersByOfficeCode("1")).thenReturn(customerList);

        // Act
        ResponseEntity<List<CustomersDTO>> response = customersController.getCustomersByOffice("1");

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        verify(customersService, times(1)).getCustomersByOfficeCode("1");
    }

    @Test
    @DisplayName("Should throw exception when office code is empty")
    void testGetCustomersByOffice_EmptyOfficeCode() {
        // Act & Assert
        assertThrows(InvalidParameterException.class, () -> {
            customersController.getCustomersByOffice("");
        });
        verify(customersService, never()).getCustomersByOfficeCode(anyString());
    }

    @Test
    @DisplayName("Should throw exception when no customers found for office")
    void testGetCustomersByOffice_NotFound() {
        // Arrange
        when(customersService.getCustomersByOfficeCode("1")).thenReturn(new ArrayList<>());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            customersController.getCustomersByOffice("1");
        });
        verify(customersService, times(1)).getCustomersByOfficeCode("1");
    }

    // ============================================================
    // GET CUSTOMERS BY CREDIT LIMIT GREATER THAN TESTS
    // ============================================================

    @Test
    @DisplayName("Should retrieve customers with credit limit greater than specified amount")
    void testGetCustomersGreaterThanCreditLimit_Success() {
        // Arrange
        List<CustomersDTO> customerList = Arrays.asList(testCustomerDTO);
        when(customersService.getCustomersByCreditLimitGreaterThan(BigDecimal.valueOf(50000.0)))
                .thenReturn(customerList);

        // Act
        ResponseEntity<List<CustomersDTO>> response =
                customersController.getCustomersGreaterThanCreditLimit(50000);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        verify(customersService, times(1)).getCustomersByCreditLimitGreaterThan(BigDecimal.valueOf(50000.0));
    }

    @Test
    @DisplayName("Should throw exception when credit limit is negative")
    void testGetCustomersGreaterThanCreditLimit_NegativeLimit() {
        // Act & Assert
        assertThrows(InvalidParameterException.class, () -> {
            customersController.getCustomersGreaterThanCreditLimit(-1000);
        });
        verify(customersService, never()).getCustomersByCreditLimitGreaterThan(any(BigDecimal.class));
    }

    @Test
    @DisplayName("Should throw exception when no customers found with greater credit limit")
    void testGetCustomersGreaterThanCreditLimit_NotFound() {
        // Arrange
        when(customersService.getCustomersByCreditLimitGreaterThan(BigDecimal.valueOf(100000.0)))
                .thenReturn(new ArrayList<>());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            customersController.getCustomersGreaterThanCreditLimit(100000);
        });
        verify(customersService, times(1)).getCustomersByCreditLimitGreaterThan(BigDecimal.valueOf(100000.0));
    }

    // ============================================================
    // GET CUSTOMERS BY CREDIT LIMIT LESS THAN TESTS
    // ============================================================

    @Test
    @DisplayName("Should retrieve customers with credit limit less than specified amount")
    void testGetCustomersByCreditLimitLessThan_Success() {
        // Arrange
        List<CustomersDTO> customerList = Arrays.asList(testCustomerDTO);
        when(customersService.getCustomersByCreditLimitLessThan(BigDecimal.valueOf(50000)))
                .thenReturn(customerList);

        // Act
        ResponseEntity<List<CustomersDTO>> response =
                customersController.getCustomersByCreditLimitLessThan(BigDecimal.valueOf(50000));

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        verify(customersService, times(1)).getCustomersByCreditLimitLessThan(BigDecimal.valueOf(50000));
    }

    @Test
    @DisplayName("Should throw exception when credit limit is null")
    void testGetCustomersByCreditLimitLessThan_NullLimit() {
        // Act & Assert
        assertThrows(InvalidParameterException.class, () -> {
            customersController.getCustomersByCreditLimitLessThan(null);
        });
        verify(customersService, never()).getCustomersByCreditLimitLessThan(any(BigDecimal.class));
    }

    @Test
    @DisplayName("Should throw exception when no customers found with less credit limit")
    void testGetCustomersByCreditLimitLessThan_NotFound() {
        // Arrange
        when(customersService.getCustomersByCreditLimitLessThan(BigDecimal.valueOf(100)))
                .thenReturn(new ArrayList<>());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            customersController.getCustomersByCreditLimitLessThan(BigDecimal.valueOf(100));
        });
        verify(customersService, times(1)).getCustomersByCreditLimitLessThan(BigDecimal.valueOf(100));
    }

    // ============================================================
    // GET CUSTOMERS BY CUSTOMER NAME TESTS
    // ============================================================

    @Test
    @DisplayName("Should retrieve customer by name successfully")
    void testGetCustomerByName_Success() {
        // Arrange
        when(customersService.getCustomerByName("Atelier graphique"))
                .thenReturn(testCustomerDTO);

        // Act
        ResponseEntity<?> response = customersController.getCustomerByName("Atelier graphique");

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof CustomersDTO);
        verify(customersService, times(1)).getCustomerByName("Atelier graphique");
    }

    @Test
    @DisplayName("Should return bad request when customer name validation fails")
    void testGetCustomerByName_ValidationFailed() {
        // Arrange
        when(customersService.getCustomerByName("NonExistent"))
                .thenThrow(new IllegalArgumentException("Validation failed"));

        // Act
        ResponseEntity<?> response = customersController.getCustomerByName("NonExistent");

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody() instanceof Map);
        verify(customersService, times(1)).getCustomerByName("NonExistent");
    }

    // ============================================================
    // GET CUSTOMERS BY PHONE TESTS
    // ============================================================

    @Test
    @DisplayName("Should retrieve customers by phone successfully")
    void testGetCustomersByPhone_Success() {
        // Arrange
        List<CustomersDTO> customerList = Arrays.asList(testCustomerDTO);
        when(customersService.getCustomersByPhone("40.32.2555")).thenReturn(customerList);

        // Act
        ResponseEntity<List<CustomersDTO>> response = customersController.getCustomersByPhone("40.32.2555");

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        verify(customersService, times(1)).getCustomersByPhone("40.32.2555");
    }

    @Test
    @DisplayName("Should throw exception when phone number is empty")
    void testGetCustomersByPhone_EmptyPhone() {
        // Act & Assert
        assertThrows(InvalidParameterException.class, () -> {
            customersController.getCustomersByPhone("");
        });
        verify(customersService, never()).getCustomersByPhone(anyString());
    }

    @Test
    @DisplayName("Should throw exception when no customers found with phone")
    void testGetCustomersByPhone_NotFound() {
        // Arrange
        when(customersService.getCustomersByPhone("99999999")).thenReturn(new ArrayList<>());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            customersController.getCustomersByPhone("99999999");
        });
        verify(customersService, times(1)).getCustomersByPhone("99999999");
    }

    // ============================================================
    // GET CUSTOMERS BY CONTACT FIRST NAME TESTS
    // ============================================================

    @Test
    @DisplayName("Should retrieve customers by contact first name successfully")
    void testGetCustomersByContactFirstName_Success() {
        // Arrange
        List<CustomersDTO> customerList = Arrays.asList(testCustomerDTO);
        when(customersService.getCustomersByContactFirstName("Frédéric")).thenReturn(customerList);

        // Act
        ResponseEntity<List<CustomersDTO>> response =
                customersController.getCustomersByContactFirstName("Frédéric");

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        verify(customersService, times(1)).getCustomersByContactFirstName("Frédéric");
    }

    @Test
    @DisplayName("Should throw exception when first name is empty")
    void testGetCustomersByContactFirstName_EmptyName() {
        // Act & Assert
        assertThrows(InvalidParameterException.class, () -> {
            customersController.getCustomersByContactFirstName("");
        });
        verify(customersService, never()).getCustomersByContactFirstName(anyString());
    }

    @Test
    @DisplayName("Should throw exception when no customers found with first name")
    void testGetCustomersByContactFirstName_NotFound() {
        // Arrange
        when(customersService.getCustomersByContactFirstName("Unknown")).thenReturn(new ArrayList<>());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            customersController.getCustomersByContactFirstName("Unknown");
        });
        verify(customersService, times(1)).getCustomersByContactFirstName("Unknown");
    }

    // ============================================================
    // GET CUSTOMERS BY CONTACT LAST NAME TESTS
    // ============================================================

    @Test
    @DisplayName("Should retrieve customers by contact last name successfully")
    void testGetCustomersByContactLastName_Success() {
        // Arrange
        List<CustomersDTO> customerList = Arrays.asList(testCustomerDTO);
        when(customersService.getCustomersByContactLastName("Cavaglieri")).thenReturn(customerList);

        // Act
        ResponseEntity<List<CustomersDTO>> response =
                customersController.getCustomersByContactLastName("Cavaglieri");

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        verify(customersService, times(1)).getCustomersByContactLastName("Cavaglieri");
    }

    @Test
    @DisplayName("Should throw exception when last name is empty")
    void testGetCustomersByContactLastName_EmptyName() {
        // Act & Assert
        assertThrows(InvalidParameterException.class, () -> {
            customersController.getCustomersByContactLastName("");
        });
        verify(customersService, never()).getCustomersByContactLastName(anyString());
    }

    // ============================================================
    // GET CUSTOMERS BY CITY TESTS
    // ============================================================

    @Test
    @DisplayName("Should retrieve customers by city successfully")
    void testGetCustomersByCity_Success() {
        // Arrange
        List<CustomersDTO> customerList = Arrays.asList(testCustomerDTO);
        when(customersService.getCustomersByCity("Nantes")).thenReturn(customerList);

        // Act
        ResponseEntity<List<CustomersDTO>> response = customersController.getCustomersByCity("Nantes");

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        assertEquals("Nantes", response.getBody().get(0).getCity());
        verify(customersService, times(1)).getCustomersByCity("Nantes");
    }

    @Test
    @DisplayName("Should throw exception when city is empty")
    void testGetCustomersByCity_EmptyCity() {
        // Act & Assert
        assertThrows(InvalidParameterException.class, () -> {
            customersController.getCustomersByCity("");
        });
        verify(customersService, never()).getCustomersByCity(anyString());
    }

    @Test
    @DisplayName("Should throw exception when no customers found in city")
    void testGetCustomersByCity_NotFound() {
        // Arrange
        when(customersService.getCustomersByCity("UnknownCity")).thenReturn(new ArrayList<>());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            customersController.getCustomersByCity("UnknownCity");
        });
        verify(customersService, times(1)).getCustomersByCity("UnknownCity");
    }

    // ============================================================
    // GET CUSTOMERS BY COUNTRY TESTS
    // ============================================================

    @Test
    @DisplayName("Should retrieve customers by country successfully")
    void testGetCustomersByCountry_Success() {
        // Arrange
        List<CustomersDTO> customerList = Arrays.asList(testCustomerDTO);
        when(customersService.getCustomersByCountry("France")).thenReturn(customerList);

        // Act
        ResponseEntity<List<CustomersDTO>> response = customersController.getCustomersByCountry("France");

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        assertEquals("France", response.getBody().get(0).getCountry());
        verify(customersService, times(1)).getCustomersByCountry("France");
    }

    @Test
    @DisplayName("Should throw exception when country is empty")
    void testGetCustomersByCountry_EmptyCountry() {
        // Act & Assert
        assertThrows(InvalidParameterException.class, () -> {
            customersController.getCustomersByCountry("");
        });
        verify(customersService, never()).getCustomersByCountry(anyString());
    }

    // ============================================================
    // GET CUSTOMERS BY POSTAL CODE TESTS
    // ============================================================

    @Test
    @DisplayName("Should retrieve customers by postal code successfully")
    void testGetCustomersByPostalCode_Success() {
        // Arrange
        List<CustomersDTO> customerList = Arrays.asList(testCustomerDTO);
        when(customersService.getCustomersByPostalCode("44000")).thenReturn(customerList);

        // Act
        ResponseEntity<List<CustomersDTO>> response = customersController.getCustomersByPostalCode("44000");

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        verify(customersService, times(1)).getCustomersByPostalCode("44000");
    }

    @Test
    @DisplayName("Should throw exception when postal code is empty")
    void testGetCustomersByPostalCode_EmptyPostalCode() {
        // Act & Assert
        assertThrows(InvalidParameterException.class, () -> {
            customersController.getCustomersByPostalCode("");
        });
        verify(customersService, never()).getCustomersByPostalCode(anyString());
    }

    // ============================================================
    // GET CUSTOMERS BY CREDIT RANGE TESTS
    // ============================================================

    @Test
    @DisplayName("Should retrieve customers by credit range successfully")
    void testGetCustomersByCreditRange_Success() {
        // Arrange
        List<CustomersDTO> customerList = Arrays.asList(testCustomerDTO);
        when(customersService.getCustomersByCreditRange(BigDecimal.valueOf(10000), BigDecimal.valueOf(50000)))
                .thenReturn(customerList);

        // Act
        ResponseEntity<List<CustomersDTO>> response =
                customersController.getCustomersByCreditRange(BigDecimal.valueOf(10000), BigDecimal.valueOf(50000));

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        verify(customersService, times(1))
                .getCustomersByCreditRange(BigDecimal.valueOf(10000), BigDecimal.valueOf(50000));
    }

    @Test
    @DisplayName("Should throw exception when min credit is null")
    void testGetCustomersByCreditRange_NullMinCredit() {
        // Act & Assert
        assertThrows(InvalidParameterException.class, () -> {
            customersController.getCustomersByCreditRange(null, BigDecimal.valueOf(50000));
        });
        verify(customersService, never()).getCustomersByCreditRange(any(), any());
    }

    @Test
    @DisplayName("Should throw exception when max credit is null")
    void testGetCustomersByCreditRange_NullMaxCredit() {
        // Act & Assert
        assertThrows(InvalidParameterException.class, () -> {
            customersController.getCustomersByCreditRange(BigDecimal.valueOf(10000), null);
        });
        verify(customersService, never()).getCustomersByCreditRange(any(), any());
    }

    @Test
    @DisplayName("Should throw exception when min credit is greater than max credit")
    void testGetCustomersByCreditRange_MinGreaterThanMax() {
        // Act & Assert
        assertThrows(InvalidParameterException.class, () -> {
            customersController.getCustomersByCreditRange(BigDecimal.valueOf(50000), BigDecimal.valueOf(10000));
        });
        verify(customersService, never()).getCustomersByCreditRange(any(), any());
    }

    // ============================================================
    // GET CUSTOMERS BY SALES REP TESTS
    // ============================================================

    @Test
    @DisplayName("Should retrieve customers by sales representative successfully")
    void testGetCustomersBySalesRep_Success() {
        // Arrange
        List<CustomersDTO> customerList = Arrays.asList(testCustomerDTO);
        when(customersService.getCustomersBySalesRepEmployeeNumber(1001)).thenReturn(customerList);

        // Act
        ResponseEntity<List<CustomersDTO>> response = customersController.getCustomersBySalesRep(1001);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        verify(customersService, times(1)).getCustomersBySalesRepEmployeeNumber(1001);
    }

    @Test
    @DisplayName("Should throw exception when employee number is invalid")
    void testGetCustomersBySalesRep_InvalidEmployeeNumber() {
        // Act & Assert
        assertThrows(InvalidParameterException.class, () -> {
            customersController.getCustomersBySalesRep(-1);
        });
        verify(customersService, never()).getCustomersBySalesRepEmployeeNumber(anyInt());
    }

    @Test
    @DisplayName("Should throw exception when no customers found for sales rep")
    void testGetCustomersBySalesRep_NotFound() {
        // Arrange
        when(customersService.getCustomersBySalesRepEmployeeNumber(9999)).thenReturn(new ArrayList<>());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            customersController.getCustomersBySalesRep(9999);
        });
        verify(customersService, times(1)).getCustomersBySalesRepEmployeeNumber(9999);
    }

    // ============================================================
    // GET CUSTOMERS BY FIRST NAME TESTS
    // ============================================================

    @Test
    @DisplayName("Should retrieve customers by first name successfully")
    void testGetCustomersByFirstName_Success() {
        // Arrange
        List<CustomersDTO> customerList = Arrays.asList(testCustomerDTO);
        when(customersService.getCustomersByContactFirstName("Frédéric")).thenReturn(customerList);

        // Act
        ResponseEntity<List<CustomersDTO>> response = customersController.getCustomersByFirstName("Frédéric");

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        verify(customersService, times(1)).getCustomersByContactFirstName("Frédéric");
    }

    @Test
    @DisplayName("Should throw exception when first name is empty")
    void testGetCustomersByFirstName_EmptyName() {
        // Act & Assert
        assertThrows(InvalidParameterException.class, () -> {
            customersController.getCustomersByFirstName("");
        });
        verify(customersService, never()).getCustomersByContactFirstName(anyString());
    }

    // ============================================================
    // ADD CUSTOMER TESTS
    // ============================================================

    @Test
    @DisplayName("Should add customer successfully")
    void testAddCustomer_Success() {
        // Arrange
        CustomersDTO newCustomer = new CustomersDTO();
        newCustomer.setCustomerName("New Customer");
        newCustomer.setContactFirstName("Test");
        newCustomer.setContactLastName("User");

        Customers savedCustomer = new Customers();
        savedCustomer.setCustomerNumber(104);
        savedCustomer.setCustomerName("New Customer");

        when(customersService.addCustomer(any(Customers.class))).thenReturn(savedCustomer);

        // Act
        ResponseEntity<CustomersDTO> response = customersController.addCustomer(newCustomer);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(104, response.getBody().getCustomerNumber());
        verify(customersService, times(1)).addCustomer(any(Customers.class));
    }

    // ============================================================
    // UPDATE CUSTOMER TESTS
    // ============================================================

    @Test
    @DisplayName("Should update customer successfully")
    void testUpdateCustomer_Success() {
        // Arrange
        CustomersDTO updateCustomer = new CustomersDTO();
        updateCustomer.setCustomerName("Updated Name");

        CustomersDTO updatedDTO = testCustomerDTO;
        updatedDTO.setCustomerName("Updated Name");

        when(customersService.updateCustomer(103, updateCustomer)).thenReturn(updatedDTO);

        // Act
        ResponseEntity<Object> response = customersController.updateCustomer(103, updateCustomer);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof Map);
        Map<String, Object> responseMap = (Map<String, Object>) response.getBody();
        assertEquals("Customer details updated successfully", responseMap.get("message"));
        verify(customersService, times(1)).updateCustomer(103, updateCustomer);
    }

    @Test
    @DisplayName("Should return bad request when update fails")
    void testUpdateCustomer_BadRequest() {
        // Arrange
        when(customersService.updateCustomer(103, testCustomerDTO))
                .thenThrow(new RuntimeException("Update failed"));

        // Act
        ResponseEntity<Object> response = customersController.updateCustomer(103, testCustomerDTO);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody() instanceof Map);
        verify(customersService, times(1)).updateCustomer(103, testCustomerDTO);
    }

    // ============================================================
    // UPDATE CUSTOMER CONTACT FIRST NAME TESTS
    // ============================================================

    @Test
    @DisplayName("Should update customer contact first name successfully")
    void testUpdateContactFirstName_Success() {
        // Arrange
        CustomersDTO updatedCustomer = testCustomerDTO;
        updatedCustomer.setContactFirstName("Jean");

        when(customersService.updateContactFirstName(103, "Jean")).thenReturn(updatedCustomer);

        // Act
        ResponseEntity<Map<String, Object>> response =
                customersController.updateContactFirstName(103, "Jean");

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Customer contact first name updated successfully", response.getBody().get("message"));
        verify(customersService, times(1)).updateContactFirstName(103, "Jean");
    }

    @Test
    @DisplayName("Should throw exception when customer number is invalid")
    void testUpdateContactFirstName_InvalidCustomerNumber() {
        // Act & Assert
        assertThrows(InvalidParameterException.class, () -> {
            customersController.updateContactFirstName(-1, "Jean");
        });
        verify(customersService, never()).updateContactFirstName(anyInt(), anyString());
    }

    @Test
    @DisplayName("Should throw exception when first name is empty")
    void testUpdateContactFirstName_EmptyFirstName() {
        // Act & Assert
        assertThrows(InvalidParameterException.class, () -> {
            customersController.updateContactFirstName(103, "");
        });
        verify(customersService, never()).updateContactFirstName(anyInt(), anyString());
    }

    @Test
    @DisplayName("Should throw exception when customer not found for update")
    void testUpdateContactFirstName_CustomerNotFound() {
        // Arrange
        when(customersService.updateContactFirstName(999, "Jean"))
                .thenThrow(new ResourceNotFoundException("Customer not found"));

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            customersController.updateContactFirstName(999, "Jean");
        });
        verify(customersService, times(1)).updateContactFirstName(999, "Jean");
    }

    // ============================================================
    // UPDATE CUSTOMER CONTACT LAST NAME TESTS
    // ============================================================

    @Test
    @DisplayName("Should update customer contact last name successfully")
    void testUpdateCustomerContactLastName_Success() {
        // Arrange
        when(customersService.updateCustomerContactLastName(103, "Dupont")).thenReturn(true);

        // Act
        ResponseEntity<Void> response = customersController.updateCustomerContactLastName(103, "Dupont");

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(customersService, times(1)).updateCustomerContactLastName(103, "Dupont");
    }

    @Test
    @DisplayName("Should return not found when customer not found for last name update")
    void testUpdateCustomerContactLastName_NotFound() {
        // Arrange
        when(customersService.updateCustomerContactLastName(999, "Dupont")).thenReturn(false);

        // Act
        ResponseEntity<Void> response = customersController.updateCustomerContactLastName(999, "Dupont");

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(customersService, times(1)).updateCustomerContactLastName(999, "Dupont");
    }

    // ============================================================
    // UPDATE CUSTOMER ADDRESS TESTS
    // ============================================================

    @Test
    @DisplayName("Should update customer address successfully")
    void testUpdateCustomerAddress_Success() {
        // Arrange
        Map<String, String> addressData = new HashMap<>();
        addressData.put("addressLine1", "New Address 1");
        addressData.put("city", "Paris");
        addressData.put("country", "France");

        CustomersDTO updatedCustomer = testCustomerDTO;
        updatedCustomer.setAddressLine1("New Address 1");
        updatedCustomer.setCity("Paris");

        when(customersService.getCustomerById(103)).thenReturn(testCustomerDTO);
        when(customersService.updateCustomer(eq(103), any(CustomersDTO.class))).thenReturn(updatedCustomer);

        // Act
        ResponseEntity<Map<String, Object>> response =
                customersController.updateCustomerAddress(103, addressData);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Customer address updated successfully", response.getBody().get("message"));
        verify(customersService, times(1)).getCustomerById(103);
        verify(customersService, times(1)).updateCustomer(eq(103), any(CustomersDTO.class));
    }

    @Test
    @DisplayName("Should throw exception when customer number is invalid for address update")
    void testUpdateCustomerAddress_InvalidCustomerNumber() {
        // Arrange
        Map<String, String> addressData = new HashMap<>();
        addressData.put("addressLine1", "New Address");

        // Act & Assert
        assertThrows(InvalidParameterException.class, () -> {
            customersController.updateCustomerAddress(-1, addressData);
        });
        verify(customersService, never()).getCustomerById(anyInt());
    }

    @Test
    @DisplayName("Should throw exception when address data is null")
    void testUpdateCustomerAddress_NullAddressData() {
        // Act & Assert
        assertThrows(InvalidParameterException.class, () -> {
            customersController.updateCustomerAddress(103, null);
        });
        verify(customersService, never()).getCustomerById(anyInt());
    }

    @Test
    @DisplayName("Should throw exception when address line 1 is missing")
    void testUpdateCustomerAddress_MissingAddressLine1() {
        // Arrange
        Map<String, String> addressData = new HashMap<>();
        addressData.put("city", "Paris");

        // Act & Assert
        assertThrows(InvalidParameterException.class, () -> {
            customersController.updateCustomerAddress(103, addressData);
        });
        verify(customersService, never()).getCustomerById(anyInt());
    }

    @Test
    @DisplayName("Should throw exception when customer not found for address update")
    void testUpdateCustomerAddress_CustomerNotFound() {
        // Arrange
        Map<String, String> addressData = new HashMap<>();
        addressData.put("addressLine1", "New Address");

        when(customersService.getCustomerById(999)).thenReturn(null);

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            customersController.updateCustomerAddress(999, addressData);
        });
        verify(customersService, times(1)).getCustomerById(999);
    }

    // ============================================================
    // GET CUSTOMERS BY CREDIT LIMIT TESTS
    // ============================================================

    @Test
    @DisplayName("Should retrieve customers by exact credit limit successfully")
    void testGetCustomersByCreditLimit_Success() {
        // Arrange
        List<CustomersDTO> customerList = Arrays.asList(testCustomerDTO);
        when(customersService.getCustomersByCreditLimit(BigDecimal.valueOf(21000)))
                .thenReturn(customerList);

        // Act
        ResponseEntity<?> response = customersController.getCustomersByCreditLimit(BigDecimal.valueOf(21000));

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(customersService, times(1)).getCustomersByCreditLimit(BigDecimal.valueOf(21000));
    }

    @Test
    @DisplayName("Should return bad request when credit limit validation fails")
    void testGetCustomersByCreditLimit_ValidationFailed() {
        // Arrange
        when(customersService.getCustomersByCreditLimit(any(BigDecimal.class)))
                .thenThrow(new IllegalArgumentException("Validation Failed"));

        // Act
        ResponseEntity<?> response = customersController.getCustomersByCreditLimit(BigDecimal.valueOf(21000));

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(customersService, times(1)).getCustomersByCreditLimit(BigDecimal.valueOf(21000));
    }
}

