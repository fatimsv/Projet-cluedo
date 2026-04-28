
import histoire.carte.EArme;
import histoire.carte.ELieu;
import histoire.carte.EPersonnage;
import histoire.partie.Enigme;
import histoire.partie.Soupcon;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TestEnigme {

    @Test
    public void testVerifierAccusationCorrecte() {
        Enigme enigme = new Enigme(EPersonnage.Colonel_Moutarde, ELieu.Cuisine, EArme.Poignard);
        Soupcon soupcon = new Soupcon(ELieu.Cuisine, EPersonnage.Colonel_Moutarde, EArme.Poignard);

        assertTrue(enigme.verifier(soupcon));
    }

    @Test
    public void testVerifierMauvaisPersonnage() {
        Enigme enigme = new Enigme(EPersonnage.Colonel_Moutarde, ELieu.Cuisine, EArme.Poignard);
        Soupcon soupcon = new Soupcon(ELieu.Cuisine, EPersonnage.Mademoiselle_Rose, EArme.Poignard);

        assertFalse(enigme.verifier(soupcon));
    }

    @Test
    public void testVerifierMauvaisLieu() {
        Enigme enigme = new Enigme(EPersonnage.Colonel_Moutarde, ELieu.Cuisine, EArme.Poignard);
        Soupcon soupcon = new Soupcon(ELieu.Bureau, EPersonnage.Colonel_Moutarde, EArme.Poignard);

        assertFalse(enigme.verifier(soupcon));
    }

    @Test
    public void testVerifierMauvaiseArme() {
        Enigme enigme = new Enigme(EPersonnage.Colonel_Moutarde, ELieu.Cuisine, EArme.Poignard);
        Soupcon soupcon = new Soupcon(ELieu.Cuisine, EPersonnage.Colonel_Moutarde, EArme.Corde);

        assertFalse(enigme.verifier(soupcon));
    }

    @Test
    public void testVerifierToutFaux() {
        Enigme enigme = new Enigme(EPersonnage.Colonel_Moutarde, ELieu.Cuisine, EArme.Poignard);
        Soupcon soupcon = new Soupcon(ELieu.Bureau, EPersonnage.Mademoiselle_Rose, EArme.Corde);

        assertFalse(enigme.verifier(soupcon));
    }

    @Test
    public void testGetters() {
        Enigme enigme = new Enigme(EPersonnage.Madame_Pervenche, ELieu.Salon, EArme.Chandelier);

        assertEquals(EPersonnage.Madame_Pervenche, enigme.getPersonnage());
        assertEquals(ELieu.Salon, enigme.getLieu());
        assertEquals(EArme.Chandelier, enigme.getArme());
    }
}
