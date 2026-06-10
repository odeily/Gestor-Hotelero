package app.hotel.gestion.controller;

import app.hotel.gestion.model.Actividad;
import app.hotel.gestion.service.ActividadService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.ReadOnlyObjectWrapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// Este controlador gestiona la pantalla donde buscamos y filtramos actividades del hotel
public class ConsultaActividadesController extends BaseController  {

    // Elementos de la tabla de JavaFX.
    @FXML private TableView<Actividad> tablaActividades;
    @FXML private TableColumn<Actividad, String> colTitulo;
    @FXML private TableColumn<Actividad, String> colDescripcion;
    @FXML private TableColumn<Actividad, LocalDateTime> colFecha;
    @FXML private TableColumn<Actividad, String> colInstalacion;
    @FXML private TableColumn<Actividad, Integer> colAforo;

    // Controles para que el usuario filtre por fecha o capacidad
    @FXML private DatePicker fechaPicker;
    @FXML private TextField aforoField;

    private ActividadService actividadService;
    // La ObservableList es clave: si esta lista cambia, la tabla se entera sola
    private ObservableList<Actividad> actividadesData = FXCollections.observableArrayList();

    public ConsultaActividadesController() {
        // Inicializamos el service que hablará con la base de datos
        this.actividadService = new ActividadService();
    }

    // Este método se ejecuta automáticamente cuando JavaFX termina de cargar el FXML
    @FXML
    public void initialize() {
        configurarTabla();
        cargarTodasLasActividades();
    }

    // Aquí le decimos a cada columna qué trozo de información del objeto 'Actividad' debe mostrar
    private void configurarTabla() {
        // Usamos ReadOnlyObjectWrapper porque los modelos son inmutables.
        colTitulo.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().titulo()));
        colDescripcion.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().descripcion()));
        colFecha.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().fecha()));
        colInstalacion.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().nombreInstalacion()));
        colAforo.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().aforoMax()));
    }

    // Carga inicial: traemos todo lo que haya en la base de datos sin filtros
    private void cargarTodasLasActividades() {
        List<Actividad> actividades = actividadService.obtenerTodasLasActividades();
        actividadesData.setAll(actividades);
        tablaActividades.setItems(actividadesData);
    }

    // Lógica del botón "Buscar" o "Filtrar"
    @FXML
    private void aplicarFiltros() {
        LocalDate fecha = fechaPicker.getValue();
        String aforoStr = aforoField.getText();

        // Obligamos a elegir una fecha para no saturar la consulta
        if (fecha == null) {
            alerta(javafx.scene.control.Alert.AlertType.WARNING, "Filtro incompleto", null, "Por favor, seleccione una fecha para filtrar.");
            return;
        }

        List<Actividad> actividadesFiltradas;
        // Si el usuario escribió algo en el aforo, intentamos filtrar por ambos criterios
        if (aforoStr != null && !aforoStr.trim().isEmpty()) {
            try {
                int aforoMax = Integer.parseInt(aforoStr);
                actividadesFiltradas = actividadService.consultarActividadesPorFechaYAforoMax(fecha, aforoMax);
            } catch (NumberFormatException e) {
                // Si el usuario escribe letras en un campo de números, le damos un toque
                alerta(javafx.scene.control.Alert.AlertType.ERROR, "Dato inválido", null, "El aforo debe ser un número válido.");
                return;
            }
        } else {
            // Si el aforo está vacío, solo filtramos por el día elegido
            actividadesFiltradas = actividadService.consultarActividadesPorFecha(fecha);
        }

        // Actualizamos la lista observable y la tabla se refresca.
        actividadesData.setAll(actividadesFiltradas);
        tablaActividades.setItems(actividadesData);
    }

    // Limpiamos los campos y volvemos a mostrar todo el listado
    @FXML
    private void limpiarFiltros() {
        fechaPicker.setValue(null);
        aforoField.clear();
        cargarTodasLasActividades();
    }
}