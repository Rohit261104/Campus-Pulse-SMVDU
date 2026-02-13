package com.example.campuspulse.model;

import jakarta.persistence.*;

/**
 * Represents an academic program (BTech, MTech, BCA, MCA, etc.).
 * Each program belongs to a department and has a duration.
 */
@Entity
@Table(name = "programs")
public class Program {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Program code: btech, mtech, bca, mca, integrated
     */
    @Column(unique = true, nullable = false, length = 20)
    private String code;

    /**
     * Full name: Bachelor of Technology
     */
    @Column(nullable = false, length = 200)
    private String name;

    /**
     * Which department does this program belong to?
     *
     * @ManyToOne means: Many programs can belong to one department
     * Example: BTech CSE, MTech CSE both belong to CSE department
     */
    @ManyToOne
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    /**
     * Program type: UG, PG, INTEGRATED, DIPLOMA
     */
    @Column(nullable = false, length = 20)
    private String programType;

    /**
     * Duration in years: 3, 4, 5
     */
    @Column(nullable = false)
    private Integer durationYears;

    /**
     * Does this program allow early exit?
     * Example: 5-year integrated program allows exit after 3 years
     */
    @Column(nullable = false)
    private Boolean hasEarlyExit = false;

    /**
     * If hasEarlyExit = true, at which year can student exit?
     * Example: 3 (exit after 3rd year with BTech degree)
     */
    private Integer earlyExitYear;

    // ==========================================
    // CONSTRUCTORS
    // ==========================================

    public Program() {}

    public Program(String code, String name, Department department,
                   String programType, Integer durationYears) {
        this.code = code;
        this.name = name;
        this.department = department;
        this.programType = programType;
        this.durationYears = durationYears;
        this.hasEarlyExit = false;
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

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public String getProgramType() {
        return programType;
    }

    public void setProgramType(String programType) {
        this.programType = programType;
    }

    public Integer getDurationYears() {
        return durationYears;
    }

    public void setDurationYears(Integer durationYears) {
        this.durationYears = durationYears;
    }

    public Boolean getHasEarlyExit() {
        return hasEarlyExit;
    }

    public void setHasEarlyExit(Boolean hasEarlyExit) {
        this.hasEarlyExit = hasEarlyExit;
    }

    public Integer getEarlyExitYear() {
        return earlyExitYear;
    }

    public void setEarlyExitYear(Integer earlyExitYear) {
        this.earlyExitYear = earlyExitYear;
    }
}