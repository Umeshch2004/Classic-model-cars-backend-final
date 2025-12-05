package com.capgemini.classicmodelbusiness.repository;

import com.capgemini.classicmodelbusiness.entity.Orders;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface IOrdersRepository extends JpaRepository<Orders,Integer> {
    List<Orders> findByOrderDate(LocalDate orderDate);

    List<Orders> findByRequiredDate(LocalDate requiredDate);

    List<Orders> findByShippedDate(LocalDate shippedDate);

    List<Orders> findByStatusIgnoreCase(String status);

    // Native query is fine, but you can also use JPQL
    @Query("SELECT o FROM Orders o WHERE o.customer.customerNumber = :customerNumber")
    List<Orders> getOrdersByCustomerNumber(Integer customerNumber);

    List<Orders> findByCustomerCustomerNumber(Integer customerNumber);

    List<Orders> findByCustomerCustomerNumberAndStatus(Integer customerNumber, String status);

    List<Orders> findByStatus(String status);

    @Query(nativeQuery = true, value ="SELECT * FROM orders o WHERE o.customernumber = ?1")
    List<Orders> getOrdersByCustomerNumber(int customerNumber);
}

