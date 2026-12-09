package tn.isamm.ticketManagement.repositories.RepoInterface;

import tn.isamm.ticketManagement.models.Ticket;
import java.util.List;

public interface TicketRepository extends JooqRepository<Ticket> {
    int insertWithAffectation(Ticket ticket, String moderatorId, String reason);

    List<Ticket> findAssignedTicketsByModeratorId(String moderatorId);
}
