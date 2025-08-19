/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.citasmedicas.utils;

/**
 *
 * @author Jhoe
 */
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LoggerUtil {
    private static boolean debugMode = true;
    
    public static void log(String mensaje) {
        if (debugMode) {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            System.out.println("[" + timestamp + "] " + mensaje);
        }
    }
    
    public static void logApiCall(String endpoint, String method) {
        log("API CALL: " + method + " " + endpoint);
    }
    
    public static void logApiResponse(String endpoint, boolean success, String message) {
        log("API RESPONSE: " + endpoint + " - Success: " + success + " - " + message);
    }
    
    // Método adicional para activar/desactivar debug
    public static void setDebugMode(boolean debug) {
        debugMode = debug;
    }
}
