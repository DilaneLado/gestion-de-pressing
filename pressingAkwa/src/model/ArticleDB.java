package model;

import java.sql.*;
import java.util.ArrayList;

public class ArticleDB {
    private int id;
    private String libelle;
    private double prixbase;

    public ArticleDB() {
    }

    public ArticleDB(String libelle, double prixbase) {
        this.libelle = libelle;
        this.prixbase = prixbase;
    }

    public ArticleDB(int id, String libelle, double prixbase) {
        this.id = id;
        this.libelle = libelle;
        this.prixbase = prixbase;
    }

    @Override
    public String toString() {
        return "Article{" + "id=" + id + ", libelle=" + libelle + ", prixbase=" + prixbase + '}';
    }

    // Getters et Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public double getPrixbase() {
        return prixbase;
    }

    public void setPrixbase(double prixbase) {
        this.prixbase = prixbase;
    }

    // Méthode CREATE
    public boolean create(Connection conn) {
        String sql = "INSERT INTO article (Libelle, PrixBase) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, libelle);
            ps.setDouble(2, prixbase);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    this.id = rs.getInt(1); // récupérer l'ID auto-incrémenté
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Méthode READ (tous les articles)
    public static ArrayList<ArticleDB> readAll(Connection conn) {
        ArrayList<ArticleDB> articles = new ArrayList<>();
        String sql = "SELECT * FROM article";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                articles.add(new ArticleDB(
                        rs.getInt("id"),
                        rs.getString("Libelle"),
                        rs.getDouble("PrixBase")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return articles;
    }

    // Méthode UPDATE
    public boolean update(Connection conn) {
        String sql = "UPDATE article SET Libelle = ?, PrixBase = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, libelle);
            ps.setDouble(2, prixbase);
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Méthode DELETE
   
    public static boolean supprimerArticle(Connection conn, int id) {
        String sql = "DELETE FROM article WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Méthode pour compter le nombre d'articles
    public static int countArticles(Connection conn) {
        String sql = "SELECT COUNT(*) AS total FROM article";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    
    public static ArticleDB findByLibelle(Connection conn, String Libelle) {
        String sql = "SELECT * FROM article WHERE Libelle = ?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, Libelle);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return new ArticleDB(
                        rs.getInt("id"),
                        rs.getString("Libelle"),
                        rs.getInt("PrixBase")
                );
            }
        } catch (SQLException e) {
            System.out.println("Erreur recherche article par libelle : " + e.getMessage());
        }
        return null; // si aucun client trouvé
    }
}
