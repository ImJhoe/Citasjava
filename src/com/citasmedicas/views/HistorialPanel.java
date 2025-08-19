package com.citasmedicas.views;

import com.citasmedicas.services.DatabaseService;
import com.citasmedicas.models.Historial;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class HistorialPanel extends JPanel {
    private JTextField cedulaField;
    private JButton buscarButton;
    private JButton limpiarButton;
    private JTable historialTable;
    private DefaultTableModel tableModel;
    private JLabel statusLabel;
    private JLabel resultCountLabel;
    private JProgressBar progressBar;
    
    public HistorialPanel() {
        initializeComponents();
        setupLayout();
        setupEvents();
    }
    
    private void initializeComponents() {
        setBackground(new Color(248, 249, 250));
        
        // Campo de búsqueda moderno con validación visual
        cedulaField = new JTextField(15);
        cedulaField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cedulaField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        cedulaField.setPreferredSize(new Dimension(200, 45));
        
        // Placeholder para el campo
        cedulaField.setForeground(Color.GRAY);
        cedulaField.setText("Ej: 1234567890");
        cedulaField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (cedulaField.getText().equals("Ej: 1234567890")) {
                    cedulaField.setText("");
                    cedulaField.setForeground(Color.BLACK);
                }
                cedulaField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(74, 144, 226), 2),
                    BorderFactory.createEmptyBorder(11, 14, 11, 14)
                ));
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (cedulaField.getText().isEmpty()) {
                    cedulaField.setText("Ej: 1234567890");
                    cedulaField.setForeground(Color.GRAY);
                }
                cedulaField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                    BorderFactory.createEmptyBorder(12, 15, 12, 15)
                ));
            }
        });
        
        // Botón de búsqueda moderno
        buscarButton = createStyledButton("♦ Buscar Historial", new Color(74, 144, 226));
        buscarButton.setPreferredSize(new Dimension(160, 45));
        
        // Botón limpiar
        limpiarButton = createStyledButton("✕ Limpiar", new Color(108, 117, 125));
        limpiarButton.setPreferredSize(new Dimension(100, 45));
        
        // Labels de estado
        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        resultCountLabel = new JLabel(" ");
        resultCountLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        resultCountLabel.setForeground(new Color(108, 117, 125));
        
        // Barra de progreso
        progressBar = new JProgressBar();
        progressBar.setVisible(false);
        progressBar.setStringPainted(true);
        progressBar.setString("Cargando historial...");
        progressBar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        progressBar.setForeground(new Color(74, 144, 226));
        
        // Tabla moderna con iconos seguros
        String[] columnNames = {"Fecha", "Médico", "Especialidad", "Diagnóstico", "Tratamiento", "Observaciones"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        historialTable = new JTable(tableModel);
        setupModernTable(historialTable);
    }
    
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Efecto hover mejorado
        Color hoverColor = new Color(
            Math.max(0, color.getRed() - 25),
            Math.max(0, color.getGreen() - 25),
            Math.max(0, color.getBlue() - 25)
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
    
    private void setupModernTable(JTable table) {
        // Configuración general
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(45);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(235, 235, 235));
        table.setSelectionBackground(new Color(74, 144, 226, 40));
        table.setSelectionForeground(Color.BLACK);
        table.setIntercellSpacing(new Dimension(0, 1));
        
        // Header moderno con gradiente
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(52, 58, 64));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 50));
        header.setBorder(BorderFactory.createEmptyBorder());
        header.setReorderingAllowed(false);
        
        // Renderer personalizado para celdas con mejor formato
        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                // Colores alternados mejorados
                if (!isSelected) {
                    if (row % 2 == 0) {
                        c.setBackground(Color.WHITE);
                    } else {
                        c.setBackground(new Color(248, 249, 250));
                    }
                } else {
                    c.setBackground(new Color(74, 144, 226, 40));
                }
                
                // Padding y alineación
                setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
                
                // Alineación específica por columna
                if (column == 0) { // Fecha
                    setHorizontalAlignment(SwingConstants.CENTER);
                    setFont(new Font("Segoe UI", Font.BOLD, 12));
                } else if (column == 1 || column == 2) { // Médico y Especialidad
                    setHorizontalAlignment(SwingConstants.LEFT);
                    setFont(new Font("Segoe UI", Font.PLAIN, 12));
                } else { // Diagnóstico, Tratamiento, Observaciones
                    setHorizontalAlignment(SwingConstants.LEFT);
                    setFont(new Font("Segoe UI", Font.PLAIN, 12));
                }
                
                // Truncar texto largo con tooltip
                if (value != null && value.toString().length() > 50) {
                    String fullText = value.toString();
                    setText(fullText.substring(0, 47) + "...");
                    setToolTipText(fullText);
                } else {
                    setToolTipText(null);
                }
                
                return c;
            }
        };
        
        // Aplicar renderer a todas las columnas
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }
        
        // Ajustar anchos de columnas proporcionalmente
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.getColumnModel().getColumn(0).setPreferredWidth(100);  // Fecha
        table.getColumnModel().getColumn(1).setPreferredWidth(140);  // Médico
        table.getColumnModel().getColumn(2).setPreferredWidth(120);  // Especialidad
        table.getColumnModel().getColumn(3).setPreferredWidth(180);  // Diagnóstico
        table.getColumnModel().getColumn(4).setPreferredWidth(180);  // Tratamiento
        table.getColumnModel().getColumn(5).setPreferredWidth(200);  // Observaciones
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout(0, 20));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        
        // Panel superior - Card de búsqueda con sombra
        JPanel searchCard = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Sombra suave
                g2d.setColor(new Color(0, 0, 0, 10));
                g2d.fillRoundRect(2, 2, getWidth() - 2, getHeight() - 2, 12, 12);
                
                // Fondo blanco
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 2, 12, 12);
            }
        };
        searchCard.setOpaque(false);
        searchCard.setLayout(new GridBagLayout());
        searchCard.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        GridBagConstraints gbc = new GridBagConstraints();
        
        // Título con icono
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titlePanel.setOpaque(false);
        
        JLabel titleIcon = new JLabel("■");
        titleIcon.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleIcon.setForeground(new Color(74, 144, 226));
        
        JLabel titleLabel = new JLabel("Consultar Historial Clínico");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(52, 58, 64));
        
        titlePanel.add(titleIcon);
        titlePanel.add(Box.createHorizontalStrut(10));
        titlePanel.add(titleLabel);
        
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 4;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 0, 25, 0);
        searchCard.add(titlePanel, gbc);
        
        // Formulario de búsqueda
        gbc.gridwidth = 1; gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 0, 15);
        
        JLabel cedulaLabel = new JLabel("Cédula del Paciente:");
        cedulaLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        cedulaLabel.setForeground(new Color(60, 60, 60));
        gbc.gridx = 0;
        searchCard.add(cedulaLabel, gbc);
        
        gbc.gridx = 1;
        searchCard.add(cedulaField, gbc);
        
        gbc.gridx = 2;
        searchCard.add(buscarButton, gbc);
        
        gbc.gridx = 3; gbc.insets = new Insets(0, 0, 0, 0);
        searchCard.add(limpiarButton, gbc);
        
        // Panel de estado y progreso
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setOpaque(false);
        statusPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        
        JPanel statusLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        statusLeft.setOpaque(false);
        statusLeft.add(statusLabel);
        
        JPanel statusRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        statusRight.setOpaque(false);
        statusRight.add(resultCountLabel);
        
        statusPanel.add(statusLeft, BorderLayout.WEST);
        statusPanel.add(statusRight, BorderLayout.EAST);
        statusPanel.add(progressBar, BorderLayout.SOUTH);
        
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        searchCard.add(statusPanel, gbc);
        
        add(searchCard, BorderLayout.NORTH);
        
        // Panel central - Tabla con diseño moderno
        JPanel tableContainer = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Sombra
                g2d.setColor(new Color(0, 0, 0, 10));
                g2d.fillRoundRect(2, 2, getWidth() - 2, getHeight() - 2, 12, 12);
                
                // Fondo
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 2, 12, 12);
            }
        };
        tableContainer.setOpaque(false);
        
        // Header de la tabla
        JPanel tableHeaderPanel = new JPanel(new BorderLayout());
        tableHeaderPanel.setOpaque(false);
        tableHeaderPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 0, 25));
        
        JLabel tableTitle = new JLabel("♦ Resultados del Historial");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        tableTitle.setForeground(new Color(52, 58, 64));
        tableHeaderPanel.add(tableTitle, BorderLayout.WEST);
        
        tableContainer.add(tableHeaderPanel, BorderLayout.NORTH);
        
        // Scroll pane con tabla
        JScrollPane scrollPane = new JScrollPane(historialTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(15, 25, 25, 25));
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBackground(Color.WHITE);
        
        // Personalizar scrollbars
        scrollPane.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(200, 200, 200);
                this.trackColor = new Color(245, 245, 245);
            }
        });
        
        tableContainer.add(scrollPane, BorderLayout.CENTER);
        add(tableContainer, BorderLayout.CENTER);
        
        // Panel inferior - Información y ayuda
        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setOpaque(false);
        infoPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        
        JLabel infoLabel = new JLabel("● Ingrese la cédula del paciente (10 dígitos) para consultar su historial médico completo");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        infoLabel.setForeground(new Color(108, 117, 125));
        
        JLabel tipLabel = new JLabel("Tip: Puede hacer doble clic en las celdas para ver el contenido completo");
        tipLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        tipLabel.setForeground(new Color(150, 150, 150));
        
        infoPanel.add(infoLabel, BorderLayout.WEST);
        infoPanel.add(tipLabel, BorderLayout.EAST);
        
        add(infoPanel, BorderLayout.SOUTH);
    }
    
    private void setupEvents() {
        buscarButton.addActionListener(e -> buscarHistorial());
        
        limpiarButton.addActionListener(e -> {
            cedulaField.setText("Ej: 1234567890");
            cedulaField.setForeground(Color.GRAY);
            tableModel.setRowCount(0);
            statusLabel.setText(" ");
            resultCountLabel.setText(" ");
            progressBar.setVisible(false);
        });
        
        cedulaField.addActionListener(e -> buscarHistorial());
        
        // Validación en tiempo real
        cedulaField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                char c = evt.getKeyChar();
                if (!Character.isDigit(c) && c != '\b') {
                    evt.consume();
                }
                if (cedulaField.getText().length() >= 10 && c != '\b') {
                    evt.consume();
                }
            }
        });
        
        // Doble clic en tabla para ver detalles
        historialTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int row = historialTable.getSelectedRow();
                    if (row >= 0) {
                        showHistorialDetails(row);
                    }
                }
            }
        });
    }
    
    private void buscarHistorial() {
        String cedula = cedulaField.getText().trim();
        
        if (cedula.isEmpty() || cedula.equals("Ej: 1234567890")) {
            showMessage("⚠ Ingrese una cédula válida", new Color(255, 193, 7));
            cedulaField.requestFocus();
            return;
        }
        
        // Validación de cédula ecuatoriana
        if (!isValidCedula(cedula)) {
            showMessage("✕ La cédula debe tener exactamente 10 dígitos", new Color(220, 53, 69));
            cedulaField.requestFocus();
            return;
        }
        
        // Preparar UI para búsqueda
        tableModel.setRowCount(0);
        resultCountLabel.setText("");
        progressBar.setVisible(true);
        progressBar.setIndeterminate(true);
        showMessage("♦ Buscando historial médico...", new Color(74, 144, 226));
        buscarButton.setEnabled(false);
        
        SwingWorker<List<Historial>, Void> worker = new SwingWorker<List<Historial>, Void>() {
            @Override
            protected List<Historial> doInBackground() throws Exception {
                Thread.sleep(500); // Simular tiempo de búsqueda
                return DatabaseService.buscarHistorialPorCedula(cedula);
            }
            
            @Override
            protected void done() {
                try {
                    List<Historial> historiales = get();
                    progressBar.setVisible(false);
                    
                    if (historiales.isEmpty()) {
                        showMessage("○ No se encontró historial para la cédula: " + cedula, new Color(255, 193, 7));
                        resultCountLabel.setText("");
                        
                        // Mostrar mensaje en la tabla
                        Object[] emptyRow = {"Sin datos", "Sin datos", "Sin datos", "No se encontraron registros", "Sin datos", "Sin datos"};
                        tableModel.addRow(emptyRow);
                    } else {
                        // Cargar datos con animación suave
                        loadHistorialWithAnimation(historiales);
                        showMessage("✓ Historial cargado exitosamente", new Color(40, 167, 69));
                        resultCountLabel.setText("● " + historiales.size() + " registro(s) encontrado(s)");
                    }
                    
                } catch (Exception ex) {
                    progressBar.setVisible(false);
                    showMessage("✕ Error al consultar: " + ex.getMessage(), new Color(220, 53, 69));
                    resultCountLabel.setText("");
                } finally {
                    buscarButton.setEnabled(true);
                }
            }
        };
        
        worker.execute();
    }
    
    private void loadHistorialWithAnimation(List<Historial> historiales) {
        Timer timer = new Timer(100, null);
        final int[] currentRow = {0};
        
        timer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (currentRow[0] < historiales.size()) {
                    Historial historial = historiales.get(currentRow[0]);
                    
                    Object[] row = {
                        formatDate(historial.getFecha()),
                        formatText(historial.getNombreDoctor(), "No especificado"),
                        formatText(historial.getEspecialidad(), "General"),
                        formatText(historial.getDiagnostico(), "Sin diagnóstico"),
                        formatText(historial.getTratamiento(), "Sin tratamiento"),
                        formatText(historial.getObservaciones(), "Sin observaciones")
                    };
                    tableModel.addRow(row);
                    currentRow[0]++;
                    
                    // Scroll automático a la nueva fila
                    int lastRow = historialTable.getRowCount() - 1;
                    historialTable.scrollRectToVisible(historialTable.getCellRect(lastRow, 0, true));
                } else {
                    timer.stop();
                }
            }
        });
        timer.start();
    }
    
    private void showHistorialDetails(int row) {
        if (row < 0 || row >= historialTable.getRowCount()) return;
        
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Detalles del Historial", true);
        dialog.setSize(600, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(true);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Título
        JLabel titleLabel = new JLabel("♦ Detalle del Registro Médico");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(new Color(52, 58, 64));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        // Contenido
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(Color.WHITE);
        
        String[] labels = {"Fecha:", "Médico:", "Especialidad:", "Diagnóstico:", "Tratamiento:", "Observaciones:"};
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 0, 8, 15);
        gbc.anchor = GridBagConstraints.NORTHWEST;
        
        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i;
            gbc.weightx = 0;
            JLabel label = new JLabel(labels[i]);
            label.setFont(new Font("Segoe UI", Font.BOLD, 14));
            contentPanel.add(label, gbc);
            
            gbc.gridx = 1;
            gbc.weightx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            
            Object value = historialTable.getValueAt(row, i);
            JTextArea textArea = new JTextArea(value != null ? value.toString() : "");
            textArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            textArea.setEditable(false);
            textArea.setLineWrap(true);
            textArea.setWrapStyleWord(true);
            textArea.setBackground(new Color(248, 249, 250));
            textArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
            
            if (i >= 3) { // Para campos largos
                JScrollPane scroll = new JScrollPane(textArea);
                scroll.setPreferredSize(new Dimension(300, 80));
                scroll.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
                contentPanel.add(scroll, gbc);
            } else {
                contentPanel.add(textArea, gbc);
            }
        }
        
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(new JScrollPane(contentPanel), BorderLayout.CENTER);
        
        // Botón cerrar
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);
        JButton closeButton = createStyledButton("Cerrar", new Color(108, 117, 125));
        closeButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(closeButton);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    private boolean isValidCedula(String cedula) {
        return cedula != null && cedula.matches("\\d{10}");
    }
    
    private String formatText(String text, String defaultValue) {
        return (text != null && !text.trim().isEmpty()) ? text.trim() : defaultValue;
    }
    
    private void showMessage(String message, Color color) {
        statusLabel.setText(message);
        statusLabel.setForeground(color);
    }
    
    private String formatDate(String date) {
        if (date == null || date.trim().isEmpty()) return "Sin fecha";
        try {
            if (date.contains(" ")) {
                String[] parts = date.split(" ");
                return parts[0]; // Solo mostrar la fecha, sin hora
            }
            return date;
        } catch (Exception e) {
            return date;
        }
    }
}