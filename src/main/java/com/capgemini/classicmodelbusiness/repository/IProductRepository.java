package com.capgemini.classicmodelbusiness.repository;

import com.capgemini.classicmodelbusiness.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface IProductRepository extends JpaRepository<Product, String> {

    // Get product by product name
    Optional<Product> findByProductName(String productName);

    // Get all products by vendor
    List<Product> findByProductVendor(String productVendor);

    // Get total sales amount by product code (sum of quantityOrdered * priceEach)
    @Query("SELECT SUM(od.quantityOrdered * od.priceEach) FROM OrderDetails od WHERE od.product.productCode = :productCode")
    Double getTotalSalesByProductCode(String productCode);
    @Query("SELECT SUM(o.quantityOrdered * o.priceEach) " +
            "FROM OrderDetails o WHERE o.product.productCode = :productCode")
    BigDecimal findTotalSaleByProductCode(@Param("productCode") String productCode);

    @Query("SELECT SUM(od.quantityOrdered) FROM OrderDetails od WHERE od.product.productCode = :productCode")
    Integer getTotalOrderedQuantityByProductCode(@Param("productCode") String productCode);

    List<Product> findByProductScale(String productScale);
}
