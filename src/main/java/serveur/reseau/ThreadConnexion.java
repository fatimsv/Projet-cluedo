package serveur.reseau;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 * Thread qui s'occupe de lire et d'écrire les messages dans la socket d'un joueur.
 * Il y a un ThreadConnexion par joueur connecté.
 * Le thread ne regarde pas ce qu'il y a dans les messages : c'est ConnexionJoueur
 * qui s'occupe du protocole.
 */
public class ThreadConnexion extends Thread {

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private ConnexionJoueur connexion;
    private boolean fin = false;

    public ThreadConnexion(ConnexionJoueur connexion, Socket socket) {
        this.connexion = connexion;
        this.socket = socket;
        try {
            this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.out = new PrintWriter(socket.getOutputStream(), true);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        start();
    }

    @Override
    public void run() {
        while (!fin) {
            try {
                String message = in.readLine();
                connexion.traiterMessage(message);
            } catch (IOException e) {
                // Le client a coupé la connexion brutalement
                fin = true;
            }
        }
    }

    /** Envoie un message au client distant. */
    public void envoyerMessage(String message) {
        out.println(message);
    }

    /** Stoppe le thread. */
    public void fin() {
        fin = true;
    }
}
