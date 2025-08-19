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
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.swing.border.Border;

public class CitasFechasFrame extends JPanel {
    private JSpinner fechaInicioSpinner;
    private JSpinner fechaFinSpinner;
    private JComboBox<ComboItem> medicoCombo;
    private JButton buscarButton;
    private JButton limpiarButton;
    private JTable citasTable;
    private DefaultTableModel tableModel;
    private JLabel statusLabel;
    private JLabel resultCountLabel;
    private JCheckBox soloMisCitasCheck;
    private JProgressBar progressBar;
    
    // Colores del tema mejorados
    private final Color PRIMARY_COLOR = new Color(74, 144, 226);
    private final Color SECONDARY_COLOR = new Color(108, 117, 125);
    private final Color SUCCESS_COLOR = new Color(40, 167, 69);
    private final Color WARNING_COLOR = new Color(255, 193, 7);
    private final Color DANGER_COLOR = new Color(220, 53, 69);
    private final Color INFO_COLOR = new Color(23, 162, 184);
    private final Color TEXT_COLOR = new Color(52, 58, 64);
    private final Color LIGHT_BG = new Color(248, 249, 250);
    private final Color WHITE = Color.WHITE;
    private final Color BORDER_COLOR = new Color(220, 226, 230);
    private final Color HOVER_COLOR = new Color(0, 123, 255, 20);
    
    // Fuentes optimizadas
    private final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 20);
    private final Font SUBTITLE_FONT = new Font("Segoe UI", Font.BOLD, 16);
    private final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 13);
    private final Font INPUT_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 13);
    private final Font TABLE_HEADER_FONT = new Font("Segoe UI", Font.BOLD, 12);
    private final Font TABLE_FONT = new Font("Segoe UI", Font.PLAIN, 12);
    private final Font STATUS_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    
    public CitasFechasFrame() {
        initUI();
        cargarMedicos();
    }
    
    private void initUI() {
        setLayout(new BorderLayout(0, 20));
        setBackground(LIGHT_BG);
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        
        createComponents();
        layoutComponents();
    }
    
    private void createComponents() {
        createDateSpinners();
        createComboBoxes();
        createButtons();
        createTable();
        createStatusComponents();
    }
    
    private void createDateSpinners() {
        // Configurar modelos de fecha
        SpinnerDateModel fechaInicioModel = new SpinnerDateModel();
        SpinnerDateModel fechaFinModel = new SpinnerDateModel();
        
        fechaInicioSpinner = createDateSpinner(fechaInicioModel);
        fechaFinSpinner = createDateSpinner(fechaFinModel);
        
        // Establecer fechas por defecto
        Calendar cal = Calendar.getInstance();
        fechaInicioSpinner.setValue(cal.getTime());
        cal.add(Calendar.DAY_OF_MONTH, 7);
        fechaFinSpinner.setValue(cal.getTime());
    }
    
    private JSpinner createDateSpinner(SpinnerDateModel model) {
        JSpinner spinner = new JSpinner(model);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "dd/MM/yyyy");
        spinner.setEditor(editor);
        spinner.setFont(INPUT_FONT);
        spinner.setPreferredSize(new Dimension(140, 38));
        
        // Estilo del spinner
        spinner.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(0, 12, 0, 12)
        ));
        
        // Estilo del campo de texto interno
        JFormattedTextField textField = ((JSpinner.DateEditor) spinner.getEditor()).getTextField();
        textField.setBackground(WHITE);
        textField.setFont(INPUT_FONT);
        textField.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        textField.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Efectos de focus
        textField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                spinner.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                    BorderFactory.createEmptyBorder(0, 11, 0, 11)
                ));
            }
            
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                spinner.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_COLOR, 1),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)
                ));
            }
        });
        
        return spinner;
    }
    
    private void createComboBoxes() {
        medicoCombo = new JComboBox<>();
        medicoCombo.setFont(INPUT_FONT);
        medicoCombo.setPreferredSize(new Dimension(280, 38));
        medicoCombo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(0, 12, 0, 12)
        ));
        medicoCombo.setBackground(WHITE);
        medicoCombo.addItem(new ComboItem(0, "👨‍⚕️ Todos los médicos"));
        
        // Estilo del renderer del combo
        medicoCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setFont(INPUT_FONT);
                setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
                
                if (isSelected) {
                    setBackground(PRIMARY_COLOR);
                    setForeground(WHITE);
                } else {
                    setBackground(WHITE);
                    setForeground(TEXT_COLOR);
                }
                return this;
            }
        });
        
        // Checkbox para médicos
        soloMisCitasCheck = new JCheckBox("Solo mis citas");
        soloMisCitasCheck.setFont(INPUT_FONT);
        soloMisCitasCheck.setOpaque(false);
        soloMisCitasCheck.setForeground(TEXT_COLOR);
        soloMisCitasCheck.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        if ("Medico".equals(AuthService.getCurrentUser().getRol())) {
            soloMisCitasCheck.setSelected(true);
        } else {
            soloMisCitasCheck.setVisible(false);
        }
    }
    
    private void createButtons() {
        buscarButton = createModernButton("🔍 Buscar Citas", PRIMARY_COLOR);
        limpiarButton = createModernButton("🗑️ Limpiar", SECONDARY_COLOR);
        
        buscarButton.addActionListener(e -> buscarCitasPorFechas());
        limpiarButton.addActionListener(e -> limpiarFormulario());
        
        // Hacer el botón buscar más prominente
        buscarButton.setPreferredSize(new Dimension(160, 42));
        limpiarButton.setPreferredSize(new Dimension(120, 42));
    }
    
    private JButton createModernButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setForeground(WHITE);
        button.setBackground(bgColor);
        button.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Efectos hover más suaves
        Color hoverColor = new Color(
            Math.max(0, bgColor.getRed() - 15),
            Math.max(0, bgColor.getGreen() - 15),
            Math.max(0, bgColor.getBlue() - 15)
        );
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(hoverColor);
            }
            
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
    }
    
    private void createTable() {
        String[] columnNames = {
            "Fecha/Hora", "Paciente", "Cédula", "Médico", 
            "Especialidad", "Sucursal", "Tipo", "Estado", "Observaciones"
        };
        
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        citasTable = new JTable(tableModel);
        configureTable();
    }
    
    private void configureTable() {
        citasTable.setFont(TABLE_FONT);
        citasTable.setRowHeight(45);
        citasTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        citasTable.setShowVerticalLines(false);
        citasTable.setShowHorizontalLines(true);
        citasTable.setGridColor(new Color(240, 244, 247));
        citasTable.setSelectionBackground(HOVER_COLOR);
        citasTable.setSelectionForeground(TEXT_COLOR);
        citasTable.setAutoCreateRowSorter(true);
        citasTable.setFillsViewportHeight(true);
        
        // Configurar header
        JTableHeader header = citasTable.getTableHeader();
        header.setFont(TABLE_HEADER_FONT);
        header.setBackground(new Color(52, 58, 64));
        header.setForeground(WHITE);
        header.setPreferredSize(new Dimension(0, 48));
        header.setBorder(BorderFactory.createEmptyBorder());
        header.setReorderingAllowed(false);
        
        // Renderer personalizado para las celdas
        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (!isSelected) {
                    // Colores alternos para las filas
                    c.setBackground(row % 2 == 0 ? WHITE : new Color(250, 252, 254));
                    
                    // Colorear según el estado (columna 7)
                    if (column == 7 && value != null) {
                        String estado = value.toString().toLowerCase();
                        if (estado.contains("pendiente")) {
                            setForeground(new Color(255, 140, 0));
                        } else if (estado.contains("confirmada") || estado.contains("completada")) {
                            setForeground(SUCCESS_COLOR);
                        } else if (estado.contains("cancelada")) {
                            setForeground(DANGER_COLOR);
                        } else if (estado.contains("reprogramada")) {
                            setForeground(INFO_COLOR);
                        } else {
                            setForeground(TEXT_COLOR);
                        }
                    } else {
                        setForeground(TEXT_COLOR);
                    }
                }
                
                setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
                setHorizontalAlignment(column == 0 ? SwingConstants.CENTER : SwingConstants.LEFT);
                
                return c;
            }
        };
        
        // Aplicar renderer a todas las columnas
        for (int i = 0; i < citasTable.getColumnCount(); i++) {
            citasTable.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }
        
        // Ajustar anchos de columnas
        ajustarAnchoColumnas();
    }
    
    private void ajustarAnchoColumnas() {
        int[] columnWidths = {140, 160, 100, 160, 140, 120, 100, 120, 200};
        for (int i = 0; i < Math.min(columnWidths.length, citasTable.getColumnCount()); i++) {
            citasTable.getColumnModel().getColumn(i).setPreferredWidth(columnWidths[i]);
            citasTable.getColumnModel().getColumn(i).setMinWidth(80);
        }
        
        // La última columna (observaciones) puede expandirse
        if (citasTable.getColumnCount() > 8) {
            citasTable.getColumnModel().getColumn(8).setPreferredWidth(250);
        }
    }
    
    private void createStatusComponents() {
        statusLabel = new JLabel("📅 Seleccione un rango de fechas para buscar citas");
        statusLabel.setFont(STATUS_FONT);
        statusLabel.setForeground(SECONDARY_COLOR);
        
        resultCountLabel = new JLabel("");
        resultCountLabel.setFont(STATUS_FONT.deriveFont(Font.BOLD));
        resultCountLabel.setForeground(INFO_COLOR);
        
        progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setVisible(false);
        progressBar.setPreferredSize(new Dimension(200, 6));
        progressBar.setBorder(BorderFactory.createEmptyBorder());
        progressBar.setBackground(LIGHT_BG);
        progressBar.setForeground(PRIMARY_COLOR);
    }
    
    private void layoutComponents() {
        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);
        add(createFooterPanel(), BorderLayout.SOUTH);
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
            createShadowBorder(),
            BorderFactory.createEmptyBorder(25, 30, 25, 30)
        ));
        
        // Título principal
        JLabel titleLabel = new JLabel("📅 Consulta de Citas por Fechas");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(TEXT_COLOR);
        
        // Subtítulo informativo
        JLabel subtitleLabel = new JLabel("Busque citas médicas en un rango específico de fechas");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(SECONDARY_COLOR);
        
        JPanel titleContainer = new JPanel();
        titleContainer.setLayout(new BoxLayout(titleContainer, BoxLayout.Y_AXIS));
        titleContainer.setOpaque(false);
        titleContainer.add(titleLabel);
        titleContainer.add(Box.createVerticalStrut(5));
        titleContainer.add(subtitleLabel);
        
        headerPanel.add(titleContainer, BorderLayout.WEST);
        
        return headerPanel;
    }
    
    private JPanel createMainPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setOpaque(false);
        
        mainPanel.add(createFiltersPanel(), BorderLayout.NORTH);
        mainPanel.add(createTablePanel(), BorderLayout.CENTER);
        
        return mainPanel;
    }
    
    private JPanel createFiltersPanel() {
        JPanel filtersPanel = new JPanel();
        filtersPanel.setLayout(new BoxLayout(filtersPanel, BoxLayout.Y_AXIS));
        filtersPanel.setBackground(WHITE);
        filtersPanel.setBorder(BorderFactory.createCompoundBorder(
            createShadowBorder(),
            BorderFactory.createEmptyBorder(25, 30, 25, 30)
        ));
        
        // Panel de filtros de fecha
        JPanel fechasPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        fechasPanel.setOpaque(false);
        
        fechasPanel.add(createFieldGroup("📅 Fecha Inicio:", fechaInicioSpinner));
        fechasPanel.add(createFieldGroup("📅 Fecha Fin:", fechaFinSpinner));
        
        // Panel de filtros de médico
        JPanel medicoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        medicoPanel.setOpaque(false);
        
        medicoPanel.add(createFieldGroup("👨‍⚕️ Médico:", medicoCombo));
        if (soloMisCitasCheck.isVisible()) {
            medicoPanel.add(Box.createHorizontalStrut(20));
            medicoPanel.add(soloMisCitasCheck);
        }
        
        // Panel de botones
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(buscarButton);
        buttonPanel.add(limpiarButton);
        
        // Panel de progreso
        JPanel progressPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        progressPanel.setOpaque(false);
        progressPanel.add(progressBar);
        progressPanel.add(statusLabel);
        
        // Ensamblar todo
        filtersPanel.add(fechasPanel);
        filtersPanel.add(Box.createVerticalStrut(15));
        filtersPanel.add(medicoPanel);
        filtersPanel.add(Box.createVerticalStrut(20));
        filtersPanel.add(buttonPanel);
        filtersPanel.add(Box.createVerticalStrut(15));
        filtersPanel.add(progressPanel);
        
        return filtersPanel;
    }
    
    private JPanel createFieldGroup(String labelText, JComponent field) {
        JPanel group = new JPanel();
        group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));
        group.setOpaque(false);
        
        JLabel label = new JLabel(labelText);
        label.setFont(LABEL_FONT);
        label.setForeground(TEXT_COLOR);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        group.add(label);
        group.add(Box.createVerticalStrut(8));
        group.add(field);
        
        return group;
    }
    
    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(WHITE);
        tablePanel.setBorder(createShadowBorder());
        
        // Header de la tabla
        JPanel tableHeaderPanel = new JPanel(new BorderLayout());
        tableHeaderPanel.setBackground(LIGHT_BG);
        tableHeaderPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 15, 25));
        
        JLabel tableTitle = new JLabel("📊 Resultados de la Búsqueda");
        tableTitle.setFont(SUBTITLE_FONT);
        tableTitle.setForeground(TEXT_COLOR);
        
        tableHeaderPanel.add(tableTitle, BorderLayout.WEST);
        tableHeaderPanel.add(resultCountLabel, BorderLayout.EAST);
        
        // Tabla con scroll
        JScrollPane scrollPane = new JScrollPane(citasTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(WHITE);
        scrollPane.setBackground(WHITE);
        
        // Mensaje inicial en la tabla
        mostrarMensajeEnTabla("📋 No hay datos para mostrar", "Utilice los filtros para buscar citas");
        
        tablePanel.add(tableHeaderPanel, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        return tablePanel;
    }
    
    private JPanel createFooterPanel() {
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        footerPanel.setOpaque(false);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        
        JLabel infoLabel = new JLabel("💡 Consejo: Utilice rangos de fechas específicos para obtener mejores resultados");
        infoLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        infoLabel.setForeground(SECONDARY_COLOR);
        
        footerPanel.add(infoLabel);
        
        return footerPanel;
    }
    
    private Border createShadowBorder() {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0, 0, 0, 10), 1),
            BorderFactory.createLineBorder(WHITE, 1)
        );
    }
    
    // Método para mostrar mensajes en la tabla
    private void mostrarMensajeEnTabla(String titulo, String descripcion) {
        tableModel.setRowCount(0);
        Object[] row = new Object[9];
        row[0] = titulo;
        row[1] = descripcion;
        for (int i = 2; i < 9; i++) {
            row[i] = "";
        }
        tableModel.addRow(row);
    }
    
    private void limpiarFormulario() {
        // Restablecer fechas
        Calendar cal = Calendar.getInstance();
        fechaInicioSpinner.setValue(cal.getTime());
        cal.add(Calendar.DAY_OF_MONTH, 7);
        fechaFinSpinner.setValue(cal.getTime());
        
        // Restablecer combo
        if (medicoCombo.getItemCount() > 0) {
            medicoCombo.setSelectedIndex(0);
        }
        
        // Limpiar tabla
        mostrarMensajeEnTabla("📋 Formulario limpiado", "Seleccione nuevos criterios de búsqueda");
        
        // Limpiar estado
        statusLabel.setText("📅 Formulario restablecido - Listo para nueva búsqueda");
        statusLabel.setForeground(INFO_COLOR);
        resultCountLabel.setText("");
    }
    
    // Resto de métodos (cargarMedicos, buscarCitasPorFechas, etc.) mantienen la lógica original
    // pero con mejores mensajes de estado y manejo de UI
    
    private void cargarMedicos() {
        statusLabel.setText("🔄 Cargando lista de médicos...");
        statusLabel.setForeground(INFO_COLOR);
        progressBar.setVisible(true);
        
        SwingWorker<List<String[]>, Void> worker = new SwingWorker<List<String[]>, Void>() {
            @Override
            protected List<String[]> doInBackground() throws Exception {
                return DatabaseService.obtenerMedicos();
            }
            
            @Override
            protected void done() {
                try {
                    List<String[]> medicos = get();
                    
                    // Limpiar y recargar combo
                    ComboItem defaultItem = (ComboItem) medicoCombo.getItemAt(0);
                    medicoCombo.removeAllItems();
                    medicoCombo.addItem(defaultItem);
                    
                    for (String[] med : medicos) {
                        medicoCombo.addItem(new ComboItem(
                            Integer.parseInt(med[0]),
                            med[1] + " (" + med[2] + ")"
                        ));
                    }
                    
                    statusLabel.setText("✅ " + medicos.size() + " médicos cargados correctamente");
                    statusLabel.setForeground(SUCCESS_COLOR);
                    
                } catch (Exception ex) {
                    statusLabel.setText("❌ Error al cargar médicos: " + ex.getMessage());
                    statusLabel.setForeground(DANGER_COLOR);
                } finally {
                    progressBar.setVisible(false);
                }
            }
        };
        
        worker.execute();
    }
    
    private void buscarCitasPorFechas() {
        Date fechaInicio = (Date) fechaInicioSpinner.getValue();
        Date fechaFin = (Date) fechaFinSpinner.getValue();
        
        // Validaciones
        if (fechaInicio.after(fechaFin)) {
            JOptionPane.showMessageDialog(this,
                "⚠️ La fecha de inicio debe ser menor o igual a la fecha fin",
                "Error de Validación",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Preparar búsqueda
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        final String fechaInicioStr = sdf.format(fechaInicio);
        final String fechaFinStr = sdf.format(fechaFin);
        
        Integer idMedico = null;
        ComboItem medicoSeleccionado = (ComboItem) medicoCombo.getSelectedItem();
        if (medicoSeleccionado != null && medicoSeleccionado.getId() > 0) {
            idMedico = medicoSeleccionado.getId();
        }
        
        final Integer idMedicoFinal = idMedico;
        final String rolUsuario = AuthService.getCurrentUser().getRol();
        final int idUsuarioLogueado = AuthService.getCurrentUser().getId();
        
        // UI de carga
        buscarButton.setEnabled(false);
        limpiarButton.setEnabled(false);
        statusLabel.setText("🔍 Buscando citas en el rango seleccionado...");
        statusLabel.setForeground(PRIMARY_COLOR);
        resultCountLabel.setText("⏳ Procesando...");
        progressBar.setVisible(true);
        
        mostrarMensajeEnTabla("⏳ Buscando...", "Por favor espere mientras se procesan los datos");
        
        SwingWorker<List<Cita>, Void> worker = new SwingWorker<List<Cita>, Void>() {
            @Override
            protected List<Cita> doInBackground() throws Exception {
                return DatabaseService.buscarCitasPorRangoFechas(
                    fechaInicioStr, fechaFinStr, idMedicoFinal, rolUsuario, idUsuarioLogueado);
            }
            
            @Override
            protected void done() {
                try {
                    List<Cita> citas = get();
                    tableModel.setRowCount(0);
                    
                    if (citas.isEmpty()) {
                        mostrarMensajeEnTabla("📭 Sin resultados", "No se encontraron citas en el rango seleccionado");
                        statusLabel.setText("📭 No se encontraron citas en el rango de fechas");
                        statusLabel.setForeground(WARNING_COLOR);
                        resultCountLabel.setText("0 resultados");
                    } else {
                        // Llenar tabla
                        for (Cita cita : citas) {
                            Object[] row = {
                                formatearFechaHora(cita.getFechaHora()),
                                cita.getNombrePaciente() != null ? cita.getNombrePaciente() : "N/A",
                                cita.getCedulaPaciente() != null ? cita.getCedulaPaciente() : "N/A",
                                cita.getNombreDoctor() != null ? cita.getNombreDoctor() : "N/A",
                                cita.getNombreEspecialidad() != null ? cita.getNombreEspecialidad() : "N/A",
                                cita.getNombreSucursal() != null ? cita.getNombreSucursal() : "N/A",
                                cita.getNombreTipo() != null ? cita.getNombreTipo() : "N/A",
                                formatearEstado(cita.getEstado()),
                                cita.getObservaciones() != null ? cita.getObservaciones() : ""
                            };
                            tableModel.addRow(row);
                        }
                        
                        statusLabel.setText("✅ Búsqueda completada exitosamente");
                        statusLabel.setForeground(SUCCESS_COLOR);
                        resultCountLabel.setText(citas.size() + " cita" + (citas.size() != 1 ? "s" : "") + " encontrada" + (citas.size() != 1 ? "s" : ""));
                        resultCountLabel.setForeground(SUCCESS_COLOR);
                    }
                    
                } catch (Exception ex) {
                    tableModel.setRowCount(0);
                    mostrarMensajeEnTabla("❌ Error", "No se pudieron cargar los datos: " + ex.getMessage());
                    statusLabel.setText("❌ Error en la búsqueda: " + ex.getMessage());
                    statusLabel.setForeground(DANGER_COLOR);
                    resultCountLabel.setText("Error");
                    resultCountLabel.setForeground(DANGER_COLOR);
                    
                    ex.printStackTrace();
                } finally {
                    buscarButton.setEnabled(true);
                    limpiarButton.setEnabled(true);
                    progressBar.setVisible(false);
                }
            }
        };
        
        worker.execute();
    }
    
    private String formatearFechaHora(String fechaHora) {
        if (fechaHora == null || fechaHora.trim().isEmpty()) {
            return "N/A";
        }
        
        try {
            if (fechaHora.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}")) {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");
                Date date = inputFormat.parse(fechaHora);
                return outputFormat.format(date);
            }
            return fechaHora;
        } catch (Exception e) {
            return fechaHora;
        }
    }
    
    private String formatearEstado(String estado) {
        if (estado == null || estado.trim().isEmpty()) {
            return "❓ No definido";
        }
        
        String estadoLower = estado.toLowerCase().trim();
        
        switch (estadoLower) {
            case "pendiente": 
                return "⏳ Pendiente";
            case "confirmada": 
                return "✅ Confirmada";
            case "completada": 
                return "✅ Completada";
            case "cancelada": 
                return "❌ Cancelada";
            case "reprogramada": 
                return "🔄 Reprogramada";
            case "no asistio":
            case "no_asistio": 
                return "👻 No asistió";
            default: 
                return "📋 " + Character.toUpperCase(estado.charAt(0)) + estado.substring(1);
        }
    }
    
    // Métodos públicos para el manejo externo del componente
    public void refrescarDatos() {
        cargarMedicos();
        if (tableModel.getRowCount() > 0) {
            buscarCitasPorFechas();
        }
    }
    
    public void limpiarBusqueda() {
        limpiarFormulario();
    }
    
    public void establecerRangoFechas(Date inicio, Date fin) {
        if (inicio != null) {
            fechaInicioSpinner.setValue(inicio);
        }
        if (fin != null) {
            fechaFinSpinner.setValue(fin);
        }
    }
    
    public void seleccionarMedico(int idMedico) {
        for (int i = 0; i < medicoCombo.getItemCount(); i++) {
            ComboItem item = medicoCombo.getItemAt(i);
            if (item.getId() == idMedico) {
                medicoCombo.setSelectedIndex(i);
                break;
            }
        }
    }
    
    public boolean hayResultados() {
        return tableModel.getRowCount() > 0 && 
               !tableModel.getValueAt(0, 0).toString().contains("📋") &&
               !tableModel.getValueAt(0, 0).toString().contains("⏳") &&
               !tableModel.getValueAt(0, 0).toString().contains("❌");
    }
    
    public int getNumeroResultados() {
        if (!hayResultados()) {
            return 0;
        }
        return tableModel.getRowCount();
    }
    
    // Clase interna para items del combo
    private static class ComboItem {
        private final int id;
        private final String nombre;
        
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
        
        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            ComboItem comboItem = (ComboItem) obj;
            return id == comboItem.id;
        }
        
        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }
    }
}