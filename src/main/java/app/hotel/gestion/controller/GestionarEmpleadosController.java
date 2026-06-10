package app.hotel.gestion.controller;

import app.hotel.gestion.model.Empleado;
import app.hotel.gestion.service.EmpleadoService;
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

// Vista y logica para listar, buscar, modificar o eliminar empleados
public class GestionarEmpleadosController extends BaseController  {

    @FXML private TableView<Empleado> tablaEmpleados;
    @FXML private TableColumn<Empleado, String> colTipo;
    @FXML private TableColumn<Empleado, String> colDni;
    @FXML private TableColumn<Empleado, String> colNombre;
    @FXML private TableColumn<Empleado, String> colTelefono;
    @FXML private TableColumn<Empleado, String> colEmail;
    @FXML private TableColumn<Empleado, String> colDireccion;
    @FXML private TableColumn<Empleado, LocalDate> colFechaContratacion;
    @FXML private TableColumn<Empleado, Double> colSueldo;

    @FXML private TextField txtFilterNombre;
    @FXML private TextField txtFilterDni;
    @FXML private ComboBox<String> cbFilterTipo;
    @FXML private TextField txtFilterSueldo;
    @FXML private TextField txtFilterFecha;

    private final EmpleadoService empleadoService = new EmpleadoService();
    private ObservableList<Empleado> masterData = FXCollections.observableArrayList();

    // Inicializa la vista y los componentes de filtrado
    @FXML
    public void initialize() {
        // Enlaza las columnas de la tabla con los atributos del modelo
        colTipo.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().tipo()));
        colDni.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().dni()));
        colNombre.setCellValueFactory(cellData -> {
            String nombreCompleto = cellData.getValue().nombre() + " " + cellData.getValue().apellido1();
            if (cellData.getValue().apellido2() != null) {
                nombreCompleto += " " + cellData.getValue().apellido2();
            }
            return new SimpleStringProperty(nombreCompleto);
        });
        colTelefono.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().telefono()));
        colEmail.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().correoElectronico()));
        colDireccion.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().direccion()));
        colFechaContratacion.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().fechaContratacion()));
        colSueldo.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().sueldoAnual()));

        // Configura las opciones del desplegable de empleado
        cbFilterTipo.getItems().addAll("TODOS", "RECEPCIONISTA", "LIMPIADOR", "ANIMADOR");
        cbFilterTipo.setValue("TODOS");

        // Carga los datos iniciales
        cargarDatos();

        // Anhade listeners a los campos de texto para filtrar en tiempo real
        txtFilterNombre.textProperty().addListener((observable, oldValue, newValue) -> filterData());
        txtFilterDni.textProperty().addListener((observable, oldValue, newValue) -> filterData());
        cbFilterTipo.valueProperty().addListener((observable, oldValue, newValue) -> filterData());
        txtFilterSueldo.textProperty().addListener((observable, oldValue, newValue) -> filterData());
        txtFilterFecha.textProperty().addListener((observable, oldValue, newValue) -> filterData());
    }

    // Carga la lista completa de empleados desde la base de datos
    private void cargarDatos() {
        masterData.setAll(empleadoService.obtenerListadoEmpleados());
        tablaEmpleados.setItems(masterData);
    }

    // Filtra los datos de la tabla en base a los valores introducidos por el usuario
    private void filterData() {
        // Obtiene los valores de los filtros
        String filterNombre = "";
        if (txtFilterNombre.getText() != null) {
            filterNombre = txtFilterNombre.getText().toLowerCase();
        }

        String filterDni = "";
        if (txtFilterDni.getText() != null) {
            filterDni = txtFilterDni.getText().toLowerCase();
        }

        String filterTipo = cbFilterTipo.getValue();

        String filterSueldo = "";
        if (txtFilterSueldo.getText() != null) {
            filterSueldo = txtFilterSueldo.getText();
        }

        String filterFecha = "";
        if (txtFilterFecha.getText() != null) {
            filterFecha = txtFilterFecha.getText();
        }

        ObservableList<Empleado> filteredData = FXCollections.observableArrayList();
        for (Empleado emp : masterData) {
            // Construye el nombre completo para la comparacion
            String nombreEmp = emp.nombre() + " " + emp.apellido1();
            if (emp.apellido2() != null) {
                nombreEmp += " " + emp.apellido2();
            }

            // Comprueba si el empleado cumple con todos los filtros de texto y seleccion
            if (nombreEmp.toLowerCase().contains(filterNombre) &&
                    emp.dni().toLowerCase().contains(filterDni) &&
                    (filterTipo == null || filterTipo.equals("TODOS") || emp.tipo().equals(filterTipo))) {

                boolean matchSueldo = true;
                if (!filterSueldo.isEmpty()) {
                    matchSueldo = String.valueOf(emp.sueldoAnual()).startsWith(filterSueldo);
                }

                boolean matchFecha = true;
                if (!filterFecha.isEmpty() && emp.fechaContratacion() != null) {
                    matchFecha = emp.fechaContratacion().toString().contains(filterFecha);
                }

                // Anhade a la lista si cumple las condiciones
                if (matchSueldo && matchFecha) {
                    filteredData.add(emp);
                }
            }
        }
        // Muestra la lista filtrada
        tablaEmpleados.setItems(filteredData);
    }

    // Gestiona la accion de modificar el empleado seleccionado
    @FXML
    public void handleModificar(ActionEvent event) {
        Empleado selected = tablaEmpleados.getSelectionModel().getSelectedItem();
        // Comprueba que hay un empleado seleccionado
        if (selected == null) {
            alerta(Alert.AlertType.WARNING, "Ningún empleado seleccionado", "Selecciona un empleado de la tabla", "Por favor, selecciona el empleado que deseas modificar.");
            return;
        }

        // Obtiene los datos completos del empleado
        Empleado empData = empleadoService.obtenerEmpleado(selected.dni(), selected.tipo());
        if (empData == null) {
            alerta(Alert.AlertType.ERROR, "Error", "Error al obtener datos", "No se pudieron obtener los datos completos del empleado.");
            return;
        }

        // Navega a la vista de modificacion
        navegar(RutasVistas.MODIFICAR_EMPLEADO, "Modificar Empleado", empData);
    }

    // Gestiona la accion de eliminar el empleado seleccionado
    @FXML
    public void handleEliminar(ActionEvent event) {
        Empleado selected = tablaEmpleados.getSelectionModel().getSelectedItem();
        // Comprueba que hay un empleado seleccionado
        if (selected == null) {
            alerta(Alert.AlertType.WARNING, "Ningún empleado seleccionado", "Selecciona un empleado de la tabla", "Por favor, selecciona el empleado que deseas eliminar.");
            return;
        }
        // Navega a la vista de confirmacion de borrado
        navegar(RutasVistas.CONFIRMAR_BORRADO_EMPLEADO, "Confirmar Borrado de Empleado", selected);
    }

    // Vuelve al panel principal
    @FXML
    public void handleVolver(ActionEvent event) {
        navegar(RutasVistas.DASHBOARD_RECEPCIONISTA, "Dashboard");
    }
}
