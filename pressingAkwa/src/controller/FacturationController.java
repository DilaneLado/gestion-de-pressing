package controller;

import java.sql.Connection;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.ArticleDB;
import model.ClientBD;
import model.DB;
import model.FacturationDB;
import model.FactureDB;
import view.Client;
import view.Facturation;

public class FacturationController {
    private Facturation view;
    private Connection conn;

    public FacturationController(Facturation view, Connection conn) {
        this.view = view;
        this.conn = conn;
        initController();
        chargerTable();
    }

    private void initController() {
        view.getBtnCreationFacture().addActionListener(e -> creerFacturePourClient());
        view.getBtnRegler().addActionListener(e -> creerFacturation());
        view.getBtnActualiser().addActionListener(e -> Actualisation());
//        view.getjTable1().addActionListener(e -> chargerTable());
    }

    private void creerFacturePourClient() {
        try {
            String nomClient = view.getNomClient().getText().trim();
            if (nomClient.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Veuillez saisir le nom du client !");
                return;
            }

            ClientBD client = ClientBD.findByName(conn, nomClient);
            if (client == null) {
                JOptionPane.showMessageDialog(view, "Client introuvable !");
                return;
            }

            java.util.Date dateRetraitUtil = view.getDateRetrait().getDate();
            if (dateRetraitUtil == null) {
                JOptionPane.showMessageDialog(view, "Veuillez sélectionner une date de retrait !");
                return;
            }

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String dateRetraitStr = sdf.format(dateRetraitUtil);
            String dateAjoutStr = client.getDateAjout();

            FactureDB facture = new FactureDB(
                client.getId(),
                dateAjoutStr,
                dateRetraitStr,
                null,
                "",
                1,
                "1",
                "NON"
            );

            int idFacture = facture.create(conn);
            if (idFacture != -1) {
                view.setNumFacture(idFacture);
                JOptionPane.showMessageDialog(view, "Facture créée avec succès ✅");
            } else {
                JOptionPane.showMessageDialog(view, "Erreur lors de la création de la facture ❌");
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(view, "Erreur : " + ex.getMessage());
        }
    }
    
    private void chargerTable() {
        DefaultTableModel model = new DefaultTableModel(
            new Object[][] {}, 
            new String[] {"N°Facture", "Article", "Griffes", "Details", "Quantite", "Prix","Montant","Remise","Reste A Payer"}
        ) {
            boolean[] canEdit = new boolean[] { false, false, false, false, false, false, false, false, false, false };

            @Override
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit[columnIndex];
            }

            @Override
            public Object getValueAt(int row, int col) {
                if (col == 0) { // colonne "N°"
                    return row + 1; // numéro automatique
                }
                return super.getValueAt(row, col);
            }
        };

        view.getjTable1().setModel(model);

        List<FacturationDB> facturation = FacturationDB.findAll(conn);
        for (FacturationDB c : facturation) {
            model.addRow(new Object[]{ c.getIdFacture(), c.getIdArticle(), c.getGriffes(), c.getDetail(), c.getQuantite(), c.getMontant(), c.getRemise(), c.getSortie(), c.getRetour()});
        }
        
//        afficherNombreArticles();
    }
    
    private void creerFacturation() {
        try {
            String libelle = view.getArticle().getText().trim();
            if (libelle.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Veuillez saisir le nom de l'article !");
                return;
            }

            ArticleDB article = ArticleDB.findByLibelle(conn, libelle);
            if (article == null) {
                JOptionPane.showMessageDialog(view, "Article introuvable !");
                return;
            }

            String factureIdStr = view.getNumFacture().getText();
            String griffe = view.getGriffes().getText();
            String detail = view.getDetail().getText();
            String quantiteStr = view.getQuantite().getText();
            String prixFixeStr = view.getPrixFixe().getText();
            String negocierStr = view.getPrixNegocier().getText();
            String remiseStr = view.getRemise().getText();

            int facture = Integer.parseInt(factureIdStr.isEmpty() ? "0" : factureIdStr);
            int quantite = Integer.parseInt(quantiteStr.isEmpty() ? "0" : quantiteStr);
            double prixFixe = Double.parseDouble(prixFixeStr.isEmpty() ? "0" : prixFixeStr);
            double remise = remiseStr.isEmpty() ? 0 : Double.parseDouble(remiseStr);

            // Calcul du montant en fonction de prixFixe si negocier vaut 0
            double montant;
            if (negocierStr.isEmpty() || Double.parseDouble(negocierStr) == 0) {
                montant = (prixFixe * quantite) - remise;
            } else {
                montant = (Double.parseDouble(negocierStr) * quantite) - remise;
            }

            // Affichage du montant
            view.getMontant().setText(String.format("%.2f", montant));

            FacturationDB facturation = new FacturationDB(
                facture,
                article.getId(), 
                griffe,
                detail,
                quantite,
                montant,
                remise,
                "Oui",
                "Oui",
                "Non"
            );

            boolean Facturation = facturation.create(conn);
            JOptionPane.showMessageDialog(view, "Facturation prête à être enregistrée ✅");

        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(view, "Veuillez entrer des valeurs numériques valides pour la quantité, le prix et la remise !");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(view, "Erreur : " + ex.getMessage());
        }
    }
    
    private void Actualisation() {
        // 1. Vider les champs
        view.getNumFacture().setText("");
        view.getGriffes().setText("");
        view.getDetail().setText("");
        view.getQuantite().setText("");
        view.getPrixFixe().setText("");
        view.getPrixNegocier().setText("");
        view.getRemise().setText("");
        view.getArticle().setText("");
        view.getMontant().setText("");
       
    }



    
    public static void openFacturationView() {
        DB db = new DB();
        Connection conn = db.Getconnection();
        
        Facturation view = new Facturation(conn);
        new FacturationController(view, conn);
        view.setVisible(true);
    }
}

