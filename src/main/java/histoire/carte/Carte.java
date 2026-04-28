package histoire.carte;

/**
 * Représente une carte du jeu de Cluedo.
 * Une carte enveloppe une valeur de type {@link ICarte} qui peut être
 * un personnage, un lieu ou une arme.
 */
public class Carte {
    private final ICarte valeur;
    public Carte(ICarte valeur) {
        this.valeur = valeur;
    }
    public ICarte getValeur() {
        return valeur;
    }
    public String getNom() {
        return valeur.getNom();
    }
}
