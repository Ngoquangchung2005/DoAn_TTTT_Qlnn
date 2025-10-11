package com.company.internal_management.controller;

import com.company.internal_management.model.*;
import com.company.internal_management.repository.*;
import com.company.internal_management.service.EmailService;
import com.company.internal_management.service.HrService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import java.util.Map; // Thêm import này nếu chưa có
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDate;
import java.util.*;

@Controller
public class HrController {
    @Autowired
    private  EmployeeRepo employeeRepo;
    @Autowired
    private HrService service;

    @Autowired
    private CreatePostRepo createPostRepo;

    @Autowired
    private ComposeRepo composeRepo;

    @Autowired
    private EmailService emailService;

    @Autowired
    private SalaryRepo salaryRepo;

    @Autowired
    private ContractRepo contractRepo;




    public HrController(EmployeeRepo employeeRepo) {
        this.employeeRepo = employeeRepo;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }


    @GetMapping("/api/department-stats")
    @ResponseBody // để trả về JSON thay vì một trang HTML
    public Map<String, Long> getDepartmentStats() {
        Map<String, Long> departmentCounts = new HashMap<>();
        departmentCounts.put("Development", employeeRepo.countByDepartment("Development"));
        departmentCounts.put("QA Testing", employeeRepo.countByDepartment("QA Testing"));
        departmentCounts.put("Networking", employeeRepo.countByDepartment("Networking"));
        departmentCounts.put("HR Team", employeeRepo.countByDepartment("HR Team"));
        departmentCounts.put("Security", employeeRepo.countByDepartment("Security"));
        departmentCounts.put("Seals Market", employeeRepo.countByDepartment("Seals Market"));
        return departmentCounts;
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordForm() {
        return "forgot-password"; // để hiển thị form
    }

    @PostMapping("/forgot-password")
    public String forgotPassword(@RequestParam("username") String username,
                                 @RequestParam("comment") String comment,
                                 Model model) {
        try {
            if (username.length() < 4) {
                model.addAttribute("error", true);
                model.addAttribute("message", "Username không hợp lệ");
                return "forgot-password";
            }

            String emId = username.substring(3);
            Employee employee = employeeRepo.findById(Integer.parseInt(emId)).orElse(null);

            if (employee != null) {
                String subject = "Password Recovery Request";
                String body = "Dear " + employee.getEmployeeName() + ",\n\n"
                        + "We have received your password recovery request.\n"
                        + "Your current password is: " + employee.getPassword() + "\n\n"
                        + "Comment: " + comment + "\n\n"
                        + "Please contact admin if you did not request this.";

                emailService.sendPasswordRecoveryEmail(employee.getEmail(), subject, body);

                model.addAttribute("message", "Đã gửi email khôi phục mật khẩu đến " + employee.getEmail());
                model.addAttribute("error", false);
            } else {
                model.addAttribute("error", true);
                model.addAttribute("message", "Không tìm thấy người dùng");
            }

        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", true);
            model.addAttribute("message", "Lỗi trong quá trình gửi mail");
        }

        return "forgot-password";
    }


    @PostMapping("/home")
    public String login(@RequestParam("username") String username,
                        @RequestParam("password") String password,
                        Model model,
                        HttpSession session) {
        try {
            // Kiểm tra độ dài username
            if (username.length() < 4) {
                model.addAttribute("error", true);
                model.addAttribute("message", "Username không hợp lệ");
                return "login";
            }

            // Lấy ID từ username (VD: "EMP123" => "123")
            String idPart = username.substring(3);
            int employeeId = Integer.parseInt(idPart);

            // Tìm nhân viên theo ID và mật khẩu
            Employee employee = employeeRepo.findByIdAndPassword(employeeId, password);

            if (employee == null) {
                model.addAttribute("error", true);
                model.addAttribute("message", "Sai thông tin đăng nhập");
                return "login";
            }

            // Lưu thông tin vào session
            session.setAttribute("userId", employeeId);
            session.setAttribute("name", employee.getEmployeeName());
            session.setAttribute("desg", employee.getDesignation());

            // Phân quyền theo vai trò
            if ("USER".equals(employee.getRole())) {
                return "redirect:/user-dashboard";

            } else if ("ADMIN".equals(employee.getRole())) {
                List<Compose> list = composeRepo.findAll();

                for (Compose item : list) {
                    int parentId = item.getParentid();
                    Optional<Employee> parent = employeeRepo.findById(parentId);
                    parent.ifPresent(p -> item.setPosition(p.getDesignation()));
                }

                model.addAttribute("statusList", list);
                return "redirect:/dash-board";

            } else {
                // Trường hợp role không hợp lệ
                return "redirect:/login";
            }

        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", true);
            model.addAttribute("message", "Lỗi hệ thống hoặc dữ liệu không hợp lệ");
            return "login";
        }
    }


    @GetMapping("/dash-board")
    public String dashBoard(Model model) {

        List<Compose> findAll = composeRepo.findAll();
//HienThiThongBaoCacUser
        findAll.stream()
                .forEach(k -> {
                    int id=k.getParentid();
                    String designation = employeeRepo.findById(id).get().getDesignation();
                    k.setPosition(designation);
                });
        model.addAttribute("statusList", findAll);//đưa dữ liệu sang view

// Đếm theo phòng ban
        model.addAttribute("developmentCount", employeeRepo.countByDepartment("Development"));
        model.addAttribute("qaCount", employeeRepo.countByDepartment("QA Testing"));
        model.addAttribute("networkCount", employeeRepo.countByDepartment("Networking"));
        model.addAttribute("hrCount", employeeRepo.countByDepartment("HR Team"));
        model.addAttribute("securityCount", employeeRepo.countByDepartment("Security"));
        model.addAttribute("sealsCount", employeeRepo.countByDepartment("Seals Market"));

        // Đếm theo trạng thái
        model.addAttribute("pendingCount", composeRepo.countByStatus("PENDING"));
        model.addAttribute("approveCount", composeRepo.countByStatus("APPROVE"));
        model.addAttribute("canceledCount", composeRepo.countByStatus("CANCELED"));
        model.addAttribute("deniedCount", composeRepo.countByStatus("DENIED"));
        model.addAttribute("allCount", composeRepo.countAll());
        model.addAttribute("remainderCount", composeRepo.countByStatus("REMAINDER"));


        // Lấy danh sách nhân viên có sinh nhật sắp tới
        List<Employee> allEmployees = employeeRepo.findAll();
        List<Employee> upcomingBirthdays = allEmployees.stream()
                .filter(e -> {
                    try {
                        LocalDate birthday = LocalDate.parse(e.getDateOfBirth());  // Chuyển chuỗi "yyyy-MM-dd" sang LocalDate
                        LocalDate today = LocalDate.now();

                        // so sánh ngày và tháng (bỏ qua năm)
                        return birthday.getMonth() == today.getMonth()
                                && birthday.getDayOfMonth() >= today.getDayOfMonth()
                                && birthday.getDayOfMonth() <= today.plusDays(7).getDayOfMonth();
                    } catch (Exception ex) {
                        return false;
                    }
                })
                .toList();

        // hợp đồng sắp hết hạn trong 7 ngay toi
        List<Contract> expiringContracts = contractRepo.findContractsExpiringSoon();
        // hợp đồng đã hết hạn
        List<Contract> expiredContracts = contractRepo.findExpiredContracts();
        model.addAttribute("expiringContracts", expiringContracts);
        model.addAttribute("expiredContracts", expiredContracts);
        model.addAttribute("birthdays", upcomingBirthdays);
        return "dash-board";

    }
    @GetMapping("/add-employee")
public String addEmployee() {
        return "add-employee";
}
@GetMapping("/all-employee")
public String allEmployees(Model model) {
    List<Employee> allEmployee = service.getAllEmployees();
    model.addAttribute("allEmployee", allEmployee);
        return "all-employee";
}
@GetMapping("/create-post")
public String createPost(Model model) {

        List<CreatePost> findAll = createPostRepo.findAll();
        model.addAttribute("post", findAll);

        return "create-post";
}
@GetMapping("/status")
public String status(Model model){
        List<Compose> findAll = composeRepo.findAll();

        findAll.stream()
                .forEach(k -> {
           int id=k.getParentid();
          String designation = employeeRepo.findById(id).get().getDesignation();
          k.setPosition(designation);
        });
        model.addAttribute("statusList", findAll);

        return "status";
}

    @GetMapping("/my-profile")
    public String myProfile(HttpSession session,Model model) {
        Object attribute = session.getAttribute("userId");
        int userId = Integer.parseInt(attribute.toString());

        Employee employee = employeeRepo.findById(userId).get();
        model.addAttribute("employee", employee);

        System.out.println(attribute);
        return "my-profile";
    }

    @GetMapping("/setting")
    public String setting(){

        return "setting";
    }

    @PostMapping("/save-employee")
    public String saveEmployee ( @ModelAttribute Employee employee, BindingResult result,Model model) {

        Employee save = service.addEmployee(employee);
      return "redirect:/all-employee";

    }

    @PostMapping("/save-post")
    public String savePost (@ModelAttribute CreatePost createPost) {

        createPost.setAddedDate(new Date().toString());
        CreatePost addPost=service.addPost(createPost);
        return "redirect:/create-post";
    }
    // Xóa bài viết
    @GetMapping("/delete-post/{id}")
    public String deletePost(@PathVariable("id") int id) {
        createPostRepo.deleteById(id);
        return "redirect:/create-post";
    }
@PostMapping("/update-password")
public String updatePassword(@RequestParam("password") String password,@RequestParam("newPassword1") String newPassword1,@RequestParam("newPassword2") String newPassword2 ,HttpSession session,Model model) {
    Object attribute = session.getAttribute("userId");
    int userId = Integer.parseInt(attribute.toString());

    Employee employee = employeeRepo.findByIdAndPassword(userId, password);
        if( employee !=null && newPassword1.equals(newPassword2)) {

            employee.setPassword(newPassword2);
            employeeRepo.save(employee);
            model.addAttribute("error", false);

        }else{
            model.addAttribute("error", true);
            return "setting";
        }
     return "redirect:/login";
}

@GetMapping("/edit-record")
    public String editRecord(@RequestParam("id") int id,Model model) {
        Employee employee = employeeRepo.findById(id).get();
        model.addAttribute("employee", employee);
        return "edit-record";
}

@GetMapping("/user-edit")
    public String userEdit(@RequestParam("id") int id,Model model) {
        Employee employee = employeeRepo.findById(id).get();
        model.addAttribute("employee", employee);
        return "user-edit";
    }

@PostMapping("/edit-employee")
    public String updateRecord (@ModelAttribute Employee employee) {

        int id = employee.getId();

        Employee getEmp = employeeRepo.findById(id).get();

        if(getEmp != null) {
            employeeRepo.save(employee);
        }
        return "redirect:/all-employee";
}
    @PostMapping("/edit-user")
    public String updateUser (@ModelAttribute Employee employee) {

        int id = employee.getId();

        Employee getEmp = employeeRepo.findById(id).get();

        if(getEmp != null) {
            employeeRepo.save(employee);
        }
        return "redirect:/user-profile";
    }

@GetMapping("/deleteRecord-byId")
    public String deleteRecordById(@RequestParam("id") int id) {
        employeeRepo.deleteById(id);
        return "redirect:/all-employee";
}

@GetMapping("/user-dashboard")
    public String userDashboard(Model model,HttpSession session) {

        Object attribute = session.getAttribute("userId");
        int userId = Integer.parseInt(attribute.toString());

    List<Compose> findAll = composeRepo.findByparentid(userId);

    findAll.stream()
            .forEach(k -> {
                int id=k.getParentid();
                String designation = employeeRepo.findById(id).get().getDesignation();
                k.setPosition(designation);
            });
    model.addAttribute("statusList", findAll);
    // Đếm theo phòng ban
    model.addAttribute("developmentCount", employeeRepo.countByDepartment("Development"));
    model.addAttribute("qaCount", employeeRepo.countByDepartment("QA Testing"));
    model.addAttribute("networkCount", employeeRepo.countByDepartment("Networking"));
    model.addAttribute("hrCount", employeeRepo.countByDepartment("HR Team"));
    model.addAttribute("securityCount", employeeRepo.countByDepartment("Security"));
    model.addAttribute("sealsCount", employeeRepo.countByDepartment("Seals Market"));

    // Đếm theo trạng thái
    model.addAttribute("pendingCount", composeRepo.countByStatus("PENDING"));
    model.addAttribute("approveCount", composeRepo.countByStatus("APPROVE"));
    model.addAttribute("canceledCount", composeRepo.countByStatus("CANCELED"));
    model.addAttribute("deniedCount", composeRepo.countByStatus("DENIED"));
    model.addAttribute("allCount", composeRepo.countAll());
    model.addAttribute("remainderCount", composeRepo.countByStatus("REMAINDER"));


    // Lấy danh sách nhân viên có sinh nhật sắp tới
    List<Employee> allEmployees = employeeRepo.findAll();
    List<Employee> upcomingBirthdays = allEmployees.stream()
            .filter(e -> {
                try {
                    LocalDate birthday = LocalDate.parse(e.getDateOfBirth()); // dạng: yyyy-MM-dd
                    LocalDate today = LocalDate.now();

                    // so sánh ngày và tháng (bỏ qua năm)
                    return birthday.getMonth() == today.getMonth()
                            && birthday.getDayOfMonth() >= today.getDayOfMonth()
                            && birthday.getDayOfMonth() <= today.plusDays(7).getDayOfMonth();
                } catch (Exception ex) {
                    return false;
                }
            })
            .toList();

// Lấy danh sách thông báo (CreatePost) để hiện cho user
    List<CreatePost> announcements = createPostRepo.findAll();
    model.addAttribute("announcements", announcements);



    model.addAttribute("birthdays", upcomingBirthdays);
        return "user-dash-board";

}

    @GetMapping("/user-profile")
    public String userProfile(HttpSession session,Model model) {
        Object attribute = session.getAttribute("userId");
        int userId = Integer.parseInt(attribute.toString());

        Employee employee = employeeRepo.findById(userId).get();
        model.addAttribute("employee", employee);

        System.out.println(attribute);
        return "user-profile";
    }

    @GetMapping("user-setting")
    public String userSetting() {
        return "user-setting";
    }

@GetMapping("/user-compose")
    public String userCompose() {
        return "user-compose";
}
@PostMapping("/compose")
public String addCompose (@RequestParam("subject") String subject,@RequestParam("text") String text,HttpSession session) {
     try {
         Object attribute = session.getAttribute("userId");
         int userId = Integer.parseInt(attribute.toString());

         Employee employee = employeeRepo.findById(userId).get();
         Compose com = new Compose();
         com.setEmpName(employee.getEmployeeName());
         com.setSubject(subject);
         com.setText(text);
         com.setParentid(userId);
         com.setAddedDate(new Date().toString());
         com.setStatus("PENDING");

         Compose save = composeRepo.save(com);
     }catch (Exception e) {
         e.printStackTrace();
     }
        return "redirect:/user-compose";
}

@GetMapping("/approve-byId")
    public String approveById(@RequestParam("id") int id,@RequestParam("type") String type,HttpSession session) {
        Compose compose = composeRepo.findById(id).get();
        compose.setStatus(type);
        composeRepo.save(compose);
        return "redirect:/status";
}

    @GetMapping("/current-user")
    public Map<String, Object> getCurrentUser(HttpSession session) {
        Map<String, Object> user = new HashMap<>();
        user.put("id", session.getAttribute("userId"));
        user.put("name", session.getAttribute("name"));
        user.put("role", session.getAttribute("role"));
        return user;
    }
   




}
