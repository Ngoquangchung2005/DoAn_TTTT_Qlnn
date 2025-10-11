package com.company.internal_management.repository;

import com.company.internal_management.model.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ActivityLogRepo extends JpaRepository<ActivityLog, Long> {
    // Sắp xếp log theo thời gian mới nhất
    List<ActivityLog> findAllByOrderByTimestampDesc();
}