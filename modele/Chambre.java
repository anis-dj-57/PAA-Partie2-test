package chambres.modele;

/** Une chambre à attribuer. */
public final class Chambre {
    /** Nom de la chambre. */
    private final String nom;

    /**
     * Crée une chambre.
     * @param nom nom de la chambre
     */
    public Chambre(String nom) {
        this.nom = nom;
    }

    /** @return le nom de la chambre */
    public String getNom() {
        return nom;
    }

    /** @return le nom de la chambre */
    @Override
    public String toString() {
        return nom;
    }
}
