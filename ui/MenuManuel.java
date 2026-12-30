package chambres.ui;

import chambres.modele.Affectation;
import chambres.modele.Groupe;
import chambres.modele.Personne;
import java.util.Arrays;
import java.util.List;

/** Mode sans argument (partie 1) : construction et recherche manuelles. */
public final class MenuManuel {
    /** Nombre maximal de personnes nommées par une lettre. */
    private static final int TAILLE_MAX = 26;
    /** Accès au clavier. */
    private final Console console;
    /** Groupe construit par l'utilisateur. */
    private final Groupe groupe = new Groupe();

    /** @param console accès au clavier */
    public MenuManuel(Console console) {
        this.console = console;
    }

    /** Déroule la construction puis la recherche. */
    public void lancer() {
        int n = console.lireEntier("Nombre de personnes (1 à 26) : ", 1, TAILLE_MAX);
        for (int i = 0; i < n; i++) {
            groupe.ajouterPersonne(String.valueOf((char) ('A' + i)));
            groupe.ajouterChambre(String.valueOf(i + 1));
        }
        construire();
        rechercher();
    }

    /** Menu de construction, jusqu'à ce que toutes les préférences soient là. */
    private void construire() {
        while (true) {
            System.out.println("\n1) ajouter une relation entre deux personnes\n"
                    + "2) ajouter les préférences d'une personne\n3) fin");
            int choix = console.lireEntier("Votre choix : ", 1, 3);
            if (choix == 3) {
                List<Personne> manquants = groupe.personnesSansPreferences();
                if (manquants.isEmpty()) {
                    return;
                }
                System.out.println("Préférences absentes pour : " + manquants);
                continue;
            }
            try {
                if (choix == 1) {
                    String[] noms = lireDeuxNoms();
                    groupe.ajouterRelation(noms[0], noms[1]);
                } else {
                    List<String> mots = Arrays.asList(console
                            .lireTexte("Personne puis chambres (ex. A 1 2 3) : ")
                            .split("\\s+"));
                    groupe.definirPreferences(mots.get(0).toUpperCase(),
                            mots.subList(1, mots.size()));
                }
                System.out.println("Enregistré.");
            } catch (IllegalArgumentException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
    }

    /** Affectation naïve puis échanges manuels. */
    private void rechercher() {
        Affectation affectation = Affectation.naive(groupe);
        console.afficher(affectation);
        while (true) {
            System.out.println("\n1) échanger les chambres de deux personnes\n"
                    + "2) afficher le nombre de personnes jalouses\n3) fin");
            int choix = console.lireEntier("Votre choix : ", 1, 3);
            if (choix == 3) {
                return;
            }
            if (choix == 1) {
                try {
                    String[] noms = lireDeuxNoms();
                    affectation.echanger(groupe.getPersonne(noms[0]), groupe.getPersonne(noms[1]));
                } catch (IllegalArgumentException e) {
                    System.out.println("Erreur : " + e.getMessage());
                }
            } else {
                System.out.println("Personnes jalouses : " + affectation.cout());
            }
            console.afficher(affectation);
        }
    }

    /**
     * @return deux noms en majuscules
     * @throws IllegalArgumentException s'il n'y en a pas exactement deux
     */
    private String[] lireDeuxNoms() {
        String[] noms = console.lireTexte("Deux personnes (ex. A B) : ")
                .toUpperCase().split("\\s+");
        if (noms.length != 2) {
            throw new IllegalArgumentException("il faut saisir exactement deux noms.");
        }
        return noms;
    }
}
