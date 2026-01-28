package com.example.loginapp.repository;

import com.example.loginapp.entity.Car;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarRepository extends JpaRepository<Car, Integer> {
    // later you can add custom queries if needed
}
