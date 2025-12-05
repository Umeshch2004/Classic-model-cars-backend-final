package com.capgemini.classicmodelbusiness.service;
import com.capgemini.classicmodelbusiness.dto.CustomersDTO;
import com.capgemini.classicmodelbusiness.entity.Customers;
import com.capgemini.classicmodelbusiness.entity.Employee;
import com.capgemini.classicmodelbusiness.exception.ResourceNotFoundException;
import com.capgemini.classicmodelbusiness.repository.ICustomersRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class CustomersServiceImpl implements ICustomersService {
    private final ICustomersRepository customersRepository;
    private final IEmployeeService employeeService;
    private final ModelMapper modelMapper;


    @Override
    public CustomersDTO addCustomer(CustomersDTO customer) {
        Customers entity = mapToEntity(customer);
        Customers saved = customersRepository.save(entity);
        return mapToDTO(saved);
    }


    @Override
    public void deleteCustomer(Integer customerNumber) {
        customersRepository.deleteById(customerNumber);
    }

    @Override
    public CustomersDTO getCustomerById(Integer customerNumber) {
        Customers c = customersRepository.findById(customerNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerNumber));
        return mapToDTO(c);
    }

    @Override
    public List<CustomersDTO> getAllCustomers() {
        return customersRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CustomersDTO> getCustomersByCountry(String country) {
        return customersRepository.findByCountry(country)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CustomersDTO> getCustomersByCity(String city) {
        return customersRepository.findByCity(city)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CustomersDTO> getCustomersByCustomerName(String customerName) {
        return customersRepository.findByCustomerNameContainingIgnoreCase(customerName)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CustomersDTO> getCustomersBySalesRepEmployeeNumber(Integer employeeNumber) {
        return customersRepository.findBySalesRepEmployee_EmployeeNumber(employeeNumber)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CustomersDTO> getCustomersByCreditLimitGreaterThan(BigDecimal creditLimit) {
        return customersRepository.findByCreditLimitGreaterThan(creditLimit)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CustomersDTO> getCustomersByCreditLimitLessThan(BigDecimal creditLimit) {
        return customersRepository.findByCreditLimitLessThan(creditLimit)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CustomersDTO> getCustomersByCreditRange(BigDecimal minCredit, BigDecimal maxCredit) {
        return customersRepository.findByCreditLimitBetween(minCredit, maxCredit)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CustomersDTO> getCustomersByPostalCode(String postalCode) {
        return customersRepository.findByPostalCode(postalCode)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }


    @Override
    public CustomersDTO getCustomerWithOrders(Integer customerNumber) {
        Customers c = customersRepository.findCustomerWithOrders(customerNumber);
        if (c == null) throw new ResourceNotFoundException("Customer not found with ID: " + customerNumber);
        return mapToDTO(c);
    }

    @Override
    public List<CustomersDTO> getCustomersWithPayments() {
        return customersRepository.findCustomersWithPayments()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CustomersDTO> getCustomersByCities(List<String> cities) {
        return customersRepository.findByCityIn(cities)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CustomersDTO> getCustomersByOfficeCode(String officeCode) {
        return customersRepository.findByOfficeCode(officeCode)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private CustomersDTO mapToDTO(Customers c) {
        CustomersDTO dto = modelMapper.map(c, CustomersDTO.class);
        if (c.getSalesRepEmployee() != null) {
            dto.setEmployeeNumber(c.getSalesRepEmployee().getEmployeeNumber());
        }
        if (c.getCreditLimit() != null) {
            //dto.setCreditLimit(c.getCreditLimit().doubleValue());
            //dto.setCreditLimit(c.getCreditLimit().doubleValue());
            dto.setCreditLimit(c.getCreditLimit());
        }
        return dto;
    }

    private Customers mapToEntity(CustomersDTO dto) {
        Customers c = modelMapper.map(dto, Customers.class);
        c.setCreditLimit(dto.getCreditLimit()); // ✅ fixed
        return c;
    }

    @Override
    public CustomersDTO getCustomerByName(String customerName) {
        Customers customer = customersRepository.findByCustomerName(customerName)
                .orElseThrow(() -> new IllegalArgumentException("Validation failed"));
        return modelMapper.map(customer, CustomersDTO.class);
    }

    @Override
    public List<CustomersDTO> getCustomersByCreditLimit(BigDecimal creditLimit) {
        List<Customers> customers=customersRepository.findByCreditLimit(creditLimit);
        if(customers==null || customers.isEmpty())
        {
            throw new IllegalArgumentException("Validation Failed");
        }
        return customers.stream()
                .map(c->modelMapper.map(c, CustomersDTO.class))
                .collect(Collectors.toList());
    }



    @Override
    public CustomersDTO updateCustomer(Integer customerNumber, CustomersDTO dto) {
        Customers existing = customersRepository.findById(customerNumber)
                .orElseThrow(() -> new RuntimeException("Customer not found: " + customerNumber));

        // Merge only non-null fields from DTO
        if (dto.getCustomerName() != null) existing.setCustomerName(dto.getCustomerName());
        if (dto.getContactLastName() != null) existing.setContactLastName(dto.getContactLastName());
        if (dto.getContactFirstName() != null) existing.setContactFirstName(dto.getContactFirstName());
        if (dto.getPhone() != null) existing.setPhone(dto.getPhone());
        if (dto.getAddressLine1() != null) existing.setAddressLine1(dto.getAddressLine1());
        if (dto.getAddressLine2() != null) existing.setAddressLine2(dto.getAddressLine2());
        if (dto.getCity() != null) existing.setCity(dto.getCity());
        if (dto.getState() != null) existing.setState(dto.getState());
        if (dto.getPostalCode() != null) existing.setPostalCode(dto.getPostalCode());
        if (dto.getCountry() != null) existing.setCountry(dto.getCountry());
        if (dto.getCreditLimit() != null) existing.setCreditLimit(dto.getCreditLimit());

        // Handle sales rep employee mapping
        if(dto.getSalesRepEmployeeNumber()!=null){
            Employee rep = new Employee();
            rep.setEmployeeNumber(dto.getSalesRepEmployeeNumber());
            existing.setSalesRepEmployee(rep);
        }


        Customers saved = customersRepository.save(existing);
        return modelMapper.map(saved, CustomersDTO.class);
    }

    @Override
    public CustomersDTO updateContactFirstName(Integer customerNumber, String newFirstName) {
        Optional<Customers> optionalCustomer = customersRepository.findById(customerNumber);

        if (optionalCustomer.isEmpty()) {
            throw new RuntimeException("Customer not found with ID: " + customerNumber);
        }

        Customers customer = optionalCustomer.get();
        customer.setContactFirstName(newFirstName);
        Customers updatedCustomer = customersRepository.save(customer);

        return modelMapper.map(updatedCustomer, CustomersDTO.class);
    }




    // --- DTO-based methods for controller endpoints ---
    @Override
    public List<CustomersDTO> getCustomersByPhone(String phone) {
        return mapToDtoList(customersRepository.findByPhone(phone));
    }

    @Override
    public List<CustomersDTO> getCustomersByContactFirstName(String contactFirstName) {
        return mapToDtoList(customersRepository.findByContactFirstName(contactFirstName));
    }

    @Override
    public List<CustomersDTO> getCustomersByContactLastName(String contactLastName) {
        return mapToDtoList(customersRepository.findByContactLastName(contactLastName));
    }



    @Override
    public Customers addCustomer(Customers customer) {
        return customersRepository.save(customer);
    }

    @Override
    public Customers updateCustomer(Integer customerNumber, Customers customer) {
        Customers existingCustomer = customersRepository.findById(customerNumber)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        customer.setCustomerNumber(customerNumber);
        return customersRepository.save(customer);
    }
    // --- Entity-based methods for internal CRUD ---




//    @Override
//    public List<Customers> getCustomersByCreditLimitGreaterThan(Double creditLimit) {
//        return customersRepository.findByCreditLimitGreaterThan(creditLimit);
//    }



//    @Override
//    public List<Customers> getCustomersByCreditRange(Double minCredit, Double maxCredit) {
//        return customersRepository.findByCreditLimitBetween(minCredit, maxCredit);
//    }

    @Override
    public boolean updateCustomerContactLastName(Integer customerNumber, String contactLastName) {
        Customers customer = customersRepository.findById(customerNumber)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        customer.setContactLastName(contactLastName);
        customersRepository.save(customer);
        return true;
    }



    // --- Helper method ---
    private List<CustomersDTO> mapToDtoList(List<Customers> customers) {
        if (customers == null || customers.isEmpty()) {
            return Collections.emptyList();
        }
        return customers.stream()
                .map(c -> modelMapper.map(c, CustomersDTO.class))
                .collect(Collectors.toList());
    }




}
