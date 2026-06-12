package com.tony.erp.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Modelo del frontend que representa una línea de ítem dentro de una venta.
 *
 * El subtotal se calcula en tiempo real: {@code unitPrice × quantity}.
 * No se almacena como campo separado para evitar inconsistencias.
 *
 * El constructor {@link #SaleItem(Product, int)} asigna automáticamente el
 * precio unitario actual del producto, de forma que si el precio cambia en el
 * futuro, el histórico de ventas sigue siendo correcto.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class SaleItem {

    private Long    id;
    private Product product;
    private int     quantity;
    private double  unitPrice;

    public SaleItem() {}

    /**
     * Constructor para añadir un ítem al carrito desde la pantalla de ventas.
     * Congela el precio actual del producto en el momento de la venta.
     *
     * @param product  Producto vendido.
     * @param quantity Cantidad de unidades.
     */
    public SaleItem(Product product, int quantity) {
        this.product   = product;
        this.quantity  = quantity;
        this.unitPrice = (product != null) ? product.getPrice() : 0.0;
    }

    // -------------------------------------------------------------------------
    // Lógica de negocio
    // -------------------------------------------------------------------------

    /**
     * Calcula el subtotal de esta línea: precio unitario × cantidad.
     * Devuelve 0 si alguno de los valores no está inicializado.
     *
     * @return Subtotal como {@code double}.
     */
    public double getSubtotal() {
        return unitPrice * quantity;
    }

    // Getters y Setters

    public Long    getId()                    { return id; }
    public void    setId(Long id)             { this.id = id; }
    public Product getProduct()               { return product; }
    public void    setProduct(Product p)      { this.product = p; }
    public int     getQuantity()              { return quantity; }
    public void    setQuantity(int q)         { this.quantity = q; }
    public double  getUnitPrice()             { return unitPrice; }
    public void    setUnitPrice(double price) { this.unitPrice = price; }
}
