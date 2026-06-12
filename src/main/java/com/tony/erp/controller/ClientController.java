package com.tony.erp.controller;

import com.tony.erp.model.Client;
import com.tony.erp.util.AlertUtil;
import com.tony.erp.util.ClientService;
import com.tony.erp.util.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

/**
 * Controlador JavaFX del módulo de gestión de clientes.
 *
 * Funcionalidades:
 *   - Listado con búsqueda en tiempo real (por nombre, NIF o email).
 *   - Formulario para crear y editar clientes (el modo se detecta por el ID).
 *   - Borrado lógico del cliente (desactivación, no eliminación física).
 *   - Control de acceso: el botón "Eliminar" solo es visible para ROLE_ADMIN.
 *
 * El estado de selección se mantiene en {@code selectedClient}.
 * Si es {@code null}, el formulario está en modo "Nuevo cliente".
 * Si tiene valor, está en modo "Editar cliente".
 */
public class ClientController {

    // -------------------------------------------------------------------------
    // Componentes FXML — Tabla
    // -------------------------------------------------------------------------

    @FXML private TextField txtBuscar;
    @FXML private TableView<Client>              tblClients;
    @FXML private TableColumn<Client, Long>      colId;
    @FXML private TableColumn<Client, String>    colNif;
    @FXML private TableColumn<Client, String>    colName;
    @FXML private TableColumn<Client, String>    colEmail;
    @FXML private TableColumn<Client, String>    colPhone;
    @FXML private TableColumn<Client, String>    colStatus;

    // -------------------------------------------------------------------------
    // Componentes FXML — Formulario
    // -------------------------------------------------------------------------

    @FXML private TextField txtFormId;
    @FXML private TextField txtNif;
    @FXML private TextField txtName;
    @FXML private TextField txtEmail;
    @FXML private TextField txtPhone;

    @FXML private Button btnGuardar;
    @FXML private Button btnEliminar;

    // -------------------------------------------------------------------------
    // Estado interno
    // -------------------------------------------------------------------------

    private final ClientService clientService = new ClientService();
    private final ObservableList<Client> masterList = FXCollections.observableArrayList();

    /** Cliente actualmente seleccionado en la tabla. {@code null} = modo "nuevo". */
    private Client selectedClient = null;

    // -------------------------------------------------------------------------
    // Ciclo de vida FXML
    // -------------------------------------------------------------------------

    @FXML
    public void initialize() {
        setupTableColumns();
        setupSearchFilter();
        setupSelectionListener();
        setupRoleBasedAccess();
        loadClients();
    }

    // -------------------------------------------------------------------------
    // Handlers FXML
    // -------------------------------------------------------------------------

    /**
     * Crea un cliente nuevo (si {@code selectedClient} es null) o
     * actualiza el cliente seleccionado.
     */
    @FXML
    private void handleGuardarCliente() {
        String nif  = txtNif.getText().trim();
        String name = txtName.getText().trim();

        if (nif.isEmpty() || name.isEmpty()) {
            AlertUtil.mostrar("Campos obligatorios", "El NIF y el nombre son requeridos.", Alert.AlertType.WARNING);
            return;
        }

        String  email = txtEmail.getText().trim();
        String  phone = txtPhone.getText().trim();
        boolean success;

        if (selectedClient == null) {
            // Modo: crear nuevo cliente
            Client newClient = new Client(null, nif, name, email, phone, true);
            success = clientService.createClient(newClient);
        } else {
            // Modo: editar cliente existente
            Client updated = new Client(selectedClient.getId(), nif, name, email, phone, selectedClient.isActive());
            success = clientService.updateClient(selectedClient.getId(), updated);
        }

        if (success) {
            AlertUtil.mostrar("Éxito", "Cliente guardado correctamente.", Alert.AlertType.INFORMATION);
            clearForm();
            loadClients();
        } else {
            AlertUtil.error("Error", "No se pudo guardar el cliente. Verifica los datos e inténtalo de nuevo.");
        }
    }

    /**
     * Solicita confirmación y realiza el borrado lógico del cliente seleccionado.
     */
    @FXML
    private void handleEliminarCliente() {
        if (selectedClient == null) {
            AlertUtil.mostrar("Sin selección", "Selecciona un cliente de la tabla para eliminarlo.", Alert.AlertType.WARNING);
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Desactivar al cliente: " + selectedClient.getName() + "?\nSus ventas históricas se conservarán.",
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        confirm.setTitle("Confirmar desactivación");

        if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;

        boolean success = clientService.deleteClient(selectedClient.getId());

        if (success) {
            AlertUtil.mostrar("Éxito", "Cliente desactivado correctamente.", Alert.AlertType.INFORMATION);
            clearForm();
            loadClients();
        } else {
            AlertUtil.error("Error", "No se pudo desactivar el cliente.");
        }
    }

    /**
     * Limpia el formulario y deselecciona la tabla.
     * Anotado con @FXML para que también pueda llamarse desde el botón "Limpiar" del FXML.
     */
    @FXML
    private void limpiarFormulario() {
        clearForm();
    }

    // -------------------------------------------------------------------------
    // Métodos privados
    // -------------------------------------------------------------------------

    private void loadClients() {
        List<Client> clients = clientService.fetchActiveClients();
        masterList.setAll(clients);
    }

    private void setupTableColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNif.setCellValueFactory(new PropertyValueFactory<>("nif"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));

        // La columna de estado muestra un indicador visual del estado activo/inactivo
        colStatus.setCellValueFactory(cell -> {
            boolean active = cell.getValue().isActive();
            return new SimpleStringProperty(active ? "🟢 Activo" : "🔴 Inactivo");
        });
    }

    /** Aplica un filtro de búsqueda en tiempo real sobre nombre, NIF y email. */
    private void setupSearchFilter() {
        FilteredList<Client> filtered = new FilteredList<>(masterList, c -> true);
        tblClients.setItems(filtered);

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) ->
            filtered.setPredicate(client -> {
                if (newVal == null || newVal.trim().isEmpty()) return true;
                String keyword = newVal.toLowerCase().trim();
                return (client.getName()  != null && client.getName().toLowerCase().contains(keyword))
                    || (client.getNif()   != null && client.getNif().toLowerCase().contains(keyword))
                    || (client.getEmail() != null && client.getEmail().toLowerCase().contains(keyword));
            })
        );
    }

    /** Rellena el formulario con los datos del cliente seleccionado en la tabla. */
    private void setupSelectionListener() {
        tblClients.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel == null) return;
            selectedClient = newSel;
            txtFormId.setText(String.valueOf(newSel.getId()));
            txtNif.setText(newSel.getNif());
            txtName.setText(newSel.getName());
            txtEmail.setText(newSel.getEmail() != null ? newSel.getEmail() : "");
            txtPhone.setText(newSel.getPhone() != null ? newSel.getPhone() : "");
        });
    }

    /** El botón "Eliminar" solo es visible y operativo para ROLE_ADMIN. */
    private void setupRoleBasedAccess() {
        boolean isAdmin = "ROLE_ADMIN".equalsIgnoreCase(SessionManager.getInstance().getRole());
        btnEliminar.setVisible(isAdmin);
        btnEliminar.setManaged(isAdmin);
    }

    /** Limpia el formulario y resetea el estado de selección. */
    private void clearForm() {
        selectedClient = null;
        tblClients.getSelectionModel().clearSelection();
        txtFormId.clear();
        txtNif.clear();
        txtName.clear();
        txtEmail.clear();
        txtPhone.clear();
    }
}
