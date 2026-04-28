package histoire.carte;

import java.util.Objects;

/**
 * Représente une carte du jeu de Cluedo.
 * Une carte contient directement une valeur d'énumération :
 * un personnage, un lieu ou une arme.
 */
public class Carte {
    private final Enum<?> valeur;

    public Carte(Enum<?> valeur) {
        if (!(valeur instanceof EPersonnage || valeur instanceof ELieu || valeur instanceof EArme)) {
            throw new IllegalArgumentException("Une carte doit contenir un personnage, un lieu ou une arme.");
        }
        this.valeur = valeur;
    }

    public Enum<?> getValeur() {
        return valeur;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Carte carte)) return false;
        return valeur == carte.valeur;
    }

    @Override
    public int hashCode() {
        return Objects.hash(valeur);
    }

    @Override
    public String toString() {
        return valeur.name();
    }
}