package com.company.internal_management.repository;
import com.company.internal_management.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmployeeRepo extends JpaRepository<Employee, Integer> {
    public Employee findByIdAndPassword(int  empId, String password);
    long countByDepartment(String department);

}

