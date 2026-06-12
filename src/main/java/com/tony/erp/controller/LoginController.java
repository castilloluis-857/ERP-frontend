package com.tony.erp.controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.tony.erp.ERPApplication;
import com.tony.erp.util.SessionManager;
import com.tony.erp.util.UserService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * Controlador JavaFX de la pantalla de Login.
 *
 * Flujo:
 *   1. El usuario introduce nombre y contraseña.
 *   2. Se envía la petición al backend en un hilo secundario (para no bloquear la UI).
 *   3. Si el login es correcto, se guarda el JWT en {@link SessionManager} y se abre el Dashboard.
 *   4. Si falla, se muestra un mensaje de error al usuario sin cerrar la ventana.
 */
public class LoginController {

    // -------------------------------------------------------------------------
    // Componentes FXML (inyectados automáticamente al cargar el FXML)
    // -------------------------------------------------------------------------

    @FXML private TextField     txtUsuario;
    @FXML private PasswordField txtPassword;

    /** Etiqueta donde se muestran los mensajes de error o estado al usuario. */
    @FXML private Label lblMensaje;

    // -------------------------------------------------------------------------
    // Dependencias
    // -------------------------------------------------------------------------

    private final UserService userService = new UserService();
    private final Gson        gson        = new Gson();

    // -------------------------------------------------------------------------
    // Ciclo de vida FXML
    // -------------------------------------------------------------------------

    /**
     * Método invocado automáticamente por JavaFX al terminar de cargar el FXML.
     * Comprueba si ya existe una sesión activa (caso poco habitual, pero posible
     * si el usuario navega hacia atrás sin hacer logout).
     */
    @FXML
    public void initialize() {
        if (SessionManager.getInstance().isLoggedIn()) {
            lblMensaje.setText("Sesión previa detectada. Por favor, cierra sesión antes de continuar.");
        }
    }

    // -------------------------------------------------------------------------
    // Handlers de la vista
    // -------------------------------------------------------------------------

    /**
     * Maneja el evento de clic en el botón "Iniciar Sesión".
     *
     * Validaciones locales antes de llamar al backend:
     *   - Usuario y contraseña no pueden estar vacíos.
     *
     * La petición HTTP se lanza en un hilo secundario para evitar que la interfaz
     * se congele mientras espera la respuesta del servidor.
     */
    @FXML
    protected void onLoginButtonClick() {
        String username = txtUsuario.getText();
        String password = txtPassword.getText();

        // Normalizamos: eliminamos espacios accidentales al copiar-pegar
        String trimmedUser = (username != null) ? username.trim() : "";
        String trimmedPass = (password != null) ? password.trim() : "";

        if (trimmedUser.isEmpty() || trimmedPass.isEmpty()) {
            setErrorMessage("Por favor, rellena todos los campos.");
            return;
        }

        setInfoMessage("Conectando con el servidor...");

        // Petición de red en hilo secundario (nunca bloquear el hilo JavaFX Application Thread)
        new Thread(() -> {
            try {
                String responseJson = userService.autenticar(trimmedUser, trimmedPass);

                if (responseJson == null || responseJson.trim().isEmpty()) {
                    throw new RuntimeException("Respuesta vacía del servidor.");
                }

                JsonObject json  = gson.fromJson(responseJson, JsonObject.class);
                boolean    exito = json.has("exito") && json.get("exito").getAsBoolean();

                if (exito) {
                    handleLoginSuccess(json);
                } else {
                    String errorMsg = json.has("mensaje")
                            ? json.get("mensaje").getAsString()
                            : "Usuario o contraseña incorrectos.";
                    Platform.runLater(() -> setErrorMessage(errorMsg));
                }

            } catch (Exception e) {
                Platform.runLater(() ->
                    setErrorMessage("No se pudo conectar con el servidor. Verifica que el backend esté activo.")
                );
            }
        }).start();
    }

    // -------------------------------------------------------------------------
    // Métodos privados
    // -------------------------------------------------------------------------

    /**
     * Procesa una respuesta de login exitosa:
     *   1. Guarda el token y los datos del usuario en {@link SessionManager}.
     *   2. Abre el Dashboard en el hilo de la UI.
     *   3. Cierra la ventana de login.
     *
     * @param json Objeto JSON con los campos "token", "rol" y "usuario".
     */
    private void handleLoginSuccess(JsonObject json) {
        String token    = json.get("token").getAsString();
        String role     = json.get("rol").getAsString();
        String username = json.get("usuario").getAsString();

        // Guardamos la sesión de forma global antes de volver al hilo de UI
        SessionManager session = SessionManager.getInstance();
        session.setToken(token);
        session.setUsername(username);
        session.setRole(role);

        Platform.runLater(() -> {
            try {
                // Cerramos la ventana de login
                Stage loginStage = (Stage) txtUsuario.getScene().getWindow();
                loginStage.close();

                // Cargamos y mostramos el Dashboard
                FXMLLoader loader = new FXMLLoader(ERPApplication.class.getResource("dashboard-view.fxml"));
                Scene dashboardScene = new Scene(loader.load(), 1200, 800);

                Stage dashboardStage = new Stage();
                dashboardStage.getIcons().add(new Image(getClass().getResourceAsStream("/com/tony/erp/icono-erp.png")));

                dashboardStage.setTitle("ERP Corporativo — " + username + " [" + role + "]");
                dashboardStage.setScene(dashboardScene);
                dashboardStage.show();

            } catch (Exception e) {
                setErrorMessage("Error al cargar la pantalla principal. Contacta con soporte.");
                e.printStackTrace();
            }
        });
    }

    /** Muestra un mensaje de error en rojo en el label de estado. */
    private void setErrorMessage(String message) {
        lblMensaje.setText(message);
        lblMensaje.setStyle("-fx-text-fill: #e74c3c;");
    }

    /** Muestra un mensaje informativo en azul en el label de estado. */
    private void setInfoMessage(String message) {
        lblMensaje.setText(message);
        lblMensaje.setStyle("-fx-text-fill: #3498db;");
    }
}
