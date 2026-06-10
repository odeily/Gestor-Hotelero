package app.hotel.gestion.controller;

import app.hotel.gestion.model.Instalacion;
import app.hotel.gestion.service.InstalacionService;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

// Controlador para localizar una instalación del hotel y editar sus propiedades
public class ModificarInstalacionController extends BaseController  {

    // Elementos para la parte de búsqueda
    @FXML private TextField nombreBusquedaField;
    @FXML private Button buscarButton;
    @FXML private Label mensajeLabel;

    // Contenedor que agrupa los campos de edición
    @FXML private VBox camposEdicionVBox;
    @FXML private TextField nombreField;
    @FXML private TextField aforoField;
    @FXML private Button aplicarCambiosButton;

    private InstalacionService instalacionService;
    // Guardamos la instalación que encontramos para tener su ID a mano al actualizar
    private Instalacion instalacionActual;

    public ModificarInstalacionController() {
        // Inicializamos el service que se conecta con la lógica de negocio
        this.instalacionService = new InstalacionService();
    }

    // Lógica para el botón de búsqueda
    @FXML
    private void buscarInstalacion() {
        String nombreBusqueda = nombreBusquedaField.getText();
        // Llamamos al service para ver si existe esa instalación
        instalacionActual = instalacionService.buscarInstalacionPorNombre(nombreBusqueda);

        if (instalacionActual != null) {
            // Si existe, preparamos los campos y mostramos el panel de edición
            mensajeLabel.setText("Instalación encontrada. Puede editar los datos.");
            mensajeLabel.setStyle("-fx-text-fill: green;");
            nombreField.setText(instalacionActual.nombre());
            aforoField.setText(String.valueOf(instalacionActual.aforoMax()));
            camposEdicionVBox.setVisible(true);
        } else {
            // Si no hay suerte, avisamos en rojo y escondemos el panel por si estaba abierto
            mensajeLabel.setText("Error: No se encontró ninguna instalación con ese nombre.");
            mensajeLabel.setStyle("-fx-text-fill: red;");
            camposEdicionVBox.setVisible(false);
        }
    }

    // Lógica para guardar los nuevos datos
    @FXML
    private void aplicarCambios() {
        try {
            String nuevoNombre = nombreField.getText();
            // Controlamos que el aforo sea un número
            int nuevoAforo = Integer.parseInt(aforoField.getText());

            // Creamos un nuevo objeto con el ID original pero con los datos actualizados
            Instalacion instalacionModificada = new Instalacion(instalacionActual.idInstalacion(), nuevoNombre, nuevoAforo);

            // Le pedimos al service que persista los cambios en la base de datos
            instalacionService.modificarInstalacion(instalacionModificada);

            // Feedback de éxito y reseteamos la vista
            mensajeLabel.setText("¡Instalación actualizada con éxito!");
            mensajeLabel.setStyle("-fx-text-fill: green;");
            camposEdicionVBox.setVisible(false);

        } catch (NumberFormatException e) {
            // Error de usuario al meter letras en el aforo
            mensajeLabel.setText("Error: El aforo debe ser un número válido.");
            mensajeLabel.setStyle("-fx-text-fill: red;");
        } catch (Exception e) {
            // Cualquier otro error de base de datos o lógica
            mensajeLabel.setText("Error: " + e.getMessage());
            mensajeLabel.setStyle("-fx-text-fill: red;");
        }
    }
}