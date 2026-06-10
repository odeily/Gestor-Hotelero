package app.hotel.gestion.controller;

import app.hotel.gestion.model.Servicio;
import app.hotel.gestion.service.AnhadirCargoExtraService;
import app.hotel.gestion.util.RutasVistas;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.ReadOnlyObjectWrapper;


public class AnhadirCargoExtraController extends BaseController {

    // Campos FXML
    @FXML private TextField txtNumHabitacion;                   // Campo de texto para introducir el numero de habitacion
    @FXML private TextField txtIdServicio;                      // Campo de texto para introducir el id del servicio a cargar
    @FXML private Label lblMensaje;                             // Etiqueta para mostrar mensajes de error o confirmacion al usuario
    @FXML private TableView<Servicio> tablaServicios;           //Tabla para mostrar los servicios disponibles
    @FXML private TableColumn<Servicio, Integer> colId;         // Columna para mostrar el id del servicio
    @FXML private TableColumn<Servicio, String> colNombre;      // Columna para mostrar el nombre del servicio
    @FXML private TableColumn<Servicio, Double> colPrecio;      // Columna para mostrar el precio del servicio
    @FXML private TableColumn<Servicio, String> colDescripcion; // Columna para mostrar la descripcion del servicio
    @FXML private TableColumn<Servicio, String> colCategoria;   // Columna para mostrar la categoria del servicio

    private final AnhadirCargoExtraService anhadirCargoExtraService = new AnhadirCargoExtraService();   //Instancia del servicio

    //Metodo para inicializar el controlador, se configuran las columnas de la tabla para mostrar los datos de los servicios disponibles y se cargan dichos servicios en la tabla
    @FXML
    public void initialize() {
        colId.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().idServicio()));
        colNombre.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().nombreServicio()));
        colPrecio.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().precio()));
        colDescripcion.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().descripcion()));
        colCategoria.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().categoria()));

        tablaServicios.setItems(FXCollections.observableArrayList(anhadirCargoExtraService.obtenerServiciosDisponibles()));
    }


    // Metodo para gestionar el evento de hacer click sobre el boton "Cargar a reserva"
    @FXML
    private void handleCargarAReserva(ActionEvent event) {
        try {
            // Cuando se haga click, llamar al metodo del Service para registrar el cargo extra
            // Pasandole el texto introducido por el Recepcionista en los campos de texto
            anhadirCargoExtraService.registrarCargoExtra(
                    txtNumHabitacion.getText(),
                    txtIdServicio.getText()
            );

            // Si no ha habido errores en el cargo, se resetean los campos de texto y se muestra un mensaje de confirmacion al usuario
            txtIdServicio.clear();
            mostrarMensaje("Cargo aplicado con éxito!", false);
            alerta(Alert.AlertType.INFORMATION, "Cargo aplicado", "Operación completada",
                    "El cargo extra se ha registrado en la reserva activa.");
        // Si han habido errores, mostrar mensaje de error
        } catch (Exception e) {
            mostrarMensaje(e.getMessage(), true);
            alerta(Alert.AlertType.ERROR, "Error", "No se pudo aplicar el cargo extra", e.getMessage());
        }
    }

    // Metodo para manejar el click en el boton "VOLVER", simplemente se navega de vuelta al dashboard del recepcionista
    @FXML
    private void handleVolver(ActionEvent event) {
        navegar(RutasVistas.DASHBOARD_RECEPCIONISTA, "Panel Recepción");
    }

    // Metodo auxiliar para mostrar mensajes al usuario, especificando si se trata de un mensaje de error o de confirmacion para adaptar el estilo
    private void mostrarMensaje(String mensaje, boolean error) {
        lblMensaje.setText(mensaje);
        lblMensaje.setStyle(error
                ? "-fx-text-fill: #c0392b; -fx-font-style: italic;"
                : "-fx-text-fill: #1e8449; -fx-font-style: italic;");
        lblMensaje.setVisible(true);
    }
}
