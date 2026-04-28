package serveur.reseau;

import serveur.exception.ServeurException;
import serveur.metier.ServeurCluedo;

import java.io.IOException;
import java.net.Socket;
import java.util.regex.Pattern;

/**
 * Représente la connexion d'un joueur distant au serveur.
 * Cette classe fait le lien entre le ThreadConnexion (qui lit les messages bruts)
 * et le serveur (qui s'occupe du jeu).
 *
 * A l'étape 3, on vérifie que les messages reçus respectent bien le protocole.
 * Si ce n'est pas le cas, on renvoie @ERROR au client.
 * La vraie répartition des messages vers le métier sera faite à l'étape 4
 * grâce à une chaîne de responsabilité.
 */
public class ConnexionJoueur {

    // ====== Les regex du protocole Cluedo (sujet PS4) ======

    // @CONNEXION joueur personnage
    private static final String regexCONNEXION = "^@CONNEXION \\p{Alnum}+ [\\p{Alpha}_]+$";

    // @DECONNEXION
    private static final String regexDECONNEXION = "^@DECONNEXION$";

    // @DEMARRER
    private static final String regexDEMARRER = "^@DEMARRER$";

    // @LANCER_DES
    private static final String regexLANCER_DES = "^@LANCER_DES$";

    // @ALLER_VERS ligne colonne
    private static final String regexALLER_VERS = "^@ALLER_VERS \\d+ \\d+$";

    // @SOUPCONNER personnage lieu arme
    private static final String regexSOUPCONNER = "^@SOUPCONNER [\\p{Alpha}_]+ [\\p{Alpha}_]+ [\\p{Alpha}_]+$";

    // @ACCUSER personnage lieu arme
    private static final String regexACCUSER = "^@ACCUSER [\\p{Alpha}_]+ [\\p{Alpha}_]+ [\\p{Alpha}_]+$";

    // @FIN_TOUR
    private static final String regexFIN_TOUR = "^@FIN_TOUR$";

    // @INDICE carte
    private static final String regexINDICE = "^@INDICE [\\p{Alpha}_]+$";

    // La liste de tous les messages que le serveur peut recevoir
    private static final String[] protocole = {
            regexCONNEXION,
            regexDECONNEXION,
            regexDEMARRER,
            regexLANCER_DES,
            regexALLER_VERS,
            regexSOUPCONNER,
            regexACCUSER,
            regexFIN_TOUR,
            regexINDICE
    };

    // ====== Les attributs ======

    private String pseudo;          // le nom du joueur (rempli au @CONNEXION)
    private Socket socket;
    private ServeurCluedo serveur;
    private ThreadConnexion threadConnexion;

    public ConnexionJoueur(Socket socket, ServeurCluedo serveur) {
        this.socket = socket;
        this.serveur = serveur;
        this.threadConnexion = new ThreadConnexion(this, socket);
    }

    // ====== Accesseurs simples ======

    public String getPseudo() {
        return pseudo;
    }

    public void setPseudo(String pseudo) {
        this.pseudo = pseudo;
    }

    public ServeurCluedo getServeur() {
        return serveur;
    }

    // ====== Réception des messages ======

    /**
     * Méthode appelée par le ThreadConnexion à chaque message reçu du client.
     * On vérifie d'abord que le message respecte le protocole.
     * Si oui, pour l'instant on l'affiche juste dans la console (étape 4 fera mieux).
     * Sinon, on renvoie @ERROR au client.
     */
    public void traiterMessage(String message) {
        // Cas 1 : le client a fermé sa connexion
        if (message == null) {
            System.out.println("Joueur déconnecté");
            try {
                serveur.retirer(this);
            } catch (ServeurException e) {
                // tant pis
            }
            threadConnexion.fin();
            return;
        }

        // Cas 2 : message qui ne respecte pas le protocole
        if (!verifieProtocole(message)) {
            envoyerErreur("Message non reconnu : " + message);
            return;
        }

        // Cas 3 : message valide, on délègue à la chaîne d'experts
        System.out.println("[" + (pseudo == null ? "?" : pseudo) + "] " + message);
        serveur.traiterMessage(message, this);
    }

    // ====== Envoi de messages au client ======

    /** Envoie un message brut au client. */
    public void envoyerMessage(String message) {
        threadConnexion.envoyerMessage(message);
    }

    /** Envoie un message d'erreur au client (préfixé par @ERROR). */
    public void envoyerErreur(String contenu) {
        envoyerMessage("@ERROR " + contenu);
    }

    // ====== Vérification du protocole ======

    /**
     * Vérifie qu'un message correspond bien à au moins une des regex du protocole.
     */
    public boolean verifieProtocole(String message) {
        for (String regex : protocole) {
            Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
            if (pattern.matcher(message).matches()) {
                return true;
            }
        }
        return false;
    }
}
