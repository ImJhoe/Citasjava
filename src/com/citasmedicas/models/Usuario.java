/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.citasmedicas.models;

/**
 *
 * @author Jhoe
 */
public class Usuario {
    private int id;
    private String username;
    private String nombres;
    private String apellidos;
    private String rol;
    private String correo;
    private String token;
    
    // Constructores, getters y setters
    public Usuario() {}
    
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
    
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    
    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }
}
