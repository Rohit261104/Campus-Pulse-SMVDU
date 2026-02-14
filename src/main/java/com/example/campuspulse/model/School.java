package com.example.campuspulse.model;

import jakarta.persistence.*;

/**
 * Represents a School/Department at SMVDU.
 * Examples: School of CSE, School of Physics, School of Business
 */
@Entity
@Table(name = "schools")
public class School {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * School code: CSE, ECE, PHYSICS, BUSINESS, etc.
     */
    @Column(unique = true, nullable = false, length = 20)
    private String code;

    /**
     * Full name: School of Computer Science & Engineering
     */
    @Column(nullable = false, length = 200)
    private String name;

    /**
     * Which faculty does this school belong to?
     * Examples: Engineering, Sciences, Management, Humanities
     */
    @Column(nullable = false, length = 100)
    private String faculty;

    // ==========================================
    // CONSTRUCTORS
    // ==========================================

    public School() {}

    public School(String code, String name, String faculty) {
        this.code = code;
        this.name = name;
        this.faculty = faculty;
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

    public String getFaculty() {
        return faculty;
    }

    public void setFaculty(String faculty) {
        this.faculty = faculty;
    }
}