package tn.isamm.ticketManagement.scenario;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Scanner;

import org.junit.jupiter.api.Test;

import tn.isamm.ticketManagement.repositories.RepoInterface.ModerateurRepository;
import tn.isamm.ticketManagement.repositories.RepoInterface.SpecialiteRepository;

class ModeratorScenariosTest {

    @Test
    void constructorRejectsNullRepositories() {
        assertThrows(IllegalArgumentException.class,
                () -> new ModeratorScenarios((ModerateurRepository) null,
                        (SpecialiteRepository) null, new Scanner("")));
    }
}
