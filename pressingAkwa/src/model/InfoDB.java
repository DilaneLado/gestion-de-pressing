/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 *
 * @author LADO
 */
public class InfoDB {
    int id ;
    String nomEntreprise ;
    String Activiter ;
    String lieu ;
    String Adresse ;
    String telephone ;
    String region ;

    public InfoDB() {
    }

    public InfoDB(String nomEntreprise, String Activiter, String lieu, String Adresse, String telephone, String region) {
        this.nomEntreprise = nomEntreprise;
        this.Activiter = Activiter;
        this.lieu = lieu;
        this.Adresse = Adresse;
        this.telephone = telephone;
        this.region = region;
    }

    public String getNomEntreprise() {
        return nomEntreprise;
    }

    public void setNomEntreprise(String nomEntreprise) {
        this.nomEntreprise = nomEntreprise;
    }

    public String getActiviter() {
        return Activiter;
    }

    public void setActiviter(String Activiter) {
        this.Activiter = Activiter;
    }

    public String getLieu() {
        return lieu;
    }

    public void setLieu(String lieu) {
        this.lieu = lieu;
    }

    public String getAdresse() {
        return Adresse;
    }

    public void setAdresse(String Adresse) {
        this.Adresse = Adresse;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }
    
    public boolean create(Connection conn) {
        String sql = "INSERT INTO info (NomEntreprise,Activite,LieuDit,Adresse,Telephone,region) VALUES (?,?,?,?,? ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nomEntreprise);
            ps.setString(2, Activiter);
            ps.setString(3, lieu);
            ps.setString(4, Adresse);
            ps.setString(5, telephone);
            ps.setString(6, region);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
