package app.hotel.gestion.controller;

import app.hotel.gestion.model.Empleado;
import app.hotel.gestion.service.AnimadorService;
import app.hotel.gestion.util.RutasVistas;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.time.LocalDate;
import java.util.Comparator;

// Controlador para gestionar el personal de animación del hotel
public class GestionarAnimadoresController extends BaseController  {

    // Definición de las columnas de la tabla de empleados (animadores)
    @FXML private TableView<Empleado> tablaAnimadores;
    @FXML private TableColumn<Empleado, String> colDni;
    @FXML private TableColumn<Empleado, String> colNombre;
    @FXML private TableColumn<Empleado, String> colTelefono;
    @FXML private TableColumn<Empleado, String> colEmail;
    @FXML private TableColumn<Empleado, String> colDireccion;
    @FXML private TableColumn<Empleado, LocalDate> colFechaContratacion;
    @FXML private TableColumn<Empleado, Double> colSueldo;

    // Campos de texto para filtrar la tabla dinámicamente
    @FXML private TextField txtFilterNombre;
    @FXML private TextField txtFilterDni;
    @FXML private TextField txtFilterSueldo;
    @FXML private TextField txtFilterFecha;

    private final AnimadorService animadorService = new AnimadorService();
    // masterData guarda la lista completa que viene de la base de datos para no tener que consultar al servidor en cada filtrado
    private ObservableList<Empleado> masterData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Configuramos cómo se extraen los datos de los objetos Empleado para cada columna
        colDni.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().dni()));
        // Aquí concatenamos el nombre completo para mostrarlo en una sola columna
        colNombre.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().nombre() + " " + cellData.getValue().apellido1() + (cellData.getValue().apellido2() != null ? " " + cellData.getValue().apellido2() : "")));
        colTelefono.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().telefono()));
        colEmail.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().correoElectronico()));
        colDireccion.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().direccion()));
        colFechaContratacion.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().fechaContratacion()));
        colSueldo.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().sueldoAnual()));

        // Traemos los datos iniciales
        cargarDatos();

        // Agregamos "escuchadores" a los campos de texto. Cuando el texto cambie, se ejecuta filterData()
        txtFilterNombre.textProperty().addListener((observable, oldValue, newValue) -> filterData());
        txtFilterDni.textProperty().addListener((observable, oldValue, newValue) -> filterData());
        txtFilterSueldo.textProperty().addListener((observable, oldValue, newValue) -> filterData());
        txtFilterFecha.textProperty().addListener((observable, oldValue, newValue) -> filterData());
    }

    // Llena la lista maestra llamando al service
    private void cargarDatos() {
        masterData.setAll(animadorService.obtenerListadoAnimadores());
        tablaAnimadores.setItems(masterData);
    }

    // Lógica de filtrado en memoria.
    private void filterData() {
        String filterNombre = txtFilterNombre.getText() == null ? "" : txtFilterNombre.getText().toLowerCase();
        String filterDni = txtFilterDni.getText() == null ? "" : txtFilterDni.getText().toLowerCase();
        String filterSueldo = txtFilterSueldo.getText() == null ? "" : txtFilterSueldo.getText();
        String filterFecha = txtFilterFecha.getText() == null ? "" : txtFilterFecha.getText();

        ObservableList<Empleado> filteredData = FXCollections.observableArrayList();

        for (Empleado emp : masterData) {
            // Comprobamos nombre y DNI (usando contains para que coincida cualquier parte del texto)
            if ((emp.nombre() + " " + emp.apellido1() + (emp.apellido2() != null ? " " + emp.apellido2() : "")).toLowerCase().contains(filterNombre) &&
                    emp.dni().toLowerCase().contains(filterDni)) {

                // Filtro por sueldo (convertimos a String para comparar el inicio del número)
                boolean matchSueldo = true;
                if (!filterSueldo.isEmpty()) {
                    matchSueldo = String.valueOf(emp.sueldoAnual()).startsWith(filterSueldo);
                }

                // Filtro por fecha de contratación
                boolean matchFecha = true;
                if (!filterFecha.isEmpty() && emp.fechaContratacion() != null) {
                    matchFecha = emp.fechaContratacion().toString().contains(filterFecha);
                }

                // Si cumple todas las condiciones, lo añadimos a la lista visible
                if (matchSueldo && matchFecha) {
                    filteredData.add(emp);
                }
            }
        }
        tablaAnimadores.setItems(filteredData);
    }

    // Ordena la tabla por fecha de contratación, de la más antigua a la más reciente
    @FXML
    public void handleOrdenar(ActionEvent event) {
        ObservableList<Empleado> items = tablaAnimadores.getItems();
        FXCollections.sort(items, Comparator.comparing(Empleado::fechaContratacion, Comparator.nullsLast(Comparator.naturalOrder())));
    }

    // Lógica para borrar al animador seleccionado
    @FXML
    public void handleEliminar(ActionEvent event) {
        Empleado selected = tablaAnimadores.getSelectionModel().getSelectedItem();
        // Validamos que haya algo seleccionado para no lanzar un NullPointerException
        if (selected == null) {
            alerta(Alert.AlertType.WARNING, "Ningún animador seleccionado", "Selecciona un animador de la tabla", "Por favor, selecciona el animador que deseas eliminar.");
            return;
        }

        // Llamada al servicio para borrar de la base de datos
        boolean exito = animadorService.eliminarAnimador(selected.dni());
        if (exito) {
            // Si se borró bien de la base de datos, lo quitamos de la lista local para que desaparezca de la vista
            masterData.remove(selected);
            filterData(); // Refrescamos filtros por si acaso
            alerta(Alert.AlertType.INFORMATION, "Animador Eliminado", "Operación exitosa", "El animador ha sido eliminado de la base de datos.");
        } else {
            // El animador tiene asignadas actividades y la clave foránea de la base de datos impide el borrado
            alerta(Alert.AlertType.ERROR, "Error", "Error al eliminar", "No se pudo eliminar al animador de la base de datos. Puede que tenga registros asociados.");
        }
    }

    // Navegación hacia atrás, usando una clase de constantes para las rutas.
    @FXML
    public void handleVolver(ActionEvent event) {
        navegar(RutasVistas.DASHBOARD_ANIMADOR, "Animador");
    }
}