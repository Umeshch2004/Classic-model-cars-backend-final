package com.capgemini.classicmodelbusiness.repository;

import com.capgemini.classicmodelbusiness.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IEmployeeRepository extends JpaRepository<Employee, Integer> {

    List<Employee> findByLastName(String lastName);

    List<Employee> findByJobTitle(String jobTitle);

    List<Employee> findByOffice_OfficeCode(String officeCode);

    List<Employee> findByReportsTo_EmployeeNumber(Integer managerId);

    // Get employees by office city
    @Query("SELECT e FROM Employee e WHERE e.office.city = :city")
    List<Employee> findByOfficeCity(String city);
    Employee findByEmployeeNumber(Integer employeeNumber);

}


