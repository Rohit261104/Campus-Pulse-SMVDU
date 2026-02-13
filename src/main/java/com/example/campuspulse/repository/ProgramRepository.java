package com.example.campuspulse.repository;

import com.example.campuspulse.model.Program;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProgramRepository extends JpaRepository<Program, Long> {

    /**
     * Find program by code (e.g., "btech", "mtech").
     */
    Optional<Program> findByCode(String code);

    /**
     * Find all programs in a department.
     *
     * Spring generates:
     * SELECT * FROM programs WHERE department_id = ?
     */
    List<Program> findByDepartmentId(Long departmentId);
}