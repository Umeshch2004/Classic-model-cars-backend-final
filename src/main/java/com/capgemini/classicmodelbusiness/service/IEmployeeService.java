package com.capgemini.classicmodelbusiness.service;

import com.capgemini.classicmodelbusiness.dto.EmployeeDTO;
import com.capgemini.classicmodelbusiness.entity.Employee;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Optional;

public interface IEmployeeService {

    List<Employee> getAllEmployees();

    Optional<Employee> getEmployeeById(Integer id);

    Employee saveEmployee(Employee employee);
    void updateReportingHierarchy(Integer oldEmployeeNumber, Integer newEmployeeNumber);
    void deleteEmployee(Integer id);

    List<Employee> getEmployeesByJobTitle(String jobTitle);


    List<EmployeeDTO> getEmployeesByOfficeCode(String officeCode);

    List<EmployeeDTO> getEmployeesByCity(String city);

    EmployeeDTO updateEmployee(Integer employeeNumber, EmployeeDTO employeeDto);

    EmployeeDTO createEmployee(@Valid EmployeeDTO employeeDTO);

    EmployeeDTO mapEmployeeToOffice(Integer employeeNumber, String officeCode);
    EmployeeDTO updateRole(Integer id, String newRole);
    EmployeeDTO updateRoleAndFetch(Integer employeeNumber, String role);
}
