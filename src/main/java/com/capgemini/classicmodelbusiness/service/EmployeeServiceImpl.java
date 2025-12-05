package com.capgemini.classicmodelbusiness.service;
import com.capgemini.classicmodelbusiness.dto.EmployeeDTO;
import com.capgemini.classicmodelbusiness.entity.Employee;
import com.capgemini.classicmodelbusiness.entity.Office;
import com.capgemini.classicmodelbusiness.exception.InvalidParameterException;
import com.capgemini.classicmodelbusiness.exception.ResourceNotFoundException;
import com.capgemini.classicmodelbusiness.repository.IEmployeeRepository;
import com.capgemini.classicmodelbusiness.repository.IOfficeRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements IEmployeeService {

    private final IEmployeeRepository employeeRepository;
    private final IOfficeRepository officeRepository;
    private final ModelMapper modelMapper;

    @Override
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    @Override
    public Optional<Employee> getEmployeeById(Integer id) {
        return employeeRepository.findById(id);
    }

    @Override
    public Employee saveEmployee(Employee employee) {
        return employeeRepository.save(employee);
    }

    @Override
    public void deleteEmployee(Integer id) {
        employeeRepository.deleteById(id);
    }

    @Override
    public List<Employee> getEmployeesByJobTitle(String jobTitle) {
        return employeeRepository.findByJobTitle(jobTitle);
    }

    @Override
    public List<EmployeeDTO> getEmployeesByOfficeCode(String officeCode) {
        if (officeCode == null || officeCode.trim().isEmpty()) {
            throw new InvalidParameterException("Office code cannot be null or empty");
        }
        List<Employee> employees = employeeRepository.findByOffice_OfficeCode(officeCode);
        if (employees == null || employees.isEmpty()) {
            throw new ResourceNotFoundException("No employees found for office code: " + officeCode);
        }
        return employees.stream()
                .map(e -> {
                    EmployeeDTO dto = new EmployeeDTO();
                    dto.setEmployeeNumber(e.getEmployeeNumber());
                    dto.setFirstName(e.getFirstName());
                    dto.setLastName(e.getLastName());
                    dto.setExtension(e.getExtension());
                    dto.setEmail(e.getEmail());
                    dto.setJobTitle(e.getJobTitle());
                    dto.setOfficeCode(e.getOffice() != null ? e.getOffice().getOfficeCode() : null);
                    dto.setReportsTo(e.getReportsTo() != null ? e.getReportsTo().getEmployeeNumber() : null);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<EmployeeDTO> getEmployeesByCity(String city) {
        if (city == null || city.trim().isEmpty()) {
            throw new InvalidParameterException("City cannot be null or empty");
        }
        List<Employee> employees = employeeRepository.findByOfficeCity(city);
        if (employees == null || employees.isEmpty()) {
            throw new ResourceNotFoundException("No employees found for city: " + city);
        }
        return employees.stream()
                .map(e -> {
                    EmployeeDTO dto = new EmployeeDTO();
                    dto.setEmployeeNumber(e.getEmployeeNumber());
                    dto.setFirstName(e.getFirstName());
                    dto.setLastName(e.getLastName());
                    dto.setExtension(e.getExtension());
                    dto.setEmail(e.getEmail());
                    dto.setJobTitle(e.getJobTitle());
                    dto.setOfficeCode(e.getOffice() != null ? e.getOffice().getOfficeCode() : null);
                    dto.setReportsTo(e.getReportsTo() != null ? e.getReportsTo().getEmployeeNumber() : null);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public EmployeeDTO updateEmployee(Integer employeeNumber, EmployeeDTO employeeDto) {
        if (employeeNumber == null || employeeNumber <= 0) {
            throw new InvalidParameterException("Employee number must be greater than 0");
        }

        Employee employee = employeeRepository.findById(employeeNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with ID: " + employeeNumber));

        // Update fields using setters
        if (employeeDto.getFirstName() != null && !employeeDto.getFirstName().trim().isEmpty()) {
            employee.setFirstName(employeeDto.getFirstName());
        }
        if (employeeDto.getLastName() != null && !employeeDto.getLastName().trim().isEmpty()) {
            employee.setLastName(employeeDto.getLastName());
        }
        if (employeeDto.getExtension() != null && !employeeDto.getExtension().trim().isEmpty()) {
            employee.setExtension(employeeDto.getExtension());
        }
        if (employeeDto.getEmail() != null && !employeeDto.getEmail().trim().isEmpty()) {
            employee.setEmail(employeeDto.getEmail());
        }
        if (employeeDto.getJobTitle() != null && !employeeDto.getJobTitle().trim().isEmpty()) {
            employee.setJobTitle(employeeDto.getJobTitle());
        }

        Employee updated = employeeRepository.save(employee);

        // Manual mapping to DTO
        EmployeeDTO resultDto = new EmployeeDTO();
        resultDto.setEmployeeNumber(updated.getEmployeeNumber());
        resultDto.setFirstName(updated.getFirstName());
        resultDto.setLastName(updated.getLastName());
        resultDto.setExtension(updated.getExtension());
        resultDto.setEmail(updated.getEmail());
        resultDto.setJobTitle(updated.getJobTitle());
        resultDto.setOfficeCode(updated.getOffice() != null ? updated.getOffice().getOfficeCode() : null);
        resultDto.setReportsTo(updated.getReportsTo() != null ? updated.getReportsTo().getEmployeeNumber() : null);

        return resultDto;
    }

    @Override
    public void updateReportingHierarchy(Integer oldEmployeeNumber, Integer newEmployeeNumber) {
        Employee employee = employeeRepository.findById(oldEmployeeNumber)
                .orElseThrow(() -> new RuntimeException("Employee not found: " + oldEmployeeNumber));

        Employee newManager = employeeRepository.findById(newEmployeeNumber)
                .orElseThrow(() -> new RuntimeException("Manager not found: " + newEmployeeNumber));

        employee.setReportsTo(newManager);
        employeeRepository.save(employee);
    }

    // --- Mapping helper ---
    private EmployeeDTO toDTO(Employee employee) {
        EmployeeDTO dto = modelMapper.map(employee, EmployeeDTO.class);
        dto.setOfficeCode(employee.getOffice().getOfficeCode());
        dto.setReportsTo(employee.getReportsTo() != null ? employee.getReportsTo().getEmployeeNumber() : null);
        return dto;
    }

    @Override
    public EmployeeDTO createEmployee(@Valid EmployeeDTO employeeDTO) {
        Employee employee = modelMapper.map(employeeDTO, Employee.class);

        Office office = officeRepository.findById(employeeDTO.getOfficeCode())
                .orElseThrow(() -> new RuntimeException("Office not found"));
        employee.setOffice(office);

        if (employeeDTO.getReportsTo() != null) {
            Employee manager = employeeRepository.findById(employeeDTO.getReportsTo())
                    .orElseThrow(() -> new RuntimeException("Manager not found"));
            employee.setReportsTo(manager);
        }

        Employee savedEmployee = employeeRepository.save(employee);
        return toDTO(savedEmployee); // ✅ use helper
    }



    @Override
    public EmployeeDTO mapEmployeeToOffice(Integer employeeNumber, String officeCode) {
        Employee employee = employeeRepository.findById(employeeNumber)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        Office office = officeRepository.findById(officeCode)
                .orElseThrow(() -> new RuntimeException("Office not found"));

        employee.setOffice(office);
        Employee updatedEmployee = employeeRepository.save(employee);

        return modelMapper.map(updatedEmployee, EmployeeDTO.class);
    }

    @Override
    public EmployeeDTO updateRole(Integer id, String newRole) {
        if (id == null || id <= 0) {
            throw new InvalidParameterException("Employee ID must be greater than 0");
        }
        if (newRole == null || newRole.trim().isEmpty()) {
            throw new InvalidParameterException("Role cannot be null or empty");
        }

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with ID: " + id));

        employee.setJobTitle(newRole);
        Employee updatedEmployee = employeeRepository.save(employee);

        return modelMapper.map(updatedEmployee, EmployeeDTO.class);
    }

    @Override
    public EmployeeDTO updateRoleAndFetch(Integer employeeNumber, String role) {

        Employee employee = employeeRepository.findByEmployeeNumber(employeeNumber);
        if (employee == null) {
            throw new RuntimeException("Employee not found");
        }


        employee.setJobTitle(role);
        employeeRepository.save(employee);

        // Convert to DTO (assuming you have a mapper)
        return modelMapper.map(employee, EmployeeDTO.class);

    }



}
