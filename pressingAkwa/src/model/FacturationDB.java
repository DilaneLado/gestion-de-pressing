package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FacturationDB {
    int id;
    int idFacture;
    int idArticle;
    String griffes;
    String detail;
    int quantite;
    double montant;
    double remise;
    String nettoyer;
    String sortie;
    String retour;

    public FacturationDB() {
    }

    public FacturationDB(int idFacture, int idArticle, String griffes, String detail, int quantite, double montant, double remise, String nettoyer, String sortie, String retour) {
        this.idFacture = idFacture;
        this.idArticle = idArticle;
        this.griffes = griffes;
        this.detail = detail;
        this.quantite = quantite;
        this.montant = montant;
        this.remise = remise;
        this.nettoyer = nettoyer;
        this.sortie = sortie;
        this.retour = retour;
    }

    // ======= Getters et Setters =======
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdFacture() { return idFacture; }
    public void setIdFacture(int idFacture) { this.idFacture = idFacture; }

    public int getIdArticle() { return idArticle; }
    public void setIdArticle(int idArticle) { this.idArticle = idArticle; }

    public String getGriffes() { return griffes; }
    public void setGriffes(String griffes) { this.griffes = griffes; }

    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }

    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }

    public double getMontant() { return montant; }
    public void setMontant(double montant) { this.montant = montant; }

    public double getRemise() { return remise; }
    public void setRemise(double remise) { this.remise = remise; }

    public String getNettoyer() { return nettoyer; }
    public void setNettoyer(String nettoyer) { this.nettoyer = nettoyer; }

    public String getSortie() { return sortie; }
    public void setSortie(String sortie) { this.sortie = sortie; }

    public String getRetour() { return retour; }
    public void setRetour(String retour) { this.retour = retour; }

    @Override
    public String toString() {
        return "Facturation{" +
                "id=" + id +
                ", idFacture=" + idFacture +
                ", idArticle=" + idArticle +
                ", griffes='" + griffes + '\'' +
                ", detail='" + detail + '\'' +
                ", quantite=" + quantite +
                ", montant=" + montant +
                ", remise=" + remise +
                ", nettoyer='" + nettoyer + '\'' +
                ", sortie='" + sortie + '\'' +
                ", retour='" + retour + '\'' +
                '}';
    }

    // ======= CRUD =======

    // CREATE
    public boolean create(Connection conn) {
        String sql = "INSERT INTO facturation (idfacture,idarticle,griffes,details,quantite,montant,remise,Nettoyer,Sortie,Retour) VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, idFacture);
            ps.setInt(2, idArticle);
            ps.setString(3, griffes);
            ps.setString(4, detail);
            ps.setInt(5, quantite);
            ps.setDouble(6, montant);
            ps.setDouble(7, remise);
            ps.setString(8, nettoyer);
            ps.setString(9, sortie);
            ps.setString(10, retour);

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        this.id = rs.getInt(1); // récupérer l'id généré
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // READ - par ID
    public static FacturationDB findById(Connection conn, int id) {
        String sql = "SELECT * FROM facturation WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    FacturationDB f = new FacturationDB();
                    f.id = rs.getInt("id");
                    f.idFacture = rs.getInt("idfacture");
                    f.idArticle = rs.getInt("idarticle");
                    f.griffes = rs.getString("griffes");
                    f.detail = rs.getString("details");
                    f.quantite = rs.getInt("quantite");
                    f.montant = rs.getDouble("montant");
                    f.remise = rs.getDouble("remise");
                    f.nettoyer = rs.getString("Nettoyer");
                    f.sortie = rs.getString("Sortie");
                    f.retour = rs.getString("Retour");
                    return f;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // UPDATE
    public boolean update(Connection conn) {
        String sql = "UPDATE facturation SET idfacture=?, idarticle=?, griffes=?, details=?, quantite=?, montant=?, remise=?, Nettoyer=?, Sortie=?, Retour=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idFacture);
            ps.setInt(2, idArticle);
            ps.setString(3, griffes);
            ps.setString(4, detail);
            ps.setInt(5, quantite);
            ps.setDouble(6, montant);
            ps.setDouble(7, remise);
            ps.setString(8, nettoyer);
            ps.setString(9, sortie);
            ps.setString(10, retour);
            ps.setInt(11, id);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // DELETE
    public boolean delete(Connection conn) {
        String sql = "DELETE FROM facturation WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // LIST - tous les facturations
    public static List<FacturationDB> findAll(Connection conn) {
        List<FacturationDB> list = new ArrayList<>();
        String sql = "SELECT * FROM facturation";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                FacturationDB f = new FacturationDB();
                f.id = rs.getInt("id");
                f.idFacture = rs.getInt("idfacture");
                f.idArticle = rs.getInt("idarticle");
                f.griffes = rs.getString("griffes");
                f.detail = rs.getString("details");
                f.quantite = rs.getInt("quantite");
                f.montant = rs.getDouble("montant");
                f.remise = rs.getDouble("remise");
                f.nettoyer = rs.getString("Nettoyer");
                f.sortie = rs.getString("Sortie");
                f.retour = rs.getString("Retour");
                list.add(f);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
