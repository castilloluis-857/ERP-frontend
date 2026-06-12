package com.tony.erp.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Modelo del frontend que representa un rol de usuario.
 *
 * Valores esperados del backend: "ROLE_ADMIN" o "ROLE_EMPLOYEE".
 * Se usa principalmente para mostrar el rol en la tabla de usuarios
 * del módulo de administración.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Role {

    private Long   id;
    private String name;

    public Role() {}

    public Role(String name) {
        this.name = name;
    }

    public Long   getId()              { return id; }
    public void   setId(Long id)       { this.id = id; }
    public String getName()            { return name; }
    public void   setName(String name) { this.name = name; }

    @Override
    public String toString() {
        return name;
    }
}
