package app.hotel.gestion.controller;

import app.hotel.gestion.model.Incidencia;
import app.hotel.gestion.service.IncidenciaService;
import app.hotel.gestion.util.RutasVistas;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.ReadOnlyObjectWrapper;

import java.util.Optional;

// Ve, gestiona y elimina incidencias reportadas por clientes
public class GestionarIncidenciasController extends BaseController  {

    @FXML private TableView<Incidencia> tablaIncidencias;
    @FXML private TableColumn<Incidencia, String> colDni;
    @FXML private TableColumn<Incidencia, String> colNombre;
    @FXML private TableColumn<Incidencia, String> colHabitacion;
    @FXML private TableColumn<Incidencia, String> colDescripcion;

    private final IncidenciaService incidenciaService = new IncidenciaService();
    private final ObservableList<Incidencia> masterData = FXCollections.observableArrayList();

    // Configura tabla e inicia carga de datos
    @FXML
    public void initialize() {
        // Enlaza columnas con los atributos del modelo
        colDni.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().cliente()));
        colNombre.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().nombreCliente()));
        colHabitacion.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(String.valueOf(cellData.getValue().habitacion())));
        colDescripcion.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().descripcion()));

        // Carga datos de incidencias
        refrescarTabla();
    }

    private boolean primerLoad = true;

    // Obtiene todas las incidencias y actualiza tabla
    private void refrescarTabla() {
        // Trae todas las incidencias de la BD y las carga en la tabla
        masterData.setAll(incidenciaService.obtenerTodasIncidenciasConEstadoReserva());
        tablaIncidencias.setItems(masterData);

        // Muestra alerta solo la primera vez si no hay incidencias
        if (primerLoad && masterData.isEmpty()) {
            primerLoad = false;
            alerta(Alert.AlertType.INFORMATION, "Sin resultados", "No hay incidencias registradas", "No se encontraron incidencias en el sistema.");
        }

        primerLoad = false;
    }

    // Vuelve atras sin cambios
    @FXML
    void handleAtras(ActionEvent event) {
        navegar(RutasVistas.DASHBOARD_RECEPCIONISTA, "Vista Recepcionista");
    }

    // Va a reubicar cliente si hay reserva activa
    @FXML
    void handleGestionar(ActionEvent event) {
        // Obtiene incidencia seleccionada
        Incidencia seleccion = tablaIncidencias.getSelectionModel().getSelectedItem();
        if (seleccion == null) {
            alerta(Alert.AlertType.WARNING, "Selección requerida", "No hay incidencia seleccionada", "Selecciona una incidencia de la tabla para gestionarla.");
            return;
        }

        // Solo se puede gestionar si hay reserva activa
        if (seleccion.idReserva() <= 0) {
            alerta(Alert.AlertType.WARNING, "Reserva no activa", "No se puede gestionar esta incidencia", "Esta incidencia no tiene una reserva activa asociada.\nSolo es posible gestionar incidencias con reservas activas.");
            return;
        }

        // Va a la pantalla de reubicacion
        navegar(RutasVistas.REUBICAR_INCIDENCIA, "Gestionar Incidencia", seleccion);
    }

    // Borra incidencia
    @FXML
    void handleEliminar(ActionEvent event) {
        // Obtiene incidencia seleccionada
        Incidencia seleccion = tablaIncidencias.getSelectionModel().getSelectedItem();
        if (seleccion == null) {
            alerta(Alert.AlertType.WARNING, "Selección requerida", "No hay incidencia seleccionada", "Selecciona una incidencia de la tabla para eliminarla.");
            return;
        }

        // Pide confirmacion antes de borrar
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Eliminar incidencia");
        confirm.setHeaderText("¿Eliminar la incidencia seleccionada?");
        confirm.setContentText(
                "Incidencia #" + seleccion.numero() + "\n" +
                        "Cliente: " + seleccion.cliente() + "\n" +
                        "Descripción: " + seleccion.descripcion()
        );

        // Espera confirmacion del usuario
        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isEmpty() || res.get() != ButtonType.OK) return;

        // Intenta eliminar la incidencia
        String err = incidenciaService.eliminarIncidencia(seleccion.numero(), seleccion.cliente());
        if (err == null) {
            refrescarTabla();
            alerta(Alert.AlertType.INFORMATION, "Eliminada", "Incidencia eliminada", "Se eliminó la incidencia correctamente.");
        } else {
            alerta(Alert.AlertType.ERROR, "Error", "No se pudo eliminar", err);
        }
    }
}
