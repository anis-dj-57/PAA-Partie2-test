package chambres.algo;

import chambres.modele.Affectation;
import chambres.modele.Personne;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Recuit simulé : on échange les chambres de deux personnes quelconques, et on
 * accepte parfois une solution moins bonne pour sortir des minima locaux.
 */
public final class SolveurRecuit implements Solveur {
    /** Température au début de chaque cycle. */
    private static final double TEMPERATURE_INITIALE = 2.0;
    /** Température en dessous de laquelle on recommence un cycle. */
    private static final double TEMPERATURE_FINALE = 0.05;
    /** Facteur de refroidissement. */
    private static final double REFROIDISSEMENT = 0.9995;

    /** Durée maximale en millisecondes. */
    private final long dureeMax;
    /** Générateur aléatoire. */
    private final Random hasard = new Random();

    /** @param dureeMax durée maximale en millisecondes */
    public SolveurRecuit(long dureeMax) {
        this.dureeMax = dureeMax;
    }

    @Override
    public Resultat resoudre(Affectation depart) {
        List<Personne> personnes = depart.getGroupe().getPersonnes();
        Affectation courante = depart.copie();
        Affectation meilleure = depart.copie();
        int cout = courante.cout();
        int meilleurCout = cout;
        double temperature = TEMPERATURE_INITIALE;
        long fin = System.currentTimeMillis() + dureeMax;

        while (meilleurCout > 0 && personnes.size() > 1 && System.currentTimeMillis() < fin) {
            Personne p = personnes.get(hasard.nextInt(personnes.size()));
            Personne q = personnes.get(hasard.nextInt(personnes.size()));
            // Seuls p, q et leurs ennemis peuvent changer d'état.
            Set<Personne> concernes = new HashSet<>(p.getDetestees());
            concernes.addAll(q.getDetestees());
            concernes.add(p);
            concernes.add(q);
            int avant = compterJaloux(courante, concernes);
            courante.echanger(p, q);
            int delta = compterJaloux(courante, concernes) - avant;
            if (delta <= 0 || hasard.nextDouble() < Math.exp(-delta / temperature)) {
                cout += delta;
                if (cout < meilleurCout) {
                    meilleurCout = cout;
                    meilleure = courante.copie();
                }
            } else {
                courante.echanger(p, q);
            }
            temperature *= REFROIDISSEMENT;
            if (temperature < TEMPERATURE_FINALE) {
                temperature = TEMPERATURE_INITIALE;
            }
        }
        return new Resultat(meilleure, meilleurCout == 0);
    }

    /**
     * @param affectation affectation examinée
     * @param personnes personnes à tester
     * @return le nombre de jaloux parmi ces personnes
     */
    private static int compterJaloux(Affectation affectation, Set<Personne> personnes) {
        int total = 0;
        for (Personne p : personnes) {
            if (affectation.estJaloux(p)) {
                total++;
            }
        }
        return total;
    }
}
