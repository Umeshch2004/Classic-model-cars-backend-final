package com.capgemini.classicmodelbusiness.dto;
import com.capgemini.classicmodelbusiness.dto.OrdersDTO;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder   // ➕ Lombok Builder
public class CustomersDTO {
    private Integer customerNumber;
    private String customerName;
    private String contactLastName;
    private String contactFirstName;
    private String phone;
    @NotBlank
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String postalCode;
    private String country;
    private BigDecimal creditLimit;
    private Integer employeeNumber;
    private List<OrdersDTO> orders;
    private Integer salesRepEmployeeNumber;
}//package com.capgemini.classicmodelbusiness.dto;
//
//import jakarta.validation.constraints.NotBlank;
//import lombok.*;
//
//import java.math.BigDecimal;
//import java.util.List;
//
//@Data
//@Setter
//@Getter
//@AllArgsConstructor
//@NoArgsConstructor
//public class CustomersDTO {
//    private Integer customerNumber;
//    private String customerName;
//    private String contactLastName;
//    private String contactFirstName;
//    private String phone;
//    @NotBlank
//    private String addressLine1;
//    private String addressLine2;
//    private String city;
//    private String state;
//    private String postalCode;
//    private String country;
//    private BigDecimal creditLimit;
//    private Integer employeeNumber;
//    private List<OrdersDTO> orders;
//    private Integer salesRepEmployeeNumber;
//
//}