package serveur.app;

import plateau.PlateauCluedoException;
import serveur.metier.ServeurCluedo;

/**
 * Classe avec le main qui lance le serveur sur le port 4567.
 */
public class AppServeur {

    public static void main(String[] args) {
        try {
            new ServeurCluedo(4567);
            System.out.println("Serveur Cluedo démarré sur le port 4567");
        } catch (PlateauCluedoException e) {
            System.err.println("Impossible de charger le plateau : " + e.getMessage());
        }
    }
}

