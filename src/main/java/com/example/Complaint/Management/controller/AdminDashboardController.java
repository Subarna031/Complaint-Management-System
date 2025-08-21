package com.example.Complaint.Management.controller;

import com.example.Complaint.Management.model.Complaint;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class AdminDashboardController {
    @GetMapping("/UserList")
    public String UserList(){
        return "UserList";
    }

}
