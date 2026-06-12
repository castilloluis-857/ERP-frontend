package com.tony.erp.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Gestor de sesión global de la aplicación JavaFX (Patrón Singleton).
 *
 * Almacena en memoria el token JWT y los datos del usuario autenticado,
 * haciéndolos accesibles desde cualquier controlador sin pasar parámetros
 * entre vistas.
 *
 * El método {@code getInstance()} es thread-safe gracias a {@code synchronized}.
 */
public class SessionManager {

    private static SessionManager instance;

    private String       token;
    private String       username;
    private List<String> roles = new ArrayList<>();

    /** Constructor privado: impide instanciaciones externas (patrón Singleton). */
    private SessionManager() {}

    /**
     * Devuelve la instancia única del gestor de sesión.
     * Usa lazy initialization con sincronización para garantizar thread-safety.
     */
    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    // -------------------------------------------------------------------------
    // Getters y Setters
    // -------------------------------------------------------------------------

    public String getToken()    { return token; }
    public String getUsername() { return username; }
    /** Alias de getUsername() para compatibilidad con algunos controladores. */
    public String getUsuario()  { return username; }

    public void setToken(String token)       { this.token    = token; }
    public void setUsername(String username) { this.username = username; }

    /**
     * Asigna una lista completa de roles a la sesión.
     * Si la lista es nula, la reemplaza por una lista vacía.
     */
    public void setRoles(List<String> roles) {
        this.roles = roles != null ? roles : new ArrayList<>();
    }

    /**
     * Asigna un único rol a la sesión (lo convierte internamente en una lista de un elemento).
     * Conveniente cuando el backend devuelve el rol como String simple.
     */
    public void setRole(String role) {
        if (role != null && !role.trim().isEmpty()) {
            this.roles = new ArrayList<>(Collections.singletonList(role));
        } else {
            this.roles = new ArrayList<>();
        }
    }

    /** Devuelve el primer rol de la lista, o {@code null} si no hay ninguno. */
    public String getRole() {
        return (roles != null && !roles.isEmpty()) ? roles.get(0) : null;
    }

    /** Devuelve la lista completa de roles. */
    public List<String> getRoles() { return roles; }

    // -------------------------------------------------------------------------
    // Utilidades de sesión
    // -------------------------------------------------------------------------

    /** Borra todos los datos de sesión (logout). */
    public void clearSession() {
        this.token    = null;
        this.username = null;
        this.roles.clear();
    }

    /** Indica si hay una sesión activa (token no nulo ni vacío). */
    public boolean isLoggedIn() {
        return token != null && !token.trim().isEmpty();
    }
}
