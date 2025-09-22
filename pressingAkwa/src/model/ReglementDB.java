package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReglementDB {
    private int id;
    private int idFacture;
    private double montant;
    private double reste;
    private boolean actif;
    private Date dateVersement;
    
    private String nomClient;

    public ReglementDB() {
    }

    public ReglementDB(int id, int idFacture, double montant, double reste, boolean actif, Date dateVersement) {
        this.id = id;
        this.idFacture = idFacture;
        this.montant = montant;
        this.reste = reste;
        this.actif = actif;
        this.dateVersement = dateVersement;
    }

    public ReglementDB(int idFacture, double montant, double reste, boolean actif, Date dateVersement) {
        this.idFacture = idFacture;
        this.montant = montant;
        this.reste = reste;
        this.actif = actif;
        this.dateVersement = dateVersement;
    }

    // =================== Getters & Setters ===================
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdFacture() { return idFacture; }
    public void setIdFacture(int idFacture) { this.idFacture = idFacture; }

    public double getMontant() { return montant; }
    public void setMontant(double montant) { this.montant = montant; }

    public double getReste() { return reste; }
    public void setReste(double reste) { this.reste = reste; }

    public boolean getActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    public Date getDateVersement() { return dateVersement; }
    public void setDateVersement(Date dateVersement) { this.dateVersement = dateVersement; }

    @Override
    public String toString() {
        return "Reglement{" +
                "id=" + id +
                ", idFacture=" + idFacture +
                ", montant=" + montant +
                ", reste=" + reste +
                ", actif='" + actif + '\'' +
                ", dateVersement=" + dateVersement +
                '}';
    }

    // =================== CRUD ===================

    // CREATE
    public boolean create(Connection conn) {
        String sql = "INSERT INTO reglement (idfacture, montant, reste, actif, dateversement) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, idFacture);
            ps.setDouble(2, montant);
            ps.setDouble(3, reste);
            ps.setBoolean(4, actif);
            ps.setDate(5, dateVersement);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        this.id = rs.getInt(1); // récupérer l'id auto-généré
                    }
                }
            }
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // READ by ID
    public static ReglementDB findById(Connection conn, int id) {
        String sql = "SELECT * FROM reglement WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new ReglementDB(
                        rs.getInt("id"),
                        rs.getInt("idfacture"),
                        rs.getDouble("montant"),
                        rs.getDouble("reste"),
                        rs.getBoolean("actif"),
                        rs.getDate("dateversement")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // READ ALL
    public static List<ReglementDB> findAll(Connection conn) {
        List<ReglementDB> reglements = new ArrayList<>();
        String sql = "SELECT * FROM reglement";
        try (Statement st = conn.createStatement()) {
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                reglements.add(new ReglementDB(
                        rs.getInt("id"),
                        rs.getInt("idfacture"),
                        rs.getDouble("montant"),
                        rs.getDouble("reste"),
                        rs.getBoolean("actif"),
                        rs.getDate("dateversement")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return reglements;
    }

    // UPDATE
    public boolean update(Connection conn) {
        String sql = "UPDATE reglement SET idfacture=?, montant=?, reste=?, actif=?, dateversement=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idFacture);
            ps.setDouble(2, montant);
            ps.setDouble(3, reste);
            ps.setBoolean(4, actif);
            ps.setDate(5, dateVersement);
            ps.setInt(6, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // DELETE
    public boolean delete(Connection conn) {
        String sql = "DELETE FROM reglement WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public String getNomClient() {
        return nomClient;
    }

    public void setNomClient(String nomClient) {
        this.nomClient = nomClient;
    }
    
    
    
    public static ArrayList<ReglementDB> search(Connection conn, String facture, String client) {
        ArrayList<ReglementDB> list = new ArrayList<>();
        try {
            String sql = "SELECT r.*, c.noms AS clientNom " +
                         "FROM reglement r " +
                         "JOIN facture f ON r.idfacture = f.id " +   // correction ici
                         "JOIN client c ON f.idclient = c.id " +
                         "WHERE 1=1 ";

            if (facture != null && !facture.isEmpty()) {
                sql += " AND f.id LIKE ?";
            }
            if (client != null && !client.isEmpty()) {
                sql += " AND c.noms LIKE ?";
            }

            PreparedStatement ps = conn.prepareStatement(sql);

            int index = 1;
            if (facture != null && !facture.isEmpty()) ps.setString(index++, "%" + facture + "%");
            if (client != null && !client.isEmpty()) ps.setString(index++, "%" + client + "%");

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ReglementDB r = new ReglementDB(
                        rs.getInt("id"),
                        rs.getInt("idfacture"),
                        rs.getDouble("montant"),
                        rs.getDouble("reste"),
                        rs.getBoolean("actif"),
                        rs.getDate("dateversement")
                );
                r.setNomClient(rs.getString("clientNom")); // récupère le nom du client
                list.add(r);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }


}
