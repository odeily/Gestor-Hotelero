package app.hotel.gestion.controller;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Deque;

// Clase base abstracta para la lógica de navegación y control de la interfaz
public abstract class BaseController {

    // Referenci a la ventana principal de la aplicación
    private static Stage primaryStage;

    // Pila para almacenar el historial de navegación y permitir la funcionalidad de "volver"
    private static final Deque<SceneInfo> history = new ArrayDeque<>();

    // Registro para almacenar la ruta FXML y el título de una escena en el historial
    private record SceneInfo(String fxmlPath, String title) {}

    // Asigna el escenario principal a la clase
    public static void setPrimaryStage(Stage stage) {
        primaryStage = stage;
    }

    // Obtiene la instancia del escenario principal
    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    // Método estático para establecer la primera pantalla de la aplicación
    public static void navegarInicial(String fxmlPath, String title) {
        changeScene(fxmlPath, title);
    }

    // Navegación estándar entre pantallas
    protected void navegar(String fxmlPath, String title) {
        changeScene(fxmlPath, title);
    }

    // Navegación con transferencia de datos entre controladores
    protected void navegar(String fxmlPath, String title, Object initData) {
        changeScene(fxmlPath, title, initData);
    }

    // Sobrecarga privada para facilitar el cambio de escena
    private static void changeScene(String fxmlPath, String title) {
        changeScene(fxmlPath, title, null);
    }

    // Lógica central para cargar el FXML, gestionar el historial y actualizar el Stage
    private static void changeScene(String fxmlPath, String title, Object initData) {
        try {
            // Guarda la escena actual en el historial antes de cambiar a la nueva
            if (primaryStage.getScene() != null) {
                String currentFxml = (String) primaryStage.getScene().getUserData();
                String currentTitle = primaryStage.getTitle();
                if (currentFxml != null) {
                    history.push(new SceneInfo(currentFxml, currentTitle));
                }
            }

            // Carga el archivo FXML desde los recursos
            FXMLLoader loader = new FXMLLoader(BaseController.class.getResource(fxmlPath));
            Parent root = loader.load();

            // Intenta pasar datos al controlador de la nueva escena si se proporcionaron
            initializeControllerData(loader.getController(), initData);

            // Configura y muestra la nueva escena
            Scene scene = new Scene(root);
            scene.setUserData(fxmlPath); // Almacenamos la ruta en UserData para recuperarla en el historial
            primaryStage.setTitle(title);
            primaryStage.setScene(scene);
            primaryStage.centerOnScreen();
            primaryStage.show();
        } catch (IOException e) {
            System.err.println("Error al navegar a: " + fxmlPath);
            e.printStackTrace();
        }
    }

    // Usa reflexión para buscar un método 'initData' en el controlador destino y pasarle los datos
    private static void initializeControllerData(Object controller, Object initData) {
        if (controller == null || initData == null) {
            return;
        }
        for (Method method : controller.getClass().getMethods()) {
            // Busca un método que se llame initData y reciba exactamente un parámetro
            if (!"initData".equals(method.getName()) || method.getParameterCount() != 1) {
                continue;
            }
            // Verifica que el tipo de dato enviado sea compatible con el que espera el método
            Class<?> parameterType = method.getParameterTypes()[0];
            if (!parameterType.isAssignableFrom(initData.getClass())) {
                continue;
            }
            try {
                method.invoke(controller, initData);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException("No se pudo inicializar datos de navegación en " + controller.getClass().getSimpleName(), e);
            }
            return;
        }
    }

    // Método vinculado a FXML para retroceder a la pantalla anterior utilizando la pila 'history'
    @javafx.fxml.FXML
    protected void volver() {
        if (!history.isEmpty()) {
            SceneInfo previousScene = history.pop();
            try {
                FXMLLoader loader = new FXMLLoader(BaseController.class.getResource(previousScene.fxmlPath));
                Parent root = loader.load();
                Scene scene = new Scene(root);
                scene.setUserData(previousScene.fxmlPath);
                primaryStage.setTitle(previousScene.title);
                primaryStage.setScene(scene);
                primaryStage.centerOnScreen();
            } catch (IOException e) {
                System.err.println("Error al volver a: " + previousScene.fxmlPath);
                e.printStackTrace();
            }
        } else {
            System.err.println("No hay escenas anteriores");
        }
    }

    // Utilidad para mostrar diálogos de alerta de forma rápida y estandarizada
    protected void alerta(Alert.AlertType type, String title, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}