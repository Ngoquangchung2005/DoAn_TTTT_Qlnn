package com.company.internal_management.controller;

import com.company.internal_management.model.Employee;
import com.company.internal_management.model.Salary;
import com.company.internal_management.repository.SalaryRepo;
import com.company.internal_management.service.SalaryService;
import com.company.internal_management.repository.EmployeeRepo;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Controller
public class SalaryController {

    @Autowired
    private EmployeeRepo employeeRepo;

    @Autowired
    private SalaryService salaryService;

    @Autowired
    private SalaryRepo salaryRepo;



    @GetMapping("/salaryform")
    public String showSalaryForm(Model model) {
        List<Employee> employees = employeeRepo.findAll();
        model.addAttribute("employees", employees);
        return "salary-form";
    }

    @PostMapping("/salarycalculate")
    public String calculateSalary(@RequestParam("employeeId") int employeeId,
                                  @RequestParam("leaveDays") int leaveDays,
                                  @RequestParam("bonus") double bonus,
                                  @RequestParam("month") String month) {

        Optional<Employee> optional = employeeRepo.findById(employeeId);
        if (optional.isPresent()) {
            Employee employee = optional.get();
            double baseSalary = employee.getSalary();
            double penaltyPerDay = 100;
            double totalSalary = baseSalary - (leaveDays * penaltyPerDay) + bonus;

            Salary salary = new Salary();
            salary.setEmployeeId(employeeId);
            salary.setLeaveDays(leaveDays);
            salary.setBonus(bonus);
            salary.setTotalSalary(totalSalary);
            salary.setMonth(month);

            salaryService.saveSalary(salary);
        }
        return "redirect:/salarylist";
    }

    @GetMapping("/salarylist")
    public String showCalculatedSalaries(Model model) {
        List<Salary> salaries = salaryService.getAllSalaries();
        List<Employee> employees = employeeRepo.findAll();
        model.addAttribute("salaries", salaries);
        model.addAttribute("employees", employees);
        return "salary-list";
    }



    //Xóa đúng
    @GetMapping("/deleteSalary-byId")
    public String deleteSalaryById(@RequestParam("id") int id) {
        salaryRepo.deleteById(id);
        return "redirect:/salarylist";
    }

    @GetMapping("/salary-edit")
    public String editSalary(@RequestParam("id") int id, Model model) {
        Salary salary = salaryRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bảng lương"));
        List<Employee> employees = employeeRepo.findAll();
        model.addAttribute("salary", salary);
        model.addAttribute("employees", employees);
        return "salary-edit";
    }

    @PostMapping("/salary-edit")
    public String updateSalary(@RequestParam("id") int id,
                               @RequestParam("employeeId") int employeeId,
                               @RequestParam("leaveDays") int leaveDays,
                               @RequestParam("bonus") double bonus,
                               @RequestParam("month") String month) {

        Employee employee = employeeRepo.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhân viên"));
        double baseSalary = employee.getSalary();
        double penaltyPerDay = 100;
        double totalSalary = baseSalary - (leaveDays * penaltyPerDay) + bonus;

        Salary salary = salaryRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bảng lương"));
        salary.setEmployeeId(employeeId);
        salary.setLeaveDays(leaveDays);
        salary.setBonus(bonus);
        salary.setTotalSalary(totalSalary);
        salary.setMonth(month);

        salaryService.saveSalary(salary);

        return "redirect:/salarylist";
    }
    @GetMapping("/my-salary")
    public String mySalary(HttpSession session, Model model) {
        Object attribute = session.getAttribute("userId");
        if (attribute == null) {
            return "redirect:/login";
        }

        int userId = Integer.parseInt(attribute.toString());

        // Lấy danh sách lương của nhân viên này
        List<Salary> mySalaries = salaryRepo.findByEmployeeId(userId);

        // Lấy thông tin nhân viên này (để hiển thị tên và email)
        List<Employee> employees = employeeRepo.findAll();

        model.addAttribute("salaries", mySalaries);
        model.addAttribute("employees", employees);

        return "my-salary";
    }









}
