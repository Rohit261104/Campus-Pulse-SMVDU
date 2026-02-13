package com.example.campuspulse.config;

import com.example.campuspulse.model.Department;
import com.example.campuspulse.model.Program;
import com.example.campuspulse.repository.DepartmentRepository;
import com.example.campuspulse.repository.ProgramRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Loads initial data into the database on startup.
 * Only runs if tables are empty (won't duplicate data).
 */
@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner loadDepartmentsAndPrograms(
            DepartmentRepository departmentRepository,
            ProgramRepository programRepository) {

        return args -> {
            // Only load if database is empty
            if (departmentRepository.count() > 0) {
                System.out.println("✅ Departments already loaded");
                return;
            }

            System.out.println("📚 Loading departments and programs...");

            // ==========================================
            // CREATE DEPARTMENTS
            // ==========================================

            Department cse = departmentRepository.save(
                    new Department("bcs", "Computer Science & Engineering")
            );

            Department ece = departmentRepository.save(
                    new Department("bec", "Electronics & Communication Engineering")
            );

            Department mech = departmentRepository.save(
                    new Department("bme", "Mechanical Engineering")
            );

            Department civil = departmentRepository.save(
                    new Department("bce", "Civil Engineering")
            );

            Department biotech = departmentRepository.save(
                    new Department("bbo", "Biotechnology")
            );

            Department electrical = departmentRepository.save(
                    new Department("bee", "Electrical Engineering")
            );

            Department mathComputing = departmentRepository.save(
                    new Department("bcm", "Mathematics & Computing")
            );

            System.out.println("✅ Created " + departmentRepository.count() + " departments");

            // ==========================================
            // CREATE PROGRAMS
            // ==========================================

            // BTech programs (4 years)
            programRepository.save(new Program(
                    "btech", "Bachelor of Technology", cse, "UG", 4
            ));

            // MTech programs (2 years)
            programRepository.save(new Program(
                    "mtech", "Master of Technology", cse, "PG", 2
            ));

            // BCA (3 years)
            programRepository.save(new Program(
                    "bca", "Bachelor of Computer Applications", cse, "UG", 3
            ));

            // MCA (2 years)
            programRepository.save(new Program(
                    "mca", "Master of Computer Applications", cse, "PG", 2
            ));

            // Integrated MTech (5 years, can exit after 3)
            Program integrated = new Program(
                    "integrated", "Integrated MTech", cse, "INTEGRATED", 5
            );
            integrated.setHasEarlyExit(true);
            integrated.setEarlyExitYear(3);
            programRepository.save(integrated);

            System.out.println("✅ Created " + programRepository.count() + " programs");
            System.out.println("🎉 Data loading complete!");
        };
    }
}