package chambres.io;

/** Erreur dans le contenu du fichier décrivant le groupe. */
public class FormatException extends Exception {
    /** Identifiant de sérialisation. */
    private static final long serialVersionUID = 1L;

    /**
     * @param ligne numéro de la ligne en cause (à partir de 1)
     * @param message explication destinée à l'utilisateur
     */
    public FormatException(int ligne, String message) {
        super("Erreur à la ligne " + ligne + " : " + message);
    }
}
