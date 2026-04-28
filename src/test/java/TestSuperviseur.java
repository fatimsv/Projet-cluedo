
import histoire.carte.Carte;
import histoire.carte.EArme;
import histoire.carte.ELieu;
import histoire.carte.EPersonnage;
import histoire.exception.SuperviseurException;
import histoire.joueur.Joueur;
import histoire.partie.Enigme;
import histoire.partie.Soupcon;
import histoire.partie.Superviseur;
import plateau.CaseCluedo;
import plateau.PlateauCluedoException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TestSuperviseur {

    // =========================================================================
    // Helper : crée un superviseur avec 3 joueurs et démarre la partie
    // =========================================================================
    private Superviseur creerPartie3Joueurs() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = new Superviseur();
        superviseur.ajouterJoueur(new Joueur("Alice", EPersonnage.Mademoiselle_Rose));
        superviseur.ajouterJoueur(new Joueur("Bob", EPersonnage.Colonel_Moutarde));
        superviseur.ajouterJoueur(new Joueur("Charles", EPersonnage.Madame_Leblanc));
        superviseur.demarrerPartie();
        return superviseur;
    }

    private Joueur getAlice(Superviseur s) { return s.getJoueurs().get(0); }
    private Joueur getBob(Superviseur s) { return s.getJoueurs().get(1); }
    private Joueur getCharles(Superviseur s) { return s.getJoueurs().get(2); }

    /**
     * Place un joueur sur une case donnée en le retirant de sa case actuelle.
     */
    private void placerJoueur(Superviseur s, Joueur j, int ligne, int col) throws PlateauCluedoException {
        if (j.getPosition() != null) {
            j.getPosition().sortir();
        }
        CaseCluedo dest = s.getPlateau().getCase(ligne, col);
        dest.entrer(j);
        j.initialiserPosition(dest);
    }

    // =========================================================================
    // Tests d'ajout de joueurs
    // =========================================================================

    @Test
    public void testDemarrageAvecMoinsDe3Joueurs() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = new Superviseur();
        superviseur.ajouterJoueur(new Joueur("Alice", EPersonnage.Mademoiselle_Rose));
        superviseur.ajouterJoueur(new Joueur("Bob", EPersonnage.Colonel_Moutarde));
        assertThrows(SuperviseurException.class, () -> superviseur.demarrerPartie());
    }

    @Test
    public void testAjoutNomDejaPris() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = new Superviseur();
        superviseur.ajouterJoueur(new Joueur("Alice", EPersonnage.Mademoiselle_Rose));
        assertThrows(SuperviseurException.class, () ->
                superviseur.ajouterJoueur(new Joueur("Alice", EPersonnage.Colonel_Moutarde)));
    }

    @Test
    public void testAjoutPersonnageDejaPris() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = new Superviseur();
        superviseur.ajouterJoueur(new Joueur("Alice", EPersonnage.Mademoiselle_Rose));
        assertThrows(SuperviseurException.class, () ->
                superviseur.ajouterJoueur(new Joueur("Bob", EPersonnage.Mademoiselle_Rose)));
    }

    @Test
    public void testAjoutJoueurNull() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = new Superviseur();
        assertThrows(SuperviseurException.class, () -> superviseur.ajouterJoueur(null));
    }

    @Test
    public void testAjoutPlusDe6Joueurs() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = new Superviseur();
        superviseur.ajouterJoueur(new Joueur("J1", EPersonnage.Mademoiselle_Rose));
        superviseur.ajouterJoueur(new Joueur("J2", EPersonnage.Colonel_Moutarde));
        superviseur.ajouterJoueur(new Joueur("J3", EPersonnage.Madame_Leblanc));
        superviseur.ajouterJoueur(new Joueur("J4", EPersonnage.Reverend_Olive));
        superviseur.ajouterJoueur(new Joueur("J5", EPersonnage.Madame_Pervenche));
        superviseur.ajouterJoueur(new Joueur("J6", EPersonnage.Professeur_Violet));
        assertThrows(SuperviseurException.class, () ->
                superviseur.ajouterJoueur(new Joueur("J7", EPersonnage.Mademoiselle_Rose)));
    }

    @Test
    public void testAjoutJoueurApresDemarrage() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        assertThrows(SuperviseurException.class, () ->
                superviseur.ajouterJoueur(new Joueur("Donald", EPersonnage.Reverend_Olive)));
    }

    // =========================================================================
    // Tests de démarrage de la partie
    // =========================================================================

    @Test
    public void testDemarrageAvec3Joueurs() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        assertNotNull(superviseur.getEnigme());
        assertEquals(6, getAlice(superviseur).getCartes().size());
        assertEquals("Alice", superviseur.getJoueurCourant().getNom());
    }

    @Test
    public void testEnigmeNullAvantDemarrage() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = new Superviseur();
        superviseur.ajouterJoueur(new Joueur("Alice", EPersonnage.Mademoiselle_Rose));
        assertNull(superviseur.getEnigme());
    }

    @Test
    public void testJoueurZeroCartesAvantDemarrage() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = new Superviseur();
        Joueur alice = new Joueur("Alice", EPersonnage.Mademoiselle_Rose);
        superviseur.ajouterJoueur(alice);
        assertEquals(0, alice.getCartes().size());
    }

    @Test
    public void testTousLesJoueursOnt6Cartes() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        assertEquals(6, getAlice(superviseur).getCartes().size());
        assertEquals(6, getBob(superviseur).getCartes().size());
        assertEquals(6, getCharles(superviseur).getCartes().size());
    }

    @Test
    public void testEnigmeComposantsNonNull() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        assertNotNull(superviseur.getEnigme().getPersonnage());
        assertNotNull(superviseur.getEnigme().getLieu());
        assertNotNull(superviseur.getEnigme().getArme());
    }

    @Test
    public void testCartesEnigmeAbsentesDesToutesLesMains() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        Enigme enigme = superviseur.getEnigme();
        for (Joueur j : superviseur.getJoueurs()) {
            for (Carte c : j.getCartes()) {
                assertNotEquals(enigme.getPersonnage(), c.getValeur(),
                        j.getNom() + " possède le personnage de l'énigme");
                assertNotEquals(enigme.getLieu(), c.getValeur(),
                        j.getNom() + " possède le lieu de l'énigme");
                assertNotEquals(enigme.getArme(), c.getValeur(),
                        j.getNom() + " possède l'arme de l'énigme");
            }
        }
    }

    @Test
    public void testDemarrerPartieDejaEnCours() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        assertThrows(SuperviseurException.class, () -> superviseur.demarrerPartie());
    }

    @Test
    public void testCartesPiscineAvec4Joueurs() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = new Superviseur();
        superviseur.ajouterJoueur(new Joueur("J1", EPersonnage.Mademoiselle_Rose));
        superviseur.ajouterJoueur(new Joueur("J2", EPersonnage.Colonel_Moutarde));
        superviseur.ajouterJoueur(new Joueur("J3", EPersonnage.Madame_Leblanc));
        superviseur.ajouterJoueur(new Joueur("J4", EPersonnage.Reverend_Olive));
        superviseur.demarrerPartie();

        // 18 cartes / 4 joueurs = 4 chacun + 2 dans la piscine
        assertEquals(4, superviseur.getJoueurs().get(0).getCartes().size());
        assertEquals(2, superviseur.getCartesPiscine().size());
    }

    @Test
    public void testCartesPiscineAvec5Joueurs() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = new Superviseur();
        superviseur.ajouterJoueur(new Joueur("J1", EPersonnage.Mademoiselle_Rose));
        superviseur.ajouterJoueur(new Joueur("J2", EPersonnage.Colonel_Moutarde));
        superviseur.ajouterJoueur(new Joueur("J3", EPersonnage.Madame_Leblanc));
        superviseur.ajouterJoueur(new Joueur("J4", EPersonnage.Reverend_Olive));
        superviseur.ajouterJoueur(new Joueur("J5", EPersonnage.Madame_Pervenche));
        superviseur.demarrerPartie();

        // 18 cartes / 5 joueurs = 3 chacun + 3 dans la piscine
        assertEquals(3, superviseur.getJoueurs().get(0).getCartes().size());
        assertEquals(3, superviseur.getCartesPiscine().size());
    }

    // =========================================================================
    // Tests d'ordre des joueurs
    // =========================================================================

    @Test
    public void testJoueurSuivant() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        Joueur alice = getAlice(superviseur);
        Joueur bob = getBob(superviseur);
        Joueur charles = getCharles(superviseur);
        assertEquals(bob, superviseur.getJoueurSuivant(alice));
        assertEquals(charles, superviseur.getJoueurSuivant(bob));
        assertEquals(alice, superviseur.getJoueurSuivant(charles));
    }

    @Test
    public void testPositionsDepart() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        assertEquals(0, getAlice(superviseur).getPosition().getLigne());
        assertEquals(16, getAlice(superviseur).getPosition().getColonne());
        assertEquals(5, getBob(superviseur).getPosition().getLigne());
        assertEquals(0, getBob(superviseur).getPosition().getColonne());
        assertEquals(7, getCharles(superviseur).getPosition().getLigne());
        assertEquals(23, getCharles(superviseur).getPosition().getColonne());
    }

    // =========================================================================
    // Tests des dés
    // =========================================================================

    @Test
    public void testLancerDesJoueurCourant() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
       int des = superviseur.lancerDes(getAlice(superviseur));


        assertTrue(des >= 2 && des <= 12);
        assertTrue(getAlice(superviseur).getDeplacementsPossibles() >= 2);
    }

    @Test
    public void testLancerDesDeuxFois() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        superviseur.lancerDes(getAlice(superviseur));
        assertThrows(SuperviseurException.class, () -> superviseur.lancerDes(getAlice(superviseur)));
    }

    @Test
    public void testLancerDesMauvaisJoueur() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        assertThrows(SuperviseurException.class, () -> superviseur.lancerDes(getBob(superviseur)));
    }

    @Test
    public void testLancerDesPartieNonDemarree() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = new Superviseur();
        Joueur alice = new Joueur("Alice", EPersonnage.Mademoiselle_Rose);
        assertThrows(SuperviseurException.class, () -> superviseur.lancerDes(alice));
    }

    @Test
    public void testLancerDesMarqueEtCoherent() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        int resultat = superviseur.lancerDes(getAlice(superviseur));
        assertTrue(getAlice(superviseur).aLanceLeDes());
        assertEquals(resultat, getAlice(superviseur).getDeplacementsPossibles());
    }

    // =========================================================================
    // Tests de déplacement
    // =========================================================================

    @Test
    public void testDeplacementVersCaseOccupee() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        Joueur alice = getAlice(superviseur);
        Joueur bob = getBob(superviseur);

        placerJoueur(superviseur, alice, 8, 7);
        placerJoueur(superviseur, bob, 9, 7);
        alice.donnerDeplacements(1);

        assertThrows(SuperviseurException.class, () ->
                superviseur.deplacer(alice, superviseur.getPlateau().getCase(9, 7)));
    }

    @Test
    public void testDeplacementCaseNonVoisine() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        Joueur alice = getAlice(superviseur);

        placerJoueur(superviseur, alice, 8, 7);
        alice.donnerDeplacements(1);

        assertThrows(SuperviseurException.class, () ->
                superviseur.deplacer(alice, superviseur.getPlateau().getCase(10, 7)));
    }

    @Test
    public void testDeplacementValide() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        Joueur alice = getAlice(superviseur);

        placerJoueur(superviseur, alice, 8, 7);
        alice.donnerDeplacements(1);

        superviseur.deplacer(alice, superviseur.getPlateau().getCase(7, 7));
        assertEquals(7, alice.getPosition().getLigne());
        assertEquals(7, alice.getPosition().getColonne());
        assertEquals(0, alice.getDeplacementsPossibles());
    }

    @Test
    public void testDeplacementSansDeplacementRestant() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        Joueur alice = getAlice(superviseur);

        placerJoueur(superviseur, alice, 8, 7);
        alice.donnerDeplacements(0);

        assertThrows(SuperviseurException.class, () ->
                superviseur.deplacer(alice, superviseur.getPlateau().getCase(7, 7)));
    }

    @Test
    public void testCaseLibreApresDeplacementEtCaseOccupeeApres() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        Joueur alice = getAlice(superviseur);

        placerJoueur(superviseur, alice, 8, 7);
        alice.donnerDeplacements(1);

        superviseur.deplacer(alice, superviseur.getPlateau().getCase(7, 7));

        assertTrue(superviseur.getPlateau().getCase(8, 7).estLibre());
        assertFalse(superviseur.getPlateau().getCase(7, 7).estLibre());
        assertEquals(alice, superviseur.getPlateau().getCase(7, 7).getOccupant());
    }

    @Test
    public void testDeplacementMauvaisJoueur() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        Joueur bob = getBob(superviseur);
        bob.donnerDeplacements(3);
        assertThrows(SuperviseurException.class, () ->
                superviseur.deplacer(bob, superviseur.getPlateau().getCase(6, 0)));
    }

    // =========================================================================
    // Tests de déplacement vers une pièce et passage secret
    // =========================================================================

    @Test
    public void testDeplacementVersPiece() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        Joueur alice = getAlice(superviseur);

        placerJoueur(superviseur, alice, 4, 6);
        alice.donnerDeplacements(2);

        superviseur.deplacer(alice, superviseur.getPlateau().getCase(1, 1));

        assertEquals(ELieu.Bureau, alice.getPosition().getPiece());
        // L'entrée dans la pièce coûte 1 déplacement, il en reste 1
        assertEquals(1, alice.getDeplacementsPossibles());
    }

    @Test
    public void testCaseLibreApresEntreeDansPiece() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        Joueur alice = getAlice(superviseur);

        placerJoueur(superviseur, alice, 4, 6);
        alice.donnerDeplacements(2);

        superviseur.deplacer(alice, superviseur.getPlateau().getCase(1, 1));

        assertTrue(superviseur.getPlateau().getCase(4, 6).estLibre());
        assertFalse(superviseur.getPlateau().getCase(1, 1).estLibre());
    }

    @Test
    public void testPassageSecret() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        Joueur alice = getAlice(superviseur);

        placerJoueur(superviseur, alice, 1, 1);
        alice.donnerDeplacements(1);

        superviseur.deplacer(alice, superviseur.getPlateau().getCase(22, 22));

        assertEquals(ELieu.Cuisine, alice.getPosition().getPiece());
        assertEquals(0, alice.getDeplacementsPossibles());
    }

    @Test
    public void testPassageSecretCasesLibreEtOccupee() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        Joueur alice = getAlice(superviseur);

        placerJoueur(superviseur, alice, 1, 1);
        alice.donnerDeplacements(1);

        superviseur.deplacer(alice, superviseur.getPlateau().getCase(22, 22));

        assertTrue(superviseur.getPlateau().getCase(1, 1).estLibre());
        assertFalse(superviseur.getPlateau().getCase(22, 22).estLibre());
        assertEquals(alice, superviseur.getPlateau().getCase(22, 22).getOccupant());
    }

    @Test
    public void testDeplacementVersBibliothequeDepuis8_6() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        Joueur alice = getAlice(superviseur);

        placerJoueur(superviseur, alice, 8, 7);
        alice.donnerDeplacements(1);

        superviseur.deplacer(alice, superviseur.getPlateau().getCase(8, 6));
        assertEquals(ELieu.Bibliotheque, alice.getPosition().getPiece());
    }

    @Test
    public void testDeplacementVersBibliothequeDepuis8_0() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        Joueur alice = getAlice(superviseur);

        placerJoueur(superviseur, alice, 8, 7);
        alice.donnerDeplacements(1);

        superviseur.deplacer(alice, superviseur.getPlateau().getCase(8, 0));
        assertEquals(ELieu.Bibliotheque, alice.getPosition().getPiece());
    }

    /** Scénario du sujet : Alice entre dans le Bureau avec 2, reste 1, puis passage secret, reste 0. */
    @Test
    public void testScenarioSujetBureauPuisPassageSecret() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        Joueur alice = getAlice(superviseur);

        placerJoueur(superviseur, alice, 4, 6);
        alice.donnerDeplacements(2);

        // Entrer dans le Bureau
        superviseur.deplacer(alice, superviseur.getPlateau().getCase(1, 1));
        assertEquals(ELieu.Bureau, alice.getPosition().getPiece());
        assertEquals(1, alice.getDeplacementsPossibles());

        assertTrue(superviseur.getPlateau().getCase(4, 6).estLibre());
        assertFalse(superviseur.getPlateau().getCase(1, 1).estLibre());

        // Passage secret vers la Cuisine
        superviseur.deplacer(alice, superviseur.getPlateau().getCase(22, 22));
        assertEquals(ELieu.Cuisine, alice.getPosition().getPiece());
        assertEquals(0, alice.getDeplacementsPossibles());

        assertTrue(superviseur.getPlateau().getCase(1, 1).estLibre());
        assertFalse(superviseur.getPlateau().getCase(22, 22).estLibre());
        assertEquals(alice, superviseur.getPlateau().getCase(22, 22).getOccupant());
    }

    // =========================================================================
    // Tests de fin de tour
    // =========================================================================

    @Test
    public void testFinirTourPasseAuJoueurSuivant() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        superviseur.lancerDes(getAlice(superviseur));
        superviseur.finirTour(getAlice(superviseur));

        assertEquals(getBob(superviseur), superviseur.getJoueurCourant());
        assertEquals(0, getBob(superviseur).getDeplacementsPossibles());
        assertFalse(getBob(superviseur).aLanceLeDes());
    }

    @Test
    public void testFinirTourMauvaisJoueur() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        assertThrows(SuperviseurException.class, () -> superviseur.finirTour(getBob(superviseur)));
    }

    @Test
    public void testFinirTourPartieNonDemarree() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = new Superviseur();
        Joueur alice = new Joueur("Alice", EPersonnage.Mademoiselle_Rose);
        assertThrows(SuperviseurException.class, () -> superviseur.finirTour(alice));
    }

    // =========================================================================
    // Tests de soupçon
    // =========================================================================

    @Test
    public void testSoupconImpossibleHorsPiece() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        Joueur alice = getAlice(superviseur);

        placerJoueur(superviseur, alice, 8, 7);

        Soupcon soupcon = new Soupcon(ELieu.Bureau, EPersonnage.Colonel_Moutarde, EArme.Poignard);
        assertThrows(SuperviseurException.class, () -> superviseur.soupconner(alice, soupcon));
    }

    @Test
    public void testSoupconImpossibleDansAutrePiece() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        Joueur alice = getAlice(superviseur);

        placerJoueur(superviseur, alice, 1, 1);

        Soupcon soupcon = new Soupcon(ELieu.Cuisine, EPersonnage.Colonel_Moutarde, EArme.Poignard);
        assertThrows(SuperviseurException.class, () -> superviseur.soupconner(alice, soupcon));
    }

    @Test
    public void testSoupconMauvaisJoueur() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        Soupcon soupcon = new Soupcon(ELieu.Bureau, EPersonnage.Colonel_Moutarde, EArme.Poignard);
        assertThrows(SuperviseurException.class, () -> superviseur.soupconner(getBob(superviseur), soupcon));
    }

    @Test
    public void testSoupconDeplaceLeSuspectDansLaPiece() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        Joueur alice = getAlice(superviseur);
        Joueur bob = getBob(superviseur);

        placerJoueur(superviseur, alice, 1, 1);
        placerJoueur(superviseur, bob, 8, 7);

        Soupcon soupcon = new Soupcon(ELieu.Bureau, EPersonnage.Colonel_Moutarde, EArme.Poignard);
        superviseur.soupconner(alice, soupcon);

        assertEquals(ELieu.Bureau, bob.getPosition().getPiece());
    }

    @Test
    public void testSoupconRefuteParPremierJoueurDansOrdre() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        Joueur alice = getAlice(superviseur);
        Joueur bob = getBob(superviseur);
        Joueur charles = getCharles(superviseur);

        placerJoueur(superviseur, alice, 1, 1);

        bob.ajouterCarte(new Carte(EArme.Poignard));
        charles.ajouterCarte(new Carte(EPersonnage.Professeur_Violet));

        Soupcon soupcon = new Soupcon(ELieu.Bureau, EPersonnage.Professeur_Violet, EArme.Poignard);

        Joueur refuteur = superviseur.soupconner(alice, soupcon);
        assertEquals(bob, refuteur);
    }

    @Test
    public void testSoupconPersonneNePeutRefuter() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        Joueur alice = getAlice(superviseur);

        ELieu lieuEnigme = superviseur.getEnigme().getLieu();
        CaseCluedo casePiece = null;
        for (int l = 0; l < 25 && casePiece == null; l++)
            for (int c = 0; c < 24 && casePiece == null; c++) {
                CaseCluedo candidate = superviseur.getPlateau().getCase(l, c);
                if (candidate.getPiece() == lieuEnigme && candidate.estLibre())
                    casePiece = candidate;
            }

        alice.getPosition().sortir();
        casePiece.entrer(alice);
        alice.initialiserPosition(casePiece);

        Soupcon soupcon = new Soupcon(
                lieuEnigme,
                superviseur.getEnigme().getPersonnage(),
                superviseur.getEnigme().getArme()
        );

        assertNull(superviseur.soupconner(alice, soupcon));
    }

    /** Après un soupçon, le joueur n'a plus de déplacements. */
    @Test
    public void testSoupconMetFinAuxDeplacements() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        Joueur alice = getAlice(superviseur);

        placerJoueur(superviseur, alice, 1, 1);
        alice.donnerDeplacements(5);

        Soupcon soupcon = new Soupcon(ELieu.Bureau, EPersonnage.Colonel_Moutarde, EArme.Poignard);
        superviseur.soupconner(alice, soupcon);

        assertEquals(0, alice.getDeplacementsPossibles());
    }

    /** Le suspect déplacé par un soupçon est marqué comme tel. */
    @Test
    public void testSuspectMarqueDeplaceParSoupcon() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        Joueur alice = getAlice(superviseur);
        Joueur bob = getBob(superviseur);

        placerJoueur(superviseur, alice, 1, 1);
        placerJoueur(superviseur, bob, 8, 7);

        Soupcon soupcon = new Soupcon(ELieu.Bureau, EPersonnage.Colonel_Moutarde, EArme.Poignard);
        superviseur.soupconner(alice, soupcon);

        assertTrue(bob.estDeplaceParSoupcon());
    }

    // =========================================================================
    // Tests de la règle : pas 2 soupçons consécutifs dans la même pièce
    // =========================================================================

    @Test
    public void testDeuxSoupconsConsecutifsMemesPieceInterdit() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        Joueur alice = getAlice(superviseur);

        placerJoueur(superviseur, alice, 1, 1);

        Soupcon s1 = new Soupcon(ELieu.Bureau, EPersonnage.Colonel_Moutarde, EArme.Poignard);
        superviseur.soupconner(alice, s1);

        // Alice finit son tour, Bob et Charles jouent, puis c'est de nouveau le tour d'Alice
        superviseur.finirTour(alice);
        superviseur.finirTour(getBob(superviseur));
        superviseur.finirTour(getCharles(superviseur));

        // Alice est toujours dans le Bureau (elle n'a pas bougé)
        // Elle ne peut pas refaire un soupçon dans le Bureau
        Soupcon s2 = new Soupcon(ELieu.Bureau, EPersonnage.Madame_Pervenche, EArme.Corde);
        assertThrows(SuperviseurException.class, () -> superviseur.soupconner(alice, s2));
    }

    /** Un joueur déplacé par soupçon peut formuler une hypothèse dans la pièce d'arrivée. */
    @Test
    public void testJoueurDeplaceParSoupconPeutSoupconnerDansCettePiece()
            throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        Joueur alice = getAlice(superviseur);
        Joueur bob = getBob(superviseur);

        // Mettre Alice dans le Bureau
        placerJoueur(superviseur, alice, 1, 1);
        // Mettre Bob ailleurs
        placerJoueur(superviseur, bob, 8, 7);

        // Alice soupçonne Bob dans le Bureau → Bob est déplacé dans le Bureau
        Soupcon s1 = new Soupcon(ELieu.Bureau, EPersonnage.Colonel_Moutarde, EArme.Poignard);
        superviseur.soupconner(alice, s1);
        superviseur.finirTour(alice);

        // C'est le tour de Bob. Il est dans le Bureau car déplacé par soupçon.
        // Il doit pouvoir soupçonner dans le Bureau même si c'est la première fois.
        assertEquals(ELieu.Bureau, bob.getPosition().getPiece());
        assertTrue(bob.estDeplaceParSoupcon());

        Soupcon s2 = new Soupcon(ELieu.Bureau, EPersonnage.Mademoiselle_Rose, EArme.Corde);
        assertDoesNotThrow(() -> superviseur.soupconner(bob, s2));
    }

    /** Un joueur qui quitte une pièce puis y revient peut à nouveau y soupçonner. */
    @Test
    public void testSoupconAutoriseSiJoueurQuittePuisRevientDansPiece()
            throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        Joueur alice = getAlice(superviseur);

        // Alice entre dans le Bureau
        placerJoueur(superviseur, alice, 1, 1);

        // Alice soupçonne dans le Bureau
        Soupcon s1 = new Soupcon(ELieu.Bureau, EPersonnage.Colonel_Moutarde, EArme.Poignard);
        superviseur.soupconner(alice, s1);
        superviseur.finirTour(alice);
        superviseur.finirTour(getBob(superviseur));
        superviseur.finirTour(getCharles(superviseur));

        // Le tour d'Alice revient. Elle quitte le Bureau en se déplaçant
        alice.donnerDeplacements(1);
        alice.getPosition().sortir();
        superviseur.getPlateau().getCase(4, 6).entrer(alice);
        alice.initialiserPosition(superviseur.getPlateau().getCase(4, 6));
        superviseur.deplacer(alice, superviseur.getPlateau().getCase(4, 5));

        superviseur.finirTour(alice);
        superviseur.finirTour(getBob(superviseur));
        superviseur.finirTour(getCharles(superviseur));

        // Alice revient dans le Bureau
        placerJoueur(superviseur, alice, 1, 1);

        // Elle doit pouvoir soupçonner car elle a quitté et réintégré la pièce
        Soupcon s2 = new Soupcon(ELieu.Bureau, EPersonnage.Madame_Pervenche, EArme.Corde);
        assertDoesNotThrow(() -> superviseur.soupconner(alice, s2));
    }

    // =========================================================================
    // Tests de réfutation / montrer carte
    // =========================================================================

    @Test
    public void testPeutRefuterVrai() throws Exception {
        Superviseur superviseur = new Superviseur();
        Joueur alice = new Joueur("Alice", EPersonnage.Mademoiselle_Rose);
        alice.ajouterCarte(new Carte(EArme.Poignard));

        Soupcon soupcon = new Soupcon(ELieu.Bureau, EPersonnage.Colonel_Moutarde, EArme.Poignard);
        assertTrue(superviseur.peutRefuter(alice, soupcon));
    }

    @Test
    public void testPeutRefuterFaux() throws Exception {
        Superviseur superviseur = new Superviseur();
        Joueur alice = new Joueur("Alice", EPersonnage.Mademoiselle_Rose);
        alice.ajouterCarte(new Carte(EArme.Corde));

        Soupcon soupcon = new Soupcon(ELieu.Bureau, EPersonnage.Colonel_Moutarde, EArme.Poignard);
        assertFalse(superviseur.peutRefuter(alice, soupcon));
    }

    @Test
    public void testMontrerCarteValide() throws Exception {
        Superviseur superviseur = new Superviseur();
        Joueur alice = new Joueur("Alice", EPersonnage.Mademoiselle_Rose);
        Carte carte = new Carte(EArme.Poignard);
        alice.ajouterCarte(carte);

        Soupcon soupcon = new Soupcon(ELieu.Bureau, EPersonnage.Colonel_Moutarde, EArme.Poignard);
        assertEquals(carte, superviseur.montrerCarte(alice, soupcon, carte));
    }

    @Test
    public void testMontrerCarteNonPossedee() throws Exception {
        Superviseur superviseur = new Superviseur();
        Joueur alice = new Joueur("Alice", EPersonnage.Mademoiselle_Rose);
        Carte carte = new Carte(EArme.Poignard);

        Soupcon soupcon = new Soupcon(ELieu.Bureau, EPersonnage.Colonel_Moutarde, EArme.Poignard);
        assertThrows(SuperviseurException.class, () -> superviseur.montrerCarte(alice, soupcon, carte));
    }

    @Test
    public void testMontrerCarteQuiNeCorrespondPasAuSoupcon() throws Exception {
        Superviseur superviseur = new Superviseur();
        Joueur alice = new Joueur("Alice", EPersonnage.Mademoiselle_Rose);
        Carte carte = new Carte(EArme.Corde);
        alice.ajouterCarte(carte);

        Soupcon soupcon = new Soupcon(ELieu.Bureau, EPersonnage.Colonel_Moutarde, EArme.Poignard);
        assertThrows(SuperviseurException.class, () -> superviseur.montrerCarte(alice, soupcon, carte));
    }

    // =========================================================================
    // Tests d'accusation
    // =========================================================================

    @Test
    public void testAccusationCorrecte() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        Soupcon bonneAccusation = new Soupcon(
                superviseur.getEnigme().getLieu(),
                superviseur.getEnigme().getPersonnage(),
                superviseur.getEnigme().getArme()
        );
        assertTrue(superviseur.accuser(getAlice(superviseur), bonneAccusation));
        assertFalse(superviseur.isPartieEnCours());
    }

    @Test
    public void testAccusationIncorrecte() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        Joueur alice = getAlice(superviseur);

        EPersonnage faux = superviseur.getEnigme().getPersonnage() == EPersonnage.Colonel_Moutarde
                ? EPersonnage.Mademoiselle_Rose : EPersonnage.Colonel_Moutarde;
        Soupcon mauvaiseAccusation = new Soupcon(
                superviseur.getEnigme().getLieu(), faux, superviseur.getEnigme().getArme());

        assertFalse(superviseur.accuser(alice, mauvaiseAccusation));
        assertTrue(superviseur.isPartieEnCours());
        assertTrue(alice.estElimine());
        assertEquals(getBob(superviseur), superviseur.getJoueurCourant());
    }

    @Test
    public void testAccusationMauvaisJoueur() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        Soupcon accusation = new Soupcon(ELieu.Bureau, EPersonnage.Colonel_Moutarde, EArme.Poignard);
        assertThrows(SuperviseurException.class, () -> superviseur.accuser(getBob(superviseur), accusation));
    }

    // =========================================================================
    // Tests d'élimination
    // =========================================================================

    @Test
    public void testJoueurElimineSauteDansOrdre() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        Joueur alice = getAlice(superviseur);

        EPersonnage faux = superviseur.getEnigme().getPersonnage() == EPersonnage.Mademoiselle_Rose
                ? EPersonnage.Colonel_Moutarde : EPersonnage.Mademoiselle_Rose;
        superviseur.accuser(alice, new Soupcon(superviseur.getEnigme().getLieu(), faux, superviseur.getEnigme().getArme()));

        assertEquals(getBob(superviseur), superviseur.getJoueurSuivant(getCharles(superviseur)));
    }

    @Test
    public void testJoueurMilieuElimineSaute() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();
        getBob(superviseur).eliminer();

        assertEquals(getCharles(superviseur), superviseur.getJoueurSuivant(getAlice(superviseur)));
        assertEquals(getAlice(superviseur), superviseur.getJoueurSuivant(getCharles(superviseur)));
    }

    @Test
    public void testTousEliminesSaufUnPartieTerminee() throws PlateauCluedoException, SuperviseurException {
        Superviseur superviseur = creerPartie3Joueurs();

        EPersonnage faux1 = superviseur.getEnigme().getPersonnage() == EPersonnage.Mademoiselle_Rose
                ? EPersonnage.Colonel_Moutarde : EPersonnage.Mademoiselle_Rose;
        superviseur.accuser(getAlice(superviseur),
                new Soupcon(superviseur.getEnigme().getLieu(), faux1, superviseur.getEnigme().getArme()));
        assertTrue(getAlice(superviseur).estElimine());
        assertTrue(superviseur.isPartieEnCours());

        EPersonnage faux2 = superviseur.getEnigme().getPersonnage() == EPersonnage.Reverend_Olive
                ? EPersonnage.Professeur_Violet : EPersonnage.Reverend_Olive;
        superviseur.accuser(getBob(superviseur),
                new Soupcon(superviseur.getEnigme().getLieu(), faux2, superviseur.getEnigme().getArme()));
        assertTrue(getBob(superviseur).estElimine());
        assertTrue(superviseur.isPartieEnCours());
    }
}
