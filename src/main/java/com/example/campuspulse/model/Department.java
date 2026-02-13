package com.example.campuspulse.model;

import jakarta.persistence.*;

/**
 * Represents a university department (e.g., CSE, Mechanical, ECE).
 * Each department has a unique code (bcs, bme, bec) and full name.
 */
@Entity
@Table(name = "departments")
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Short code: bcs, bec, bme, bce, etc.
     * Used in student emails: 23bcs060
     */
    @Column(unique = true, nullable = false, length = 10)
    private String code;

    /**
     * Full name: Computer Science & Engineering
     */
    @Column(nullable = false, length = 200)
    private String name;

    // ==========================================
    // CONSTRUCTORS
    // ==========================================

    public Department() {}

    public Department(String code, String name) {
        this.code = code;
        this.name = name;
    }

    // ==========================================
    // GETTERS AND SETTERS
    // ==========================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "Department{" +
                "id=" + id +
                ", code='" + code + '\'' +
                ", name='" + name + '\'' +
                '}';
    }
}