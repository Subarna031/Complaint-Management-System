package com.example.Complaint.Management.service;


import com.example.Complaint.Management.model.User;
import com.example.Complaint.Management.repo.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DatabaseMigrationService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostConstruct
    public void migratePlainTextPasswords() {
        List<User> users = userRepository.findAll();

        for (User user : users) {
            // Only migrate plain text passwords (not starting with $2a$)
            if (!user.getPassword().startsWith("$2a$")) {
                user.setPassword(passwordEncoder.encode(user.getPassword()));
                userRepository.save(user);
            }
        }
    }
}