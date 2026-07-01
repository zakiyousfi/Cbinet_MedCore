package tn.clinique.cabinet.console;

import java.util.Scanner;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import tn.clinique.cabinet.models.Patient;
import tn.clinique.cabinet.service.PatientService;
import tn.clinique.cabinet.service.MedecinService;

/**
 * Console application for text-based interface.
 * Run with: --spring.profiles.active=console
 */
@Configuration
@Profile("console")
public class ConsoleMenu implements CommandLineRunner {

    private final Scanner scanner;
    private final PatientService patientService;
    private final MedecinService medecinService;
    private boolean running = true;

    public ConsoleMenu(PatientService patientService, MedecinService medecinService) {
        this.scanner = new Scanner(System.in);
        this.patientService = patientService;
        this.medecinService = medecinService;
    }

    @Override
    public void run(String... args) {
        printWelcome();
        while (running) {
            printMainMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> handlePatientsMenu();
                case "2" -> handleMedecinsMenu();
                case "3" -> handleRendezVousMenu();
                case "4" -> handleConsultationsMenu();
                case "0" -> {
                    running = false;
                    System.out.println("\nThank you for using Cabinet MedCore. Goodbye!");
                }
                default -> System.out.println("Invalid option. Please try again.");
            }
        }
        scanner.close();
    }

    private void printWelcome() {
        System.out.println("""
            ╔═══════════════════════════════════════════════════════════╗
            ║     CABINET MedCore - CONSOLE INTERFACE                  ║
            ║     Text-based Medical Clinic Management             ║
            ╚═══════════════════════════════════════════════════════════╝
            """);
    }

    private void printMainMenu() {
        System.out.println("""
            
            ──────── MAIN MENU ────────
            [1] Patients Management
            [2] Doctors (Medecins) Management
            [3] Appointments (Rendez-vous)
            [4] Consultations
            [0] Exit
            """);
        System.out.print("Choice> ");
    }

    // ─── PATIENTS MENU ───────────────────────────────────────────────────
    private void handlePatientsMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("""
                
                ──────── PATIENTS MENU ────────
                [1] List all patients
                [2] Add new patient
                [3] Search patient
                [4] Patient details
                [5] Update patient
                [6] Delete patient
                [0] Back to main menu
                """);
            System.out.print("Choice> ");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> listPatients();
                case "2" -> addPatient();
                case "3" -> searchPatient();
                case "4" -> patientDetails();
                case "5" -> updatePatient();
                case "6" -> deletePatient();
                case "0" -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void listPatients() {
        System.out.println("\n--- ALL PATIENTS ---");
        var patients = patientService.findAll();
        if (patients.isEmpty()) {
            System.out.println("No patients found.");
            return;
        }
        System.out.printf("%-5s │ %-20s │ %-10s │ %-15s%n", "ID", "Name", "Age", "Social Security #");
        System.out.println("────────────────────────────────────────────────────────────────");
        for (Patient p : patients) {
            System.out.printf("%-5s │ %-20s │ %-10s │ %-15s%n",
                p.getId() != null ? p.getId().substring(0, Math.min(5, p.getId().length())) : "N/A",
                p.getNomComplet(),
                p.getAge(),
                p.getNumeroSecu());
        }
        System.out.printf("Total: %d patients%n", patients.size());
    }

    private void addPatient() {
        System.out.println("\n--- ADD NEW PATIENT ---");
        try {
            System.out.print("Last Name: ");
            String nom = scanner.nextLine().trim();
            System.out.print("First Name: ");
            String prenom = scanner.nextLine().trim();
            System.out.print("Phone: ");
            String tel = scanner.nextLine().trim();
            System.out.print("Email: ");
            String email = scanner.nextLine().trim();
            System.out.print("Social Security #: ");
            String secu = scanner.nextLine().trim();
            System.out.print("Birth Date (yyyy-MM-dd): ");
            String dateStr = scanner.nextLine().trim();
            System.out.print("Address: ");
            String addr = scanner.nextLine().trim();

            Patient p = new Patient(nom, prenom, tel, email, secu, 
                java.time.LocalDate.parse(dateStr), addr);
            Patient saved = patientService.enregistrer(p);
            System.out.println("Patient added successfully! ID: " + saved.getId());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void searchPatient() {
        System.out.print("\nSearch keyword: ");
        String keyword = scanner.nextLine().trim();
        var patients = patientService.rechercher(keyword);
        if (patients.isEmpty()) {
            System.out.println("No patients found.");
            return;
        }
        System.out.printf("Found %d patient(s):%n", patients.size());
        for (Patient p : patients) {
            System.out.printf("- %s [%s] Tel: %s%n", p.getNomComplet(), p.getId(), p.getTelephone());
        }
    }

    private void patientDetails() {
        System.out.print("Patient ID: ");
        String id = scanner.nextLine().trim();
        try {
            Patient p = patientService.findById(id);
            System.out.println("""
                
                ──────── PATIENT DETAILS ────────
                """);
            System.out.println("ID: " + p.getId());
            System.out.println("Name: " + p.getNomComplet());
            System.out.println("Age: " + p.getAge());
            System.out.println("Birth Date: " + p.getDateNaissance());
            System.out.println("Phone: " + p.getTelephone());
            System.out.println("Email: " + p.getEmail());
            System.out.println("Social Security #: " + p.getNumeroSecu());
            System.out.println("Address: " + p.getAdresse());
            if (p.getDossier() != null) {
                System.out.println("Pathology: " + p.getDossier().getPathologie());
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void updatePatient() {
        System.out.print("Patient ID to update: ");
        String id = scanner.nextLine().trim();
        try {
            Patient p = patientService.findById(id);
            System.out.println("Current: " + p.getNomComplet());
            System.out.print("New Last Name (or Enter to keep): ");
            String nom = scanner.nextLine().trim();
            if (!nom.isEmpty()) p.setNom(nom);
            System.out.print("New First Name (or Enter to keep): ");
            String prenom = scanner.nextLine().trim();
            if (!prenom.isEmpty()) p.setPrenom(prenom);
            System.out.print("New Phone: ");
            String tel = scanner.nextLine().trim();
            if (!tel.isEmpty()) p.setTelephone(tel);
            System.out.print("New Email: ");
            String email = scanner.nextLine().trim();
            if (!email.isEmpty()) p.setEmail(email);
            
            patientService.mettreAJour(p);
            System.out.println("Patient updated successfully!");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void deletePatient() {
        System.out.print("Patient ID to delete: ");
        String id = scanner.nextLine().trim();
        try {
            patientService.supprimer(id);
            System.out.println("Patient deleted successfully!");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ─── MEDECINS MENU ────────────────────────────────────────────────────
    private void handleMedecinsMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("""
                
                ──────── DOCTORS MENU ────────
                [1] List all doctors
                [2] Add new doctor
                [3] Search doctor
                [4] Doctor details
                [5] Update doctor
                [6] Delete doctor
                [0] Back to main menu
                """);
            System.out.print("Choice> ");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> listMedecins();
                case "2" -> addMedecin();
                case "3" -> searchMedecin();
                case "4" -> medecinDetails();
                case "5" -> updateMedecin();
                case "6" -> deleteMedecin();
                case "0" -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void listMedecins() {
        System.out.println("\n--- ALL DOCTORS ---");
        var medecins = medecinService.findAll();
        if (medecins.isEmpty()) {
            System.out.println("No doctors found.");
            return;
        }
        System.out.printf("%-5s │ %-20s │ %-15s │ %-10s%n", "ID", "Name", "Specialty", "Order #");
        System.out.println("────────────────────────────────────────────────────────────────");
        for (var m : medecins) {
            System.out.printf("%-5s │ %-20s │ %-15s │ %-10s%n",
                m.getId() != null ? m.getId().substring(0, Math.min(5, m.getId().length())) : "N/A",
                m.getNomComplet(),
                m.getSpecialite() != null ? m.getSpecialite().getLibelle() : "N/A",
                m.getNumeroOrdre());
        }
        System.out.printf("Total: %d doctors%n", medecins.size());
    }

    private void addMedecin() {
        System.out.println("\n--- ADD NEW DOCTOR ---");
        try {
            System.out.print("Last Name: ");
            String nom = scanner.nextLine().trim();
            System.out.print("First Name: ");
            String prenom = scanner.nextLine().trim();
            System.out.print("Phone: ");
            String tel = scanner.nextLine().trim();
            System.out.print("Email: ");
            String email = scanner.nextLine().trim();
            System.out.print("Order Number: ");
            String ordre = scanner.nextLine().trim();
            System.out.print("Specialty (GENERALISTE, CARDIOLOGUE, PEDIATRE, DERMATOLOGUE, NEUROLOGUE, ORTHOPEDISTE, GYNECOLOGUE): ");
            String spec = scanner.nextLine().trim();
            
            var specialty = tn.clinique.cabinet.enums.Specialite.valueOf(spec.toUpperCase());
            var m = new tn.clinique.cabinet.models.Medecin(nom, prenom, tel, email, ordre, specialty);
            var saved = medecinService.enregistrer(m);
            System.out.println("Doctor added successfully! ID: " + saved.getId());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void searchMedecin() {
        System.out.print("\nSearch keyword: ");
        String keyword = scanner.nextLine().trim();
        var medecins = medecinService.rechercher(keyword);
        if (medecins.isEmpty()) {
            System.out.println("No doctors found.");
            return;
        }
        System.out.printf("Found %d doctor(s):%n", medecins.size());
        for (var m : medecins) {
            System.out.printf("- %s [%s] Specialty: %s%n", m.getNomComplet(), m.getId(), m.getSpecialite());
        }
    }

    private void medecinDetails() {
        System.out.print("Doctor ID: ");
        String id = scanner.nextLine().trim();
        try {
            var m = medecinService.findById(id);
            System.out.println("""
                
                ──────── DOCTOR DETAILS ────────
                """);
            System.out.println("ID: " + m.getId());
            System.out.println("Name: " + m.getNomComplet());
            System.out.println("Phone: " + m.getTelephone());
            System.out.println("Email: " + m.getEmail());
            System.out.println("Specialty: " + (m.getSpecialite() != null ? m.getSpecialite().getLibelle() : "N/A"));
            System.out.println("Order Number: " + m.getNumeroOrdre());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void updateMedecin() {
        System.out.print("Doctor ID to update: ");
        String id = scanner.nextLine().trim();
        try {
            var m = medecinService.findById(id);
            System.out.println("Current: " + m.getNomComplet());
            System.out.print("New Last Name (or Enter to keep): ");
            String nom = scanner.nextLine().trim();
            if (!nom.isEmpty()) m.setNom(nom);
            System.out.print("New First Name (or Enter to keep): ");
            String prenom = scanner.nextLine().trim();
            if (!prenom.isEmpty()) m.setPrenom(prenom);
            System.out.print("New Phone: ");
            String tel = scanner.nextLine().trim();
            if (!tel.isEmpty()) m.setTelephone(tel);
            System.out.print("New Email: ");
            String email = scanner.nextLine().trim();
            if (!email.isEmpty()) m.setEmail(email);
            
            medecinService.mettreAJour(m);
            System.out.println("Doctor updated successfully!");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void deleteMedecin() {
        System.out.print("Doctor ID to delete: ");
        String id = scanner.nextLine().trim();
        try {
            medecinService.supprimer(id);
            System.out.println("Doctor deleted successfully!");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ─── RENDEZ-VOUS MENU ─────────────────────────────────────────────
    private void handleRendezVousMenu() {
        System.out.println("""
            
            APPOINTMENTS MENU
            (Appointment management via AgendaService)
            Feature coming soon - use web interface for now.
            """);
    }

    // ─── CONSULTATIONS MENU ────────────────────────────────────────────
    private void handleConsultationsMenu() {
        System.out.println("""
            
            CONSULTATIONS MENU
            (Consultation management via ConsultationService)
            Feature coming soon - use web interface for now.
            """);
    }
}
