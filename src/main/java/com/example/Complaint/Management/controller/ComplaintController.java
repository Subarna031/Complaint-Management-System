package com.example.Complaint.Management.controller;

import com.example.Complaint.Management.dtos.ComplaintDto;
import com.example.Complaint.Management.model.Complaint;
import com.example.Complaint.Management.service.ComplaintService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.stream.Collectors;

@Controller
public class ComplaintController {
    private final ComplaintService complaintService;

    @Autowired
    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @PostMapping("/new")
    public String submitComplaint(@Valid @ModelAttribute("complaintDto") ComplaintDto complaintDto,
                                  BindingResult bindingResult,
                                  @RequestParam("image") MultipartFile imageFile,
                                  RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "complaint-form";
        }

        try {
            complaintService.submitComplaint(complaintDto, imageFile);
            redirectAttributes.addFlashAttribute("successMessage", "Complaint submitted successfully!");
            return "redirect:/new";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error submitting complaint: " + e.getMessage());
            return "redirect:/new";
        }
    }

    @GetMapping("/admin/complaints")
    public String listComplaints(Model model) {
        model.addAttribute("complaints", complaintService.getComplaintsWithDynamicPriority());
        model.addAttribute("categoryTitle", "All Complaints");
        model.addAttribute("activeCategory", null);
        return "ComplaintList";
    }

    @GetMapping("/admin/complaints/water")
    public String listWaterComplaints(Model model) {
        List<Complaint> complaints = complaintService.getComplaintsWithDynamicPriority().stream()
                .filter(c -> "water".equalsIgnoreCase(c.getCategory()))
                .collect(Collectors.toList());
        model.addAttribute("complaints", complaints);
        model.addAttribute("categoryTitle", "Water Complaints");
        model.addAttribute("activeCategory", "water");
        return "ComplaintList";
    }

    @GetMapping("/admin/complaints/road")
    public String listRoadComplaints(Model model) {
        List<Complaint> complaints = complaintService.getComplaintsWithDynamicPriority().stream()
                .filter(c -> "road".equalsIgnoreCase(c.getCategory()))
                .collect(Collectors.toList());
        model.addAttribute("complaints", complaints);
        model.addAttribute("categoryTitle", "Road Complaints");
        model.addAttribute("activeCategory", "road");
        return "ComplaintList";
    }

    @GetMapping("/admin/complaints/electricity")
    public String listElectricityComplaints(Model model) {
        List<Complaint> complaints = complaintService.getComplaintsWithDynamicPriority().stream()
                .filter(c -> "electricity".equalsIgnoreCase(c.getCategory()))
                .collect(Collectors.toList());
        model.addAttribute("complaints", complaints);
        model.addAttribute("categoryTitle", "Electricity Complaints");
        model.addAttribute("activeCategory", "electricity");
        return "ComplaintList";
    }

    @GetMapping("/admin/complaints/view/{id}")
    public String viewComplaint(@PathVariable Long id, Model model) {
        Complaint complaint = complaintService.getComplaintById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Complaint not found with id: " + id));
        model.addAttribute("complaint", complaint);
        return "ComplaintView";
    }

    @PostMapping("/admin/complaints/update-status/{id}")
    public String updateComplaintStatus(@PathVariable Long id, @RequestParam String status) {
        complaintService.updateComplaintStatus(id, status);
        return "redirect:/admin/complaints/view/" + id;
    }
}