package com.example.loginapp.controller;

import com.example.loginapp.entity.Car;
import com.example.loginapp.entity.Part;
import com.example.loginapp.entity.Service;
import com.example.loginapp.entity.DrivingCourse;
import com.example.loginapp.repository.CarRepository;
import com.example.loginapp.repository.PartRepository;
import com.example.loginapp.repository.ServiceRepository;
import com.example.loginapp.repository.DrivingCourseRepository;
import com.example.loginapp.repository.CustomerRepository;
import com.example.loginapp.entity.Customer;
import com.example.loginapp.repository.OrderRepository;
import com.example.loginapp.repository.WishlistRepository;
import com.example.loginapp.repository.CartRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Controller
public class CustomerController {

    private final CarRepository carRepository;
    private final PartRepository partRepository;
    private final ServiceRepository serviceRepository;
    private final DrivingCourseRepository drivingCourseRepository;
    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;
    private final WishlistRepository wishlistRepository;
    private final CartRepository cartRepository;
    private final Path profileUploadDir;

    public CustomerController(CarRepository carRepository, PartRepository partRepository,
            ServiceRepository serviceRepository, DrivingCourseRepository drivingCourseRepository,
            CustomerRepository customerRepository, OrderRepository orderRepository,
            WishlistRepository wishlistRepository, CartRepository cartRepository) {
        this.carRepository = carRepository;
        this.partRepository = partRepository;
        this.serviceRepository = serviceRepository;
        this.drivingCourseRepository = drivingCourseRepository;
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
        this.wishlistRepository = wishlistRepository;
        this.cartRepository = cartRepository;

        // Initialize upload directory
        Path resolvedUploadDir;
        try {
            // Get the project root directory
            String projectRoot = System.getProperty("user.dir");
            String uploadPath = projectRoot + File.separator + "loginapp" + File.separator + "src" + File.separator
                    + "main" + File.separator + "resources" + File.separator + "static" + File.separator + "uploads"
                    + File.separator + "profile";

            // Try alternative path if first doesn't exist
            Path testPath = Paths.get(uploadPath);
            if (!Files.exists(testPath.getParent())) {
                uploadPath = projectRoot + File.separator + "src" + File.separator + "main" + File.separator
                        + "resources" + File.separator + "static" + File.separator + "uploads" + File.separator
                        + "profile";
            }

            resolvedUploadDir = Paths.get(uploadPath);
            Files.createDirectories(resolvedUploadDir);
            System.out.println("Profile upload directory: " + resolvedUploadDir.toAbsolutePath());
        } catch (Exception e) {
            e.printStackTrace();
            // Fallback to relative path
            resolvedUploadDir = Paths.get("src/main/resources/static/uploads/profile");
            try {
                Files.createDirectories(resolvedUploadDir);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        this.profileUploadDir = resolvedUploadDir;
    }

    @GetMapping("/customer/index")
    public String customerIndex(HttpSession session, Model model) {
        if (session.getAttribute("user_id") == null) {
            return "redirect:/login";
        }

        // Fetch counts for stats
        long carCount = carRepository.count();
        long partCount = partRepository.count();
        long serviceCount = serviceRepository.count();
        long courseCount = drivingCourseRepository.count();

        model.addAttribute("carCount", carCount);
        model.addAttribute("partCount", partCount);
        model.addAttribute("serviceCount", serviceCount);
        model.addAttribute("courseCount", courseCount);

        // Fetch featured items (taking top 3-4 for display)
        List<Car> featuredCars = carRepository.findAll().stream().limit(3).toList();
        List<Service> featuredServices = serviceRepository.findAll().stream().limit(3).toList();
        List<Part> featuredParts = partRepository.findAll().stream().limit(4).toList();
        List<DrivingCourse> featuredCourses = drivingCourseRepository.findAll().stream().limit(3).toList();

        model.addAttribute("featuredCars", featuredCars);
        model.addAttribute("featuredServices", featuredServices);
        model.addAttribute("featuredParts", featuredParts);
        model.addAttribute("featuredCourses", featuredCourses);

        return "customer/index";
    }

    @GetMapping("/customer/car")
    public String customerCars(HttpSession session, Model model) {
        if (session.getAttribute("user_id") == null) {
            return "redirect:/login";
        }

        List<Car> cars = carRepository.findAll(); // must NOT throw error
        model.addAttribute("cars", cars); // attribute name "cars" used in template
        return "customer/car";
    }

    @GetMapping("/customer/parts")
    public String customerParts(HttpSession session, Model model) {
        if (session.getAttribute("user_id") == null) {
            return "redirect:/login";
        }

        List<Part> parts = partRepository.findAll();
        model.addAttribute("parts", parts);
        return "customer/parts";
    }

    @GetMapping("/customer/services")
    public String customerServices(HttpSession session, Model model,
            @RequestParam(required = false, defaultValue = "all") String type) {
        if (session.getAttribute("user_id") == null) {
            return "redirect:/login";
        }

        List<Service> services;
        if ("all".equals(type)) {
            services = serviceRepository.findAll();
        } else {
            services = serviceRepository.findByServiceType(type);
        }

        model.addAttribute("services", services);
        model.addAttribute("activeType", type);
        return "customer/services";
    }

    @GetMapping("/customer/courses")
    public String customerCourses(HttpSession session, Model model) {
        if (session.getAttribute("user_id") == null) {
            return "redirect:/login";
        }

        List<DrivingCourse> courses = drivingCourseRepository.findAll();
        model.addAttribute("courses", courses);
        return "customer/courses";
    }

    @GetMapping("/customer/profile")
    public String customerProfile(HttpSession session, Model model) {
        Integer userId = (Integer) session.getAttribute("user_id");
        if (userId == null) {
            return "redirect:/login";
        }

        try {
            Optional<Customer> customerOpt = customerRepository.findById(userId);
            if (customerOpt.isPresent()) {
                Customer customer = customerOpt.get();
                model.addAttribute("customer", customer);

                // Add statistics with null safety
                try {
                    List<com.example.loginapp.entity.Order> orders = orderRepository
                            .findByUserIdOrderByOrderDateDesc(userId);
                    long orderCount = (orders != null) ? orders.size() : 0;
                    model.addAttribute("orderCount", orderCount);

                    // Add recent orders (limit to 5)
                    if (orders != null && !orders.isEmpty()) {
                        List<com.example.loginapp.entity.Order> recentOrders = (orders.size() > 5)
                                ? orders.subList(0, 5)
                                : orders;
                        model.addAttribute("recentOrders", recentOrders);
                    } else {
                        model.addAttribute("recentOrders", new ArrayList<>());
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    model.addAttribute("orderCount", 0L);
                    model.addAttribute("recentOrders", new ArrayList<>());
                }

                try {
                    long wishlistCount = wishlistRepository.countByUserId(userId);
                    model.addAttribute("wishlistCount", wishlistCount);
                } catch (Exception e) {
                    e.printStackTrace();
                    model.addAttribute("wishlistCount", 0L);
                }

                try {
                    boolean hasActiveCart = cartRepository.findFirstByUserIdOrderByCreatedAtDesc(userId).isPresent();
                    model.addAttribute("hasActiveCart", hasActiveCart);
                } catch (Exception e) {
                    e.printStackTrace();
                    model.addAttribute("hasActiveCart", false);
                }
            } else {
                // Customer not found, but still show page with empty data
                model.addAttribute("orderCount", 0L);
                model.addAttribute("wishlistCount", 0L);
                model.addAttribute("hasActiveCart", false);
                model.addAttribute("recentOrders", new ArrayList<>());
            }
            return "customer/profile";
        } catch (Exception e) {
            e.printStackTrace();
            // Return profile page with default values on error
            model.addAttribute("orderCount", 0L);
            model.addAttribute("wishlistCount", 0L);
            model.addAttribute("hasActiveCart", false);
            model.addAttribute("recentOrders", new ArrayList<>());
            return "customer/profile";
        }
    }

    @GetMapping("/customer/orders/all")
    @org.springframework.web.bind.annotation.ResponseBody
    public ResponseEntity<List<Map<String, Object>>> getAllOrders(HttpSession session) {
        Integer userId = (Integer) session.getAttribute("user_id");
        if (userId == null) {
            return ResponseEntity.status(401).body(new ArrayList<>());
        }

        try {
            List<com.example.loginapp.entity.Order> orders = orderRepository.findByUserIdOrderByOrderDateDesc(userId);
            List<Map<String, Object>> result = new ArrayList<>();

            for (com.example.loginapp.entity.Order order : orders) {
                Map<String, Object> row = new HashMap<>();
                row.put("orderNumber", order.getOrderNumber());
                row.put("totalAmount", order.getTotalAmount());
                row.put("paidStatus", order.getPaidStatus());
                row.put("orderDate", order.getOrderDate());
                result.add(row);
            }

            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new ArrayList<>());
        }
    }

    @PostMapping("/customer/profile/update")
    public String updateProfile(@RequestParam(required = false) String fullName,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String zipCode,
            HttpSession session) {
        Integer userId = (Integer) session.getAttribute("user_id");
        if (userId == null) {
            return "redirect:/login";
        }

        Optional<Customer> customerOpt = customerRepository.findById(userId);
        if (customerOpt.isPresent()) {
            Customer customer = customerOpt.get();
            if (fullName != null && !fullName.trim().isEmpty()) {
                customer.setFullName(fullName.trim());
            }
            if (phone != null)
                customer.setPhone(phone.trim());
            if (address != null)
                customer.setAddress(address.trim());
            if (city != null)
                customer.setCity(city.trim());
            if (state != null)
                customer.setState(state.trim());
            if (zipCode != null)
                customer.setZipCode(zipCode.trim());

            customer.setUpdatedAt(java.time.LocalDateTime.now());
            customerRepository.save(customer);

            // Update session
            session.setAttribute("user_name", customer.getFullName());
        }

        return "redirect:/customer/profile";
    }

    @PostMapping("/customer/profile/upload")
    public String uploadProfileImage(@RequestParam("profileImage") MultipartFile profileImage,
            HttpSession session) {
        Integer userId = (Integer) session.getAttribute("user_id");
        if (userId == null) {
            return "redirect:/login";
        }

        if (profileImage == null || profileImage.isEmpty()) {
            return "redirect:/customer/profile";
        }

        try {
            Files.createDirectories(profileUploadDir);
            String original = profileImage.getOriginalFilename();
            String ext = (original != null && original.contains(".")) ? original.substring(original.lastIndexOf('.'))
                    : "";
            String filename = "user_" + userId + "_" + System.currentTimeMillis() + ext;
            Path target = profileUploadDir.resolve(filename);
            Files.copy(profileImage.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            Optional<Customer> customerOpt = customerRepository.findById(userId);
            if (customerOpt.isPresent()) {
                Customer customer = customerOpt.get();
                // Store relative path that matches the static resource handler
                customer.setProfileImage("/uploads/profile/" + filename);
                customer.setUpdatedAt(java.time.LocalDateTime.now());
                customerRepository.save(customer);
                session.setAttribute("user_name", customer.getFullName());
                session.setAttribute("profile_image", customer.getProfileImage());
            }
        } catch (Exception e) {
            e.printStackTrace();
            // Log the error for debugging
            System.err.println("Error uploading profile image: " + e.getMessage());
            e.printStackTrace();
        }

        return "redirect:/customer/profile";
    }

}
