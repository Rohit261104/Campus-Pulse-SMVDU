package com.parag.campuspulse.config;

import com.parag.campuspulse.model.*;
import com.parag.campuspulse.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner loadSchoolsAndPrograms(
            SchoolRepository schoolRepository,
            ProgramRepository programRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            VenueRepository venueRepository,
            EventCategoryRepository eventCategoryRepository) {

        return args -> {

            // ==========================================
            // STEP 0: CREATE FIRST ADMIN IF FRESH SYSTEM
            // ==========================================

            if (userRepository.count() == 0) {
                System.out.println("👑 Fresh system detected. Creating first admin...");

                String adminEmail = "admin@smvdu.ac.in";
                String defaultPassword = "admin";
                String hashedPassword = passwordEncoder.encode(defaultPassword);

                User firstAdmin = new User(adminEmail, hashedPassword, UserRole.SYSTEM_ADMIN);
                firstAdmin.setMustChangePassword(true);

                userRepository.save(firstAdmin);

                System.out.println("✅ First admin created!");
                System.out.println("   Email:    " + adminEmail);
                System.out.println("   Password: " + defaultPassword);
                System.out.println("   ⚠️  Login blocked until password is changed!");
                System.out.println();
            }

            // ==========================================
            // STEP 1: LOAD SCHOOLS AND PROGRAMS
            // ==========================================

            if (schoolRepository.count() > 0) {
                System.out.println("✅ Schools and programs already loaded");

                // Check if venues and categories are loaded
                if (venueRepository.count() > 0 && eventCategoryRepository.count() > 0) {
                    System.out.println("✅ Venues and categories already loaded");
                    return;
                }
                // If not, continue to load them below
            } else {
                System.out.println("📚 Loading SMVDU schools and programs...");

                // ==========================================
                // CREATE SCHOOLS
                // ==========================================

                // Faculty of Engineering
                School cse = schoolRepository.save(
                        new School("CSE", "School of Computer Science & Engineering", "Engineering")
                );
                School ece = schoolRepository.save(
                        new School("ECE", "School of Electronics & Communication Engineering", "Engineering")
                );
                School mech = schoolRepository.save(
                        new School("MECH", "School of Mechanical Engineering", "Engineering")
                );
                School civil = schoolRepository.save(
                        new School("CIVIL", "School of Civil Engineering", "Engineering")
                );
                School ee = schoolRepository.save(
                        new School("EE", "School of Electrical Engineering", "Engineering")
                );
                School energy = schoolRepository.save(
                        new School("ENERGY", "School of Energy Management", "Engineering")
                );
                School arch = schoolRepository.save(
                        new School("ARCH", "School of Architecture & Landscape Design", "Engineering")
                );

                // Faculty of Sciences
                School physics = schoolRepository.save(
                        new School("PHYSICS", "School of Physics", "Sciences")
                );
                School math = schoolRepository.save(
                        new School("MATH", "School of Mathematics", "Sciences")
                );
                School biotech = schoolRepository.save(
                        new School("BIOTECH", "School of Biotechnology", "Sciences")
                );

                // Faculty of Management
                School business = schoolRepository.save(
                        new School("BUSINESS", "School of Business", "Management")
                );
                School econ = schoolRepository.save(
                        new School("ECON", "School of Economics", "Management")
                );

                // Faculty of Humanities
                School phil = schoolRepository.save(
                        new School("PHIL", "School of Philosophy & Culture", "Humanities")
                );
                School lang = schoolRepository.save(
                        new School("LANG", "School of Languages & Literature", "Humanities")
                );

                // Other
                School design = schoolRepository.save(
                        new School("DESIGN", "School of Design", "Other")
                );
                School nursing = schoolRepository.save(
                        new School("NURSING", "SMVD College of Nursing", "Other")
                );

                System.out.println("✅ Created " + schoolRepository.count() + " schools");

                // ==========================================
                // CREATE PROGRAMS
                // ==========================================

                // -------------------------------------
                // 4-YEAR BTECH - OLD SYSTEM (21-25)
                // -------------------------------------

                programRepository.save(new Program(
                        "bcs", "BTech Computer Science & Engineering", cse, "UG", 4
                ));

                programRepository.save(new Program(
                        "bec", "BTech Electronics & Communication Engineering", ece, "UG", 4
                ));

                programRepository.save(new Program(
                        "bee", "BTech Electrical Engineering", ee, "UG", 4
                ));

                programRepository.save(new Program(
                        "bme", "BTech Mechanical Engineering", mech, "UG", 4
                ));

                programRepository.save(new Program(
                        "bce", "BTech Civil Engineering", civil, "UG", 4
                ));

                // -------------------------------------
                // 4-YEAR BTECH - NEW (24-25 only)
                // -------------------------------------

                // BTech Mathematics & Computing (started 2024) - MATH school
                Program bcm = new Program(
                        "bcm", "BTech Mathematics & Computing", math, "UG", 4
                );
                bcm.setAvailableFromYear(2024);
                programRepository.save(bcm);

                // BTech Biotechnology (started 2024)
                Program bib = new Program(
                        "bib", "BTech Biotechnology", biotech, "UG", 4
                );
                bib.setAvailableFromYear(2024);
                programRepository.save(bib);

                // -------------------------------------
                // 5-YEAR PROGRAMS - ALL YEARS
                // -------------------------------------

                // B.Arch (available for all years)
                programRepository.save(new Program(
                        "bar", "Bachelor of Architecture", arch, "UG", 5
                ));

                // -------------------------------------
                // 5-YEAR PROGRAMS - NEW (24-25 only)
                // -------------------------------------

                // B.Design (started 2024)
                Program bbd = new Program(
                        "bbd", "Bachelor of Design", design, "UG", 5
                );
                bbd.setAvailableFromYear(2024);
                programRepository.save(bbd);

                // -------------------------------------
                // 5-YEAR INTEGRATED - OLD (21-23 only)
                // Last batch: 2023, not available from 2024
                // -------------------------------------

                Program ibb = new Program(
                        "ibb", "Integrated BBA-MBA", business, "INTEGRATED", 5
                );
                ibb.setHasEarlyExit(true);
                ibb.setEarlyExitYear(3);
                ibb.setAvailableUntilYear(2023);
                programRepository.save(ibb);

                Program ibe = new Program(
                        "ibe", "Integrated BA-MA English", lang, "INTEGRATED", 5
                );
                ibe.setHasEarlyExit(true);
                ibe.setEarlyExitYear(3);
                ibe.setAvailableUntilYear(2023);
                programRepository.save(ibe);

                Program ibp = new Program(
                        "ibp", "Integrated BA-MA Philosophy", phil, "INTEGRATED", 5
                );
                ibp.setHasEarlyExit(true);
                ibp.setEarlyExitYear(3);
                ibp.setAvailableUntilYear(2023);
                programRepository.save(ibp);

                Program ibo = new Program(
                        "ibo", "Integrated BSc-MSc Biotechnology", biotech, "INTEGRATED", 5
                );
                ibo.setHasEarlyExit(true);
                ibo.setEarlyExitYear(3);
                ibo.setAvailableUntilYear(2023);
                programRepository.save(ibo);

                Program iby = new Program(
                        "iby", "Integrated BSc-MSc Physics", physics, "INTEGRATED", 5
                );
                iby.setHasEarlyExit(true);
                iby.setEarlyExitYear(3);
                iby.setAvailableUntilYear(2023);
                programRepository.save(iby);

                Program ibm = new Program(
                        "ibm", "Integrated BSc-MSc Mathematics", math, "INTEGRATED", 5
                );
                ibm.setHasEarlyExit(true);
                ibm.setEarlyExitYear(3);
                ibm.setAvailableUntilYear(2023);
                programRepository.save(ibm);

                Program iba = new Program(
                        "iba", "Integrated BA-MA Economics", econ, "INTEGRATED", 5
                );
                iba.setHasEarlyExit(true);
                iba.setEarlyExitYear(3);
                iba.setAvailableUntilYear(2023);
                programRepository.save(iba);

                // -------------------------------------
                // 4-YEAR FYUP - NEW (24-25 only)
                // -------------------------------------

                Program bbb = new Program(
                        "bbb", "BBA (4-year FYUP)", business, "UG", 4
                );
                bbb.setAvailableFromYear(2024);
                programRepository.save(bbb);

                Program bba = new Program(
                        "bba", "BA Economics (4-year FYUP)", econ, "UG", 4
                );
                bba.setAvailableFromYear(2024);
                programRepository.save(bba);

                Program bbe = new Program(
                        "bbe", "BA English (4-year FYUP)", lang, "UG", 4
                );
                bbe.setAvailableFromYear(2024);
                programRepository.save(bbe);

                Program bbo = new Program(
                        "bbo", "BSc Biotechnology (4-year FYUP)", biotech, "UG", 4
                );
                bbo.setAvailableFromYear(2024);
                programRepository.save(bbo);

                Program bby = new Program(
                        "bby", "BSc Physics (4-year FYUP)", physics, "UG", 4
                );
                bby.setAvailableFromYear(2024);
                programRepository.save(bby);

                Program bbm = new Program(
                        "bbm", "BSc Mathematics (4-year FYUP)", math, "UG", 4
                );
                bbm.setAvailableFromYear(2024);
                programRepository.save(bbm);

                // -------------------------------------
                // 4-YEAR OTHER - NEW (24-25 only)
                // -------------------------------------

                Program bdd = new Program(
                        "bdd", "Design Your Degree", design, "UG", 4
                );
                bdd.setAvailableFromYear(2024);
                programRepository.save(bdd);

                // -------------------------------------
                // 3-YEAR PROGRAMS - ALL YEARS
                // -------------------------------------

                programRepository.save(new Program(
                        "bns", "BSc Nursing", nursing, "UG", 3
                ));

                // -------------------------------------
                // 2-YEAR PG PROGRAMS - ALL YEARS
                // -------------------------------------

                programRepository.save(new Program(
                        "mmb", "Master of Business Administration", business, "PG", 2
                ));

                programRepository.save(new Program(
                        "men", "MA English", lang, "PG", 2
                ));

                programRepository.save(new Program(
                        "mvs", "MA Sanskrit", lang, "PG", 2
                ));

                programRepository.save(new Program(
                        "mmp", "MA Philosophy", phil, "PG", 2
                ));

                programRepository.save(new Program(
                        "meo", "MA Economics", econ, "PG", 2
                ));

                programRepository.save(new Program(
                        "mms", "MTech Computer Science & Engineering", cse, "PG", 2
                ));

                programRepository.save(new Program(
                        "msm", "MTech Mechanical Engineering", mech, "PG", 2
                ));

                programRepository.save(new Program(
                        "mmc", "MTech Electronics & Communication Engineering", ece, "PG", 2
                ));

                programRepository.save(new Program(
                        "mes", "MTech Energy Management", energy, "PG", 2
                ));

                programRepository.save(new Program(
                        "mpy", "MSc Physics", physics, "PG", 2
                ));

                programRepository.save(new Program(
                        "mbt", "MSc Biotechnology", biotech, "PG", 2
                ));

                programRepository.save(new Program(
                        "mmm", "MSc Mathematics", math, "PG", 2
                ));

                System.out.println("✅ Created " + programRepository.count() + " programs");
                System.out.println("🎉 SMVDU data loading complete!");

                System.out.println("\n📊 Program Summary:");
                System.out.println("   - BTech (all years): 5 programs");
                System.out.println("   - BTech (2024+): 2 programs");
                System.out.println("   - Integrated (2021-2023): 7 programs");
                System.out.println("   - FYUP (2024+): 6 programs");
                System.out.println("   - 5-year programs: 2 programs");
                System.out.println("   - 3-year programs: 1 program");
                System.out.println("   - PG programs: 12 programs");
                System.out.println("   - Total: " + programRepository.count() + " programs");
            }

            // ==========================================
            // STEP 2: LOAD VENUES
            // ==========================================

            if (venueRepository.count() == 0) {
                System.out.println("\n🏛️  Loading venues...");

                // Get CSE and ECE schools for venue assignment
                School cse = schoolRepository.findByCode("CSE").orElse(null);
                School ece = schoolRepository.findByCode("ECE").orElse(null);

                // MANAGED VENUES - CENTRAL (not school-specific)
                Venue matrika = new Venue("Matrika Auditorium", VenueType.MANAGED, 1000);
                matrika.setLocation("Main Academic Block");
                matrika.setApprovalAuthority(VenueApprovalAuthority.CENTRAL_ADMIN);
                matrika.setAmenities("Projector, Sound System, AC, Stage");
                venueRepository.save(matrika);

                Venue lt1 = new Venue("Lecture Theatre 1", VenueType.MANAGED, 200);
                lt1.setLocation("Academic Block A");
                lt1.setApprovalAuthority(VenueApprovalAuthority.CENTRAL_ADMIN);
                lt1.setAmenities("Projector, Microphone");
                venueRepository.save(lt1);

                Venue lt2 = new Venue("Lecture Theatre 2", VenueType.MANAGED, 200);
                lt2.setLocation("Academic Block B");
                lt2.setApprovalAuthority(VenueApprovalAuthority.CENTRAL_ADMIN);
                lt2.setAmenities("Projector, Microphone");
                venueRepository.save(lt2);

                // MANAGED VENUES - SCHOOL-OWNED
                if (cse != null) {
                    Venue cseLab = new Venue("CSE Computer Lab", VenueType.MANAGED, 60);
                    cseLab.setLocation("School of CSE");
                    cseLab.setSchool(cse);
                    cseLab.setApprovalAuthority(VenueApprovalAuthority.SCHOOL);
                    cseLab.setAmenities("60 Computers, Projector, AC");
                    venueRepository.save(cseLab);

                    Venue cseSeminar = new Venue("CSE Seminar Hall", VenueType.MANAGED, 100);
                    cseSeminar.setLocation("School of CSE");
                    cseSeminar.setSchool(cse);
                    cseSeminar.setApprovalAuthority(VenueApprovalAuthority.SCHOOL);
                    cseSeminar.setAmenities("Projector, Whiteboard");
                    venueRepository.save(cseSeminar);
                }

                if (ece != null) {
                    Venue eceSeminar = new Venue("ECE Seminar Hall", VenueType.MANAGED, 120);
                    eceSeminar.setLocation("School of ECE");
                    eceSeminar.setSchool(ece);
                    eceSeminar.setApprovalAuthority(VenueApprovalAuthority.SCHOOL);
                    eceSeminar.setAmenities("Projector, Sound System");
                    venueRepository.save(eceSeminar);
                }

                // MANAGED VENUES - SPORTS
                Venue sportsIndoor = new Venue("Sports Complex Indoor Hall", VenueType.MANAGED, 300);
                sportsIndoor.setLocation("Sports Complex");
                sportsIndoor.setApprovalAuthority(VenueApprovalAuthority.SPORTS_COORDINATOR);
                sportsIndoor.setAmenities("Basketball Court, Badminton Courts");
                venueRepository.save(sportsIndoor);

                // OPEN SPACES (no approval needed)
                Venue redRocks = new Venue("Red Rocks", VenueType.OPEN_SPACE, null);
                redRocks.setLocation("Near Canteen");
                redRocks.setAmenities("Outdoor seating, scenic view");
                venueRepository.save(redRocks);

                Venue bcJunction = new Venue("BC Junction", VenueType.OPEN_SPACE, null);
                bcJunction.setLocation("Boys Hostel Area");
                bcJunction.setAmenities("Open space");
                venueRepository.save(bcJunction);

                Venue sportsGround = new Venue("Sports Ground", VenueType.OPEN_SPACE, null);
                sportsGround.setLocation("Sports Complex");
                sportsGround.setAmenities("Cricket field, Football field");
                venueRepository.save(sportsGround);

                Venue canteenArea = new Venue("Canteen Area", VenueType.OPEN_SPACE, null);
                canteenArea.setLocation("Central Canteen");
                canteenArea.setAmenities("Tables, chairs");
                venueRepository.save(canteenArea);

                System.out.println("✅ Created " + venueRepository.count() + " venues");
                System.out.println("   - Managed (Central): 3");
                System.out.println("   - Managed (School): 3");
                System.out.println("   - Managed (Sports): 1");
                System.out.println("   - Open Spaces: 4");
            }

            // ==========================================
            // STEP 3: LOAD EVENT CATEGORIES
            // ==========================================

            if (eventCategoryRepository.count() == 0) {
                System.out.println("\n🎨 Loading event categories...");

                eventCategoryRepository.save(new EventCategory(
                        "Technical",
                        "Workshops, hackathons, seminars, coding competitions",
                        "#2196F3",
                        "💻"
                ));

                eventCategoryRepository.save(new EventCategory(
                        "Sports",
                        "Tournaments, matches, fitness events",
                        "#4CAF50",
                        "⚽"
                ));

                eventCategoryRepository.save(new EventCategory(
                        "Cultural",
                        "Music, dance, drama, art exhibitions",
                        "#FF5722",
                        "🎭"
                ));

                eventCategoryRepository.save(new EventCategory(
                        "Workshop",
                        "Skill development, training sessions",
                        "#9C27B0",
                        "🛠️"
                ));

                eventCategoryRepository.save(new EventCategory(
                        "Seminar",
                        "Guest lectures, talks, conferences",
                        "#FF9800",
                        "🎤"
                ));

                eventCategoryRepository.save(new EventCategory(
                        "Competition",
                        "Contests, challenges, championships",
                        "#F44336",
                        "🏆"
                ));

                eventCategoryRepository.save(new EventCategory(
                        "Social",
                        "Community service, awareness campaigns, meetups",
                        "#00BCD4",
                        "🤝"
                ));

                eventCategoryRepository.save(new EventCategory(
                        "Academic",
                        "Project presentations, research symposiums",
                        "#673AB7",
                        "📚"
                ));

                System.out.println("✅ Created " + eventCategoryRepository.count() + " categories");
            }

            System.out.println("\n🎉 Data loading complete!");
        };
    }
}