package com.company.internal_management.service;

import com.company.internal_management.model.ActivityLog;
import com.company.internal_management.repository.ActivityLogRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ActivityLogService {

    @Autowired
    private ActivityLogRepo activityLogRepo;

    public void logActivity(String username, String action, String details) {
        activityLogRepo.save(new ActivityLog(username, action, details));
    }

    public List<ActivityLog> getAllLogs() {
        return activityLogRepo.findAllByOrderByTimestampDesc();
    }
}