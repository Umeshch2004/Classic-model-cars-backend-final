package com.capgemini.classicmodelbusiness.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.math.BigDecimal;

@Entity
@Table(name = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Payments {

    @Id
    @Column(name = "checkNumber", length = 50)
    private String checkNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customerNumber", nullable = false)
    private Customers customer;

    @Column(name = "paymentDate", nullable = false)
    private LocalDate paymentDate;

    // Use DECIMAL column to support precision/scale
    @Column(name = "amount", columnDefinition = "DECIMAL(10,2)", nullable = false)
    private BigDecimal amount;


}
