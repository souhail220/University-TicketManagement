package tn.isamm.ticketManagement.scenario;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

import tn.isamm.ticketManagement.models.Etudiant;
import tn.isamm.ticketManagement.repositories.RepoInterface.EtudiantRepository;
import tn.isamm.ticketManagement.scripts.InsertTablesData;

/** Console scenarios for student operations. */
public class StudentScenarios {

    private final InsertTablesData insertTablesData;
    private final EtudiantRepository etudiantRepository;
    private final Scanner scanner;

    public StudentScenarios(InsertTablesData insertTablesData) {
        this(insertTablesData, null, new Scanner(System.in));
    }

    public StudentScenarios(InsertTablesData insertTablesData, EtudiantRepository etudiantRepository) {
        this(insertTablesData, etudiantRepository, new Scanner(System.in));
    }

    public StudentScenarios(InsertTablesData insertTablesData, Scanner scanner) {
        this(insertTablesData, null, scanner);
    }

    public StudentScenarios(InsertTablesData insertTablesData,
                            EtudiantRepository etudiantRepository,
                            Scanner scanner) {
        if (insertTablesData == null || scanner == null) {
            throw new IllegalArgumentException("Insert service and scanner are required.");
        }
        this.insertTablesData = insertTablesData;
        this.etudiantRepository = etudiantRepository;
        this.scanner = scanner;
    }

    /** Prompts for a student's details and inserts the new student. */
    public void createEtudiant() {
        System.out.println("=== Create a student ===");

        Long id = readId();
        if (id == null) return;

        String email = readRequired("Email: ");
        if (email == null) return;

        String nom = readRequired("Name: ");
        if (nom == null) return;

        String telephone = readRequired("Phone: ");
        if (telephone == null) return;

        LocalDate dateNaissance = readDateNaissance();
        if (dateNaissance == null) return;

        String adresse = readRequired("Address: ");
        if (adresse == null) return;

        Etudiant etudiant = new Etudiant(id, email, nom, telephone, dateNaissance, adresse, null);
        try {
            int insertedRows = insertTablesData.insertEtudiant(etudiant);
            System.out.println(insertedRows == 1
                    ? "Student created successfully. ID: " + etudiant.getId()
                    : "Student was not created.");
        } catch (Exception e) {
            System.out.println("Could not create student: " + e.getMessage());
        }
    }

    public void listEtudiants() {
        if (etudiantRepository == null) {
            System.out.println("Student repository is unavailable.");
            return;
        }

        System.out.println("=== Students ===");
        var students = etudiantRepository.findAll();
        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }
        students.forEach(student -> System.out.println(
                student.getId() + " | " + student.getNom() + " | "
                        + student.getEmail() + " | " + student.getTelephone()));
    }

    public void updateEtudiant() {
        if (etudiantRepository == null) {
            System.out.println("Student repository is unavailable.");
            return;
        }

        Long id = readId();
        if (id == null) return;
        Etudiant student = etudiantRepository.findById(id).orElse(null);
        if (student == null) {
            System.out.println("No student found with ID: " + id);
            return;
        }

        String email = readOptional("Email [" + student.getEmail() + "]: ");
        String nom = readOptional("Name [" + student.getNom() + "]: ");
        String telephone = readOptional("Phone [" + student.getTelephone() + "]: ");
        String adresse = readOptional("Address [" + student.getAdresse() + "]: ");

        if (email != null) student.setEmail(email);
        if (nom != null) student.setNom(nom);
        if (telephone != null) student.setTelephone(telephone);
        if (adresse != null) student.setAdresse(adresse);

        try {
            int updatedRows = etudiantRepository.update(student);
            System.out.println(updatedRows == 1
                    ? "Student updated successfully."
                    : "Student was not updated.");
        } catch (Exception e) {
            System.out.println("Could not update student: " + e.getMessage());
        }
    }

    public void run() {
        createEtudiant();
    }

    private Long readId() {
        while (true) {
            String value = readRequired("Student ID: ");
            if (value == null) return null;
            try {
                return Long.parseLong(value);
            } catch (NumberFormatException e) {
                System.out.println("Student ID must be a whole number.");
            }
        }
    }

    private String readRequired(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                System.out.println("Input ended. Student operation cancelled.");
                return null;
            }

            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("This field is required. Please try again.");
        }
    }

    private String readOptional(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) return null;
        String value = scanner.nextLine().trim();
        return value.isEmpty() ? null : value;
    }

    private LocalDate readDateNaissance() {
        while (true) {
            String value = readRequired("Birth date (YYYY-MM-DD): ");
            if (value == null) return null;
            try {
                return LocalDate.parse(value);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Use the YYYY-MM-DD format.");
            }
        }
    }
}
