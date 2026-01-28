package com.example.loginapp.repository;

import com.example.loginapp.entity.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface WishlistRepository extends JpaRepository<Wishlist, Integer> {
    Optional<Wishlist> findByUserIdAndItemTypeAndItemId(Integer userId, Wishlist.ItemType itemType, Integer itemId);
    List<Wishlist> findByUserIdOrderByAddedAtDesc(Integer userId);
    @Transactional
    void deleteByUserIdAndItemTypeAndItemId(Integer userId, Wishlist.ItemType itemType, Integer itemId);
    @Transactional
    void deleteByUserId(Integer userId);
    int countByUserId(Integer userId);
}
