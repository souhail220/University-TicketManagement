package tn.isamm.ticketManagement.scenario;

import java.util.Scanner;

/** Main console menu for the ticket management application. */
public class ConsoleMenuScenario {
    private final StudentScenarios studentScenarios;
    private final CreateTicketScenario ticketScenario;
    private final ModeratorScenarios moderatorScenarios;
    private final Scanner scanner;

    public ConsoleMenuScenario(StudentScenarios studentScenarios, CreateTicketScenario ticketScenario) {
        this(studentScenarios, ticketScenario, null, new Scanner(System.in));
    }

    public ConsoleMenuScenario(StudentScenarios studentScenarios,
                               CreateTicketScenario ticketScenario,
                               ModeratorScenarios moderatorScenarios) {
        this(studentScenarios, ticketScenario, moderatorScenarios, new Scanner(System.in));
    }

    public ConsoleMenuScenario(StudentScenarios studentScenarios,
                               CreateTicketScenario ticketScenario,
                               Scanner scanner) {
        this(studentScenarios, ticketScenario, null, scanner);
    }

    public ConsoleMenuScenario(StudentScenarios studentScenarios,
                               CreateTicketScenario ticketScenario,
                               ModeratorScenarios moderatorScenarios,
                               Scanner scanner) {
        if (studentScenarios == null || ticketScenario == null || scanner == null) {
            throw new IllegalArgumentException("Scenarios and scanner are required.");
        }
        this.studentScenarios = studentScenarios;
        this.ticketScenario = ticketScenario;
        this.moderatorScenarios = moderatorScenarios;
        this.scanner = scanner;
    }

    public void run() {
        while (true) {
            printMenu();
            if (!scanner.hasNextLine()) return;

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1": studentScenarios.createEtudiant(); break;
                case "2": studentScenarios.listEtudiants(); break;
                case "3": studentScenarios.updateEtudiant(); break;
                case "4": ticketScenario.run(); break;
                case "5": ticketScenario.listTickets(); break;
                case "6": ticketScenario.updateStatus(); break;
                case "7": createModerator(); break;
                case "8": listModerators(); break;
                case "9": updateModerator(); break;
                case "0": System.out.println("Goodbye!"); return;
                default: System.out.println("Invalid choice. Select a number from the menu.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n=== Ticket Management Menu ===");
        System.out.println("1. Create student");
        System.out.println("2. List students");
        System.out.println("3. Update student");
        System.out.println("4. Create ticket");
        System.out.println("5. List tickets");
        System.out.println("6. Update ticket status");
        System.out.println("7. Create moderator");
        System.out.println("8. List moderators");
        System.out.println("9. Update moderator");
        System.out.println("0. Exit");
        System.out.print("Choice: ");
    }

    private void createModerator() {
        if (moderatorScenarios == null) {
            System.out.println("Moderator scenario is unavailable.");
            return;
        }
        moderatorScenarios.createModerateur();
    }

    private void listModerators() {
        if (moderatorScenarios == null) {
            System.out.println("Moderator scenario is unavailable.");
            return;
        }
        moderatorScenarios.listModerateurs();
    }

    private void updateModerator() {
        if (moderatorScenarios == null) {
            System.out.println("Moderator scenario is unavailable.");
            return;
        }
        moderatorScenarios.updateModerateur();
    }
}
