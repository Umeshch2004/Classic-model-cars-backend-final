package com.capgemini.classicmodelbusiness.repository;

import com.capgemini.classicmodelbusiness.entity.ProductLine;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IProductLineRepository extends JpaRepository<ProductLine, String> {
}
