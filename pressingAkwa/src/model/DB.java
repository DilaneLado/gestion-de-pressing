package model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DB {
    public Connection Getconnection() {
    Connection conn = null;
    try {
        // Charge explicitement le driver
        Class.forName("com.mysql.cj.jdbc.Driver"); // MySQL 8+

        String url = "jdbc:mysql://localhost:3306/bdpressingakwa?useSSL=false&serverTimezone=UTC";
        String user = "root";
        String password = "";

        conn = DriverManager.getConnection(url, user, password);
        System.out.println("✅ Connexion réussie !");
    } catch (Exception e) {
        System.out.println("❌ Erreur de connexion : " + e.getMessage());
        e.printStackTrace();
    }
    return conn;
}
}
