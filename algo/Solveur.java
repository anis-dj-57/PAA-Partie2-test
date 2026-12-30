package chambres.algo;

import chambres.modele.Affectation;

/** Algorithme cherchant à réduire le nombre de jaloux. */
public interface Solveur {
    /**
     * Cherche une meilleure affectation sans modifier celle reçue.
     * @param depart affectation de départ
     * @return une affectation au moins aussi bonne que celle de départ
     */
    Resultat resoudre(Affectation depart);
}
