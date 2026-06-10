package app.hotel.gestion.controller;

import app.hotel.gestion.dao.LimpiadorDAO;
import app.hotel.gestion.service.LimpiadorService;
import app.hotel.gestion.util.RutasVistas;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.List;

public class CargaTrabajoLimpiadoresController extends BaseController {

    // Campos FXML
    @FXML private ComboBox<String> cmbIntervalo;                                // ComboBox para seleccionar el intervalo de tiempo para mostrar la carga de trabajo de los limpiadores
    @FXML private TableView<LimpiadorDAO.CargaTrabajoLimpiador> tablaCargas;                 // Tabla para mostrar la carga de trabajo de los limpiadores
    @FXML private TableColumn<LimpiadorDAO.CargaTrabajoLimpiador, String> colDni;            // Columna para mostrar el DNI del limpiador
    @FXML private TableColumn<LimpiadorDAO.CargaTrabajoLimpiador, String> colNombre;         // Columna para mostrar el nombre del limpiador
    @FXML private TableColumn<LimpiadorDAO.CargaTrabajoLimpiador, String> colDisponibilidad; // Columna para mostrar la disponibilidad actual del limpiador (DISPONIBLE o NO DISPONIBLE)
    @FXML private TableColumn<LimpiadorDAO.CargaTrabajoLimpiador, Integer> colLimpiezas;     // Columna para mostrar el numero de limpiezas realizadas

    private final LimpiadorService limpiadorService = new LimpiadorService();   // Servicio para obtener la carga de trabajo de los limpiadores desde el DAO

    // Lista observable para almacenar los datos de carga de trabajo de los limpiadores y mostrarla en la tabla
    private final ObservableList<LimpiadorDAO.CargaTrabajoLimpiador> listaCargas = FXCollections.observableArrayList();

    // Metodo para inicializar la vista, configurar la tabla y cargar los datos iniciales de carga de trabajo de los limpiadores al abrir la vista
    @FXML
    public void initialize() {
        configurarTabla();
        cmbIntervalo.setValue("DÍA");   // Valor por defecto para el intervalo de tiempo al cargar la vista "DÍA"
        cmbIntervalo.setOnAction(e -> cargarDatos());
        cargarDatos();
    }

    // Metodo para configurar la tabla y enlazar las columnas con los datos de cada limpiador obtenidos del servicio
    private void configurarTabla() {
        // Enlazar cada columna de la tabla con el atributo correspondiente del modelo CargaTrabajoLimpiador para mostrar los datos correctos en cada columna
        colDni.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().dni()));
        colNombre.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().nombre()));
        colDisponibilidad.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().disponibilidad()));
        colLimpiezas.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().limpiezasRecientes()).asObject());
        
        tablaCargas.setItems(listaCargas);  // Enlazar la lista con la tabla para mostrar los datos de carga de trabajo de los limpiadores
    }

    // Metodo para cargar los datos de carga de trabajo de los limpiadores desde el servicio y actualizar la tabla cada vez que se cambie el lo de tiempo seleccionado en el ComboBox
    private void cargarDatos() {
        String intervalo = cmbIntervalo.getValue(); // Obtener el intervalo de tiempo seleccionado en el ComboBox
        if (intervalo == null) intervalo = "DÍA";   // Si no se ha seleccionado nada, se asigna como valor por defecto "DÍA"

        // Obtener las cargas de trabajo para el intervalo seleccionado y actualizar la lista observable con esos datos
        List<LimpiadorDAO.CargaTrabajoLimpiador> cargas = limpiadorService.obtenerCargaTrabajoLimpiadores(intervalo);
        listaCargas.setAll(cargas);
    }

    // Metodo para manejar el evento de volver al dashboard del limpiador al hacer clic en el boton "VOLVER"
    @FXML
    private void handleVolver(ActionEvent event) {
        navegar(RutasVistas.DASHBOARD_LIMPIADOR, "Dashboard Limpiador");
    }
}
