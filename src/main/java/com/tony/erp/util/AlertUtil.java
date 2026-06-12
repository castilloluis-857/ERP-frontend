package com.tony.erp.util;

import javafx.scene.control.Alert;

/**
 * Utilidad centralizada para mostrar diálogos de alerta en JavaFX.
 *
 * Consolida la creación repetitiva de {@link Alert} en un único lugar,
 * reduciendo el código duplicado en los controladores.
 *
 * Uso típico:
 * <pre>
 *   AlertUtil.mostrar("Éxito", "El cliente fue guardado correctamente.");
 *   AlertUtil.error("Error", "No se pudo conectar con el servidor.");
 * </pre>
 */
public class AlertUtil {

    /** Constructor privado: esta clase solo tiene métodos estáticos. */
    private AlertUtil() {}

    /**
     * Muestra una alerta de información (tipo predeterminado).
     *
     * @param title   Título de la ventana.
     * @param message Mensaje principal a mostrar.
     */
    public static void mostrar(String title, String message) {
        show(title, message, Alert.AlertType.INFORMATION);
    }

    /**
     * Muestra una alerta del tipo indicado.
     *
     * @param title   Título de la ventana.
     * @param message Mensaje principal.
     * @param type    Tipo de alerta (INFORMATION, WARNING, ERROR, CONFIRMATION).
     */
    public static void mostrar(String title, String message, Alert.AlertType type) {
        show(title, message, type);
    }

    /**
     * Muestra una alerta de error.
     *
     * @param title   Título de la ventana.
     * @param message Descripción del error.
     */
    public static void error(String title, String message) {
        show(title, message, Alert.AlertType.ERROR);
    }

    /**
     * Alias de {@link #error(String, String)} para compatibilidad con código existente.
     */
    public static void failed(String title, String message) {
        error(title, message);
    }

    /**
     * Alias de {@link #mostrar(String, String, Alert.AlertType)} para compatibilidad.
     */
    public static void failed(String title, String message, Alert.AlertType type) {
        show(title, message, type);
    }

    // -------------------------------------------------------------------------
    // Método central privado
    // -------------------------------------------------------------------------

    private static void show(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
