package app.hotel.gestion.controller;

import app.hotel.gestion.model.Empleado;
import app.hotel.gestion.service.EmpleadoService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

// Controla la confirmacion de borrado de un empleado
public class ConfirmarBorradoEmpleadoController extends BaseController {

    @FXML
    private Label nombreEmpleadoLabel;
    @FXML
    private Label dniEmpleadoLabel;
    @FXML
    private Label tipoEmpleadoLabel;
    @FXML
    private Label mensajeErrorLabel;

    private final EmpleadoService empleadoService = new EmpleadoService();
    private Empleado empleadoAEliminar;

    // Inicializa los datos del empleado a eliminar en la interfaz
    public void initData(Empleado empleado) {
        this.empleadoAEliminar = empleado;
        if (empleadoAEliminar == null) {
            return;
        }

        // Construye el nombre completo del empleado
        String nombreCompleto = empleadoAEliminar.nombre() + " " + empleadoAEliminar.apellido1();
        if (empleadoAEliminar.apellido2() != null) {
            nombreCompleto += " " + empleadoAEliminar.apellido2();
        }

        // Muestra los datos en las etiquetas
        nombreEmpleadoLabel.setText("Nombre: " + nombreCompleto);
        dniEmpleadoLabel.setText("DNI: " + empleadoAEliminar.dni());
        tipoEmpleadoLabel.setText("Tipo: " + empleadoAEliminar.tipo());
    }

    // Elimina el empleado seleccionado de la base de datos
    @FXML
    private void eliminarEmpleado() {
        // Verifica si hay un empleado seleccionado
        if (empleadoAEliminar == null) {
            mensajeErrorLabel.setText("No se ha seleccionado ningún empleado.");
            return;
        }

        try {
            // Llama al servicio para eliminar el empleado
            empleadoService.eliminarEmpleado(empleadoAEliminar);
            // Muestra mensaje de exito y vuelve a la vista anterior
            alerta(javafx.scene.control.Alert.AlertType.INFORMATION, "Éxito", null, "Empleado eliminado correctamente.");
            volver();
        } catch (Exception e) {
            // Muestra mensaje de error si falla la eliminacion
            mensajeErrorLabel.setText("Error al eliminar: " + e.getMessage());
            alerta(javafx.scene.control.Alert.AlertType.ERROR, "Error", null, "Error al eliminar el empleado: " + e.getMessage());
        }
    }

    // Cancela la operacion y vuelve a la vista anterior
    @FXML
    private void cancelar() {
        volver();
    }
}
