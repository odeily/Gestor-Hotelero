package app.hotel.gestion.controller;

import app.hotel.gestion.model.Empleado;
import app.hotel.gestion.service.EmpleadoService;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

// Controlador para editar toda la ficha de un empleado
public class ModificarEmpleadoController extends BaseController  {

    @FXML
    private TextField dniField, nombreField, apellido1Field, apellido2Field, telefonoField, direccionField, correoField, permisosField, sueldoField;
    @FXML
    private DatePicker fechaNacimientoPicker, fechaContratacionPicker;
    @FXML
    private Label mensajeLabel;

    private EmpleadoService empleadoService;
    private Empleado empleado; // Guardamos el estado original del empleado

    public ModificarEmpleadoController() {
        this.empleadoService = new EmpleadoService();
    }

    // Este método lo llama el BaseController al navegar.
    // Rellenamos el formulario con los datos que ya tenemos en la base de datos.
    public void initData(Empleado empleado) {
        this.empleado = empleado;
        if (empleado != null) {
            dniField.setText(empleado.dni());
            //El DNI es la ID, si lo cambian perdemos la referencia en el WHERE del SQL.
            dniField.setEditable(false);

            nombreField.setText(empleado.nombre());
            apellido1Field.setText(empleado.apellido1());
            apellido2Field.setText(empleado.apellido2());
            telefonoField.setText(empleado.telefono());
            direccionField.setText(empleado.direccion());
            correoField.setText(empleado.correoElectronico());
            fechaNacimientoPicker.setValue(empleado.fechaNacimiento());
            permisosField.setText(empleado.permisosBD());
            fechaContratacionPicker.setValue(empleado.fechaContratacion());
            sueldoField.setText(String.valueOf(empleado.sueldoAnual()));
        }
    }

    // El botón de "Aplicar"
    @FXML
    private void aplicarCambios() {
        try {
            // Un chequeo de seguridad por si algo falló en la navegación
            if (empleado == null) {
                mensajeLabel.setText("No se ha recibido ningún empleado para modificar.");
                return;
            }

            // Creamos la nueva instancia con los datos de los inputs.
            // Mantenemos DNI, clave y tipo del objeto original para no perderlos.
            Empleado empleadoModificado = new Empleado(
                    empleado.dni(),
                    nombreField.getText(),
                    apellido1Field.getText(),
                    apellido2Field.getText(),
                    telefonoField.getText(),
                    direccionField.getText(),
                    correoField.getText(),
                    fechaNacimientoPicker.getValue(),
                    permisosField.getText(),
                    fechaContratacionPicker.getValue(),
                    Double.parseDouble(sueldoField.getText()),
                    empleado.clave(),
                    empleado.tipo()
            );

            // Mandamos el objeto al service para que actualice la base de datos
            empleadoService.modificarEmpleado(empleadoModificado);

            // Si todo fue bien, avisamos con un pop-up y cerramos la ventana
            alerta(javafx.scene.control.Alert.AlertType.INFORMATION, "Éxito", null, "Empleado modificado correctamente.");
            volver();

        } catch (NumberFormatException e) {
            // Si el usuario mete letras en el sueldo, capturamos el error aquí
            mensajeLabel.setText("El sueldo debe ser un número válido.");
        } catch (Exception e) {
            // Cualquier otro error
            mensajeLabel.setText("Error al modificar: " + e.getMessage());
        }
    }

    // Si el usuario se lo piensa mejor, volvemos atrás sin hacer nada
    @FXML
    private void cancelar() {
        volver();
    }
}