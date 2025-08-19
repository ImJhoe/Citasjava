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
import com.citasmedicas.models.Cita;
import com.citasmedicas.models.Historial;
import com.citasmedicas.utils.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class DatabaseService {
    
    // ==================== AUTENTICACIÓN ====================
    
    public static Usuario login(String username, String password) {
        try {
            Connection conn = DatabaseUtil.getConnection();
            String sql = "SELECT u.*, r.nombre_rol, e.nombre_estado " +
                        "FROM usuarios u " +
                        "JOIN roles r ON u.id_rol = r.id_rol " +
                        "JOIN estados e ON u.id_estado = e.id_estado " +
                        "WHERE u.username = ? AND e.nombre_estado = 'Activo'";
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Usuario usuario = new Usuario();
                usuario.setId(rs.getInt("id_usuario"));
                usuario.setUsername(rs.getString("username"));
                usuario.setNombres(rs.getString("nombres"));
                usuario.setApellidos(rs.getString("apellidos"));
                usuario.setRol(rs.getString("nombre_rol"));
                usuario.setCorreo(rs.getString("correo"));
                
                System.out.println("✅ Login exitoso para: " + usuario.getNombreCompleto());
                return usuario;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error en login: " + e.getMessage());
            JOptionPane.showMessageDialog(null, 
                "Error de conexión a la base de datos: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
        
        return null;
    }
    
    public static boolean changePassword(String username, String newPassword) {
        try {
            Connection conn = DatabaseUtil.getConnection();
            String sql = "UPDATE usuarios SET password = ? WHERE username = ?";
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, newPassword);
            stmt.setString(2, username);
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                System.out.println("✅ Contraseña cambiada para: " + username);
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al cambiar contraseña: " + e.getMessage());
            JOptionPane.showMessageDialog(null, 
                "Error al cambiar contraseña: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
        
        return false;
    }
    
    // ==================== HISTORIAL CLÍNICO ====================
    
    public static List<Historial> buscarHistorialPorCedula(String cedula) {
        List<Historial> historiales = new ArrayList<Historial>();
        
        try {
            Connection conn = DatabaseUtil.getConnection();
            String sql = "SELECT " +
                        "hc.fecha_creacion, " +
                        "CONCAT(ud.nombres, ' ', ud.apellidos) as nombre_doctor, " +
                        "e.nombre_especialidad, " +
                        "cm.diagnostico, " +
                        "cm.tratamiento, " +
                        "cm.observaciones, " +
                        "up.cedula " +
                        "FROM historiales_clinicos hc " +
                        "JOIN pacientes p ON hc.id_paciente = p.id_paciente " +
                        "JOIN usuarios up ON p.id_usuario = up.id_usuario " +
                        "LEFT JOIN consultas_medicas cm ON hc.id_historial = cm.id_historial " +
                        "LEFT JOIN citas c ON cm.id_cita = c.id_cita " +
                        "LEFT JOIN doctores d ON c.id_doctor = d.id_doctor " +
                        "LEFT JOIN usuarios ud ON d.id_usuario = ud.id_usuario " +
                        "LEFT JOIN especialidades e ON d.id_especialidad = e.id_especialidad " +
                        "WHERE up.cedula = ? " +
                        "ORDER BY hc.fecha_creacion DESC";
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, cedula);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Historial historial = new Historial();
                historial.setFecha(rs.getString("fecha_creacion"));
                historial.setNombreDoctor(rs.getString("nombre_doctor"));
                historial.setEspecialidad(rs.getString("nombre_especialidad"));
                historial.setDiagnostico(rs.getString("diagnostico"));
                historial.setTratamiento(rs.getString("tratamiento"));
                historial.setObservaciones(rs.getString("observaciones"));
                historial.setCedula(rs.getString("cedula"));
                
                historiales.add(historial);
            }
            
            System.out.println("✅ Encontrados " + historiales.size() + " registros de historial para cédula: " + cedula);
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar historial: " + e.getMessage());
            JOptionPane.showMessageDialog(null, 
                "Error al buscar historial: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
        
        return historiales;
    }
    
    // ==================== CITAS ====================
    
    public static List<Cita> buscarCitasPorEspecialidadYMedico(Integer idEspecialidad, Integer idMedico, String rolUsuario, int idUsuarioLogueado) {
        List<Cita> citas = new ArrayList<Cita>();
        
        try {
            Connection conn = DatabaseUtil.getConnection();
            
            StringBuilder sql = new StringBuilder();
            sql.append("SELECT ");
            sql.append("c.*, ");
            sql.append("CONCAT(up.nombres, ' ', up.apellidos) as nombre_paciente, ");
            sql.append("up.cedula as cedula_paciente, ");
            sql.append("CONCAT(ud.nombres, ' ', ud.apellidos) as nombre_doctor, ");
            sql.append("e.nombre_especialidad, ");
            sql.append("s.nombre_sucursal, ");
            sql.append("tc.nombre_tipo ");
            sql.append("FROM citas c ");
            sql.append("JOIN pacientes p ON c.id_paciente = p.id_paciente ");
            sql.append("JOIN usuarios up ON p.id_usuario = up.id_usuario ");
            sql.append("JOIN doctores d ON c.id_doctor = d.id_doctor ");
            sql.append("JOIN usuarios ud ON d.id_usuario = ud.id_usuario ");
            sql.append("JOIN especialidades e ON d.id_especialidad = e.id_especialidad ");
            sql.append("JOIN sucursales s ON c.id_sucursal = s.id_sucursal ");
            sql.append("JOIN tipos_cita tc ON c.id_tipo_cita = tc.id_tipo_cita ");
            sql.append("WHERE 1=1 ");
            
            List<Object> parameters = new ArrayList<Object>();
            
            if (idEspecialidad != null) {
                sql.append("AND e.id_especialidad = ? ");
                parameters.add(idEspecialidad);
            }
            
            if (idMedico != null) {
                sql.append("AND d.id_doctor = ? ");
                parameters.add(idMedico);
            }
            
            // Si es médico, solo ver sus citas
            if ("Medico".equals(rolUsuario)) {
                sql.append("AND d.id_usuario = ? ");
                parameters.add(idUsuarioLogueado);
            }
            
            sql.append("ORDER BY c.fecha_hora ASC");
            
            PreparedStatement stmt = conn.prepareStatement(sql.toString());
            for (int i = 0; i < parameters.size(); i++) {
                stmt.setObject(i + 1, parameters.get(i));
            }
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Cita cita = new Cita();
                cita.setIdCita(rs.getInt("id_cita"));
                cita.setFechaHora(rs.getString("fecha_hora"));
                cita.setNombrePaciente(rs.getString("nombre_paciente"));
                cita.setCedulaPaciente(rs.getString("cedula_paciente"));
                cita.setNombreDoctor(rs.getString("nombre_doctor"));
                cita.setNombreEspecialidad(rs.getString("nombre_especialidad"));
                cita.setNombreSucursal(rs.getString("nombre_sucursal"));
                cita.setNombreTipo(rs.getString("nombre_tipo"));
                cita.setEstado(rs.getString("estado"));
                cita.setObservaciones(rs.getString("notas"));
                
                citas.add(cita);
            }
            
            System.out.println("✅ Encontradas " + citas.size() + " citas");
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar citas: " + e.getMessage());
            JOptionPane.showMessageDialog(null, 
                "Error al buscar citas: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
        
        return citas;
    }
    
    public static List<Cita> buscarCitasPorRangoFechas(String fechaInicio, String fechaFin, Integer idMedico, String rolUsuario, int idUsuarioLogueado) {
        List<Cita> citas = new ArrayList<Cita>();
        
        try {
            Connection conn = DatabaseUtil.getConnection();
            
            StringBuilder sql = new StringBuilder();
            sql.append("SELECT ");
            sql.append("c.*, ");
            sql.append("CONCAT(up.nombres, ' ', up.apellidos) as nombre_paciente, ");
            sql.append("up.cedula as cedula_paciente, ");
            sql.append("CONCAT(ud.nombres, ' ', ud.apellidos) as nombre_doctor, ");
            sql.append("e.nombre_especialidad, ");
            sql.append("s.nombre_sucursal, ");
            sql.append("tc.nombre_tipo ");
            sql.append("FROM citas c ");
            sql.append("JOIN pacientes p ON c.id_paciente = p.id_paciente ");
            sql.append("JOIN usuarios up ON p.id_usuario = up.id_usuario ");
            sql.append("JOIN doctores d ON c.id_doctor = d.id_doctor ");
            sql.append("JOIN usuarios ud ON d.id_usuario = ud.id_usuario ");
            sql.append("JOIN especialidades e ON d.id_especialidad = e.id_especialidad ");
            sql.append("JOIN sucursales s ON c.id_sucursal = s.id_sucursal ");
            sql.append("JOIN tipos_cita tc ON c.id_tipo_cita = tc.id_tipo_cita ");
            sql.append("WHERE DATE(c.fecha_hora) BETWEEN ? AND ? ");
            
            List<Object> parameters = new ArrayList<Object>();
            parameters.add(fechaInicio);
            parameters.add(fechaFin);
            
            if (idMedico != null) {
                sql.append("AND d.id_doctor = ? ");
                parameters.add(idMedico);
            }
            
            // Si es médico, solo ver sus citas
            if ("Medico".equals(rolUsuario)) {
                sql.append("AND d.id_usuario = ? ");
                parameters.add(idUsuarioLogueado);
            }
            
            sql.append("ORDER BY c.fecha_hora ASC");
            
            PreparedStatement stmt = conn.prepareStatement(sql.toString());
            for (int i = 0; i < parameters.size(); i++) {
                stmt.setObject(i + 1, parameters.get(i));
            }
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Cita cita = new Cita();
                cita.setIdCita(rs.getInt("id_cita"));
                cita.setFechaHora(rs.getString("fecha_hora"));
                cita.setNombrePaciente(rs.getString("nombre_paciente"));
                cita.setCedulaPaciente(rs.getString("cedula_paciente"));
                cita.setNombreDoctor(rs.getString("nombre_doctor"));
                cita.setNombreEspecialidad(rs.getString("nombre_especialidad"));
                cita.setNombreSucursal(rs.getString("nombre_sucursal"));
                cita.setNombreTipo(rs.getString("nombre_tipo"));
                cita.setEstado(rs.getString("estado"));
                cita.setObservaciones(rs.getString("notas"));
                
                citas.add(cita);
            }
            
            System.out.println("✅ Encontradas " + citas.size() + " citas en el rango de fechas");
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar citas por fechas: " + e.getMessage());
            JOptionPane.showMessageDialog(null, 
                "Error al buscar citas por fechas: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
        
        return citas;
    }
    
    // ==================== DATOS AUXILIARES ====================
    
    public static List<String[]> obtenerEspecialidades() {
        List<String[]> especialidades = new ArrayList<String[]>();
        
        try {
            Connection conn = DatabaseUtil.getConnection();
            String sql = "SELECT id_especialidad, nombre_especialidad FROM especialidades ORDER BY nombre_especialidad";
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                String[] especialidad = {
                    rs.getString("id_especialidad"),
                    rs.getString("nombre_especialidad")
                };
                especialidades.add(especialidad);
            }
            
            System.out.println("✅ Cargadas " + especialidades.size() + " especialidades");
            
        } catch (SQLException e) {
            System.err.println("❌ Error al cargar especialidades: " + e.getMessage());
        }
        
        return especialidades;
    }
    
    public static List<String[]> obtenerMedicos() {
        List<String[]> medicos = new ArrayList<String[]>();
        
        try {
            Connection conn = DatabaseUtil.getConnection();
            String sql = "SELECT " +
                        "d.id_doctor, " +
                        "CONCAT(u.nombres, ' ', u.apellidos) as nombre_completo, " +
                        "e.nombre_especialidad " +
                        "FROM doctores d " +
                        "JOIN usuarios u ON d.id_usuario = u.id_usuario " +
                        "JOIN especialidades e ON d.id_especialidad = e.id_especialidad " +
                        "WHERE u.id_estado = 1 " +
                        "ORDER BY u.nombres, u.apellidos";
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                String[] medico = {
                    rs.getString("id_doctor"),
                    rs.getString("nombre_completo"),
                    rs.getString("nombre_especialidad")
                };
                medicos.add(medico);
            }
            
            System.out.println("✅ Cargados " + medicos.size() + " médicos");
            
        } catch (SQLException e) {
            System.err.println("❌ Error al cargar médicos: " + e.getMessage());
        }
        
        return medicos;
    }
}
