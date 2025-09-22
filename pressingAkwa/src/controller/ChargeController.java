package controller;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.ChargeDB;
import model.DB;
import view.Decaissement;
import view.Reglement;

public class ChargeController {

    private Decaissement view;
    private Connection conn;
    private List<ChargeDB> chargesCache = new ArrayList<>();

    public ChargeController(Decaissement view, Connection conn) {
        this.view = view;
        this.conn = conn;
        initController();
        chargerTable(); // charge tous les charges dans le JTable
//        initRechercheTempsReel(); // recherche locale dès la saisie
    }

    private void initController() {
        view.getBtnEnregistrer().addActionListener(e -> creerCharge());
        view.getBtnActualiser().addActionListener(e -> actualisation());
        view.getBtnImprimer().addActionListener(e -> imprimerTable());
        // recherche locale intégrée dans initRechercheTempsReel()
    }

    private void creerCharge() {
        try {
            String libelle = view.getjCharge().getText();
            String montantStr = view.getjMontant().getText();
            double montant = Double.parseDouble(montantStr.isEmpty() ? "0" : montantStr);

            ChargeDB charge = new ChargeDB(libelle, montant);

            boolean success = charge.create(conn);

            if (success) {
                JOptionPane.showMessageDialog(view, "Charge enregistrée avec succès ✅");
                chargerTable();
                actualisation();
            } else {
                JOptionPane.showMessageDialog(view, "Échec de l’enregistrement de la charge ❌");
            }

        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(view, "Veuillez entrer des valeurs numériques valides !");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(view, "Erreur : " + ex.getMessage());
        }
    }

    private void chargerTable() {
        // Charger toutes les charges depuis la base
        chargesCache = ChargeDB.findAll(conn);

        DefaultTableModel model = new DefaultTableModel(
            new Object[][]{},
            new String[]{"Libellé", "Montant", "Observation"}
        );

        for (ChargeDB c : chargesCache) {
            model.addRow(new Object[]{
                c.getLibelle(),
                c.getMontant()
            });
        }

        view.getjTable1().setModel(model);
    }

    private void actualisation() {
        view.getjCharge().setText("");
        view.getjMontant().setText("");
        chargerTable(); // recharge aussi la JTable
    }

//    private void initRechercheTempsReel() {
//        // Exemple avec un JTextField pour filtrer la JTable
//        view.getjRecherche().getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
//            public void insertUpdate(javax.swing.event.DocumentEvent e) { filtrerTable(); }
//            public void removeUpdate(javax.swing.event.DocumentEvent e) { filtrerTable(); }
//            public void changedUpdate(javax.swing.event.DocumentEvent e) { filtrerTable(); }
//        });
//    }

//    private void filtrerTable() {
//        String texte = view.getjRecherche().getText().toLowerCase();
//        DefaultTableModel model = new DefaultTableModel(
//            new Object[][]{},
//            new String[]{"Libellé", "Montant"}
//        );
//
//        for (ChargeDB c : chargesCache) {
//            if (c.getLibelle().toLowerCase().contains(texte)) {
//                model.addRow(new Object[]{
//                    c.getLibelle(),
//                    c.getMontant()
//                });
//            }
//        }
//        view.getjTable1().setModel(model);
//    }

    private void imprimerTable() {
        try {
            boolean complete = view.getjTable1().print();
            if (complete) {
                JOptionPane.showMessageDialog(view, "Impression terminée ✅");
            } else {
                JOptionPane.showMessageDialog(view, "Impression annulée ❌");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(view, "Erreur lors de l'impression : " + ex.getMessage());
        }
    }
    
    public static void openChargeView() {
        DB db = new DB();
        
        Connection conn = db.Getconnection();
        Decaissement view = new Decaissement(conn);
        new ChargeController(view, conn);
        view.setVisible(true);
    }
}
