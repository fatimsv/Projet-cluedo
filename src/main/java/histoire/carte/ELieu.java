package histoire.carte;

public enum ELieu implements ICarte {
    Bureau,
    Bibliotheque,
    Salle_de_billard,
    Veranda,
    Salle_de_bal,
    Hall,
    Salon,
    Salle_a_manger,
    Cuisine;

    @Override
    public String getNom() {
        return this.name();
    }
}
