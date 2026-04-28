package histoire.carte;

public enum EArme implements ICarte {
    Poignard,
    Revolver,
    Chandelier,
    Corde,
    Cle_anglaise,
    Matraque;

    @Override
    public String getNom() {
        return this.name();
    }
}