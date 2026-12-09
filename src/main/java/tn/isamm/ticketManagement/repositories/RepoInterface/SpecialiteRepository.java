package tn.isamm.ticketManagement.repositories.RepoInterface;

import tn.isamm.ticketManagement.models.Specialite;
import java.util.List;
import java.util.Optional;

public interface SpecialiteRepository extends JooqRepository<Specialite> {

    void insertAll(List<Specialite> specialites);

    Optional<Specialite> findByName(String name);
}
