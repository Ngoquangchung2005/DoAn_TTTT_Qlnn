package com.company.internal_management.controller;

import com.company.internal_management.model.Contract;
import com.company.internal_management.model.Employee;
import com.company.internal_management.repository.ContractRepo;
import com.company.internal_management.repository.EmployeeRepo;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class ContractController {

    private final ContractRepo contractRepo;
    private final EmployeeRepo employeeRepo;

    public ContractController(ContractRepo contractRepo, EmployeeRepo employeeRepo) {
        this.contractRepo = contractRepo;
        this.employeeRepo = employeeRepo;
    }

    // Hiển thị danh sách hợp đồng
    @GetMapping("/contractlist")
    public String listContracts(Model model) {
        List<Contract> contracts = contractRepo.findAll();
        model.addAttribute("contracts", contracts);
        return "contract-list";
    }

    // Hiển thị form thêm hợp đồng
    @GetMapping("/contractform")
    public String showForm(Model model) {
        model.addAttribute("contract", new Contract());
        model.addAttribute("employees", employeeRepo.findAll());
        return "contract-form";
    }

    // Lưu hợp đồng
    @PostMapping("/contractsave")
    public String saveContract(@ModelAttribute Contract contract,
                               @RequestParam("employeeId") Integer employeeId) {
        Employee employee = employeeRepo.findById(employeeId).orElse(null);
        contract.setEmployee(employee);
        contractRepo.save(contract);
        return "redirect:/contractlist";
    }



//    // Hiển thị form sửa
//    @GetMapping("/contractedit/{id}")
//    public String editContract(@PathVariable int id, Model model) {
//        Contract contract = contractRepo.findById(id)
//                .orElseThrow(() -> new IllegalArgumentException("Invalid contract Id:" + id));
//        model.addAttribute("contract", contract);
//        model.addAttribute("employees", employeeRepo.findAll());
//        return "contractform";
//    }

    //Xóa đúng
    @GetMapping("/deleteContract-byId")
    public String deleteContractById(@RequestParam("id") int id) {
        contractRepo.deleteById(id);
        return "redirect:/contractlist";
    }
    // Hiển thị form sửa hợp đồng
    @GetMapping("/contract-edit")
    public String editContract(@RequestParam("id") int id, Model model) {
        Contract contract = contractRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hợp đồng"));
        List<Employee> employees = employeeRepo.findAll();
        model.addAttribute("contract", contract);
        model.addAttribute("employees", employees);
        return "contract-edit";
    }

    // Xử lý cập nhật hợp đồng
    @PostMapping("/contract-edit")
    public String updateContract(@RequestParam("id") int id,
                                 @RequestParam("employeeId") int employeeId,
                                 @RequestParam("contractType") String contractType,
                                 @RequestParam("startDate") String startDate,
                                 @RequestParam("endDate") String endDate,
                                 @RequestParam("salary") double salary) {

        Employee employee = employeeRepo.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhân viên"));

        Contract contract = contractRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hợp đồng"));
        contract.setEmployee(employee);
        contract.setContractType(contractType);
        contract.setStartDate(startDate);
        contract.setEndDate(endDate);
        contract.setSalary(salary);

        contractRepo.save(contract);

        return "redirect:/contractlist";
    }

}
