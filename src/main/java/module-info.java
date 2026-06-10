// Definición del módulo principal de la aplicación de Gestión Hotelera
module app.hotel.gestion {

    // DEPENDENCIAS EXTERNAS

    requires javafx.controls;         // Librerías base de JavaFX
    requires javafx.fxml;             // Para cargar las vistas FXML
    requires java.sql;                // Para conectarnos a la base de datos
    requires org.controlsfx.controls; // Componentes extra para JavaFX
    requires com.google.gson;         // Para leer/escribir archivos JSON, lo necesita flyway
    requires org.flywaydb.core;       // FlyWay para cargar automáticamente las tablas

    // REFLEXIÓN

    opens app.hotel.gestion.app to javafx.fxml;        // Para que JavaFX acceda a campos/métodos privados (@FXML)
    opens app.hotel.gestion.controller to javafx.fxml; // Para enlazar la lógica de los controladores
    opens app.hotel.gestion.model to javafx.base;      // Para que las tablas de JavaFX puedan leer los Records
    opens db.migration;                                // Para que Flyway encuentre y ejecute los scripts SQL

    // EXPORTACIÓN

    exports app.hotel.gestion.app;

    // Exportamos nuestros paquetes
    exports app.hotel.gestion.controller;
    exports app.hotel.gestion.dao;
    exports app.hotel.gestion.model;
    exports app.hotel.gestion.service;
    exports app.hotel.gestion.util;
}