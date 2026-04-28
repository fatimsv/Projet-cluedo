package serveur.reseau;

import serveur.metier.ServeurCluedo;

import java.net.Socket;

/**
 * Représente la connexion d'un joueur distant au serveur.
 * Cette classe fait le lien entre le ThreadConnexion (qui lit les messages bruts)
 * et le serveur (qui s'occupe du jeu).
 *
 * A l'étape 2, cette classe est encore très simple. On ajoutera le protocole à l'étape 3.
 */
public class ConnexionJoueur {

    private String pseudo;
    private Socket socket;
    private ServeurCluedo serveur;
    private ThreadConnexion threadConnexion;

    public ConnexionJoueur(Socket socket, ServeurCluedo serveur) {
        this.socket = socket;
        this.serveur = serveur;
        // On crée le thread qui s'occupe de lire et écrire dans la socket
        this.threadConnexion = new ThreadConnexion(this, socket);
    }

    public String getPseudo() {
        return pseudo;
    }

    public void setPseudo(String pseudo) {
        this.pseudo = pseudo;
    }

    public ServeurCluedo getServeur() {
        return serveur;
    }

    /**
     * Méthode appelée par le ThreadConnexion à chaque message reçu du client.
     * Pour l'instant on l'affiche juste dans la console pour vérifier que ça marche.
     */
    public void traiterMessage(String message) {
        if (message == null) {
            // Le client a fermé la connexion
            System.out.println("Joueur déconnecté");
            return;
        }
        System.out.println("Message reçu : " + message);
    }

    /** Envoie un message au client. */
    public void envoyerMessage(String message) {
        threadConnexion.envoyerMessage(message);
    }
}
