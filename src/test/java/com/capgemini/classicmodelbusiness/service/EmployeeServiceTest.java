package com.capgemini.classicmodelbusiness.service;

import com.capgemini.classicmodelbusiness.dto.EmployeeDTO;
import com.capgemini.classicmodelbusiness.entity.Employee;
import com.capgemini.classicmodelbusiness.entity.Office;
import com.capgemini.classicmodelbusiness.repository.IEmployeeRepository;
import com.capgemini.classicmodelbusiness.repository.IOfficeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private IEmployeeRepository employeeRepository;

    @Mock
    private IOfficeRepository officeRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee employee;
    private EmployeeDTO employeeDTO;
    private Office office;

    @BeforeEach
    void setUp() {
        office = new Office();
        office.setOfficeCode("NYC");
        office.setCity("New York");
        office.setCountry("USA");

        employee = new Employee();
        employee.setEmployeeNumber(1);
        employee.setLastName("Doe");
        employee.setFirstName("John");
        employee.setExtension("1234");
        employee.setEmail("john.doe@example.com");
        employee.setOffice(office);
        employee.setJobTitle("Sales Manager");

        employeeDTO = new EmployeeDTO();
        employeeDTO.setEmployeeNumber(1);
        employeeDTO.setLastName("Doe");
        employeeDTO.setFirstName("John");
        employeeDTO.setExtension("1234");
        employeeDTO.setEmail("john.doe@example.com");
        employeeDTO.setJobTitle("Sales Manager");
        employeeDTO.setOfficeCode("NYC");
    }

    @Test
    void testGetAllEmployees() {
        // Arrange
        List<Employee> employees = Arrays.asList(employee);
        when(employeeRepository.findAll()).thenReturn(employees);

        // Act
        List<Employee> result = employeeService.getAllEmployees();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John", result.get(0).getFirstName());
        verify(employeeRepository, times(1)).findAll();
    }

    @Test
    void testGetEmployeeById() {
        // Arrange
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));

        // Act
        Optional<Employee> result = employeeService.getEmployeeById(1);

        // Assert
        assertTrue(result.isPresent());
        assertEquals("John", result.get().getFirstName());
        verify(employeeRepository, times(1)).findById(1);
    }

    @Test
    void testGetEmployeeByIdNotFound() {
        // Arrange
        when(employeeRepository.findById(anyInt())).thenReturn(Optional.empty());

        // Act
        Optional<Employee> result = employeeService.getEmployeeById(999);

        // Assert
        assertFalse(result.isPresent());
        verify(employeeRepository, times(1)).findById(999);
    }

    @Test
    void testSaveEmployee() {
        // Arrange
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);

        // Act
        Employee result = employeeService.saveEmployee(employee);

        // Assert
        assertNotNull(result);
        assertEquals("John", result.getFirstName());
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    void testDeleteEmployee() {
        // Arrange
        Integer employeeNumber = 1;

        // Act
        employeeService.deleteEmployee(employeeNumber);

        // Assert
        verify(employeeRepository, times(1)).deleteById(employeeNumber);
    }

    @Test
    void testGetEmployeesByJobTitle() {
        // Arrange
        List<Employee> employees = Arrays.asList(employee);
        when(employeeRepository.findByJobTitle("Sales Manager")).thenReturn(employees);

        // Act
        List<Employee> result = employeeService.getEmployeesByJobTitle("Sales Manager");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Sales Manager", result.get(0).getJobTitle());
        verify(employeeRepository, times(1)).findByJobTitle("Sales Manager");
    }

    @Test
    void testGetEmployeesByOfficeCode() {
        // Arrange
        when(employeeRepository.findByOffice_OfficeCode("NYC")).thenReturn(Arrays.asList(employee));

        // Act
        List<EmployeeDTO> result = employeeService.getEmployeesByOfficeCode("NYC");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(employeeRepository, times(1)).findByOffice_OfficeCode("NYC");
    }

    @Test
    void testGetEmployeesByCity() {
        // Arrange
        when(employeeRepository.findByOfficeCity("New York")).thenReturn(Arrays.asList(employee));

        // Act
        List<EmployeeDTO> result = employeeService.getEmployeesByCity("New York");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(employeeRepository, times(1)).findByOfficeCity("New York");
    }

    @Test
    void testCreateEmployee() {
        // Arrange
        when(modelMapper.map(employeeDTO, Employee.class)).thenReturn(employee);
        when(officeRepository.findById("NYC")).thenReturn(Optional.of(office));
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);
        when(modelMapper.map(employee, EmployeeDTO.class)).thenReturn(employeeDTO);

        // Act
        EmployeeDTO result = employeeService.createEmployee(employeeDTO);

        // Assert
        assertNotNull(result);
        assertEquals("John", result.getFirstName());
        verify(employeeRepository, times(1)).save(any(Employee.class));
        verify(officeRepository, times(1)).findById("NYC");
    }

    @Test
    void testUpdateEmployee() {
        // Arrange
        employeeDTO.setFirstName("Jane");
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);

        // Act
        EmployeeDTO result = employeeService.updateEmployee(1, employeeDTO);

        // Assert
        assertNotNull(result);
        verify(employeeRepository, times(1)).findById(1);
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    void testUpdateRole() {
        // Arrange
        employee.setJobTitle("Senior Sales Manager");
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);
        when(modelMapper.map(employee, EmployeeDTO.class)).thenReturn(employeeDTO);

        // Act
        EmployeeDTO result = employeeService.updateRole(1, "Senior Sales Manager");

        // Assert
        assertNotNull(result);
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }
}