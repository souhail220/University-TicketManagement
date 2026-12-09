package tn.isamm.ticketManagement;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.jooq.DSLContext;
import tn.isamm.ticketManagement.configuration.JdbcConfig;
import tn.isamm.ticketManagement.repositories.JooqEtudiantRepository;
import tn.isamm.ticketManagement.repositories.JooqModerateurRepository;
import tn.isamm.ticketManagement.repositories.JooqSpecialiteRepository;
import tn.isamm.ticketManagement.repositories.JooqTicketRepository;
import tn.isamm.ticketManagement.scenario.ConsoleMenuScenario;
import tn.isamm.ticketManagement.scenario.CreateTicketScenario;
import tn.isamm.ticketManagement.scenario.ModeratorScenarios;
import tn.isamm.ticketManagement.scenario.StudentScenarios;
import tn.isamm.ticketManagement.scripts.CreateTables;
import tn.isamm.ticketManagement.scripts.InsertTablesData;

public class App {
    private static final Logger LOGGER = Logger.getLogger(App.class.getName());

    public static void main(String[] args) {
        System.out.println("================================");
        System.out.println("TICKET MANAGEMENT SYSTEM");
        System.out.println("================================");

        try (Connection connection = JdbcConfig.getConnection()) {
            System.out.println("PostgreSQL connected: "
                    + connection.getMetaData().getDatabaseProductName()
                    + " " + connection.getMetaData().getDatabaseProductVersion());

            CreateTables.createTables();

            DSLContext dsl = JdbcConfig.createDslContext(connection);
            JooqEtudiantRepository etudiantRepository = new JooqEtudiantRepository(dsl);
            JooqModerateurRepository moderateurRepository = new JooqModerateurRepository(dsl);
            JooqTicketRepository ticketRepository = new JooqTicketRepository(dsl);
            JooqSpecialiteRepository specialiteRepository = new JooqSpecialiteRepository(dsl);

            StudentScenarios studentScenarios = new StudentScenarios(
                    new InsertTablesData(etudiantRepository), etudiantRepository
            );
            ModeratorScenarios moderatorScenarios = new ModeratorScenarios(
                    moderateurRepository, specialiteRepository, ticketRepository);
            CreateTicketScenario ticketScenario = new CreateTicketScenario(
                    ticketRepository, etudiantRepository);
            ModeratorScenarios moderatorScenarios = new ModeratorScenarios(
                    moderateurRepository, specialiteRepository);

            new ConsoleMenuScenario(studentScenarios, ticketScenario, moderatorScenarios).run();
                    ticketRepository, etudiantRepository, moderateurRepository);

            new ConsoleMenuScenario(studentScenarios, moderatorScenarios, ticketScenario).run();
        } catch (SQLException e) {
            System.out.println("Database connection failed: " + e.getMessage());
            LOGGER.log(Level.SEVERE, "Database operation failed", e);
        } catch (Exception e) {
            System.out.println("Application error: " + e.getMessage());
            LOGGER.log(Level.SEVERE, "Application operation failed", e);
        } finally {
            System.out.println("Application finished.");
        }
    }
}
