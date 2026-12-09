package tn.isamm.ticketManagement.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class EtudiantTicketTest {

    @Test
    void addTicketLinksBothSides() {
        Etudiant student = new Etudiant(1, "student@example.com", "Ali", "12345678",
                LocalDate.of(2002, 5, 10), "Tunis", null);
        Ticket ticket = new Ticket("ticket-1", "OPEN", student.getDateNaissance(),
                "Login problem", "Cannot access the portal", "ACCOUNT");

        student.addTicket(ticket);

        assertEquals(1, student.getTickets().size());
        assertSame(ticket, student.getTickets().get(0));
        assertSame(student, ticket.getEtudiant());
    }

    @Test
    void removeTicketUnlinksBothSides() {
        Etudiant student = new Etudiant();
        Ticket ticket = new Ticket();
        student.addTicket(ticket);

        student.removeTicket(ticket);

        assertEquals(0, student.getTickets().size());
        assertNull(ticket.getEtudiant());
    }
}
