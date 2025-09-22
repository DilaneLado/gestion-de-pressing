package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ControleSmsDB {
    private int id;
    private String numero;
    private String message;
    private Date dateEnvoi;
    private boolean statut; // true = envoyé, false = échec

    // --- Constructeurs ---
    public ControleSmsDB() {}

    public ControleSmsDB(String numero, String message, Date dateEnvoi, boolean statut) {
        this.numero = numero;
        this.message = message;
        this.dateEnvoi = dateEnvoi;
        this.statut = statut;
    }

    // --- Getters & Setters ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Date getDateEnvoi() { return dateEnvoi; }
    public void setDateEnvoi(Date dateEnvoi) { this.dateEnvoi = dateEnvoi; }

    public boolean isStatut() { return statut; }
    public void setStatut(boolean statut) { this.statut = statut; }

    // --- CRUD ---
    public boolean create(Connection conn) {
        String sql = "INSERT INTO controle_sms (numero, message, dateEnvoi, statut) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, numero);
            pst.setString(2, message);
            pst.setDate(3, dateEnvoi);
            pst.setBoolean(4, statut);

            int rows = pst.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = pst.getGeneratedKeys()) {
                    if (rs.next()) this.id = rs.getInt(1);
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static List<ControleSmsDB> findAll(Connection conn) {
        List<ControleSmsDB> list = new ArrayList<>();
        String sql = "SELECT * FROM controle_sms";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                ControleSmsDB sms = new ControleSmsDB();
                sms.setId(rs.getInt("id"));
                sms.setNumero(rs.getString("numero"));
                sms.setMessage(rs.getString("message"));
                sms.setDateEnvoi(rs.getDate("dateEnvoi"));
                sms.setStatut(rs.getBoolean("statut"));
                list.add(sms);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static ControleSmsDB findById(Connection conn, int id) {
        String sql = "SELECT * FROM controle_sms WHERE id = ?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, id);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    ControleSmsDB sms = new ControleSmsDB();
                    sms.setId(rs.getInt("id"));
                    sms.setNumero(rs.getString("numero"));
                    sms.setMessage(rs.getString("message"));
                    sms.setDateEnvoi(rs.getDate("dateEnvoi"));
                    sms.setStatut(rs.getBoolean("statut"));
                    return sms;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean update(Connection conn) {
        String sql = "UPDATE controle_sms SET numero=?, message=?, dateEnvoi=?, statut=? WHERE id=?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, numero);
            pst.setString(2, message);
            pst.setDate(3, dateEnvoi);
            pst.setBoolean(4, statut);
            pst.setInt(5, id);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(Connection conn) {
        String sql = "DELETE FROM controle_sms WHERE id=?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, id);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static List<ControleSmsDB> search(Connection conn, String champ, String valeur) {
        List<ControleSmsDB> list = new ArrayList<>();
        String sql = "SELECT * FROM controle_sms WHERE " + champ + " LIKE ?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, "%" + valeur + "%");
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    ControleSmsDB sms = new ControleSmsDB();
                    sms.setId(rs.getInt("id"));
                    sms.setNumero(rs.getString("numero"));
                    sms.setMessage(rs.getString("message"));
                    sms.setDateEnvoi(rs.getDate("dateEnvoi"));
                    sms.setStatut(rs.getBoolean("statut"));
                    list.add(sms);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
