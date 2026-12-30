package chambres.modele;

import java.util.List;

/** Attribution d'une chambre différente à chaque personne du groupe. */
public final class Affectation {
    /** Groupe concerné. */
    private final Groupe groupe;
    /** Chambre de chaque personne, indexée par l'indice de la personne. */
    private final Chambre[] attributions;

    /**
     * Construit une affectation à partir d'un tableau déjà valide.
     * @param groupe le groupe
     * @param attributions chambre de chaque personne
     */
    private Affectation(Groupe groupe, Chambre[] attributions) {
        this.groupe = groupe;
        this.attributions = attributions;
    }

    /**
     * Affectation naïve : chacun, dans l'ordre du groupe, reçoit la meilleure
     * chambre encore libre.
     * @param groupe un groupe dont toutes les préférences sont définies
     * @return l'affectation obtenue
     */
    public static Affectation naive(Groupe groupe) {
        List<Personne> personnes = groupe.getPersonnes();
        Chambre[] resultat = new Chambre[personnes.size()];
        java.util.Set<Chambre> prises = new java.util.HashSet<>();
        for (Personne p : personnes) {
            for (Chambre c : p.getPreferences()) {
                if (prises.add(c)) {
                    resultat[p.getIndice()] = c;
                    break;
                }
            }
        }
        return new Affectation(groupe, resultat);
    }

    /** @return une copie indépendante de cette affectation */
    public Affectation copie() {
        return new Affectation(groupe, attributions.clone());
    }

    /** @return le groupe concerné */
    public Groupe getGroupe() {
        return groupe;
    }

    /**
     * @param personne une personne du groupe
     * @return sa chambre
     */
    public Chambre getChambre(Personne personne) {
        return attributions[personne.getIndice()];
    }

    /**
     * Échange les chambres de deux personnes.
     * @param p première personne
     * @param q seconde personne
     */
    public void echanger(Personne p, Personne q) {
        Chambre temporaire = attributions[p.getIndice()];
        attributions[p.getIndice()] = attributions[q.getIndice()];
        attributions[q.getIndice()] = temporaire;
    }

    /**
     * @param personne une personne du groupe
     * @return true si une personne détestée a une chambre qu'elle préfère à la sienne
     */
    public boolean estJaloux(Personne personne) {
        for (Personne autre : personne.getDetestees()) {
            if (personne.prefere(getChambre(autre), getChambre(personne))) {
                return true;
            }
        }
        return false;
    }

    /** @return le nombre de personnes jalouses */
    public int cout() {
        int total = 0;
        for (Personne p : groupe.getPersonnes()) {
            if (estJaloux(p)) {
                total++;
            }
        }
        return total;
    }
}
