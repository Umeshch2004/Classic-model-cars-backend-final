
package com.capgemini.classicmodelbusiness.service;

import com.capgemini.classicmodelbusiness.dto.CustomersDTO;
import com.capgemini.classicmodelbusiness.entity.Customers;

import java.math.BigDecimal;
import java.util.List;

public interface ICustomersService {

    // CRUD
    CustomersDTO addCustomer(CustomersDTO customer);
    //CustomersDTO updateCustomer(Integer customerNumber, CustomersDTO customer);
    void deleteCustomer(Integer customerNumber);
    CustomersDTO getCustomerById(Integer customerNumber);

    // Queries
    List<CustomersDTO> getAllCustomers();
    List<CustomersDTO> getCustomersByCountry(String country);
    List<CustomersDTO> getCustomersByCity(String city);
    List<CustomersDTO> getCustomersByCustomerName(String customerName);
    List<CustomersDTO> getCustomersBySalesRepEmployeeNumber(Integer employeeNumber);

    // BigDecimal-only credit filters
    List<CustomersDTO> getCustomersByCreditLimitGreaterThan(BigDecimal creditLimit);
    List<CustomersDTO> getCustomersByCreditLimitLessThan(BigDecimal creditLimit);
    List<CustomersDTO> getCustomersByCreditRange(BigDecimal minCredit, BigDecimal maxCredit);

    List<CustomersDTO> getCustomersByPostalCode(String postalCode);

    CustomersDTO getCustomerWithOrders(Integer customerNumber);
    List<CustomersDTO> getCustomersWithPayments();
    List<CustomersDTO> getCustomersByCities(List<String> cities);
    List<CustomersDTO> getCustomersByOfficeCode(String officeCode);
    CustomersDTO getCustomerByName(String customerName);
    List<CustomersDTO> getCustomersByCreditLimit(BigDecimal creditLimit);
    CustomersDTO updateCustomer(Integer customerNumber, CustomersDTO dto);


    CustomersDTO updateContactFirstName(Integer customerNumber, String newFirstName);

    List<CustomersDTO> getCustomersByPhone(String phone);
    List<CustomersDTO> getCustomersByContactFirstName(String contactFirstName);
    List<CustomersDTO> getCustomersByContactLastName(String contactLastName);
    //List<CustomersDTO> getCustomersByCreditLimitLessThan(BigDecimal creditLimit);


    Customers addCustomer(Customers customer);

    Customers updateCustomer(Integer customerNumber, Customers customer);

    //List<Customers> getCustomersByCreditLimitGreaterThan(BigDecimal creditLimit);

    //List<Customers> getCustomersByCreditRange(BigDecimal minCredit, BigDecimal maxCredit);
    boolean updateCustomerContactLastName(Integer customerNumber, String contactLastName);

}
