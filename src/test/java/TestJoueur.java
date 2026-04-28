
import histoire.carte.Carte;
import histoire.carte.EArme;
import histoire.carte.EPersonnage;
import histoire.joueur.Joueur;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TestJoueur {

    @Test
    public void testCreationJoueurEtatInitial() {
        Joueur alice = new Joueur("Alice", EPersonnage.Mademoiselle_Rose);

        assertEquals("Alice", alice.getNom());
        assertEquals(EPersonnage.Mademoiselle_Rose, alice.getPersonnage());
        assertTrue(alice.getCartes().isEmpty());
        assertNull(alice.getPosition());
        assertEquals(0, alice.getDeplacementsPossibles());
        assertFalse(alice.aLanceLeDes());
        assertFalse(alice.estElimine());
    }

    @Test
    public void testAjouterCarte() {
        Joueur alice = new Joueur("Alice", EPersonnage.Mademoiselle_Rose);
        Carte carte = new Carte(EArme.Poignard);

        alice.ajouterCarte(carte);

        assertEquals(1, alice.getCartes().size());
        assertTrue(alice.getCartes().contains(carte));
    }

    @Test
    public void testDonnerDeplacements() {
        Joueur alice = new Joueur("Alice", EPersonnage.Mademoiselle_Rose);

        alice.donnerDeplacements(4);

        assertEquals(4, alice.getDeplacementsPossibles());
    }

    @Test
    public void testMarquerLancerDes() {
        Joueur alice = new Joueur("Alice", EPersonnage.Mademoiselle_Rose);

        assertFalse(alice.aLanceLeDes());

        alice.marquerLancerDes();

        assertTrue(alice.aLanceLeDes());
    }

    @Test
    public void testReinitialiserTour() {
        Joueur alice = new Joueur("Alice", EPersonnage.Mademoiselle_Rose);

        alice.donnerDeplacements(5);
        alice.marquerLancerDes();

        alice.reinitialiserTour();

        assertEquals(0, alice.getDeplacementsPossibles());
        assertFalse(alice.aLanceLeDes());
    }

    @Test
    public void testEliminerJoueur() {
        Joueur alice = new Joueur("Alice", EPersonnage.Mademoiselle_Rose);

        assertFalse(alice.estElimine());

        alice.eliminer();

        assertTrue(alice.estElimine());
    }

    @Test
    public void testInitialiserPosition() throws Exception {
        Joueur alice = new Joueur("Alice", EPersonnage.Mademoiselle_Rose);
        plateau.PlateauCluedo plateau = new plateau.PlateauCluedo();

        alice.initialiserPosition(plateau.getCase(8, 7));

        assertNotNull(alice.getPosition());
        assertEquals(8, alice.getPosition().getLigne());
        assertEquals(7, alice.getPosition().getColonne());
    }

    @Test
    public void testDeplacerVers() throws Exception {
        Joueur alice = new Joueur("Alice", EPersonnage.Mademoiselle_Rose);
        plateau.PlateauCluedo plateau = new plateau.PlateauCluedo();

        alice.initialiserPosition(plateau.getCase(8, 7));
        alice.donnerDeplacements(2);

        alice.deplacerVers(plateau.getCase(7, 7));

        assertEquals(7, alice.getPosition().getLigne());
        assertEquals(7, alice.getPosition().getColonne());
        assertEquals(1, alice.getDeplacementsPossibles());
    }

    @Test
    public void testEqualsMemeNom() {
        Joueur j1 = new Joueur("Alice", EPersonnage.Mademoiselle_Rose);
        Joueur j2 = new Joueur("Alice", EPersonnage.Colonel_Moutarde);

        assertEquals(j1, j2);
    }

    @Test
    public void testEqualsNomDifferent() {
        Joueur j1 = new Joueur("Alice", EPersonnage.Mademoiselle_Rose);
        Joueur j2 = new Joueur("Bob", EPersonnage.Mademoiselle_Rose);

        assertNotEquals(j1, j2);
    }
}