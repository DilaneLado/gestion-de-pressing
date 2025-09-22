package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ConditionfDB {
    int id;
    String libelle;

    public ConditionfDB() {}

    public ConditionfDB(String libelle) {
        this.libelle = libelle;
    }

    public ConditionfDB(int id, String libelle) {
        this.id = id;
        this.libelle = libelle;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }

    @Override
    public String toString() {
        return "Conditionf{" + "id=" + id + ", libelle=" + libelle + '}';
    }

    // CREATE
    public boolean create(Connection conn) {
        String sql = "INSERT INTO conditionf (Libelle) VALUES (?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, libelle);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // READ all
    public static List<ConditionfDB> findAll(Connection conn) {
        List<ConditionfDB> list = new ArrayList<>();
        String sql = "SELECT * FROM conditionf";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new ConditionfDB(rs.getInt("id"), rs.getString("Libelle")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // READ by id
    public static ConditionfDB findById(Connection conn, int id) {
        String sql = "SELECT * FROM conditionf WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new ConditionfDB(rs.getInt("id"), rs.getString("Libelle"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // UPDATE
    public boolean update(Connection conn) {
        String sql = "UPDATE conditionf SET Libelle=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, libelle);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // DELETE
    public boolean delete(Connection conn) {
        String sql = "DELETE FROM conditionf WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // SEARCH by libelle
    public static List<ConditionfDB> search(Connection conn, String keyword) {
        List<ConditionfDB> list = new ArrayList<>();
        String sql = "SELECT * FROM conditionf WHERE Libelle LIKE ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new ConditionfDB(rs.getInt("id"), rs.getString("Libelle")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
