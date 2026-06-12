package com.tony.erp.controller;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.tony.erp.model.Category;
import com.tony.erp.model.Product;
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
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileOutputStream;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

/**
 * Controlador JavaFX del módulo de gestión de productos.
 *
 * Exportación de catálogo:
 *   PDF  → GET /api/export/products/pdf   (backend: ExportController)
 *   Excel→ GET /api/export/products/excel (backend: ExportController)
 *
 * NOTA: Las URLs de exportación apuntan a /api/export/products/,
 * que es el ExportController del backend, NO al /api/products/ del ProductController.
 *
 * Control de acceso:
 *   - btnGuardar y btnEliminar solo visibles para ROLE_ADMIN.
 *   - btnExportExcel y btnExportPdf disponibles para todos los roles autenticados.
 */
public class ProductController extends BaseHttpService {

    // -------------------------------------------------------------------------
    // URLs de los endpoints del backend
    // -------------------------------------------------------------------------

    /** Endpoint del ProductController: CRUD de productos */
    private static final String PRODUCTS_API     = SERVER_BASE_URL + "/api/products";

    /** Endpoint del ExportController: exportación del catálogo completo */
    private static final String EXPORT_PDF_URL   = SERVER_BASE_URL + "/api/products/export/pdf";
    private static final String EXPORT_EXCEL_URL = SERVER_BASE_URL + "/api/products/export/excel";

    /** Endpoint del CategoryController: listado de categorías */
    private static final String CATEGORIES_API   = SERVER_BASE_URL + "/api/categories";

    // -------------------------------------------------------------------------
    // Componentes FXML — Tabla
    // -------------------------------------------------------------------------

    @FXML private TextField txtBuscar;
    @FXML private TableView<Product>              tblProducts;
    @FXML private TableColumn<Product, Long>      colId;
    @FXML private TableColumn<Product, String>    colName;
    @FXML private TableColumn<Product, String>    colDescription;
    @FXML private TableColumn<Product, Double>    colPrice;
    @FXML private TableColumn<Product, Integer>   colStock;
    @FXML private TableColumn<Product, String>    colCategoryName;

    // -------------------------------------------------------------------------
    // Componentes FXML — Formulario
    // -------------------------------------------------------------------------

    @FXML private TextField  txtFormId;
    @FXML private TextField  txtFormName;
    @FXML private TextArea   txtFormDescription;
    @FXML private TextField  txtFormPrice;
    @FXML private TextField  txtFormStock;
    @FXML private ComboBox<Category> cmbCategory;

    @FXML private Button btnGuardar;
    @FXML private Button btnEliminar;

    // -------------------------------------------------------------------------
    // Estado interno
    // -------------------------------------------------------------------------

    private final Gson gson = new Gson();
    private final ObservableList<Category> categoryList = FXCollections.observableArrayList();
    private final ObservableList<Product>  productList  = FXCollections.observableArrayList();

    // -------------------------------------------------------------------------
    // Ciclo de vida FXML
    // -------------------------------------------------------------------------

    @FXML
    public void initialize() {
        setupTableColumns();
        setupSearchFilter();
        setupSelectionListener();
        setupRoleBasedAccess();
        loadDataFromServer();
    }

    // -------------------------------------------------------------------------
    // Handlers FXML — CRUD
    // -------------------------------------------------------------------------

    /**
     * Guarda (POST) o actualiza (PUT) un producto según si hay ID en el formulario.
     */
    @FXML
    private void handleFormularioProducto() {
        String name      = txtFormName.getText().trim();
        String priceText = txtFormPrice.getText().trim();
        String stockText = txtFormStock.getText().trim();

        if (name.isEmpty() || priceText.isEmpty() || stockText.isEmpty()) {
            AlertUtil.mostrar("Campos incompletos",
                    "Nombre, precio y stock son obligatorios.", Alert.AlertType.WARNING);
            return;
        }

        try {
            Product product = buildProductFromForm();
            String idText   = txtFormId.getText().trim();
            boolean isEdit  = !idText.isEmpty();

            String url = PRODUCTS_API + (isEdit ? "/" + idText : "");
            String method = isEdit ? "PUT" : "POST";

            HttpRequest request = authenticatedRequest(url)
                    .header("Content-Type", "application/json")
                    .method(method, HttpRequest.BodyPublishers.ofString(gson.toJson(product)))
                    .build();

            sendAsync(request, response -> {
                if (response.statusCode() == 200 || response.statusCode() == 201) {
                    AlertUtil.mostrar("Éxito", "Producto guardado correctamente.", Alert.AlertType.INFORMATION);
                    clearForm();
                    loadProductsFromServer();
                } else {
                    AlertUtil.error("Error del servidor",
                            "Código de respuesta: " + response.statusCode() + "\n" + response.body());
                }
            });

        } catch (NumberFormatException e) {
            AlertUtil.error("Formato incorrecto", "El precio y el stock deben ser números válidos.");
        }
    }

    /**
     * Realiza el borrado lógico del producto seleccionado (DELETE → active=false en BD).
     */
    @FXML
    private void handleEliminarProducto() {
        Product selected = tblProducts.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.mostrar("Sin selección",
                    "Selecciona un producto de la tabla.", Alert.AlertType.WARNING);
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Desactivar el producto: " + selected.getName() + "?",
                ButtonType.OK, ButtonType.CANCEL);
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        HttpRequest request = authenticatedRequest(PRODUCTS_API + "/" + selected.getId())
                .DELETE().build();

        sendAsync(request, response -> {
            if (response.statusCode() == 200 || response.statusCode() == 204) {
                AlertUtil.mostrar("Éxito", "Producto desactivado correctamente.", Alert.AlertType.INFORMATION);
                clearForm();
                loadProductsFromServer();
            } else {
                AlertUtil.error("Error del servidor", "Código: " + response.statusCode());
            }
        });
    }

    // -------------------------------------------------------------------------
    // Handlers FXML — Exportación
    // -------------------------------------------------------------------------

    /**
     * Exporta el catálogo completo a Excel (CSV).
     * Llama a GET /api/export/products/excel (ExportController del backend).
     */
    @FXML
    private void handleExportExcel() {
        exportCatalog("EXCEL");
    }

    /**
     * Exporta el catálogo completo a PDF.
     * Llama a GET /api/export/products/pdf (ExportController del backend).
     */
    @FXML
    private void handleExportPdf() {
        exportCatalog("PDF");
    }

    // -------------------------------------------------------------------------
    // Métodos privados — Carga de datos
    // -------------------------------------------------------------------------

    private void loadDataFromServer() {
        loadProductsFromServer();
        loadCategoriesFromServer();
    }

    private void loadProductsFromServer() {
        HttpRequest request = authenticatedRequest(PRODUCTS_API).GET().build();
        sendAsync(request, response -> {
            if (response.statusCode() == 200) {
                List<Product> list = gson.fromJson(
                        response.body(), new TypeToken<List<Product>>() {}.getType());
                productList.setAll(list);
            } else {
                System.err.println("[ProductController] Error al cargar productos: " + response.statusCode());
            }
        });
    }

    private void loadCategoriesFromServer() {
        HttpRequest request = authenticatedRequest(CATEGORIES_API).GET().build();
        sendAsync(request, response -> {
            if (response.statusCode() == 200) {
                List<Category> list = gson.fromJson(
                        response.body(), new TypeToken<List<Category>>() {}.getType());
                categoryList.setAll(list);
                tblProducts.refresh();
            }
        });
    }

    // -------------------------------------------------------------------------
    // Métodos privados — Exportación
    // -------------------------------------------------------------------------

    /**
     * Descarga el catálogo de productos desde el backend y lo guarda en disco.
     *
     * Las URLs usadas son:
     *   PDF   → /api/export/products/pdf
     *   Excel → /api/export/products/excel
     *
     * @param type "PDF" o "EXCEL"
     */
    private void exportCatalog(String type) {
        if (tblProducts.getItems().isEmpty()) {
            AlertUtil.mostrar("Tabla vacía",
                    "No hay productos para exportar.", Alert.AlertType.WARNING);
            return;
        }

        boolean isExcel   = "EXCEL".equalsIgnoreCase(type);
        // URL correcta: ExportController, NO ProductController
        String  url       = isExcel ? EXPORT_EXCEL_URL : EXPORT_PDF_URL;
        String  defName   = isExcel ? "productos.csv"  : "productos.pdf";
        String  filterStr = isExcel ? "Archivos CSV (*.csv)" : "Documentos PDF (*.pdf)";
        String  filterExt = isExcel ? "*.csv" : "*.pdf";

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Guardar reporte de productos");
        chooser.setInitialFileName(defName);
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(filterStr, filterExt));

        Stage stage = (Stage) tblProducts.getScene().getWindow();
        File destination = chooser.showSaveDialog(stage);
        if (destination == null) return; // Usuario canceló

        new Thread(() -> {
            try {
                // Petición binaria — descargamos bytes directamente
                HttpRequest request = authenticatedRequest(url).GET().build();
                HttpResponse<byte[]> response =
                        httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());

                Platform.runLater(() -> {
                    if (response.statusCode() == 200) {
                        saveFileToDisk(response.body(), destination);
                    } else {
                        AlertUtil.error("Error del servidor",
                                "El servidor respondió con código: " + response.statusCode()
                                        + "\nVerifica que el backend esté activo y el token sea válido.");
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() ->
                        AlertUtil.error("Error de red", "No se pudo conectar con el servidor."));
            }
        }).start();
    }

    private void saveFileToDisk(byte[] data, File destination) {
        try (FileOutputStream fos = new FileOutputStream(destination)) {
            fos.write(data);
            AlertUtil.mostrar("Éxito",
                    "Reporte guardado en:\n" + destination.getAbsolutePath(),
                    Alert.AlertType.INFORMATION);
            // Abre el archivo con la aplicación predeterminada del sistema
            if (java.awt.Desktop.isDesktopSupported()) {
                java.awt.Desktop.getDesktop().open(destination);
            }
        } catch (Exception e) {
            AlertUtil.error("Error al guardar", "No se pudo escribir el archivo en disco.");
        }
    }

    // -------------------------------------------------------------------------
    // Métodos privados — Configuración de la tabla
    // -------------------------------------------------------------------------

    private void setupTableColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

        colCategoryName.setCellValueFactory(cell -> {
            int catId = cell.getValue().getCategoryId();
            String catName = categoryList.stream()
                    .filter(c -> c.getId() == catId)
                    .map(Category::getName)
                    .findFirst()
                    .orElse("Sin categoría");
            return new SimpleStringProperty(catName);
        });

        cmbCategory.setItems(categoryList);
        tblProducts.setItems(buildFilteredList());
    }

    private FilteredList<Product> buildFilteredList() {
        FilteredList<Product> filtered = new FilteredList<>(productList, p -> true);
        txtBuscar.textProperty().addListener((obs, oldVal, newVal) ->
                filtered.setPredicate(product -> {
                    if (newVal == null || newVal.trim().isEmpty()) return true;
                    String keyword = newVal.toLowerCase().trim();
                    return (product.getName()        != null && product.getName().toLowerCase().contains(keyword))
                            || (product.getDescription() != null && product.getDescription().toLowerCase().contains(keyword));
                })
        );
        return filtered;
    }

    private void setupSelectionListener() {
        tblProducts.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel == null) return;
            txtFormId.setText(String.valueOf(newSel.getId()));
            txtFormName.setText(newSel.getName());
            txtFormDescription.setText(newSel.getDescription());
            txtFormPrice.setText(String.valueOf(newSel.getPrice()));
            txtFormStock.setText(String.valueOf(newSel.getStock()));
            categoryList.stream()
                    .filter(c -> c.getId() == newSel.getCategoryId())
                    .findFirst()
                    .ifPresent(cmbCategory::setValue);
        });
    }

    private void setupSearchFilter() { /* aplicado en buildFilteredList() */ }

    private void setupRoleBasedAccess() {
        boolean isAdmin = "ROLE_ADMIN".equalsIgnoreCase(SessionManager.getInstance().getRole());
        btnGuardar.setVisible(isAdmin);
        btnGuardar.setManaged(isAdmin);
        btnEliminar.setVisible(isAdmin);
        btnEliminar.setManaged(isAdmin);
    }

    // -------------------------------------------------------------------------
    // Métodos privados — Formulario
    // -------------------------------------------------------------------------

    private Product buildProductFromForm() {
        Product p = new Product();
        p.setName(txtFormName.getText().trim());
        p.setDescription(txtFormDescription.getText().trim());
        p.setPrice(Double.parseDouble(txtFormPrice.getText().trim()));
        p.setStock(Integer.parseInt(txtFormStock.getText().trim()));
        if (cmbCategory.getValue() != null) p.setCategory(cmbCategory.getValue());
        String idText = txtFormId.getText().trim();
        if (!idText.isEmpty()) p.setId(Long.parseLong(idText));
        return p;
    }

    private void clearForm() {
        txtFormId.clear();
        txtFormName.clear();
        txtFormDescription.clear();
        txtFormPrice.clear();
        txtFormStock.clear();
        cmbCategory.setValue(null);
        tblProducts.getSelectionModel().clearSelection();
    }

    private void sendAsync(HttpRequest request,
                           java.util.function.Consumer<HttpResponse<String>> callback) {
        new Thread(() -> {
            try {
                HttpResponse<String> response =
                        httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                Platform.runLater(() -> callback.accept(response));
            } catch (Exception e) {
                Platform.runLater(() ->
                        AlertUtil.error("Error de red", "No se pudo conectar con el servidor."));
            }
        }).start();
    }
}
