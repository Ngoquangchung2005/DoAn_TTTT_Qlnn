package com.company.internal_management.repository;

import com.company.internal_management.model.ChatGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatGroupRepo extends JpaRepository<ChatGroup, Long> {

    List<ChatGroup> findAllByOrderByTimestampAsc();
}

