package app.hotel.gestion.controller;

import app.hotel.gestion.model.Instalacion;
import app.hotel.gestion.service.InstalacionService;
import app.hotel.gestion.util.RutasVistas;
import app.hotel.gestion.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.ReadOnlyObjectWrapper;
import java.util.List;
import java.util.Optional;

// Controlador para el listado y gestión rápida de instalaciones
public class VerInstalacionesController extends BaseController  {

    // Definición de la tabla y sus columnas para mostrar los datos del Record Instalacion
    @FXML private TableView<Instalacion> tableInstalaciones;
    @FXML private TableColumn<Instalacion, Integer> colId;
    @FXML private TableColumn<Instalacion, String> colNombre;
    @FXML private TableColumn<Instalacion, Integer> colAforo;

    // Campos de búsqueda para filtrar por ID o Nombre en tiempo real
    @FXML private TextField txtFilterId;
    @FXML private TextField txtFilterNombre;

    private InstalacionService instalacionService;
    // masterData guarda la lista original de la base de datos para filtrar en memoria sin volver a consultar
    private ObservableList<Instalacion> masterData;

    @FXML
    public void initialize() {
        instalacionService = new InstalacionService();
        configurarTabla();
        cargarInstalaciones();

        // Añadimos escuchadores para que la tabla se filtre mientras el usuario escribe.
        txtFilterId.textProperty().addListener((observable, oldValue, newValue) -> filterData());
        txtFilterNombre.textProperty().addListener((observable, oldValue, newValue) -> filterData());
    }

    // Vinculamos las columnas con los campos del Record Instalacion.
    private void configurarTabla() {
        colId.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().idInstalacion()));
        colNombre.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().nombre()));
        colAforo.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().aforoMax()));
    }

    // Traemos los datos desde el Service y los preparamos para la tabla
    private void cargarInstalaciones() {
        List<Instalacion> instalaciones = instalacionService.obtenerTodasLasInstalaciones();
        masterData = FXCollections.observableArrayList(instalaciones);
        tableInstalaciones.setItems(masterData);
    }

    // Lógica de filtrado combinada (ID y Nombre)
    private void filterData() {
        String filtroId = txtFilterId.getText() == null ? "" : txtFilterId.getText().toLowerCase();
        String filtroNombre = txtFilterNombre.getText() == null ? "" : txtFilterNombre.getText().toLowerCase();

        ObservableList<Instalacion> filteredData = FXCollections.observableArrayList();

        for (Instalacion inst : masterData) {
            // Comprobamos si el elemento cumple con ambos criterios de búsqueda
            if (String.valueOf(inst.idInstalacion()).toLowerCase().contains(filtroId) &&
                    inst.nombre().toLowerCase().contains(filtroNombre)) {
                filteredData.add(inst);
            }
        }
        tableInstalaciones.setItems(filteredData);
    }

    // Nos lleva a la pantalla de edición
    @FXML
    private void handleModificarInstalacion(ActionEvent event) {
        navegar(RutasVistas.MODIFICAR_INSTALACION, "Modificar Instalación");
    }

    // Borrado con confirmación
    @FXML
    private void handleEliminarInstalacion(ActionEvent event) {
        Instalacion selectedInstalacion = tableInstalaciones.getSelectionModel().getSelectedItem();

        // Si no hay nada seleccionado, avisamos y salimos
        if (selectedInstalacion == null) {
            alerta(Alert.AlertType.WARNING, "Selección requerida", null, "Por favor, seleccione una instalación de la tabla.");
            return;
        }

        // Creamos un diálogo de confirmación en JavaFX
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar Eliminación");
        alert.setHeaderText("¿Está seguro de que desea eliminar la instalación '" + selectedInstalacion.nombre() + "'?");
        alert.setContentText("Esta acción no se puede deshacer.");

        Optional<ButtonType> result = alert.showAndWait();
        // Si el usuario pulsa OK, procedemos al borrado
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                instalacionService.eliminarInstalacion(selectedInstalacion.idInstalacion());
                cargarInstalaciones(); // Refrescamos la tabla para mostrar que ya no está
                alerta(Alert.AlertType.INFORMATION, "Éxito", null, "Instalación eliminada correctamente.");
            } catch (Exception e) {
                // Si falla, mostramos el porqué
                alerta(Alert.AlertType.ERROR, "Error", "Error al eliminar la instalación", e.getMessage());
            }
        }
    }

    // Método inteligente para volver: detecta quién eres y te manda a tu sitio
    @FXML
    private void handleVolver(ActionEvent event) {
        String rolActual = SessionManager.getRol();

        if ("ANIMADOR".equals(rolActual)) {
            navegar(RutasVistas.DASHBOARD_ANIMADOR, "Animador");
        } else if ("LIMPIADOR".equals(rolActual)) {
            navegar(RutasVistas.DASHBOARD_LIMPIADOR, "Limpiador");
        } else {
            // Por defecto, si eres Recepcionista o Admin
            navegar(RutasVistas.DASHBOARD_RECEPCIONISTA, "Recepción");
        }
    }
}