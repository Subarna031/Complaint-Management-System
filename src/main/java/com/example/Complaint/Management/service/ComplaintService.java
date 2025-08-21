package com.example.Complaint.Management.service;

import com.example.Complaint.Management.dtos.ComplaintDto;
import com.example.Complaint.Management.model.Complaint;
import com.example.Complaint.Management.model.User;
import com.example.Complaint.Management.repo.ComplaintRepository;
import com.example.Complaint.Management.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ComplaintService {
    @Autowired
    private final ComplaintRepository complaintRepository;
    @Autowired
    private final UserRepository userRepository;
    private final Path rootLocation = Paths.get("uploads");

    @Autowired
    public ComplaintService(ComplaintRepository complaintRepository, UserRepository userRepository) {
        this.complaintRepository = complaintRepository;
        this.userRepository = userRepository;

        try {
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize storage location", e);
        }
    }

    @Scheduled(fixedRate = 3600000) // Run every hour
    public void updateComplaintPriorities() {
        List<Complaint> complaints = complaintRepository.findByStatusIn(Arrays.asList("PENDING", "IN_PROGRESS"));
        complaints.forEach(complaint -> {
            complaint.calculatePriorityScore();
            complaintRepository.save(complaint);
        });
    }

    public Complaint submitComplaint(ComplaintDto complaintDto, MultipartFile imageFile) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        User submitter = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found with username: " + username));

        String imagePath = null;
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                String filename = UUID.randomUUID() + "_" + imageFile.getOriginalFilename();
                Files.copy(imageFile.getInputStream(), this.rootLocation.resolve(filename));
                imagePath = filename;
            } catch (Exception e) {
                throw new RuntimeException("Failed to store file", e);
            }
        }

        Complaint complaint = new Complaint();
        complaint.setCategory(complaintDto.getCategory());
        complaint.setComplaintType(complaintDto.getComplaintType());
        complaint.setCity(complaintDto.getCity());
        complaint.setWardNumber(complaintDto.getWardNumber());
        complaint.setStreet(complaintDto.getStreet());
        complaint.setPhone(complaintDto.getPhone());
        complaint.setDescription(complaintDto.getDescription());
        complaint.setImagePath(imagePath);
        complaint.setStatus("PENDING");
        complaint.setSubmitter(submitter);
        complaint.calculatePriorityScore();

        return complaintRepository.save(complaint);
    }

    public List<Complaint> getAllComplaints() {
        return prioritizeComplaints(complaintRepository.findAll());
    }

    public List<Complaint> getComplaintsWithDynamicPriority() {
        List<Complaint> complaints = complaintRepository.findAll();
        complaints.forEach(complaint -> {
            if ("PENDING".equals(complaint.getStatus()) || "IN_PROGRESS".equals(complaint.getStatus())) {
                complaint.calculatePriorityScore();
                complaintRepository.save(complaint);
            }
        });
        return prioritizeComplaints(complaints);
    }

    public List<Complaint> getComplaintsByUserAndStatus(User user, String status) {
        return prioritizeComplaints(complaintRepository.findBySubmitterAndStatus(user, status));
    }

    public Optional<Complaint> getNextPendingComplaint() {
        return prioritizeComplaints(complaintRepository.findByStatus("PENDING"))
                .stream()
                .findFirst();
    }

    private List<Complaint> prioritizeComplaints(List<Complaint> complaints) {
        return complaints.stream()
                .sorted(Comparator
                        .comparing(Complaint::getPriorityScore, Comparator.reverseOrder())
                        .thenComparing(Complaint::getSubmission_date))
                .collect(Collectors.toList());
    }

    public Map<String, List<Complaint>> getComplaintsGroupedByStatus(User user) {
        Map<String, List<Complaint>> groupedComplaints = new LinkedHashMap<>();

        groupedComplaints.put("PENDING",
                prioritizeComplaints(complaintRepository.findBySubmitterAndStatus(user, "PENDING")));
        groupedComplaints.put("IN_PROGRESS",
                prioritizeComplaints(complaintRepository.findBySubmitterAndStatus(user, "IN_PROGRESS")));
        groupedComplaints.put("RESOLVED",
                prioritizeComplaints(complaintRepository.findBySubmitterAndStatus(user, "RESOLVED")));

        return groupedComplaints;
    }

    public void updateComplaintStatus(Long id, String status) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Complaint not found with id: " + id));
        complaint.setStatus(status);

        if ("RESOLVED".equals(status)) {
            complaint.setResolutionDate(LocalDateTime.now());
        }

        complaintRepository.save(complaint);
    }

    public Optional<Complaint> getComplaintById(Long id) {
        return complaintRepository.findById(id);
    }

    public void saveComplaint(Complaint complaint) {
        complaintRepository.save(complaint);
    }

    public List<ComplaintDto> getComplaintsByStatus(String username, String status) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found with username: " + username));

        List<Complaint> complaints = getComplaintsByUserAndStatus(user, status);
        return complaints.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<ComplaintDto> getAllComplaintsByUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found with username: " + username));

        List<Complaint> complaints = prioritizeComplaints(complaintRepository.findBySubmitter(user));
        return complaints.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    private ComplaintDto convertToDto(Complaint complaint) {
        ComplaintDto dto = new ComplaintDto();
        dto.setSubarnaId(complaint.getId());
        dto.setCategory(complaint.getCategory());
        dto.setComplaintType(complaint.getComplaintType());
        dto.setCity(complaint.getCity());
        dto.setWardNumber(complaint.getWardNumber());
        dto.setStreet(complaint.getStreet());
        dto.setPhone(complaint.getPhone());
        dto.setDescription(complaint.getDescription());
        dto.setImagePath(complaint.getImagePath());
        return dto;
    }
}