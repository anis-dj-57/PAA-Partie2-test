package chambres.app;

import chambres.algo.SolveurCombine;
import chambres.gui.FenetrePrincipale;
import chambres.io.FormatException;
import chambres.io.LecteurGroupe;
import chambres.modele.Groupe;
import chambres.ui.Console;
import chambres.ui.MenuFichier;
import chambres.ui.MenuManuel;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.NoSuchElementException;
import javax.swing.SwingUtilities;

/** Point d'entrée du programme. */
public final class Main {
    /** Classe non instanciable. */
    private Main() {
    }

    /**
     * Sans argument : mode manuel. Avec un chemin de fichier : mode automatique.
     * Avec --gui (suivi éventuellement d'un chemin) : interface graphique.
     * @param args arguments de la ligne de commande
     */
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--gui") && args.length <= 2) {
            ouvrirFenetre(args.length == 2 ? new File(args[1]) : null);
            return;
        }
        if (args.length > 1) {
            System.out.println("Usage : java -jar projet.jar [fichier]\n"
                    + "Si le chemin contient des espaces, entourez-le de guillemets.");
            return;
        }
        Console console = new Console();
        try {
            if (args.length == 0) {
                new MenuManuel(console).lancer();
            } else {
                Groupe groupe = LecteurGroupe.lire(args[0]);
                System.out.println("Fichier chargé : " + groupe.getPersonnes().size()
                        + " personnes.");
                new MenuFichier(console, new SolveurCombine(), groupe, new File(args[0])).lancer();
            }
        } catch (FileNotFoundException e) {
            System.out.println("Fichier introuvable ou inaccessible : " + args[0]);
        } catch (IOException e) {
            System.out.println("Impossible de lire le fichier : " + e.getMessage());
        } catch (FormatException e) {
            System.out.println(e.getMessage());
        } catch (NoSuchElementException e) {
            System.out.println("\nSaisie interrompue, fin du programme.");
        }
    }

    /**
     * Ouvre l'interface graphique.
     * @param fichier fichier à charger au démarrage, ou null
     */
    private static void ouvrirFenetre(File fichier) {
        SwingUtilities.invokeLater(() -> {
            FenetrePrincipale fenetre = new FenetrePrincipale(new SolveurCombine());
            fenetre.setVisible(true);
            if (fichier != null) {
                fenetre.charger(fichier);
            }
        });
    }
}
