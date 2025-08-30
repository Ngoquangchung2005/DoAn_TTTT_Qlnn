package com.company.internal_management.repository;

import com.company.internal_management.model.Salary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SalaryRepo extends JpaRepository<Salary, Integer> {
    Optional<Salary> findByEmployeeIdAndMonth(int employeeId, String month);


    List<Salary> findByEmployeeId(int employeeId);

}
