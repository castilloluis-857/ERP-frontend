package com.tony.erp.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Modelo del frontend que representa una venta completa.
 *
 * Notas de serialización:
 *   - {@code @JsonFormat} indica a Jackson que el campo saleDate usa espacios
 *     en lugar de la 'T' del estándar ISO, que es el formato que devuelve el backend.
 *   - {@code @JsonProperty("total")} mapea el campo "total" del JSON al campo
 *     local {@code totalAmount} para mayor claridad en el código JavaFX.
 *   - {@code @JsonIgnoreProperties(ignoreUnknown = true)} previene errores si el
 *     backend añade campos nuevos sin que el frontend sea actualizado.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Sale {

    private Long   id;
    private Client client;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime saleDate;

    private String status = "PENDING";

    /** Mapeado desde el campo "total" del JSON del backend. */
    @JsonProperty("total")
    private double totalAmount;

    private List<SaleItem> items     = new ArrayList<>();
    private String         createdAt; // Campo legado: algunos registros antiguos usan String en lugar de LocalDateTime

    public Sale() {}

    // -------------------------------------------------------------------------
    // Lógica de negocio
    // -------------------------------------------------------------------------

    /**
     * Recalcula el total sumando los subtotales de todos los ítems.
     * Se llama automáticamente al asignar la lista de ítems, y también
     * antes de enviar la venta al backend.
     */
    public void recalculateTotal() {
        this.totalAmount = items == null ? 0.0
                : items.stream().mapToDouble(SaleItem::getSubtotal).sum();
    }

    // -------------------------------------------------------------------------
    // Getters y Setters
    // -------------------------------------------------------------------------

    public Long          getId()              { return id; }
    public void          setId(Long id)       { this.id = id; }
    public Client        getClient()          { return client; }
    public void          setClient(Client c)  { this.client = c; }
    public LocalDateTime getSaleDate()        { return saleDate; }
    public void          setSaleDate(LocalDateTime d) { this.saleDate = d; }
    public String        getStatus()          { return status; }
    public void          setStatus(String s)  { this.status = s; }
    public double        getTotalAmount()     { return totalAmount; }
    public void          setTotalAmount(double t) { this.totalAmount = t; }
    public String        getCreatedAt()       { return createdAt; }
    public void          setCreatedAt(String c) { this.createdAt = c; }

    /** Asigna la lista de ítems y recalcula el total automáticamente. */
    public List<SaleItem> getItems() { return items; }
    public void setItems(List<SaleItem> items) {
        this.items = items;
        recalculateTotal();
    }
}
