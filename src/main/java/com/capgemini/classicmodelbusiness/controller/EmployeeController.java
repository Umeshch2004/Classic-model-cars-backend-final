package com.capgemini.classicmodelbusiness.controller;

import com.capgemini.classicmodelbusiness.dto.EmployeeDTO;
import com.capgemini.classicmodelbusiness.entity.Employee;
import com.capgemini.classicmodelbusiness.exception.InvalidParameterException;
import com.capgemini.classicmodelbusiness.exception.SuccessResponse;
import com.capgemini.classicmodelbusiness.service.IEmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/employee")
public class EmployeeController {

    @Autowired
    private IEmployeeService employeeService;


    @GetMapping("/all")
    public ResponseEntity<List<EmployeeDTO>> getAllEmployees() {
        List<Employee> employees = employeeService.getAllEmployees();
        List<EmployeeDTO> employeeDTOs = employees.stream()
                .map(this::convertToDTO)
                .toList();
        return ResponseEntity.ok(employeeDTOs);
    }


    @GetMapping("/{employee_no}")
    public ResponseEntity<EmployeeDTO> getEmployeeByNumber(@PathVariable Integer employee_no) {
        if (employee_no == null || employee_no <= 0) {
            throw new InvalidParameterException("Employee number must be greater than 0");
        }
        Optional<Employee> employee = employeeService.getEmployeeById(employee_no);
        if (employee.isEmpty()) {
            throw new InvalidParameterException("Employee with number " + employee_no + " not found");
        }
        EmployeeDTO employeeDTO = convertToDTO(employee.get());
        return ResponseEntity.ok(employeeDTO);
    }


    @PostMapping("/add")
    public ResponseEntity<EmployeeDTO> addEmployee(@RequestBody EmployeeDTO employeeDTO) {
        if (employeeDTO == null) {
            throw new InvalidParameterException("Employee details cannot be null");
        }
        if (employeeDTO.getFirstName() == null || employeeDTO.getFirstName().trim().isEmpty()) {
            throw new InvalidParameterException("First name cannot be null or empty");
        }
        if (employeeDTO.getLastName() == null || employeeDTO.getLastName().trim().isEmpty()) {
            throw new InvalidParameterException("Last name cannot be null or empty");
        }
        if (employeeDTO.getEmail() == null || employeeDTO.getEmail().trim().isEmpty()) {
            throw new InvalidParameterException("Email cannot be null or empty");
        }
        if (employeeDTO.getJobTitle() == null || employeeDTO.getJobTitle().trim().isEmpty()) {
            throw new InvalidParameterException("Job title cannot be null or empty");
        }
        if (employeeDTO.getOfficeCode() == null || employeeDTO.getOfficeCode().trim().isEmpty()) {
            throw new InvalidParameterException("Office code cannot be null or empty");
        }

        EmployeeDTO createdEmployee = employeeService.createEmployee(employeeDTO);
        return ResponseEntity.status(201).body(createdEmployee);
    }


    @GetMapping("/office/{office_code}")
    public ResponseEntity<List<EmployeeDTO>> getEmployeesByOffice(@PathVariable String office_code) {
        if (office_code == null || office_code.trim().isEmpty()) {
            throw new InvalidParameterException("Office code cannot be null or empty");
        }
        List<EmployeeDTO> employees = employeeService.getEmployeesByOfficeCode(office_code);
        return ResponseEntity.ok(employees);
    }


    @GetMapping("/city/{city}")
    public ResponseEntity<List<EmployeeDTO>> getEmployeesByCity(@PathVariable String city) {
        if (city == null || city.trim().isEmpty()) {
            throw new InvalidParameterException("City cannot be null or empty");
        }
        List<EmployeeDTO> employees = employeeService.getEmployeesByCity(city);
        return ResponseEntity.ok(employees);
    }


    @DeleteMapping("/delete/{employee_number}")
    public ResponseEntity<SuccessResponse> deleteEmployee(
            @PathVariable Integer employee_number) {

        if (employee_number == null || employee_number <= 0) {
            throw new InvalidParameterException("Employee number must be greater than 0");
        }

        employeeService.deleteEmployee(employee_number);
        SuccessResponse response = new SuccessResponse("Employee deleted successfully");
        return ResponseEntity.ok(response);
    }

    @PutMapping("/update/{employee_number}")
    public ResponseEntity<SuccessResponse> updateEmployee(
            @PathVariable Integer employee_number,
            @RequestBody EmployeeDTO employeeDto) {

        if (employee_number == null || employee_number <= 0) {
            throw new InvalidParameterException("Employee number must be greater than 0");
        }
        if (employeeDto == null) {
            throw new InvalidParameterException("Employee details cannot be null");
        }

        EmployeeDTO updated = employeeService.updateEmployee(employee_number, employeeDto);
        SuccessResponse response = new SuccessResponse("Employee details updated successfully");
        return ResponseEntity.ok(response);
    }


    @PutMapping("/employee/{oldEmployeeNumber}/reports_to/{newEmployeeNumber}")
    public ResponseEntity<Object> updateReportingHierarchy(
            @PathVariable Integer oldEmployeeNumber,
            @PathVariable Integer newEmployeeNumber) {

        try {
            employeeService.updateReportingHierarchy(oldEmployeeNumber, newEmployeeNumber);

            Map<String, Object> response = new HashMap<>();
            response.put("timeStamp", LocalDate.now().toString());
            response.put("message", "Employee details updated successfully");

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("timeStamp", LocalDate.now().toString());
            errorResponse.put("message", "Validation failed: " + e.getMessage());

            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    @PutMapping("/{employee_number}/map_to_office/{office_code}")
    public ResponseEntity<EmployeeDTO> mapEmployeeToOffice(
            @PathVariable("employee_number") Integer employeeNumber,
            @PathVariable("office_code") String officeCode) {

        EmployeeDTO updatedEmployee = employeeService.mapEmployeeToOffice(employeeNumber, officeCode);
        return ResponseEntity.ok(updatedEmployee);
    }


    @PutMapping("/role/{role}")
    public ResponseEntity<EmployeeDTO> updateRole(
            @RequestParam("employee_number") Integer employeeNumber,
            @PathVariable("role") String role) {

        EmployeeDTO updatedEmployee = employeeService.updateRoleAndFetch(employeeNumber, role);
        return ResponseEntity.ok(updatedEmployee);
    }

    private EmployeeDTO convertToDTO(Employee employee) {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setEmployeeNumber(employee.getEmployeeNumber());
        dto.setFirstName(employee.getFirstName());
        dto.setLastName(employee.getLastName());
        dto.setExtension(employee.getExtension());
        dto.setEmail(employee.getEmail());
        dto.setJobTitle(employee.getJobTitle());
        dto.setOfficeCode(employee.getOffice().getOfficeCode()); // assuming Office is an entity
        dto.setReportsTo(employee.getReportsTo() != null ? employee.getReportsTo().getEmployeeNumber() : null);
        return dto;
    }

}


