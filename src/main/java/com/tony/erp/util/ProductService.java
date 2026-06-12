package com.tony.erp.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tony.erp.model.Product;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

/**
 * Servicio HTTP del frontend para acceder al catálogo de productos del backend.
 *
 * Todas las peticiones incluyen automáticamente el token JWT de la sesión
 * a través de {@link BaseHttpService#authenticatedRequest(String)}.
 */
public class ProductService extends BaseHttpService {

    private static final String PRODUCTS_URL = SERVER_BASE_URL + "/api/products";
    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Obtiene la lista de productos activos desde el backend.
     *
     * @return Lista de productos, o una lista vacía si ocurre algún error.
     */
    public List<Product> fetchActiveProducts() {
        try {
            HttpRequest request = authenticatedRequest(PRODUCTS_URL).GET().build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return mapper.readValue(response.body(), new TypeReference<List<Product>>() {});
            }
            System.err.println("[ProductService] Error al cargar productos. Código: " + response.statusCode());

        } catch (Exception e) {
            System.err.println("[ProductService] Error de red: " + e.getMessage());
        }
        return new ArrayList<>();
    }
}
