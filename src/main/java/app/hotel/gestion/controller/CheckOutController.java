package app.hotel.gestion.controller;

import app.hotel.gestion.service.CheckOutService;
import app.hotel.gestion.model.Oferta;
import app.hotel.gestion.model.Servicio;
import app.hotel.gestion.util.RutasVistas;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.ReadOnlyObjectWrapper;
import java.util.List;
import java.util.Objects;

public class CheckOutController extends BaseController  {

    @FXML private TextField txtIdReserva, txtCosteServicios, txtCosteOfertas, txtNumDias, txtPrecioHabitacion, txtCosteTotal;
    @FXML private TableView<Servicio> tablaServicios;
    @FXML private TableColumn<Servicio, String> colServicioNombre;
    @FXML private TableColumn<Servicio, Double> colServicioPrecio;
    @FXML private TableColumn<Servicio, java.time.LocalDate> colServicioFecha;
    @FXML private TableView<Oferta> tablaOfertas;
    @FXML private TableColumn<Oferta, String> colOfertaDescripcion;
    @FXML private TableColumn<Oferta, Double> colOfertaImporte;

    private CheckOutService service = new CheckOutService();

    @FXML
    public void initialize() {
        // Enlace de columnas de la interfaz con el modelo de datos Servicio
        colServicioNombre.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().nombreServicio()));
        colServicioFecha.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().fechaConsumo()));
        colServicioPrecio.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().precio()));

        // Enlace de columnas de la interfaz con el modelo de datos Oferta
        colOfertaDescripcion.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().descripcion()));
        colOfertaImporte.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().importeComision()));
    }

    // Manejador para buscar una reserva concreta al seleccionar un id y accionar el botón
    @FXML
    void handleBuscarReserva(ActionEvent event) {
        if (txtIdReserva.getText().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Introduce un ID de reserva.").show();
            return;
        }

        try {
            int id = Integer.parseInt(txtIdReserva.getText());
            // Llamada al service para obtener los datos base asociados a la estancia proporcionados por el DAO
            Object[] resumen = service.obtenerResumenEstancia(id);

            if (resumen != null) {
                String dni = (String) resumen[0];
                int dias = (int) resumen[1];
                double precioHab = (double) resumen[2];

                // Cargamos los consumos extras y las ofertas asociadas al titular
                List<Servicio> consumos = service.obtenerConsumos(id);
                tablaServicios.setItems(FXCollections.observableArrayList(consumos));

                List<Oferta> ofertas = service.obtenerOfertasCheckOut(dni);
                tablaOfertas.setItems(FXCollections.observableArrayList(ofertas));

                // Pedimos los cálculos a través del service
                double totalServ = service.obtenerTotalServicios(id);
                double totalOfertas = service.obtenerTotalOfertas(dni);
                double totalHab = dias * precioHab;
                double finalTotal = totalHab + totalServ - totalOfertas;

                // Escribimos los datos en la interfaz
                txtCosteServicios.setText(String.format("%.2f €", totalServ));
                txtCosteOfertas.setText(String.format("%.2f €", totalOfertas));
                txtNumDias.setText(String.valueOf(dias));
                txtPrecioHabitacion.setText(String.format("%.2f €", precioHab));
                txtCosteTotal.setText(String.format("%.2f €", Math.max(0, finalTotal)));
            } else {
                new Alert(Alert.AlertType.WARNING, "Reserva no encontrada.").show();
                limpiarCampos();
            }
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "El ID debe ser un número.").show();
        }
    }

    // Manejador para realizar el fin de la estancia al accionar el botón
    @FXML
    void handleFinalizarEstancia(ActionEvent event) {
        String idText = txtIdReserva.getText();
        if (idText.isEmpty() || txtCosteTotal.getText().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "No hay ninguna reserva cargada para finalizar.").show();
            return;
        }

        int idReserva = Integer.parseInt(idText);

        // Llamada al service para borrar de la base de datos
        boolean exito = service.finalizarEstancia(idReserva);

        if (exito) {
            new Alert(Alert.AlertType.INFORMATION, "Check-out realizado: Reserva eliminada, cargos borrados y habitación liberada.").showAndWait();
            limpiarCampos();
            txtIdReserva.clear();
            handleVolver(event);
        } else {
            new Alert(Alert.AlertType.ERROR, "Hubo un error al procesar el Check-out en la base de datos.").show();
        }
    }

    // Manejador para volver al panel del recepcionista una vez terminado el checkout
    @FXML
    void handleVolver(ActionEvent event) {
        navegar(RutasVistas.DASHBOARD_RECEPCIONISTA, "Panel Recepción");
    }

    // Método para limpiar las tablas y los datos de la interfaz una vez realizado un checkout o si la reserva no se encuentra
    private void limpiarCampos() {
        tablaServicios.getItems().clear();
        tablaOfertas.getItems().clear();
        txtCosteServicios.clear();
        txtCosteOfertas.clear();
        txtNumDias.clear();
        txtPrecioHabitacion.clear();
        txtCosteTotal.clear();
    }
}