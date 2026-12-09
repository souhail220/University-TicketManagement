package tn.isamm.ticketManagement.scripts;

import static org.jooq.impl.DSL.primaryKey;
import static org.jooq.impl.DSL.foreignKey;

import java.sql.Connection;
import java.sql.SQLException;

import org.jooq.DSLContext;
import org.jooq.impl.SQLDataType;

import tn.isamm.ticketManagement.configuration.JdbcConfig;

public final class CreateTables {
    private CreateTables() {}

    public static void createTables() throws SQLException {
        createSpecialiteTable();
        createModeratorTable();
        createStudentTable();
        createTicketTable();
        createAffectationTicketTable();
    }

    public static void createTicketTable() throws SQLException {
        try (Connection connection = JdbcConfig.getConnection()) {
            DSLContext dsl = JdbcConfig.createDslContext(connection);

            dsl.createTableIfNotExists("ticket")
                    .column("id", SQLDataType.VARCHAR(36).nullable(false))
                    .column("statut", SQLDataType.VARCHAR(30))
                    .column("dateNaissance", SQLDataType.DATE)
                    .column("titre", SQLDataType.VARCHAR(200))
                    .column("description", SQLDataType.CLOB)
                    .column("tag", SQLDataType.VARCHAR(100))
                    .column("etudiant_id", SQLDataType.BIGINT)
                    .constraints(primaryKey("id"))
                    .execute();

            // Also adds the relation when upgrading a database with an existing ticket table.
            dsl.execute("ALTER TABLE ticket ADD COLUMN IF NOT EXISTS etudiant_id BIGINT");
            dsl.execute("DO $$ BEGIN "
                    + "IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'ticket_etudiant_fk') THEN "
                    + "ALTER TABLE ticket ADD CONSTRAINT ticket_etudiant_fk "
                    + "FOREIGN KEY (etudiant_id) REFERENCES etudiant(id); "
                    + "END IF; END $$");

            System.out.println("Table ticket created or already exists.");
        }
    }

    public static void createAffectationTicketTable() throws SQLException {
        try (Connection connection = JdbcConfig.getConnection()) {
            DSLContext dsl = JdbcConfig.createDslContext(connection);

            dsl.createTableIfNotExists("affectation_ticket")
                    .column("ticket_id", SQLDataType.VARCHAR(36).nullable(false))
                    .column("moderateur_id", SQLDataType.VARCHAR(36).nullable(false))
                    .column("affecte_a", SQLDataType.DATE)
                    .column("raison", SQLDataType.VARCHAR(500))
                    .column("affectation_status", SQLDataType.VARCHAR(30))
                    .constraints(
                            primaryKey("ticket_id", "moderateur_id"),
                            foreignKey("ticket_id").references("ticket", "id"),
                            foreignKey("moderateur_id").references("moderateur", "id"))
                    .execute();

            // Migrate older tables that used a standalone, required id as the primary key.
            // Keep existing id values, but make the ticket/moderator pair the primary key.
            dsl.execute("DO $$ DECLARE old_pk TEXT; BEGIN "
                    + "IF EXISTS (SELECT 1 FROM pg_attribute "
                    + "WHERE attrelid = 'affectation_ticket'::regclass "
                    + "AND attname = 'id' AND NOT attisdropped) THEN "
                    + "SELECT conname INTO old_pk FROM pg_constraint "
                    + "WHERE conrelid = 'affectation_ticket'::regclass AND contype = 'p'; "
                    + "IF old_pk IS NOT NULL AND NOT EXISTS (SELECT 1 FROM pg_constraint "
                    + "WHERE conrelid = 'affectation_ticket'::regclass AND contype = 'p' "
                    + "AND pg_get_constraintdef(oid) = 'PRIMARY KEY (ticket_id, moderateur_id)') THEN "
                    + "EXECUTE format('ALTER TABLE affectation_ticket DROP CONSTRAINT %I', old_pk); "
                    + "END IF; "
                    + "ALTER TABLE affectation_ticket ALTER COLUMN id DROP NOT NULL; "
                    + "END IF; "
                    + "IF NOT EXISTS (SELECT 1 FROM pg_constraint "
                    + "WHERE conrelid = 'affectation_ticket'::regclass AND contype = 'p' "
                    + "AND pg_get_constraintdef(oid) = 'PRIMARY KEY (ticket_id, moderateur_id)') THEN "
                    + "ALTER TABLE affectation_ticket ADD CONSTRAINT affectation_ticket_pkey "
                    + "PRIMARY KEY (ticket_id, moderateur_id); "
                    + "END IF; END $$");

            System.out.println("Table affectation_ticket created or already exists.");
        }
    }

    public static void createStudentTable() throws SQLException {
        try (Connection connection = JdbcConfig.getConnection()) {
            DSLContext dsl = JdbcConfig.createDslContext(connection);

            dsl.createTableIfNotExists("etudiant")
                    .column("id", SQLDataType.BIGINT.nullable(false))
                    .column("email", SQLDataType.VARCHAR(255))
                    .column("nom", SQLDataType.VARCHAR(150))
                    .column("telephone", SQLDataType.VARCHAR(30))
                    .column("dateNaissance", SQLDataType.DATE)
                    .column("adresse", SQLDataType.VARCHAR(255))
                    .column("filiere_id", SQLDataType.VARCHAR(36))
                    .constraints(primaryKey("id"))
                    .execute();

            System.out.println("Table etudiant created or already exists.");
        }
    }

    public static void createModeratorTable() throws SQLException {
        try (Connection connection = JdbcConfig.getConnection()) {
            DSLContext dsl = JdbcConfig.createDslContext(connection);

            dsl.createTableIfNotExists("moderateur")
                    .column("id", SQLDataType.VARCHAR(36).nullable(false))
                    .column("email", SQLDataType.VARCHAR(255))
                    .column("matricule", SQLDataType.VARCHAR(50))
                    .column("nom", SQLDataType.VARCHAR(150))
                    .column("telephone", SQLDataType.VARCHAR(30))
                    .column("adresse", SQLDataType.VARCHAR(255))
                    .column("specialite_id", SQLDataType.VARCHAR(36))
                    .constraints(
                            primaryKey("id"),
                            foreignKey("specialite_id").references("specialite", "id"))
                    .execute();

            System.out.println("Table moderateur created or already exists.");
        }
    }

    public static void createSpecialiteTable() throws SQLException {
        try (Connection connection = JdbcConfig.getConnection()) {
            DSLContext dsl = JdbcConfig.createDslContext(connection);

            dsl.createTableIfNotExists("specialite")
                    .column("id", SQLDataType.VARCHAR(36).nullable(false))
                    .column("nom", SQLDataType.VARCHAR(150))
                    .constraints(primaryKey("id"))
                    .execute();

            System.out.println("Table specialite created or already exists.");
        }
    }
}
