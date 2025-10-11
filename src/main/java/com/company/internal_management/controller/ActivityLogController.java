package com.company.internal_management.controller;

import com.company.internal_management.service.ActivityLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ActivityLogController {

    @Autowired
    private ActivityLogService activityLogService;

    @GetMapping("/activity-log")
    public String showActivityLog(Model model) {
        model.addAttribute("logs", activityLogService.getAllLogs());
        return "activity-log";
    }
}