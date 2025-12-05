package com.capgemini.classicmodelbusiness.controller;

import com.capgemini.classicmodelbusiness.dto.EmployeeDTO;
import com.capgemini.classicmodelbusiness.entity.Employee;
import com.capgemini.classicmodelbusiness.entity.Office;
import com.capgemini.classicmodelbusiness.exception.InvalidParameterException;
import com.capgemini.classicmodelbusiness.exception.SuccessResponse;
import com.capgemini.classicmodelbusiness.service.IEmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Employee Controller Tests")
class EmployeeControllerTest {

    @Mock(strictness = Mock.Strictness.LENIENT)
    private IEmployeeService employeeService;

    @InjectMocks
    private EmployeeController employeeController;

    private EmployeeDTO testEmployeeDTO;
    private Employee testEmployee;

    @BeforeEach
    void setUp() {
        testEmployeeDTO = new EmployeeDTO();
        testEmployeeDTO.setEmployeeNumber(1001);
        testEmployeeDTO.setFirstName("John");
        testEmployeeDTO.setLastName("Doe");
        testEmployeeDTO.setEmail("john.doe@company.com");
        testEmployeeDTO.setJobTitle("Sales Manager");
        testEmployeeDTO.setOfficeCode("1");
        testEmployeeDTO.setReportsTo(1002);

        // Create test Office to prevent NullPointerException
        Office office = new Office();
        office.setOfficeCode("1");
        office.setCity("New York");

        testEmployee = new Employee();
        testEmployee.setEmployeeNumber(1001);
        testEmployee.setFirstName("John");
        testEmployee.setLastName("Doe");
        testEmployee.setEmail("john.doe@company.com");
        testEmployee.setJobTitle("Sales Manager");
        testEmployee.setOffice(office);
    }

    @Test
    @DisplayName("Should retrieve all employees successfully")
    void testGetAllEmployees_Success() {
        List<Employee> employees = Collections.singletonList(testEmployee);
        when(employeeService.getAllEmployees()).thenReturn(employees);

        ResponseEntity<List<EmployeeDTO>> response = employeeController.getAllEmployees();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(employeeService, times(1)).getAllEmployees();
    }

    @Test
    @DisplayName("Should retrieve employee by number successfully")
    void testGetEmployeeByNumber_Success() {
        when(employeeService.getEmployeeById(1001)).thenReturn(Optional.of(testEmployee));

        ResponseEntity<EmployeeDTO> response = employeeController.getEmployeeByNumber(1001);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(employeeService, times(1)).getEmployeeById(1001);
    }

    @Test
    @DisplayName("Should throw exception for invalid employee number")
    void testGetEmployeeByNumber_InvalidNumber() {
        assertThrows(InvalidParameterException.class, () ->
            employeeController.getEmployeeByNumber(-1)
        );
        verify(employeeService, never()).getEmployeeById(anyInt());
    }

    @Test
    @DisplayName("Should throw exception when employee not found")
    void testGetEmployeeByNumber_NotFound() {
        when(employeeService.getEmployeeById(999)).thenReturn(Optional.empty());

        assertThrows(InvalidParameterException.class, () ->
            employeeController.getEmployeeByNumber(999)
        );
    }

    @Test
    @DisplayName("Should add employee successfully")
    void testAddEmployee_Success() {
        when(employeeService.createEmployee(any(EmployeeDTO.class))).thenReturn(testEmployeeDTO);

        ResponseEntity<EmployeeDTO> response = employeeController.addEmployee(testEmployeeDTO);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(employeeService, times(1)).createEmployee(any(EmployeeDTO.class));
    }

    @Test
    @DisplayName("Should throw exception when adding null employee")
    void testAddEmployee_NullEmployee() {
        assertThrows(InvalidParameterException.class, () ->
            employeeController.addEmployee(null)
        );
    }

    @Test
    @DisplayName("Should throw exception when first name is empty")
    void testAddEmployee_EmptyFirstName() {
        testEmployeeDTO.setFirstName("");
        assertThrows(InvalidParameterException.class, () ->
            employeeController.addEmployee(testEmployeeDTO)
        );
    }

    @Test
    @DisplayName("Should retrieve employees by office code")
    void testGetEmployeesByOffice_Success() {
        List<EmployeeDTO> employees = Collections.singletonList(testEmployeeDTO);
        when(employeeService.getEmployeesByOfficeCode("1")).thenReturn(employees);

        ResponseEntity<List<EmployeeDTO>> response = employeeController.getEmployeesByOffice("1");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(employeeService, times(1)).getEmployeesByOfficeCode("1");
    }

    @Test
    @DisplayName("Should throw exception for empty office code")
    void testGetEmployeesByOffice_EmptyCode() {
        assertThrows(InvalidParameterException.class, () ->
            employeeController.getEmployeesByOffice("")
        );
    }

    @Test
    @DisplayName("Should retrieve employees by city")
    void testGetEmployeesByCity_Success() {
        List<EmployeeDTO> employees = Collections.singletonList(testEmployeeDTO);
        when(employeeService.getEmployeesByCity("New York")).thenReturn(employees);

        ResponseEntity<List<EmployeeDTO>> response = employeeController.getEmployeesByCity("New York");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(employeeService, times(1)).getEmployeesByCity("New York");
    }

    @Test
    @DisplayName("Should throw exception for empty city")
    void testGetEmployeesByCity_EmptyCity() {
        assertThrows(InvalidParameterException.class, () ->
            employeeController.getEmployeesByCity("")
        );
    }

    @Test
    @DisplayName("Should delete employee successfully")
    void testDeleteEmployee_Success() {

        ResponseEntity<SuccessResponse> response = employeeController.deleteEmployee(1001);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(employeeService, times(1)).deleteEmployee(1001);
    }

    @Test
    @DisplayName("Should throw exception when deleting with invalid employee number")
    void testDeleteEmployee_InvalidNumber() {
        assertThrows(InvalidParameterException.class, () ->
            employeeController.deleteEmployee(-1)
        );
    }

    @Test
    @DisplayName("Should update employee successfully")
    void testUpdateEmployee_Success() {
        when(employeeService.updateEmployee(eq(1001), any(EmployeeDTO.class))).thenReturn(testEmployeeDTO);

        ResponseEntity<SuccessResponse> response = employeeController.updateEmployee(1001, testEmployeeDTO);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(employeeService, times(1)).updateEmployee(eq(1001), any(EmployeeDTO.class));
    }
}

