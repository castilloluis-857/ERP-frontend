package com.tony.erp.controller;

import com.tony.erp.model.*;
import com.tony.erp.util.AlertUtil;
import com.tony.erp.util.SaleService;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador JavaFX del módulo de Ventas (Punto de Venta + Historial).
 *
 * El módulo tiene dos secciones principales:
 *
 * 1. CAJA / CARRITO (parte superior):
 *    - Selector de cliente y producto con spinner de cantidad.
 *    - Tabla de ítems del carrito con subtotales en tiempo real.
 *    - Validación de stock antes de añadir al carrito.
 *    - Botón "Finalizar Venta" que envía la venta al backend.
 *
 * 2. HISTORIAL DE VENTAS (parte inferior):
 *    - Tabla con todas las ventas ordenadas por fecha descendente.
 *    - Al seleccionar una venta, se muestra su detalle de ítems.
 *    - Exportación de cada venta a PDF o Excel.
 */
public class SaleController {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // -------------------------------------------------------------------------
    // Componentes FXML — Caja / Carrito
    // -------------------------------------------------------------------------

    @FXML private ComboBox<Product> cbProductos;
    @FXML private ComboBox<Client>  cbClientes;
    @FXML private Spinner<Integer>  spCantidad;
    @FXML private Label             lblTotalCarrito;

    @FXML private TableView<SaleItem>              tvCarrito;
    @FXML private TableColumn<SaleItem, String>    colProducto;
    @FXML private TableColumn<SaleItem, Double>    colPrecio;
    @FXML private TableColumn<SaleItem, Integer>   colCantidad;
    @FXML private TableColumn<SaleItem, Double>    colSubtotal;

    // -------------------------------------------------------------------------
    // Componentes FXML — Historial
    // -------------------------------------------------------------------------

    @FXML private TableView<Sale>                  tvHistorialVentas;
    @FXML private TableColumn<Sale, Long>          colHistorialId;
    @FXML private TableColumn<Sale, String>        colHistorialCliente;
    @FXML private TableColumn<Sale, String>        colHistorialFecha;
    @FXML private TableColumn<Sale, Double>        colHistorialTotal;

    @FXML private TableView<SaleItem>              tvDetalleVenta;
    @FXML private TableColumn<SaleItem, String>    colDetalleProducto;
    @FXML private TableColumn<SaleItem, Integer>   colDetalleCantidad;
    @FXML private TableColumn<SaleItem, Double>    colDetallePrecioUnitario;
    @FXML private TableColumn<SaleItem, Double>    colDetalleSubtotal;

    // -------------------------------------------------------------------------
    // Estado interno
    // -------------------------------------------------------------------------

    private final SaleService salesService = new SaleService();

    private final ObservableList<SaleItem> cartItems    = FXCollections.observableArrayList();
    private final ObservableList<Sale>     historyItems = FXCollections.observableArrayList();
    private final ObservableList<SaleItem> detailItems  = FXCollections.observableArrayList();

    /** Lista en memoria de los productos disponibles (necesaria para calcular el stock restante en carrito). */
    private List<Product> availableProducts = new ArrayList<>();

    // -------------------------------------------------------------------------
    // Ciclo de vida FXML
    // -------------------------------------------------------------------------

    @FXML
    public void initialize() {
        setupCartTable();
        setupHistoryTable();
        setupDetailTable();
        setupComboBoxConverters();
        setupSpinner();
        setupHistorySelectionListener();
        loadInitialData();
    }

    // -------------------------------------------------------------------------
    // Handlers FXML — Carrito
    // -------------------------------------------------------------------------

    /**
     * Añade el producto seleccionado al carrito con la cantidad indicada.
     *
     * Si el producto ya estaba en el carrito, incrementa la cantidad existente
     * en lugar de añadir una línea duplicada.
     *
     * Valida que la cantidad solicitada no supere el stock disponible
     * (teniendo en cuenta lo que ya hay en el carrito).
     */
    @FXML
    private void handleAgregarProducto() {
        Product product  = cbProductos.getValue();
        Integer quantity = spCantidad.getValue();

        if (product == null || quantity <= 0) {
            AlertUtil.mostrar("Validación", "Selecciona un producto y una cantidad válida.", Alert.AlertType.WARNING);
            return;
        }

        int availableStock = calculateAvailableStock(product);
        if (quantity > availableStock) {
            AlertUtil.mostrar("Stock insuficiente",
                    "Solo quedan " + availableStock + " unidades disponibles de '" + product.getName() + "'.",
                    Alert.AlertType.WARNING);
            return;
        }

        // Si ya existe en el carrito, sumamos la cantidad
        cartItems.stream()
                .filter(item -> item.getProduct().getId().equals(product.getId()))
                .findFirst()
                .ifPresentOrElse(
                        existing -> {
                            existing.setQuantity(existing.getQuantity() + quantity);
                            tvCarrito.refresh();
                        },
                        () -> cartItems.add(new SaleItem(product, quantity))
                );

        updateCartTotal();
        cbProductos.setValue(null);
        refreshProductCombo(); // Actualiza los textos del combo con el nuevo stock disponible
    }

    /**
     * Elimina el ítem seleccionado del carrito y devuelve su stock a la cuenta disponible.
     */
    @FXML
    private void handleQuitarProducto() {
        SaleItem selected = tvCarrito.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        cartItems.remove(selected);
        updateCartTotal();
        refreshProductCombo();
    }

    /**
     * Procesa y envía la venta al backend.
     *
     * Validaciones:
     *   - Debe haber un cliente seleccionado.
     *   - El carrito no puede estar vacío.
     */
    @FXML
    private void handleFinalizarVenta() {
        Client client = cbClientes.getValue();

        if (client == null) {
            AlertUtil.mostrar("Cliente requerido", "Selecciona un cliente para la factura.", Alert.AlertType.WARNING);
            return;
        }
        if (cartItems.isEmpty()) {
            AlertUtil.mostrar("Carrito vacío", "Añade al menos un producto antes de finalizar la venta.", Alert.AlertType.WARNING);
            return;
        }

        Sale sale = new Sale();
        sale.setClient(client);
        sale.setSaleDate(LocalDateTime.now());
        sale.setItems(new ArrayList<>(cartItems));

        if (salesService.saveSale(sale)) {
            AlertUtil.mostrar("Venta procesada", "La venta se ha registrado correctamente.", Alert.AlertType.INFORMATION);
            cartItems.clear();
            updateCartTotal();
            cbClientes.setValue(null);
            loadInitialData(); // Recargamos historial y stock actualizado
        } else {
            AlertUtil.error("Error al procesar la venta",
                    "El servidor rechazó la operación. Verifica el stock disponible.");
        }
    }

    // -------------------------------------------------------------------------
    // Handlers FXML — Exportación
    // -------------------------------------------------------------------------

    /**
     * Exporta la venta seleccionada en el historial a un archivo Excel (CSV).
     */
    @FXML
    private void handleExportExcel() {
        exportSale("EXCEL");
    }

    /**
     * Exporta la venta seleccionada en el historial a un archivo PDF.
     */
    @FXML
    private void handleExportPdf() {
        exportSale("PDF");
    }

    // -------------------------------------------------------------------------
    // Métodos privados — Carga de datos
    // -------------------------------------------------------------------------

    private void loadInitialData() {
        availableProducts = salesService.fetchAvailableProducts();
        cbProductos.setItems(FXCollections.observableArrayList(availableProducts));
        cbClientes.setItems(FXCollections.observableArrayList(salesService.fetchAvailableClients()));
        historyItems.setAll(salesService.fetchAllSales());
    }

    // -------------------------------------------------------------------------
    // Métodos privados — Configuración de tablas
    // -------------------------------------------------------------------------

    private void setupCartTable() {
        colProducto.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getProduct().getName()));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colSubtotal.setCellValueFactory(cell ->
                new SimpleObjectProperty<>(cell.getValue().getSubtotal()));
        tvCarrito.setItems(cartItems);
    }

    private void setupHistoryTable() {
        colHistorialId.setCellValueFactory(new PropertyValueFactory<>("id"));

        colHistorialCliente.setCellValueFactory(cell -> {
            Client c = cell.getValue().getClient();
            return new SimpleStringProperty(c != null ? c.getName() : "Anónimo");
        });

        colHistorialFecha.setCellValueFactory(cell -> {
            Sale sale = cell.getValue();
            // Soporte para ambos formatos de fecha (String heredado y LocalDateTime actual)
            if (sale.getCreatedAt() != null) {
                return new SimpleStringProperty(sale.getCreatedAt());
            } else if (sale.getSaleDate() != null) {
                return new SimpleStringProperty(sale.getSaleDate().format(DATE_FORMATTER));
            }
            return new SimpleStringProperty("Sin fecha");
        });

        colHistorialTotal.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        tvHistorialVentas.setItems(historyItems);
    }

    private void setupDetailTable() {
        colDetalleProducto.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getProduct().getName()));
        colDetalleCantidad.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colDetallePrecioUnitario.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        colDetalleSubtotal.setCellValueFactory(cell ->
                new SimpleObjectProperty<>(cell.getValue().getSubtotal()));
        tvDetalleVenta.setItems(detailItems);
    }

    /** Cuando se selecciona una venta en el historial, carga sus ítems en la tabla de detalle. */
    private void setupHistorySelectionListener() {
        tvHistorialVentas.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            detailItems.clear();
            if (newSel != null && newSel.getItems() != null) {
                detailItems.addAll(newSel.getItems());
            }
        });
    }

    // -------------------------------------------------------------------------
    // Métodos privados — Configuración de controles
    // -------------------------------------------------------------------------

    /** Configura cómo se muestra cada producto en el ComboBox (nombre + stock disponible + precio). */
    private void setupComboBoxConverters() {
        cbProductos.setConverter(new StringConverter<>() {
            @Override
            public String toString(Product p) {
                if (p == null) return null;
                int available = calculateAvailableStock(p);
                return p.getName() + " (Disp: " + available + ") — " + p.getPrice() + " €";
            }
            @Override public Product fromString(String s) { return null; }
        });

        cbClientes.setConverter(new StringConverter<>() {
            @Override
            public String toString(Client c) {
                return c == null ? null : c.getName() + " (NIF: " + c.getNif() + ")";
            }
            @Override public Client fromString(String s) { return null; }
        });
    }

    private void setupSpinner() {
        spCantidad.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 999, 1));
    }

    // -------------------------------------------------------------------------
    // Métodos privados — Exportación
    // -------------------------------------------------------------------------

    private void exportSale(String type) {
        Sale selected = tvHistorialVentas.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.mostrar("Sin selección",
                    "Selecciona una venta del historial para exportar.", Alert.AlertType.WARNING);
            return;
        }

        boolean isExcel   = "EXCEL".equalsIgnoreCase(type);
        String defaultName = "Factura_" + selected.getId() + (isExcel ? ".csv" : ".pdf");
        String filterDesc  = isExcel ? "CSV de Excel (*.csv)" : "Documento PDF (*.pdf)";
        String filterExt   = isExcel ? "*.csv" : "*.pdf";

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Guardar factura");
        chooser.setInitialFileName(defaultName);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(filterDesc, filterExt));

        Stage stage = (Stage) tvHistorialVentas.getScene().getWindow();
        File destination = chooser.showSaveDialog(stage);
        if (destination == null) return;

        new Thread(() -> {
            try {
                byte[] bytes = isExcel
                        ? salesService.fetchSaleExcel(selected.getId())
                        : salesService.fetchSalePdf(selected.getId());

                javafx.application.Platform.runLater(() -> {
                    if (bytes != null && bytes.length > 0) {
                        saveFileToDisk(bytes, destination);
                    } else {
                        AlertUtil.error("Error del servidor", "No se pudo generar el archivo.");
                    }
                });
            } catch (Exception e) {
                javafx.application.Platform.runLater(() ->
                        AlertUtil.error("Error de red", "Fallo de comunicación con el backend."));
            }
        }).start();
    }

    private void saveFileToDisk(byte[] data, File destination) {
        try (FileOutputStream fos = new FileOutputStream(destination)) {
            fos.write(data);
            AlertUtil.mostrar("Éxito", "Archivo guardado correctamente.", Alert.AlertType.INFORMATION);
            if (java.awt.Desktop.isDesktopSupported()) {
                java.awt.Desktop.getDesktop().open(destination);
            }
        } catch (Exception e) {
            AlertUtil.error("Error al guardar", "No se pudo escribir el archivo en disco.");
        }
    }

    // -------------------------------------------------------------------------
    // Métodos privados — Lógica del carrito
    // -------------------------------------------------------------------------

    /**
     * Calcula el stock disponible de un producto restando lo que ya está en el carrito.
     *
     * @param product Producto a consultar.
     * @return Unidades disponibles (stock del servidor menos unidades en carrito).
     */
    private int calculateAvailableStock(Product product) {
        int inCart = cartItems.stream()
                .filter(item -> item.getProduct().getId().equals(product.getId()))
                .mapToInt(SaleItem::getQuantity)
                .sum();
        return product.getStock() - inCart;
    }

    /** Recalcula y muestra el total del carrito en el label correspondiente. */
    private void updateCartTotal() {
        double total = cartItems.stream().mapToDouble(SaleItem::getSubtotal).sum();
        lblTotalCarrito.setText(String.format("%.2f €", total));
    }

    /**
     * Fuerza la actualización visual del ComboBox de productos para que los textos
     * de stock disponible reflejen los cambios del carrito.
     */
    private void refreshProductCombo() {
        ObservableList<Product> currentItems = cbProductos.getItems();
        cbProductos.setItems(null);
        cbProductos.setItems(currentItems);
    }
}