package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ContratDB {
    private int id;
    private String client;
    private String description;
    private double montant;
    private Date dateCreation;

    // --- Constructeurs ---
    public ContratDB() {}

    public ContratDB(String client, String description, double montant, Date dateCreation) {
        this.client = client;
        this.description = description;
        this.montant = montant;
        this.dateCreation = dateCreation;
    }

    // --- Getters & Setters ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getClient() { return client; }
    public void setClient(String client) { this.client = client; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getMontant() { return montant; }
    public void setMontant(double montant) { this.montant = montant; }

    public Date getDateCreation() { return dateCreation; }
    public void setDateCreation(Date dateCreation) { this.dateCreation = dateCreation; }

    // --- CRUD ---

    public boolean create(Connection conn) {
        String sql = "INSERT INTO contrat (client, description, montant, dateCreation) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, client);
            pst.setString(2, description);
            pst.setDouble(3, montant);
            pst.setDate(4, dateCreation);

            int rows = pst.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = pst.getGeneratedKeys()) {
                    if (rs.next()) {
                        this.id = rs.getInt(1);
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static List<ContratDB> findAll(Connection conn) {
        List<ContratDB> contrats = new ArrayList<>();
        String sql = "SELECT * FROM contrat";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                ContratDB c = new ContratDB();
                c.setId(rs.getInt("id"));
                c.setClient(rs.getString("client"));
                c.setDescription(rs.getString("description"));
                c.setMontant(rs.getDouble("montant"));
                c.setDateCreation(rs.getDate("dateCreation"));
                contrats.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return contrats;
    }

    public static ContratDB findById(Connection conn, int id) {
        String sql = "SELECT * FROM contrat WHERE id = ?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, id);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    ContratDB c = new ContratDB();
                    c.setId(rs.getInt("id"));
                    c.setClient(rs.getString("client"));
                    c.setDescription(rs.getString("description"));
                    c.setMontant(rs.getDouble("montant"));
                    c.setDateCreation(rs.getDate("dateCreation"));
                    return c;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean update(Connection conn) {
        String sql = "UPDATE contrat SET client=?, description=?, montant=?, dateCreation=? WHERE id=?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, client);
            pst.setString(2, description);
            pst.setDouble(3, montant);
            pst.setDate(4, dateCreation);
            pst.setInt(5, id);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(Connection conn) {
        String sql = "DELETE FROM contrat WHERE id=?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, id);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static List<ContratDB> search(Connection conn, String champ, String valeur) {
        List<ContratDB> contrats = new ArrayList<>();
        String sql = "SELECT * FROM contrat WHERE " + champ + " LIKE ?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, "%" + valeur + "%");
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    ContratDB c = new ContratDB();
                    c.setId(rs.getInt("id"));
                    c.setClient(rs.getString("client"));
                    c.setDescription(rs.getString("description"));
                    c.setMontant(rs.getDouble("montant"));
                    c.setDateCreation(rs.getDate("dateCreation"));
                    contrats.add(c);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return contrats;
    }
}
