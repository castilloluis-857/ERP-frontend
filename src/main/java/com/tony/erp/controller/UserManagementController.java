package com.tony.erp.controller;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.tony.erp.model.User;
import com.tony.erp.util.AlertUtil;
import com.tony.erp.util.BaseHttpService;
import com.tony.erp.util.SessionManager;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

/**
 * Controlador JavaFX del módulo de gestión de usuarios (solo accesible para ROLE_ADMIN).
 *
 * Modos del formulario:
 *   - Sin ID (campo txtFormId vacío) → ALTA de nuevo usuario.
 *   - Con ID (usuario seleccionado de la tabla) → MODIFICAR contraseña/nombre de usuario existente.
 *
 * Restricciones de seguridad aplicadas:
 *   - Un administrador no puede eliminar su propia cuenta (evitar bloqueo del sistema).
 *   - La contraseña nunca se descarga del servidor por la API (campo vacío al seleccionar).
 *   - Longitud mínima de contraseña: 4 caracteres.
 */
public class UserManagementController extends BaseHttpService {

    private static final String USERS_API_URL = SERVER_BASE_URL + "/api/usuarios";

    // -------------------------------------------------------------------------
    // Componentes FXML — Tabla
    // -------------------------------------------------------------------------

    @FXML private TextField txtBuscar;
    @FXML private TableView<User>              tblUsers;
    @FXML private TableColumn<User, Long>      colId;
    @FXML private TableColumn<User, String>    colUsername;
    @FXML private TableColumn<User, String>    colEmail;
    @FXML private TableColumn<User, String>    colRol;
    @FXML private TableColumn<User, String>    colStatus;

    // -------------------------------------------------------------------------
    // Componentes FXML — Formulario
    // -------------------------------------------------------------------------

    @FXML private TextField     txtFormId;
    @FXML private TextField     txtUsername;
    @FXML private TextField     txtEmail;
    @FXML private PasswordField txtPassword;
    @FXML private ComboBox<String> cmbRol;

    @FXML private Button btnGuardar;
    @FXML private Button btnEliminar;

    // -------------------------------------------------------------------------
    // Estado interno
    // -------------------------------------------------------------------------

    private final Gson gson = new Gson();
    private final ObservableList<User> userList = FXCollections.observableArrayList();

    // -------------------------------------------------------------------------
    // Ciclo de vida FXML
    // -------------------------------------------------------------------------

    @FXML
    public void initialize() {
        setupTableColumns();
        setupSearchFilter();
        setupSelectionListener();
        setupRoleComboBox();
        loadUsersFromServer();
    }

    // -------------------------------------------------------------------------
    // Handlers FXML
    // -------------------------------------------------------------------------

    /**
     * Detecta el modo automáticamente:
     *   - Sin ID → registra un nuevo usuario con el rol seleccionado.
     *   - Con ID → actualiza el nombre y/o contraseña del usuario seleccionado.
     */
    @FXML
    private void handleGuardarUsuario() {
        String idText  = txtFormId.getText().trim();
        boolean isEdit = !idText.isEmpty();

        if (isEdit) {
            handleEditUser(idText);
        } else {
            handleCreateUser();
        }
    }

    /**
     * Elimina físicamente el usuario seleccionado tras confirmación.
     * No se puede eliminar al usuario actualmente en sesión.
     */
    @FXML
    private void handleEliminarUsuario() {
        User selected = tblUsers.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.mostrar("Sin selección", "Selecciona un usuario de la tabla.", Alert.AlertType.WARNING);
            return;
        }

        // Prevención: el admin no puede eliminarse a sí mismo
        String currentUser = SessionManager.getInstance().getUsuario();
        if (selected.getUsername().equals(currentUser)) {
            AlertUtil.error("Acción no permitida", "No puedes eliminar tu propia cuenta de usuario.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar definitivamente al usuario: " + selected.getUsername() + "?",
                ButtonType.OK, ButtonType.CANCEL);
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        HttpRequest request = authenticatedRequest(USERS_API_URL + "/" + selected.getId())
                .DELETE().build();

        sendAsync(request, response -> {
            if (response.statusCode() == 200 || response.statusCode() == 204) {
                AlertUtil.mostrar("Éxito", "Usuario eliminado correctamente.", Alert.AlertType.INFORMATION);
                clearForm();
                loadUsersFromServer();
            } else {
                AlertUtil.error("Error del servidor",
                        "El servidor no permitió la operación. Código: " + response.statusCode());
            }
        });
    }

    /** Limpia el formulario y deselecciona la tabla. */
    @FXML
    private void limpiarFormulario() {
        clearForm();
    }

    // -------------------------------------------------------------------------
    // Métodos privados — Modos del formulario
    // -------------------------------------------------------------------------

    /**
     * Alta de nuevo usuario: envía POST /api/usuarios/registro.
     * Requiere: nombre, email, contraseña y rol.
     */
    private void handleCreateUser() {
        String username = txtUsername.getText().trim();
        String email    = txtEmail.getText().trim();
        String password = txtPassword.getText().trim();
        String role     = cmbRol.getValue();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || role == null) {
            AlertUtil.mostrar("Campos incompletos",
                    "Rellena todos los campos para registrar un nuevo usuario.", Alert.AlertType.WARNING);
            return;
        }

        if (password.length() < 4) {
            AlertUtil.mostrar("Contraseña débil", "La contraseña debe tener al menos 4 caracteres.", Alert.AlertType.WARNING);
            return;
        }

        User newUser = new User();
        newUser.setUsername(username);
        newUser.setEmail(email);
        newUser.setPassword(password);
        newUser.setActive(true);

        HttpRequest request = authenticatedRequest(USERS_API_URL + "/registro")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(newUser)))
                .build();

        sendAsync(request, response -> {
            if (response.statusCode() == 200 || response.statusCode() == 201) {
                AlertUtil.mostrar("Éxito", "Usuario registrado correctamente.", Alert.AlertType.INFORMATION);
                clearForm();
                loadUsersFromServer();
            } else {
                AlertUtil.error("Error al registrar",
                        "El servidor rechazó la solicitud. Código: " + response.statusCode());
            }
        });
    }

    /**
     * Edición de usuario existente: envía PUT /api/usuarios/admin/{id}.
     * Permite cambiar el nombre de usuario y/o la contraseña.
     * La contraseña es opcional: si está vacía, el backend conserva la actual.
     */
    private void handleEditUser(String idText) {
        String password = txtPassword.getText().trim();

        if (password.isEmpty()) {
            AlertUtil.mostrar("Contraseña requerida",
                    "Introduce la nueva contraseña para el usuario.", Alert.AlertType.WARNING);
            return;
        }

        if (password.length() < 4) {
            AlertUtil.mostrar("Contraseña débil", "La contraseña debe tener al menos 4 caracteres.", Alert.AlertType.WARNING);
            return;
        }

        try {
            Long userId      = Long.parseLong(idText);
            String username  = txtUsername.getText().trim();
            String jsonPayload = gson.toJson(
                    new java.util.HashMap<>() {{
                        put("nuevoNombre", username);
                        put("nuevaPasswordPlain", password);
                    }}
            );

            HttpRequest request = authenticatedRequest(USERS_API_URL + "/admin/" + userId)
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .build();

            sendAsync(request, response -> {
                if (response.statusCode() == 200 || response.statusCode() == 204) {
                    AlertUtil.mostrar("Éxito", "Usuario actualizado correctamente.", Alert.AlertType.INFORMATION);
                    clearForm();
                    loadUsersFromServer();
                } else {
                    AlertUtil.error("Error al actualizar",
                            "El servidor rechazó la operación. Código: " + response.statusCode());
                }
            });

        } catch (NumberFormatException e) {
            AlertUtil.error("ID inválido", "El ID del usuario no es un número válido.");
        }
    }

    // -------------------------------------------------------------------------
    // Métodos privados — Carga de datos
    // -------------------------------------------------------------------------

    private void loadUsersFromServer() {
        HttpRequest request = authenticatedRequest(USERS_API_URL).GET().build();

        new Thread(() -> {
            try {
                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() == 200) {
                    List<User> list = gson.fromJson(response.body(),
                            new TypeToken<List<User>>() {}.getType());
                    Platform.runLater(() -> userList.setAll(list));
                } else {
                    System.err.println("[UserManagementController] Error al cargar usuarios: " + response.statusCode());
                }
            } catch (Exception e) {
                System.err.println("[UserManagementController] Error de red: " + e.getMessage());
            }
        }).start();
    }

    // -------------------------------------------------------------------------
    // Métodos privados — Configuración de componentes
    // -------------------------------------------------------------------------

    private void setupTableColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        // Extrae el nombre del primer rol del usuario
        colRol.setCellValueFactory(cell -> {
            User u = cell.getValue();
            if (u.getRoles() != null && !u.getRoles().isEmpty()) {
                return new SimpleStringProperty(u.getRoles().iterator().next().getName());
            }
            return new SimpleStringProperty("ROLE_EMPLOYEE");
        });

        // Indicador visual del estado activo/inactivo
        colStatus.setCellValueFactory(cell -> {
            boolean active = cell.getValue().isActive();
            return new SimpleStringProperty(active ? "🟢 Activo" : "🔴 Inactivo");
        });
    }

    private void setupSearchFilter() {
        FilteredList<User> filtered = new FilteredList<>(userList, u -> true);
        tblUsers.setItems(filtered);

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) ->
            filtered.setPredicate(user -> {
                if (newVal == null || newVal.trim().isEmpty()) return true;
                String keyword = newVal.toLowerCase().trim();
                return (user.getUsername() != null && user.getUsername().toLowerCase().contains(keyword))
                    || (user.getEmail()    != null && user.getEmail().toLowerCase().contains(keyword));
            })
        );
    }

    /** Rellena el formulario al seleccionar un usuario. La contraseña nunca se descarga. */
    private void setupSelectionListener() {
        tblUsers.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel == null) return;
            txtFormId.setText(String.valueOf(newSel.getId()));
            txtUsername.setText(newSel.getUsername());
            txtEmail.setText(newSel.getEmail());
            txtPassword.clear(); // Por seguridad, la contraseña no se muestra nunca

            if (newSel.getRoles() != null && !newSel.getRoles().isEmpty()) {
                cmbRol.setValue(newSel.getRoles().iterator().next().getName());
            } else {
                cmbRol.setValue("ROLE_EMPLOYEE");
            }
        });
    }

    private void setupRoleComboBox() {
        cmbRol.setItems(FXCollections.observableArrayList("ROLE_ADMIN", "ROLE_EMPLOYEE"));
    }

    private void clearForm() {
        txtFormId.clear();
        txtUsername.clear();
        txtEmail.clear();
        txtPassword.clear();
        cmbRol.setValue(null);
        tblUsers.getSelectionModel().clearSelection();
    }

    /**
     * Ejecuta una petición en hilo secundario y devuelve el resultado al hilo de UI.
     */
    private void sendAsync(HttpRequest request, java.util.function.Consumer<HttpResponse<String>> callback) {
        new Thread(() -> {
            try {
                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                Platform.runLater(() -> callback.accept(response));
            } catch (Exception e) {
                Platform.runLater(() -> AlertUtil.error("Error de red", "No se pudo conectar con el servidor."));
            }
        }).start();
    }
}
