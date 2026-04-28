package histoire.joueur;

import histoire.carte.Carte;
import histoire.carte.ELieu;
import histoire.carte.EPersonnage;
import plateau.CaseCluedo;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Représente un joueur participant à une partie de Cluedo.
 * Un joueur est identifié par son nom unique et le personnage qu'il incarne.
 * Il possède une position sur le plateau, une main de cartes,
 * un compteur de déplacements restants, et un indicateur de lancer de dés.
 */
public class Joueur {

    private final String nom;
    private final EPersonnage personnage;
    private CaseCluedo position;
    private final ArrayList<Carte> cartes;
    private int deplacementsPossibles;
    private boolean aLanceLeDes;
    private boolean elimine;

    /**
     * Lieu de la dernière pièce où ce joueur a formulé un soupçon.
     * Sert à interdire deux soupçons consécutifs dans la même pièce.
     */
    private ELieu dernierLieuSoupcon;

    /**
     * Indique si le joueur a été déplacé dans sa pièce actuelle
     * par le soupçon d'un autre joueur (il peut alors y rester et y formuler une hypothèse).
     */
    private boolean deplaceParSoupcon;

    /**
     * Indique si le joueur a formulé une hypothèse ce tour-ci.
     * Après une hypothèse, le tour est terminé (pas de déplacement supplémentaire).
     */
    private boolean aFormuleHypothese;

    /**
     * Crée un nouveau joueur avec le nom et le personnage donnés.
     * Le joueur commence sans cartes, sans position, et n'a pas encore lancé les dés.
     *
     * @param nom        le nom unique du joueur
     * @param personnage le personnage incarné par ce joueur
     */
    public Joueur(String nom, EPersonnage personnage) {
        this.nom = nom;
        this.personnage = personnage;
        this.cartes = new ArrayList<>();
        this.deplacementsPossibles = 0;
        this.aLanceLeDes = false;
        this.elimine = false;
        this.dernierLieuSoupcon = null;
        this.deplaceParSoupcon = false;
        this.aFormuleHypothese = false;
    }

    /** @return le nom du joueur */
    public String getNom() {
        return nom;
    }

    /** @return le personnage incarné par ce joueur */
    public EPersonnage getPersonnage() {
        return personnage;
    }

    /** @return la case courante du joueur, ou {@code null} avant le démarrage */
    public CaseCluedo getPosition() {
        return position;
    }

    /** @return une vue non modifiable de la main du joueur */
    public List<Carte> getCartes() {
        return Collections.unmodifiableList(cartes);
    }

    /** @return le nombre de déplacements restants pour ce tour */
    public int getDeplacementsPossibles() {
        return deplacementsPossibles;
    }

    /** @return {@code true} si les dés ont déjà été lancés ce tour */
    public boolean aLanceLeDes() {
        return aLanceLeDes;
    }

    /** @return {@code true} si le joueur est éliminé */
    public boolean estElimine() {
        return elimine;
    }

    /** @return le lieu du dernier soupçon, ou {@code null} si aucun */
    public ELieu getDernierLieuSoupcon() {
        return dernierLieuSoupcon;
    }

    /** @param lieu le lieu du soupçon formulé */
    public void setDernierLieuSoupcon(ELieu lieu) {
        this.dernierLieuSoupcon = lieu;
    }

    /** @return {@code true} si le joueur a été déplacé dans sa pièce par un soupçon adverse */
    public boolean estDeplaceParSoupcon() {
        return deplaceParSoupcon;
    }

    /** @param deplaceParSoupcon {@code true} si déplacé par un soupçon */
    public void setDeplaceParSoupcon(boolean deplaceParSoupcon) {
        this.deplaceParSoupcon = deplaceParSoupcon;
    }

    /** @return {@code true} si une hypothèse a été formulée ce tour */
    public boolean aFormuleHypothese() {
        return aFormuleHypothese;
    }

    /** Marque que le joueur a formulé une hypothèse ce tour. */
    public void marquerHypothese() {
        this.aFormuleHypothese = true;
    }

    /**
     * Élimine ce joueur suite à une fausse accusation.
     * Le joueur ne pourra plus jouer mais ses cartes restent disponibles pour les soupçons.
     */
    public void eliminer() {
        this.elimine = true;
    }

    /**
     * Place le joueur sur la case donnée sans vérification de voisinage.
     * Utilisé lors du placement initial ou du repositionnement forcé (soupçon).
     *
     * @param position la case sur laquelle placer le joueur
     */
    public void initialiserPosition(CaseCluedo position) {
        this.position = position;
    }

    /**
     * Fixe le nombre de déplacements possibles pour ce tour.
     *
     * @param nb le nombre de déplacements à attribuer
     */
    public void donnerDeplacements(int nb) {
        this.deplacementsPossibles = nb;
    }

    /** Marque que le joueur a lancé les dés ce tour. */
    public void marquerLancerDes() {
        this.aLanceLeDes = true;
    }

    /**
     * Réinitialise l'état de début de tour : déplacements à 0, dés non lancés,
     * hypothèse non formulée. Le drapeau {@code deplaceParSoupcon} est conservé
     * car il a pu être positionné entre deux tours.
     */
    public void reinitialiserTour() {
        this.deplacementsPossibles = 0;
        this.aLanceLeDes = false;
        this.aFormuleHypothese = false;
    }

    /**
     * Ajoute une carte à la main du joueur.
     *
     * @param carte la carte à ajouter
     */
    public void ajouterCarte(Carte carte) {
        cartes.add(carte);
    }

    /**
     * Déplace le joueur vers la case donnée et décrémente le compteur de déplacements.
     *
     * @param caseDestination la case vers laquelle se déplacer
     */
    public void deplacerVers(CaseCluedo caseDestination) {
        this.position = caseDestination;
        this.deplacementsPossibles--;
    }

    /**
     * Deux joueurs sont égaux s'ils ont le même nom.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Joueur joueur = (Joueur) o;
        return Objects.equals(nom, joueur.nom);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(nom);
    }

    @Override
    public String toString() {
        return nom + " (" + personnage + ")";
    }
}
