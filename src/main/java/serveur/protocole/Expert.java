package serveur.protocole;

import serveur.reseau.ConnexionJoueur;

/**
 * Classe mère de tous les experts.
 * Un expert est responsable d'un seul type de message du protocole.
 * Les experts sont reliés entre eux pour former une chaîne :
 * si un expert ne sait pas traiter un message, il le passe au suivant.
 */
public abstract class Expert {

    /** L'expert suivant dans la chaîne (peut être null si on est le dernier). */
    private Expert suivant;

    /** Branche un autre expert à la suite de celui-ci. */
    public void setSuivant(Expert suivant) {
        this.suivant = suivant;
    }

    /** Renvoie true si cet expert sait traiter ce message. */
    public abstract boolean peutTraiter(String message);

    /** Traite le message. Cette méthode n'est appelée que si peutTraiter a renvoyé true. */
    public abstract void traiter(String message, ConnexionJoueur emetteur);

    /**
     * Méthode appelée pour donner un message à la chaîne.
     * Si cet expert sait traiter, il traite. Sinon, il passe le message au suivant.
     * Si personne ne sait traiter, on envoie une erreur au client.
     */
    public void recevoir(String message, ConnexionJoueur emetteur) {
        if (peutTraiter(message)) {
            traiter(message, emetteur);
        } else if (suivant != null) {
            suivant.recevoir(message, emetteur);
        } else {
            emetteur.envoyerErreur("Aucun expert ne sait traiter : " + message);
        }
    }
}
