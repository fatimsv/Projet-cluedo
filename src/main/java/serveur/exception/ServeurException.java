package serveur.exception;

/**
 * Exception levée par les classes du package {@code serveur} lorsqu'une
 * opération réseau ou protocolaire ne peut pas aboutir : connexion refusée,
 * pseudo déjà utilisé, message non conforme au protocole, etc.
 *
 * Les exceptions liées au déroulement du jeu lui-même sont quant à elles
 * encapsulées dans {@link histoire.exception.SuperviseurException}.
 */
public class ServeurException extends Exception {
    public ServeurException(String message) {
        super(message);
    }
}
