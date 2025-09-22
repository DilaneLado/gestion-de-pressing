package controller;

import java.sql.Connection;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.ArticleDB;
import model.DB;
import view.Article;

public class ArticleController {
    private Article view;
    private Connection conn;

    public ArticleController(Article view, Connection conn) {
        this.view = view;
        this.conn = conn;
        initController();
        chargerArticles(); // charge les articles existants dans le JTable
        chargerArticlesDansComboBox(); // charge dans le JComboBox
    }

    private void initController() {
        view.getBtnEnregistrer().addActionListener(e -> enregistrerArticle());
        view.getBtnSupprimer().addActionListener(e -> supprimerArticle());
        view.getBtnNouveau().addActionListener(e -> nouveauArticle());
        view.getBtnRecherche().addActionListener(e -> rechercherArticle());
    }

    private void chargerArticles() {
        DefaultTableModel model = new DefaultTableModel(
            new Object[][] {},
            new String[] {"N°", "ID", "Libelle", "Prix"}
        ) {
            boolean[] canEdit = new boolean[] { false, false, false, false };

            @Override
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit[columnIndex];
            }

            @Override
            public Object getValueAt(int row, int col) {
                if (col == 0) return row + 1; // numéro automatique
                return super.getValueAt(row, col);
            }
        };

        view.getjTable1().setModel(model);

        ArrayList<ArticleDB> articles = ArticleDB.readAll(conn);
        for (ArticleDB a : articles) {
            model.addRow(new Object[]{null, a.getId(), a.getLibelle(), a.getPrixbase()});
        }

        // Cacher la colonne ID
        view.getjTable1().getColumnModel().getColumn(1).setMinWidth(0);
        view.getjTable1().getColumnModel().getColumn(1).setMaxWidth(0);
        view.getjTable1().getColumnModel().getColumn(1).setWidth(0);
        
        afficherNombreArticles();
    }

    private void enregistrerArticle() {
        String libelle = view.getjLibelle().getText();
        String prixText = view.getjPrix().getText();

        if (libelle.isEmpty() || prixText.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Veuillez remplir tous les champs !");
            return;
        }

        double prix;
        try {
            prix = Double.parseDouble(prixText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(view, "Prix invalide !");
            return;
        }

        ArticleDB article = new ArticleDB(libelle, prix);

        if (article.create(conn)) {
            DefaultTableModel model = (DefaultTableModel) view.getjTable1().getModel();
            model.addRow(new Object[]{null, article.getId(), libelle, prix});
            JOptionPane.showMessageDialog(view, "Article enregistré avec succès ✅");
            nouveauArticle();
        } else {
            JOptionPane.showMessageDialog(view, "Erreur lors de l'enregistrement ❌");
        }
    }

    private void supprimerArticle() {
        int selectedRow = view.getjTable1().getSelectedRow();
        if (selectedRow != -1) {
            DefaultTableModel model = (DefaultTableModel) view.getjTable1().getModel();
            int id = (int) model.getValueAt(selectedRow, 1); // ID caché dans colonne 1

            ArticleDB article = new ArticleDB();
            article.setId(id);

            if (ArticleDB.supprimerArticle(conn, id)) {
                model.removeRow(selectedRow);
                JOptionPane.showMessageDialog(view, "Article supprimé ✅");
            } else {
                JOptionPane.showMessageDialog(view, "Erreur lors de la suppression ❌");
            }
        } else {
            JOptionPane.showMessageDialog(view, "Veuillez sélectionner un article à supprimer !");
        }
    }

    private void chargerArticlesDansComboBox() {
        view.getCbNom().removeAllItems();
        ArrayList<ArticleDB> articles = ArticleDB.readAll(conn);
        for (ArticleDB a : articles) {
            view.getCbNom().addItem(a.getLibelle());
        }
    }

    private void nouveauArticle() {
        view.getjLibelle().setText("");
        view.getjPrix().setText("");
        chargerArticles();
        chargerArticlesDansComboBox();
        view.getjTable1().clearSelection();
    }

    private void rechercherArticle() {
        String libelleRecherche = (String) view.getCbNom().getSelectedItem();
        DefaultTableModel model = (DefaultTableModel) view.getjTable1().getModel();
        model.setRowCount(0);

        ArrayList<ArticleDB> articles = ArticleDB.readAll(conn);
        boolean trouve = false;
        for (ArticleDB a : articles) {
            if (a.getLibelle().equalsIgnoreCase(libelleRecherche)) {
                model.addRow(new Object[]{null, a.getId(), a.getLibelle(), a.getPrixbase()});
                trouve = true;
            }
        }

        if (trouve) {
            JOptionPane.showMessageDialog(view, "Article trouvé ✅");
            view.getjTable1().getColumnModel().getColumn(1).setMinWidth(0);
            view.getjTable1().getColumnModel().getColumn(1).setMaxWidth(0);
            view.getjTable1().getColumnModel().getColumn(1).setWidth(0);
        } else {
            JOptionPane.showMessageDialog(view, "Article introuvable ❌");
        }
    }

    public static void openArticleView() {
        Article view = new Article();
        DB db = new DB();
        Connection conn = db.Getconnection();
        new ArticleController(view, conn);
        view.setVisible(true);
    }
    
    private void afficherNombreArticles() {
        int total = ArticleDB.countArticles(conn);
        view.getLblTotalArticles().setText("" + total);
    }
}
