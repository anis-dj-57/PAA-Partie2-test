package chambres.algo;

import chambres.modele.Affectation;

/** Résultat d'une résolution automatique. */
public final class Resultat {
    /** Meilleure affectation trouvée. */
    private final Affectation affectation;
    /** Vrai s'il est prouvé qu'on ne peut pas faire mieux. */
    private final boolean optimal;

    /**
     * @param affectation meilleure affectation trouvée
     * @param optimal true si l'optimalité est prouvée
     */
    public Resultat(Affectation affectation, boolean optimal) {
        this.affectation = affectation;
        this.optimal = optimal;
    }

    /** @return la meilleure affectation trouvée */
    public Affectation getAffectation() {
        return affectation;
    }

    /** @return true si l'optimalité est prouvée */
    public boolean estOptimal() {
        return optimal;
    }
}
