package app.hotel.gestion.controller;

import app.hotel.gestion.model.Servicio;
import app.hotel.gestion.service.ServicioService;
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

public class VerServiciosController extends BaseController  {

    @FXML private TableView<Servicio> tablaServicios;
    @FXML private TableColumn<Servicio, Integer> colId;
    @FXML private TableColumn<Servicio, String> colNombre;
    @FXML private TableColumn<Servicio, Double> colPrecio;
    @FXML private TableColumn<Servicio, String> colCategoria;
    @FXML private TableColumn<Servicio, String> colDisponibilidad;
    @FXML private TableColumn<Servicio, String> colDescripcion;

    @FXML private TextField txtFiltroId;
    @FXML private TextField txtFiltroNombre;
    @FXML private ComboBox<String> cbFiltroPrecio;
    @FXML private ComboBox<String> cbFiltroCategoria;
    @FXML private CheckBox chkSoloDisponibles;
    @FXML private Button btnVolver;

    private ObservableList<Servicio> masterData = FXCollections.observableArrayList();
    private ServicioService servicioService = new ServicioService();

    @FXML
    public void initialize() {
        // Enlace de columnas de la interfaz con el modelo de datos Servicio
        colId.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().idServicio()));
        colNombre.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().nombreServicio()));
        colPrecio.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().precio()));
        colCategoria.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().categoria()));
        colDisponibilidad.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().disponibilidad() ? "Sí" : "No"));
        colDescripcion.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().descripcion()));

        // Llamada al service para obtener los datos base asociados a los servicios proporcionados por el DAO
        List<Servicio> serviciosBD = servicioService.obtenerListadoServicios();
        masterData.addAll(serviciosBD);

        // Inicializar los filtros de precios con rangos predefinidos
        cbFiltroPrecio.setItems(FXCollections.observableArrayList("", "0-20€", "21-50€", "51-100€", "+100€"));
        cbFiltroPrecio.setValue(""); // Por defecto vacío para mostrar todos

        // Cargar categorías dinámicamente desde la base de datos para que los filtros sean precisos
        ObservableList<String> categorias = FXCollections.observableArrayList("");
        for (Servicio s : serviciosBD) {
            if (s.categoria() != null && !categorias.contains(s.categoria())) {
                categorias.add(s.categoria());
            }
        }
        cbFiltroCategoria.setItems(categorias);
        cbFiltroCategoria.setValue("");

        // Configurar el sistema de filtros
        configurarFiltros();
    }

    // Metodo para configurar el filtrado enlazando los filtros con los listeners
    private void configurarFiltros() {
        FilteredList<Servicio> filteredData = new FilteredList<>(masterData, p -> true);

        // Añadimos los listeners que cuando cambie cualquier filtro, se ejecuta actualizarPredicado para actualizar la tabla en pantalla
        txtFiltroId.textProperty().addListener((obs, old, newValue) -> actualizarPredicado(filteredData));
        txtFiltroNombre.textProperty().addListener((obs, old, newValue) -> actualizarPredicado(filteredData));
        cbFiltroPrecio.valueProperty().addListener((obs, old, newValue) -> actualizarPredicado(filteredData));
        cbFiltroCategoria.valueProperty().addListener((obs, old, newValue) -> actualizarPredicado(filteredData));

        // Para el caso de que se seleccione el boton de solo disponibles
        chkSoloDisponibles.selectedProperty().addListener((obs, old, newValue) -> actualizarPredicado(filteredData));

        // Se vincula el ordenamiento de la tabla con la vista, de esta forma se puede ordeanr pulsando en las cabeceras
        SortedList<Servicio> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(tablaServicios.comparatorProperty());

        tablaServicios.setItems(sortedData);
    }

    // Metodo para actualizar la salida en pantalla de la tabla cada vez que se selecciona un filtro
    private void actualizarPredicado(FilteredList<Servicio> filteredData) {
        filteredData.setPredicate(servicio -> {

            // Filtro para ocultarn aquellos servicios no disponibles si se marca la casilla de disponibles
            if (chkSoloDisponibles.isSelected()) {
                if (!servicio.disponibilidad()) {
                    return false;
                }
            }

            // Filtro por ID
            String fId = txtFiltroId.getText();
            if (fId != null && !fId.isEmpty()) {
                if (!String.valueOf(servicio.idServicio()).contains(fId)) return false;
            }

            // Filtro por Nombre
            String fNombre = txtFiltroNombre.getText();
            if (fNombre != null && !fNombre.isEmpty()) {
                if (!servicio.nombreServicio().toLowerCase().contains(fNombre.toLowerCase())) return false;
            }

            // Filtro por Categoría
            String fCategoria = cbFiltroCategoria.getValue();
            if (fCategoria != null && !fCategoria.isEmpty() && !servicio.categoria().equalsIgnoreCase(fCategoria)) {
                return false;
            }

            // Filtro por Precio
            String fPrecio = cbFiltroPrecio.getValue();
            if (fPrecio != null && !fPrecio.isEmpty()) {
                double p = servicio.precio();
                if (fPrecio.equals("0-20€") && p > 20) return false;
                if (fPrecio.equals("21-50€") && (p <= 20 || p > 50)) return false;
                if (fPrecio.equals("51-100€") && (p <= 50 || p > 100)) return false;
                if (fPrecio.equals("+100€") && p <= 100) return false;
            }

            return true;
        });
    }

    // Manejador para volver al panel del recepcionista una vez terminada la busqueda de servicios
    @FXML
    void handleVolver(ActionEvent event) {
        navegar(RutasVistas.DASHBOARD_RECEPCIONISTA, "Vista Recepcionista");
    }
}