package com.capgemini.classicmodelbusiness.repository;

import com.capgemini.classicmodelbusiness.entity.Customers;
import com.capgemini.classicmodelbusiness.entity.Office;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ICustomersRepository extends JpaRepository<Customers, Integer> {

    // Basic filters
    List<Customers> findByCountry(String country);
    List<Customers> findByCity(String city);
    List<Customers> findByCustomerNameContainingIgnoreCase(String customerName);
    List<Customers> findByPostalCode(String postalCode);
    List<Customers> findByContactFirstNameContainingIgnoreCase(String contactFirstName);
    List<Customers> findByContactLastNameContainingIgnoreCase(String contactLastName);

    // Relationship filter (Sales Rep -> Employee PK)
    List<Customers> findBySalesRepEmployee_EmployeeNumber(Integer employeeNumber);

    // Credit limit filters (BigDecimal to match entity)
    List<Customers> findByCreditLimitGreaterThan(BigDecimal creditLimit);
    List<Customers> findByCreditLimitLessThan(BigDecimal creditLimit);
    List<Customers> findByCreditLimitBetween(BigDecimal minCredit, BigDecimal maxCredit);

    // With payments (distinct customers)
    @Query("select distinct c from Customers c join c.payments p")
    List<Customers> findCustomersWithPayments();

    // With orders (fetch-join for a single customer)
    @Query("select c from Customers c left join fetch c.orders where c.customerNumber = :customerNumber")
    Customers findCustomerWithOrders(Integer customerNumber);

    // Multi-city filter
    List<Customers> findByCityIn(List<String> cities);

    // Get customers by office code (through sales rep employee)
    @Query("select c from Customers c where c.salesRepEmployee.office.officeCode = :officeCode")
    List<Customers> findByOfficeCode(String officeCode);

    Optional<Customers> findByCustomerName(String customerName);
    List<Customers> findByCreditLimit(BigDecimal creditLimit);

    List<Customers> findByPhone(String phone);
    List<Customers> findByContactFirstName(String contactFirstName);
    List<Customers> findByContactLastName(String contactLastName);

    // Alternative multi-city query - find offices with customers in specific cities
    @Query("SELECT DISTINCT o " +
            "FROM Office o " +
            "JOIN o.employees e " +
            "JOIN Customers c " +
            "WHERE c.salesRepEmployee.employeeNumber = e.employeeNumber " +
            "AND c.city IN :cities")
    List<Office> findOfficesWithCustomersInCities(List<String> cities);
}