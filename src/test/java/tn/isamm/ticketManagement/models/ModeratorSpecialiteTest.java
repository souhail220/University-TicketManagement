package tn.isamm.ticketManagement.models;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class ModeratorSpecialiteTest {

    @Test
    void addModeratorLinksBothSides() {
        Specialite specialite = new Specialite("network", "Network");
        Moderateur moderator = new Moderateur("mod-1", "mod@example.com", "MAT-1",
                "Sara", "98765432", "Tunis", specialite);

        specialite.addModerateur(moderator);

        assertSame(specialite, moderator.getSpecialite());
        assertSame(moderator, specialite.getModerateurs().get(0));
    }

    @Test
    void removeModeratorUnlinksSpeciality() {
        Specialite specialite = new Specialite("software", "Software");
        Moderateur moderator = new Moderateur();

        specialite.addModerateur(moderator);
        specialite.removeModerateur(moderator);

        assertNull(moderator.getSpecialite());
    }
}
