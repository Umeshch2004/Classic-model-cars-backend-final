package com.capgemini.classicmodelbusiness.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class PaymentsDTO {
    private String checkNumber;
    private Integer customerNumber;
    private LocalDate paymentDate;
    private BigDecimal amount;

}
