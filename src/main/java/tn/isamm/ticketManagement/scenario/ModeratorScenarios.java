package tn.isamm.ticketManagement.scenario;

import java.util.Scanner;
import java.util.UUID;

import tn.isamm.ticketManagement.models.Moderateur;
import tn.isamm.ticketManagement.models.Specialite;
import tn.isamm.ticketManagement.models.Ticket;
import tn.isamm.ticketManagement.repositories.RepoInterface.ModerateurRepository;
import tn.isamm.ticketManagement.repositories.RepoInterface.SpecialiteRepository;
import tn.isamm.ticketManagement.repositories.RepoInterface.TicketRepository;

/** Console scenarios for moderator operations. */
public class ModeratorScenarios {
    private final ModerateurRepository moderateurRepository;
    private final SpecialiteRepository specialiteRepository;
    private final TicketRepository ticketRepository;
    private final Scanner scanner;
    private boolean inputEnded;

    public ModeratorScenarios(ModerateurRepository moderateurRepository,
                              SpecialiteRepository specialiteRepository,
                              TicketRepository ticketRepository) {
        this(moderateurRepository, specialiteRepository, ticketRepository, new Scanner(System.in));
    }

    public ModeratorScenarios(ModerateurRepository moderateurRepository,
                              SpecialiteRepository specialiteRepository,
                              TicketRepository ticketRepository,
                              Scanner scanner) {
        this.specialiteRepository = specialiteRepository;
        if (moderateurRepository == null || scanner == null) {
            throw new IllegalArgumentException("Moderator repository and scanner are required.");
        }
        this.moderateurRepository = moderateurRepository;
        this.ticketRepository = ticketRepository;
        this.scanner = scanner;
    }

    /** Prompts for moderator details and inserts the moderator. */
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

        Specialite specialite = readSpecialite();
        if (inputEnded) return;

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

    /** Finds and prints the tickets assigned to the moderator ID entered by the user. */
    public void findAssignedTicketsByModerator() {
        if (ticketRepository == null) {
            System.out.println("Ticket repository is unavailable.");
            return;
        }

        String moderatorId = readRequired("Moderator ID: ");
        if (moderatorId == null) return;
        if (moderateurRepository.findById(moderatorId).isEmpty()) {
            System.out.println("No moderator found with ID: " + moderatorId);
            return;
        }

        var tickets = ticketRepository.findAssignedTicketsByModeratorId(moderatorId);
        if (tickets.isEmpty()) {
            System.out.println("No tickets are assigned to moderator " + moderatorId + ".");
            return;
        }

        System.out.println("=== Tickets assigned to moderator " + moderatorId + " ===");
        tickets.forEach(this::printTicket);
    }

    private void printTicket(Ticket ticket) {
        System.out.println(ticket.getId() + " | " + ticket.getTitre() + " | "
                + ticket.getStatut() + " | " + ticket.getTag());
    }

    private Specialite readSpecialite() {
        while (true) {
            String name = readOptional("Specialty Name (leave blank for none): ");
            if (name == null) return null;

            Specialite specialite = specialiteRepository.findByName(name).orElse(null);
            if (specialite != null) return specialite;
            System.out.println("No specialty found with Name: " + name + ". Enter a valid Name or leave blank.");
        }
    }

    private String readRequired(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                System.out.println("Input ended. Moderator creation cancelled.");
                return null;
            }
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("This field is required. Please try again.");
        }
    }

    private String readOptional(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            System.out.println("Input ended. Moderator creation cancelled.");
            inputEnded = true;
            return null;
        }
        String value = scanner.nextLine().trim();
        return value.isEmpty() ? null : value;
    }
}
