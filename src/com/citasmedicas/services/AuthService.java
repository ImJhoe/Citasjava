/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.citasmedicas.services;

/**
 *
 * @author Jhoe
 */
import com.citasmedicas.models.Usuario;
import javax.swing.JOptionPane;

public class AuthService {
    private static Usuario currentUser;
    
    public static boolean login(String username, String password) {
        try {
            Usuario usuario = DatabaseService.login(username, password);
            
            if (usuario != null) {
                currentUser = usuario;
                return true;
            } else {
                JOptionPane.showMessageDialog(null, 
                    "Credenciales incorrectas", 
                    "Error de Login", 
                    JOptionPane.ERROR_MESSAGE);
                return false;
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, 
                "Error de conexión: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
    
    public static boolean changePassword(String currentPassword, String newPassword) {
        if (currentUser == null) return false;
        
        boolean success = DatabaseService.changePassword(currentUser.getUsername(), newPassword);
        
        if (success) {
            JOptionPane.showMessageDialog(null, 
                "Contraseña cambiada exitosamente", 
                "Éxito", 
                JOptionPane.INFORMATION_MESSAGE);
        }
        
        return success;
    }
    
    public static Usuario getCurrentUser() {
        return currentUser;
    }
    
    public static void logout() {
        currentUser = null;
    }
    
    public static boolean isLoggedIn() {
        return currentUser != null;
    }
}
