package com.capgemini.classicmodelbusiness.repository;

import com.capgemini.classicmodelbusiness.entity.OrderDetails;
import com.capgemini.classicmodelbusiness.entity.OrderDetailsId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IOrderDetailsRepository extends JpaRepository<OrderDetails, OrderDetailsId>
{
    @Query("SELECT od FROM OrderDetails od WHERE od.id.orderNumber = :orderNumber AND od.id.productCode = :productCode")
    Optional<OrderDetails> findByOrderNumberAndProductCode(Integer orderNumber, String productCode);

    @Query("SELECT od FROM OrderDetails od WHERE od.id.orderNumber = :orderNumber")
    List<OrderDetails> findByOrderNumber(Integer orderNumber);

    @Query("SELECT SUM(od.quantityOrdered * od.priceEach) " +
            "FROM OrderDetails od WHERE od.id.orderNumber = :orderNumber")
    Double findTotalSumByOrderNumber(Integer orderNumber);

    @Query("SELECT SUM(od.quantityOrdered * od.priceEach) " +
            "FROM OrderDetails od WHERE od.product.productCode = :productCode")
    Double findTotalSalesByProductCode(String productCode);

    @Query("SELECT SUM(od.quantityOrdered * od.priceEach) FROM OrderDetails od")
    Double findTotalSalesAllOrderDetails();
}