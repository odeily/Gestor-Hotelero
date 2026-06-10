package app.hotel.gestion.controller;

import app.hotel.gestion.service.LoginService;
import app.hotel.gestion.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.PasswordField;

// Este controlador hereda de BaseController para heredar la navegación y las alertas
public class CambiarContrasenaController extends BaseController  {

    // Los campos de texto donde el usuario escribe las claves.
    @FXML private PasswordField txtClaveActual, txtClaveNueva, txtClaveConfirmar;

    // Instancia del servicio para no meter lógica de base de datos aquí directamente
    private final LoginService loginService = new LoginService();

    // Se dispara cuando el usuario le da al botón de guardar
    @FXML private void handleGuardar() {
        // Quitamos espacios en blanco por si el usuario se despista
        String act = txtClaveActual.getText().trim();
        String nva = txtClaveNueva.getText().trim();
        String conf = txtClaveConfirmar.getText().trim();

        // Primero miramos que no haya dejado nada vacío
        if (act.isEmpty() || nva.isEmpty() || conf.isEmpty()) {
            alerta(AlertType.WARNING, "Aviso", "Rellena todos los campos.");
            return;
        }

        // Comprobamos que la nueva clave y la repetición sean iguales
        if (!nva.equals(conf)) {
            alerta(AlertType.WARNING, "Error", "Las contraseñas no coinciden.");
            return;
        }

        // Si intenta poner la misma que ya tiene, le avisamos (por seguridad)
        if (nva.equals(act)) {
            alerta(AlertType.WARNING, "Error", "La nueva clave debe ser distinta.");
            return;
        }

        // Recuperamos quién es el usuario que está logueado actualmente
        String dni = SessionManager.getDni();
        String rol = SessionManager.getRol();

        // Llamamos al servicio para que haga el trabajo sucio en la base de datos
        if (loginService.cambiarContrasena(dni, rol, act, nva)) {
            alerta(AlertType.INFORMATION, "Éxito", "Contraseña actualizada.");
            handleAtras(); // Si sale bien, lo mandamos de vuelta
        } else {
            // Si el servicio devuelve false.
            alerta(AlertType.ERROR, "Error", "Fallo al actualizar.");
        }
    }

    // Un pequeño atajo para no tener que pasar el 'header' como null cada vez
    private void alerta(AlertType t, String tit, String msg) {
        alerta(t, tit, null, msg);
    }

    // Cancelar o volver atrás
    @FXML private void handleAtras() {
        volver();
    }
}