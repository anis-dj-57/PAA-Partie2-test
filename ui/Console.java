package chambres.ui;

import chambres.modele.Affectation;
import chambres.modele.Personne;
import java.util.InputMismatchException;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Saisies au clavier et affichages communs. */
public final class Console {
    /** Lecture du clavier. */
    private final Scanner clavier = new Scanner(System.in);

    /**
     * @param invite question affichée
     * @return la ligne saisie, sans espaces autour
     * @throws NoSuchElementException si l'entrée est fermée (Ctrl+D)
     */
    public String lireTexte(String invite) {
        System.out.print(invite);
        return clavier.nextLine().trim();
    }

    /**
     * Redemande tant que la saisie n'est pas un entier de l'intervalle.
     * @param invite question affichée
     * @param min plus petite valeur acceptée
     * @param max plus grande valeur acceptée
     * @return l'entier saisi
     */
    public int lireEntier(String invite, int min, int max) {
        while (true) {
            // Lu hors du try : une entrée fermée doit arrêter le programme.
            String saisie = lireTexte(invite);
            try (Scanner ligne = new Scanner(saisie)) {
                ligne.useLocale(Locale.ROOT);
                int valeur = ligne.nextInt();
                if (!ligne.hasNext() && valeur >= min && valeur <= max) {
                    return valeur;
                }
            } catch (InputMismatchException e) {
                System.out.println("Ce n'est pas un nombre entier.");
            } catch (NoSuchElementException e) {
                System.out.println("Aucune valeur saisie.");
            }
            System.out.println("Réponse incorrecte : tapez un entier entre "
                    + min + " et " + max + ".");
        }
    }

    /**
     * Affiche la chambre de chacun.
     * @param affectation affectation à afficher
     */
    public void afficher(Affectation affectation) {
        System.out.println();
        for (Personne p : affectation.getGroupe().getPersonnes()) {
            System.out.println(p + ":" + affectation.getChambre(p));
        }
    }
}
