package app.hotel.gestion.controller;

import app.hotel.gestion.service.FichajeService;
import app.hotel.gestion.service.LoginService;
import app.hotel.gestion.util.RutasVistas;
import app.hotel.gestion.util.SessionManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController extends BaseController  {

    @FXML private TextField txtDni;
    @FXML private PasswordField txtPass;
    @FXML private Label lblStatus;
    private final LoginService loginService = new LoginService();
    private final FichajeService fichajeService = new FichajeService();

    @FXML
    private void handleLogin(ActionEvent event) {
        String dni = txtDni.getText();
        String pass = txtPass.getText();

        // Delegamos la validación y consulta al Servicio
        String[] resultado = loginService.procesarLogin(dni, pass);

        // Evaluamos si el servicio nos devolvió un error
        if ("ERROR".equals(resultado[0])) {
            lblStatus.setText(resultado[1]);
            lblStatus.setStyle("-fx-text-fill: red;");
            return;
        }

        String rol = resultado[0];
        String nombre = resultado[1];
        String permisos = resultado.length > 2 ? resultado[2] : "USUARIO";

        // Hacemos fichar al empleado
        if (requiereFichaje(rol) && !fichajeService.registrarEntradaEnLogin(rol, dni)) {
            lblStatus.setText("No se pudo registrar la entrada en el login.");
            lblStatus.setStyle("-fx-text-fill: red;");
            return;
        }
        // El SessionManager se actualiza con un nuevo usuario activo
        SessionManager.startSession(dni, nombre, rol, permisos);

        lblStatus.setText("¡Bienvenido/a, " + nombre + "!");
        lblStatus.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
        // Mostramos la ventana correspondiente al rol del usuario
        switch (rol) {
            case "RECEPCIONISTA":
                    navegar(RutasVistas.DASHBOARD_RECEPCIONISTA, "Recepción - " + nombre);
                    break;
            case "LIMPIADOR":
                    navegar(RutasVistas.DASHBOARD_LIMPIADOR, "Mantenimiento y Limpieza - " + nombre);
                    break;
            case "ANIMADOR":
                    navegar(RutasVistas.DASHBOARD_ANIMADOR, "Animación y Eventos - " + nombre);
                    break;
            default:
                // Alerta por rol todavia no presente
                alerta(
                        Alert.AlertType.WARNING,
                        "Módulo no existente",
                        "Acceso concedido como " + rol,
                        "El inicio de sesión ha sido exitoso, pero el panel de control visual para este departamento existe"
                );
                break;
        }
    }
    // Para borrar el contenido
    @FXML
    private void handleCancelar(ActionEvent event) {
        txtDni.clear();
        txtPass.clear();
        lblStatus.setText("Operación cancelada.");
        lblStatus.setStyle("-fx-text-fill: black;");
    }
    // Funcion auxiliar para ver si se requiere fichar
    private boolean requiereFichaje(String rol) {
        return "RECEPCIONISTA".equals(rol) || "LIMPIADOR".equals(rol) || "ANIMADOR".equals(rol);
    }
}
