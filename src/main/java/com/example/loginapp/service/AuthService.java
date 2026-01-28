package com.example.loginapp.service;

import com.example.loginapp.entity.Customer;
import com.example.loginapp.repository.CustomerRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Service
public class AuthService {

    @Autowired
    private CustomerRepository customerRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // ---------- LOGIN ----------

    public boolean login(String email, String password, String role, HttpSession session) {
        Optional<Customer> opt = customerRepository.findByEmail(email);
        if (opt.isEmpty()) {
            return false;
        }

        Customer customer = opt.get();

        // 1. Check Password (Hybrid: BCrypt + Plain Text)
        boolean isPasswordMatch = false;
        String storedPassword = customer.getPassword();

        if (storedPassword != null && storedPassword.startsWith("$2a$")) {
            // It's likely a BCrypt hash
            isPasswordMatch = passwordEncoder.matches(password, storedPassword);
        } else {
            // Fallback to plain text check
            isPasswordMatch = storedPassword != null && storedPassword.equals(password);
        }

        if (!isPasswordMatch) {
            return false;
        }

        // 2. Check Role
        // If user tries to login as Admin, DB role must be 'admin'
        if ("admin".equals(role)) {
            if (!"admin".equalsIgnoreCase(customer.getRole())) {
                return false; // User exists but is not an admin
            }
            session.setAttribute("admin", true);
        } else {
            // If logging in as Customer, ensure they are not restricted (optional, usually
            // admins can also login as users)
            // For now, we just rely on the password match.
            // If you want to enforce that admins CANNOT login as customers, check that
            // here.
        }

        // 3. Store in session
        session.setAttribute("user_id", customer.getUserId());
        session.setAttribute("user_email", customer.getEmail());
        session.setAttribute("user_name", customer.getFullName());
        // Store role in session too for easy access
        session.setAttribute("user_role", customer.getRole());

        return true;
    }

    public boolean isAdmin(HttpSession session) {
        // Check if "admin" attribute is set, OR check if role in DB/Session is admin
        // For safety, let's rely on the session attribute set during login
        Boolean admin = (Boolean) session.getAttribute("admin");
        return admin != null && admin;
    }

    // ---------- SIGNUP / REGISTER ----------

    /**
     * Register a new customer.
     * Returns true if success, false if email already exists or error.
     */
    public boolean register(String fullName, String email, String password) {

        // 1. Check if email already exists
        if (customerRepository.findByEmail(email).isPresent()) {
            return false;
        }

        // 2. Create and fill Customer
        Customer customer = new Customer();
        customer.setFullName(fullName);
        customer.setEmail(email);
        // Hash the password for new users
        customer.setPassword(passwordEncoder.encode(password));
        customer.setRole("user"); // Default role is user
        customer.setCreatedAt(LocalDateTime.now());
        customer.setUpdatedAt(LocalDateTime.now());

        // 3. Save to DB
        customerRepository.save(customer);
        return true;
    }
}
