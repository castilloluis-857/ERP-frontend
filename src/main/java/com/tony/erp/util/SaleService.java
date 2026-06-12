package com.tony.erp.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.tony.erp.model.Client;
import com.tony.erp.model.Product;
import com.tony.erp.model.Sale;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

/**
 * Servicio HTTP del frontend para la gestión de ventas.
 *
 * Encapsula todas las llamadas a los endpoints /api/sales, /api/products y /api/clients
 * necesarios para la pantalla de ventas.
 *
 * El módulo JavaTimeModule se registra en el ObjectMapper para deserializar
 * correctamente campos de tipo LocalDateTime enviados por el backend.
 */
public class SaleService extends BaseHttpService {

    private static final String SALES_URL    = SERVER_BASE_URL + "/api/sales";
    private static final String PRODUCTS_URL = SERVER_BASE_URL + "/api/products";
    private static final String CLIENTS_URL  = SERVER_BASE_URL + "/api/clients";

    private final ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());

    // -------------------------------------------------------------------------
    // Consultas
    // -------------------------------------------------------------------------

    /**
     * Obtiene el historial completo de ventas desde el backend.
     *
     * @return Lista de ventas ordenadas por fecha descendente, o lista vacía si hay error.
     */
    public List<Sale> fetchAllSales() {
        try {
            HttpRequest request = authenticatedRequest(SALES_URL).GET().build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return mapper.readValue(response.body(), new TypeReference<List<Sale>>() {});
            }
            System.err.println("[SaleService] Error al cargar ventas. Código: " + response.statusCode());

        } catch (Exception e) {
            System.err.println("[SaleService] Error de red: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    /**
     * Obtiene la lista de productos disponibles para el formulario de nueva venta.
     *
     * @return Lista de productos activos, o lista vacía si hay error.
     */
    public List<Product> fetchAvailableProducts() {
        try {
            HttpRequest request = authenticatedRequest(PRODUCTS_URL).GET().build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return mapper.readValue(response.body(), new TypeReference<List<Product>>() {});
            }
        } catch (Exception e) {
            System.err.println("[SaleService] Error al cargar productos: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    /**
     * Obtiene la lista de clientes activos para el selector del formulario de ventas.
     *
     * @return Lista de clientes activos, o lista vacía si hay error.
     */
    public List<Client> fetchAvailableClients() {
        try {
            HttpRequest request = authenticatedRequest(CLIENTS_URL).GET().build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return mapper.readValue(response.body(), new TypeReference<List<Client>>() {});
            }
        } catch (Exception e) {
            System.err.println("[SaleService] Error al cargar clientes: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    // -------------------------------------------------------------------------
    // Operaciones de escritura
    // -------------------------------------------------------------------------

    /**
     * Envía una nueva venta al backend para ser procesada y persistida.
     *
     * Recalcula el total en el frontend antes de enviar para garantizar consistencia.
     *
     * @param sale Objeto Sale con cliente e ítems del carrito.
     * @return {@code true} si el servidor respondió 200 o 201.
     */
    public boolean saveSale(Sale sale) {
        try {
            sale.recalculateTotal();
            String body = mapper.writeValueAsString(sale);

            HttpRequest request = authenticatedRequest(SALES_URL)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 200 || response.statusCode() == 201;

        } catch (Exception e) {
            System.err.println("[SaleService] Error al guardar venta: " + e.getMessage());
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // Exportación de informes
    // -------------------------------------------------------------------------

    /**
     * Descarga los bytes del informe CSV de una venta desde el backend.
     *
     * @param saleId ID de la venta.
     * @return Array de bytes del CSV, o {@code null} si hay error.
     */
    public byte[] fetchSaleExcel(Long saleId) {
        return fetchBytes(SALES_URL + "/" + saleId + "/excel", "Excel");
    }

    /**
     * Descarga los bytes de la factura PDF de una venta desde el backend.
     *
     * @param saleId ID de la venta.
     * @return Array de bytes del PDF, o {@code null} si hay error.
     */
    public byte[] fetchSalePdf(Long saleId) {
        return fetchBytes(SALES_URL + "/" + saleId + "/pdf", "PDF");
    }

    // -------------------------------------------------------------------------
    // Auxiliares privados
    // -------------------------------------------------------------------------

    /** Método reutilizable para descargar contenido binario (PDF, Excel) desde el backend. */
    private byte[] fetchBytes(String url, String fileType) {
        try {
            HttpRequest request = authenticatedRequest(url).GET().build();
            HttpResponse<byte[]> response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());

            if (response.statusCode() == 200) {
                return response.body();
            }
            System.err.println("[SaleService] Error al descargar " + fileType + ". Código: " + response.statusCode());

        } catch (Exception e) {
            System.err.println("[SaleService] Error de red al exportar " + fileType + ": " + e.getMessage());
        }
        return null;
    }
}
