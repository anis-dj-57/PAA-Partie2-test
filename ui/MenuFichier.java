package chambres.ui;

import chambres.algo.Resultat;
import chambres.algo.Solveur;
import chambres.io.SauvegardeSolution;
import chambres.modele.Affectation;
import chambres.modele.Groupe;
import java.io.File;
import java.io.IOException;

/** Menu à quatre options pour un groupe lu dans un fichier. */
public final class MenuFichier {
    /** Accès au clavier. */
    private final Console console;
    /** Algorithme de résolution automatique. */
    private final Solveur solveur;
    /** Fichier décrivant le groupe, qu'il ne faut pas écraser. */
    private final File source;
    /** Affectation actuelle. */
    private Affectation affectation;

    /**
     * @param console accès au clavier
     * @param solveur algorithme de résolution
     * @param groupe groupe lu
     * @param source fichier d'origine
     */
    public MenuFichier(Console console, Solveur solveur, Groupe groupe, File source) {
        this.console = console;
        this.solveur = solveur;
        this.source = source;
        this.affectation = Affectation.naive(groupe);
    }

    /** Affiche le menu jusqu'à ce que l'utilisateur choisisse de finir. */
    public void lancer() {
        while (true) {
            System.out.println("\n1) afficher l'affectation actuelle\n2) résolution automatique\n"
                    + "3) sauvegarder la solution actuelle\n4) fin");
            switch (console.lireEntier("Votre choix : ", 1, 4)) {
                case 1:
                    console.afficher(affectation);
                    System.out.println("Coût (personnes jalouses) : " + affectation.cout());
                    break;
                case 2:
                    resoudre();
                    break;
                case 3:
                    sauvegarder();
                    break;
                default:
                    System.out.println("Au revoir !");
                    return;
            }
        }
    }

    /** Lance la résolution automatique et affiche le coût obtenu. */
    private void resoudre() {
        System.out.println("Recherche en cours (quelques secondes au plus)...");
        Resultat resultat = solveur.resoudre(affectation);
        affectation = resultat.getAffectation();
        console.afficher(affectation);
        System.out.println("Coût de la solution : " + affectation.cout()
                + (resultat.estOptimal() ? " (le meilleur possible)" : ""));
    }

    /** Demande un nom de fichier et y écrit la solution. */
    private void sauvegarder() {
        String nom = console.lireTexte("Nom du fichier de sauvegarde : ");
        if (nom.isEmpty()) {
            System.out.println("Sauvegarde annulée : aucun nom saisi.");
            return;
        }
        File cible = new File(nom);
        try {
            if (cible.exists()) {
                if (cible.getCanonicalFile().equals(source.getCanonicalFile())) {
                    System.out.println("Refusé : ce fichier est celui qui décrit le groupe.");
                    return;
                }
                if (!console.lireTexte("Le fichier existe. Le remplacer ? (o/n) : ")
                        .equalsIgnoreCase("o")) {
                    System.out.println("Sauvegarde annulée.");
                    return;
                }
            }
            SauvegardeSolution.sauvegarder(affectation, nom);
            System.out.println("Solution enregistrée dans " + nom + ".");
        } catch (IOException e) {
            System.out.println("Impossible d'écrire ce fichier : " + e.getMessage());
        }
    }
}
