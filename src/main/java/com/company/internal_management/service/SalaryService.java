package com.company.internal_management.service;

import com.company.internal_management.model.Salary;
import com.company.internal_management.repository.SalaryRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SalaryService {

    @Autowired
    private SalaryRepo salaryRepo;

    public Salary saveSalary(Salary salary) {
        return salaryRepo.save(salary);
    }

    public List<Salary> getAllSalaries() {
        return salaryRepo.findAll();
    }
    public void deleteSalary(int id) {
        salaryRepo.deleteById(id);
    }
    public Optional<Salary> getSalaryById(int id) {
        return salaryRepo.findById(id);
    }



}
