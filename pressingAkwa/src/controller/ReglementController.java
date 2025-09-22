package controller;

import java.sql.Connection;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import model.DB;
import model.ReglementDB;
import view.Facturation;
import view.Reglement;

public class ReglementController {

    private Reglement view;
    private Connection conn;

    // Liste cache pour recherche locale
    private List<ReglementDB> reglementsCache = new ArrayList<>();

    public ReglementController(Reglement view, Connection conn) {
        this.view = view;
        this.conn = conn;
        initController();
        chargerTable(); // charge tous les réglements dans le JTable
        initRechercheTempsReel(); // recherche locale dès la saisie
    }

    private void initController() {
        view.getBtnEnregistrer().addActionListener(e -> creerReglement());
        view.getBtnActualiser().addActionListener(e -> actualisation());
        view.getBtnImprimer().addActionListener(e -> imprimerTable());
//        view.getBtnNouveau().addActionListener(e -> nouveauReglement());
//        view.getBtnRecherche().addActionListener(e -> rechercher()); // plus nécessaire avec recherche locale
    }

    private void creerReglement() {
        try {
            String factureIdStr = view.getjNumFacture().getText();
            String montantDonneStr = view.getjMontantDonne().getText();
            String resteStr = view.getjReste().getText();

            int idFacture = Integer.parseInt(factureIdStr.isEmpty() ? "0" : factureIdStr);
            double montantDonne = Double.parseDouble(montantDonneStr.isEmpty() ? "0" : montantDonneStr);
            double reste = Double.parseDouble(resteStr.isEmpty() ? "0" : resteStr);

            double montant = montantDonne + reste;
            view.getjMontant().setText(String.format("%.2f", montant));

            ReglementDB reglement = new ReglementDB(
                idFacture,
                montantDonne,
                reste,
                true,
                Date.valueOf(LocalDate.now())
            );

            boolean success = reglement.create(conn);

            if (success) {
                JOptionPane.showMessageDialog(view, "Règlement enregistré avec succès ✅");
                chargerTable();
            } else {
                JOptionPane.showMessageDialog(view, "Échec de l’enregistrement du règlement ❌");
            }

        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(view, "Veuillez entrer des valeurs numériques valides !");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(view, "Erreur : " + ex.getMessage());
        }
    }

    private void chargerTable() {
        // Charger tous les réglements depuis la base
        reglementsCache = ReglementDB.search(conn, "", "");

        DefaultTableModel model = new DefaultTableModel(
            new Object[][]{},
            new String[]{"Facture", "Nom Client", "Montant Donné", "Reste", "Date Versement"}
        );

        for (ReglementDB r : reglementsCache) {
            model.addRow(new Object[]{
                r.getIdFacture(),
                r.getNomClient(),
                r.getMontant(),
                r.getReste(),
                r.getDateVersement()
            });
        }

        view.getjTable1().setModel(model);
    }

   private void actualisation() {
        // 1️⃣ Vider les champs de saisie
        view.getjNumFacture().setText("");
        view.getjMontantDonne().setText("");
        view.getjReste().setText("");
        view.getjMontant().setText("");

        // 2️⃣ Vider les champs de recherche
        view.getjFacture().setText("");
        view.getjClient().setText("");

        // 3️⃣ Recharger la JTable avec toutes les données
        chargerTable();
    }


    // ==================== RECHERCHE LOCALE ====================
    private void initRechercheTempsReel() {
        // Recherche dès que l'utilisateur tape dans les champs facture ou client
        view.getjFacture().getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filtrerTable(); }
            public void removeUpdate(DocumentEvent e) { filtrerTable(); }
            public void changedUpdate(DocumentEvent e) { filtrerTable(); }
        });

        view.getjClient().getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filtrerTable(); }
            public void removeUpdate(DocumentEvent e) { filtrerTable(); }
            public void changedUpdate(DocumentEvent e) { filtrerTable(); }
        });
    }

    private void filtrerTable() {
        String texteFacture = view.getjFacture().getText().trim();
        String texteClient = view.getjClient().getText().trim().toLowerCase();

        DefaultTableModel model = new DefaultTableModel(
            new Object[][]{},
            new String[]{"Facture", "Nom Client", "Montant Donné", "Reste", "Date Versement"}
        );

        for (ReglementDB r : reglementsCache) {
            boolean matchFacture = String.valueOf(r.getIdFacture()).contains(texteFacture);
            boolean matchClient = r.getNomClient().toLowerCase().contains(texteClient);

            if (matchFacture && matchClient) {
                model.addRow(new Object[]{
                    r.getIdFacture(),
                    r.getNomClient(),
                    r.getMontant(),
                    r.getReste(),
                    r.getDateVersement()
                });
            }
        }

        view.getjTable1().setModel(model);
    }
    
    private void imprimerTable() {
        try {
            boolean complete = view.getjTable1().print(
                    javax.swing.JTable.PrintMode.FIT_WIDTH,  // mode d'impression
                    new java.text.MessageFormat("Liste des règlements"), // en-tête
                    new java.text.MessageFormat("Page {0}") // pied de page
            );
            if (complete) {
                JOptionPane.showMessageDialog(view, "Impression terminée ✅");
            } else {
                JOptionPane.showMessageDialog(view, "Impression annulée ❌");
            }
        } catch (java.awt.print.PrinterException e) {
            JOptionPane.showMessageDialog(view, "Erreur lors de l'impression : " + e.getMessage());
        }
    }
    
    public static void openReglementView() {
        DB db = new DB();
        
        Connection conn = db.Getconnection();
        Reglement view = new Reglement(conn);
        new ReglementController(view, conn);
        view.setVisible(true);
    }

}
