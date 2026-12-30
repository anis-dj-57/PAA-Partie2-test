package chambres.gui;

import chambres.algo.Resultat;
import chambres.algo.Solveur;
import chambres.io.FormatException;
import chambres.io.LecteurGroupe;
import chambres.io.SauvegardeSolution;
import chambres.modele.Affectation;
import chambres.modele.Personne;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Interface graphique : chargement, résolution, échanges et sauvegarde. */
public final class FenetrePrincipale extends JFrame {
    /** Identifiant de sérialisation. */
    private static final long serialVersionUID = 1L;

    /** Algorithme de résolution. */
    private final transient Solveur solveur;
    /** Tableau des affectations, non modifiable au clavier. */
    private final DefaultTableModel modele = new DefaultTableModel(
            new String[] {"Personne", "Chambre", "Jaloux ?", "Déteste", "Préférences"}, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }
    };
    /** Vue du tableau. */
    private final JTable table = new JTable(modele);
    /** Message indiquant le coût. */
    private final JLabel etat = new JLabel("Chargez un fichier pour commencer.");
    /** Bouton de chargement. */
    private final JButton charger = new JButton("Charger un fichier");
    /** Bouton de résolution. */
    private final JButton resoudre = new JButton("Résolution automatique");
    /** Bouton d'échange. */
    private final JButton echanger = new JButton("Échanger les 2 lignes");
    /** Bouton de sauvegarde. */
    private final JButton sauvegarder = new JButton("Sauvegarder");
    /** Affectation actuelle, null avant le premier chargement. */
    private transient Affectation affectation;
    /** Fichier chargé. */
    private File source;

    /** @param solveur algorithme de résolution */
    public FenetrePrincipale(Solveur solveur) {
        super("Organisation des chambres");
        this.solveur = solveur;

        JPanel boutons = new JPanel();
        for (JButton bouton : new JButton[] {charger, resoudre, echanger, sauvegarder}) {
            boutons.add(bouton);
        }
        charger.addActionListener(e -> choisirFichier());
        resoudre.addActionListener(e -> lancerResolution());
        echanger.addActionListener(e -> echangerSelection());
        sauvegarder.addActionListener(e -> enregistrer());
        activer(true);

        table.setRowHeight(24);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object valeur,
                    boolean choisi, boolean focus, int ligne, int colonne) {
                Component c = super.getTableCellRendererComponent(
                        t, valeur, choisi, focus, ligne, colonne);
                if (!choisi) {
                    boolean jaloux = "Oui".equals(t.getValueAt(ligne, 2));
                    c.setBackground(jaloux ? new Color(255, 205, 205) : Color.WHITE);
                    c.setForeground(Color.BLACK);
                }
                return c;
            }
        });

        etat.setFont(etat.getFont().deriveFont(Font.BOLD, 14f));
        etat.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        add(boutons, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(etat, BorderLayout.SOUTH);
        setSize(850, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    /**
     * Charge un groupe ; en cas d'erreur, l'ancien est conservé.
     * @param fichier fichier à lire
     */
    public void charger(File fichier) {
        try {
            affectation = Affectation.naive(LecteurGroupe.lire(fichier.getPath()));
            source = fichier;
            actualiser("");
            activer(true);
        } catch (FileNotFoundException e) {
            erreur("Fichier introuvable ou inaccessible : " + fichier);
        } catch (IOException e) {
            erreur("Impossible de lire le fichier : " + e.getMessage());
        } catch (FormatException e) {
            erreur(e.getMessage());
        }
    }

    /** Ouvre le sélecteur de fichiers. */
    private void choisirFichier() {
        JFileChooser choix = new JFileChooser(".");
        if (choix.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            charger(choix.getSelectedFile());
        }
    }

    /** Résout en arrière-plan pour ne pas figer la fenêtre. */
    private void lancerResolution() {
        activer(false);
        etat.setText("Recherche en cours...");
        Affectation depart = affectation.copie();
        new SwingWorker<Resultat, Void>() {
            @Override
            protected Resultat doInBackground() {
                return solveur.resoudre(depart);
            }

            @Override
            protected void done() {
                try {
                    Resultat resultat = get();
                    affectation = resultat.getAffectation();
                    actualiser(resultat.estOptimal() ? " (le meilleur possible)" : "");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    erreur("La résolution a échoué : " + e.getCause());
                }
                activer(true);
            }
        }.execute();
    }

    /** Échange les chambres des deux personnes sélectionnées. */
    private void echangerSelection() {
        int[] lignes = table.getSelectedRows();
        if (lignes.length != 2) {
            erreur("Sélectionnez exactement deux lignes (Ctrl + clic).");
            return;
        }
        affectation.echanger(affectation.getGroupe().getPersonnes().get(lignes[0]),
                affectation.getGroupe().getPersonnes().get(lignes[1]));
        actualiser("");
    }

    /** Demande un fichier et y enregistre la solution. */
    private void enregistrer() {
        JFileChooser choix = new JFileChooser(".");
        if (choix.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File cible = choix.getSelectedFile();
        try {
            if (cible.exists()) {
                if (cible.getCanonicalFile().equals(source.getCanonicalFile())) {
                    erreur("Ce fichier décrit le groupe, choisissez-en un autre.");
                    return;
                }
                if (JOptionPane.showConfirmDialog(this, "Remplacer le fichier existant ?",
                        "Confirmation", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                    return;
                }
            }
            SauvegardeSolution.sauvegarder(affectation, cible.getPath());
            etat.setText("Solution enregistrée dans " + cible.getName());
        } catch (IOException e) {
            erreur("Impossible d'écrire ce fichier : " + e.getMessage());
        }
    }

    /** @param precision texte ajouté après le coût */
    private void actualiser(String precision) {
        modele.setRowCount(0);
        for (Personne p : affectation.getGroupe().getPersonnes()) {
            modele.addRow(new Object[] {p.getNom(), affectation.getChambre(p).getNom(),
                    affectation.estJaloux(p) ? "Oui" : "Non",
                    p.getDetestees().toString(), p.getPreferences().toString()});
        }
        etat.setText("Personnes jalouses : " + affectation.cout() + precision);
    }

    /** @param libre false pendant un calcul */
    private void activer(boolean libre) {
        charger.setEnabled(libre);
        boolean pret = libre && affectation != null;
        resoudre.setEnabled(pret);
        echanger.setEnabled(pret);
        sauvegarder.setEnabled(pret);
    }

    /** @param message erreur à montrer à l'utilisateur */
    private void erreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
