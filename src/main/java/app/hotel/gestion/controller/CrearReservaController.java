package app.hotel.gestion.controller;

import app.hotel.gestion.model.Habitacion;
import app.hotel.gestion.model.Reserva;
import app.hotel.gestion.service.HabitacionService;
import app.hotel.gestion.service.ReservaService;
import app.hotel.gestion.util.RutasVistas;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.ReadOnlyObjectWrapper;
import java.time.LocalDate;
import java.util.List;

public class CrearReservaController extends BaseController  {

    @FXML private DatePicker dpFechaInicio, dpFechaFin;
    @FXML private ComboBox<String> cbMetodoPago;
    @FXML private TextField txtNumPersonas, txtDniTitular;
    @FXML private TableView<Habitacion> tablaHabitacionesDisponibles;
    @FXML private TableColumn<Habitacion, Integer> colNumPuerta, colCapacidad;
    @FXML private TableColumn<Habitacion, String> colGama, colBalcon;
    @FXML private TableColumn<Habitacion, Double> colPrecio;

    private HabitacionService habitacionService = new HabitacionService();
    private ReservaService reservaService = new ReservaService();
    private ObservableList<Habitacion> masterData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Enlace de columnas de la interfaz con el modelo de datos Habitacion
        colNumPuerta.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().numPuerta()));
        colCapacidad.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().capacidad()));
        colGama.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().gama()));
        colPrecio.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().precio()));
        colBalcon.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().balcon() ? "Sí" : "No"));

        cbMetodoPago.setItems(FXCollections.observableArrayList("Tarjeta de Crédito", "Efectivo", "Transferencia"));
        tablaHabitacionesDisponibles.setItems(masterData);
    }

    // Manejador para el caso de busqueda de habitaciones libres
    @FXML
    void handleBuscarHabitaciones(ActionEvent event) {
        LocalDate inicio = dpFechaInicio.getValue();
        LocalDate fin = dpFechaFin.getValue();

        if (inicio == null || fin == null || !fin.isAfter(inicio)) {
            mostrarAlerta("Fechas Inválidas", "La fecha de fin debe ser posterior a la de inicio.");
            return;
        }

        int personas = 1; // Establecemos un valor por defevto si el usuario no especifica numero de personas
        try {
            if (!txtNumPersonas.getText().isEmpty()) personas = Integer.parseInt(txtNumPersonas.getText());
        } catch (NumberFormatException e) {
            mostrarAlerta("Error", "El número de personas debe ser numérico.");
            return;
        }

        List<Habitacion> libres = habitacionService.obtenerHabitacionesDisponibles(inicio, fin, personas);
        masterData.setAll(libres);

        if (libres.isEmpty()) {
            mostrarAlerta("Sin resultados", "No hay habitaciones libres para esas fechas y capacidad.");
        }
    }

    // Manejador para el caso en el que se pulse el botón de reservar
    @FXML
    void handleReservar(ActionEvent event) {
        Habitacion seleccionada = tablaHabitacionesDisponibles.getSelectionModel().getSelectedItem();
        String dni = txtDniTitular.getText();

        if (seleccionada == null || dni == null || dni.trim().isEmpty() || dpFechaInicio.getValue() == null) {
            mostrarAlerta("Datos incompletos", "Por favor, selecciona una habitación y rellena el DNI del titular.");
            return;
        }

        // Creamos una nueva reserva empaquetando los datos en el modelo
        Reserva r = new Reserva(
            0,
            dni,
            seleccionada.numPuerta(),
            dpFechaInicio.getValue(),
            dpFechaFin.getValue(),
            cbMetodoPago.getValue() != null ? cbMetodoPago.getValue() : "Desconocido"
        );

        // Se ejecuta la transacción en el service y el nivel de protección e SERIALIZABLE para evitar dos reservas simultáneas de la misma habitación
        if (reservaService.registrarNuevaReserva(r)) {
            mostrarAlerta("Reserva Confirmada", "La reserva se ha guardado correctamente.");
            handleVolver(null);
        } else {
            mostrarAlerta("Error", "No se pudo guardar la reserva. DNI no registrado o habitación ya reservada.");
        }
    }

    // Manejador para volver al panel del recepcionista una vez terminada la reserva
    @FXML
    void handleVolver(ActionEvent event) {
        navegar(RutasVistas.DASHBOARD_RECEPCIONISTA, "Panel Principal");
    }

    // Metodo para centralizar la lógica de las alertas
    private void mostrarAlerta(String titulo, String contenido) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(contenido);
        alert.showAndWait();
    }
}