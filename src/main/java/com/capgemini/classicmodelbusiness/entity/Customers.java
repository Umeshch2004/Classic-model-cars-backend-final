package com.capgemini.classicmodelbusiness.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
@Entity
@Table(name = "customers")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Customers {
    @Id
    @Column(name = "customerNumber")
    private Integer customerNumber;

    @Column(length = 50, nullable = false)
    private String customerName;

    @Column(length = 50)
    private String contactLastName;

    @Column(length = 50)
    private String contactFirstName;

    @Column(length = 50)
    private String phone;

    @Column(length = 50)
    private String addressLine1;

    @Column(length = 50)
    private String addressLine2;

    @Column(length = 50)
    private String city;

    @Column(length = 50)
    private String state;

    @Column(length = 15)
    private String postalCode;

    @Column(length = 50)
    private String country;

    // Use explicit DECIMAL column definition to ensure scale/precision are applied
    @Column(name = "creditLimit", columnDefinition = "DECIMAL(10,2)")
    private BigDecimal creditLimit;

    @OneToMany(mappedBy = "customer",cascade = CascadeType.ALL,fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<Orders> orders;

    @OneToMany(mappedBy = "customer")
    @JsonManagedReference
    private List<Payments> payments;

    @ManyToOne
    @JoinColumn(name="salesRepEmployeeNumber")
    private Employee salesRepEmployee;
}