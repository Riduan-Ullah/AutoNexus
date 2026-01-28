package com.example.loginapp.repository;

import com.example.loginapp.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Integer> {
    List<CartItem> findByCartId(Integer cartId);

    @org.springframework.transaction.annotation.Transactional
    void deleteByCartId(Integer cartId);

    Optional<CartItem> findByCartIdAndItemTypeAndItemId(Integer cartId, CartItem.ItemType itemType, Integer itemId);
}
