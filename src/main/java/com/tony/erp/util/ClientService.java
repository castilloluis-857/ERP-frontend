package com.tony.erp.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tony.erp.model.Client;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

/**
 * Servicio HTTP del frontend para la gestión de clientes.
 *
 * Encapsula todas las llamadas al endpoint /api/clients del backend,
 * añadiendo automáticamente el token JWT de la sesión.
 */
public class ClientService extends BaseHttpService {

    private static final String CLIENTS_URL = SERVER_BASE_URL + "/api/clients";
    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Obtiene todos los clientes activos.
     *
     * @return Lista de clientes activos, o lista vacía si ocurre un error.
     */
    public List<Client> fetchActiveClients() {
        try {
            HttpRequest request = authenticatedRequest(CLIENTS_URL).GET().build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return mapper.readValue(response.body(), new TypeReference<List<Client>>() {});
            }
            System.err.println("[ClientService] Error al cargar clientes. Código: " + response.statusCode());

        } catch (Exception e) {
            System.err.println("[ClientService] Error de red: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    /**
     * Crea un nuevo cliente en el backend.
     *
     * @param client Datos del cliente a crear.
     * @return {@code true} si el servidor respondió 200 o 201.
     */
    public boolean createClient(Client client) {
        try {
            String body = mapper.writeValueAsString(client);
            HttpRequest request = authenticatedRequest(CLIENTS_URL)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 200 || response.statusCode() == 201;

        } catch (Exception e) {
            System.err.println("[ClientService] Error al crear cliente: " + e.getMessage());
            return false;
        }
    }

    /**
     * Actualiza un cliente existente.
     *
     * @param id     ID del cliente a actualizar.
     * @param client Nuevos datos del cliente.
     * @return {@code true} si el servidor respondió 200.
     */
    public boolean updateClient(Long id, Client client) {
        try {
            String body = mapper.writeValueAsString(client);
            HttpRequest request = authenticatedRequest(CLIENTS_URL + "/" + id)
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 200;

        } catch (Exception e) {
            System.err.println("[ClientService] Error al actualizar cliente: " + e.getMessage());
            return false;
        }
    }

    /**
     * Realiza el borrado lógico de un cliente (lo desactiva).
     *
     * @param id ID del cliente a desactivar.
     * @return {@code true} si el servidor respondió 200 o 204.
     */
    public boolean deleteClient(Long id) {
        try {
            HttpRequest request = authenticatedRequest(CLIENTS_URL + "/" + id).DELETE().build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 200 || response.statusCode() == 204;

        } catch (Exception e) {
            System.err.println("[ClientService] Error al eliminar cliente: " + e.getMessage());
            return false;
        }
    }
}
