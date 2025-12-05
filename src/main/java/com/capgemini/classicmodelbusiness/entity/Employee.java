package com.capgemini.classicmodelbusiness.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
    @Table(name = "employees")
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public class Employee {

        @Id
        @Column(name = "employeeNumber")
        private Integer employeeNumber;

        @Column(name = "lastName", nullable = false, length = 50)
        private String lastName;

        @Column(name = "firstName", nullable = false, length = 50)
        private String firstName;

        @Column(name = "extension", length = 10)
        private String extension;

        @Column(name = "email", length = 100)
        private String email;

        // Relationship with Office
        @ManyToOne
        @JoinColumn(name = "officeCode", nullable = false)
        private Office office;

        // Self-referencing relationship for reportsTo
        @ManyToOne
        @JoinColumn(name = "reportsTo")
        private Employee reportsTo;

        @Column(name = "jobTitle", length = 50)
        private String jobTitle;
    }
