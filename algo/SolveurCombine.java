package chambres.algo;

import chambres.modele.Affectation;

/**
 * Enchaîne l'algorithme du sujet, le recuit simulé puis la recherche exacte.
 * Chaque étape part de la meilleure solution de la précédente.
 */
public final class SolveurCombine implements Solveur {
    /** Étapes, dans l'ordre d'exécution. */
    private final Solveur[] etapes = {
        new SolveurApproche(1000), new SolveurRecuit(2000), new SolveurExact(3000)
    };

    @Override
    public Resultat resoudre(Affectation depart) {
        Resultat resultat = new Resultat(depart.copie(), false);
        for (Solveur etape : etapes) {
            resultat = etape.resoudre(resultat.getAffectation());
            if (resultat.estOptimal()) {
                break;
            }
        }
        return resultat;
    }
}
