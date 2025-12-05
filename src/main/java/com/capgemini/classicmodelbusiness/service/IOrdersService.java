package com.capgemini.classicmodelbusiness.service;

import com.capgemini.classicmodelbusiness.dto.OrdersDTO;
import com.capgemini.classicmodelbusiness.dto.ProductDTO;

import java.time.LocalDate;
import java.util.List;

public interface IOrdersService {

    OrdersDTO addOrder(OrdersDTO ordersDTO);
    List<OrdersDTO> getOrdersByStatus(String status);

    OrdersDTO updateShippedDate(Integer orderNumber, LocalDate shippedDate);
    List<OrdersDTO> getOrdersByCustomerAndStatus(Integer customerNumber, String status);
    List<OrdersDTO> getShippedOrdersWithProducts();
    boolean updateOrderStatus(Integer orderNumber, String status);
    List<OrdersDTO> getOrdersByCustomerNumber(Integer customerNumber);

    OrdersDTO getOrderByOrderNumber(int orderNumber);
    List<OrdersDTO> getOrdersByOrderDate(LocalDate orderDate);
    List<OrdersDTO> getOrdersByShippedDate(LocalDate shippedDate);
    List<ProductDTO> getProductsByOrderNumber(int orderNumber);

    List<OrdersDTO> getAllOrders();

    List<OrdersDTO> getOrdersByRequiredDate(LocalDate requiredDate);

}

