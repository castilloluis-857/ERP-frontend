package com.tony.erp.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Modelo del frontend que representa un producto del catálogo ERP.
 *
 * Contiene el objeto {@link Category} completo (no solo el ID) para
 * poder mostrar el nombre de la categoría en las tablas y formularios
 * sin peticiones adicionales al backend.
 *
 * El método {@link #getCategoryId()} mantiene compatibilidad con el
 * código que accede al ID directamente (p.ej. columnas de la TableView).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Product {

    private Long     id;
    private String   name;
    private String   description;
    private double   price;
    private int      stock;
    private Category category;
    private boolean  active = true;

    public Product() {}

    // -------------------------------------------------------------------------
    // Getters y Setters
    // -------------------------------------------------------------------------

    public Long     getId()                      { return id; }
    public void     setId(Long id)               { this.id = id; }
    public String   getName()                    { return name; }
    public void     setName(String name)         { this.name = name; }
    public String   getDescription()             { return description; }
    public void     setDescription(String desc)  { this.description = desc; }
    public double   getPrice()                   { return price; }
    public void     setPrice(double price)       { this.price = price; }
    public int      getStock()                   { return stock; }
    public void     setStock(int stock)          { this.stock = stock; }
    public Category getCategory()                { return category; }
    public void     setCategory(Category cat)    { this.category = cat; }
    public boolean  isActive()                   { return active; }
    public void     setActive(boolean active)    { this.active = active; }

    /**
     * Método de compatibilidad: devuelve el ID de la categoría como int.
     * Útil para las columnas de la tabla que acceden al ID directamente.
     *
     * @return ID de la categoría, o 0 si la categoría es nula.
     */
    public int getCategoryId() {
        return category != null ? category.getId() : 0;
    }

    @Override
    public String toString() {
        return name;
    }
}
