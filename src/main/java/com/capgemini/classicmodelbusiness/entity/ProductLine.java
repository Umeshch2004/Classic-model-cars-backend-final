package com.capgemini.classicmodelbusiness.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Entity
@Table(name = "productlines")
@Data // Generates getters, setters, toString, equals, hashCode
@NoArgsConstructor // Default constructor
@AllArgsConstructor
public class ProductLine {
    @Id
    @Column(length = 50)
    private String productLine;

    @Column(length = 4000)
    private String textDescription;

    @Lob
    private String htmlDescription;

    @Lob
    private byte[] image;

    @OneToMany(mappedBy = "productLine", cascade = CascadeType.ALL)
    private List<Product> products;
}
