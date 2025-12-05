package com.capgemini.classicmodelbusiness.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

    @Entity
    @Table(name = "offices")
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public class Office {

        @Id
        @Column(name = "officeCode", length = 10)
        private String officeCode;

        @Column(name = "city", nullable = false, length = 50)
        private String city;

        @Column(name = "phone", length = 50)
        private String phone;

        @Column(name = "addressLine1", length = 50)
        private String addressLine1;

        @Column(name = "addressLine2", length = 50)
        private String addressLine2;

        @Column(name = "state", length = 50)
        private String state;

        @Column(name = "country", length = 50)
        private String country;

        @Column(name = "postalCode", length = 15)
        private String postalCode;

        @Column(name = "territory", length = 10)
        private String territory;

        // One-to-Many relationship with Employees
        @OneToMany(mappedBy = "office", cascade = CascadeType.ALL)
        private List<Employee> employees;
    }
