
package com.capgemini.classicmodelbusiness.controller;

import com.capgemini.classicmodelbusiness.dto.CustomersDTO;
import com.capgemini.classicmodelbusiness.entity.Customers;
import com.capgemini.classicmodelbusiness.entity.Employee;
import com.capgemini.classicmodelbusiness.exception.InvalidParameterException;
import com.capgemini.classicmodelbusiness.exception.ResourceNotFoundException;
import com.capgemini.classicmodelbusiness.repository.ICustomersRepository;
import com.capgemini.classicmodelbusiness.repository.IEmployeeRepository;
import com.capgemini.classicmodelbusiness.service.ICustomersService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/customer")
@Tag(name = "Customers", description = "Endpoints for managing customers")
public class CustomersController {
    private final ICustomersService customersService;
    @SuppressWarnings("unused")
    private final ICustomersRepository customersRepository;
    private final IEmployeeRepository employeeRepository;

    @GetMapping("/all")
    @Operation(summary = "Get All Customers", description = "Retrieve all customers from the database")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Customers retrieved successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CustomersDTO.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<CustomersDTO>> getAllCustomers() {
        List<CustomersDTO> customers = customersService.getAllCustomers();
        return ResponseEntity.ok(customers);
    }

    @GetMapping("/{customer_number}")
    @Operation(summary = "Get Customer by customer_number", description = "Retrieve a single customer by their customer number")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Customer found successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CustomersDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid customer number"),
            @ApiResponse(responseCode = "404", description = "Customer not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<CustomersDTO> getCustomerByNumber(
            @PathVariable
            @Parameter(description = "The customer number to retrieve", example = "103")
            int customer_number) {

        if (customer_number <= 0) {
            throw new InvalidParameterException("Customer number must be greater than 0");
        }

        CustomersDTO customer = customersService.getCustomerById(customer_number);
        if (customer == null) {
            throw new ResourceNotFoundException("Customer not found with customer_number: " + customer_number);
        }

        return ResponseEntity.ok(customer);
    }

    @GetMapping("/office/{office_code}")
    @Operation(summary = "Get Customers by office_code", description = "Retrieve all customers associated with a specific office code")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Customers found successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = CustomersDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid office code"),
            @ApiResponse(responseCode = "404", description = "No customers found for the office"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<CustomersDTO>> getCustomersByOffice(
            @PathVariable
            @Parameter(description = "The office code to filter customers", example = "1")
            String office_code) {
        if (office_code == null || office_code.trim().isEmpty()) {
            throw new InvalidParameterException("Office code cannot be null or empty");
        }

        List<CustomersDTO> customers = customersService.getCustomersByOfficeCode(office_code);
        if (customers == null || customers.isEmpty()) {
            throw new ResourceNotFoundException("No customers found for office_code: " + office_code);
        }

        return ResponseEntity.ok(customers);
    }

    @GetMapping("/greater_than/{credit_limit}")
    @Operation(summary = "Get Customers with credit limit greater than specified amount", description = "Retrieve all customers whose credit limit exceeds the specified value")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Customers found successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = CustomersDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid credit limit"),
            @ApiResponse(responseCode = "404", description = "No customers found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<CustomersDTO>> getCustomersGreaterThanCreditLimit(
            @PathVariable
            @Parameter(description = "The minimum credit limit to filter customers", example = "50000")
            double credit_limit) {
        if (credit_limit < 0) {
            throw new InvalidParameterException("Credit limit cannot be negative");
        }

        List<CustomersDTO> customers = customersService.getCustomersByCreditLimitGreaterThan(BigDecimal.valueOf(credit_limit));
        if (customers == null || customers.isEmpty()) {
            throw new ResourceNotFoundException("No customers found with credit limit greater than: " + credit_limit);
        }

        return ResponseEntity.ok(customers);
    }
    @GetMapping("/customer_name/{customer_name}")
    public ResponseEntity<?> getCustomerByName(@PathVariable("customer_name") String customerName) {
        try {
            //CustomersDTO customer = customerService.getCustomerByName(customerName);
            CustomersDTO customer=customersService.getCustomerByName(customerName);
            return ResponseEntity.ok(customer);
        } catch (IllegalArgumentException ex) {
            Map<String, String> response = new HashMap<>();
            response.put("timeStamp", LocalDateTime.now().toString());
            response.put("message", "Validation failed");
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/credit_limit/{creditLimit}")
    public ResponseEntity<?> getCustomersByCreditLimit(@PathVariable BigDecimal creditLimit) {
        try {
            List<CustomersDTO> customers=customersService.getCustomersByCreditLimit(creditLimit);
            //List<CustomersDTO> customers = customerService.getCustomersByCreditLimit(creditLimit);
            return ResponseEntity.ok(customers);
        } catch (IllegalArgumentException ex) {
            Map<String, String> response = new HashMap<>();
            response.put("timeStamp", LocalDateTime.now().toString());
            response.put("message", "Validation failed");
            return ResponseEntity.badRequest().body(response);
        }

    }
    @PutMapping("/update/{customer_number}")
    public ResponseEntity<Object> updateCustomer(
            @PathVariable int customer_number,
            @RequestBody CustomersDTO customerDTO) {

        try {
            //CustomersDTO updatedCustomer = ICustomersService.updateCustomer(customer_number, customerDTO);
            CustomersDTO updatedCustomer=customersService.updateCustomer(customer_number, customerDTO);
            Map<String, Object> response = new HashMap<>();
            response.put("timeStamp", LocalDate.now().toString());
            response.put("message", "Customer details updated successfully");
            response.put("customer", updatedCustomer);

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("timeStamp", LocalDate.now().toString());
            errorResponse.put("message", "Validation failed: " + e.getMessage());

            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @PutMapping("/customer_firstname/{customerNumber}/{contactFirstName}")
    @Operation(summary = "Update Customer's contact first name", description = "Update the contact first name of a customer")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Customer contact first name updated successfully",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "400", description = "Invalid customer number or first name"),
            @ApiResponse(responseCode = "404", description = "Customer not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Map<String, Object>> updateContactFirstName(
            @PathVariable
            @Parameter(description = "The customer number to update", example = "103")
            Integer customerNumber,
            @PathVariable
            @Parameter(description = "The new contact first name", example = "John")
            String contactFirstName) {

        if (customerNumber == null || customerNumber <= 0) {
            throw new InvalidParameterException("Customer number must be greater than 0");
        }

        if (contactFirstName == null || contactFirstName.trim().isEmpty()) {
            throw new InvalidParameterException("Contact first name cannot be null or empty");
        }

        try {
            CustomersDTO updatedCustomer = customersService.updateContactFirstName(customerNumber, contactFirstName);

            Map<String, Object> response = new HashMap<>();
            response.put("timeStamp", LocalDateTime.now().toString());
            response.put("message", "Customer contact first name updated successfully");
            response.put("customer", updatedCustomer);

            return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException | InvalidParameterException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new RuntimeException("Error updating customer contact first name: " + ex.getMessage(), ex);
        }
    }



    @GetMapping("/phone/{phone}")
    @Operation(summary = "Get Customers by phone", description = "Retrieve all customers by their phone number")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Customers found successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CustomersDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid phone number"),
            @ApiResponse(responseCode = "404", description = "No customers found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<CustomersDTO>> getCustomersByPhone(
            @PathVariable("phone")
            @Parameter(description = "The phone number to search for", example = "40.32.2555")
            String phone) {

        if (phone == null || phone.trim().isEmpty()) {
            throw new InvalidParameterException("Phone number cannot be null or empty");
        }

        List<CustomersDTO> customers = customersService.getCustomersByPhone(phone);
        if (customers == null || customers.isEmpty()) {
            throw new ResourceNotFoundException("No customers found with phone: " + phone);
        }

        return ResponseEntity.ok(customers);
    }
    @GetMapping("/contact_firstname/{contactFirstName}")
    @Operation(summary = "Get Customers by contact first name", description = "Retrieve all customers by their contact first name")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Customers found successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CustomersDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid first name"),
            @ApiResponse(responseCode = "404", description = "No customers found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<CustomersDTO>> getCustomersByContactFirstName(
            @PathVariable("contactFirstName")
            @Parameter(description = "The first name to search for", example = "John")
            String contactFirstName) {

        if (contactFirstName == null || contactFirstName.trim().isEmpty()) {
            throw new InvalidParameterException("First name cannot be null or empty");
        }

        List<CustomersDTO> customers = customersService.getCustomersByContactFirstName(contactFirstName);
        if (customers == null || customers.isEmpty()) {
            throw new ResourceNotFoundException("No customers found with first name: " + contactFirstName);
        }

        return ResponseEntity.ok(customers);
    }

    @GetMapping("/customer_firstname/{firstname}")
    @Operation(summary = "Get Customers by first name", description = "Retrieve all customers by their contact first name")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Customers found successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CustomersDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid first name"),
            @ApiResponse(responseCode = "404", description = "No customers found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<CustomersDTO>> getCustomersByFirstName(
            @PathVariable("firstname")
            @Parameter(description = "The first name to search for", example = "John")
            String firstname) {

        if (firstname == null || firstname.trim().isEmpty()) {
            throw new InvalidParameterException("First name cannot be null or empty");
        }

        List<CustomersDTO> customers = customersService.getCustomersByContactFirstName(firstname);
        if (customers == null || customers.isEmpty()) {
            throw new ResourceNotFoundException("No customers found with first name: " + firstname);
        }

        return ResponseEntity.ok(customers);
    }

    @GetMapping("/contact_lastname/{contactLastName}")
    @Operation(summary = "Get Customers by contact last name", description = "Retrieve all customers by their contact last name")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Customers found successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CustomersDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid last name"),
            @ApiResponse(responseCode = "404", description = "No customers found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<CustomersDTO>> getCustomersByContactLastName(
            @PathVariable("contactLastName")
            @Parameter(description = "The last name to search for", example = "Doe")
            String contactLastName) {

        if (contactLastName == null || contactLastName.trim().isEmpty()) {
            throw new InvalidParameterException("Last name cannot be null or empty");
        }

        List<CustomersDTO> customers = customersService.getCustomersByContactLastName(contactLastName);
        if (customers == null || customers.isEmpty()) {
            throw new ResourceNotFoundException("No customers found with last name: " + contactLastName);
        }

        return ResponseEntity.ok(customers);
    }


    @GetMapping("/less_than/{creditLimit}")
    @Operation(summary = "Get Customers with credit limit less than specified amount", description = "Retrieve all customers whose credit limit is below the specified value")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Customers found successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CustomersDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid credit limit"),
            @ApiResponse(responseCode = "404", description = "No customers found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<CustomersDTO>> getCustomersByCreditLimitLessThan(
            @PathVariable("creditLimit")
            @Parameter(description = "The maximum credit limit to filter customers", example = "50000")
            BigDecimal creditLimit) {

        if (creditLimit == null || creditLimit.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidParameterException("Credit limit cannot be null or negative");
        }

        List<CustomersDTO> customers = customersService.getCustomersByCreditLimitLessThan(creditLimit);
        if (customers == null || customers.isEmpty()) {
            throw new ResourceNotFoundException("No customers found with credit limit less than: " + creditLimit);
        }

        return ResponseEntity.ok(customers);
    }




    @GetMapping("/customer/sales_rep_employee_number/{salesRepEmployeeNumber}")
    @Operation(summary = "Get Customers by sales representative employee number", description = "Retrieve all customers assigned to a specific sales representative")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Customers found successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CustomersDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid employee number"),
            @ApiResponse(responseCode = "404", description = "No customers found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<CustomersDTO>> getCustomersBySalesRep(
            @PathVariable("salesRepEmployeeNumber")
            @Parameter(description = "The sales rep employee number", example = "1501")
            Integer salesRepEmployeeNumber) {

        if (salesRepEmployeeNumber == null || salesRepEmployeeNumber <= 0) {
            throw new InvalidParameterException("Employee number must be greater than 0");
        }

        List<CustomersDTO> customers = customersService.getCustomersBySalesRepEmployeeNumber(salesRepEmployeeNumber);
        if (customers == null || customers.isEmpty()) {
            throw new ResourceNotFoundException("No customers found for sales rep employee number: " + salesRepEmployeeNumber);
        }

        return ResponseEntity.ok(customers);
    }





    @GetMapping("/customer/city/{city}")
    @Operation(summary = "Get Customers by city", description = "Retrieve all customers from a specific city")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Customers found successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CustomersDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid city"),
            @ApiResponse(responseCode = "404", description = "No customers found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<CustomersDTO>> getCustomersByCity(
            @PathVariable("city")
            @Parameter(description = "The city name", example = "Paris")
            String city) {

        if (city == null || city.trim().isEmpty()) {
            throw new InvalidParameterException("City cannot be null or empty");
        }

        List<CustomersDTO> customers = customersService.getCustomersByCity(city);
        if (customers == null || customers.isEmpty()) {
            throw new ResourceNotFoundException("No customers found in city: " + city);
        }

        return ResponseEntity.ok(customers);
    }




    @GetMapping("/customer/country/{country}")
    @Operation(summary = "Get Customers by country", description = "Retrieve all customers from a specific country")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Customers found successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CustomersDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid country"),
            @ApiResponse(responseCode = "404", description = "No customers found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<CustomersDTO>> getCustomersByCountry(
            @PathVariable("country")
            @Parameter(description = "The country name", example = "France")
            String country) {

        if (country == null || country.trim().isEmpty()) {
            throw new InvalidParameterException("Country cannot be null or empty");
        }

        List<CustomersDTO> customers = customersService.getCustomersByCountry(country);
        if (customers == null || customers.isEmpty()) {
            throw new ResourceNotFoundException("No customers found in country: " + country);
        }

        return ResponseEntity.ok(customers);
    }




    @GetMapping("/postalCode/{postalCode}")
    @Operation(summary = "Get Customers by postal code", description = "Retrieve all customers by their postal code")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Customers found successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CustomersDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid postal code"),
            @ApiResponse(responseCode = "404", description = "No customers found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<CustomersDTO>> getCustomersByPostalCode(
            @PathVariable("postalCode")
            @Parameter(description = "The postal code", example = "44000")
            String postalCode) {

        if (postalCode == null || postalCode.trim().isEmpty()) {
            throw new InvalidParameterException("Postal code cannot be null or empty");
        }

        List<CustomersDTO> customers = customersService.getCustomersByPostalCode(postalCode);
        if (customers == null || customers.isEmpty()) {
            throw new ResourceNotFoundException("No customers found with postal code: " + postalCode);
        }

        return ResponseEntity.ok(customers);
    }




    @GetMapping("/credit_range/{minCredit}/{maxCredit}")
    @Operation(summary = "Get Customers by credit limit range", description = "Retrieve all customers with credit limit within the specified range")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Customers found successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CustomersDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid credit range"),
            @ApiResponse(responseCode = "404", description = "No customers found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<CustomersDTO>> getCustomersByCreditRange(
            @PathVariable("minCredit")
            @Parameter(description = "The minimum credit limit", example = "10000")
            BigDecimal minCredit,
            @PathVariable("maxCredit")
            @Parameter(description = "The maximum credit limit", example = "50000")
            BigDecimal maxCredit) {

        if (minCredit == null || maxCredit == null) {
            throw new InvalidParameterException("Credit limits cannot be null");
        }
        if (minCredit.compareTo(BigDecimal.ZERO) < 0 || maxCredit.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidParameterException("Credit limits cannot be negative");
        }
        if (minCredit.compareTo(maxCredit) > 0) {
            throw new InvalidParameterException("Minimum credit limit cannot be greater than maximum credit limit");
        }

        List<CustomersDTO> customers = customersService.getCustomersByCreditRange(minCredit, maxCredit);
        if (customers == null || customers.isEmpty()) {
            throw new ResourceNotFoundException("No customers found with credit limit between: " + minCredit + " and " + maxCredit);
        }

        return ResponseEntity.ok(customers);
    }




    @PostMapping("/add")
    public ResponseEntity<CustomersDTO> addCustomer(@RequestBody CustomersDTO customerDto) {
        Customers customer = convertToEntity(customerDto);
        Customers savedCustomer = customersService.addCustomer(customer);
        return ResponseEntity.ok(convertToDTO(savedCustomer));
    }



    @PutMapping("/customer_lastname/{customerNumber}/{contactLastName}")
    public ResponseEntity<Void> updateCustomerContactLastName(
            @PathVariable Integer customerNumber,
            @PathVariable String contactLastName) {
        boolean updated = customersService.updateCustomerContactLastName(customerNumber, contactLastName);
        if (!updated) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().build();
    }

    @PutMapping("/address/{customer_number}")
    @Operation(summary = "Update Customer's address", description = "Update the address details of a customer")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Customer address updated successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CustomersDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid customer number or address data"),
            @ApiResponse(responseCode = "404", description = "Customer not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Map<String, Object>> updateCustomerAddress(
            @PathVariable("customer_number")
            @Parameter(description = "The customer number to update", example = "103")
            Integer customer_number,
            @RequestBody
            @Parameter(description = "The updated address details (addressLine1, addressLine2, city, state, postalCode, country)")
            Map<String, String> addressData) {

        if (customer_number == null || customer_number <= 0) {
            throw new InvalidParameterException("Customer number must be greater than 0");
        }

        if (addressData == null || addressData.isEmpty()) {
            throw new InvalidParameterException("Address data cannot be null or empty");
        }

        // Validate required address fields
        String addressLine1 = addressData.get("addressLine1");
        if (addressLine1 == null || addressLine1.trim().isEmpty()) {
            throw new InvalidParameterException("Address line 1 is required");
        }

        try {
            // Fetch the existing customer
            CustomersDTO existingCustomer = customersService.getCustomerById(customer_number);
            if (existingCustomer == null) {
                throw new ResourceNotFoundException("Customer not found with customer_number: " + customer_number);
            }

            // Update address fields
            existingCustomer.setAddressLine1(addressLine1);
            existingCustomer.setAddressLine2(addressData.get("addressLine2"));
            existingCustomer.setCity(addressData.getOrDefault("city", existingCustomer.getCity()));
            existingCustomer.setState(addressData.getOrDefault("state", existingCustomer.getState()));
            existingCustomer.setPostalCode(addressData.getOrDefault("postalCode", existingCustomer.getPostalCode()));
            existingCustomer.setCountry(addressData.getOrDefault("country", existingCustomer.getCountry()));

            // Update the customer
            CustomersDTO updatedCustomer = customersService.updateCustomer(customer_number, existingCustomer);

            Map<String, Object> response = new HashMap<>();
            response.put("timeStamp", LocalDateTime.now().toString());
            response.put("message", "Customer address updated successfully");
            response.put("customer", updatedCustomer);

            return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException | InvalidParameterException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new RuntimeException("Error updating customer address: " + ex.getMessage(), ex);
        }
    }

    private CustomersDTO convertToDTO(Customers customer) {
        CustomersDTO dto = new CustomersDTO();
        dto.setCustomerNumber(customer.getCustomerNumber());
        dto.setCustomerName(customer.getCustomerName());
        dto.setContactLastName(customer.getContactLastName());
        dto.setContactFirstName(customer.getContactFirstName());
        dto.setPhone(customer.getPhone());
        dto.setAddressLine1(customer.getAddressLine1());
        dto.setAddressLine2(customer.getAddressLine2());
        dto.setCity(customer.getCity());
        dto.setState(customer.getState());
        dto.setPostalCode(customer.getPostalCode());
        dto.setCountry(customer.getCountry());

        if (customer.getSalesRepEmployee() != null) {
            dto.setSalesRepEmployeeNumber(customer.getSalesRepEmployee().getEmployeeNumber());
        } else {
            dto.setSalesRepEmployeeNumber(null);
        }

        dto.setCreditLimit(customer.getCreditLimit());
        return dto;
    }

    private Customers convertToEntity(CustomersDTO dto) {
        Customers customer = new Customers();
        customer.setCustomerNumber(dto.getCustomerNumber());
        customer.setCustomerName(dto.getCustomerName());
        customer.setContactLastName(dto.getContactLastName());
        customer.setContactFirstName(dto.getContactFirstName());
        customer.setPhone(dto.getPhone());
        customer.setAddressLine1(dto.getAddressLine1());
        customer.setAddressLine2(dto.getAddressLine2());
        customer.setCity(dto.getCity());
        customer.setState(dto.getState());
        customer.setPostalCode(dto.getPostalCode());
        customer.setCountry(dto.getCountry());

        if (dto.getSalesRepEmployeeNumber() != null) {
            Employee employee = employeeRepository.findById(dto.getSalesRepEmployeeNumber())
                    .orElseThrow(() -> new RuntimeException("Employee not found"));
            customer.setSalesRepEmployee(employee);
        } else {
            customer.setSalesRepEmployee(null);
        }

        customer.setCreditLimit(dto.getCreditLimit());
        return customer;
    }


}
