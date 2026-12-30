package chambres.algo;

import chambres.modele.Affectation;
import chambres.modele.Personne;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** L'algorithme approximatif (naïf) du sujet : échanges entre voisins. */
public final class SolveurApproche implements Solveur {
    /** Nombre d'essais d'échange (k). */
    private final int essais;
    /** Générateur aléatoire. */
    private final Random hasard = new Random();

    /** @param essais nombre d'échanges tentés, strictement positif */
    public SolveurApproche(int essais) {
        this.essais = essais;
    }

    @Override
    public Resultat resoudre(Affectation depart) {
        Affectation solution = depart.copie();
        List<Personne> personnes = depart.getGroupe().getPersonnes();
        int cout = solution.cout();
        for (int i = 0; i < essais && cout > 0; i++) {
            Personne p = personnes.get(hasard.nextInt(personnes.size()));
            if (p.getDetestees().isEmpty()) {
                continue;
            }
            List<Personne> voisins = new ArrayList<>(p.getDetestees());
            Personne q = voisins.get(hasard.nextInt(voisins.size()));
            solution.echanger(p, q);
            int nouveauCout = solution.cout();
            if (nouveauCout < cout) {
                cout = nouveauCout;
            } else {
                solution.echanger(p, q);
            }
        }
        return new Resultat(solution, cout == 0);
    }
}
