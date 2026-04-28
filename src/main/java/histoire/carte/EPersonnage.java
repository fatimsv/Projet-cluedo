package histoire.carte;

public enum EPersonnage implements ICarte {
    Mademoiselle_Rose,
    Colonel_Moutarde,
    Madame_Leblanc,
    Reverend_Olive,
    Madame_Pervenche,
    Professeur_Violet;

    @Override
    public String getNom() {
        return this.name();
    }
}
