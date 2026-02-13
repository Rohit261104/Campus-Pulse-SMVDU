package com.example.campuspulse.repository;

import com.example.campuspulse.model.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    /**
     * Find department by code (e.g., "bcs", "bme").
     *
     * Spring generates:
     * SELECT * FROM departments WHERE code = ?
     */
    Optional<Department> findByCode(String code);

    /**
     * Check if department code exists.
     *
     * Spring generates:
     * SELECT EXISTS(SELECT 1 FROM departments WHERE code = ?)
     */
    boolean existsByCode(String code);
}