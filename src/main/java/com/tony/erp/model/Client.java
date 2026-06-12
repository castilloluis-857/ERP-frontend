package com.tony.erp.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Modelo del frontend que representa un cliente del ERP.
 *
 * {@code @JsonIgnoreProperties(ignoreUnknown = true)} protege la deserialización:
 * si el backend añade campos nuevos que el frontend no conoce, Jackson los ignora
 * en lugar de lanzar una excepción.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Client {

    private Long    id;
    private String  nif;
    private String  name;
    private String  email;
    private String  phone;

    /** {@code true} = cliente activo; {@code false} = dado de baja lógicamente. */
    private boolean active;

    // Constructores

    public Client() {}

    /** Constructor con 5 campos: activo por defecto a {@code true}. */
    public Client(Long id, String nif, String name, String email, String phone) {
        this(id, nif, name, email, phone, true);
    }

    /** Constructor completo con todos los campos. */
    public Client(Long id, String nif, String name, String email, String phone, boolean active) {
        this.id     = id;
        this.nif    = nif;
        this.name   = name;
        this.email  = email;
        this.phone  = phone;
        this.active = active;
    }

    // Getters y Setters

    public Long    getId()               { return id; }
    public void    setId(Long id)        { this.id = id; }
    public String  getNif()              { return nif; }
    public void    setNif(String nif)    { this.nif = nif; }
    public String  getName()             { return name; }
    public void    setName(String name)  { this.name = name; }
    public String  getEmail()            { return email; }
    public void    setEmail(String e)    { this.email = e; }
    public String  getPhone()            { return phone; }
    public void    setPhone(String p)    { this.phone = p; }
    public boolean isActive()            { return active; }
    public void    setActive(boolean a)  { this.active = a; }

    @Override
    public String toString() {
        return name + " (NIF: " + nif + ")";
    }
}
