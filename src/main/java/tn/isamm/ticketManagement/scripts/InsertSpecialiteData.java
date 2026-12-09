package tn.isamm.ticketManagement.scripts;

import tn.isamm.ticketManagement.models.Specialite;
import tn.isamm.ticketManagement.repositories.RepoInterface.SpecialiteRepository;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class InsertSpecialiteData {

    private final SpecialiteRepository specialiteRepository;

    public InsertSpecialiteData(SpecialiteRepository specialiteRepository){
        this.specialiteRepository = specialiteRepository;
    }

    public void insertSpecialite(List<String> specialiteNameList){

        AtomicInteger index = new AtomicInteger(1);
        List<Specialite> specialites = specialiteNameList.stream().map(s  -> new Specialite(
                Integer.toString(index.getAndIncrement()), s)
        ).toList();


        specialiteRepository.insertAll(specialites);
    }
}
