package com.tony.erp.controller;

import com.tony.erp.util.SessionManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Controlador JavaFX del Dashboard principal del ERP.
 *
 * Responsabilidades:
 *   - Controlar el menú lateral de navegación entre módulos.
 *   - Aplicar control de acceso visual según el rol del usuario (ADMIN / EMPLOYEE).
 *   - Cargar cada módulo (Productos, Clientes, Ventas, Usuarios) en el área central.
 *   - Gestionar el logout limpiando la sesión y volviendo a la pantalla de Login.
 *
 * Arquitectura de navegación:
 *   El Dashboard actúa como "shell": tiene un StackPane central ({@code contentArea})
 *   donde se inyectan los diferentes FXML de cada módulo. Esto evita abrir ventanas
 *   nuevas y da una experiencia de SPA (Single Page Application).
 */
public class DashboardController {

    // -------------------------------------------------------------------------
    // Componentes FXML
    // -------------------------------------------------------------------------

    @FXML private Button    btnProductos;
    @FXML private Button    btnClientes;
    @FXML private Button    btnVentas;
    @FXML private Button    btnUsuarios;
    @FXML private Button    btnCerrarSesion;

    /** Área central donde se cargan los diferentes módulos del ERP. */
    @FXML private StackPane contentArea;

    // -------------------------------------------------------------------------
    // Rutas FXML de cada módulo (centralizado para facilitar el mantenimiento)
    // -------------------------------------------------------------------------

    private static final String FXML_PRODUCTOS = "/com/tony/erp/products-view.fxml";
    private static final String FXML_CLIENTES  = "/com/tony/erp/clients-view.fxml";
    private static final String FXML_VENTAS    = "/com/tony/erp/sales-view.fxml";
    private static final String FXML_USUARIOS  = "/com/tony/erp/users-view.fxml";
    private static final String FXML_LOGIN     = "/com/tony/erp/login-view.fxml";

    // -------------------------------------------------------------------------
    // Ciclo de vida FXML
    // -------------------------------------------------------------------------

    /**
     * Inicializa el Dashboard aplicando las restricciones de acceso según el rol.
     * Solo los administradores ven el módulo de gestión de usuarios.
     */
    @FXML
    public void initialize() {
        String role = SessionManager.getInstance().getRole();
        boolean isAdmin = "ROLE_ADMIN".equalsIgnoreCase(role);

        // El botón de Usuarios solo es visible para administradores
        // setManaged(false) evita que ocupe espacio en el layout cuando está oculto
        btnUsuarios.setVisible(isAdmin);
        btnUsuarios.setManaged(isAdmin);
    }

    // -------------------------------------------------------------------------
    // Handlers de navegación
    // -------------------------------------------------------------------------

    @FXML
    private void handleMostrarProductos() {
        loadModule(FXML_PRODUCTOS, "Productos");
    }

    @FXML
    private void handleMostrarClientes() {
        loadModule(FXML_CLIENTES, "Clientes");
    }

    @FXML
    private void handleMostrarVentas() {
        loadModule(FXML_VENTAS, "Ventas");
    }

    @FXML
    private void handleMostrarUsuarios() {
        loadModule(FXML_USUARIOS, "Usuarios");
    }

    /**
     * Cierra la sesión del usuario:
     *   1. Limpia el token y los datos de sesión del {@link SessionManager}.
     *   2. Cierra la ventana del Dashboard.
     *   3. Vuelve a mostrar la pantalla de Login.
     */
    @FXML
    private void handleCerrarSesion() {
        SessionManager.getInstance().clearSession();

        Platform.runLater(() -> {
            try {
                Stage dashboardStage = (Stage) btnCerrarSesion.getScene().getWindow();
                dashboardStage.close();

                FXMLLoader loader = new FXMLLoader(getClass().getResource(FXML_LOGIN));
                Parent root = loader.load();

                Scene loginScene = new Scene(root);

                Stage loginStage = new Stage();
                loginStage.setTitle("ERP Corporativo — Iniciar Sesión");

                // ✔️ AÑADE ESTA LÍNEA
                loginStage.getIcons().add(new Image(getClass().getResourceAsStream("/com/tony/erp/icono-erp.png")));

                loginStage.setScene(loginScene);
                loginStage.setResizable(false);
                loginStage.show();

            } catch (Exception e) {
                System.err.println("[DashboardController] Error al volver al Login: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }




    // -------------------------------------------------------------------------
    // Métodos privados
    // -------------------------------------------------------------------------

    /**
     * Carga un módulo FXML en el área central del Dashboard.
     *
     * Si el FXML no se puede cargar (ruta incorrecta, error de parseo),
     * el error se registra en consola pero la app no se cierra.
     *
     * @param fxmlPath  Ruta del recurso FXML dentro del classpath.
     * @param moduleName Nombre descriptivo del módulo (para logs).
     */
    private void loadModule(String fxmlPath, String moduleName) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();



            // Sustituimos el contenido anterior por el nuevo módulo
            contentArea.getChildren().setAll(view);

        } catch (Exception e) {
            System.err.println("[DashboardController] Error al cargar el módulo '"
                    + moduleName + "' desde: " + fxmlPath);
            e.printStackTrace();
        }
    }
}
