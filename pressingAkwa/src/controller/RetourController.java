/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import java.sql.Connection;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import model.ClientBD;
import model.DB;
import model.FacturationDB;
import model.FactureDB;
import view.Facturation;
import view.Retour;

/**
 *
 * @author LADO
 */
public class RetourController {
    
    private Retour view;
    private Connection conn;
    
    public RetourController(Retour view, Connection conn){
        this.view = view;
        this.conn = conn;
        initController();
        chargerTable();
    }
    
    private void initController() {
//        view.getBtnCreationFacture().addActionListener(e -> creerFacturePourClient());
//        view.getBtnRegler().addActionListener(e -> creerFacturation());
        view.getBtnActualiser().addActionListener(e -> Actualisation());
//        view.getjTable1().addActionListener(e -> chargerTable());
    }
    
    private void chargerTable() {
        DefaultTableModel model = new DefaultTableModel(
            new Object[][] {}, 
            new String[] {"N°Facture","Nom Client", "Article", "Griffes", "Details", "Quantite", "Prix","Montant","Cocher"}
        ) {
            boolean[] canEdit = new boolean[] { false, false, false, false, false, false, false, false, false };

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

        List<FacturationDB> facturations = FacturationDB.findAll(conn);
        for (FacturationDB fct : facturations) {
            // 1. récupérer la facture
            FactureDB facture = FactureDB.findById(conn, fct.getIdFacture());

            String nomClient = "Inconnu";
            if (facture != null) {
                // 2. récupérer le nom du client via l'id du client
                nomClient = ClientBD.findNomClientById(conn, facture.getIdClient());
                if (nomClient == null) {
                    nomClient = "Inconnu";
                }
            }

            model.addRow(new Object[]{
                fct.getIdFacture(),
                nomClient,
                fct.getIdArticle(),
                fct.getGriffes(),
                fct.getDetail(),
                fct.getQuantite(),
//                fct.getPrix(),
                fct.getMontant(),
                fct.getSortie() // ou autre champ "Cocher"
            });
        }
    }

    
    private void Actualisation() {
        // 1. Vider les champs
        view.getNumFacture().setText("");
        view.getNomClient().setText("");
        
       
    }
    
    public static void openRetourView() {
        DB db = new DB();
        Connection conn = db.Getconnection();
        
        Retour view = new Retour(conn);
        new RetourController(view, conn);
        view.setVisible(true);
    }
    
}
