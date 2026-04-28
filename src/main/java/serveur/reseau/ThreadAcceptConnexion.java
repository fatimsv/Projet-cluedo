package serveur.reseau;

import serveur.exception.ServeurException;
import serveur.metier.ServeurCluedo;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Thread qui attend en boucle qu'un joueur se connecte au serveur.
 * Quand un joueur se connecte, on crée un ConnexionJoueur et on l'ajoute
 * à la liste des joueurs du serveur.
 */
public class ThreadAcceptConnexion extends Thread {

    private ServeurCluedo serveur;
    private ServerSocket serverSocket;

    public ThreadAcceptConnexion(ServeurCluedo serveur) {
        this.serveur = serveur;
        try {
            this.serverSocket = new ServerSocket(serveur.getPort());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        start();
    }

    @Override
    public void run() {
        try {
            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("Nouveau joueur connecté !");
                ConnexionJoueur connexion = new ConnexionJoueur(socket, serveur);
                serveur.ajouter(connexion);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (ServeurException e) {
            throw new RuntimeException(e);
        }
    }
}
