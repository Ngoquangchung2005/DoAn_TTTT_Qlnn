package com.company.internal_management.service;
import com.company.internal_management.model.CreatePost;
import com.company.internal_management.model.Employee;
import com.company.internal_management.repository.CreatePostRepo;
import com.company.internal_management.repository.EmployeeRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HrService {
    @Autowired
    private EmployeeRepo employeeRepo;

    @Autowired
    private CreatePostRepo createPostRepo;

    public Employee addEmployee(Employee employee) {
        Employee save = employeeRepo.save(employee);
        return save;
    }

    public List<Employee> getAllEmployees() {
        List<Employee> findAll = employeeRepo.findAll();
        return findAll;
    }

    public CreatePost addPost(CreatePost createPost) {
        CreatePost save = createPostRepo.save(createPost);
        return save;
    }
}
