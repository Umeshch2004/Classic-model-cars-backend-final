package com.capgemini.classicmodelbusiness.repository;

import com.capgemini.classicmodelbusiness.entity.Customers;
import com.capgemini.classicmodelbusiness.entity.Payments;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IPaymentsRepository extends JpaRepository<Payments, String> {

    // Query by customer number (navigates into Customers entity)
    List<Payments> findByCustomerCustomerNumber(Integer customerNumber);

    // Amount filters
    List<Payments> findByAmountGreaterThan(BigDecimal amount);
    List<Payments> findByAmountLessThan(BigDecimal amount);
    List<Payments> findByAmountBetween(BigDecimal minAmount, BigDecimal maxAmount);

    // Date filters
    List<Payments> findByPaymentDate(LocalDate date);
    List<Payments> findByPaymentDateBetween(LocalDate start, LocalDate end);

    @Query("SELECT p FROM Payments p WHERE p.checkNumber = :checkNumber")
    Optional<Payments> findByCheckNumber(String checkNumber);

    // Custom JPQL query to get customers who made payments in a date range
    @Query("SELECT DISTINCT p.customer FROM Payments p WHERE p.paymentDate BETWEEN :startDate AND :endDate")
    List<Customers> findCustomersByPaymentDateRange(@Param("startDate") LocalDate startDate,


                                                    @Param("endDate") LocalDate endDate);


    @Query("SELECT SUM(p.amount) FROM Payments p WHERE p.customer.customerNumber = :customerNumber")
    BigDecimal findTotalAmountByCustomer(@Param("customerNumber") Integer customerNumber);


    @Query("SELECT p FROM Payments p WHERE p.amount = (SELECT MAX(p2.amount) FROM Payments p2)")
    Optional<Payments> findPaymentWithMaxAmount();

    List<Payments> findByCustomer_CustomerNumber(Integer customerNumber);
    List<Payments> findByAmountGreaterThan(Double amount);
    List<Payments> findByAmountLessThan(Double amount);

    @Query("SELECT p FROM Payments p WHERE p.paymentDate BETWEEN :startDate AND :endDate")
    List<Payments> findPaymentsBetweenDates(@Param("startDate") LocalDate startDate,
                                            @Param("endDate") LocalDate endDate);


    @Query("SELECT p.customer FROM Payments p WHERE p.checkNumber = :checkNumber")
    Customers findCustomerByCheckNumber(String checkNumber);




}