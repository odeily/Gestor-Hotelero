package app.hotel.gestion.util;
// Clase que preserva los datos del usuario que tiene
// su sesion abierta durante la ejecucion del programa
public class SessionManager {
    private static String dni, nombre, rol, permisos;
    // Metodo llamado en el proceso de LOGIN
    public static void startSession(String currentDni, String currentNombre, String currentRol, String currentPermisos) {
        dni = currentDni; nombre = currentNombre; rol = currentRol; permisos = currentPermisos;
    }
    // Metodo llamado al fichar la salida del Empleado del sistema
    public static void endSession() {
        dni = nombre = rol = permisos = null;
    }
    // Metodos auxiliares para consultar
    public static String getDni() { return dni; }
    public static String getNombre() { return nombre; }
    public static String getRol() { return rol; }
    public static boolean isAdmin() { return "ADMIN".equalsIgnoreCase(permisos); }
}
