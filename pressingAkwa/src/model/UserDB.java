package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDB {
    private int id;
    private String nom;
    private String login;
    private String password;
    private String telephone;
    private String mail;
    private boolean actif;
    private String numCNI;

    // --- Constructeurs ---
    public UserDB() {}

    public UserDB(String nom, String login, String password, String telephone, String mail, boolean actif, String numCNI) {
        this.nom = nom;
        this.login = login;
        this.password = password;
        this.telephone = telephone;
        this.mail = mail;
        this.actif = actif;
        this.numCNI = numCNI;
    }

    // --- Getters & Setters ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getMail() { return mail; }
    public void setMail(String mail) { this.mail = mail; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    public String getNumCNI() { return numCNI; }
    public void setNumCNI(String numCNI) { this.numCNI = numCNI; }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", login='" + login + '\'' +
                ", password='" + password + '\'' +
                ", telephone='" + telephone + '\'' +
                ", mail='" + mail + '\'' +
                ", actif=" + actif +
                ", numCNI='" + numCNI + '\'' +
                '}';
    }

    // --- CRUD ---
    public boolean create(Connection conn) {
        String sql = "INSERT INTO user (nom, login, password, telephone, mail, actif, numCNI) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, nom);
            pst.setString(2, login);
            pst.setString(3, password);
            pst.setString(4, telephone);
            pst.setString(5, mail);
            pst.setBoolean(6, actif);
            pst.setString(7, numCNI);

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

    public static List<UserDB> findAll(Connection conn) {
        List<UserDB> list = new ArrayList<>();
        String sql = "SELECT * FROM user";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                UserDB u = new UserDB();
                u.setId(rs.getInt("id"));
                u.setNom(rs.getString("nom"));
                u.setLogin(rs.getString("login"));
                u.setPassword(rs.getString("password"));
                u.setTelephone(rs.getString("telephone"));
                u.setMail(rs.getString("mail"));
                u.setActif(rs.getBoolean("actif"));
                u.setNumCNI(rs.getString("numCNI"));
                list.add(u);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static UserDB findByLogin(Connection conn, String login) {
        String sql = "SELECT * FROM user WHERE login = ?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, login);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    UserDB u = new UserDB();
                    u.setId(rs.getInt("id"));
                    u.setNom(rs.getString("nom"));
                    u.setLogin(rs.getString("login"));
                    u.setPassword(rs.getString("password"));
                    u.setTelephone(rs.getString("telephone"));
                    u.setMail(rs.getString("mail"));
                    u.setActif(rs.getBoolean("actif"));
                    u.setNumCNI(rs.getString("numCNI"));
                    return u;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean update(Connection conn) {
        String sql = "UPDATE user SET nom=?, login=?, password=?, telephone=?, mail=?, actif=?, numCNI=? WHERE id=?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, nom);
            pst.setString(2, login);
            pst.setString(3, password);
            pst.setString(4, telephone);
            pst.setString(5, mail);
            pst.setBoolean(6, actif);
            pst.setString(7, numCNI);
            pst.setInt(8, id);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(Connection conn) {
        String sql = "DELETE FROM user WHERE id=?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, id);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
