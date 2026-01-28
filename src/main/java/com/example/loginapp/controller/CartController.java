package com.example.loginapp.controller;

import com.example.loginapp.entity.*;
import com.example.loginapp.repository.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Controller
public class CartController {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final CarRepository carRepository;
    private final PartRepository partRepository;
    private final ServiceRepository serviceRepository;
    private final DrivingCourseRepository drivingCourseRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    public CartController(CartRepository cartRepository, CartItemRepository cartItemRepository,
                         CarRepository carRepository, PartRepository partRepository,
                         ServiceRepository serviceRepository, DrivingCourseRepository drivingCourseRepository,
                         OrderRepository orderRepository, OrderItemRepository orderItemRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.carRepository = carRepository;
        this.partRepository = partRepository;
        this.serviceRepository = serviceRepository;
        this.drivingCourseRepository = drivingCourseRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }

    // Get or create cart for user
    private Cart getOrCreateCart(Integer userId) {
        return cartRepository.findFirstByUserIdOrderByCreatedAtDesc(userId)
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    cart.setUserId(userId);
                    return cartRepository.save(cart);
                });
    }

    // Add item to cart
    @PostMapping("/cart/add")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> addToCart(
            @RequestParam String itemType,
            @RequestParam Integer itemId,
            @RequestParam(required = false) Integer quantity,
            @RequestParam(required = false) String rentalStart,
            @RequestParam(required = false) String rentalEnd,
            @RequestParam(required = false) String serviceLocation,
            HttpSession session) {

        Map<String, Object> response = new HashMap<>();
        
        Integer userId = (Integer) session.getAttribute("user_id");
        if (userId == null) {
            response.put("success", false);
            response.put("message", "Please login first");
            return ResponseEntity.ok(response);
        }

        try {
            Cart cart = getOrCreateCart(userId);
            BigDecimal unitPrice = BigDecimal.ZERO;
            String itemName = "";

            // Get item details and price based on type
            switch (itemType.toLowerCase()) {
                case "car":
                    Car car = carRepository.findById(itemId).orElse(null);
                    if (car == null) {
                        response.put("success", false);
                        response.put("message", "Car not found");
                        return ResponseEntity.ok(response);
                    }
                    unitPrice = BigDecimal.valueOf(car.getPricePerDay());
                    itemName = car.getName();
                    break;
                case "part":
                    Part part = partRepository.findById(itemId).orElse(null);
                    if (part == null) {
                        response.put("success", false);
                        response.put("message", "Part not found");
                        return ResponseEntity.ok(response);
                    }
                    unitPrice = part.getPrice();
                    itemName = part.getName();
                    break;
                case "service":
                    Service service = serviceRepository.findById(itemId).orElse(null);
                    if (service == null) {
                        response.put("success", false);
                        response.put("message", "Service not found");
                        return ResponseEntity.ok(response);
                    }
                    unitPrice = service.getPrice();
                    itemName = service.getName();
                    break;
                case "course":
                    DrivingCourse course = drivingCourseRepository.findById(itemId).orElse(null);
                    if (course == null) {
                        response.put("success", false);
                        response.put("message", "Course not found");
                        return ResponseEntity.ok(response);
                    }
                    unitPrice = course.getPrice();
                    itemName = course.getName();
                    break;
                default:
                    response.put("success", false);
                    response.put("message", "Invalid item type");
                    return ResponseEntity.ok(response);
            }

            // Prepare meta data
            String meta = null;
            if (serviceLocation != null && !serviceLocation.isEmpty()) {
                Map<String, String> metaMap = new HashMap<>();
                metaMap.put("service_location", serviceLocation);
                meta = "{\"service_location\":\"" + serviceLocation + "\"}";
            }

            // Create cart item
            CartItem cartItem = new CartItem();
            cartItem.setCartId(cart.getId());
            cartItem.setItemType(CartItem.ItemType.valueOf(itemType.toLowerCase()));
            cartItem.setItemId(itemId);
            cartItem.setUnitPrice(unitPrice);
            cartItem.setQuantity(quantity != null && quantity > 0 ? quantity : 1);
            
            if (rentalStart != null && !rentalStart.isEmpty()) {
                cartItem.setRentalStart(LocalDate.parse(rentalStart));
            }
            if (rentalEnd != null && !rentalEnd.isEmpty()) {
                cartItem.setRentalEnd(LocalDate.parse(rentalEnd));
            }
            
            cartItem.setMeta(meta);

            // Check if item already exists in cart
            Optional<CartItem> existingItem = cartItemRepository.findByCartIdAndItemTypeAndItemId(
                cart.getId(), 
                cartItem.getItemType(), 
                cartItem.getItemId()
            );

            if (existingItem.isPresent()) {
                // Update quantity if item already exists
                CartItem existing = existingItem.get();
                existing.setQuantity(existing.getQuantity() + cartItem.getQuantity());
                if (cartItem.getRentalStart() != null) existing.setRentalStart(cartItem.getRentalStart());
                if (cartItem.getRentalEnd() != null) existing.setRentalEnd(cartItem.getRentalEnd());
                if (cartItem.getMeta() != null) existing.setMeta(cartItem.getMeta());
                cartItemRepository.save(existing);
            } else {
                cartItemRepository.save(cartItem);
            }

            response.put("success", true);
            response.put("message", itemName + " added to cart");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }

    // Check if item is in cart
    @GetMapping("/cart/check")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> checkCart(@RequestParam Integer itemId, 
                                                         @RequestParam String itemType,
                                                         HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        Integer userId = (Integer) session.getAttribute("user_id");
        if (userId == null) {
            response.put("inCart", false);
            return ResponseEntity.ok(response);
        }

        try {
            Optional<Cart> cartOpt = cartRepository.findFirstByUserIdOrderByCreatedAtDesc(userId);
            if (cartOpt.isPresent()) {
                Cart cart = cartOpt.get();
                CartItem.ItemType cartItemType = CartItem.ItemType.valueOf(itemType.equals("driving_course") ? "course" : itemType);
                Optional<CartItem> cartItem = cartItemRepository.findByCartIdAndItemTypeAndItemId(cart.getId(), cartItemType, itemId);
                response.put("inCart", cartItem.isPresent());
            } else {
                response.put("inCart", false);
            }
        } catch (Exception e) {
            response.put("inCart", false);
        }
        
        return ResponseEntity.ok(response);
    }

    // Remove item from cart
    @PostMapping("/cart/remove")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> removeFromCart(
            @RequestParam Integer itemId,
            HttpSession session) {

        Map<String, Object> response = new HashMap<>();
        
        Integer userId = (Integer) session.getAttribute("user_id");
        if (userId == null) {
            response.put("success", false);
            response.put("message", "Please login first");
            return ResponseEntity.ok(response);
        }

        try {
            Cart cart = getOrCreateCart(userId);
            CartItem item = cartItemRepository.findById(itemId).orElse(null);
            
            if (item == null || !item.getCartId().equals(cart.getId())) {
                response.put("success", false);
                response.put("message", "Item not found in your cart");
                return ResponseEntity.ok(response);
            }

            cartItemRepository.delete(item);
            response.put("success", true);
            response.put("message", "Item removed from cart");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }

    // View cart page
    @GetMapping("/customer/cart")
    public String viewCart(HttpSession session, Model model) {
        Integer userId = (Integer) session.getAttribute("user_id");
        if (userId == null) {
            return "redirect:/login";
        }

        try {
            Cart cart = getOrCreateCart(userId);
            List<CartItem> cartItems = cartItemRepository.findByCartId(cart.getId());

        // Enrich cart items with item details
        List<Map<String, Object>> enrichedItems = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        int totalItems = 0;
        boolean hasPhysicalItems = false;

        for (CartItem item : cartItems) {
            Map<String, Object> itemData = new HashMap<>();
            itemData.put("cartItemId", item.getId());
            itemData.put("itemType", item.getItemType().name());
            itemData.put("itemId", item.getItemId());
            itemData.put("quantity", item.getQuantity());
            itemData.put("unitPrice", item.getUnitPrice());
            itemData.put("rentalStart", item.getRentalStart());
            itemData.put("rentalEnd", item.getRentalEnd());
            
            // Parse meta
            Map<String, String> meta = new HashMap<>();
            if (item.getMeta() != null && !item.getMeta().isEmpty()) {
                try {
                    // Simple JSON parsing
                    String metaStr = item.getMeta().replace("{", "").replace("}", "").replace("\"", "");
                    String[] parts = metaStr.split(":");
                    if (parts.length == 2) {
                        meta.put("service_location", parts[1].trim());
                    }
                } catch (Exception e) {
                    // Ignore parsing errors
                }
            }
            itemData.put("meta", meta);

            BigDecimal itemTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));

            // For cars, calculate based on rental days
            long days = 0;
            if (item.getItemType() == CartItem.ItemType.car && item.getRentalStart() != null && item.getRentalEnd() != null) {
                days = java.time.temporal.ChronoUnit.DAYS.between(item.getRentalStart(), item.getRentalEnd());
                if (days == 0) days = 1;
                itemTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(days)).multiply(BigDecimal.valueOf(item.getQuantity()));
            }
            itemData.put("days", days);

            // Get item details
            switch (item.getItemType()) {
                case car:
                    Car car = carRepository.findById(item.getItemId()).orElse(null);
                    if (car != null) {
                        itemData.put("name", car.getName());
                        itemData.put("description", car.getDescription());
                        itemData.put("spec", car.getSeats() + " Seats • " + car.getTransmission() + " • " + car.getFuelType());
                        hasPhysicalItems = true;
                    }
                    break;
                case part:
                    Part part = partRepository.findById(item.getItemId()).orElse(null);
                    if (part != null) {
                        itemData.put("name", part.getName());
                        itemData.put("description", part.getDescription());
                        itemData.put("spec", part.getCategory() + " • SKU: " + part.getSku());
                        hasPhysicalItems = true;
                    }
                    break;
                case service:
                    Service service = serviceRepository.findById(item.getItemId()).orElse(null);
                    if (service != null) {
                        itemData.put("name", service.getName());
                        itemData.put("description", service.getDescription());
                        itemData.put("spec", service.getServiceType());
                    }
                    break;
                case course:
                    DrivingCourse course = drivingCourseRepository.findById(item.getItemId()).orElse(null);
                    if (course != null) {
                        itemData.put("name", course.getName());
                        itemData.put("description", course.getDescription());
                        itemData.put("spec", course.getLevel() + " • " + course.getDuration() + " • " + course.getVehicleType());
                    }
                    break;
            }

            itemData.put("subtotal", itemTotal);
            enrichedItems.add(itemData);
            subtotal = subtotal.add(itemTotal);
            totalItems += item.getQuantity();
        }

        BigDecimal deliveryCharge = hasPhysicalItems ? BigDecimal.valueOf(60) : BigDecimal.ZERO;
        BigDecimal grandTotal = subtotal.add(deliveryCharge);

        // Group items by type
        Map<String, List<Map<String, Object>>> groupedItems = new HashMap<>();
        groupedItems.put("car", new ArrayList<>());
        groupedItems.put("service", new ArrayList<>());
        groupedItems.put("part", new ArrayList<>());
        groupedItems.put("course", new ArrayList<>());

        for (Map<String, Object> item : enrichedItems) {
            String itemType = (String) item.get("itemType");
            groupedItems.get(itemType).add(item);
        }

            model.addAttribute("cartItems", enrichedItems);
            model.addAttribute("groupedItems", groupedItems);
            model.addAttribute("subtotal", subtotal);
            model.addAttribute("deliveryCharge", deliveryCharge);
            model.addAttribute("grandTotal", grandTotal);
            model.addAttribute("totalItems", totalItems);
            model.addAttribute("hasPhysicalItems", hasPhysicalItems);

            return "customer/cart";
        } catch (Exception e) {
            e.printStackTrace();
            // Initialize empty cart on error
            model.addAttribute("cartItems", new ArrayList<>());
            Map<String, List<Map<String, Object>>> emptyGroupedItems = new HashMap<>();
            emptyGroupedItems.put("car", new ArrayList<>());
            emptyGroupedItems.put("service", new ArrayList<>());
            emptyGroupedItems.put("part", new ArrayList<>());
            emptyGroupedItems.put("course", new ArrayList<>());
            model.addAttribute("groupedItems", emptyGroupedItems);
            model.addAttribute("subtotal", BigDecimal.ZERO);
            model.addAttribute("deliveryCharge", BigDecimal.ZERO);
            model.addAttribute("grandTotal", BigDecimal.ZERO);
            model.addAttribute("totalItems", 0);
            model.addAttribute("hasPhysicalItems", false);
            return "customer/cart";
        }
    }

    // Update cart item
    @PostMapping("/cart/update")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updateCartItem(
            @RequestParam Integer itemId,
            @RequestParam(required = false) Integer quantity,
            @RequestParam(required = false) String rentalStart,
            @RequestParam(required = false) String rentalEnd,
            @RequestParam(required = false) String serviceLocation,
            HttpSession session) {

        Map<String, Object> response = new HashMap<>();
        
        Integer userId = (Integer) session.getAttribute("user_id");
        if (userId == null) {
            response.put("success", false);
            response.put("message", "Please login first");
            return ResponseEntity.ok(response);
        }

        try {
            Cart cart = getOrCreateCart(userId);
            CartItem item = cartItemRepository.findById(itemId).orElse(null);
            
            if (item == null || !item.getCartId().equals(cart.getId())) {
                response.put("success", false);
                response.put("message", "Item not found");
                return ResponseEntity.ok(response);
            }

            if (quantity != null && quantity > 0) {
                item.setQuantity(quantity);
            }

            if (rentalStart != null && !rentalStart.isEmpty()) {
                item.setRentalStart(LocalDate.parse(rentalStart));
            }
            if (rentalEnd != null && !rentalEnd.isEmpty()) {
                item.setRentalEnd(LocalDate.parse(rentalEnd));
            }

            if (serviceLocation != null && !serviceLocation.isEmpty()) {
                item.setMeta("{\"service_location\":\"" + serviceLocation + "\"}");
            }

            cartItemRepository.save(item);

            // Calculate new total
            BigDecimal itemTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            if (item.getItemType() == CartItem.ItemType.car && item.getRentalStart() != null && item.getRentalEnd() != null) {
                long days = java.time.temporal.ChronoUnit.DAYS.between(item.getRentalStart(), item.getRentalEnd());
                if (days == 0) days = 1;
                itemTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(days)).multiply(BigDecimal.valueOf(item.getQuantity()));
            }

            response.put("success", true);
            response.put("message", "Item updated");
            response.put("new_total", itemTotal);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }

    // Calculate cart totals
    @PostMapping("/cart/calculate")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> calculateTotal(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        Integer userId = (Integer) session.getAttribute("user_id");
        if (userId == null) {
            response.put("subtotal", 0);
            response.put("total_items", 0);
            return ResponseEntity.ok(response);
        }

        try {
            Cart cart = getOrCreateCart(userId);
            List<CartItem> cartItems = cartItemRepository.findByCartId(cart.getId());

            BigDecimal subtotal = BigDecimal.ZERO;
            int totalItems = 0;

            for (CartItem item : cartItems) {
                BigDecimal itemTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                
                if (item.getItemType() == CartItem.ItemType.car && item.getRentalStart() != null && item.getRentalEnd() != null) {
                    long days = java.time.temporal.ChronoUnit.DAYS.between(item.getRentalStart(), item.getRentalEnd());
                    if (days == 0) days = 1;
                    itemTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(days)).multiply(BigDecimal.valueOf(item.getQuantity()));
                }

                subtotal = subtotal.add(itemTotal);
                totalItems += item.getQuantity();
            }

            response.put("subtotal", subtotal);
            response.put("total_items", totalItems);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("subtotal", 0);
            response.put("total_items", 0);
            return ResponseEntity.ok(response);
        }
    }

    // Checkout - Create order from cart
    @PostMapping("/customer/cart/checkout")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> checkout(@RequestBody Map<String, Object> payload, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        Integer userId = (Integer) session.getAttribute("user_id");
        if (userId == null) {
            response.put("success", false);
            response.put("message", "Please login first");
            return ResponseEntity.status(401).body(response);
        }

        try {
            // Validate required fields
            String customerName = (String) payload.get("customerName");
            String customerEmail = (String) payload.get("customerEmail");
            String customerPhone = (String) payload.get("customerPhone");
            String customerAddress = (String) payload.get("customerAddress");

            if (customerName == null || customerName.trim().isEmpty() ||
                customerEmail == null || customerEmail.trim().isEmpty() ||
                customerPhone == null || customerPhone.trim().isEmpty() ||
                customerAddress == null || customerAddress.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "All customer information fields are required");
                return ResponseEntity.badRequest().body(response);
            }

            Cart cart = getOrCreateCart(userId);
            List<CartItem> cartItems = cartItemRepository.findByCartId(cart.getId());

            if (cartItems.isEmpty()) {
                response.put("success", false);
                response.put("message", "Cart is empty");
                return ResponseEntity.badRequest().body(response);
            }

            // Calculate totals
            BigDecimal subtotal = BigDecimal.ZERO;
            boolean hasPhysicalItems = false;

            for (CartItem item : cartItems) {
                BigDecimal itemTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                
                if (item.getItemType() == CartItem.ItemType.car && item.getRentalStart() != null && item.getRentalEnd() != null) {
                    long days = java.time.temporal.ChronoUnit.DAYS.between(item.getRentalStart(), item.getRentalEnd());
                    if (days == 0) days = 1;
                    itemTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(days)).multiply(BigDecimal.valueOf(item.getQuantity()));
                }

                if (item.getItemType() == CartItem.ItemType.car || item.getItemType() == CartItem.ItemType.part) {
                    hasPhysicalItems = true;
                }

                subtotal = subtotal.add(itemTotal);
            }

            BigDecimal deliveryCharge = hasPhysicalItems ? BigDecimal.valueOf(60) : BigDecimal.ZERO;
            BigDecimal grandTotal = subtotal.add(deliveryCharge);

            // Generate order number
            String orderNumber = "ORD-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")) + "-" + (int)(Math.random() * 1000);

            // Create order
            Order order = new Order();
            order.setUserId(userId);
            order.setOrderNumber(orderNumber);
            order.setSubtotal(subtotal);
            order.setTotalAmount(grandTotal);
            order.setPaidStatus(Order.PaidStatus.paid); // Assuming immediate payment
            order.setCustomerName(customerName.trim());
            order.setCustomerEmail(customerEmail.trim());
            order.setCustomerPhone(customerPhone.trim());
            order.setCustomerAddress(customerAddress.trim());
            order.setOrderDate(LocalDateTime.now());
            order.setPaidDate(LocalDateTime.now());
            
            order = orderRepository.save(order);

            // Create order items from cart items
            for (CartItem cartItem : cartItems) {
                OrderItem orderItem = new OrderItem();
                orderItem.setOrderId(order.getId());
                orderItem.setItemType(OrderItem.ItemType.valueOf(cartItem.getItemType().name()));
                orderItem.setItemId(cartItem.getItemId());
                orderItem.setQuantity(cartItem.getQuantity());
                orderItem.setUnitPrice(cartItem.getUnitPrice());
                orderItem.setRentalStart(cartItem.getRentalStart());
                orderItem.setRentalEnd(cartItem.getRentalEnd());

                // Calculate total price
                BigDecimal itemTotal = cartItem.getUnitPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
                if (cartItem.getItemType() == CartItem.ItemType.car && cartItem.getRentalStart() != null && cartItem.getRentalEnd() != null) {
                    long days = java.time.temporal.ChronoUnit.DAYS.between(cartItem.getRentalStart(), cartItem.getRentalEnd());
                    if (days == 0) days = 1;
                    itemTotal = cartItem.getUnitPrice().multiply(BigDecimal.valueOf(days)).multiply(BigDecimal.valueOf(cartItem.getQuantity()));
                }
                orderItem.setTotalPrice(itemTotal);

                // Get item name and details
                String itemName = "";
                Map<String, Object> specMap = new HashMap<>();
                
                switch (cartItem.getItemType()) {
                    case car:
                        Car car = carRepository.findById(cartItem.getItemId()).orElse(null);
                        if (car != null) {
                            itemName = car.getName();
                            specMap.put("description", car.getDescription());
                            specMap.put("spec", car.getSeats() + " Seats • " + car.getTransmission() + " • " + car.getFuelType());
                        }
                        break;
                    case part:
                        Part part = partRepository.findById(cartItem.getItemId()).orElse(null);
                        if (part != null) {
                            itemName = part.getName();
                            specMap.put("description", part.getDescription());
                            specMap.put("spec", part.getCategory() + " • SKU: " + part.getSku());
                        }
                        break;
                    case service:
                        Service service = serviceRepository.findById(cartItem.getItemId()).orElse(null);
                        if (service != null) {
                            itemName = service.getName();
                            specMap.put("description", service.getDescription());
                            specMap.put("spec", service.getServiceType());
                        }
                        // Parse service location from meta
                        if (cartItem.getMeta() != null && !cartItem.getMeta().isEmpty()) {
                            try {
                                String metaStr = cartItem.getMeta().replace("{", "").replace("}", "").replace("\"", "");
                                String[] parts = metaStr.split(":");
                                if (parts.length == 2) {
                                    orderItem.setLocation(parts[1].trim());
                                }
                            } catch (Exception e) {
                                // Ignore
                            }
                        }
                        break;
                    case course:
                        DrivingCourse course = drivingCourseRepository.findById(cartItem.getItemId()).orElse(null);
                        if (course != null) {
                            itemName = course.getName();
                            specMap.put("description", course.getDescription());
                            specMap.put("spec", course.getLevel() + " • " + course.getDuration() + " • " + course.getVehicleType());
                        }
                        break;
                }

                orderItem.setItemName(itemName);
                specMap.put("original_item_id", cartItem.getItemId());
                specMap.put("captured_at", LocalDateTime.now().toString());
                
                // Convert specMap to JSON string
                StringBuilder jsonSpec = new StringBuilder("{");
                jsonSpec.append("\"description\":\"").append(specMap.getOrDefault("description", "")).append("\",");
                jsonSpec.append("\"spec\":\"").append(specMap.getOrDefault("spec", "")).append("\",");
                jsonSpec.append("\"original_item_id\":").append(specMap.getOrDefault("original_item_id", 0)).append(",");
                jsonSpec.append("\"captured_at\":\"").append(specMap.getOrDefault("captured_at", "")).append("\"");
                jsonSpec.append("}");
                orderItem.setSpecifications(jsonSpec.toString());

                orderItemRepository.save(orderItem);
            }

            // Clear cart after successful order
            cartItemRepository.deleteByCartId(cart.getId());

            response.put("success", true);
            response.put("message", "Order placed successfully!");
            response.put("orderNumber", orderNumber);
            response.put("orderId", order.getId());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Error processing order: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    // Clear all items from cart
    @PostMapping("/cart/clear-all")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> clearCart(HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        Integer userId = (Integer) session.getAttribute("user_id");
        if (userId == null) {
            response.put("success", false);
            response.put("message", "Please login first");
            return ResponseEntity.status(401).body(response);
        }

        try {
            Cart cart = getOrCreateCart(userId);
            cartItemRepository.deleteByCartId(cart.getId());
            response.put("success", true);
            response.put("message", "All items removed from cart");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Error clearing cart: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}
