package com.example.loginapp.repository;

import com.example.loginapp.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Integer> {
    Optional<Cart> findFirstByUserIdOrderByCreatedAtDesc(Integer userId);
}
