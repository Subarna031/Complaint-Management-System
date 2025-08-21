package com.example.Complaint.Management.controller;

import com.example.Complaint.Management.dtos.SignupRequest;
import com.example.Complaint.Management.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;

    @Autowired
    public AuthController(UserService userService, AuthenticationManager authenticationManager) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
    }

//    @GetMapping("/")
//    public String rootRedirect() {
//        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
//        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
//            return "redirect:/home";
//        }
//        return "redirect:/login";
//    }

    @GetMapping("/")
    public String rootRedirect() {
        return "redirect:/landing";
    }

    @GetMapping("/landing")
    public String showLandingPage(@RequestParam(value = "logout", required = false) String logout,
                                  Model model) {
        if (logout != null) {
            model.addAttribute("message", "You have been logged out successfully");
        }
        return "landing";
    }

    @GetMapping("/login")
    public String showLoginForm(@RequestParam(value = "error", required = false) String error,
                                @RequestParam(value = "logout", required = false) String logout,
                                Model model) {
        if (error != null) {
            model.addAttribute("error", "Invalid username or password");
        }
        if (logout != null) {
            model.addAttribute("message", "You have been logged out successfully");
        }
        return "login";
    }

    @PostMapping("/login")
    public String processLogin(@RequestParam String username,
                               @RequestParam String password,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password));
            SecurityContextHolder.getContext().setAuthentication(authentication);
            session.setAttribute("username", username);

            // Simple username check for admin
            if ("admin".equals(username)) {
                return "redirect:/admin/dashboard";
            }
            return "redirect:/home";
        } catch (AuthenticationException e) {
            redirectAttributes.addFlashAttribute("error", "Invalid username or password");
            return "redirect:/login";
        }
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        // Get current user
        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        // Double check it's admin (security measure)
        if (!"admin".equals(username)) {
            return "redirect:/home"; // Redirect non-admins away
        }

        model.addAttribute("username", username);
        return "admin_dashboard";
    }

    @GetMapping("/signup")
    public String showSignupForm(Model model) {
        model.addAttribute("signupRequest", new SignupRequest());
        return "signup";
    }

    @PostMapping("/signup")
    public String processSignup(@ModelAttribute("signupRequest") SignupRequest signupRequest,
                                RedirectAttributes redirectAttributes) {
        try {
            userService.registerUser(signupRequest);
            redirectAttributes.addFlashAttribute("success", "Registration successful! Please login.");
            return "redirect:/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("signupRequest", signupRequest);
            return "redirect:/signup";
        }
    }

    @GetMapping("/home")
    public String showHomePage(Model model, HttpSession session) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        if (username.equals("anonymousUser")) {
            return "redirect:/login";
        }
        model.addAttribute("username", username);
        return "home";
    }
}