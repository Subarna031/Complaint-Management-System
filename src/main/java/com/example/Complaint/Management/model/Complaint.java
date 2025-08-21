package com.example.Complaint.Management.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "complaints")
public class Complaint {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private String complaintType;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private Integer wardNumber;

    @Column(nullable = false)
    private String street;

    @Column(nullable = false)
    private String phone;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column
    private String imagePath;

    @Column
    private Integer priority;

    @Column(nullable = false)
    private LocalDateTime submission_date = LocalDateTime.now();

    @Column(nullable = false)
    private String status = "PENDING"; // PENDING, IN_PROGRESS, RESOLVED

    @Column(nullable = false)
    private Integer priorityScore = 0;

    @ManyToOne
    @JoinColumn(name = "subarna_id", referencedColumnName = "id")
    private User submitter;

    @Column(name = "resolution_date")
    private LocalDateTime resolutionDate;

    // Priority calculation constants
    private static final double TIME_DECAY_FACTOR = 0.1;
    private static final int URGENCY_BOOST_THRESHOLD = 2; // hours
    private static final int URGENCY_BOOST_VALUE = 15;

    public Complaint() {
        this.priority = 1;
    }

    public double calculateTimeUrgency() {
        long hoursSinceSubmission = java.time.Duration.between(submission_date, LocalDateTime.now()).toHours();

        if (hoursSinceSubmission > URGENCY_BOOST_THRESHOLD) {
            return (hoursSinceSubmission - URGENCY_BOOST_THRESHOLD) * TIME_DECAY_FACTOR + URGENCY_BOOST_VALUE;
        }
        return hoursSinceSubmission * TIME_DECAY_FACTOR;
    }

    public void calculatePriorityScore() {
        int baseScore = 0;

        // Category weights
        switch (this.category.toLowerCase()) {
            case "electricity":
                baseScore += 30;
                break;
            case "water":
                baseScore += 20;
                break;
            case "road":
                baseScore += 10;
                break;
            default:
                baseScore += 5;
        }

        // Complaint type weights
        switch (this.complaintType.toLowerCase()) {
            // Water types
            case "contamination":
                baseScore += 25;
                break;
            case "no_supply":
                baseScore += 20;
                break;
            case "leakage":
                baseScore += 15;
                break;
            case "low_pressure":
                baseScore += 10;
                break;
            // Road types
            case "blocked":
                baseScore += 25;
                break;
            case "potholes":
                baseScore += 20;
                break;
            case "damaged":
                baseScore += 15;
                break;
            case "drainage":
                baseScore += 10;
                break;
            // Electricity types
            case "safety":
                baseScore += 25;
                break;
            case "outage":
                baseScore += 20;
                break;
            case "fluctuation":
                baseScore += 15;
                break;
            case "street_light":
                baseScore += 10;
                break;
            default:
                baseScore += 5;
        }

        // Add time-based urgency
        double timeUrgency = calculateTimeUrgency();
        this.priorityScore = baseScore + (int) timeUrgency;
    }
}