package com.capgemini.classicmodelbusiness.repository;

import com.capgemini.classicmodelbusiness.entity.Office;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IOfficeRepository extends JpaRepository<Office, String> {

    // Custom query methods
    List<Office> findByCountry(String country);

    List<Office> findByCity(String city);

    List<Office> findByTerritory(String territory);
    Office findByOfficeCode(String officeCode);

    // ✅ Correct JPQL for Offices by Customer city
    @Query("SELECT DISTINCT o FROM Office o JOIN o.employees e JOIN Customers c WHERE c.salesRepEmployee.employeeNumber = e.employeeNumber AND c.city IN :cities")
    List<Office> findOfficesByCustomerCities(List<String> cities);


    List<Office> findByCityIn(List<String> cities);
}