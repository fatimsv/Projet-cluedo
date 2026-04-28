package histoire.partie;

import histoire.carte.EArme;
import histoire.carte.ELieu;
import histoire.carte.EPersonnage;

/**
 * Représente l'énigme secrète d'une partie de Cluedo.
 * L'énigme est composée d'un personnage, d'un lieu et d'une arme tirés au hasard
 * au démarrage de la partie. C'est la solution que les joueurs doivent deviner.
 */
public class Enigme {
    private final EPersonnage personnage;
    private final ELieu lieu;
    private final EArme arme;
    /**
     * Crée une nouvelle énigme avec les trois éléments donnés.
     *
     * @param personnage le personnage coupable
     * @param lieu       le lieu du crime
     * @param arme       l'arme du crime
     */
    public Enigme(EPersonnage personnage, ELieu lieu, EArme arme) {
        this.personnage = personnage;
        this.lieu = lieu;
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
    /**
     * Vérifie si un soupçon ou une accusation correspond à cette énigme.
     *
     * @param soupcon le soupçon à vérifier
     * @return {@code true} si les trois éléments correspondent
     */
    public boolean verifier(Soupcon soupcon) {
        return soupcon.getPersonnage() == personnage
                && soupcon.getLieu() == lieu
                && soupcon.getArme() == arme;
    }
}