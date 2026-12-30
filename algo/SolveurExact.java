package chambres.algo;

import chambres.modele.Affectation;
import chambres.modele.Chambre;
import chambres.modele.Personne;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Séparation et évaluation (branch and bound). Un début d'affectation est
 * abandonné dès qu'il a déjà autant de jaloux que la meilleure solution connue.
 * La recherche est limitée dans le temps.
 */
public final class SolveurExact implements Solveur {
    /** Au-delà de cette taille, la recherche exacte n'est pas tentée. */
    private static final int TAILLE_MAX = 500;
    /** Durée maximale en millisecondes. */
    private final long dureeMax;

    /** @param dureeMax durée maximale en millisecondes */
    public SolveurExact(long dureeMax) {
        this.dureeMax = dureeMax;
    }

    @Override
    public Resultat resoudre(Affectation depart) {
        if (depart.cout() == 0) {
            return new Resultat(depart.copie(), true);
        }
        if (depart.getGroupe().getPersonnes().size() > TAILLE_MAX) {
            return new Resultat(depart.copie(), false);
        }
        Recherche recherche = new Recherche(depart);
        recherche.explorer(0, 0);
        return new Resultat(recherche.meilleure,
                !recherche.interrompue || recherche.meilleurCout == 0);
    }

    /** État d'une exploration en cours. */
    private final class Recherche {
        /** Personnes, les plus conflictuelles d'abord. */
        private final List<Personne> ordre;
        /** Toutes les chambres. */
        private final List<Chambre> chambres;
        /** Chambre provisoire par personne, null si aucune. */
        private final Chambre[] choix;
        /** Chambres déjà prises. */
        private final java.util.Set<Chambre> prises = new java.util.HashSet<>();
        /** Personnes déjà jalouses. */
        private final boolean[] jaloux;
        /** Heure limite. */
        private final long fin = System.currentTimeMillis() + dureeMax;
        /** Meilleure affectation complète connue. */
        private Affectation meilleure;
        /** Coût de cette affectation. */
        private int meilleurCout;
        /** Vrai si le temps a manqué. */
        private boolean interrompue;

        /** @param depart solution initiale servant de borne */
        private Recherche(Affectation depart) {
            ordre = new ArrayList<>(depart.getGroupe().getPersonnes());
            ordre.sort(Comparator.comparingInt((Personne p) -> p.getDetestees().size()).reversed());
            chambres = depart.getGroupe().getChambres();
            choix = new Chambre[ordre.size()];
            jaloux = new boolean[ordre.size()];
            meilleure = depart.copie();
            meilleurCout = depart.cout();
        }

        /**
         * Place les personnes restantes.
         * @param rang position dans l'ordre de la personne à placer
         * @param cout nombre de jaloux parmi les personnes placées
         */
        private void explorer(int rang, int cout) {
            if (System.currentTimeMillis() > fin) {
                interrompue = true;
                return;
            }
            if (rang == ordre.size()) {
                enregistrer(cout);
                return;
            }
            Personne p = ordre.get(rang);
            for (Chambre chambre : p.getPreferences()) {
                if (interrompue || meilleurCout == 0 || !prises.add(chambre)) {
                    continue;
                }
                choix[p.getIndice()] = chambre;
                List<Personne> nouveaux = nouveauxJaloux(p, chambre);
                int nouveauCout = cout + nouveaux.size();
                if (nouveauCout < meilleurCout) {
                    nouveaux.forEach(x -> jaloux[x.getIndice()] = true);
                    explorer(rang + 1, nouveauCout);
                    nouveaux.forEach(x -> jaloux[x.getIndice()] = false);
                }
                choix[p.getIndice()] = null;
                prises.remove(chambre);
            }
        }

        /**
         * @param p personne qui vient d'être placée
         * @param chambre sa chambre
         * @return les personnes qui deviennent jalouses
         */
        private List<Personne> nouveauxJaloux(Personne p, Chambre chambre) {
            List<Personne> resultat = new ArrayList<>();
            boolean pJaloux = false;
            for (Personne q : p.getDetestees()) {
                Chambre autre = choix[q.getIndice()];
                if (autre == null) {
                    continue;
                }
                pJaloux |= p.prefere(autre, chambre);
                if (!jaloux[q.getIndice()] && q.prefere(chambre, autre)) {
                    resultat.add(q);
                }
            }
            if (pJaloux) {
                resultat.add(p);
            }
            return resultat;
        }

        /**
         * Mémorise une affectation complète meilleure que la précédente, en y
         * arrivant par échanges à partir de l'ancienne.
         * @param cout son coût
         */
        private void enregistrer(int cout) {
            List<Personne> personnes = meilleure.getGroupe().getPersonnes();
            for (Personne p : personnes) {
                for (Personne q : personnes) {
                    if (meilleure.getChambre(q) == choix[p.getIndice()]) {
                        meilleure.echanger(p, q);
                        break;
                    }
                }
            }
            meilleurCout = cout;
        }
    }
}
