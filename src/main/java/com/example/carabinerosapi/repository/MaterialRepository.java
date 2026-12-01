package com.example.carabinerosapi.repository;

import com.example.carabinerosapi.model.Material;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MaterialRepository extends JpaRepository<Material, Long> {
}
