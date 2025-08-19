package com.citasmedicas.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

public class DatabaseUtil {
    private static Connection connection = null;
    
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                // Cargar el driver MySQL
                Class.forName("com.mysql.cj.jdbc.Driver");
                
                // Conexión ultra-simple
                connection = DriverManager.getConnection(
                    Constants.DB_URL, 
                    Constants.DB_USER, 
                    Constants.DB_PASSWORD
                );
                
                System.out.println("✅ Conexión exitosa a MySQL: " + Constants.DB_NAME);
                return connection;
            }
            
            return connection;
            
        } catch (ClassNotFoundException e) {
            System.err.println("❌ MySQL Driver no encontrado");
            e.printStackTrace();
            return null;
            
        } catch (SQLException e) {
            System.err.println("❌ Error de conexión a MySQL: " + e.getMessage());
            return null;
        }
    }
    
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                connection = null;
                System.out.println("🔌 Conexión MySQL cerrada");
            }
        } catch (SQLException e) {
            System.err.println("Error al cerrar conexión: " + e.getMessage());
        }
    }
    
    public static boolean testConnection() {
        try {
            Connection conn = getConnection();
            if (conn != null && !conn.isClosed()) {
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT 1 as test");
                if (rs.next() && rs.getInt("test") == 1) {
                    System.out.println("✅ Test de conexión exitoso");
                    return true;
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Test de conexión falló: " + e.getMessage());
        }
        return false;
    }
    
    public static void printDatabaseInfo() {
        try {
            Connection conn = getConnection();
            if (conn != null) {
                Statement stmt = conn.createStatement();
                
                ResultSet rs = stmt.executeQuery("SELECT VERSION() as version");
                if (rs.next()) {
                    System.out.println("📊 MySQL Version: " + rs.getString("version"));
                }
                
                rs = stmt.executeQuery("SELECT COUNT(*) as total FROM usuarios");
                if (rs.next()) {
                    System.out.println("👥 Total usuarios: " + rs.getInt("total"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error obteniendo info de BD: " + e.getMessage());
        }
    }
}