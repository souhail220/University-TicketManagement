package tn.isamm.ticketManagement.scenario;

import java.util.Scanner;
import java.util.UUID;

import tn.isamm.ticketManagement.models.Moderateur;
import tn.isamm.ticketManagement.models.Specialite;
import tn.isamm.ticketManagement.repositories.RepoInterface.ModerateurRepository;
import tn.isamm.ticketManagement.repositories.RepoInterface.SpecialiteRepository;

/** Console scenarios for moderator operations. */
public class ModeratorScenarios {

    private final ModerateurRepository moderateurRepository;
    private final SpecialiteRepository specialiteRepository;
    private final Scanner scanner;

    public ModeratorScenarios(ModerateurRepository moderateurRepository,
                              SpecialiteRepository specialiteRepository) {
        this(moderateurRepository, specialiteRepository, new Scanner(System.in));
    }

    public ModeratorScenarios(ModerateurRepository moderateurRepository,
                              SpecialiteRepository specialiteRepository,
                              Scanner scanner) {
        if (moderateurRepository == null || specialiteRepository == null || scanner == null) {
            throw new IllegalArgumentException("Repositories and scanner are required.");
        }
        this.moderateurRepository = moderateurRepository;
        this.specialiteRepository = specialiteRepository;
        this.scanner = scanner;
    }

    public void createModerateur() {
        System.out.println("=== Create a moderator ===");

        String email = readRequired("Email: ");
        if (email == null) return;
        String matricule = readRequired("Registration number: ");
        if (matricule == null) return;
        String nom = readRequired("Name: ");
        if (nom == null) return;
        String telephone = readRequired("Phone: ");
        if (telephone == null) return;
        String adresse = readRequired("Address: ");
        if (adresse == null) return;

        Specialite specialite = selectSpecialite();
        if (specialite == null) return;

        Moderateur moderateur = new Moderateur(
                UUID.randomUUID().toString(), email, matricule, nom, telephone, adresse, specialite);
        try {
            int insertedRows = moderateurRepository.insert(moderateur);
            System.out.println(insertedRows == 1
                    ? "Moderator created successfully. ID: " + moderateur.getId()
                    : "Moderator was not created.");
        } catch (Exception e) {
            System.out.println("Could not create moderator: " + e.getMessage());
        }
    }

    public void listModerateurs() {
        System.out.println("=== Moderators ===");
        var moderators = moderateurRepository.findAll();
        if (moderators.isEmpty()) {
            System.out.println("No moderators found.");
            return;
        }
        moderators.forEach(moderator -> System.out.println(
                moderator.getId() + " | " + moderator.getNom() + " | "
                        + moderator.getMatricule() + " | " + moderator.getEmail()
                        + " | " + (moderator.getSpecialite() == null
                        ? "No speciality" : moderator.getSpecialite().getNom())));
    }

    public void updateModerateur() {
        String id = readRequired("Moderator ID: ");
        if (id == null) return;

        Moderateur moderator = moderateurRepository.findById(id).orElse(null);
        if (moderator == null) {
            System.out.println("No moderator found with ID: " + id);
            return;
        }

        String email = readOptional("Email [" + valueOrEmpty(moderator.getEmail()) + "]: ");
        String matricule = readOptional("Registration number [" + valueOrEmpty(moderator.getMatricule()) + "]: ");
        String nom = readOptional("Name [" + valueOrEmpty(moderator.getNom()) + "]: ");
        String telephone = readOptional("Phone [" + valueOrEmpty(moderator.getTelephone()) + "]: ");
        String adresse = readOptional("Address [" + valueOrEmpty(moderator.getAdresse()) + "]: ");

        if (email != null) moderator.setEmail(email);
        if (matricule != null) moderator.setMatricule(matricule);
        if (nom != null) moderator.setNom(nom);
        if (telephone != null) moderator.setTelephone(telephone);
        if (adresse != null) moderator.setAdresse(adresse);

        System.out.print("Change speciality? (y/N): ");
        if (scanner.hasNextLine() && scanner.nextLine().trim().equalsIgnoreCase("y")) {
            Specialite specialite = selectSpecialite();
            if (specialite != null) moderator.setSpecialite(specialite);
        }

        try {
            int updatedRows = moderateurRepository.update(moderator);
            System.out.println(updatedRows == 1
                    ? "Moderator updated successfully."
                    : "Moderator was not updated.");
        } catch (Exception e) {
            System.out.println("Could not update moderator: " + e.getMessage());
        }
    }

    public void run() {
        createModerateur();
    }

    public void createModerator() {
        createModerateur();
    }

    public void listModerators() {
        listModerateurs();
    }

    public void updateModerator() {
        updateModerateur();
    }

    private Specialite selectSpecialite() {
        var specialities = specialiteRepository.findAll();
        if (specialities.isEmpty()) {
            System.out.println("No specialities found. Create a speciality in the database first.");
            return null;
        }

        System.out.println("Available specialities:");
        specialities.forEach(speciality -> System.out.println(
                speciality.getId() + " | " + speciality.getNom()));

        String specialiteId = readRequired("Speciality ID: ");
        if (specialiteId == null) return null;

        Specialite specialite = specialiteRepository.findById(specialiteId).orElse(null);
        if (specialite == null) {
            System.out.println("No speciality found with ID: " + specialiteId);
            return null;
        }
        return specialite;
    }

    private String readRequired(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                System.out.println("Input ended. Moderator operation cancelled.");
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

    private String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }
}
