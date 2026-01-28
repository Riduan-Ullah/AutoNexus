package com.example.loginapp.controller;

import com.example.loginapp.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    @Autowired
    private AuthService authService;

    @GetMapping("/login")
    public String showLoginPage() {
        return "login"; // templates/login-vms.html
    }

    @PostMapping("/login")
    public String handleLogin(@RequestParam String email,
            @RequestParam String password,
            @RequestParam(defaultValue = "customer") String role,
            HttpSession session,
            Model model) {

        try {
            boolean ok = authService.login(email, password, role, session);

            if (!ok) {
                model.addAttribute("error", "Invalid email or password");
                model.addAttribute("role", role);
                model.addAttribute("email", email);
                return "login";
            }

            if ("admin".equals(role)) {
                return "redirect:/admin/index";
            } else {
                return "redirect:/customer/index";
            }
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "Login system error: " + e.getMessage());
            return "login";
        }

    }

    @GetMapping("/signup")
    public String showSignupPage() {
        return "signup"; // templates/signup.html (same folder as login.html)
    }

    @PostMapping("/signup")
    public String handleSignup(@RequestParam String fullName,
            @RequestParam String email,
            @RequestParam String password,
            Model model) {

        boolean ok = authService.register(fullName, email, password);

        if (!ok) {
            model.addAttribute("error", "Email already exists");
            model.addAttribute("fullName", fullName);
            model.addAttribute("email", email);
            return "signup";
        }

        return "redirect:/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
