/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/**
 *
 * @author LADO
 */
public class FactureDB {
    int id ;
    int idClient;
    String dateDepot;
    String dateRetrait;
    String dateSortieFinal;
    String image;
    int idUser;
    String actif ;
    String liver ;
    private String nomClient;

    public FactureDB(int idClient, String dateDepot, String dateRetrait, String dateSortieFinal, String image, int idUser, String actif, String liver) {
        this.idClient = idClient;
        this.dateDepot = dateDepot;
        this.dateRetrait = dateRetrait;
        this.dateSortieFinal = dateSortieFinal;
        this.image = image;
        this.idUser = idUser;
        this.actif = actif;
        this.liver = liver;
    }
    
    public FactureDB() {
        // constructeur vide nécessaire pour read() et autres utilisations
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
    
    

    
    public int getIdClient() {
        return idClient;
    }

    public void setIdClient(int idClient) {
        this.idClient = idClient;
    }

    public String getDateDepot() {
        return dateDepot;
    }

    public void setDateDepot(String dateDepot) {
        this.dateDepot = dateDepot;
    }

    public String getDateRetrait() {
        return dateRetrait;
    }

    public void setDateRetrait(String dateRetrait) {
        this.dateRetrait = dateRetrait;
    }

    public String getDateSortieFinal() {
        return dateSortieFinal;
    }

    public void setDateSortieFinal(String dateSortieFinal) {
        this.dateSortieFinal = dateSortieFinal;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public String getActif() {
        return actif;
    }

    public void setActif(String actif) {
        this.actif = actif;
    }

    public String getLiver() {
        return liver;
    }

    public void setLiver(String liver) {
        this.liver = liver;
    }
    
    public String getNomClient() {
        return nomClient;
    }
    
    public void setNomClient(String nomClient) {
        this.nomClient = nomClient;
    }

    @Override
    public String toString() {
        return "Facture{" + "idClient=" + idClient +
                ", dateDepot=" + dateDepot +
                ", dateRetrait=" + dateRetrait +
                ", dateSortieFinal=" + dateSortieFinal +
                ", image=" + image +
                ", idUser=" + idUser +
                ", actif=" + actif +
                ", liver=" + liver +
                '}';
    }
    
    public int create(Connection conn) {
        String sql = "INSERT INTO facture (Idclient, datedepot, dateretrait, datesortiefinale, image, iduser, Actif, Livrer) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, idClient);
            ps.setString(2, dateDepot);
            ps.setString(3, dateRetrait);
            ps.setString(4, dateSortieFinal);
            ps.setString(5, image);
            ps.setInt(6, idUser);
            ps.setString(7, actif);
            ps.setString(8, liver);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1); // retourne l'ID généré
                    }
                }
            }
            return -1; // pas d'insertion ou pas d'ID généré
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }


    
   public static ArrayList<FactureDB> readAll(Connection conn) {
        ArrayList<FactureDB> factures = new ArrayList<>();
        if (conn == null) {
            System.err.println("⚠️ Connexion nulle dans readAll !");
            return factures;
        }

        String sql = "SELECT * FROM facture";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                FactureDB f = new FactureDB();
                f.id = rs.getInt("id");
                f.setIdClient(rs.getInt("idClient"));
                f.setDateDepot(rs.getString("dateDepot"));
                f.setDateRetrait(rs.getString("dateRetrait"));
                f.setDateSortieFinal(rs.getString("datesortiefinale"));
                f.setImage(rs.getString("image"));
                f.setIdUser(rs.getInt("idUser"));
                f.setActif(rs.getString("actif"));
                f.setLiver(rs.getString("Livrer"));
                factures.add(f);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return factures;
    }



    
    public boolean update(Connection conn) {
        String sql = "UPDATE facture SET idClient=?, dateDepot=?, dateRetrait=?, dateSortieFinal=?, image=?, idUser=?, actif=?, liver=? WHERE id =?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idClient);
            ps.setString(2, dateDepot);
            ps.setString(3, dateRetrait);
            ps.setString(4, dateSortieFinal);
            ps.setString(5, image);
            ps.setInt(6, idUser);
            ps.setString(7, actif);
            ps.setString(8, liver);
            ps.setInt(9, id );
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean delete(Connection conn) {
        String sql = "DELETE FROM facture WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public static FactureDB findById(Connection conn, int id) {
        String sql = "SELECT idClient, dateDepot, dateRetrait, image, idUser, actif, Livrer FROM facture WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                FactureDB f = new FactureDB();
                f.setId(id);
                f.setIdClient(rs.getInt("idClient"));
                f.setDateDepot(rs.getString("dateDepot"));
                f.setDateRetrait(rs.getString("dateRetrait"));
                f.setImage(rs.getString("image"));
                f.setIdUser(rs.getInt("idUser"));
                f.setActif(rs.getString("actif"));
                f.setLiver(rs.getString("Livrer"));
                return f;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }



    
    
    
    
}
