package com.tony.erp.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Modelo del frontend que representa una categoría de producto.
 *
 * El método {@link #toString()} devuelve el nombre de la categoría para que
 * los {@code ComboBox<Category>} de JavaFX muestren el nombre directamente,
 * sin necesidad de un {@code StringConverter} adicional.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Category {

    private int    id;
    private String name;

    public Category() {}

    public Category(int id, String name) {
        this.id   = id;
        this.name = name;
    }

    public int    getId()              { return id; }
    public void   setId(int id)        { this.id = id; }
    public String getName()            { return name; }
    public void   setName(String name) { this.name = name; }

    @Override
    public String toString() {
        return name;
    }
}
