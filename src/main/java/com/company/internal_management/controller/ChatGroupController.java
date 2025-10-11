package com.company.internal_management.controller;

import com.company.internal_management.model.ChatGroup;
import com.company.internal_management.repository.ChatGroupRepo;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/group-chat")
public class ChatGroupController {

    @Autowired
    private ChatGroupRepo chatGroupRepo;

    @PostMapping("/send-message")
    @ResponseBody
    public String sendMessage(@RequestParam("message") String message, HttpSession session) {
        Object uid = session.getAttribute("userId");
        Object uname = session.getAttribute("name");
        Object role = session.getAttribute("desg");

        if (uid == null || uname == null || role == null || message.trim().isEmpty()) {
            return "ERROR";
        }

        ChatGroup chat = new ChatGroup();
        chat.setSenderId((Integer) uid);
        chat.setSenderName((String) uname);
        chat.setSenderRole((String) role);
        chat.setMessage(message);
        chat.setTimestamp(LocalDateTime.now());

        chatGroupRepo.save(chat);
        return "OK";
    }
    @GetMapping("/load-messages")
    @ResponseBody
    public List<Map<String, Object>> loadMessages() {
        List<ChatGroup> messages = chatGroupRepo.findAllByOrderByTimestampAsc();
        List<Map<String, Object>> result = new ArrayList<>();
        for (ChatGroup m : messages) {
            Map<String, Object> item = new HashMap<>();
            item.put("senderId", m.getSenderId());
            item.put("name", m.getSenderName());
            item.put("role", m.getSenderRole());
            item.put("message", m.getMessage());
            item.put("timestamp", m.getTimestamp().toString());
            result.add(item);
        }
        return result;
    }


}
