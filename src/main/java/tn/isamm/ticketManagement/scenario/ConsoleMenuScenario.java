package tn.isamm.ticketManagement.scenario;

import java.util.Scanner;

/** Main console menu for the ticket management application. */
public class ConsoleMenuScenario {
    private final StudentScenarios studentScenarios;
    private final CreateTicketScenario ticketScenario;
    private final Scanner scanner;

    public ConsoleMenuScenario(StudentScenarios studentScenarios, CreateTicketScenario ticketScenario) {
        this(studentScenarios, ticketScenario, new Scanner(System.in));
    }

    public ConsoleMenuScenario(StudentScenarios studentScenarios,
                               CreateTicketScenario ticketScenario,
                               Scanner scanner) {
        if (studentScenarios == null || ticketScenario == null || scanner == null) {
            throw new IllegalArgumentException("Scenarios and scanner are required.");
        }
        this.studentScenarios = studentScenarios;
        this.ticketScenario = ticketScenario;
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
        System.out.println("0. Exit");
        System.out.print("Choice: ");
    }
}
