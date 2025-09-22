package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;

/**
 * Gestion de l'historique des SMS envoyés
 * 
 * @author LADO
 */
public class HistoriqueSmsDB {
    private int id;
    private int idUser;
    private int idClient;
    private int idFacture;
    private Date dateEnvoie;
    private String telephone;
    private String libelle;

    // Constructeurs
    public HistoriqueSmsDB() {
    }

    public HistoriqueSmsDB(int idUser, int idClient, int idFacture, Date dateEnvoie, String telephone, String libelle) {
        this.idUser = idUser;
        this.idClient = idClient;
        this.idFacture = idFacture;
        this.dateEnvoie = dateEnvoie;
        this.telephone = telephone;
        this.libelle = libelle;
    }

    // Getters et Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public int getIdClient() {
        return idClient;
    }

    public void setIdClient(int idClient) {
        this.idClient = idClient;
    }

    public int getIdFacture() {
        return idFacture;
    }

    public void setIdFacture(int idFacture) {
        this.idFacture = idFacture;
    }

    public Date getDateEnvoie() {
        return dateEnvoie;
    }

    public void setDateEnvoie(Date dateEnvoie) {
        this.dateEnvoie = dateEnvoie;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    // Création d'un historique dans la base
    public boolean create(Connection conn) {
        String sql = "INSERT INTO historiquesms (dateenvoi, idclient, telephone, libelle, iduser, idfacture) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setDate(1, dateEnvoie);
            ps.setInt(2, idClient);
            ps.setString(3, telephone);
            ps.setString(4, libelle);
            ps.setInt(5, idUser);
            ps.setInt(6, idFacture);

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        this.id = rs.getInt(1); // Récupération de l'ID auto-incrémenté
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Récupérer un historique par ID
    public static HistoriqueSmsDB findById(Connection conn, int id) {
        String sql = "SELECT * FROM historiquesms WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    HistoriqueSmsDB h = new HistoriqueSmsDB();
                    h.id = rs.getInt("id");
                    h.idUser = rs.getInt("iduser");
                    h.idClient = rs.getInt("idclient");
                    h.idFacture = rs.getInt("idfacture");
                    h.dateEnvoie = rs.getDate("dateenvoi");
                    h.telephone = rs.getString("telephone");
                    h.libelle = rs.getString("libelle");
                    return h;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Supprimer un historique
    public boolean delete(Connection conn) {
        String sql = "DELETE FROM historiquesms WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public String toString() {
        return "HistoriqueSmsDB{" +
                "id=" + id +
                ", idUser=" + idUser +
                ", idClient=" + idClient +
                ", idFacture=" + idFacture +
                ", dateEnvoie=" + dateEnvoie +
                ", telephone='" + telephone + '\'' +
                ", libelle='" + libelle + '\'' +
                '}';
    }
}
