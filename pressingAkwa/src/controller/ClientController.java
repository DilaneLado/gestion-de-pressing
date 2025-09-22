package controller;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.ArticleDB;
import model.ClientBD;
import model.DB;
import view.Client;

public class ClientController {
    private Client view;
    private Connection conn;

    public ClientController(Client view, Connection conn) {
        this.view = view;
        this.conn = conn;
        initController();
        chargerClients(); // charge les clients existants dans le JTable
        chargerClientsDansComboBox(); // charge dans le JComboBox
    }

    private void initController() {
        view.getBtnEnregistrer().addActionListener(e -> enregistrerClient());
        view.getBtnSupprimer().addActionListener(e -> supprimerClient());
        view.getBtnNouveau().addActionListener(e -> nouveauClient());
        view.getBtnRecherche().addActionListener(e -> rechercherClient());
    }

    private void chargerClients() {
        DefaultTableModel model = new DefaultTableModel(
            new Object[][] {}, 
            new String[] {"N°", "ID", "Noms", "CNI", "Telephone", "Email"}
        ) {
            boolean[] canEdit = new boolean[] { false, false, false, false, false, false };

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

        ArrayList<ClientBD> clients = ClientBD.getAllClients(conn);
        for (ClientBD c : clients) {
            model.addRow(new Object[]{null, c.getId(), c.getNoms(), c.getCNI(), c.getTelephone(), c.getEmail()});
        }

        // Cacher la colonne ID
        view.getjTable1().getColumnModel().getColumn(1).setMinWidth(0);
        view.getjTable1().getColumnModel().getColumn(1).setMaxWidth(0);
        view.getjTable1().getColumnModel().getColumn(1).setWidth(0);
        
        afficherNombreArticles();
    }



    private void enregistrerClient() {
        String nom = view.getjNom().getText();
        String tel = view.getjTel().getText();
        String mail = view.getjMail().getText();
        String cni = view.getjCNI().getText();

        if (nom.isEmpty() || tel.isEmpty() || mail.isEmpty() || cni.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Veuillez remplir tous les champs !");
            return;
        }

        String dateAjout = LocalDate.now().toString();
        ClientBD client = new ClientBD(nom, cni, tel, mail, dateAjout);

        if (client.ajouterClient(conn)) {
            DefaultTableModel model = (DefaultTableModel) view.getjTable1().getModel();
            model.addRow(new Object[]{null, client.getId(), nom, cni, tel, mail});
            JOptionPane.showMessageDialog(view, "Client enregistré avec succès ✅");
            nouveauClient();
        } else {
            JOptionPane.showMessageDialog(view, "Erreur lors de l'enregistrement ❌");
        }
    }

    private void supprimerClient() {
        int selectedRow = view.getjTable1().getSelectedRow();
        if (selectedRow != -1) {
            DefaultTableModel model = (DefaultTableModel) view.getjTable1().getModel();
            int id = (int) model.getValueAt(selectedRow, 0); // récupère l'ID caché

            if (ClientBD.supprimerClient(conn, id)) {
                model.removeRow(selectedRow);
                JOptionPane.showMessageDialog(view, "Client supprimé ✅");
            } else {
                JOptionPane.showMessageDialog(view, "Erreur lors de la suppression ❌");
            }
        } else {
            JOptionPane.showMessageDialog(view, "Veuillez sélectionner un client à supprimer !");
        }
    }
    
    private void chargerClientsDansComboBox() {
        view.getCbNom().removeAllItems(); // vider le combo avant de recharger
        ArrayList<ClientBD> clients = ClientBD.getAllClients(conn);
        for (ClientBD c : clients) {
            view.getCbNom().addItem(c.getNoms());
        }
    }



    private void nouveauClient() {
        // 1. Vider les champs
        view.getjNom().setText("");
        view.getjTel().setText("");
        view.getjMail().setText("");
        view.getjCNI().setText("");

        // 2. Recharger le tableau avec tous les clients
        chargerClients();

        // 3. Recharger la ComboBox
        chargerClientsDansComboBox();

        // 4. Enlever la sélection dans le tableau
        view.getjTable1().clearSelection();
    }


    private void rechercherClient() {
        String nomRecherche = (String) view.getCbNom().getSelectedItem();
        DefaultTableModel model = (DefaultTableModel) view.getjTable1().getModel();

        // vider le tableau
        model.setRowCount(0);

        // Récupérer les clients depuis la BD
        ArrayList<ClientBD> clients = ClientBD.getAllClients(conn);
        boolean trouve = false;

        for (ClientBD c : clients) {
            if (c.getNoms().equalsIgnoreCase(nomRecherche)) {
                // Ajouter uniquement le client trouvé
                model.addRow(new Object[]{null, c.getId(), c.getNoms(), c.getCNI(), c.getTelephone(), c.getEmail()});
                trouve = true;
            }
        }

        if (trouve) {
            JOptionPane.showMessageDialog(view, "Client trouvé ✅");
            // Cacher la colonne ID (colonne 1 maintenant)
            view.getjTable1().getColumnModel().getColumn(1).setMinWidth(0);
            view.getjTable1().getColumnModel().getColumn(1).setMaxWidth(0);
            view.getjTable1().getColumnModel().getColumn(1).setWidth(0);
        } else {
            JOptionPane.showMessageDialog(view, "Client introuvable ❌");
        }
    }


    
    public static void openClientView() {
        Client view = new Client();
        DB db = new DB();
        Connection conn = db.Getconnection();
        new ClientController(view, conn);
        view.setVisible(true);
    }
    
    private void afficherNombreArticles() {
        int total = ClientBD.countClient(conn);
        view.getLblTotalClient().setText("" + total);
    }
    

}
