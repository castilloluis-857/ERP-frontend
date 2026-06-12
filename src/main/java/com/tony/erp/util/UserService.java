package com.tony.erp.util;

import com.google.gson.Gson;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

/**
 * Servicio HTTP del frontend responsable de la autenticación con el backend.
 *
 * Único método público: {@link #autenticar(String, String)}, que envía las
 * credenciales al endpoint de login y devuelve la respuesta JSON como String
 * para que el controlador la parsee.
 */
public class UserService extends BaseHttpService {

    private static final String LOGIN_URL = SERVER_BASE_URL + "/api/usuarios/login";
    private final Gson gson = new Gson();

    /**
     * Envía las credenciales al backend y devuelve la respuesta JSON.
     *
     * @param username Nombre de usuario.
     * @param password Contraseña en texto plano.
     * @return Cuerpo de la respuesta HTTP como String (JSON con token, rol y usuario).
     * @throws Exception si ocurre un error de red.
     */
    public String autenticar(String username, String password) throws Exception {
        String requestBody = gson.toJson(Map.of("username", username, "password", password));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(java.net.URI.create(LOGIN_URL))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return response.body();
    }
}
