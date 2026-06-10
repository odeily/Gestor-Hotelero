package app.hotel.gestion.controller;

import app.hotel.gestion.model.Habitacion; // Asegúrate de que esta ruta es correcta
import app.hotel.gestion.service.HabitacionService; // Suponiendo que existe
import app.hotel.gestion.util.RutasVistas;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.ReadOnlyObjectWrapper;

import java.util.List;

public class VerHabitacionesController extends BaseController  {

    @FXML private TableView<Habitacion> tablaHabitaciones;
    @FXML private TableColumn<Habitacion, Integer> colNumPuerta;
    @FXML private TableColumn<Habitacion, Integer> colCapacidad;
    @FXML private TableColumn<Habitacion, String> colGama;
    @FXML private TableColumn<Habitacion, Double> colPrecio;
    @FXML private TableColumn<Habitacion, Double> colM2;
    @FXML private TableColumn<Habitacion, String> colBalcon;
    @FXML private TableColumn<Habitacion, String> colTitular;

    @FXML private ComboBox<String> cbFilterGama;
    @FXML private ComboBox<String> cbFilterCapacidad;
    @FXML private ComboBox<String> cbFilterPrecio;
    @FXML private ComboBox<String> cbFilterBalcon;
    @FXML private CheckBox chkLibre;
    @FXML private CheckBox chkOcupada;
    @FXML private DatePicker dpInicio;
    @FXML private DatePicker dpFin;
    @FXML private Button btnVolver;

    private ObservableList<Habitacion> masterData = FXCollections.observableArrayList();
    private HabitacionService habitacionService = new HabitacionService();

    @FXML
    public void initialize() {
        // Enlace de columnas de la interfaz con el modelo de datos Habitacion
        colNumPuerta.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().numPuerta()));
        colCapacidad.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().capacidad()));
        colGama.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().gama()));
        colPrecio.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().precio()));
        colM2.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>((double) cellData.getValue().metrosCuadrados()));
        colBalcon.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().balcon() ? "Sí" : "No"));
        colTitular.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().titular()));

        // Llamada al service para obtener los datos base asociados a las habitaciones proporcionados por el DAO
        List<Habitacion> habitacionesBD = habitacionService.obtenerListadoHabitaciones();
        masterData.addAll(habitacionesBD);

        // Inicializar los filtros con opciones para seleccionar en el desplegable
        cbFilterGama.setItems(FXCollections.observableArrayList("", "Estándar", "Individual", "Superior", "Gran Suite", "Suite Familiar", "PREMIUM"));
        cbFilterCapacidad.setItems(FXCollections.observableArrayList("", "1", "2", "3", "4"));
        cbFilterPrecio.setItems(FXCollections.observableArrayList("", "0-50€", "51-100€", "101-200€", "+200€"));
        cbFilterBalcon.setItems(FXCollections.observableArrayList("", "SI", "NO"));

        cbFilterGama.setValue("");
        cbFilterCapacidad.setValue("");
        cbFilterPrecio.setValue("");
        cbFilterBalcon.setValue("");

        // Configurar los filtros
        configurarFiltros();
    }

    // Metodo para configurar el filtrado enlazando los filtros con los listeners
    private void configurarFiltros() {
        FilteredList<Habitacion> filteredData = new FilteredList<>(masterData, p -> true);

        // Caso de que se selecciona al boton de libre para realizar la consulta SQL
        chkLibre.selectedProperty().addListener((obs, old, newValue) -> {
            if (newValue) chkOcupada.setSelected(false);
            actualizarPredicado(filteredData);
        });

        // Caso de que se selcciona el botón de ocupadas para realizar la consulta SQL
        chkOcupada.selectedProperty().addListener((obs, old, newValue) -> {
            if (newValue) chkLibre.setSelected(false);
            actualizarPredicado(filteredData);
        });

        // Añadimos los listeners que cuando cambie cualquier filtro, se ejecuta actualizarPredicado para actualizar la tabla en pantalla
        cbFilterGama.valueProperty().addListener((obs, old, newValue) -> actualizarPredicado(filteredData));
        cbFilterCapacidad.valueProperty().addListener((obs, old, newValue) -> actualizarPredicado(filteredData));
        cbFilterPrecio.valueProperty().addListener((obs, old, newValue) -> actualizarPredicado(filteredData));
        cbFilterBalcon.valueProperty().addListener((obs, old, newValue) -> actualizarPredicado(filteredData));
        chkLibre.selectedProperty().addListener((obs, old, newValue) -> actualizarPredicado(filteredData));

        dpInicio.valueProperty().addListener((obs, old, newValue) -> actualizarPredicado(filteredData));
        dpFin.valueProperty().addListener((obs, old, newValue) -> actualizarPredicado(filteredData));

        SortedList<Habitacion> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(tablaHabitaciones.comparatorProperty());

        tablaHabitaciones.setItems(sortedData);
    }

    // Metodo para actualizar la salida en pantalla de la tabla cada vez que se selecciona un filtro
    private void actualizarPredicado(FilteredList<Habitacion> filteredData) {
        filteredData.setPredicate(habitacion -> {

            // Filtro por Gama
            String fGama = cbFilterGama.getValue();
            if (fGama != null && !fGama.isEmpty() && !habitacion.gama().equalsIgnoreCase(fGama)) {
                return false;
            }

            // Filtro por Capacidad
            String fCap = cbFilterCapacidad.getValue();
            if (fCap != null && !fCap.isEmpty()) {
                if (habitacion.capacidad() != Integer.parseInt(fCap)) return false;
            }

            // Filtro por Balcón
            String fBalcon = cbFilterBalcon.getValue();
            if (fBalcon != null && !fBalcon.isEmpty()) {
                if (fBalcon.equalsIgnoreCase("SI") && !habitacion.balcon()) return false;
                if (fBalcon.equalsIgnoreCase("NO") && habitacion.balcon()) return false;
            }

            //  Filtro por libre o ocupada
            boolean tieneTitular = habitacion.titular() != null && !habitacion.titular().trim().isEmpty();

            // Si está marcado "LIBRE", ocultamos las que tienen titular
            if (chkLibre.isSelected() && tieneTitular) {
                return false;
            }

            // Si está marcado "OCUPADA", ocultamos las que no tienen titular
            if (chkOcupada.isSelected() && !tieneTitular) {
                return false;
            }

            // Filtro por precio, en este caso por rangos
            String fPrecio = cbFilterPrecio.getValue();
            if (fPrecio != null && !fPrecio.isEmpty()) {
                double p = habitacion.precio();
                if (fPrecio.equals("0-50€") && p > 50) return false;
                if (fPrecio.equals("51-100€") && (p <= 50 || p > 100)) return false;
                if (fPrecio.equals("101-200€") && (p <= 100 || p > 200)) return false;
                if (fPrecio.equals("+200€") && p <= 200) return false;
            }

            return true;
        });
    }

    // Manejador para volver al panel del recepcionista una vez terminada la busqueda de habitaciones
    @FXML
    void handleVolver(ActionEvent event) {
        navegar(RutasVistas.DASHBOARD_RECEPCIONISTA, "Vista Recepcionista");
    }
}