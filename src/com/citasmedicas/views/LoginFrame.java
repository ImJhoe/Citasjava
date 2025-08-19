package com.citasmedicas.views;

import com.citasmedicas.services.AuthService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JLabel statusLabel;
    private JPanel leftPanel;
    
    public LoginFrame() {
        initializeComponents();
        setupLayout();
        setupEvents();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Sistema de Citas Médicas - Iniciar Sesión");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setResizable(false);
    }
    
    private void initializeComponents() {
        // Campos con estilo moderno
        usernameField = new JTextField(20);
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        usernameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        usernameField.setPreferredSize(new Dimension(280, 40));
        
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        passwordField.setPreferredSize(new Dimension(280, 40));
        
        // Botón moderno
        loginButton = new JButton("Iniciar Sesión");
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginButton.setBackground(new Color(74, 144, 226));
        loginButton.setForeground(Color.WHITE);
        loginButton.setBorderPainted(false);
        loginButton.setFocusPainted(false);
        loginButton.setPreferredSize(new Dimension(280, 45));
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Efecto hover para el botón
        loginButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(new Color(54, 124, 206));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(new Color(74, 144, 226));
            }
        });
        
        statusLabel = new JLabel(" ");
        statusLabel.setForeground(Color.RED);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Panel izquierdo con imagen/gradiente
        leftPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(74, 144, 226),
                    getWidth(), getHeight(), new Color(80, 200, 120)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        leftPanel.setLayout(new GridBagLayout());
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);
        
        // Panel izquierdo con información
        GridBagConstraints gbc = new GridBagConstraints();
        
        JLabel welcomeLabel = new JLabel("Bienvenido");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        welcomeLabel.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 0; gbc.insets = new Insets(0, 0, 10, 0);
        leftPanel.add(welcomeLabel, gbc);
        
        JLabel descLabel = new JLabel("<html><center>Sistema integral de<br>gestión de citas médicas</center></html>");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        descLabel.setForeground(new Color(230, 230, 230));
        gbc.gridy = 1; gbc.insets = new Insets(0, 0, 30, 0);
        leftPanel.add(descLabel, gbc);
        
        JLabel iconLabel = new JLabel("🏥");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 80));
        gbc.gridy = 2;
        leftPanel.add(iconLabel, gbc);
        
        leftPanel.setPreferredSize(new Dimension(300, 500));
        add(leftPanel, BorderLayout.WEST);
        
        // Panel derecho con formulario - Layout mejorado
        JPanel rightPanel = new JPanel();
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setLayout(new GridBagLayout());
        rightPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        
        GridBagConstraints rightGbc = new GridBagConstraints();
        rightGbc.fill = GridBagConstraints.HORIZONTAL;
        rightGbc.anchor = GridBagConstraints.CENTER;
        
        // Título del formulario
        JLabel formTitle = new JLabel("Iniciar Sesión");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        formTitle.setForeground(new Color(60, 60, 60));
        formTitle.setHorizontalAlignment(SwingConstants.CENTER);
        rightGbc.gridx = 0; rightGbc.gridy = 0; rightGbc.gridwidth = 1;
        rightGbc.insets = new Insets(0, 0, 40, 0);
        rightPanel.add(formTitle, rightGbc);
        
        // Contenedor para los campos del formulario
        JPanel formContainer = new JPanel(new GridBagLayout());
        formContainer.setBackground(Color.WHITE);
        GridBagConstraints formGbc = new GridBagConstraints();
        formGbc.fill = GridBagConstraints.HORIZONTAL;
        formGbc.anchor = GridBagConstraints.WEST;
        
        // Label Usuario
        JLabel userLabel = new JLabel("Usuario:");
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        userLabel.setForeground(new Color(60, 60, 60));
        formGbc.gridx = 0; formGbc.gridy = 0;
        formGbc.insets = new Insets(0, 0, 8, 0);
        formGbc.weightx = 1.0;
        formContainer.add(userLabel, formGbc);
        
        // Campo Usuario
        formGbc.gridy = 1;
        formGbc.insets = new Insets(0, 0, 20, 0);
        formContainer.add(usernameField, formGbc);
        
        // Label Contraseña
        JLabel passLabel = new JLabel("Contraseña:");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        passLabel.setForeground(new Color(60, 60, 60));
        formGbc.gridy = 2;
        formGbc.insets = new Insets(0, 0, 8, 0);
        formContainer.add(passLabel, formGbc);
        
        // Campo Contraseña
        formGbc.gridy = 3;
        formGbc.insets = new Insets(0, 0, 25, 0);
        formContainer.add(passwordField, formGbc);
        
        // Botón
        formGbc.gridy = 4;
        formGbc.insets = new Insets(0, 0, 15, 0);
        formContainer.add(loginButton, formGbc);
        
        // Status
        formGbc.gridy = 5;
        formGbc.insets = new Insets(0, 0, 0, 0);
        statusLabel.setPreferredSize(new Dimension(280, 20));
        formContainer.add(statusLabel, formGbc);
        
        // Agregar el contenedor del formulario al panel derecho
        rightGbc.gridy = 1;
        rightGbc.insets = new Insets(0, 0, 30, 0);
        rightPanel.add(formContainer, rightGbc);
        
        // Usuarios de prueba
        JLabel helpLabel = new JLabel("");
        helpLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        helpLabel.setForeground(new Color(120, 120, 120));
        helpLabel.setHorizontalAlignment(SwingConstants.CENTER);
        rightGbc.gridy = 2;
        rightGbc.insets = new Insets(0, 0, 0, 0);
        rightPanel.add(helpLabel, rightGbc);
        
        add(rightPanel, BorderLayout.CENTER);
    }
    
    private void setupEvents() {
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performLogin();
            }
        });
        
        usernameField.addActionListener(e -> passwordField.requestFocus());
        passwordField.addActionListener(e -> performLogin());
        
        // Mejorar la experiencia del usuario con focus listeners
        usernameField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                usernameField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(74, 144, 226), 2),
                    BorderFactory.createEmptyBorder(9, 14, 9, 14)
                ));
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                usernameField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                    BorderFactory.createEmptyBorder(10, 15, 10, 15)
                ));
            }
        });
        
        passwordField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                passwordField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(74, 144, 226), 2),
                    BorderFactory.createEmptyBorder(9, 14, 9, 14)
                ));
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                passwordField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                    BorderFactory.createEmptyBorder(10, 15, 10, 15)
                ));
            }
        });
    }
    
    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty()) {
            statusLabel.setText("Ingrese el nombre de usuario");
            statusLabel.setForeground(new Color(220, 53, 69));
            usernameField.requestFocus();
            return;
        }
        
        if (password.isEmpty()) {
            statusLabel.setText("Ingrese la contraseña");
            statusLabel.setForeground(new Color(220, 53, 69));
            passwordField.requestFocus();
            return;
        }
        
        // Mostrar loading
        loginButton.setText("Conectando...");
        loginButton.setEnabled(false);
        statusLabel.setText("Verificando credenciales...");
        statusLabel.setForeground(new Color(74, 144, 226));
        
        SwingWorker<Boolean, Void> loginWorker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return AuthService.login(username, password);
            }
            
            @Override
            protected void done() {
                try {
                    boolean success = get();
                    if (success) {
                        dispose();
                        new MainFrame().setVisible(true);
                    } else {
                        statusLabel.setText("Credenciales incorrectas");
                        statusLabel.setForeground(new Color(220, 53, 69));
                        passwordField.setText("");
                        passwordField.requestFocus();
                    }
                } catch (Exception ex) {
                    statusLabel.setText("Error de conexión");
                    statusLabel.setForeground(new Color(220, 53, 69));
                } finally {
                    loginButton.setText("Iniciar Sesión");
                    loginButton.setEnabled(true);
                }
            }
        };
        
        loginWorker.execute();
    }
}