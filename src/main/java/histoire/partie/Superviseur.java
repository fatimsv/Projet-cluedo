package histoire.partie;

import histoire.joueur.Joueur;
import histoire.exception.SuperviseurException;
import histoire.carte.Carte;
import histoire.carte.EArme;
import histoire.carte.ELieu;
import histoire.carte.EPersonnage;
import plateau.CaseCluedo;
import plateau.PlateauCluedo;
import plateau.PlateauCluedoException;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Le Superviseur est l'objet central qui gère le déroulement d'une partie de Cluedo.
 * Il est responsable de :
 *
 * L'ajout et la validation des joueurs
 * Le démarrage de la partie (tirage de l'énigme, distribution des cartes, placement)
 * Le respect des règles à chaque action (déplacement, dés, soupçon, accusation)
 * La gestion du joueur courant et de l'ordre des tours
 *
 */
public class Superviseur {

    private final PlateauCluedo plateau;
    private final ArrayList<Joueur> joueurs;
    private Enigme enigme;
    private Joueur joueurCourant;
    private boolean partieEnCours;

    /**
     * Cartes restantes après la distribution équitable.
     * Dans une version du Cluedo, ces cartes sont placées face cachée
     * dans la Piscine (au centre du plateau).
     */
    private final ArrayList<Carte> cartesPiscine;

    /** Cases de départ des joueurs, dans l'ordre d'inscription. */
    private static final int[][] CASES_DEPART = {
            {0, 16}, {5, 0}, {7, 23}, {18, 0}, {24, 9}, {24, 14}
    };

    /**
     * Crée un nouveau Superviseur et initialise le plateau de jeu.
     *
     * @throws PlateauCluedoException si le fichier CSV du plateau est introuvable ou mal formé
     */
    public Superviseur() throws PlateauCluedoException {
        this.plateau = new PlateauCluedo();
        this.joueurs = new ArrayList<>();
        this.enigme = null;
        this.joueurCourant = null;
        this.partieEnCours = false;
        this.cartesPiscine = new ArrayList<>();
    }

    /**
     * Ajoute un joueur à la partie.
     * L'ajout est refusé si la partie est déjà démarrée, si le nombre maximum
     * de joueurs (6) est atteint, ou si le nom ou le personnage est déjà pris.
     *
     * @param joueur le joueur à ajouter
     * @throws SuperviseurException si l'ajout est impossible
     */
    public void ajouterJoueur(Joueur joueur) throws SuperviseurException {
        if (partieEnCours)
            throw new SuperviseurException("La partie est déjà démarrée !");
        if (joueurs.size() >= 6)
            throw new SuperviseurException("Il y a déjà 6 joueurs !");
        if (joueur == null)
            throw new SuperviseurException("Le joueur ne peut pas être null !");
        for (Joueur j : joueurs) {
            if (j.getNom().equals(joueur.getNom()))
                throw new SuperviseurException("Le nom " + joueur.getNom() + " est déjà pris !");
            if (j.getPersonnage().equals(joueur.getPersonnage()))
                throw new SuperviseurException("Le personnage " + joueur.getPersonnage() + " est déjà pris !");
        }
        joueurs.add(joueur);
    }

    /**
     * Démarre la partie : tire l'énigme au sort, distribue équitablement les cartes
     * restantes, place les joueurs sur leurs cases de départ, et désigne le premier joueur.
     * Les cartes en surplus (si le nombre ne se divise pas également) sont placées
     * dans la Piscine.
     *
     * @throws SuperviseurException   si la partie est déjà en cours ou s'il y a moins de 3 joueurs
     * @throws PlateauCluedoException si une case de départ est hors du plateau
     */
    public void demarrerPartie() throws SuperviseurException, PlateauCluedoException {
        if (partieEnCours)
            throw new SuperviseurException("La partie est déjà démarrée !");
        if (joueurs.size() < 3)
            throw new SuperviseurException("Il faut au moins 3 joueurs !");

        // Créer et mélanger toutes les cartes
        ArrayList<Carte> toutesLesCartes = new ArrayList<>();
        for (EArme arme : EArme.values())
            toutesLesCartes.add(new Carte(arme));
        for (ELieu lieu : ELieu.values())
            toutesLesCartes.add(new Carte(lieu));
        for (EPersonnage personnage : EPersonnage.values())
            toutesLesCartes.add(new Carte(personnage));
        Collections.shuffle(toutesLesCartes);

        // Tirer une carte de chaque type pour former l'énigme
        EArme armeEnigme = null;
        ELieu lieuEnigme = null;
        EPersonnage personnageEnigme = null;
        ArrayList<Carte> cartesRestantes = new ArrayList<>();
        for (Carte c : toutesLesCartes) {
            if (c.getValeur() instanceof EArme && armeEnigme == null)
                armeEnigme = (EArme) c.getValeur();
            else if (c.getValeur() instanceof ELieu && lieuEnigme == null)
                lieuEnigme = (ELieu) c.getValeur();
            else if (c.getValeur() instanceof EPersonnage && personnageEnigme == null)
                personnageEnigme = (EPersonnage) c.getValeur();
            else
                cartesRestantes.add(c);
        }
        enigme = new Enigme(personnageEnigme, lieuEnigme, armeEnigme);

        // Distribuer les cartes restantes équitablement
        Collections.shuffle(cartesRestantes);
        int nbJoueurs = joueurs.size();
        int nbCartesParJoueur = cartesRestantes.size() / nbJoueurs;
        int nbCartesDistribuees = nbCartesParJoueur * nbJoueurs;

        for (int i = 0; i < nbCartesDistribuees; i++) {
            joueurs.get(i % nbJoueurs).ajouterCarte(cartesRestantes.get(i));
        }

        // Les cartes en surplus sont placées dans la Piscine
        for (int i = nbCartesDistribuees; i < cartesRestantes.size(); i++) {
            cartesPiscine.add(cartesRestantes.get(i));
        }

        // Placer les joueurs sur leurs cases de départ
        for (int j = 0; j < joueurs.size(); j++) {
            CaseCluedo caseDepart = plateau.getCase(CASES_DEPART[j][0], CASES_DEPART[j][1]);
            caseDepart.entrer(joueurs.get(j));
            joueurs.get(j).initialiserPosition(caseDepart);
        }
        joueurCourant = joueurs.get(0);
        partieEnCours = true;
    }

    /**
     * Lance les dés pour le joueur donné et lui attribue le résultat comme déplacements possibles.
     * Le joueur doit être le joueur courant, ne pas avoir déjà lancé les dés,
     * et ne doit pas être obligé de quitter une pièce sans lancer les dés
     * (s'il a été déplacé par un soupçon, il peut rester ou partir).
     *
     * @param joueur le joueur qui lance les dés
     * @return la somme des deux dés (entre 2 et 12)
     * @throws SuperviseurException si la partie n'est pas en cours, si ce n'est pas le tour du joueur,
     *                              ou s'il a déjà lancé les dés ce tour
     */
    public int lancerDes(Joueur joueur) throws SuperviseurException {
        verifierPartieCourante();
        verifierJoueurCourant(joueur);
        if (joueur.aLanceLeDes())
            throw new SuperviseurException("Vous avez déjà lancé les dés ce tour !");

        // Le joueur lance les dés : il quitte sa pièce (il ne reste plus par soupçon)
        joueur.setDeplaceParSoupcon(false);

        int des = (int) (Math.random() * 6 + 1) + (int) (Math.random() * 6 + 1);
        joueur.donnerDeplacements(des);
        joueur.marquerLancerDes();
        return des;
    }


    /**
     * Déplace le joueur vers la case destination.
     *
     *   La destination doit être voisine de la position actuelle.
     *   Le joueur doit avoir des déplacements restants.
     *
     *   Pour un couloir, la case doit être libre (un seul occupant par case de couloir)
     *   Pour une pièce, plusieurs joueurs peuvent cohabiter : on cherche
     *   une case libre dans la pièce si la destination est occupée
     *   Dès que le joueur entre dans une pièce, ses déplacements tombent à 0.
     *
     *
     * @param joueur      le joueur à déplacer
     * @param destination la case cible
     * @throws SuperviseurException si le déplacement est interdit
     */
    public void deplacer(Joueur joueur, CaseCluedo destination) throws SuperviseurException {
        verifierPartieCourante();
        verifierJoueurCourant(joueur);

        if (joueur.getDeplacementsPossibles() <= 0) {
            throw new SuperviseurException("Vous n'avez plus de déplacements !");
        }

        if (!joueur.getPosition().estVoisin(destination)) {
            throw new SuperviseurException("Cette case n'est pas accessible !");
        }

        // Vérifier si la destination est un couloir occupé
        if (destination.getPiece() == null && !destination.estLibre()) {
            throw new SuperviseurException("Cette case est déjà occupée !");
        }

        // Si la destination est une pièce et la case exacte est occupée,
        // on cherche une case libre dans la même pièce
        CaseCluedo caseEffective = destination;
        if (destination.getPiece() != null && !destination.estLibre()) {
            caseEffective = trouverCaseLibreDansPiece(destination.getPiece());
            if (caseEffective == null) {
                throw new SuperviseurException("Aucune case libre dans cette pièce !");
            }
        }

        CaseCluedo ancienneCase = joueur.getPosition();
        ancienneCase.sortir();
        caseEffective.entrer(joueur);
        joueur.deplacerVers(caseEffective);

        // Le joueur ne reste plus par soupçon dès qu'il se déplace volontairement
        joueur.setDeplaceParSoupcon(false);

        // Le joueur quitte sa position : il pourra soupçonner dans une nouvelle pièce
        joueur.setDernierLieuSoupcon(null);
    }

    /**
     * Effectue un soupçon au nom du joueur courant.
     *
     *   Le joueur doit être dans une pièce.
     *   Le soupçon doit porter sur la pièce où se trouve le joueur.
     *   Le joueur ne peut pas formuler deux soupçons consécutifs dans la même pièce
     *       (il doit quitter la pièce et y revenir)
     *
     * Le suspect cité est déplacé dans la pièce du joueur courant.
     * Retourne le premier joueur suivant capable de réfuter, ou {@code null}.
     *
     * @param joueur  le joueur qui soupçonne
     * @param soupcon le soupçon formulé
     * @return le joueur qui peut réfuter, ou {@code null}
     * @throws SuperviseurException si les conditions du soupçon ne sont pas respectées
     */
    public Joueur soupconner(Joueur joueur, Soupcon soupcon) throws SuperviseurException {
        verifierPartieCourante();
        verifierJoueurCourant(joueur);

        if (soupcon == null)
            throw new SuperviseurException("Le soupçon ne peut pas être null !");

        if (joueur.getPosition().getPiece() == null)
            throw new SuperviseurException("Vous devez être dans une pièce pour soupçonner !");

        if (joueur.getPosition().getPiece() != soupcon.getLieu())
            throw new SuperviseurException("Vous devez soupçonner dans la pièce où vous êtes !");

        // Interdiction de deux soupçons consécutifs dans la même pièce
        // sauf si le joueur a été déplacé dans cette pièce par un soupçon adverse
        if (joueur.getDernierLieuSoupcon() == soupcon.getLieu()
                && !joueur.estDeplaceParSoupcon()) {
            throw new SuperviseurException(
                    "Vous ne pouvez pas formuler deux soupçons consécutifs dans la même pièce !");
        }

        // Marquer le soupçon
        joueur.setDernierLieuSoupcon(soupcon.getLieu());
        joueur.marquerHypothese();
        joueur.donnerDeplacements(0); // plus de déplacements après un soupçon

        // Déplacer le suspect soupçonné dans la pièce du joueur courant
        Joueur suspect = trouverJoueurParPersonnage(soupcon.getPersonnage());
        if (suspect != null && suspect != joueur) {
            CaseCluedo anciennePositionSuspect = suspect.getPosition();
            // D'abord libérer l'ancienne case du suspect
            if (anciennePositionSuspect != null) {
                anciennePositionSuspect.sortir();
            }
            // Puis chercher une case libre dans la pièce
            CaseCluedo casePourSuspect = trouverCaseLibreDansPiece(soupcon.getLieu());
            if (casePourSuspect != null) {
                casePourSuspect.entrer(suspect);
                suspect.initialiserPosition(casePourSuspect);
            } else {
                // Fallback : on place sur la même case que le joueur (ne devrait pas arriver)
                suspect.initialiserPosition(joueur.getPosition());
            }
            // Marquer que le suspect a été déplacé par un soupçon
            suspect.setDeplaceParSoupcon(true);
        }

        // Chercher en ordre de rotation le premier joueur pouvant réfuter
        Joueur courant = getJoueurSuivant(joueur);
        while (!courant.equals(joueur)) {
            if (peutRefuter(courant, soupcon)) {
                return courant;
            }
            courant = getJoueurSuivant(courant);
        }

        return null;
    }

    /**
     * Effectue une accusation finale au nom du joueur courant.
     * Si l'accusation est correcte, la partie se termine et le joueur a gagné.
     * Si elle est incorrecte, le joueur est éliminé (ne peut plus jouer).
     * Un joueur ne peut formuler qu'une seule accusation dans toute la partie.
     *
     * @param joueur  le joueur qui accuse
     * @param soupcon l'accusation finale
     * @return {@code true} si l'accusation est correcte (victoire), {@code false} sinon
     * @throws SuperviseurException si ce n'est pas le tour du joueur ou la partie non démarrée
     */
    public boolean accuser(Joueur joueur, Soupcon soupcon) throws SuperviseurException {
        verifierPartieCourante();
        verifierJoueurCourant(joueur);

        if (soupcon == null)
            throw new SuperviseurException("L'accusation ne peut pas être null !");

        boolean resultat = enigme.verifier(soupcon);

        if (resultat) {
            partieEnCours = false;
        } else {
            joueur.eliminer();

            try {
                joueurCourant = getJoueurSuivant(joueurCourant);
                joueurCourant.reinitialiserTour();
            } catch (IllegalStateException e) {
                // Tous les joueurs sont éliminés
                partieEnCours = false;
                joueurCourant = null;
            }
        }

        return resultat;
    }

    /**
     * Termine le tour du joueur courant et passe au joueur suivant.
     * Le nouvel état du joueur suivant est réinitialisé (dés non lancés, 0 déplacement).
     *
     * @param joueur le joueur qui souhaite finir son tour
     * @throws SuperviseurException si la partie n'est pas en cours ou si ce n'est pas le tour du joueur
     */
    public void finirTour(Joueur joueur) throws SuperviseurException {
        verifierPartieCourante();
        verifierJoueurCourant(joueur);

        try {
            joueurCourant = getJoueurSuivant(joueurCourant);
            joueurCourant.reinitialiserTour();
        } catch (IllegalStateException e) {
            partieEnCours =false;
            joueurCourant = null;
        }
    }

    // -------------------------------------------------------------------------
    // Accesseurs
    // -------------------------------------------------------------------------

    /** @return le plateau de jeu */
    public PlateauCluedo getPlateau() { return plateau; }

    /** @return la liste des joueurs */
    public ArrayList<Joueur> getJoueurs() { return joueurs; }

    /** @return l'énigme de la partie, ou {@code null} si la partie n'a pas démarré */
    public Enigme getEnigme() { return enigme; }

    /** @return le joueur dont c'est actuellement le tour */
    public Joueur getJoueurCourant() { return joueurCourant; }

    /** @return {@code true} si la partie est en cours */
    public boolean isPartieEnCours() { return partieEnCours; }

    /** @return les cartes restantes placées dans la Piscine (surplus de la distribution) */
    public ArrayList<Carte> getCartesPiscine() { return cartesPiscine; }

    /**
     * Retourne le joueur qui joue après le joueur donné, en rotation circulaire,
     * en sautant les joueurs éliminés.
     *
     * @param joueur le joueur de référence
     * @return le joueur suivant non éliminé
     * @throws IllegalArgumentException si le joueur n'est pas dans la liste
     * @throws IllegalStateException    si aucun joueur actif ne reste
     */
    public Joueur getJoueurSuivant(Joueur joueur) {
        int index = joueurs.indexOf(joueur);
        if (index == -1) {
            throw new IllegalArgumentException("Joueur inconnu");
        }

        int suivant = index;
        for (int i=0; i < joueurs.size(); i++) {
            suivant = (suivant+1) % joueurs.size();
            if (!joueurs.get(suivant).estElimine()) {
                return joueurs.get(suivant);
            }
        }

        throw new IllegalStateException("Aucun joueur actif restant");
    }

    // -------------------------------------------------------------------------
    // Méthodes utilitaires privées
    // -------------------------------------------------------------------------

    private void verifierPartieCourante() throws SuperviseurException {
        if (!partieEnCours)
            throw new SuperviseurException("La partie n'est pas démarrée !");
    }

    private void verifierJoueurCourant(Joueur joueur) throws SuperviseurException {
        if (!joueur.equals(joueurCourant))
            throw new SuperviseurException("Ce n'est pas votre tour !");
        if (joueur.estElimine())
            throw new SuperviseurException("Vous êtes éliminé !");
    }

    private Joueur trouverJoueurParPersonnage(EPersonnage personnage) {
        for (Joueur j :joueurs) {
            if (j.getPersonnage() == personnage) {
                return j;
            }
        }
        return null;
    }

    private boolean carteCorrespondAuSoupcon(Carte carte, Soupcon soupcon) {
        Object valeur = carte.getValeur();
        return valeur == soupcon.getPersonnage()
                || valeur == soupcon.getLieu()
                || valeur == soupcon.getArme();
    }

    /**
     * Cherche une case libre dans la pièce donnée.
     *
     * @param lieu la pièce dans laquelle chercher
     * @return une case libre, ou {@code null} si aucune case libre
     */
    private CaseCluedo trouverCaseLibreDansPiece(ELieu lieu) {
        try {
            for (int l = 0; l < PlateauCluedo.NOMBRE_LIGNES_PLATEAU; l++) {
                for (int c = 0; c < PlateauCluedo.NOMBRE_COLONNES_PLATEAU; c++) {
                    CaseCluedo caseCandidate = plateau.getCase(l, c);
                    if (caseCandidate.getPiece() == lieu && caseCandidate.estLibre()) {
                        return caseCandidate;
                    }
                }
            }
        } catch (PlateauCluedoException e) {
            // Ne devrait pas arriver avec des indices valides
        }
        return null;
    }

    // -------------------------------------------------------------------------
    // Méthodes publiques utilitaires (réfutation / montrer carte)
    // -------------------------------------------------------------------------

    /**
     * Vérifie si le joueur possède au moins une carte correspondant au soupçon.
     *
     * @param joueur  le joueur à vérifier
     * @param soupcon le soupçon formulé
     * @return true si le joueur peut réfuter
     * @throws SuperviseurException si un paramètre est null
     */
    public boolean peutRefuter(Joueur joueur, Soupcon soupcon) throws SuperviseurException {
        if (joueur == null)
            throw new SuperviseurException("Le joueur ne peut pas être null !");
        if (soupcon == null)
            throw new SuperviseurException("Le soupçon ne peut pas être null !");

        for (Carte c : joueur.getCartes()) {
            if (carteCorrespondAuSoupcon(c, soupcon)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Valide et retourne la carte qu'un joueur montre pour réfuter un soupçon.
     * La carte doit appartenir au joueur et correspondre au soupçon.
     *
     * @param joueur  le joueur qui montre la carte
     * @param soupcon le soupçon en cours
     * @param carte   la carte choisie par le joueur
     * @return la carte montrée
     * @throws SuperviseurException si la carte n'est pas valide
     */
    public Carte montrerCarte(Joueur joueur, Soupcon soupcon, Carte carte) throws SuperviseurException {
        if (joueur == null)
            throw new SuperviseurException("Le joueur ne peut pas être null !");
        if (soupcon == null)
            throw new SuperviseurException("Le soupçon ne peut pas être null !");
        if (carte == null)
            throw new SuperviseurException("La carte ne peut pas être null !");

        if (!joueur.getCartes().contains(carte))
            throw new SuperviseurException("Le joueur ne possède pas cette carte !");

        if (!carteCorrespondAuSoupcon(carte, soupcon))
            throw new SuperviseurException("Cette carte ne correspond pas au soupçon !");

        return carte;
    }
}
