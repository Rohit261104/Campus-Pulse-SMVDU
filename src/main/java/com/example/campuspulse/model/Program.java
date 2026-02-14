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
     * Program code: bcs, bec, bba, ibb, etc.
     */
    @Column(unique = true, nullable = false, length = 20)
    private String code;

    /**
     * Full name: BTech Computer Science
     */
    @Column(nullable = false, length = 200)
    private String name;

    /**
     *
     * @ManyToOne means: Many programs can belong to one school
     * Example: BTech CSE, MTech CSE both belong to CSE school
     */
    /**
     * Which school does this program belong to?
     */
    @ManyToOne
    @JoinColumn(name = "school_id", nullable = false)
    private School school;

    /**
     * Program type: UG, PG, INTEGRATED
     */
    @Column(nullable = false, length = 20)
    private String programType;

    /**
     * Duration in years: 2, 3, 4, 5
     */
    @Column(nullable = false)
    private Integer durationYears;

    /**
     * Can students exit early from integrated programs?
     * Example: 5-year Integrated BSc-MSc → exit after 3 with BSc
     */
    @Column(nullable = false)
    private Boolean hasEarlyExit = false;

    /**
     * If hasEarlyExit = true, at which year can student exit?
     * Example: 3 (exit after 3rd year with Integrated programs' degree)
     */
    private Integer earlyExitYear;

    /**
     * Available from which entry year onwards?
     * Example: bbb (4-year BBA) only available from 2024 onwards
     * NULL = available for all years
     */
    private Integer availableFromYear;

    /**
     * Program available until which year?
     * NULL = still available
     * 2023 = last batch was 2023, not available for 24 onwards
     */
    private Integer availableUntilYear;

    // ==========================================
    // CONSTRUCTORS
    // ==========================================

    public Program() {}

    public Program(String code, String name, School school,
                   String programType, Integer durationYears) {
        this.code = code;
        this.name = name;
        this.school = school;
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

    public School getSchool() {
        return school;
    }

    public void setSchool(School school) {
        this.school = school;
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

    public Integer getAvailableFromYear() {
        return availableFromYear;
    }

    public void setAvailableFromYear(Integer availableFromYear) {
        this.availableFromYear = availableFromYear;
    }

    public Integer getAvailableUntilYear() { return availableUntilYear; }
    public void setAvailableUntilYear(Integer availableUntilYear) {
        this.availableUntilYear = availableUntilYear;
    }
}