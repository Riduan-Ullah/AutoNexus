package com.example.loginapp.repository;

import com.example.loginapp.entity.Service;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceRepository extends JpaRepository<Service, Integer> {
    List<Service> findByServiceType(String serviceType);
}
