package champollion;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EnseignantTest {
    private Enseignant prof;
    private UE uml;
    private UE java;
    private Salle salle;

    @BeforeEach
    void setUp() {
        prof = new Enseignant("Rémi", "remi@example.org");
        uml = new UE("UML");
        java = new UE("Java");
        salle = new Salle("A1", 30);
    }

    private Intervention seance(Enseignant e, UE ue, TypeIntervention type, int duree) {
        return new Intervention(e, ue, salle, type, LocalDate.of(2026, 1, 12), 8, duree);
    }

    @Test
    void nouvelEnseignantSansService() {
        assertEquals(0, prof.heuresPrevues());
        assertEquals(0, prof.heuresPrevuesPourUE(uml));
        assertEquals(0, prof.resteAPlanifier(uml, TypeIntervention.CM));
        assertTrue(prof.enSousService());
    }

    @Test
    void calculeEquivalentTD() {
        prof.ajouteEnseignement(uml, 10, 10, 10);
        assertEquals(33, prof.heuresPrevues());
        assertEquals(33, prof.heuresPrevuesPourUE(uml));
    }

    @Test
    void arronditLeTotalUneSeuleFois() {
        prof.ajouteEnseignement(uml, 0, 0, 1);
        prof.ajouteEnseignement(java, 0, 0, 1);
        assertEquals(1, prof.heuresPrevuesPourUE(uml));
        assertEquals(2, prof.heuresPrevues());
    }

    @Test
    void cumuleLesEnseignementsDUneMemeUE() {
        prof.ajouteEnseignement(uml, 0, 10, 0);
        prof.ajouteEnseignement(uml, 0, 5, 0);
        assertEquals(15, prof.heuresPrevuesPourUE(uml));
    }

    @Test
    void seuilDeSousService() {
        prof.ajouteEnseignement(uml, 0, 191, 0);
        assertTrue(prof.enSousService());
        prof.ajouteEnseignement(uml, 0, 1, 0);
        assertFalse(prof.enSousService());
    }

    @Test
    void resteAPlanifierDependDeLUEEtDuType() {
        prof.ajouteEnseignement(uml, 10, 20, 30);
        prof.ajouteEnseignement(java, 10, 20, 30);
        prof.ajouteIntervention(seance(prof, uml, TypeIntervention.TD, 3));
        assertEquals(17, prof.resteAPlanifier(uml, TypeIntervention.TD));
        assertEquals(10, prof.resteAPlanifier(uml, TypeIntervention.CM));
        assertEquals(30, prof.resteAPlanifier(uml, TypeIntervention.TP));
        assertEquals(20, prof.resteAPlanifier(java, TypeIntervention.TD));
    }

    @Test
    void permetDAtteindreExactementLeServicePrevu() {
        prof.ajouteEnseignement(uml, 4, 0, 0);
        prof.ajouteIntervention(seance(prof, uml, TypeIntervention.CM, 4));
        assertEquals(0, prof.resteAPlanifier(uml, TypeIntervention.CM));
    }

    @Test
    void refuseDeDepasserLeServicePrevu() {
        prof.ajouteEnseignement(uml, 4, 0, 0);
        prof.ajouteIntervention(seance(prof, uml, TypeIntervention.CM, 3));
        Intervention enTrop = seance(prof, uml, TypeIntervention.CM, 2);
        assertThrows(IllegalArgumentException.class, () -> prof.ajouteIntervention(enTrop));
        assertEquals(1, prof.resteAPlanifier(uml, TypeIntervention.CM));
    }

    @Test
    void uneInterventionAnnuleeNeComptePas() {
        prof.ajouteEnseignement(uml, 4, 0, 0);
        Intervention premiere = seance(prof, uml, TypeIntervention.CM, 4);
        prof.ajouteIntervention(premiere);
        premiere.setAnnulee(true);
        assertEquals(4, prof.resteAPlanifier(uml, TypeIntervention.CM));
        prof.ajouteIntervention(seance(prof, uml, TypeIntervention.CM, 4));
        assertEquals(0, prof.resteAPlanifier(uml, TypeIntervention.CM));
    }

    @Test
    void refuseDeDepasserLesTP() {
        prof.ajouteEnseignement(uml, 0, 0, 2);
        Intervention enTrop = seance(prof, uml, TypeIntervention.TP, 3);
        assertThrows(IllegalArgumentException.class, () -> prof.ajouteIntervention(enTrop));
    }
}
