package tn.isamm.ticketManagement.repositories;

import static tn.isamm.ticketManagement.configuration.DatabaseSchema.*;

import java.util.List;
import java.util.Optional;

import org.jooq.DSLContext;
import org.jooq.Record;
import org.jooq.impl.DSL;

import tn.isamm.ticketManagement.configuration.Mapper;
import tn.isamm.ticketManagement.models.Ticket;
import tn.isamm.ticketManagement.repositories.RepoInterface.TicketRepository;

/** jOOQ implementation of the ticket persistence contract. */
public class JooqTicketRepository implements TicketRepository {
    private final DSLContext dsl;

    public JooqTicketRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    @Override
    public Optional<Ticket> findById(String id) {
        Record record = dsl.select(TICKET_ID, TICKET_STATUT, TICKET_DATE_NAISSANCE,
                        TICKET_TITRE, TICKET_DESCRIPTION, TICKET_TAG)
                .from(TICKET)
                .where(TICKET_ID.eq(id))
                .fetchOne();
        return Optional.ofNullable(record).map(Mapper::toTicket);
    }

    @Override
    public List<Ticket> findAll() {
        return dsl.select(TICKET_ID, TICKET_STATUT, TICKET_DATE_NAISSANCE,
                        TICKET_TITRE, TICKET_DESCRIPTION, TICKET_TAG)
                .from(TICKET)
                .fetch(Mapper::toTicket);
    }

    @Override
    public int insert(Ticket ticket) {
        return dsl.insertInto(TICKET)
                .set(TICKET_ID, ticket.getId())
                .set(TICKET_STATUT, ticket.getStatut())
                .set(TICKET_DATE_NAISSANCE, ticket.getDateNaissance())
                .set(TICKET_TITRE, ticket.getTitre())
                .set(TICKET_DESCRIPTION, ticket.getDescription())
                .set(TICKET_TAG, ticket.getTag())
                .set(TICKET_ETUDIANT_ID, ticket.getEtudiant() == null ? null : ticket.getEtudiant().getId())
                .execute();
    }

    @Override
    public int insertWithAffectation(Ticket ticket, String moderatorId, String reason) {
        return dsl.transactionResult(configuration -> {
            org.jooq.DSLContext tx = DSL.using(configuration);
            int inserted = tx.insertInto(TICKET)
                    .set(TICKET_ID, ticket.getId())
                    .set(TICKET_STATUT, ticket.getStatut())
                    .set(TICKET_DATE_NAISSANCE, ticket.getDateNaissance())
                    .set(TICKET_TITRE, ticket.getTitre())
                    .set(TICKET_DESCRIPTION, ticket.getDescription())
                    .set(TICKET_TAG, ticket.getTag())
                    .set(TICKET_ETUDIANT_ID, ticket.getEtudiant() == null ? null : ticket.getEtudiant().getId())
                    .execute();

            if (inserted == 1) {
                tx.insertInto(AFFECTATION_TICKET)
                        .set(AFFECTATION_TICKET_TICKET_ID, ticket.getId())
                        .set(AFFECTATION_TICKET_MODERATEUR_ID, moderatorId)
                        .set(AFFECTATION_TICKET_AFFECTE_A, java.time.LocalDate.now())
                        .set(AFFECTATION_TICKET_RAISON, reason)
                        .set(AFFECTATION_TICKET_STATUS, "ASSIGNED")
                        .execute();
            }
            return inserted;
        });
    }

    @Override
    public List<Ticket> findAssignedTicketsByModeratorId(String moderatorId) {
        return dsl.select(TICKET_ID, TICKET_STATUT, TICKET_DATE_NAISSANCE,
                        TICKET_TITRE, TICKET_DESCRIPTION, TICKET_TAG)
                .from(TICKET)
                .join(AFFECTATION_TICKET)
                .on(TICKET_ID.eq(AFFECTATION_TICKET_TICKET_ID))
                .where(AFFECTATION_TICKET_MODERATEUR_ID.eq(moderatorId))
                .fetch(Mapper::toTicket);
    }

    @Override
    public int update(Ticket ticket) {
        return dsl.update(TICKET)
            .set(TICKET_STATUT, ticket.getStatut())
            .set(TICKET_DATE_NAISSANCE, ticket.getDateNaissance())
            .set(TICKET_TITRE, ticket.getTitre())
            .set(TICKET_DESCRIPTION, ticket.getDescription())
            .set(TICKET_TAG, ticket.getTag())
            .set(TICKET_ETUDIANT_ID, ticket.getEtudiant() == null ? null : ticket.getEtudiant().getId())
            .where(TICKET_ID.eq(ticket.getId()))
            .execute();
    }
}
