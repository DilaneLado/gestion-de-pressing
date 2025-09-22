package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ChargeDB {
    private int id;
    private String libelle;
    private double montant;

    public ChargeDB() {
    }

    public ChargeDB(int id, String libelle, double montant) {
        this.id = id;
        this.libelle = libelle;
        this.montant = montant;
    }

    public ChargeDB(String libelle, double montant) {
        this.libelle = libelle;
        this.montant = montant;
    }

    @Override
    public String toString() {
        return "Charge{" + "id=" + id + ", libelle=" + libelle + ", montant=" + montant + '}';
    }

    // ================== Getters / Setters ==================
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }

    public double getMontant() { return montant; }
    public void setMontant(double montant) { this.montant = montant; }

    // ================== CRUD ===================

    // CREATE
    public boolean create(Connection conn) {
        String sql = "INSERT INTO charge (libelle, montant) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, libelle);
            ps.setDouble(2, montant);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) this.id = rs.getInt(1);
                }
            }
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // READ by ID
    public static ChargeDB findById(Connection conn, int id) {
        String sql = "SELECT * FROM charge WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new ChargeDB(
                        rs.getInt("id"),
                        rs.getString("libelle"),
                        rs.getDouble("montant")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // READ ALL
    public static List<ChargeDB> findAll(Connection conn) {
        List<ChargeDB> charges = new ArrayList<>();
        String sql = "SELECT * FROM charge";
        try (Statement st = conn.createStatement()) {
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                charges.add(new ChargeDB(
                        rs.getInt("id"),
                        rs.getString("libelle"),
                        rs.getDouble("montant")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return charges;
    }

    // UPDATE
    public boolean update(Connection conn) {
        String sql = "UPDATE charge SET libelle = ?, montant = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, libelle);
            ps.setDouble(2, montant);
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // DELETE
    public boolean delete(Connection conn) {
        String sql = "DELETE FROM charge WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ================== SEARCH ==================
    // recherche par libellé et/ou montant
    public static ArrayList<ChargeDB> search(Connection conn, String libelle, Double montantMin, Double montantMax) {
        ArrayList<ChargeDB> list = new ArrayList<>();
        try {
            String sql = "SELECT * FROM charge WHERE 1=1 ";
            if (libelle != null && !libelle.isEmpty()) sql += " AND libelle LIKE ?";
            if (montantMin != null) sql += " AND montant >= ?";
            if (montantMax != null) sql += " AND montant <= ?";

            PreparedStatement ps = conn.prepareStatement(sql);

            int index = 1;
            if (libelle != null && !libelle.isEmpty()) ps.setString(index++, "%" + libelle + "%");
            if (montantMin != null) ps.setDouble(index++, montantMin);
            if (montantMax != null) ps.setDouble(index++, montantMax);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ChargeDB c = new ChargeDB(
                        rs.getInt("id"),
                        rs.getString("libelle"),
                        rs.getDouble("montant")
                );
                list.add(c);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
