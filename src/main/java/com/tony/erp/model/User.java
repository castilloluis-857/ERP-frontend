package com.tony.erp.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.Set;

/**
 * Modelo del frontend que representa a un usuario del sistema ERP.
 *
 * Nota de seguridad: la contraseña nunca se recibe del backend en las
 * peticiones GET. El campo {@code password} se usa únicamente al crear
 * o modificar usuarios mediante POST/PUT.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class User {

    private Long        id;
    private String      username;
    private String      email;
    private String      password; // Solo se usa en alta/edición, nunca en listado
    private boolean     active;
    private Set<Role>   roles;

    public User() {}

    public User(Long id, String username, String email, boolean active, Set<Role> roles) {
        this.id       = id;
        this.username = username;
        this.email    = email;
        this.active   = active;
        this.roles    = roles;
    }

    // Getters y Setters

    public Long      getId()                     { return id; }
    public void      setId(Long id)              { this.id = id; }
    public String    getUsername()               { return username; }
    public void      setUsername(String u)       { this.username = u; }
    public String    getEmail()                  { return email; }
    public void      setEmail(String e)          { this.email = e; }
    public String    getPassword()               { return password; }
    public void      setPassword(String p)       { this.password = p; }
    public boolean   isActive()                  { return active; }
    public void      setActive(boolean active)   { this.active = active; }
    public Set<Role> getRoles()                  { return roles; }
    public void      setRoles(Set<Role> roles)   { this.roles = roles; }
}
