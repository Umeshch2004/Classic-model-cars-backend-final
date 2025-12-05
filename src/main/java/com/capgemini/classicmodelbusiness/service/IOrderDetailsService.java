package com.capgemini.classicmodelbusiness.service;

import com.capgemini.classicmodelbusiness.dto.OrderDetailsDTO;
import java.util.List;

public interface IOrderDetailsService {
    void addOrderDetails(OrderDetailsDTO orderDetailsDTO);
    OrderDetailsDTO getOrderDetails(Integer orderNumber, String productCode);
    List<OrderDetailsDTO> getOrderDetailsByOrderNumber(Integer orderNumber);
    List<OrderDetailsDTO> getAllOrderDetails();
    Double getTotalOrderAmountByOrderNumber(Integer orderNumber);
    Double getTotalSalesAllOrderDetails();
}

