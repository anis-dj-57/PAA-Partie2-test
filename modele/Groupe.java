package chambres.modele;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Le groupe : les personnes, les chambres, les relations et les préférences. */
public final class Groupe {
    /** Personnes indexées par leur nom, dans l'ordre d'ajout. */
    private final Map<String, Personne> personnes = new LinkedHashMap<>();
    /** Chambres indexées par leur nom, dans l'ordre d'ajout. */
    private final Map<String, Chambre> chambres = new LinkedHashMap<>();

    /**
     * Ajoute une personne.
     * @param nom son nom
     * @throws IllegalArgumentException si le nom est déjà pris
     */
    public void ajouterPersonne(String nom) {
        if (personnes.containsKey(nom)) {
            throw new IllegalArgumentException("la personne « " + nom + " » est définie deux fois.");
        }
        personnes.put(nom, new Personne(nom, personnes.size()));
    }

    /**
     * Ajoute une chambre.
     * @param nom son nom
     * @throws IllegalArgumentException si le nom est déjà pris
     */
    public void ajouterChambre(String nom) {
        if (chambres.containsKey(nom)) {
            throw new IllegalArgumentException("la chambre « " + nom + " » est définie deux fois.");
        }
        chambres.put(nom, new Chambre(nom));
    }

    /**
     * Ajoute la relation symétrique « se détestent ».
     * @param nom1 première personne
     * @param nom2 seconde personne
     * @throws IllegalArgumentException si une personne est inconnue, répétée,
     *         ou si la relation existe déjà
     */
    public void ajouterRelation(String nom1, String nom2) {
        Personne p = getPersonne(nom1);
        Personne q = getPersonne(nom2);
        if (p == q) {
            throw new IllegalArgumentException("une personne ne peut pas se détester elle-même.");
        }
        if (!p.ajouterDetestee(q)) {
            throw new IllegalArgumentException("la relation entre " + nom1 + " et " + nom2
                    + " est déjà définie.");
        }
        q.ajouterDetestee(p);
    }

    /**
     * Définit les préférences d'une personne (remplace les anciennes).
     * @param nom la personne
     * @param nomsChambres toutes les chambres, de la préférée à la moins aimée
     * @throws IllegalArgumentException si la liste est incomplète, contient un
     *         doublon ou un nom inconnu
     */
    public void definirPreferences(String nom, List<String> nomsChambres) {
        Personne personne = getPersonne(nom);
        if (nomsChambres.size() != chambres.size()) {
            throw new IllegalArgumentException("il faut classer exactement " + chambres.size()
                    + " chambres pour " + nom + " (" + nomsChambres.size() + " donnée(s)).");
        }
        if (new HashSet<>(nomsChambres).size() != nomsChambres.size()) {
            throw new IllegalArgumentException("une chambre est citée deux fois pour " + nom + ".");
        }
        List<Chambre> liste = new ArrayList<>();
        for (String nomChambre : nomsChambres) {
            Chambre chambre = chambres.get(nomChambre);
            if (chambre == null) {
                throw new IllegalArgumentException("la chambre « " + nomChambre + " » n'existe pas.");
            }
            liste.add(chambre);
        }
        personne.remplacerPreferences(liste);
    }

    /**
     * Recherche une personne.
     * @param nom son nom
     * @return la personne
     * @throws IllegalArgumentException si elle n'existe pas
     */
    public Personne getPersonne(String nom) {
        Personne personne = personnes.get(nom);
        if (personne == null) {
            throw new IllegalArgumentException("la personne « " + nom + " » n'existe pas.");
        }
        return personne;
    }

    /** @return les personnes, dans l'ordre d'ajout */
    public List<Personne> getPersonnes() {
        return Collections.unmodifiableList(new ArrayList<>(personnes.values()));
    }

    /** @return les chambres, dans l'ordre d'ajout */
    public List<Chambre> getChambres() {
        return Collections.unmodifiableList(new ArrayList<>(chambres.values()));
    }

    /** @return les personnes qui n'ont pas encore de préférences */
    public List<Personne> personnesSansPreferences() {
        List<Personne> resultat = new ArrayList<>();
        for (Personne p : personnes.values()) {
            if (p.getPreferences().isEmpty()) {
                resultat.add(p);
            }
        }
        return resultat;
    }
}
