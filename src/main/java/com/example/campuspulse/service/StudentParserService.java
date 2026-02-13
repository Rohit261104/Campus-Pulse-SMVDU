package com.example.campuspulse.service;

import com.example.campuspulse.model.Department;
import com.example.campuspulse.model.Program;
import com.example.campuspulse.model.User;
import com.example.campuspulse.repository.DepartmentRepository;
import com.example.campuspulse.repository.ProgramRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

/**
 * Parses student email to extract admission info.
 *
 * Email format: 23bcs060@smvdu.ac.in
 * Breakdown:
 * - 23 = admission year (2023)
 * - bcs = department code
 * - 060 = roll number
 */
@Service
public class StudentParserService {

    private final DepartmentRepository departmentRepository;
    private final ProgramRepository programRepository;

    @Autowired
    public StudentParserService(DepartmentRepository departmentRepository,
                                ProgramRepository programRepository) {
        this.departmentRepository = departmentRepository;
        this.programRepository = programRepository;
    }

    /**
     * Extract student info from email and populate User fields.
     *
     * @param user User object to populate
     */
    public void parseAndFillStudentData(User user) {
        String email = user.getEmail();

        // Extract username part (before @)
        // Example: 23bcs060@smvdu.ac.in → 23bcs060
        String username = email.split("@")[0];

        // Validate format: 2 digits + 3 letters + 3 digits
        if (!username.matches("\\d{2}[a-zA-Z]{3}\\d{3}")) {
            throw new RuntimeException("Invalid student email format: " + email);
        }

        // ==========================================
        // PARSE EMAIL COMPONENTS
        // ==========================================

        // Year: first 2 characters (23 → 2023)
        String yearCode = username.substring(0, 2);
        int admissionYear = 2000 + Integer.parseInt(yearCode);

        // Department code: next 3 characters (bcs)
        String deptCode = username.substring(2, 5).toLowerCase();

        // Roll number: remaining characters (060)
        String rollNumber = username.substring(5);

        // ==========================================
        // LOOKUP DEPARTMENT
        // ==========================================

        Department department = departmentRepository.findByCode(deptCode)
                .orElseThrow(() -> new RuntimeException(
                        "Unknown department code: " + deptCode
                ));

        // ==========================================
        // LOOKUP PROGRAM (assume BTech for now)
        // ==========================================

        Program program = programRepository.findByCode("btech")
                .orElseThrow(() -> new RuntimeException(
                        "BTech program not found"
                ));

        // ==========================================
        // COMPUTE CURRENT YEAR
        // ==========================================

        int currentYear = LocalDate.now().getYear();
        int yearsPassed = currentYear - admissionYear + 1;

        // Current year should be between 1 and program duration
        int studentYear = Math.min(yearsPassed, program.getDurationYears());

        // ==========================================
        // COMPUTE ALUMNI STATUS
        // ==========================================

        boolean isAlumni = yearsPassed > program.getDurationYears();

        // ==========================================
        // POPULATE USER FIELDS
        // ==========================================

        user.setEntryNumber(username);
        user.setAdmissionYear(admissionYear);
        user.setDepartment(department);
        user.setProgram(program);
        user.setCurrentYear(studentYear);
        user.setIsAlumni(isAlumni);

        System.out.println("📧 Parsed student email: " + email);
        System.out.println("   - Admission Year: " + admissionYear);
        System.out.println("   - Department: " + department.getName());
        System.out.println("   - Current Year: " + studentYear);
        System.out.println("   - Alumni: " + isAlumni);
    }

    /**
     * Check if email matches student pattern.
     */
    public boolean isStudentEmail(String email) {
        String username = email.split("@")[0];
        return username.matches("\\d{2}[a-zA-Z]{3}\\d{3}");
    }
}