package com.example.loginapp.repository;

import com.example.loginapp.entity.Part;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PartRepository extends JpaRepository<Part, Integer> {
    // later you can add custom queries if needed
}
