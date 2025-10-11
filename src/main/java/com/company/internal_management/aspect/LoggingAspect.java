package com.company.internal_management.aspect;

import com.company.internal_management.model.Employee;
import com.company.internal_management.service.ActivityLogService;
import jakarta.servlet.http.HttpSession;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
public class LoggingAspect {

    @Autowired
    private ActivityLogService activityLogService;

    // Lấy session để biết user nào đang đăng nhập
    private HttpSession getSession() {
        ServletRequestAttributes attr = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
        return attr.getRequest().getSession(false); // false: không tạo session mới nếu chưa có
    }

    // Ghi log sau khi thêm/sửa nhân viên thành công
    @AfterReturning(pointcut = "execution(* com.company.internal_management.controller.HrController.saveEmployee(..)) || execution(* com.company.internal_management.controller.HrController.updateRecord(..))", returning = "result")
    public void logSaveOrUpdateEmployee(JoinPoint joinPoint, Object result) {
        HttpSession session = getSession();
        if (session != null && session.getAttribute("name") != null) {
            String username = (String) session.getAttribute("name");

            // Lấy thông tin employee từ arguments của method
            Object[] args = joinPoint.getArgs();
            Employee employee = (Employee) args[0];

            String action = employee.getId() != null ? "Cập nhật nhân viên" : "Thêm mới nhân viên";
            String details = String.format("Thực hiện hành động '%s' cho nhân viên: %s (ID: %d)", action, employee.getEmployeeName(), employee.getId());

            activityLogService.logActivity(username, action, details);
        }
    }

    // Ghi log sau khi xóa nhân viên
    @AfterReturning("execution(* com.company.internal_management.controller.HrController.deleteRecordById(..))")
    public void logDeleteEmployee(JoinPoint joinPoint) {
        HttpSession session = getSession();
        if (session != null && session.getAttribute("name") != null) {
            String username = (String) session.getAttribute("name");
            int employeeId = (int) joinPoint.getArgs()[0];

            String details = "Xóa nhân viên có ID: " + employeeId;
            activityLogService.logActivity(username, "Xóa nhân viên", details);
        }
    }

    // Ghi log sau khi tính lương
    @AfterReturning("execution(* com.company.internal_management.controller.SalaryController.calculateSalary(..))")
    public void logCalculateSalary(JoinPoint joinPoint) {
        HttpSession session = getSession();
        if (session != null && session.getAttribute("name") != null) {
            String username = (String) session.getAttribute("name");
            Object[] args = joinPoint.getArgs();
            int employeeId = (int) args[0];
            String month = (String) args[3];

            String details = String.format("Tính lương cho nhân viên ID %d vào tháng %s", employeeId, month);
            activityLogService.logActivity(username, "Tính lương", details);
        }
    }
}