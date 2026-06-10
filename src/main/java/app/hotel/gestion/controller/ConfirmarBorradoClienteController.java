package app.hotel.gestion.controller;

import app.hotel.gestion.model.Cliente;
import app.hotel.gestion.service.ClienteService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

// Este controlador sirve para dar una última oportunidad al usuario antes de borrar un cliente
public class ConfirmarBorradoClienteController extends BaseController  {

    // Etiquetas para mostrar los datos del cliente y que el usuario sepa bien a quién va a borrar
    @FXML private Label nombreClienteLabel;
    @FXML private Label dniClienteLabel;
    @FXML private Label mensajeErrorLabel;

    private ClienteService clienteService;
    private Cliente clienteAEliminar;

    // Al crear el controlador, instanciamos el servicio para gestionar la lógica de borrado
    public ConfirmarBorradoClienteController() {
        this.clienteService = new ClienteService();
    }

    // Recibe el objeto Cliente que queremos liquidar de la base de datos.
    public void initData(Cliente cliente) {
        this.clienteAEliminar = cliente;
        if (clienteAEliminar != null) {
            // Concatenamos el nombre completo de forma limpia, chequeando si el segundo apellido existe
            nombreClienteLabel.setText("Nombre: " + clienteAEliminar.nombre() + " " + clienteAEliminar.apellido1() + (clienteAEliminar.apellido2() != null ? " " + clienteAEliminar.apellido2() : ""));
            dniClienteLabel.setText("DNI: " + clienteAEliminar.dni());
        }
    }

    // El botón de borrar definitivamente
    @FXML
    private void eliminarCliente() {
        if (clienteAEliminar != null) {
            try {
                // Le pasamos al service usando el DNI
                clienteService.eliminarCliente(clienteAEliminar.dni());

                // Si todo sale bien, avisamos y cerramos esta pantalla volviendo a la anterior
                alerta(javafx.scene.control.Alert.AlertType.INFORMATION, "Éxito", null, "Cliente eliminado correctamente.");
                volver();
            } catch (Exception e) {
                // Si hay algún problema (ej: el cliente tiene reservas activas), lo mostramos en el label y en un pop-up
                mensajeErrorLabel.setText("Error al eliminar: " + e.getMessage());
                alerta(javafx.scene.control.Alert.AlertType.ERROR, "Error", null, "Error al eliminar el cliente: " + e.getMessage());
            }
        }
    }

    // El botón de cancelar, simplemente nos saca de aquí sin romper nada
    @FXML
    private void cancelar() {
        volver();
    }
}