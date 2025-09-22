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
public class FonctionDB {
    int id ;
    String libelle ;
    double salaireBase ;

    public FonctionDB() {
    }

    public FonctionDB(String libelle, double salaireBase) {
        this.libelle = libelle;
        this.salaireBase = salaireBase;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public double getSalaireBase() {
        return salaireBase;
    }

    public void setSalaireBase(double salaireBase) {
        this.salaireBase = salaireBase;
    }

    @Override
    public String toString() {
        return "Fonction{" + "id=" + id + ", libelle=" + libelle + ", salaireBase=" + salaireBase + '}';
    }
    
    public boolean create(Connection conn) {
        String sql = "INSERT INTO fonction (Libelle,SalaireBase) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, libelle);
            ps.setDouble(2, salaireBase);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
