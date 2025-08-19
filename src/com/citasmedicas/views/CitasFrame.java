package com.citasmedicas.views;

import com.citasmedicas.services.DatabaseService;
import com.citasmedicas.services.AuthService;
import com.citasmedicas.models.Cita;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class CitasFrame extends JPanel {
    private JComboBox<ComboItem> especialidadCombo;
    private JComboBox<ComboItem> medicoCombo;
    private JButton buscarButton;
    private JButton cargarDatosButton;
    private JTable citasTable;
    private DefaultTableModel tableModel;
    private JLabel statusLabel;
    private JLabel resultCountLabel;
    
    // Colores del tema
    private static final Color PRIMARY_COLOR = new Color(52, 152, 219);
    private static final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private static final Color WARNING_COLOR = new Color(241, 196, 15);
    private static final Color DANGER_COLOR = new Color(231, 76, 60);
    private static final Color SECONDARY_COLOR = new Color(149, 165, 166);
    private static final Color BACKGROUND_COLOR = new Color(250, 251, 252);
    private static final Color CARD_COLOR = Color.WHITE;
    private static final Color TEXT_COLOR = new Color(44, 62, 80);
    private static final Color BORDER_COLOR = new Color(223, 230, 233);
    
    public CitasFrame() {
        initializeComponents();
        setupLayout();
        setupEvents();
        cargarDatosIniciales();
    }
    
    private void initializeComponents() {
        setBackground(BACKGROUND_COLOR);
        
        // ComboBoxes con diseño mejorado
        especialidadCombo = createModernComboBox();
        medicoCombo = createModernComboBox();
        
        // Agregar opciones por defecto
        especialidadCombo.addItem(new ComboItem(0, "🏥 Todas las especialidades"));
        medicoCombo.addItem(new ComboItem(0, "👨‍⚕️ Todos los médicos"));
        
        // Botones con mejor diseño
        buscarButton = createModernButton("🔍 Buscar Citas", PRIMARY_COLOR, Color.WHITE);
        cargarDatosButton = createModernButton("🔄 Recargar", SECONDARY_COLOR, Color.WHITE);
        
        // Labels de estado
        statusLabel = createStatusLabel();
        resultCountLabel = createResultCountLabel();
        
        // Configurar tabla
        setupTable();
    }
    
    private JComboBox<ComboItem> createModernComboBox() {
        JComboBox<ComboItem> combo = new JComboBox<ComboItem>();
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        combo.setPreferredSize(new Dimension(220, 38));
        combo.setMaximumSize(new Dimension(220, 38));
        combo.setBackground(CARD_COLOR);
        combo.setForeground(TEXT_COLOR);
        combo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        
        // Personalizar el renderer
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
                
                if (isSelected) {
                    setBackground(PRIMARY_COLOR);
                    setForeground(Color.WHITE);
                } else {
                    setBackground(CARD_COLOR);
                    setForeground(TEXT_COLOR);
                }
                return c;
            }
        });
        
        return combo;
    }
    
    private JButton createModernButton(String text, Color bgColor, Color textColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(textColor);
        button.setBackground(bgColor);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(150, 38));
        button.setMaximumSize(new Dimension(150, 38));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        
        // Efecto hover mejorado
        Color originalColor = bgColor;
        Color hoverColor = bgColor.darker();
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(hoverColor);
                button.repaint();
            }
            
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(originalColor);
                button.repaint();
            }
            
            @Override
            public void mousePressed(java.awt.event.MouseEvent evt) {
                button.setBackground(hoverColor.darker());
            }
            
            @Override
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                button.setBackground(hoverColor);
            }
        });
        
        return button;
    }
    
    private JLabel createStatusLabel() {
        JLabel label = new JLabel("Listo para buscar");
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(SECONDARY_COLOR);
        return label;
    }
    
    private JLabel createResultCountLabel() {
        JLabel label = new JLabel("");
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(PRIMARY_COLOR);
        return label;
    }
    
    private void setupTable() {
        String[] columnNames = {"📅 Fecha/Hora", "👤 Paciente", "🆔 Cédula", "👨‍⚕️ Médico", 
                               "🏥 Especialidad", "🏢 Sucursal", "📋 Tipo", "⚡ Estado"};
        
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        citasTable = new JTable(tableModel);
        setupModernTable(citasTable);
    }
    
    private void setupModernTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(45);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BORDER_COLOR);
        table.setSelectionBackground(PRIMARY_COLOR.brighter());
        table.setSelectionForeground(Color.WHITE);
        table.setBackground(CARD_COLOR);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        
        // Header moderno
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(TEXT_COLOR);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 48));
        header.setBorder(BorderFactory.createEmptyBorder());
        header.setReorderingAllowed(false);
        
        // Renderer personalizado
        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                // Alternar colores de filas
                if (!isSelected) {
                    if (row % 2 == 0) {
                        c.setBackground(CARD_COLOR);
                    } else {
                        c.setBackground(BACKGROUND_COLOR);
                    }
                    
                    // Colorear según el estado (columna 7)
                    if (column == 7 && value != null) {
                        String estado = value.toString().toLowerCase();
                        if (estado.contains("pendiente")) {
                            setForeground(WARNING_COLOR);
                        } else if (estado.contains("completada") || estado.contains("confirmada")) {
                            setForeground(SUCCESS_COLOR);
                        } else if (estado.contains("cancelada")) {
                            setForeground(DANGER_COLOR);
                        } else {
                            setForeground(TEXT_COLOR);
                        }
                    } else {
                        setForeground(TEXT_COLOR);
                    }
                }
                
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                    BorderFactory.createEmptyBorder(12, 15, 12, 15)
                ));
                
                // Centrar algunas columnas
                if (column == 2 || column == 6 || column == 7) { // Cédula, Tipo, Estado
                    setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }
                
                return c;
            }
        };
        
        // Aplicar renderer a todas las columnas
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }
        
        // Ajustar anchos de columna proporcionalmente
        table.getColumnModel().getColumn(0).setPreferredWidth(140);  // Fecha
        table.getColumnModel().getColumn(1).setPreferredWidth(160);  // Paciente
        table.getColumnModel().getColumn(2).setPreferredWidth(100);  // Cédula
        table.getColumnModel().getColumn(3).setPreferredWidth(160);  // Médico
        table.getColumnModel().getColumn(4).setPreferredWidth(140);  // Especialidad
        table.getColumnModel().getColumn(5).setPreferredWidth(130);  // Sucursal
        table.getColumnModel().getColumn(6).setPreferredWidth(100);  // Tipo
        table.getColumnModel().getColumn(7).setPreferredWidth(110);  // Estado
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout(0, 15));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        
        // Panel superior - Filtros
        JPanel topPanel = createFiltersPanel();
        add(topPanel, BorderLayout.NORTH);
        
        // Panel central - Tabla
        JPanel centerPanel = createTablePanel();
        add(centerPanel, BorderLayout.CENTER);
        
        // Panel inferior - Información
        JPanel bottomPanel = createInfoPanel();
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createFiltersPanel() {
        JPanel mainCard = new JPanel();
        mainCard.setBackground(CARD_COLOR);
        mainCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(25, 30, 25, 30)
        ));
        mainCard.setLayout(new BorderLayout(0, 20));
        
        // Título
        JLabel titleLabel = new JLabel("🔍 Búsqueda de Citas Médicas");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setHorizontalAlignment(SwingConstants.LEFT);
        
        // Panel de filtros
        JPanel filtersPanel = new JPanel();
        filtersPanel.setOpaque(false);
        filtersPanel.setLayout(new BoxLayout(filtersPanel, BoxLayout.Y_AXIS));
        
        // Fila de combos
        JPanel combosPanel = new JPanel();
        combosPanel.setOpaque(false);
        combosPanel.setLayout(new BoxLayout(combosPanel, BoxLayout.X_AXIS));
        
        // Especialidad
        JPanel espPanel = new JPanel();
        espPanel.setOpaque(false);
        espPanel.setLayout(new BoxLayout(espPanel, BoxLayout.Y_AXIS));
        
        JLabel espLabel = new JLabel("Especialidad:");
        espLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        espLabel.setForeground(TEXT_COLOR);
        espLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        especialidadCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        espPanel.add(espLabel);
        espPanel.add(Box.createVerticalStrut(8));
        espPanel.add(especialidadCombo);
        
        // Médico
        JPanel medPanel = new JPanel();
        medPanel.setOpaque(false);
        medPanel.setLayout(new BoxLayout(medPanel, BoxLayout.Y_AXIS));
        
        JLabel medLabel = new JLabel("Médico:");
        medLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        medLabel.setForeground(TEXT_COLOR);
        medLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        medicoCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        medPanel.add(medLabel);
        medPanel.add(Box.createVerticalStrut(8));
        medPanel.add(medicoCombo);
        
        combosPanel.add(espPanel);
        combosPanel.add(Box.createHorizontalStrut(30));
        combosPanel.add(medPanel);
        combosPanel.add(Box.createHorizontalGlue());
        
        // Panel de botones y estado
        JPanel actionsPanel = new JPanel();
        actionsPanel.setOpaque(false);
        actionsPanel.setLayout(new BoxLayout(actionsPanel, BoxLayout.X_AXIS));
        
        actionsPanel.add(buscarButton);
        actionsPanel.add(Box.createHorizontalStrut(15));
        actionsPanel.add(cargarDatosButton);
        actionsPanel.add(Box.createHorizontalStrut(25));
        actionsPanel.add(statusLabel);
        actionsPanel.add(Box.createHorizontalStrut(15));
        actionsPanel.add(resultCountLabel);
        actionsPanel.add(Box.createHorizontalGlue());
        
        filtersPanel.add(combosPanel);
        filtersPanel.add(Box.createVerticalStrut(20));
        filtersPanel.add(actionsPanel);
        
        mainCard.add(titleLabel, BorderLayout.NORTH);
        mainCard.add(filtersPanel, BorderLayout.CENTER);
        
        return mainCard;
    }
    
    private JPanel createTablePanel() {
        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(CARD_COLOR);
        tableCard.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        
        // Título de la tabla
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(BACKGROUND_COLOR);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(18, 25, 18, 25));
        
        JLabel tableTitle = new JLabel("📊 Resultados de Búsqueda");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        tableTitle.setForeground(TEXT_COLOR);
        titlePanel.add(tableTitle);
        
        // Scroll pane
        JScrollPane scrollPane = new JScrollPane(citasTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(CARD_COLOR);
        scrollPane.setBackground(CARD_COLOR);
        
        // Personalizar scrollbars
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(16);
        
        tableCard.add(titlePanel, BorderLayout.NORTH);
        tableCard.add(scrollPane, BorderLayout.CENTER);
        
        return tableCard;
    }
    
    private JPanel createInfoPanel() {
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        infoPanel.setOpaque(false);
        
        JLabel infoLabel = new JLabel("💡 Tip: Seleccione filtros específicos y presione 'Buscar Citas'. Los estados se identifican por colores.");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        infoLabel.setForeground(SECONDARY_COLOR);
        infoPanel.add(infoLabel);
        
        return infoPanel;
    }
    
    private void setupEvents() {
        buscarButton.addActionListener(e -> buscarCitas());
        cargarDatosButton.addActionListener(e -> cargarDatosIniciales());
    }
    
    private void cargarDatosIniciales() {
        cargarDatosButton.setEnabled(false);
        actualizarEstado("📥 Cargando datos...", PRIMARY_COLOR);
        
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                cargarEspecialidades();
                cargarMedicos();
                return null;
            }
            
            @Override
            protected void done() {
                cargarDatosButton.setEnabled(true);
                actualizarEstado("✅ Datos cargados correctamente", SUCCESS_COLOR);
            }
        };
        
        worker.execute();
    }
    
    private void actualizarEstado(String mensaje, Color color) {
        statusLabel.setText(mensaje);
        statusLabel.setForeground(color);
    }
    
    private void cargarEspecialidades() {
        try {
            List<String[]> especialidades = DatabaseService.obtenerEspecialidades();
            
            SwingUtilities.invokeLater(() -> {
                ComboItem defaultItem = (ComboItem) especialidadCombo.getItemAt(0);
                especialidadCombo.removeAllItems();
                especialidadCombo.addItem(defaultItem);
                
                for (String[] esp : especialidades) {
                    especialidadCombo.addItem(new ComboItem(
                        Integer.parseInt(esp[0]),
                        "🏥 " + esp[1]
                    ));
                }
            });
        } catch (Exception e) {
            SwingUtilities.invokeLater(() -> 
                actualizarEstado("❌ Error cargando especialidades: " + e.getMessage(), DANGER_COLOR)
            );
        }
    }
    
    private void cargarMedicos() {
        try {
            List<String[]> medicos = DatabaseService.obtenerMedicos();
            
            SwingUtilities.invokeLater(() -> {
                ComboItem defaultItem = (ComboItem) medicoCombo.getItemAt(0);
                medicoCombo.removeAllItems();
                medicoCombo.addItem(defaultItem);
                
                for (String[] med : medicos) {
                    medicoCombo.addItem(new ComboItem(
                        Integer.parseInt(med[0]),
                        "👨‍⚕️ " + med[1] + " (" + med[2] + ")"
                    ));
                }
            });
        } catch (Exception e) {
            SwingUtilities.invokeLater(() -> 
                actualizarEstado("❌ Error cargando médicos: " + e.getMessage(), DANGER_COLOR)
            );
        }
    }
    
    private void buscarCitas() {
        ComboItem especialidadSeleccionada = (ComboItem) especialidadCombo.getSelectedItem();
        ComboItem medicoSeleccionado = (ComboItem) medicoCombo.getSelectedItem();
        
        Integer idEspecialidad = (especialidadSeleccionada != null && especialidadSeleccionada.getId() > 0) ? 
                                especialidadSeleccionada.getId() : null;
        Integer idMedico = (medicoSeleccionado != null && medicoSeleccionado.getId() > 0) ? 
                          medicoSeleccionado.getId() : null;
        
        if (idEspecialidad == null && idMedico == null) {
            actualizarEstado("⚠️ Seleccione al menos una especialidad o un médico", WARNING_COLOR);
            return;
        }
        
        // Preparar búsqueda
        final Integer idEspecialidadFinal = idEspecialidad;
        final Integer idMedicoFinal = idMedico;
        final String rolUsuario = AuthService.getCurrentUser().getRol();
        final int idUsuarioLogueado = AuthService.getCurrentUser().getId();
        
        // Limpiar resultados previos
        tableModel.setRowCount(0);
        resultCountLabel.setText("");
        actualizarEstado("🔍 Buscando citas...", PRIMARY_COLOR);
        buscarButton.setEnabled(false);
        buscarButton.setText("Buscando...");
        
        SwingWorker<List<Cita>, Void> worker = new SwingWorker<List<Cita>, Void>() {
            @Override
            protected List<Cita> doInBackground() throws Exception {
                return DatabaseService.buscarCitasPorEspecialidadYMedico(
                    idEspecialidadFinal, idMedicoFinal, rolUsuario, idUsuarioLogueado);
            }
            
            @Override
            protected void done() {
                try {
                    List<Cita> citas = get();
                    
                    if (citas.isEmpty()) {
                        actualizarEstado("📭 No se encontraron citas con los filtros seleccionados", WARNING_COLOR);
                        resultCountLabel.setText("");
                    } else {
                        // Cargar resultados
                        for (Cita cita : citas) {
                            Object[] row = {
                                formatDateTime(cita.getFechaHora()),
                                cita.getNombrePaciente() != null ? cita.getNombrePaciente() : "No especificado",
                                cita.getCedulaPaciente() != null ? cita.getCedulaPaciente() : "N/A",
                                cita.getNombreDoctor() != null ? cita.getNombreDoctor() : "No asignado",
                                cita.getNombreEspecialidad() != null ? cita.getNombreEspecialidad() : "General",
                                cita.getNombreSucursal() != null ? cita.getNombreSucursal() : "N/A",
                                cita.getNombreTipo() != null ? cita.getNombreTipo() : "Regular",
                                formatEstado(cita.getEstado())
                            };
                            tableModel.addRow(row);
                        }
                        
                        actualizarEstado("✅ Búsqueda completada exitosamente", SUCCESS_COLOR);
                        resultCountLabel.setText("📊 " + citas.size() + " cita(s) encontrada(s)");
                    }
                    
                } catch (Exception ex) {
                    actualizarEstado("❌ Error en la búsqueda: " + ex.getMessage(), DANGER_COLOR);
                    resultCountLabel.setText("");
                } finally {
                    buscarButton.setEnabled(true);
                    buscarButton.setText("🔍 Buscar Citas");
                }
            }
        };
        
        worker.execute();
    }
    
    private String formatDateTime(String dateTime) {
        if (dateTime == null) return "Sin fecha";
        try {
            return dateTime.replace(" ", "\n");
        } catch (Exception e) {
            return dateTime;
        }
    }
    
    private String formatEstado(String estado) {
        if (estado == null) return "Sin estado";
        
        switch (estado.toLowerCase()) {
            case "pendiente":
                return "⏳ Pendiente";
            case "confirmada":
                return "✅ Confirmada";
            case "completada":
                return "✅ Completada";
            case "cancelada":
                return "❌ Cancelada";
            default:
                return "⚪ " + estado;
        }
    }
    
    // Clase ComboItem
    private static class ComboItem {
        private int id;
        private String nombre;
        
        public ComboItem(int id, String nombre) {
            this.id = id;
            this.nombre = nombre;
        }
        
        public int getId() { 
            return id; 
        }
        
        public String getNombre() { 
            return nombre; 
        }
        
        @Override
        public String toString() { 
            return nombre; 
        }
    }
}