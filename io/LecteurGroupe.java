package chambres.io;

import chambres.modele.Groupe;
import chambres.modele.Personne;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Lit et vérifie un fichier décrivant un groupe. */
public final class LecteurGroupe {
    /** Forme d'une ligne : motcle(arguments). */
    private static final Pattern LIGNE = Pattern.compile("(\\w+)\\s*\\(([^()]*)\\)\\s*\\.");
    /** Forme d'un nom : lettres et chiffres. */
    private static final Pattern NOM = Pattern.compile("[A-Za-z0-9]+");
    /** Mots-clés, dans l'ordre imposé par le format. */
    private static final List<String> MOTS_CLES =
            Arrays.asList("personne", "chambre", "deteste", "preferences");

    /** Groupe en construction. */
    private final Groupe groupe = new Groupe();
    /** Numéro de la ligne en cours. */
    private int numero;
    /** Section la plus avancée déjà rencontrée. */
    private int section;

    /** Utiliser {@link #lire(String)}. */
    private LecteurGroupe() {
    }

    /**
     * Lit un fichier. Les lignes vides sont ignorées.
     * @param chemin chemin relatif ou absolu
     * @return le groupe complet
     * @throws IOException si le fichier ne peut pas être lu
     * @throws FormatException si son contenu est incorrect
     */
    public static Groupe lire(String chemin) throws IOException, FormatException {
        LecteurGroupe lecteur = new LecteurGroupe();
        try (BufferedReader entree =
                new BufferedReader(new FileReader(chemin, StandardCharsets.UTF_8))) {
            String ligne = entree.readLine();
            while (ligne != null) {
                lecteur.numero++;
                // Le Bloc-notes de Windows peut ajouter une marque invisible au début.
                String texte = ligne.replace("\uFEFF", "").trim();
                if (!texte.isEmpty()) {
                    lecteur.traiter(texte);
                }
                ligne = entree.readLine();
            }
        }
        lecteur.verifierFin();
        return lecteur.groupe;
    }

    /**
     * Analyse une ligne non vide.
     * @param texte la ligne sans espaces autour
     * @throws FormatException si la ligne est incorrecte
     */
    private void traiter(String texte) throws FormatException {
        if (!texte.endsWith(".")) {
            throw erreur("il manque le point à la fin de la ligne.");
        }
        Matcher m = LIGNE.matcher(texte);
        if (!m.matches()) {
            throw erreur("ligne mal écrite, forme attendue : motcle(nom1,nom2).");
        }
        String motCle = m.group(1);
        int rang = MOTS_CLES.indexOf(motCle);
        if (rang < 0) {
            throw erreur("mot inconnu « " + motCle + " » (mots acceptés : personne, chambre, "
                    + "deteste, preferences).");
        }
        if (rang < section) {
            throw erreur("« " + motCle + " » arrive trop tard : l'ordre est personnes, chambres, "
                    + "deteste puis preferences.");
        }
        section = rang;
        List<String> noms = decouper(m.group(2));
        if (rang >= 2) {
            verifierEffectifs();
        }
        try {
            enregistrer(motCle, noms);
        } catch (IllegalArgumentException e) {
            throw erreur(e.getMessage());
        }
    }

    /**
     * Ajoute au groupe l'élément décrit par la ligne.
     * @param motCle un des mots-clés
     * @param noms arguments de la ligne
     * @throws FormatException si le nombre d'arguments ou un doublon pose problème
     */
    private void enregistrer(String motCle, List<String> noms) throws FormatException {
        switch (motCle) {
            case "personne":
                verifierNombre(motCle, noms, 1);
                groupe.ajouterPersonne(noms.get(0));
                break;
            case "chambre":
                verifierNombre(motCle, noms, 1);
                groupe.ajouterChambre(noms.get(0));
                break;
            case "deteste":
                verifierNombre(motCle, noms, 2);
                groupe.ajouterRelation(noms.get(0), noms.get(1));
                break;
            default:
                verifierNombre(motCle, noms, groupe.getPersonnes().size() + 1);
                Personne p = groupe.getPersonne(noms.get(0));
                if (!p.getPreferences().isEmpty()) {
                    throw erreur("les préférences de " + p + " sont définies deux fois.");
                }
                groupe.definirPreferences(p.getNom(), noms.subList(1, noms.size()));
        }
    }

    /**
     * @param contenu texte entre les parenthèses
     * @return les noms séparés par des virgules
     * @throws FormatException si un nom est vide ou invalide
     */
    private List<String> decouper(String contenu) throws FormatException {
        List<String> noms = new ArrayList<>();
        for (String morceau : contenu.split(",", -1)) {
            String nom = morceau.trim();
            if (!NOM.matcher(nom).matches()) {
                throw erreur("nom invalide « " + nom + " » (lettres sans accent et chiffres).");
            }
            noms.add(nom);
        }
        return noms;
    }

    /**
     * @param motCle mot-clé de la ligne
     * @param noms arguments trouvés
     * @param attendu nombre d'arguments attendu
     * @throws FormatException si le nombre diffère
     */
    private void verifierNombre(String motCle, List<String> noms, int attendu)
            throws FormatException {
        if (noms.size() != attendu) {
            throw erreur("« " + motCle + " » attend " + attendu + " nom(s), "
                    + noms.size() + " trouvé(s).");
        }
    }

    /** @throws FormatException s'il n'y a pas autant de chambres que de personnes */
    private void verifierEffectifs() throws FormatException {
        int personnes = groupe.getPersonnes().size();
        int chambres = groupe.getChambres().size();
        if (personnes == 0 || personnes != chambres) {
            throw erreur("il faut au moins une personne et autant de chambres que de personnes "
                    + "(" + personnes + " personne(s), " + chambres + " chambre(s)).");
        }
    }

    /** @throws FormatException si le fichier s'arrête avant d'être complet */
    private void verifierFin() throws FormatException {
        numero = Math.max(numero, 1);
        verifierEffectifs();
        List<Personne> manquants = groupe.personnesSansPreferences();
        if (!manquants.isEmpty()) {
            throw erreur("fin du fichier, mais il manque les préférences de : " + manquants + ".");
        }
    }

    /**
     * @param message explication
     * @return une erreur située à la ligne en cours
     */
    private FormatException erreur(String message) {
        return new FormatException(numero, message);
    }
}
