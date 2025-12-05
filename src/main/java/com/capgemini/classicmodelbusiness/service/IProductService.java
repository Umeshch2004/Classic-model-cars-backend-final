package com.capgemini.classicmodelbusiness.service;

import com.capgemini.classicmodelbusiness.dto.OrdersDTO;
import com.capgemini.classicmodelbusiness.dto.ProductDTO;
import com.capgemini.classicmodelbusiness.entity.Product;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface IProductService {
    //List<ProductDTO> getAllProducts();
    ProductDTO getProductByCode(String productCode);
    ProductDTO saveProduct(ProductDTO productDto);

    // New methods for the endpoints
    ProductDTO getProductByName(String productName);
    List<ProductDTO> getProductsByVendor(String productVendor);
    Double getTotalSalesByProductCode(String productCode);
    ProductDTO updateProductVendor(String productCode, String productVendor);
    List<ProductDTO> getAllProducts();
    //ProductDTO updateProductScale(String productCode, String productScale);
    BigDecimal getTotalSaleByProductCode(String productCode);
    ProductDTO updateProductMsrp(String productCode, BigDecimal msrp);
    ProductDTO updateProductScale(String productCode, String productScale);
    List<ProductDTO> getProductsByScale(String productScale);


    OrdersDTO getOrderByOrderNumber(int orderNumber);
    List<OrdersDTO> getOrdersByOrderDate(LocalDate orderDate);
    List<OrdersDTO> getOrdersByShippedDate(LocalDate shippedDate);
    List<ProductDTO> getProductsByOrderNumber(int orderNumber);

    ProductDTO updateQuantityInStock(String productCode, int quantityInStock);

    Integer getTotalOrderedQuantityByProductCode(String productCode);

    ProductDTO updateProductName(String productCode, String productName);
    ProductDTO  updateBuyPrice(String productCode, double buyPrice);
}
