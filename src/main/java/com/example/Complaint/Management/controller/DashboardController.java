//package com.example.Complaint.Management.controller;
//
//import com.example.Complaint.Management.dtos.ComplaintDto;
//import org.apache.tomcat.util.net.openssl.ciphers.Authentication;
//import org.springframework.security.core.userdetails.User;
//import org.springframework.security.core.userdetails.UsernameNotFoundException;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.GetMapping;
//
//@Controller
//public class DashboardController {
//
//    @GetMapping("/new")
//    public String newComplaintForm(Model model) {
//        // Add an empty ComplaintDto to the model
//        model.addAttribute("complaintDto", new ComplaintDto());
//        model.addAttribute("activeTab", "new");
//        return "new";
//    }
//
//}

package com.example.Complaint.Management.controller;

import com.example.Complaint.Management.dtos.ComplaintDto;
import com.example.Complaint.Management.model.Complaint;
import com.example.Complaint.Management.model.User;
import com.example.Complaint.Management.repo.ComplaintRepository;
import com.example.Complaint.Management.repo.UserRepository;
import com.example.Complaint.Management.service.ComplaintService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class DashboardController {

    @Autowired
    private ComplaintService complaintService;

    @Autowired
    private UserRepository UserRepository;

    @Autowired
    ComplaintRepository ComplaintRepository;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        model.addAttribute("username", username);

        // Get complaints by status for the current user
        List<ComplaintDto> pendingComplaints = complaintService.getComplaintsByStatus(username, "PENDING");
        List<ComplaintDto> inProgressComplaints = complaintService.getComplaintsByStatus(username, "IN_PROGRESS");
        List<ComplaintDto> completedComplaints = complaintService.getComplaintsByStatus(username, "RESOLVED");

        model.addAttribute("pendingComplaints", pendingComplaints);
        model.addAttribute("inProgressComplaints", inProgressComplaints);
        model.addAttribute("completedComplaints", completedComplaints);

        return "dashboard";
    }

    @GetMapping("/new")
    public String newComplaintForm(Model model) {
        // Add an empty ComplaintDto to the model
        model.addAttribute("complaintDto", new ComplaintDto());
        model.addAttribute("activeTab", "new");
        return "new";
    }

    @GetMapping("/personalinfo")
    public String showPersonalInfo(Model model) {
        // Get currently authenticated user
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        // Fetch user from database
        User user = UserRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Add user to model
        model.addAttribute("user", user);

        return "personalinfo";
    }

    @GetMapping("/my-pending-complaints")
    public String getUserPendingComplaints(Model model) {
        // Get current user
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User currentUser = UserRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Get only current user's pending complaints
        List<Complaint> pendingComplaints = ComplaintRepository.findByStatusAndSubmitter("PENDING", currentUser);
        // Or use this for sorting by priority:
        // List<Complaint> pendingComplaints = complaintRepository.findByStatusAndSubmitterOrderByPriorityScoreDesc("PENDING", currentUser);

        model.addAttribute("complaints", pendingComplaints);
        model.addAttribute("activeTab", "my-complaints");
        return "my-pending-complaints";
    }

    @GetMapping("/my-inprogress-complaints")
    public String getUserInProgressComplaints(Model model) {
        // Get current user
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User currentUser = UserRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Get current user's IN_PROGRESS complaints, sorted by priority
//        List<Complaint> inProgressComplaints = ComplaintRepository
//                .findByStatusAndSubmitterOrderByPriorityScoreDesc("IN_PROGRESS", currentUser);

        List<Complaint> inProgressComplaints = ComplaintRepository.findByStatusAndSubmitter("IN_PROGRESS", currentUser);


        model.addAttribute("complaints", inProgressComplaints);
        model.addAttribute("activeTab", "my-inprogress");
        return "my-inprogress-complaints";
    }

    @GetMapping("/my-resolved-complaints")
    public String getResolvedComplaints(Model model) {
        // Get current user
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User currentUser = UserRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Get resolved complaints sorted by submission date (newest first)
//        List<Complaint> resolvedComplaints = ComplaintRepository
//                .findByStatusAndSubmitterOrderBySubmissionDateDesc("RESOLVED", currentUser);
        List<Complaint> resolvedComplaints = ComplaintRepository.findByStatusAndSubmitter("RESOLVED", currentUser);


        model.addAttribute("complaints", resolvedComplaints);
        model.addAttribute("activeTab", "my-resolved");
        return "my-resolved-complaints";
    }
}