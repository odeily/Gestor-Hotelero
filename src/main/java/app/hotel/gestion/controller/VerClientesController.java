package app.hotel.gestion.controller;

import app.hotel.gestion.model.Cliente;
import app.hotel.gestion.service.ClienteService;
import app.hotel.gestion.util.RutasVistas;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.stream.Collectors;

public class VerClientesController extends BaseController  {

    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, String> colDni;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, String> colEmail;
    @FXML private TableColumn<Cliente, String> colDireccion;
    @FXML private TableColumn<Cliente, Integer> colEdad;
    @FXML private TableColumn<Cliente, String> colPaisOrigen;
    @FXML private TableColumn<Cliente, String> colSexo;
    @FXML private TextField txtFilterNombre;
    @FXML private ComboBox<String> cbFilterSexo;
    @FXML private TextField txtFilterEdadMin;
    @FXML private TextField txtFilterEdadMax;
    @FXML private ComboBox<String> cbFilterPais;
    @FXML private Button btnEliminar;
    @FXML private Button btnVolver;

    private ObservableList<Cliente> masterData = FXCollections.observableArrayList();   // Lista para almacenar los clientes de la tabla
    private ClienteService clienteService = new ClienteService();

    @FXML
    public void initialize() {
        // Mapeamos la tabla con cada uno de los atributos de la relacion CLIENTE en la base de datos
        colDni.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().dni()));
        colNombre.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().nombre()));
        colTelefono.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().telefono()));
        colEmail.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().correoElectronico()));
        colDireccion.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().direccion()));
        colPaisOrigen.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().paisOrigen()));
        colSexo.setCellValueFactory(cellData -> {
            String s = cellData.getValue().sexo();
            String displaySexo = (s != null && s.equals("M")) ? "HOMBRE" : "MUJER";
            return new ReadOnlyObjectWrapper<>(displaySexo);
        });

        // Para la edad tenemos que hacer el calculo del empleado sobre su fecha de nacimiento
        colEdad.setCellValueFactory(cellData -> {
            LocalDate birthDate = cellData.getValue().fechaNacimiento();
            if (birthDate != null) {
                int age = Period.between(birthDate, LocalDate.now()).getYears();
                return new ReadOnlyObjectWrapper<>(age);
            }
            return new ReadOnlyObjectWrapper<>(null);
        });
        // Llamamos a las funciones auxiliares del controlador
        cargarDatos();          // Metemos datos en la tabla
        configurarFiltros();    // Configuramos los Listeners para los filtros
    }

    private void cargarDatos() {
        masterData.clear(); // Limpiamos la lista de datos
        List<Cliente> clientesBD = clienteService.obtenerListadoClientes(); // Conseguimos el listado de clientes de la BDD
        masterData.addAll(clientesBD); // Adjuntamos la lista completa

        // Mediante stream() mapeamos todos los paises de los clientes para definir los filtros
        List<String> paisesUnicos = masterData.stream()
                .map(Cliente::paisOrigen)
                .distinct()
                .collect(Collectors.toList());
        paisesUnicos.add(0, "");
        // Configuramos otros posibles filtros
        cbFilterPais.setItems(FXCollections.observableArrayList(paisesUnicos));
        cbFilterSexo.setItems(FXCollections.observableArrayList("", "HOMBRE", "MUJER"));
        cbFilterSexo.setValue("");
        cbFilterPais.setValue("");
    }

    private void configurarFiltros() {
        // Creamos una lista filtrada apartir de los datos
        FilteredList<Cliente> filteredData = new FilteredList<>(masterData, p -> true);
        // Configuramos Listeneres sobre los filtros para aplicarlos de forma automatica si varían
        txtFilterNombre.textProperty().addListener((observable, oldValue, newValue) -> actualizarFiltros(filteredData));
        cbFilterSexo.valueProperty().addListener((observable, oldValue, newValue) -> actualizarFiltros(filteredData));
        txtFilterEdadMin.textProperty().addListener((observable, oldValue, newValue) -> actualizarFiltros(filteredData));
        txtFilterEdadMax.textProperty().addListener((observable, oldValue, newValue) -> actualizarFiltros(filteredData));
        cbFilterPais.valueProperty().addListener((observable, oldValue, newValue) -> actualizarFiltros(filteredData));
        // Creamos una lista ordenada apartir del filteredData y rellenamos la tabla con ella
        SortedList<Cliente> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(tablaClientes.comparatorProperty());
        tablaClientes.setItems(sortedData);
    }
    // Metodo que emplean todos los listeners para actualiazar la informacion de la tabla en tiempo real
    private void actualizarFiltros(FilteredList<Cliente> filteredData) {
        // Basicamente actualizamos que cliente se pueden ver y cuales no
        // Recorremos la lista de clientes y comprobamos si se pueden mostrar devolviendo true/false
        filteredData.setPredicate(cliente -> {
            // Filtrado por nombre
            String fNombre = txtFilterNombre.getText().toLowerCase();
            if (!fNombre.isEmpty() && !cliente.nombre().toLowerCase().contains(fNombre)) {
                return false;
            }
            // Filtrado por sexo
            String fSexo = cbFilterSexo.getValue();
            if (fSexo != null && !fSexo.isEmpty()) {
                String sexoBD = fSexo.equals("HOMBRE") ? "M" : "F";
                if (cliente.sexo() == null || !cliente.sexo().equals(sexoBD)) {
                    return false;
                }
            }
            // Filtrado por pais
            String fPais = cbFilterPais.getValue();
            if (fPais != null && !fPais.isEmpty() && !fPais.equals(cliente.paisOrigen())) {
                return false;
            }
            // Filtrado por edad (edad minima y maxima)
            int edadCliente = -1;
            if (cliente.fechaNacimiento() != null) {
                //Calculamos la edad del cliente en base a su fecha de nacimiento
                edadCliente = Period.between(cliente.fechaNacimiento(), LocalDate.now()).getYears();
            }
            try {
                if (!txtFilterEdadMin.getText().isEmpty()) {
                    int edadMin = Integer.parseInt(txtFilterEdadMin.getText());
                    if (edadCliente < edadMin) return false;
                }
            } catch (NumberFormatException e) {
                //Error al parsear
                System.out.println("Error al parsear la edad del cliente " + cliente.dni() + ": " + e.getMessage());
            }
            try {
                if (!txtFilterEdadMax.getText().isEmpty()) {
                    int edadMax = Integer.parseInt(txtFilterEdadMax.getText());
                    if (edadCliente > edadMax) return false;
                }
            } catch (NumberFormatException e) {
                //Error al parsear
                System.out.println("Error al parsear la edad del cliente " + cliente.dni() + ": " + e.getMessage());
            }
            return true;
        });
    }

    @FXML
    void handleEliminarCliente(ActionEvent event) {
        // Tomamos el cliente seleccionado en la tabla
        Cliente clienteSeleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        // Si no se ha seleccionado ninguno mandamos una alerta
        if (clienteSeleccionado == null) {
            alerta(
                    Alert.AlertType.WARNING,
                    "Selección requerida",
                    "No hay ningún cliente seleccionado",
                    "Por favor, selecciona un cliente de la tabla antes de intentar eliminarlo."
            );
            return;
        }

        navegar(RutasVistas.CONFIRMAR_BORRADO_CLIENTE, "Confirmar Borrado", clienteSeleccionado);
    }

    @FXML
    void handleVolver(ActionEvent event) {
        navegar(RutasVistas.DASHBOARD_RECEPCIONISTA, "Vista Recepcionista");
    }
}
