package plateau;

import histoire.carte.ELieu;
import histoire.joueur.Joueur;

import java.util.ArrayList;

/**
 * Une case du plateau contient :
 * - éventuellement le joueur qui s'y trouve
 * - éventuellement la pièce à laquelle elle appartient
 * - la liste de ses cases voisines
 */
public class CaseCluedo {
    private int ligne;
    private int colonne;
    private ELieu piece;
    private Joueur occupant;
    private ArrayList<CaseCluedo> listeVoisins;

    public CaseCluedo(int ligne, int colonne) {
        this.ligne = ligne;
        this.colonne = colonne;
        this.piece = null;
        this.occupant = null;
        this.listeVoisins = new ArrayList<>();
    }

    public void ajouterVoisin(CaseCluedo aCase) {
        if (aCase == null) {
            throw new NullPointerException("La case est null");
        }

        if (listeVoisins.contains(aCase)) {
            return;
        }

        listeVoisins.add(aCase);
        aCase.ajouterVoisin(this);
    }

    public boolean estVoisin(CaseCluedo aCase) {
        return listeVoisins.contains(aCase);
    }

    public void setPiece(ELieu lieu) {
        this.piece = lieu;
    }

    public ELieu getPiece() {
        return piece;
    }

    public int getLigne() {
        return ligne;
    }

    public int getColonne() {
        return colonne;
    }

    public ArrayList<CaseCluedo> getVoisinnage() {
        return listeVoisins;
    }

    public boolean estLibre() {
        return occupant == null;
    }

    public Joueur getOccupant() {
        return occupant;
    }

    public void entrer(Joueur joueur) {
        if (joueur == null) {
            throw new NullPointerException("Le joueur est null");
        }
        if (!estLibre()) {
            throw new IllegalStateException("La case est déjà occupée");
        }
        occupant = joueur;
    }

    public void sortir() {
        occupant = null;
    }

    @Override
    public String toString() {
        return "Case{" +
                "ligne=" + ligne +
                ", colonne=" + colonne +
                ", piece=" + piece +
                ", occupant=" + (occupant == null ? "null" : occupant.getNom()) +
                '}';
    }
}