package tn.isamm.ticketManagement.scenario;

import java.util.Scanner;

/** Main console menu for the ticket management application. */
public class ConsoleMenuScenario {
    private final StudentScenarios studentScenarios;
    private final ModeratorScenarios moderatorScenarios;
    private final CreateTicketScenario ticketScenario;
    private final ModeratorScenarios moderatorScenarios;
    private final Scanner scanner;

    public ConsoleMenuScenario(StudentScenarios studentScenarios,
                               ModeratorScenarios moderatorScenarios,
                               CreateTicketScenario ticketScenario) {
        this(studentScenarios, moderatorScenarios, ticketScenario, new Scanner(System.in));
    }

    public ConsoleMenuScenario(StudentScenarios studentScenarios,
                               ModeratorScenarios moderatorScenarios,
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
        this.moderatorScenarios = moderatorScenarios;
        this.ticketScenario = ticketScenario;
        this.moderatorScenarios = moderatorScenarios;
        this.scanner = scanner;
    }

    public void run() {
        while (true) {
            Role role = selectRole();
            if (role == null) return;

            while (true) {
                printMenu(role);
                if (!scanner.hasNextLine()) return;

                String choice = scanner.nextLine().trim();
                if (choice.equals("0")) {
                    System.out.println("Goodbye!");
                    return;
                }
                if (choice.equals("9")) break;

                if (role == Role.STUDENT) handleStudentChoice(choice);
                else handleModeratorChoice(choice);
            }
        }
    }

    private Role selectRole() {
        while (true) {
            System.out.println("\n=== Enter as ===");
            System.out.println("1. Student");
            System.out.println("2. Moderator");
            System.out.println("0. Exit");
            System.out.print("Choice: ");
            if (!scanner.hasNextLine()) return null;

            switch (scanner.nextLine().trim()) {
                case "1": return Role.STUDENT;
                case "2": return Role.MODERATOR;
                case "0": return null;
                default: System.out.println("Invalid choice. Select 1, 2, or 0.");
            }
        }
    }

    private void printMenu(Role role) {
        System.out.println("\n=== " + (role == Role.STUDENT ? "Student" : "Moderator") + " Menu ===");
        if (role == Role.STUDENT) {
            System.out.println("1. Create ticket");
        } else {
            System.out.println("1. Create student");
            System.out.println("2. List students");
            System.out.println("3. Update student");
            System.out.println("4. List tickets");
            System.out.println("5. Update ticket status");
            if (moderatorScenarios != null) System.out.println("6. Create moderator");
            if (moderatorScenarios != null) System.out.println("7. Find assigned tickets by moderator");
        }
        System.out.println("0. Exit");
        System.out.println("9. Return to role selection");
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
