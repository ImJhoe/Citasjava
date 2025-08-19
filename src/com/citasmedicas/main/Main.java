/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.citasmedicas.main;

/**
 *
 * @author Jhoe
 */
import com.citasmedicas.views.LoginFrame;
import com.citasmedicas.utils.DatabaseUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.*;

public class Main {
    
    public static void main(String[] args) {
        // Configurar Look and Feel sin FlatLaf
        try {
            // Intentar usar Nimbus (más moderno que el default)
            boolean nimbusFound = false;
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    nimbusFound = true;
                    break;
                }
            }
            
            // Si no hay Nimbus, usar el del sistema
            if (!nimbusFound) {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            }
            
        } catch (Exception e) {
            System.err.println("No se pudo establecer el Look and Feel: " + e.getMessage());
        }
        
        // Configuraciones para mejor renderizado
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        
        // Test de conexión
        System.out.println("=== INICIANDO SISTEMA DE CITAS MÉDICAS ===");
        System.out.println("Verificando conexión a base de datos...");
        
        if (!DatabaseUtil.testConnection()) {
            JOptionPane.showMessageDialog(null,
                "Error: No se pudo conectar a la base de datos.\n" +
                "Verifica que XAMPP esté corriendo y MySQL esté iniciado.",
                "Error de Conexión",
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        
        System.out.println("✅ Conexión a base de datos OK");
        
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    showModernSplashScreen();
                    
                    LoginFrame loginFrame = new LoginFrame();
                    loginFrame.setVisible(true);
                    
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(null,
                        "Error al iniciar la aplicación: " + e.getMessage(),
                        "Error Fatal",
                        JOptionPane.ERROR_MESSAGE);
                    System.exit(1);
                }
            }
        });
    }
    
    private static void showModernSplashScreen() {
        JWindow splash = new JWindow();
        splash.setSize(500, 350);
        splash.setLocationRelativeTo(null);
        
        // Panel principal con gradiente
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                // Gradiente moderno
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(74, 144, 226),
                    0, getHeight(), new Color(80, 200, 120)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 60), 2));
        
        // Panel central con contenido
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        
        // Ícono médico (emoji)
        JLabel iconLabel = new JLabel("🏥");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 60));
        gbc.gridx = 0; gbc.gridy = 0; gbc.insets = new Insets(20, 0, 10, 0);
        contentPanel.add(iconLabel, gbc);
        
        // Título principal
        JLabel titleLabel = new JLabel("Sistema de Citas Médicas");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(Color.WHITE);
        gbc.gridy = 1; gbc.insets = new Insets(0, 0, 10, 0);
        contentPanel.add(titleLabel, gbc);
        
        // Subtítulo
        JLabel subtitleLabel = new JLabel("Tecnológico Universitario Cordillera");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitleLabel.setForeground(new Color(230, 230, 230));
        gbc.gridy = 2; gbc.insets = new Insets(0, 0, 20, 0);
        contentPanel.add(subtitleLabel, gbc);
        
        // Barra de progreso moderna
        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setPreferredSize(new Dimension(300, 8));
        progressBar.setBorderPainted(false);
        progressBar.setBackground(new Color(255, 255, 255, 100));
        progressBar.setForeground(Color.WHITE);
        gbc.gridy = 3; gbc.insets = new Insets(0, 0, 20, 0);
        contentPanel.add(progressBar, gbc);
        
        // Texto de carga
        JLabel loadingLabel = new JLabel("Cargando aplicación...");
        loadingLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        loadingLabel.setForeground(Color.WHITE);
        gbc.gridy = 4;
        contentPanel.add(loadingLabel, gbc);
        
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        
        // Versión en la esquina
        JLabel versionLabel = new JLabel("v1.0");
        versionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        versionLabel.setForeground(new Color(200, 200, 200));
        versionLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.add(versionLabel, BorderLayout.SOUTH);
        
        splash.add(mainPanel);
        splash.setVisible(true);
        
        // Mostrar por 3 segundos
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        splash.dispose();
    }
}