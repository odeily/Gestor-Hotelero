package app.hotel.gestion.controller;

import app.hotel.gestion.model.OfertaHistorial;
import app.hotel.gestion.service.OfertaService;
import app.hotel.gestion.util.RutasVistas;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.ReadOnlyObjectWrapper;

import java.util.List;

// Consulta el historial de ofertas enviadas a un cliente
public class HistorialOfertasController extends BaseController  {

    @FXML private TableView<OfertaHistorial> tablaOfertas;
    @FXML private TableColumn<OfertaHistorial, Integer> colIdOferta;
    @FXML private TableColumn<OfertaHistorial, String> colFecha;
    @FXML private TableColumn<OfertaHistorial, String> colEstado;
    @FXML private TableColumn<OfertaHistorial, String> colDescripcion;
    @FXML private Button btnVolver;
    @FXML private TextField txtDniCliente;
    @FXML private Button btnBuscar;

    private final OfertaService ofertaService = new OfertaService();

    @FXML
    public void initialize() {
        // Enlaza columnas con el modelo del historial
        colIdOferta.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().idOferta()));
        colFecha.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().fechaHora()));
        colEstado.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().estado()));
        colDescripcion.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().descripcion()));
    }

    @FXML
    private void handleBuscar(ActionEvent event) {
        // Obtiene DNI y busca ofertas de ese cliente
        String dni;
        if (txtDniCliente != null) {
            dni = txtDniCliente.getText();
        } else {
            dni = null;
        }
        List<OfertaHistorial> ofertas = ofertaService.obtenerHistorialOfertas(dni);
        // Muestra tabla con los resultados
        tablaOfertas.setItems(FXCollections.observableArrayList(ofertas));

        // Avisa si no hay resultados
        if (ofertas.isEmpty()) {
            alerta(Alert.AlertType.INFORMATION, "Sin resultados", "No hay ofertas registradas", "No se encontraron ofertas para el DNI indicado.");
        }
    }

    @FXML
    private void handleVolver(ActionEvent event) {
        // Vuelve al dashboard sin cambios
        navegar(RutasVistas.DASHBOARD_RECEPCIONISTA, "Vista Recepcionista");
    }
}