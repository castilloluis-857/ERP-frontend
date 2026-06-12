package com.tony.erp.util;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;

/**
 * Clase base abstracta para los servicios HTTP del frontend.
 *
 * Centraliza la lógica común de autenticación: todos los servicios que extiendan
 * esta clase obtienen automáticamente un builder de petición preconfigurado con el
 * token JWT de la sesión activa.
 *
 * Patrón utilizado: Template Method — la lógica común está aquí; los detalles
 * (URLs, parseo) están en cada subclase.
 */
public abstract class BaseHttpService {

    /** Cliente HTTP compartido: reutilizar una sola instancia es más eficiente. */
    protected final HttpClient httpClient = HttpClient.newHttpClient();

    /** URL base del servidor backend. Centralizada para cambiarla en un solo lugar. */
    protected static final String SERVER_BASE_URL = "http://localhost:8080";

    /**
     * Prepara un constructor de petición HTTP con la cabecera de autorización JWT ya añadida.
     *
     * Si no hay sesión activa (token nulo), la petición se envía sin cabecera de autorización
     * y el backend la rechazará con 401 si la ruta está protegida.
     *
     * @param url URL completa del endpoint.
     * @return Builder preconfigurado con la URL y, si existe, el header "Authorization: Bearer <token>".
     */
    protected HttpRequest.Builder authenticatedRequest(String url) {
        HttpRequest.Builder builder = HttpRequest.newBuilder().uri(URI.create(url));

        String token = SessionManager.getInstance().getToken();
        if (token != null && !token.trim().isEmpty()) {
            builder.header("Authorization", "Bearer " + token);
        }

        return builder;
    }
}
