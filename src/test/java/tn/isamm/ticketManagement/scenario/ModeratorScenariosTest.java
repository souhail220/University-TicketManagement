package tn.isamm.ticketManagement.scenario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

import org.junit.jupiter.api.Test;

import tn.isamm.ticketManagement.models.Moderateur;
import tn.isamm.ticketManagement.models.Specialite;
import tn.isamm.ticketManagement.models.Ticket;
import tn.isamm.ticketManagement.repositories.RepoInterface.ModerateurRepository;
import tn.isamm.ticketManagement.repositories.RepoInterface.SpecialiteRepository;
import tn.isamm.ticketManagement.repositories.RepoInterface.TicketRepository;

class ModeratorScenariosTest {

    @Test
    void constructorRejectsNullModeratorRepository() {
        assertThrows(IllegalArgumentException.class, () -> new ModeratorScenarios(
                null, new StubSpecialiteRepository(), new StubTicketRepository(), new Scanner("")));
    }

    @Test
    void createModerateurPersistsEnteredFieldsAndGeneratedId() {
        StubModeratorRepository moderatorRepository = new StubModeratorRepository();
        ModeratorScenarios scenarios = new ModeratorScenarios(
                moderatorRepository, new StubSpecialiteRepository(), new StubTicketRepository(),
                new Scanner("user@example.com\nMOD-17\nAlex Doe\n5551234\nMain Street\n\n"));

        scenarios.createModerateur();

        assertEquals(1, moderatorRepository.insertCalls);
        assertNotNull(moderatorRepository.inserted.getId());
        assertEquals("user@example.com", moderatorRepository.inserted.getEmail());
        assertEquals("MOD-17", moderatorRepository.inserted.getMatricule());
        assertEquals("Alex Doe", moderatorRepository.inserted.getNom());
        assertEquals("5551234", moderatorRepository.inserted.getTelephone());
        assertEquals("Main Street", moderatorRepository.inserted.getAdresse());
        assertNull(moderatorRepository.inserted.getSpecialite());
    }

    @Test
    void findAssignedTicketsByModeratorPrintsAssignedTickets() {
        StubModeratorRepository moderatorRepository = new StubModeratorRepository();
        moderatorRepository.existingModerator = new Moderateur(
                "mod-1", "mod@example.com", "MOD-1", "Moderator", "5550000", "Office", null);
        StubTicketRepository ticketRepository = new StubTicketRepository();
        ticketRepository.assignedTickets = List.of(
                new Ticket("ticket-1", "OPEN", null, "Printer", "Paper jam", "IT"));
        ModeratorScenarios scenarios = new ModeratorScenarios(
                moderatorRepository, new StubSpecialiteRepository(), ticketRepository, new Scanner("mod-1\n"));

        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream capturedOut = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setOut(capturedOut);
            scenarios.findAssignedTicketsByModerator();
        } finally {
            System.setOut(originalOut);
        }

        assertEquals("mod-1", ticketRepository.queriedModeratorId);
        String console = output.toString(StandardCharsets.UTF_8);
        assertTrue(console.contains("Tickets assigned to moderator mod-1"));
        assertTrue(console.contains("ticket-1 | Printer | OPEN | IT"));
    }

    private static class StubModeratorRepository implements ModerateurRepository {
        private Moderateur inserted;
        private Moderateur existingModerator;
        private int insertCalls;

        @Override
        public Optional<Moderateur> findById(String id) {
            return existingModerator != null && existingModerator.getId().equals(id)
                    ? Optional.of(existingModerator) : Optional.empty();
        }

        @Override
        public List<Moderateur> findAll() {
            return List.of();
        }

        @Override
        public int insert(Moderateur moderator) {
            inserted = moderator;
            insertCalls++;
            return 1;
        }

        @Override
        public int update(Moderateur moderator) {
            return 1;
        }

        @Override
        public Map<String, Specialite> fetchSpecialitesById() {
            return Map.of();
        }
    }

    private static class StubSpecialiteRepository implements SpecialiteRepository {
        @Override
        public Optional<Specialite> findById(String id) {
            return Optional.empty();
        }

        @Override
        public Optional<Specialite> findByName(String name) {
            return Optional.empty();
        }

        @Override
        public List<Specialite> findAll() {
            return List.of();
        }

        @Override
        public int insert(Specialite specialite) {
            return 1;
        }

        @Override
        public int update(Specialite specialite) {
            return 1;
        }

        @Override
        public void insertAll(List<Specialite> specialites) {
        }
    }

    private static class StubTicketRepository implements TicketRepository {
        private List<Ticket> assignedTickets = List.of();
        private String queriedModeratorId;

        @Override
        public Optional<Ticket> findById(String id) {
            return Optional.empty();
        }

        @Override
        public List<Ticket> findAll() {
            return List.of();
        }

        @Override
        public int insert(Ticket ticket) {
            return 1;
        }

        @Override
        public int update(Ticket ticket) {
            return 1;
        }

        @Override
        public int insertWithAffectation(Ticket ticket, String moderatorId, String reason) {
            return 1;
        }

        @Override
        public List<Ticket> findAssignedTicketsByModeratorId(String moderatorId) {
            queriedModeratorId = moderatorId;
            return assignedTickets;
        }
    }
}
