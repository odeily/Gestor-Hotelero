package app.hotel.gestion.controller;

import app.hotel.gestion.model.Empleado;
import app.hotel.gestion.service.LimpiadorService;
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

public class GestionarLimpiadoresController extends BaseController  {

    // Campos FXML para la tabla de limpiadores y los filtros de búsqueda
    @FXML private TableView<Empleado> tablaLimpiadores;             // Tabla para mostrar el listado de limpiadores registrados en el sistema
    @FXML private TableColumn<Empleado, String> colDni;             // Columna para el DNI
    @FXML private TableColumn<Empleado, String> colNombre;          // Columna para el nombre
    @FXML private TableColumn<Empleado, String> colTelefono;        // Columna para el telefono
    @FXML private TableColumn<Empleado, String> colEmail;           // Columna para el correo electronico
    @FXML private TableColumn<Empleado, String> colDireccion;       // Columna para la direccion
    @FXML private TableColumn<Empleado, LocalDate> colFechaContratacion;    // Columna para la fecha de contratacion
    @FXML private TableColumn<Empleado, Double> colSueldo;          // Columna para el sueldo anual

    @FXML private TextField txtFilterNombre;    // Campo de texto para filtrar por nombre
    @FXML private TextField txtFilterDni;       // Campo de texto para filtrar por DNI
    @FXML private TextField txtFilterSueldo;    // Campo de texto para filtrar por sueldo
    @FXML private TextField txtFilterFecha;     // Campo de texto para filtrar por fecha de contratacion

    private final LimpiadorService limpiadorService = new LimpiadorService();   // Instancia del servicio
    private ObservableList<Empleado> masterData = FXCollections.observableArrayList();  // Lista observable para almacenar el listado completo de limpiadores obtenidos del servicio

    // Metodo para inicializar la vista, configurar la tabla y cargar los datos iniciales de los limpiadores al abrir la vista
    @FXML
    public void initialize() {
        // Inicializar las columnas de la tabla
        colDni.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().dni()));
        colNombre.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().nombre() + " " + cellData.getValue().apellido1() + (cellData.getValue().apellido2() != null ? " " + cellData.getValue().apellido2() : "")));
        colTelefono.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().telefono()));
        colEmail.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().correoElectronico()));
        colDireccion.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().direccion()));
        colFechaContratacion.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().fechaContratacion()));
        colSueldo.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().sueldoAnual()));

        // Cargar los datos de los limpiadores desde el servicio y mostrarlos en la tabla
        cargarDatos();

        // Agregar listeners a los campos de texto para filtrar los datos cada vez que el usuario escriba algo en ellos
        txtFilterNombre.textProperty().addListener((observable, oldValue, newValue) -> filterData());
        txtFilterDni.textProperty().addListener((observable, oldValue, newValue) -> filterData());
        txtFilterSueldo.textProperty().addListener((observable, oldValue, newValue) -> filterData());
        txtFilterFecha.textProperty().addListener((observable, oldValue, newValue) -> filterData());
    }

    // Metodo para cargar los datos de los limpiadores desde el servicio y actualizar la tabla con esos datos
    private void cargarDatos() {
        masterData.setAll(limpiadorService.obtenerListadoLimpiadores());
        tablaLimpiadores.setItems(masterData);
    }

    // Metodo para filtrar los datos de los limpiadores en la tabla en base a los valores insertador por el Recepcionista en los campos de texto de filtro
    private void filterData() {
        // Obtener los valores de los filtros, asegurandose de que no sean nulos y convirtiendolos a minusculas para facilitar la comparacion
        String filterNombre = txtFilterNombre.getText() == null ? "" : txtFilterNombre.getText().toLowerCase();
        String filterDni = txtFilterDni.getText() == null ? "" : txtFilterDni.getText().toLowerCase();
        String filterSueldo = txtFilterSueldo.getText() == null ? "" : txtFilterSueldo.getText();
        String filterFecha = txtFilterFecha.getText() == null ? "" : txtFilterFecha.getText();

        ObservableList<Empleado> filteredData = FXCollections.observableArrayList();    // Lista observable para almacenar los limpiadores que cumplen con los criterios de filtro y mostrarla en la tabla

        // Para cada limpiador en la lista, comprobar si cumple con los criterios de filtro
        for (Empleado emp : masterData) {
            // Formatear el nombre completo del limpiador
            if ((emp.nombre() + " " + emp.apellido1() + (emp.apellido2() != null ? " " + emp.apellido2() : "")).toLowerCase().contains(filterNombre) &&
                emp.dni().toLowerCase().contains(filterDni)) {

                // Comprobar el filtro de sueldo y fecha, si se han introducido valores en esos campos, compararlos con los datos del limpiador
                boolean matchSueldo = true;
                if (!filterSueldo.isEmpty()) {
                    matchSueldo = String.valueOf(emp.sueldoAnual()).startsWith(filterSueldo);
                }
                
                boolean matchFecha = true;
                if (!filterFecha.isEmpty() && emp.fechaContratacion() != null) {
                    matchFecha = emp.fechaContratacion().toString().contains(filterFecha);
                }

                // Si el limpiador cumple con los criterios de filtro, agregarlo a la lista de datos filtrados que se mostrara en la tabla
                if (matchSueldo && matchFecha) {
                    filteredData.add(emp);
                }
            }
        }
        tablaLimpiadores.setItems(filteredData);    // Actualizar la tabla para mostrar solo los limpiadores que cumplen con los criterios de filtro
    }

    // Metodo para gestionar la accion de pulsar el boton "ORDENAR POR FECHA DE CONTRATACION" y ordenar la tabla de limpiadores por ese criterio
    @FXML
    public void handleOrdenar(ActionEvent event) {
        ObservableList<Empleado> items = tablaLimpiadores.getItems();
        FXCollections.sort(items, Comparator.comparing(Empleado::fechaContratacion, Comparator.nullsLast(Comparator.naturalOrder())));
    }

    // Metodo para gestionar la accion de pulsar el boton "ELIMINAR", eliminando el limpiador seleccionado en la tabla de la base de datos a traves del servicio
    @FXML
    public void handleEliminar(ActionEvent event) {
        // Comprobar que se ha seleccionado un limpiador en la tabla antes de intentar eliminarlo
        Empleado selected = tablaLimpiadores.getSelectionModel().getSelectedItem(); // Obtener el limpiador seleccionado en la tabla
        if (selected == null) {
            alerta(Alert.AlertType.WARNING, "Ningún limpiador seleccionado", "Selecciona un limpiador de la tabla", "Por favor, selecciona el limpiador que deseas eliminar.");
            return;
        }

        // Si se ha seleccionado un limpiador, llamar al servicio para eliminarlo de la base de datos
        boolean exito = limpiadorService.eliminarLimpiador(selected.dni());
        if (exito) {    // Si la eliminación en la base de datos ha sido exitosa, eliminar el limpiador de la lista y actualizar la tabla para reflejar ese cambio
            masterData.remove(selected);
            filterData();
            alerta(Alert.AlertType.INFORMATION, "Limpiador Eliminado", "Operación exitosa", "El limpiador ha sido eliminado de la base de datos.");
        } else {    // Si hubo algun error al eliminar el limpiador, mostrar un mensaje de error
            alerta(Alert.AlertType.ERROR, "Error", "Error al eliminar", "No se pudo eliminar al limpiador de la base de datos. Puede que tenga registros asociados que impidan su borrado.");
        }
    }

    // Metodo para manejar el clickeo del boton "VOLVER" y navegar de vuelta al dashboard del limpiador sin realizar ninguna accion adicional
    @FXML
    public void handleVolver(ActionEvent event) {
        navegar(RutasVistas.DASHBOARD_LIMPIADOR, "Limpiador");
    }
}
