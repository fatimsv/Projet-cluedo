package serveur.metier;

import histoire.partie.Superviseur;
import plateau.PlateauCluedoException;
import serveur.exception.ServeurException;
import serveur.protocole.Expert;
import serveur.reseau.ConnexionJoueur;
import serveur.reseau.ThreadAcceptConnexion;

import java.util.ArrayList;

/**
 * Classe principale du serveur Cluedo.
 * Elle ne gère pas les sockets : elle garde juste la liste des joueurs connectés,
 * le Superviseur qui s'occupe de la partie, et la chaîne d'experts qui traite les messages.
 */
public class ServeurCluedo {

    private int port;
    private ArrayList<ConnexionJoueur> connexions = new ArrayList<>();
    private Superviseur superviseur;

    /** Le premier expert de la chaîne de responsabilité. */
    private Expert chaineExperts;

    public ServeurCluedo(int port) throws PlateauCluedoException {
        this.port = port;
        this.superviseur = new Superviseur();

        // On lance le thread qui s'occupe d'accepter les connexions des joueurs
        new ThreadAcceptConnexion(this);
    }

    public int getPort() {
        return port;
    }

    public Superviseur getSuperviseur() {
        return superviseur;
    }

    public int nombreConnexions() {
        return connexions.size();
    }

    /** Ajoute un joueur à la liste des joueurs connectés. */
    public void ajouter(ConnexionJoueur connexion) throws ServeurException {
        if (connexion == null)
            throw new ServeurException("La connexion est null");
        connexions.add(connexion);
    }

    /** Retire un joueur de la liste des joueurs connectés. */
    public void retirer(ConnexionJoueur connexion) throws ServeurException {
        if (connexion == null)
            throw new ServeurException("La connexion est null");
        connexions.remove(connexion);
    }

    /** Cherche la connexion d'un joueur grâce à son pseudo. */
    public ConnexionJoueur getConnexion(String pseudo) throws ServeurException {
        for (ConnexionJoueur c : connexions) {
            if (pseudo.equals(c.getPseudo()))
                return c;
        }
        throw new ServeurException("Aucun joueur connecté avec le pseudo " + pseudo);
    }

    public ArrayList<ConnexionJoueur> getConnexions() {
        return connexions;
    }

    /** Branche le premier expert de la chaîne. Sera appelé à l'étape 5. */
    public void setChaineExperts(Expert chaineExperts) {
        this.chaineExperts = chaineExperts;
    }

    /**
     * Méthode appelée par ConnexionJoueur quand un message valide est reçu.
     * On délègue au premier expert de la chaîne.
     */
    public void traiterMessage(String message, ConnexionJoueur emetteur) {
        if (chaineExperts == null) {
            emetteur.envoyerErreur("La chaîne d'experts n'est pas encore configurée");
            return;
        }
        chaineExperts.recevoir(message, emetteur);
    }
}
