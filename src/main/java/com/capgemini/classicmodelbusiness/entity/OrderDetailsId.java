package com.capgemini.classicmodelbusiness.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;
@Data
@Embeddable
@AllArgsConstructor
@NoArgsConstructor
public class OrderDetailsId implements Serializable {
    private static final long serialVersionUID = 1L;
    @Column(name = "productCode")
    private String productCode;
    @Column(name="orderNumber")
    private Integer orderNumber;


}
