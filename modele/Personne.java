package chambres.modele;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Un membre du groupe, avec ses préférences et les personnes qu'il n'aime pas. */
public final class Personne {
    /** Nom de la personne. */
    private final String nom;
    /** Position de la personne dans le groupe (à partir de 0). */
    private final int indice;
    /** Personnes détestées (relation symétrique). */
    private final Set<Personne> detestees = new LinkedHashSet<>();
    /** Chambres de la préférée à la moins aimée. */
    private final List<Chambre> preferences = new ArrayList<>();
    /** Rang de chaque chambre : 0 pour la préférée. */
    private final Map<Chambre, Integer> rangs = new HashMap<>();

    /**
     * Crée une personne. Seul le groupe peut le faire.
     * @param nom nom de la personne
     * @param indice position dans le groupe
     */
    Personne(String nom, int indice) {
        this.nom = nom;
        this.indice = indice;
    }

    /** @return le nom de la personne */
    public String getNom() {
        return nom;
    }

    /** @return la position de la personne dans le groupe */
    public int getIndice() {
        return indice;
    }

    /** @return les personnes détestées (vue non modifiable) */
    public Set<Personne> getDetestees() {
        return Collections.unmodifiableSet(detestees);
    }

    /** @return les préférences (vue non modifiable), vide si non définies */
    public List<Chambre> getPreferences() {
        return Collections.unmodifiableList(preferences);
    }

    /**
     * Ajoute une personne détestée.
     * @param autre la personne détestée
     * @return false si la relation existait déjà
     */
    boolean ajouterDetestee(Personne autre) {
        return detestees.add(autre);
    }

    /**
     * Remplace les préférences.
     * @param chambres toutes les chambres, sans doublon
     */
    void remplacerPreferences(List<Chambre> chambres) {
        preferences.clear();
        rangs.clear();
        for (Chambre chambre : chambres) {
            rangs.put(chambre, preferences.size());
            preferences.add(chambre);
        }
    }

    /**
     * Compare deux chambres selon les préférences.
     * @param a première chambre
     * @param b seconde chambre
     * @return true si la personne préfère strictement a à b
     */
    public boolean prefere(Chambre a, Chambre b) {
        return rangs.get(a) < rangs.get(b);
    }

    /** @return le nom de la personne */
    @Override
    public String toString() {
        return nom;
    }
}
