package histoire.partie;

import histoire.carte.EArme;
import histoire.carte.ELieu;
import histoire.carte.EPersonnage;

import java.util.Objects;

/**
 * Représente un soupçon ou une accusation dans le Cluedo.
 * Un soupçon est composé d'un lieu, d'un personnage suspect et d'une arme.
 * Cette classe est également utilisée pour formuler une accusation finale.
 */
public class Soupcon  {
    private final ELieu lieu;
    private final EPersonnage personnage;
    private final EArme arme;
    /**
     * Crée un nouveau soupçon (ou accusation) avec les trois éléments donnés.
     *
     * @param lieu       le lieu du soupçon
     * @param personnage le personnage suspecté
     * @param arme       l'arme suspectée
     */
    public Soupcon(ELieu lieu, EPersonnage personnage, EArme arme) {
        this.lieu = lieu;
        this.personnage = personnage;
        this.arme = arme;
    }

    public EPersonnage getPersonnage() {
        return personnage;
    }

    public ELieu getLieu() {
        return lieu;
    }

    public EArme getArme() {
        return arme;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Soupcon soupcon = (Soupcon) o;
        return lieu == soupcon.lieu && personnage == soupcon.personnage && arme == soupcon.arme;
    }

    @Override
    public int hashCode() {
        int result = Objects.hashCode(lieu);
        result = 31 * result + Objects.hashCode(personnage);
        result = 31 * result + Objects.hashCode(arme);
        return result;
    }
}
