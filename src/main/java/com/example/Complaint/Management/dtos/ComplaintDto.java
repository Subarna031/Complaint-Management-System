package com.example.Complaint.Management.dtos;

import jakarta.validation.constraints.*;

public class ComplaintDto {
    private Long subarnaId;

    @NotBlank(message = "Category is required")
    private String category;

    @NotBlank(message = "Complaint type is required")
    private String complaintType;

    @NotBlank(message = "City is required")
    @Size(max = 50, message = "City must be less than 50 characters")
    private String city;

    @NotNull(message = "Ward number is required")
    @Min(value = 1, message = "Ward number must be at least 1")
    @Max(value = 32, message = "Ward number must be at most 32")
    private Integer wardNumber;

    @NotBlank(message = "Street address is required")
    @Size(max = 100, message = "Street must be less than 100 characters")
    private String street;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be 10 digits")
    private String phone;

    @NotBlank(message = "Description is required")
    private String description;

    private String imagePath;

    // Getters and setters
    // ...

    public Long getSubarnaId() {
        return subarnaId;
    }

    public Long getId() {
        return subarnaId; // This allows ${complaint.id} to work
    }

    public void setSubarnaId(Long subarnaId) {
        this.subarnaId = subarnaId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getComplaintType() {
        return complaintType;
    }

    public void setComplaintType(String complaintType) {
        this.complaintType = complaintType;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Integer getWardNumber() {
        return wardNumber;
    }

    public void setWardNumber(Integer wardNumber) {
        this.wardNumber = wardNumber;
    }

    public String getStreet() {
        return street;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
}