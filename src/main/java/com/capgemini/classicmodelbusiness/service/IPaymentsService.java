package com.capgemini.classicmodelbusiness.service;

import com.capgemini.classicmodelbusiness.dto.CustomersDTO;
import com.capgemini.classicmodelbusiness.dto.OrdersDTO;
import com.capgemini.classicmodelbusiness.dto.PaymentsDTO;
import com.capgemini.classicmodelbusiness.dto.ProductDTO;
import com.capgemini.classicmodelbusiness.entity.Payments;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface IPaymentsService {


    PaymentsDTO addPayment(PaymentsDTO payment);
    PaymentsDTO updatePayment(String checkNumber, PaymentsDTO payment);
    void deletePayment(String checkNumber);
    PaymentsDTO getPaymentByCheckNumber(String checkNumber);


    List<PaymentsDTO> getAllPayments();
    List<PaymentsDTO> getPaymentsByCustomerNumber(Integer customerNumber);
    List<PaymentsDTO> getPaymentsByAmountGreaterThan(BigDecimal amount);
    List<PaymentsDTO> getPaymentsByAmountLessThan(BigDecimal amount);
    List<PaymentsDTO> getPaymentsByAmountBetween(BigDecimal minAmount, BigDecimal maxAmount);
    List<PaymentsDTO> getPaymentsByDate(LocalDate paymentDate);
    List<PaymentsDTO> getPaymentsByDateRange(LocalDate startDate, LocalDate endDate);

    PaymentsDTO updateCheckNumberByCustomerNumber(Integer customerNumber, String newCheckNumber);
    List<PaymentsDTO> getPaymentsByCheckNumber(String checkNumber);
    List<CustomersDTO> getCustomersByPaymentDateRange(String startDate, String endDate);
    boolean updatePaymentAmount(String checkNumber, BigDecimal amount);
    OrdersDTO getOrderByOrderNumber(int orderNumber);
    List<OrdersDTO> getOrdersByOrderDate(LocalDate orderDate);
    List<OrdersDTO> getOrdersByShippedDate(LocalDate shippedDate);
    List<ProductDTO> getProductsByOrderNumber(int orderNumber);

    CustomersDTO getCustomerByCheckNumber(String checkNumber);

    CustomersDTO getCustomerByMaxPaymentAmount();

    Payments addPayment(Payments payment);
    List<Payments> getPaymentsByPaymentDate(LocalDate paymentDate);
    BigDecimal getTotalAmountByCustomer(Integer customerNumber);
}
