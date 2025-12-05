package com.capgemini.classicmodelbusiness.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;


@Entity
    @Table(name = "products")
    @Data // Generates getters, setters, toString, equals, hashCode
    @NoArgsConstructor // Default constructor
    @AllArgsConstructor // Constructor with all fields
    public class Product {

        @Id
        @Column(length = 15)
        private String productCode;

        @Column(length = 70, nullable = false)
        private String productName;

        @ManyToOne
        @JoinColumn(name = "productLine", nullable = false)
        private ProductLine productLine;

        @Column(length = 10)
        private String productScale;

        @Column(length = 50)
        private String productVendor;

        @Lob
        private String productDescription;

        private Integer quantityInStock;

        private BigDecimal buyPrice;

        private BigDecimal msrp;


}
