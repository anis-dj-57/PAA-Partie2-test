package chambres.io;

import chambres.modele.Affectation;
import chambres.modele.Chambre;
import chambres.modele.Groupe;
import chambres.modele.Personne;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

/** Écrit un groupe et son affectation dans un fichier. */
public final class SauvegardeSolution {
    /** Classe utilitaire, non instanciable. */
    private SauvegardeSolution() {
    }

    /**
     * Enregistre le groupe puis les affectations.
     * @param affectation solution à enregistrer
     * @param chemin fichier de destination, remplacé s'il existe
     * @throws IOException si l'écriture échoue
     */
    public static void sauvegarder(Affectation affectation, String chemin) throws IOException {
        Groupe groupe = affectation.getGroupe();
        try (PrintWriter sortie = new PrintWriter(
                new BufferedWriter(new FileWriter(chemin, StandardCharsets.UTF_8)))) {
            for (Personne p : groupe.getPersonnes()) {
                sortie.println("personne(" + p + ").");
            }
            for (Chambre c : groupe.getChambres()) {
                sortie.println("chambre(" + c + ").");
            }
            for (Personne p : groupe.getPersonnes()) {
                for (Personne q : p.getDetestees()) {
                    if (p.getIndice() < q.getIndice()) {
                        sortie.println("deteste(" + p + "," + q + ").");
                    }
                }
            }
            for (Personne p : groupe.getPersonnes()) {
                String liste = p.getPreferences().stream()
                        .map(Chambre::getNom).collect(Collectors.joining(","));
                sortie.println("preferences(" + p + "," + liste + ").");
            }
            for (Personne p : groupe.getPersonnes()) {
                sortie.println("affectation(" + p + "," + affectation.getChambre(p) + ").");
            }
            // PrintWriter ne lève pas d'exception : il faut vérifier explicitement.
            if (sortie.checkError()) {
                throw new IOException("écriture interrompue");
            }
        }
    }
}
