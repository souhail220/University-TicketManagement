package tn.isamm.ticketManagement.scenario;

import java.util.Scanner;
import java.util.UUID;

import tn.isamm.ticketManagement.models.Ticket;
import tn.isamm.ticketManagement.models.Etudiant;
import tn.isamm.ticketManagement.repositories.RepoInterface.EtudiantRepository;
import tn.isamm.ticketManagement.repositories.RepoInterface.ModerateurRepository;
import tn.isamm.ticketManagement.repositories.RepoInterface.TicketRepository;

public class CreateTicketScenario {

    private final TicketRepository ticketRepository;
    private final EtudiantRepository etudiantRepository;
    private final ModerateurRepository moderateurRepository;
    private final Scanner scanner;

    public CreateTicketScenario(TicketRepository ticketRepository, EtudiantRepository etudiantRepository,
                                ModerateurRepository moderateurRepository) {
        this(ticketRepository, etudiantRepository, moderateurRepository, new Scanner(System.in));
    }

    public CreateTicketScenario(TicketRepository ticketRepository, EtudiantRepository etudiantRepository,
                                ModerateurRepository moderateurRepository, Scanner scanner) {
        if (ticketRepository == null || etudiantRepository == null || scanner == null) {
            throw new IllegalArgumentException("Repositories and scanner are required.");
        }
        this.ticketRepository = ticketRepository;
        this.etudiantRepository = etudiantRepository;
        this.moderateurRepository = moderateurRepository;
        this.scanner = scanner;
    }

    /** Reads ticket details from the console and stores the new ticket. */
    public void create() {
        System.out.println("=== Create a ticket ===");

        Long etudiantId = readStudentId();
        if (etudiantId == null) return;

        Etudiant etudiant = etudiantRepository.findById(etudiantId).orElse(null);
        if (etudiant == null) {
            System.out.println("No student found with ID: " + etudiantId);
            return;
        }

        String titre = readRequired("Title: ");
        if (titre == null) return;

        String description = readRequired("Description: ");
        if (description == null) return;

        String tag = readRequired("Tag: ");
        if (tag == null) return;

        String moderatorId = readRequired("Moderator ID to assign: ");
        if (moderatorId == null) return;
        if (moderateurRepository != null && moderateurRepository.findById(moderatorId).isEmpty()) {
            System.out.println("No moderator found with ID: " + moderatorId);
            return;
        }

        String reason = readRequired("Assignment reason: ");
        if (reason == null) return;

        Ticket ticket = new Ticket(UUID.randomUUID().toString(), "OPEN", etudiant.getDateNaissance(),
                titre, description, tag);
        ticket.setEtudiant(etudiant);
        int insertedRows = ticketRepository.insertWithAffectation(ticket, moderatorId, reason);

        if (insertedRows == 1) {
            System.out.println("Ticket created and assigned successfully. ID: " + ticket.getId());
        } else {
            System.out.println("Ticket was not created.");
        }
    }

    public void listTickets() {
        System.out.println("=== Tickets ===");
        var tickets = ticketRepository.findAll();
        if (tickets.isEmpty()) {
            System.out.println("No tickets found.");
            return;
        }
        tickets.forEach(ticket -> System.out.println(
                ticket.getId() + " | " + ticket.getTitre() + " | "
                        + ticket.getStatut() + " | " + ticket.getTag()));
    }

    public void updateStatus() {
        String id = readRequired("Ticket ID: ");
        if (id == null) return;

        Ticket ticket = ticketRepository.findById(id).orElse(null);
        if (ticket == null) {
            System.out.println("No ticket found with ID: " + id);
            return;
        }

        String status = readRequired("New status (OPEN, IN_PROGRESS, RESOLVED, CLOSED): ");
        if (status == null) return;
        ticket.setStatut(status.toUpperCase().replace(' ', '_'));

        try {
            int updatedRows = ticketRepository.update(ticket);
            System.out.println(updatedRows == 1
                    ? "Ticket status updated successfully."
                    : "Ticket status was not updated.");
        } catch (Exception e) {
            System.out.println("Could not update ticket: " + e.getMessage());
        }
    }

    private String readRequired(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                System.out.println("Input ended. Ticket creation cancelled.");
                return null;
            }

            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("This field is required. Please try again.");
        }
    }

    private Long readStudentId() {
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
}
