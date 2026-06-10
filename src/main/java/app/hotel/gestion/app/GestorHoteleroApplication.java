package app.hotel.gestion.app;

import app.hotel.gestion.controller.BaseController;
import app.hotel.gestion.util.RutasVistas;
import db.migration.FlywayMarker;
import javafx.application.Application;
import javafx.stage.Stage;

// Clase dedicada a gestionar el inicio del gestor hotelero
public class GestorHoteleroApplication extends Application {

    @Override
    public void init() {
        FlywayMarker.runFlyWay(); // Metodo para inicializar las tablas
    }

    @Override
    // Metodo que inicia la aplicacion
    public void start(Stage primaryStage) throws Exception {
        //  Configuramos las dimensiones mínimas de la ventana para que no se deforme
        primaryStage.setMinWidth(750);
        primaryStage.setMinHeight(420);
        // Le entregamos la ventana principal a nuestro BaseController
        BaseController.setPrimaryStage(primaryStage);
        // Cargamos la primera pantalla usando la ruta absoluta de resources
        BaseController.navegarInicial(RutasVistas.LOGIN, "Gestión Hotelera - Login");
    }
}