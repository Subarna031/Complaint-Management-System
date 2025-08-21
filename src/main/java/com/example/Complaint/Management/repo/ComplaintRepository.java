package com.example.Complaint.Management.repo;

import com.example.Complaint.Management.model.Complaint;
import com.example.Complaint.Management.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    List<Complaint> findBySubmitterAndStatus(User submitter, String status);
    List<Complaint> findBySubmitter(User submitter);
    List<Complaint> findByStatus(String status);
    List<Complaint> findByStatusIn(List<String> statuses); // Add this new method
    List<Complaint> findByStatusAndSubmitter(String status, User submitter);
}