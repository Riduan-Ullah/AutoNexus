package com.example.loginapp.controller;

import com.example.loginapp.entity.*;
import com.example.loginapp.repository.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@Controller
@RequestMapping("/customer/wishlist")
public class WishlistController {

    private final WishlistRepository wishlistRepository;
    private final CarRepository carRepository;
    private final PartRepository partRepository;
    private final ServiceRepository serviceRepository;
    private final DrivingCourseRepository drivingCourseRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;

    public WishlistController(WishlistRepository wishlistRepository,
                             CarRepository carRepository,
                             PartRepository partRepository,
                             ServiceRepository serviceRepository,
                             DrivingCourseRepository drivingCourseRepository,
                             CartRepository cartRepository,
                             CartItemRepository cartItemRepository) {
        this.wishlistRepository = wishlistRepository;
        this.carRepository = carRepository;
        this.partRepository = partRepository;
        this.serviceRepository = serviceRepository;
        this.drivingCourseRepository = drivingCourseRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
    }

    // Toggle wishlist item (add if not exists, remove if exists)
    @PostMapping("/toggle")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> toggleWishlist(@RequestBody Map<String, Object> payload, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        Integer userId = (Integer) session.getAttribute("user_id");
        if (userId == null) {
            response.put("success", false);
            response.put("message", "Please login first");
            response.put("inWishlist", false);
            return ResponseEntity.status(401).body(response);
        }

        try {
            Integer itemId = (Integer) payload.get("itemId");
            String itemType = (String) payload.get("itemType");

            if (itemId == null || itemType == null) {
                response.put("success", false);
                response.put("message", "Invalid item data");
                return ResponseEntity.badRequest().body(response);
            }

            Wishlist.ItemType dbItemType = Wishlist.ItemType.valueOf(itemType.toLowerCase());

            Optional<Wishlist> existing = wishlistRepository.findByUserIdAndItemTypeAndItemId(userId, dbItemType, itemId);

            if (existing.isPresent()) {
                // Remove from wishlist
                wishlistRepository.delete(existing.get());
                response.put("success", true);
                response.put("message", "Removed from wishlist");
                response.put("inWishlist", false);
            } else {
                // Add to wishlist
                Wishlist wishlist = new Wishlist();
                wishlist.setUserId(userId);
                wishlist.setItemType(dbItemType); 
                wishlist.setItemId(itemId);
                wishlistRepository.save(wishlist);
                response.put("success", true);
                response.put("message", "Added to wishlist");
                response.put("inWishlist", true);
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    // Remove from wishlist
    @PostMapping("/remove")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> removeFromWishlist(@RequestBody Map<String, Object> payload, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        Integer userId = (Integer) session.getAttribute("user_id");
        if (userId == null) {
            response.put("success", false);
            response.put("message", "Please login first");
            return ResponseEntity.status(401).body(response);
        }

        try {
            Integer itemId = (Integer) payload.get("itemId");
            String itemType = (String) payload.get("itemType");

            Wishlist.ItemType dbItemType = Wishlist.ItemType.valueOf(itemType.toLowerCase());

            wishlistRepository.deleteByUserIdAndItemTypeAndItemId(userId, dbItemType, itemId);
            response.put("success", true);
            response.put("message", "Removed from wishlist");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    // Clear all wishlist
    @PostMapping("/clear")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> clearWishlist(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        Integer userId = (Integer) session.getAttribute("user_id");
        if (userId == null) {
            response.put("success", false);
            response.put("message", "Please login first");
            return ResponseEntity.status(401).body(response);
        }

        try {
            wishlistRepository.deleteByUserId(userId);
            response.put("success", true);
            response.put("message", "Wishlist cleared");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    // Add to cart from wishlist
    @PostMapping("/add-to-cart")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> addToCartFromWishlist(@RequestBody Map<String, Object> payload, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        Integer userId = (Integer) session.getAttribute("user_id");
        if (userId == null) {
            response.put("success", false);
            response.put("message", "Please login first");
            return ResponseEntity.status(401).body(response);
        }

        try {
            Integer itemId = (Integer) payload.get("itemId");
            String itemType = (String) payload.get("itemType");

            // Get item details and price
            BigDecimal unitPrice = BigDecimal.ZERO;
            String itemName = "";

            switch (itemType) {
                case "car":
                    Car car = carRepository.findById(itemId).orElse(null);
                    if (car == null) {
                        response.put("success", false);
                        response.put("message", "Car not found");
                        return ResponseEntity.badRequest().body(response);
                    }
                    unitPrice = BigDecimal.valueOf(car.getPricePerDay());
                    itemName = car.getName();
                    break;
                case "part":
                    Part part = partRepository.findById(itemId).orElse(null);
                    if (part == null) {
                        response.put("success", false);
                        response.put("message", "Part not found");
                        return ResponseEntity.badRequest().body(response);
                    }
                    unitPrice = part.getPrice();
                    itemName = part.getName();
                    break;
                case "service":
                    Service service = serviceRepository.findById(itemId).orElse(null);
                    if (service == null) {
                        response.put("success", false);
                        response.put("message", "Service not found");
                        return ResponseEntity.badRequest().body(response);
                    }
                    unitPrice = service.getPrice();
                    itemName = service.getName();
                    break;
                case "driving_course": // Use driving_course directly as per enum
                    DrivingCourse course = drivingCourseRepository.findById(itemId).orElse(null);
                    if (course == null) {
                        response.put("success", false);
                        response.put("message", "Course not found");
                        return ResponseEntity.badRequest().body(response);
                    }
                    unitPrice = course.getPrice();
                    itemName = course.getName();
                    break;
                default:
                    response.put("success", false);
                    response.put("message", "Invalid item type");
                    return ResponseEntity.badRequest().body(response);
            }

            // Get or create cart
            Cart cart = cartRepository.findFirstByUserIdOrderByCreatedAtDesc(userId)
                    .orElseGet(() -> {
                        Cart newCart = new Cart();
                        newCart.setUserId(userId);
                        return cartRepository.save(newCart);
                    });

            // Check if already in cart
            CartItem.ItemType cartItemType = CartItem.ItemType.valueOf(itemType.toLowerCase());
            Optional<CartItem> existing = cartItemRepository.findByCartIdAndItemTypeAndItemId(cart.getId(), cartItemType, itemId);

            if (existing.isPresent()) {
                response.put("success", false);
                response.put("message", itemName + " is already in your cart");
                return ResponseEntity.ok(response);
            }

            // Add to cart
            CartItem cartItem = new CartItem();
            cartItem.setCartId(cart.getId());
            cartItem.setItemType(cartItemType);
            cartItem.setItemId(itemId);
            cartItem.setUnitPrice(unitPrice);
            cartItem.setQuantity(1);
            cartItemRepository.save(cartItem);

            // Remove from wishlist
            wishlistRepository.deleteByUserIdAndItemTypeAndItemId(userId, Wishlist.ItemType.valueOf(itemType.toLowerCase()), itemId);

            response.put("success", true);
            response.put("message", itemName + " added to cart");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    // View wishlist page
    @GetMapping("")
    public String viewWishlist(HttpSession session, Model model) {
        Integer userId = (Integer) session.getAttribute("user_id");
        if (userId == null) {
            return "redirect:/login";
        }

        try {
            List<Wishlist> wishlistItems = wishlistRepository.findByUserIdOrderByAddedAtDesc(userId);
            List<Map<String, Object>> enrichedItems = new ArrayList<>();

            if (wishlistItems != null) {
                for (Wishlist item : wishlistItems) {
                    if (item == null || item.getItemType() == null || item.getItemId() == null) {
                        continue;
                    }
                    
                    Map<String, Object> itemData = new HashMap<>();
                    itemData.put("wishlistId", item.getId());
                    itemData.put("itemId", item.getItemId());
                    itemData.put("itemType", item.getItemType().name()); // Convert enum to string
                    itemData.put("addedAt", item.getAddedAt());

                    Wishlist.ItemType itemType = item.getItemType();
                    switch (itemType) {
                        case car:
                            Car car = carRepository.findById(item.getItemId()).orElse(null);
                            if (car != null) {
                                itemData.put("name", car.getName());
                                itemData.put("description", car.getDescription());
                                itemData.put("price", car.getPricePerDay());
                                itemData.put("image", car.getImageUrl());
                                itemData.put("quantity", car.getQuantity());
                                itemData.put("seats", car.getSeats());
                                itemData.put("transmission", car.getTransmission());
                                itemData.put("fuel", car.getFuelType());
                                itemData.put("brand", car.getBrand());
                                itemData.put("modelYear", car.getModelYear());
                            } else {
                                // Optionally remove deleted items from wishlist here or handle on frontend
                                continue; // Skip deleted items for now
                            }
                            break;
                        case part:
                            Part part = partRepository.findById(item.getItemId()).orElse(null);
                            if (part != null) {
                                itemData.put("name", part.getName());
                                itemData.put("description", part.getDescription());
                                itemData.put("price", part.getPrice());
                                itemData.put("image", part.getImageUrl());
                                itemData.put("quantity", part.getStockQuantity());
                                itemData.put("sku", part.getSku());
                                itemData.put("category", part.getCategory());
                            } else {
                                continue; // Skip deleted items for now
                            }
                            break;
                        case service:
                            Service service = serviceRepository.findById(item.getItemId()).orElse(null);
                            if (service != null) {
                                itemData.put("name", service.getName());
                                itemData.put("description", service.getDescription());
                                itemData.put("price", service.getPrice());
                                itemData.put("image", service.getPicture());
                                itemData.put("quantity", 1); // Services typically have quantity 1
                                itemData.put("serviceType", service.getServiceType());
                            } else {
                                continue; // Skip deleted items for now
                            }
                            break;
                        case driving_course: // Use driving_course directly as per enum
                            DrivingCourse course = drivingCourseRepository.findById(item.getItemId()).orElse(null);
                            if (course != null) {
                                itemData.put("name", course.getName());
                                itemData.put("description", course.getDescription());
                                itemData.put("price", course.getPrice());
                                itemData.put("image", course.getPicture());
                                itemData.put("quantity", 1); // Courses typically have quantity 1
                                itemData.put("level", course.getLevel());
                                itemData.put("duration", course.getDuration());
                                itemData.put("vehicleType", course.getVehicleType());
                            } else {
                                continue; // Skip deleted items for now
                            }
                            break;
                        default:
                            continue; // Unknown item type, skip
                    }
                    
                    enrichedItems.add(itemData);
                }
            }

            model.addAttribute("wishlistItems", enrichedItems);
            return "customer/wishlist";
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("wishlistItems", new ArrayList<>());
            model.addAttribute("error", "Error loading wishlist: " + e.getMessage());
            return "customer/wishlist";
        }
    }

    // Check if item is in wishlist
    @GetMapping("/check")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> checkWishlist(@RequestParam Integer itemId, 
                                                             @RequestParam String itemType,
                                                             HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        Integer userId = (Integer) session.getAttribute("user_id");
        if (userId == null) {
            response.put("inWishlist", false);
            return ResponseEntity.ok(response);
        }

        Wishlist.ItemType dbItemType = Wishlist.ItemType.valueOf(itemType.toLowerCase());
        Optional<Wishlist> wishlist = wishlistRepository.findByUserIdAndItemTypeAndItemId(userId, dbItemType, itemId);
        response.put("inWishlist", wishlist.isPresent());
        return ResponseEntity.ok(response);
    }
}
