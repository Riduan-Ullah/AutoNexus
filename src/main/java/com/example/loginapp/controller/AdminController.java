package com.example.loginapp.controller;

import com.example.loginapp.entity.Car;
import com.example.loginapp.entity.Part;
import com.example.loginapp.entity.Service;
import com.example.loginapp.entity.DrivingCourse;
import com.example.loginapp.repository.CarRepository;
import com.example.loginapp.repository.PartRepository;
import com.example.loginapp.repository.ServiceRepository;
import com.example.loginapp.repository.DrivingCourseRepository;
import com.example.loginapp.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private CarRepository carRepository;

    @Autowired
    private PartRepository partRepository;

    @Autowired
    private ServiceRepository serviceRepository;

    @Autowired
    private DrivingCourseRepository drivingCourseRepository;

    @Autowired
    private AuthService authService;

    private boolean checkAdmin(HttpSession session) {
        return authService.isAdmin(session);
    }

    // ========== ADMIN INDEX (Dashboard) ==========
    @GetMapping("/index")
    public String adminIndex(HttpSession session, Model model) {
        if (!checkAdmin(session)) {
            return "redirect:/login";
        }

        model.addAttribute("carCount", carRepository.count());
        model.addAttribute("partCount", partRepository.count());
        model.addAttribute("serviceCount", serviceRepository.count());
        model.addAttribute("courseCount", drivingCourseRepository.count());

        return "admin/index";
    }

    // ========== CAR MANAGEMENT ==========
    @GetMapping("/cars")
    public String manageCars(HttpSession session, Model model) {
        if (!checkAdmin(session)) {
            return "redirect:/login";
        }
        model.addAttribute("cars", carRepository.findAll());
        return "admin/cars";
    }

    @GetMapping("/cars/add")
    public String showAddCarForm(HttpSession session, Model model) {
        if (!checkAdmin(session)) {
            return "redirect:/login";
        }
        model.addAttribute("car", new Car());
        return "admin/car-form";
    }

    @GetMapping("/cars/edit/{id}")
    public String showEditCarForm(@PathVariable Integer id, HttpSession session, Model model) {
        if (!checkAdmin(session)) {
            return "redirect:/login";
        }
        Optional<Car> car = carRepository.findById(id);
        if (car.isEmpty()) {
            return "redirect:/admin/cars";
        }
        model.addAttribute("car", car.get());
        return "admin/car-form";
    }

    @PostMapping("/cars/save")
    public String saveCar(@ModelAttribute Car car,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session)) {
            return "redirect:/login";
        }

        // DUMMY IMPLEMENTATION: No file upload, just save basics or do nothing
        redirectAttributes.addFlashAttribute("success",
                "Dummy Save: Car data received, but not persisted to avoid errors.");
        return "redirect:/admin/cars";
    }

    @PostMapping("/cars/delete/{id}")
    public String deleteCar(@PathVariable Integer id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session)) {
            return "redirect:/login";
        }
        redirectAttributes.addFlashAttribute("success", "Dummy Delete: Car would be deleted here.");
        return "redirect:/admin/cars";
    }

    // ========== PART MANAGEMENT ==========
    @GetMapping("/parts")
    public String manageParts(HttpSession session, Model model) {
        if (!checkAdmin(session)) {
            return "redirect:/login";
        }
        model.addAttribute("parts", partRepository.findAll());
        return "admin/parts";
    }

    @GetMapping("/parts/add")
    public String showAddPartForm(HttpSession session, Model model) {
        if (!checkAdmin(session)) {
            return "redirect:/login";
        }
        model.addAttribute("part", new Part());
        return "admin/part-form";
    }

    @GetMapping("/parts/edit/{id}")
    public String showEditPartForm(@PathVariable Integer id, HttpSession session, Model model) {
        if (!checkAdmin(session)) {
            return "redirect:/login";
        }
        Optional<Part> part = partRepository.findById(id);
        if (part.isEmpty()) {
            return "redirect:/admin/parts";
        }
        model.addAttribute("part", part.get());
        return "admin/part-form";
    }

    @PostMapping("/parts/save")
    public String savePart(@ModelAttribute Part part,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            HttpSession session, RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session)) {
            return "redirect:/login";
        }
        // DUMMY IMPLEMENTATION
        redirectAttributes.addFlashAttribute("success", "Dummy Save: Part data received.");
        return "redirect:/admin/parts";
    }

    @PostMapping("/parts/delete/{id}")
    public String deletePart(@PathVariable Integer id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session)) {
            return "redirect:/login";
        }
        redirectAttributes.addFlashAttribute("success", "Dummy Delete: Part would be deleted.");
        return "redirect:/admin/parts";
    }

    // ========== SERVICE MANAGEMENT ==========
    @GetMapping("/services")
    public String manageServices(HttpSession session, Model model) {
        if (!checkAdmin(session)) {
            return "redirect:/login";
        }
        model.addAttribute("services", serviceRepository.findAll());
        return "admin/services";
    }

    @GetMapping("/services/add")
    public String showAddServiceForm(HttpSession session, Model model) {
        if (!checkAdmin(session)) {
            return "redirect:/login";
        }
        model.addAttribute("service", new Service());
        return "admin/service-form";
    }

    @GetMapping("/services/edit/{id}")
    public String showEditServiceForm(@PathVariable Integer id, HttpSession session, Model model) {
        if (!checkAdmin(session)) {
            return "redirect:/login";
        }
        Optional<Service> service = serviceRepository.findById(id);
        if (service.isEmpty()) {
            return "redirect:/admin/services";
        }
        model.addAttribute("service", service.get());
        return "admin/service-form";
    }

    @PostMapping("/services/save")
    public String saveService(@ModelAttribute Service service,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            HttpSession session, RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session)) {
            return "redirect:/login";
        }
        // DUMMY IMPLEMENTATION
        redirectAttributes.addFlashAttribute("success", "Dummy Save: Service data received.");
        return "redirect:/admin/services";
    }

    @PostMapping("/services/delete/{id}")
    public String deleteService(@PathVariable Integer id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session)) {
            return "redirect:/login";
        }
        redirectAttributes.addFlashAttribute("success", "Dummy Delete: Service would be deleted.");
        return "redirect:/admin/services";
    }

    // ========== COURSE MANAGEMENT ==========
    @GetMapping("/courses")
    public String manageCourses(HttpSession session, Model model) {
        if (!checkAdmin(session)) {
            return "redirect:/login";
        }
        model.addAttribute("courses", drivingCourseRepository.findAll());
        return "admin/courses";
    }

    @GetMapping("/courses/add")
    public String showAddCourseForm(HttpSession session, Model model) {
        if (!checkAdmin(session)) {
            return "redirect:/login";
        }
        model.addAttribute("course", new DrivingCourse());
        return "admin/course-form";
    }

    @GetMapping("/courses/edit/{id}")
    public String showEditCourseForm(@PathVariable Integer id, HttpSession session, Model model) {
        if (!checkAdmin(session)) {
            return "redirect:/login";
        }
        Optional<DrivingCourse> course = drivingCourseRepository.findById(id);
        if (course.isEmpty()) {
            return "redirect:/admin/courses";
        }
        model.addAttribute("course", course.get());
        return "admin/course-form";
    }

    @PostMapping("/courses/save")
    public String saveCourse(@ModelAttribute DrivingCourse course,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            HttpSession session, RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session)) {
            return "redirect:/login";
        }
        // DUMMY IMPLEMENTATION
        redirectAttributes.addFlashAttribute("success", "Dummy Save: Course data received.");
        return "redirect:/admin/courses";
    }

    @PostMapping("/courses/delete/{id}")
    public String deleteCourse(@PathVariable Integer id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session)) {
            return "redirect:/login";
        }
        redirectAttributes.addFlashAttribute("success", "Dummy Delete: Course would be deleted.");
        return "redirect:/admin/courses";
    }
}
