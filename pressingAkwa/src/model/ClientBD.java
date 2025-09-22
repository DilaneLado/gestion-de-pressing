package model;

import java.sql.*;
import java.util.ArrayList;

public class ClientBD {
    int id;
    String noms;
    String CNI;
    String telephone;
    String Email;
    String DateAjout;

    public ClientBD(int id, String noms, String CNI, String telephone, String Email, String DateAjout) {
        this.id = id;
        this.noms = noms;
        this.CNI = CNI;
        this.telephone = telephone;
        this.Email = Email;
        this.DateAjout = DateAjout;
    }

    public ClientBD(String noms, String CNI, String telephone, String Email, String DateAjout) {
        this.noms = noms;
        this.CNI = CNI;
        this.telephone = telephone;
        this.Email = Email;
        this.DateAjout = DateAjout;
    }

    // -------- GETTERS / SETTERS --------
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNoms() { return noms; }
    public void setNoms(String noms) { this.noms = noms; }

    public String getCNI() { return CNI; }
    public void setCNI(String CNI) { this.CNI = CNI; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getEmail() { return Email; }
    public void setEmail(String Email) { this.Email = Email; }

    public String getDateAjout() { return DateAjout; }
    public void setDateAjout(String DateAjout) { this.DateAjout = DateAjout; }

    @Override
    public String toString() {
        return "Client{" +
                "id=" + id +
                ", noms='" + noms + '\'' +
                ", CNI='" + CNI + '\'' +
                ", telephone='" + telephone + '\'' +
                ", Email='" + Email + '\'' +
                ", DateAjout='" + DateAjout + '\'' +
                '}';
    }

    // ---------- MÉTHODES CRUD ----------

    // CREATE
    public boolean ajouterClient(Connection conn) {
        String sql = "INSERT INTO client (noms, CNI, telephone, Email, DateAjout) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, this.noms);
            pst.setString(2, this.CNI);
            pst.setString(3, this.telephone);
            pst.setString(4, this.Email);
            pst.setString(5, this.DateAjout);
            pst.executeUpdate();

            // Récupérer l’ID généré
            ResultSet rs = pst.getGeneratedKeys();
            if (rs.next()) {
                this.id = rs.getInt(1);
            }
            return true;
        } catch (SQLException e) {
            System.out.println("Erreur insertion client : " + e.getMessage());
            return false;
        }
    }

    // READ (récupérer par id)
    public static ClientBD getClientById(Connection conn, int id) {
        String sql = "SELECT * FROM client WHERE id = ?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, id);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return new ClientBD(
                        rs.getInt("id"),
                        rs.getString("noms"),
                        rs.getString("CNI"),
                        rs.getString("telephone"),
                        rs.getString("Email"),
                        rs.getString("DateAjout")
                );
            }
        } catch (SQLException e) {
            System.out.println("Erreur lecture client : " + e.getMessage());
        }
        return null;
    }

    // READ ALL
    public static ArrayList<ClientBD> getAllClients(Connection conn) {
        ArrayList<ClientBD> liste = new ArrayList<>();
        String sql = "SELECT * FROM client";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                ClientBD c = new ClientBD(
                        rs.getInt("id"),
                        rs.getString("noms"),
                        rs.getString("CNI"),
                        rs.getString("telephone"),
                        rs.getString("Email"),
                        rs.getString("DateAjout")
                );
                liste.add(c);
            }
        } catch (SQLException e) {
            System.out.println("Erreur récupération liste clients : " + e.getMessage());
        }
        return liste;
    }

    // UPDATE
    public boolean modifierClient(Connection conn) {
        String sql = "UPDATE client SET noms=?, CNI=?, telephone=?, Email=?, DateAjout=? WHERE id=?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, this.noms);
            pst.setString(2, this.CNI);
            pst.setString(3, this.telephone);
            pst.setString(4, this.Email);
            pst.setString(5, this.DateAjout);
            pst.setInt(6, this.id);
            pst.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Erreur modification client : " + e.getMessage());
            return false;
        }
    }

    // DELETE
    public static boolean supprimerClient(Connection conn, int id) {
        String sql = "DELETE FROM client WHERE id=?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, id);
            pst.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Erreur suppression client : " + e.getMessage());
            return false;
        }
    }
    
    public static int countClient(Connection conn) {
        String sql = "SELECT COUNT(*) AS total FROM client";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    
    // READ (récupérer par nom)
    public static ClientBD findByName(Connection conn, String nom) {
        String sql = "SELECT * FROM client WHERE noms = ?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, nom);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return new ClientBD(
                        rs.getInt("id"),
                        rs.getString("noms"),
                        rs.getString("CNI"),
                        rs.getString("telephone"),
                        rs.getString("Email"),
                        rs.getString("DateAjout")
                );
            }
        } catch (SQLException e) {
            System.out.println("Erreur recherche client par nom : " + e.getMessage());
        }
        return null; // si aucun client trouvé
    }
    
    public static String findNomClientById(Connection conn, int idClient) {
        String sql = "SELECT noms FROM client WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idClient);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("noms");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }


}
