

module com.tony.erp {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.json;
    requires java.net.http;
    requires java.desktop; // Permite usar java.awt.Desktop para abrir el PDF automáticamente

    // 🌟 TRILOGÍA DE JACKSON COMPLETADA Y ASEGURADA:
    requires com.fasterxml.jackson.databind;        // Para el ObjectMapper
    requires com.fasterxml.jackson.core;            // 👈 ¡AÑADIDA! Permite usar TypeReference para mapear listas
    requires com.fasterxml.jackson.datatype.jsr310; // Permite usar JavaTimeModule para las fechas
    requires com.google.gson;

    // Opens para serialización y renderizado en TableView
    opens com.tony.erp.model to javafx.base, javafx.fxml, com.fasterxml.jackson.databind, com.google.gson;

    // 🌟 Añadido com.fasterxml.jackson.databind aquí también para que Jackson pueda interactuar con los métodos del controlador si fuera necesario
    opens com.tony.erp.controller to javafx.fxml, com.fasterxml.jackson.databind;
    opens com.tony.erp to javafx.fxml;

    exports com.tony.erp;
}

