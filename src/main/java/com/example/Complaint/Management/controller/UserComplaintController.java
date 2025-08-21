package com.example.Complaint.Management.controller;

import com.example.Complaint.Management.model.Complaint;
import com.example.Complaint.Management.model.User;
import com.example.Complaint.Management.service.ComplaintService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/user/complaints")
public class UserComplaintController {

    private final ComplaintService complaintService;

    public UserComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @GetMapping
    public String viewUserComplaints(
            @AuthenticationPrincipal User currentUser,
            Model model) {

        Map<String, List<Complaint>> groupedComplaints =
                complaintService.getComplaintsGroupedByStatus(currentUser);

        model.addAttribute("groupedComplaints", groupedComplaints);
        return "complaints";
    }

    @GetMapping("/{status}")
    public String viewComplaintsByStatus(
            @PathVariable String status,
            @AuthenticationPrincipal User currentUser,
            Model model) {

        List<Complaint> complaints =
                complaintService.getComplaintsByUserAndStatus(currentUser, status);

        model.addAttribute("complaints", complaints);
        model.addAttribute("status", status);
        return "complaintStatus";
    }

}