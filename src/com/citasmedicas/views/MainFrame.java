package com.citasmedicas.views;

import com.citasmedicas.services.AuthService;
import com.citasmedicas.models.Usuario;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainFrame extends JFrame {
    private Usuario currentUser;
    private JLabel welcomeLabel;
    private JPanel contentPanel;
    private JPanel sidebarPanel;
    
    public MainFrame() {
        this.currentUser = AuthService.getCurrentUser();
        initializeComponents();
        setupLayout();
        setupSidebar();
        
        setTitle("Sistema de Citas Médicas - " + currentUser.getRol());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
    }
    
    private void initializeComponents() {
        // Header con gradiente
        welcomeLabel = new JLabel("Bienvenido, " + currentUser.getNombreCompleto());
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        
        // Panel de contenido principal
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(new Color(248, 249, 250));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Panel de bienvenida inicial mejorado
        showWelcomePanel();
        
        // Sidebar moderno
        sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setBackground(new Color(52, 58, 64));
        sidebarPanel.setPreferredSize(new Dimension(280, 0));
        sidebarPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Header con gradiente
        JPanel headerPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(74, 144, 226),
                    getWidth(), 0, new Color(80, 200, 120)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        headerPanel.setPreferredSize(new Dimension(0, 70));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        // Título y info del usuario
        JPanel userInfoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        userInfoPanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel("Sistema de Citas Médicas");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        
        JLabel roleLabel = new JLabel("• " + currentUser.getRol());
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        roleLabel.setForeground(new Color(230, 230, 230));
        roleLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        
        userInfoPanel.add(titleLabel);
        userInfoPanel.add(roleLabel);
        
        // Botón de logout moderno
        JButton logoutButton = createModernButton("Cerrar Sesión", new Color(220, 53, 69));
        logoutButton.addActionListener(e -> logout());
        
        headerPanel.add(userInfoPanel, BorderLayout.WEST);
        headerPanel.add(welcomeLabel, BorderLayout.CENTER);
        headerPanel.add(logoutButton, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);
        add(sidebarPanel, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
    }
    
    private void setupSidebar() {
        // Logo/Icono del sistema con imagen de respaldo
        JPanel logoPanel = new JPanel(new FlowLayout());
        logoPanel.setOpaque(false);
        logoPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));
        
        // Crear un panel circular para el logo
        JPanel logoCircle = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Círculo de fondo
                g2d.setColor(new Color(74, 144, 226));
                g2d.fillOval(0, 0, 60, 60);
                
                // Texto del logo
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 20));
                FontMetrics fm = g2d.getFontMetrics();
                String text = "CM";
                int x = (60 - fm.stringWidth(text)) / 2;
                int y = (60 + fm.getAscent()) / 2;
                g2d.drawString(text, x, y);
            }
        };
        logoCircle.setPreferredSize(new Dimension(60, 60));
        logoCircle.setOpaque(false);
        logoPanel.add(logoCircle);
        
        sidebarPanel.add(logoPanel);
        
        // Menú de navegación
        addSidebarSection("PACIENTES");
        
        if (!"Medico".equals(currentUser.getRol())) {
            addSidebarItem("■ Consultar Historial", e -> showHistorialFrame());
        }
        
        addSidebarSection("CITAS MÉDICAS");
        addSidebarItem("♦ Buscar por Especialidad", e -> showCitasFrame());
        addSidebarItem("♦ Consultar por Fechas", e -> showCitasFechasFrame());
        
        addSidebarSection("CONFIGURACIÓN");
        addSidebarItem("♦ Cambiar Contraseña", e -> showChangePasswordDialog());
        addSidebarItem("i Acerca del Sistema", e -> showAboutDialog());
        
        // Espaciador
        sidebarPanel.add(Box.createVerticalGlue());
        
        // Info del usuario en la parte inferior
        JPanel userPanel = new JPanel();
        userPanel.setOpaque(false);
        userPanel.setLayout(new BoxLayout(userPanel, BoxLayout.Y_AXIS));
        userPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(80, 80, 80)),
            BorderFactory.createEmptyBorder(20, 20, 0, 20)
        ));
        
        JLabel userNameLabel = new JLabel(currentUser.getNombreCompleto());
        userNameLabel.setForeground(Color.WHITE);
        userNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        userNameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel userRoleLabel = new JLabel(currentUser.getRol());
        userRoleLabel.setForeground(new Color(180, 180, 180));
        userRoleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userRoleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        userPanel.add(userNameLabel);
        userPanel.add(Box.createVerticalStrut(5));
        userPanel.add(userRoleLabel);
        
        sidebarPanel.add(userPanel);
    }
    
    private void addSidebarSection(String title) {
        JLabel sectionLabel = new JLabel(title);
        sectionLabel.setForeground(new Color(150, 150, 150));
        sectionLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        sectionLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        sidebarPanel.add(sectionLabel);
    }
    
    private void addSidebarItem(String text, ActionListener action) {
        JButton item = new JButton(text);
        item.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        item.setForeground(Color.WHITE);
        item.setBackground(new Color(52, 58, 64));
        item.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        item.setHorizontalAlignment(SwingConstants.LEFT);
        item.setBorderPainted(false);
        item.setFocusPainted(false);
        item.setCursor(new Cursor(Cursor.HAND_CURSOR));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        
        // Efecto hover mejorado
        item.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                item.setBackground(new Color(74, 144, 226));
                item.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 3, 0, 0, Color.WHITE),
                    BorderFactory.createEmptyBorder(15, 17, 15, 20)
                ));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                item.setBackground(new Color(52, 58, 64));
                item.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
            }
        });
        
        item.addActionListener(action);
        sidebarPanel.add(item);
        sidebarPanel.add(Box.createVerticalStrut(2));
    }
    
    private JButton createModernButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 35));
        
        // Efecto hover con transición suave
        Color originalColor = color;
        Color hoverColor = new Color(
            Math.max(0, color.getRed() - 20),
            Math.max(0, color.getGreen() - 20),
            Math.max(0, color.getBlue() - 20)
        );
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(hoverColor);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(originalColor);
            }
        });
        
        return button;
    }
    
    private void showWelcomePanel() {
        contentPanel.removeAll();
        
        JPanel welcomePanel = new JPanel(new GridBagLayout());
        welcomePanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        
        // Card de bienvenida con sombra
        JPanel welcomeCard = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Sombra
                g2d.setColor(new Color(0, 0, 0, 20));
                g2d.fillRoundRect(2, 2, getWidth() - 2, getHeight() - 2, 15, 15);
                
                // Fondo principal
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 2, 15, 15);
            }
        };
        welcomeCard.setOpaque(false);
        welcomeCard.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        welcomeCard.setPreferredSize(new Dimension(700, 450));
        
        GridBagConstraints cardGbc = new GridBagConstraints();
        cardGbc.anchor = GridBagConstraints.CENTER;
        
        // Icono de bienvenida mejorado
        JPanel iconPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Círculo de fondo con gradiente
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(74, 144, 226),
                    getWidth(), getHeight(), new Color(80, 200, 120)
                );
                g2d.setPaint(gradient);
                g2d.fillOval(10, 10, 100, 100);
                
                // Texto del icono
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 48));
                FontMetrics fm = g2d.getFontMetrics();
                String text = "✓";
                int x = (120 - fm.stringWidth(text)) / 2;
                int y = (120 + fm.getAscent()) / 2;
                g2d.drawString(text, x, y);
            }
        };
        iconPanel.setPreferredSize(new Dimension(120, 120));
        iconPanel.setOpaque(false);
        cardGbc.gridx = 0; cardGbc.gridy = 0; cardGbc.insets = new Insets(0, 0, 30, 0);
        welcomeCard.add(iconPanel, cardGbc);
        
        // Mensaje de bienvenida
        JLabel welcomeMsg = new JLabel("¡Bienvenido, " + currentUser.getNombres() + "!");
        welcomeMsg.setFont(new Font("Segoe UI", Font.BOLD, 32));
        welcomeMsg.setForeground(new Color(52, 58, 64));
        cardGbc.gridy = 1; cardGbc.insets = new Insets(0, 0, 15, 0);
        welcomeCard.add(welcomeMsg, cardGbc);
        
        // Descripción
        JLabel descMsg = new JLabel("<html><center>Utiliza el menú lateral para navegar<br/>por las diferentes funcionalidades del sistema</center></html>");
        descMsg.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        descMsg.setForeground(new Color(108, 117, 125));
        descMsg.setHorizontalAlignment(SwingConstants.CENTER);
        cardGbc.gridy = 2; cardGbc.insets = new Insets(0, 0, 40, 0);
        welcomeCard.add(descMsg, cardGbc);
        
        // Botones de acceso rápido
        JPanel quickActionsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        quickActionsPanel.setOpaque(false);
        
        if (!"Medico".equals(currentUser.getRol())) {
            JButton historialBtn = createActionButton("Historial", new Color(74, 144, 226), "■");
            historialBtn.addActionListener(e -> showHistorialFrame());
            quickActionsPanel.add(historialBtn);
        }
        
        JButton citasBtn = createActionButton("Buscar Citas", new Color(80, 200, 120), "♦");
        citasBtn.addActionListener(e -> showCitasFrame());
        quickActionsPanel.add(citasBtn);
        
        JButton fechasBtn = createActionButton("Por Fechas", new Color(255, 193, 7), "◆");
        fechasBtn.addActionListener(e -> showCitasFechasFrame());
        quickActionsPanel.add(fechasBtn);
        
        cardGbc.gridy = 3;
        welcomeCard.add(quickActionsPanel, cardGbc);
        
        gbc.gridx = 0; gbc.gridy = 0;
        welcomePanel.add(welcomeCard, gbc);
        
        contentPanel.add(welcomePanel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private JButton createActionButton(String text, Color color, String icon) {
        JButton button = new JButton("<html><center>" + icon + "<br/>" + text + "</center></html>");
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 60));
        
        Color hoverColor = new Color(
            Math.max(0, color.getRed() - 20),
            Math.max(0, color.getGreen() - 20),
            Math.max(0, color.getBlue() - 20)
        );
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(hoverColor);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });
        
        return button;
    }
    
    private void showChangePasswordDialog() {
    JDialog dialog = new JDialog(this, "Cambiar Contraseña", true);
    dialog.setSize(480, 420);
    dialog.setLocationRelativeTo(this);
    dialog.setResizable(false);
    
    JPanel mainPanel = new JPanel(new BorderLayout());
    mainPanel.setBackground(Color.WHITE);
    mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 25, 30));
    
    // Panel de título mejorado
    JPanel titlePanel = new JPanel(new BorderLayout());
    titlePanel.setBackground(Color.WHITE);
    titlePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 25, 0));
    
    // Contenedor del icono y título
    JPanel titleContentPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    titleContentPanel.setBackground(Color.WHITE);
    
    // Icono con mejor diseño
    JLabel titleIcon = new JLabel() {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Círculo de fondo
            g2d.setColor(new Color(74, 144, 226));
            g2d.fillOval(0, 0, 35, 35);
            
            // Icono de candado
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 16));
            FontMetrics fm = g2d.getFontMetrics();
            String text = "🔒";
            int x = (35 - fm.stringWidth(text)) / 2;
            int y = (35 + fm.getAscent()) / 2;
            g2d.drawString(text, x, y);
        }
    };
    titleIcon.setPreferredSize(new Dimension(35, 35));
    
    JLabel titleLabel = new JLabel("Cambiar Contraseña");
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
    titleLabel.setForeground(new Color(52, 58, 64));
    titleLabel.setBorder(BorderFactory.createEmptyBorder(5, 15, 0, 0));
    
    titleContentPanel.add(titleIcon);
    titleContentPanel.add(titleLabel);
    titlePanel.add(titleContentPanel, BorderLayout.WEST);
    
    // Línea separadora
    JPanel separatorPanel = new JPanel();
    separatorPanel.setBackground(new Color(230, 230, 230));
    separatorPanel.setPreferredSize(new Dimension(0, 1));
    titlePanel.add(separatorPanel, BorderLayout.SOUTH);
    
    mainPanel.add(titlePanel, BorderLayout.NORTH);
    
    // Panel del formulario con mejor espaciado
    JPanel formPanel = new JPanel();
    formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
    formPanel.setBackground(Color.WHITE);
    formPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
    
    // Campos de contraseña
    JPasswordField currentPasswordField = new JPasswordField();
    JPasswordField newPasswordField = new JPasswordField();
    JPasswordField confirmPasswordField = new JPasswordField();
    
    // Crear y agregar cada campo con su etiqueta
    formPanel.add(createPasswordFieldGroup("Contraseña actual:", currentPasswordField));
    formPanel.add(Box.createVerticalStrut(20));
    formPanel.add(createPasswordFieldGroup("Nueva contraseña:", newPasswordField));
    formPanel.add(Box.createVerticalStrut(20));
    formPanel.add(createPasswordFieldGroup("Confirmar contraseña:", confirmPasswordField));
    
    mainPanel.add(formPanel, BorderLayout.CENTER);
    
    // Panel de botones mejorado
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
    buttonPanel.setBackground(Color.WHITE);
    buttonPanel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(230, 230, 230)),
        BorderFactory.createEmptyBorder(20, 0, 0, 0)
    ));
    
    JButton cancelButton = createModernButton("Cancelar", new Color(108, 117, 125));
    JButton changeButton = createModernButton("Cambiar", new Color(40, 167, 69));
    
    // Espaciado entre botones
    buttonPanel.add(cancelButton);
    buttonPanel.add(Box.createHorizontalStrut(10));
    buttonPanel.add(changeButton);
    
    // Lógica de los botones
    changeButton.addActionListener(new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            String current = new String(currentPasswordField.getPassword());
            String newPass = new String(newPasswordField.getPassword());
            String confirm = new String(confirmPasswordField.getPassword());
            
            if (current.isEmpty() || newPass.isEmpty() || confirm.isEmpty()) {
                showMessage(dialog, "Complete todos los campos", "Campos requeridos", 
                          JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            if (newPass.length() < 6) {
                showMessage(dialog, "La nueva contraseña debe tener al menos 6 caracteres", 
                          "Contraseña muy corta", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            if (!newPass.equals(confirm)) {
                showMessage(dialog, "Las contraseñas no coinciden", 
                          "Error de confirmación", JOptionPane.ERROR_MESSAGE);
                confirmPasswordField.setText("");
                confirmPasswordField.requestFocus();
                return;
            }
            
            if (AuthService.changePassword(current, newPass)) {
                showMessage(dialog, "Contraseña cambiada exitosamente", 
                          "Éxito", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
            } else {
                showMessage(dialog, "La contraseña actual es incorrecta", 
                          "Error de autenticación", JOptionPane.ERROR_MESSAGE);
                currentPasswordField.setText("");
                currentPasswordField.requestFocus();
            }
        }
    });
    
    cancelButton.addActionListener(e -> dialog.dispose());
    
    // Permitir Enter para confirmar
    dialog.getRootPane().setDefaultButton(changeButton);
    
    mainPanel.add(buttonPanel, BorderLayout.SOUTH);
    dialog.add(mainPanel);
    dialog.setVisible(true);
}

// Método auxiliar para crear grupos de campo + etiqueta
private JPanel createPasswordFieldGroup(String labelText, JPasswordField field) {
    JPanel group = new JPanel();
    group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));
    group.setBackground(Color.WHITE);
    group.setAlignmentX(Component.LEFT_ALIGNMENT);
    
    // Etiqueta
    JLabel label = new JLabel(labelText);
    label.setFont(new Font("Segoe UI", Font.BOLD, 14));
    label.setForeground(new Color(60, 60, 60));
    label.setAlignmentX(Component.LEFT_ALIGNMENT);
    
    // Campo de texto con mejor estilo
    field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    field.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
        BorderFactory.createEmptyBorder(12, 15, 12, 15)
    ));
    field.setPreferredSize(new Dimension(0, 45));
    field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
    field.setAlignmentX(Component.LEFT_ALIGNMENT);
    
    // Efectos de focus
    field.addFocusListener(new java.awt.event.FocusAdapter() {
        @Override
        public void focusGained(java.awt.event.FocusEvent evt) {
            field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(74, 144, 226), 2, true),
                BorderFactory.createEmptyBorder(11, 14, 11, 14)
            ));
        }
        
        @Override
        public void focusLost(java.awt.event.FocusEvent evt) {
            field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
            ));
        }
    });
    
    group.add(label);
    group.add(Box.createVerticalStrut(8));
    group.add(field);
    
    return group;
}

// Método auxiliar para mostrar mensajes con mejor estilo
private void showMessage(JDialog parent, String message, String title, int messageType) {
    JOptionPane optionPane = new JOptionPane(message, messageType);
    optionPane.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    
    JDialog dialog = optionPane.createDialog(parent, title);
    dialog.setVisible(true);
}
    
    private void showHistorialFrame() {
        contentPanel.removeAll();
        contentPanel.add(new HistorialPanel(), BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void showCitasFrame() {
        contentPanel.removeAll();
        contentPanel.add(new CitasFrame(), BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void showCitasFechasFrame() {
        contentPanel.removeAll();
        contentPanel.add(new CitasFechasFrame(), BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void showAboutDialog() {
        JDialog dialog = new JDialog(this, "Acerca del Sistema", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Icono y título
        JPanel headerPanel = new JPanel(new FlowLayout());
        headerPanel.setBackground(Color.WHITE);
        
        JLabel iconLabel = new JLabel("i");
        iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        iconLabel.setForeground(new Color(74, 144, 226));
        
        headerPanel.add(iconLabel);
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Información del sistema
        JTextArea infoArea = new JTextArea(
            "Sistema de Citas Médicas v1.0\n\n" +
            "Desarrollado para el Tecnológico Universitario Cordillera\n" +
            "Cliente Java - Conexión directa a MySQL\n\n" +
            "Usuario actual: " + currentUser.getNombreCompleto() + "\n" +
            "Rol: " + currentUser.getRol() + "\n\n" +
            "© 2024 - Todos los derechos reservados"
        );
        infoArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        infoArea.setEditable(false);
        infoArea.setBackground(Color.WHITE);
        infoArea.setForeground(new Color(60, 60, 60));
        infoArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        mainPanel.add(new JScrollPane(infoArea), BorderLayout.CENTER);
        
        // Botón cerrar
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(Color.WHITE);
        JButton closeButton = createModernButton("Cerrar", new Color(74, 144, 226));
        closeButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(closeButton);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Está seguro que desea cerrar sesión?",
            "Confirmar Cierre de Sesión",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            AuthService.logout();
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}