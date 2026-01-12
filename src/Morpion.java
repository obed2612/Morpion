import java.awt.Color;
import java.awt.Font;
import java.awt.Desktop;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.File;
import java.util.Random;

public class Morpion extends JFrame implements ActionListener {

    private JButton[][] grille = new JButton[3][3];
    private JButton btRejouer = new JButton("Rejouer");
    private JButton btQuitter = new JButton("Quitter");
    private JButton btSauvegarder = new JButton("Sauvegarder");

    private JTextField txtJoueurX = new JTextField("Joueur 1");
    private JTextField txtJoueurO = new JTextField("Joueur 2");

    private JLabel lbJoueurX = new JLabel("Joueur X :");
    private JLabel lbJoueurO = new JLabel("Joueur O :");

    private JTextArea txtHistorique = new JTextArea();
    private JScrollPane scroll;

    private JRadioButton rbDeuxJoueurs;
    private JRadioButton rbIA;
    private ButtonGroup groupeMode;

    private boolean tourX = true;
    private int coups = 0;
    private boolean modeIA = false;
    private boolean partieEnCours = false;

    private Random random = new Random();

    public Morpion() {

        // ===== FENÊTRE =====
        setTitle("Jeu de Morpion 2026");
        setBounds(200, 100, 720, 480);
        setResizable(false);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(227, 181, 172));
        setLayout(null);

        Font police = new Font("Arial", Font.BOLD, 14);

        // ===== MODES =====
        rbDeuxJoueurs = new JRadioButton("Deux joueurs");
        rbIA = new JRadioButton("Avec IA");

        rbDeuxJoueurs.setBounds(420, 20, 150, 25);
        rbIA.setBounds(420, 45, 150, 25);

        rbDeuxJoueurs.setBackground(new Color(227, 181, 172));
        rbIA.setBackground(new Color(227, 181, 172));

        rbDeuxJoueurs.setFont(police);
        rbIA.setFont(police);
        rbDeuxJoueurs.setSelected(true);

        groupeMode = new ButtonGroup();
        groupeMode.add(rbDeuxJoueurs);
        groupeMode.add(rbIA);

        add(rbDeuxJoueurs);
        add(rbIA);

        // ===== SAISIE DES JOUEURS =====
        lbJoueurX.setBounds(30, 20, 100, 25);
        txtJoueurX.setBounds(120, 20, 160, 25);

        lbJoueurO.setBounds(30, 50, 100, 25);
        txtJoueurO.setBounds(120, 50, 160, 25);

        add(lbJoueurX);
        add(txtJoueurX);
        add(lbJoueurO);
        add(txtJoueurO);

        // Gestion des modes
        rbDeuxJoueurs.addActionListener(e -> {
            if (!partieEnCours) {
                modeIA = false;
                txtJoueurO.setEnabled(true);
                txtJoueurO.setText("Joueur 2");
            }
        });

        rbIA.addActionListener(e -> {
            if (!partieEnCours) {
                modeIA = true;
                txtJoueurO.setText("Ordinateur");
                txtJoueurO.setEnabled(false);
            }
        });

        // ===== GRILLE =====
        int x = 30;
        int y = 100;

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                grille[i][j] = new JButton("");
                grille[i][j].setBounds(x + j * 80, y + i * 80, 70, 70);
                grille[i][j].setFont(new Font("Arial", Font.BOLD, 30));
                grille[i][j].addActionListener(this);
                add(grille[i][j]);
            }
        }

        // ===== HISTORIQUE =====
        txtHistorique.setEditable(false);
        scroll = new JScrollPane(txtHistorique);
        scroll.setBounds(300, 100, 380, 230);
        add(scroll);
        txtHistorique.setText("Historique des coups :\n");

        // ===== BOUTONS =====
        btSauvegarder.setBounds(30, 360, 130, 30);
        btRejouer.setBounds(180, 360, 130, 30);
        btQuitter.setBounds(330, 360, 130, 30);

        btSauvegarder.addActionListener(this);
        btRejouer.addActionListener(this);
        btQuitter.addActionListener(this);

        add(btSauvegarder);
        add(btRejouer);
        add(btQuitter);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == btQuitter) {
            dispose();
            return;
        }

        if (e.getSource() == btRejouer) {
            rejouer();
            return;
        }

        if (e.getSource() == btSauvegarder) {
            sauvegarderHistorique();
            return;
        }

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (e.getSource() == grille[i][j] && grille[i][j].getText().equals("")) {
                    jouerCoup(i, j);
                    if (modeIA && !tourX && coups < 9) {
                        jouerIA();
                    }
                }
            }
        }
    }

    private void jouerCoup(int i, int j) {

        if (!partieEnCours) {
            partieEnCours = true;
            txtJoueurX.setEnabled(false);
            txtJoueurO.setEnabled(false);
            rbDeuxJoueurs.setEnabled(false);
            rbIA.setEnabled(false);
        }

        String symbole = tourX ? "X" : "O";
        String joueur = tourX ? txtJoueurX.getText() : txtJoueurO.getText();

        grille[i][j].setText(symbole);
        coups++;

        txtHistorique.append(joueur + " (" + symbole + ") → (" + (i + 1) + "," + (j + 1) + ")\n");

        if (verifierVictoire()) {
            JOptionPane.showMessageDialog(this, "Victoire de " + joueur);
            return;
        }

        if (coups == 9) {
            JOptionPane.showMessageDialog(this, "Match nul !");
            return;
        }

        tourX = !tourX;
    }

    private void jouerIA() {
        int i, j;
        do {
            i = random.nextInt(3);
            j = random.nextInt(3);
        } while (!grille[i][j].getText().equals(""));
        jouerCoup(i, j);
    }

    private boolean verifierVictoire() {
        String s = tourX ? "X" : "O";

        for (int i = 0; i < 3; i++)
            if (grille[i][0].getText().equals(s)
                    && grille[i][1].getText().equals(s)
                    && grille[i][2].getText().equals(s)) return true;

        for (int j = 0; j < 3; j++)
            if (grille[0][j].getText().equals(s)
                    && grille[1][j].getText().equals(s)
                    && grille[2][j].getText().equals(s)) return true;

        return (grille[0][0].getText().equals(s)
                && grille[1][1].getText().equals(s)
                && grille[2][2].getText().equals(s))
                || (grille[0][2].getText().equals(s)
                && grille[1][1].getText().equals(s)
                && grille[2][0].getText().equals(s));
    }

    private void rejouer() {

        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                grille[i][j].setText("");

        coups = 0;
        tourX = true;
        partieEnCours = false;

        txtHistorique.setText("Historique des coups :\n");

        txtJoueurX.setEnabled(true);
        rbDeuxJoueurs.setEnabled(true);
        rbIA.setEnabled(true);

        if (!modeIA) {
            txtJoueurO.setEnabled(true);
        }
    }

    private void sauvegarderHistorique() {
        try {
            File fichier = new File("historique_Morpion_2026.txt");
            BufferedWriter bw = new BufferedWriter(new FileWriter(fichier, true));

            bw.write("===== Nouvelle partie =====\n");
            bw.write("Mode : " + (modeIA ? "Avec IA\n" : "Deux joueurs\n"));
            bw.write("Joueur X : " + txtJoueurX.getText() + "\n");
            bw.write("Joueur O : " + txtJoueurO.getText() + "\n");
            bw.write(txtHistorique.getText());
            bw.write("\n");
            bw.close();

            JOptionPane.showMessageDialog(this,
                    "Historique sauvegardé !\n\nChemin du fichier :\n"
                            + fichier.getAbsolutePath());

            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(fichier);
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur de sauvegarde : " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        new Morpion();
    }
}
