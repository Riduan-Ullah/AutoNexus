package com.example.loginapp.repository;

import com.example.loginapp.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Integer> {
    Optional<Order> findByOrderNumber(String orderNumber);
    List<Order> findByUserIdOrderByOrderDateDesc(Integer userId);
}
