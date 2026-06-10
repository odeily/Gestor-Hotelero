package app.hotel.gestion.dao;

import app.hotel.gestion.model.Empleado;
import app.hotel.gestion.util.PasswordUtil;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

// DAO para empleados. Gestiona la complejidad de tener varias tablas (Recepcionista, Limpiador, Animador).
public class EmpleadoDAO extends BaseDAO<Empleado> {

    // Convierte una fila de la base de datos en un objeto Empleado
    // Usa muchos bloques try-catch individuales porque al hacer UNION de tablas algunas columnas pueden no venir en todas las consultas.
    @Override
    protected Empleado mapRow(ResultSet rs) throws SQLException {
        // Gestión de fechas
        java.sql.Date sqlDateNac = rs.getDate("fecha_nacimiento");
        LocalDate fechaNac = null;
        try { fechaNac = (sqlDateNac != null) ? sqlDateNac.toLocalDate() : null; } catch(Exception e) {}

        java.sql.Date sqlDateCont = rs.getDate("fecha_contratacion");
        LocalDate fechaCont = null;
        try { fechaCont = (sqlDateCont != null) ? sqlDateCont.toLocalDate() : null; } catch(Exception e) {}

        // Intentamos leer clave, tipo y permisos, que pueden ser nulos según la consulta
        String clave = null;
        try { clave = rs.getString("clave"); } catch(Exception e) {}

        String tipo = null;
        try { tipo = rs.getString("tipo"); } catch(Exception e) {}

        String permisos = null;
        try { permisos = rs.getString("permisosBD"); } catch(Exception e) {}

        return new Empleado(
                rs.getString("dni"),
                rs.getString("nombre"),
                rs.getString("apellido1"),
                rs.getString("apellido2"),
                rs.getString("telefono"),
                rs.getString("direccion"),
                rs.getString("correo_electronico"),
                fechaNac,
                permisos,
                fechaCont,
                rs.getDouble("sueldo_anual"),
                clave,
                tipo
        );
    }

    // Registra un empleado en su tabla correspondiente según su rol
    public boolean registrarEmpleado(Connection conn, String dni, String nombre, String apellido1, String apellido2,
                                     String telefono, String correo, String direccion,
                                     LocalDate fechaNacimiento, String tipoEmpleado, String permisosBD,
                                     double salario, LocalDate fechaContratacion) throws SQLException {

        String tabla = getTablaFromTipo(tipoEmpleado);
        if (tabla == null) return false;

        // Por defecto, la clave inicial es su propio DNI hasheado
        String clave = PasswordUtil.hashear(dni);

        String sql = "INSERT INTO " + tabla + " (dni, nombre, apellido1, apellido2, telefono, direccion, " +
                "correo_electronico, fecha_nacimiento, permisosBD, fecha_contratacion, sueldo_anual, clave) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        return executeUpdate(conn, sql, dni, nombre, apellido1,
                (apellido2 != null && !apellido2.isEmpty()) ? apellido2 : null,
                telefono, direccion, correo, fechaNacimiento, permisosBD, fechaContratacion, salario, clave);
    }

    // Junta a todos los empleados de todas las tablas en una sola lista usando UNION
    public List<Empleado> obtenerListadoEmpleados(Connection conn) throws SQLException {
        String sql =
                "SELECT 'RECEPCIONISTA' as tipo, dni, nombre, apellido1, apellido2, telefono, correo_electronico, direccion, fecha_contratacion, sueldo_anual, null as clave, null as fecha_nacimiento, null as permisosBD FROM RECEPCIONISTA " +
                        "UNION " +
                        "SELECT 'LIMPIADOR' as tipo, dni, nombre, apellido1, apellido2, telefono, correo_electronico, direccion, fecha_contratacion, sueldo_anual, null as clave, null as fecha_nacimiento, null as permisosBD FROM LIMPIADOR " +
                        "UNION " +
                        "SELECT 'ANIMADOR' as tipo, dni, nombre, apellido1, apellido2, telefono, correo_electronico, direccion, fecha_contratacion, sueldo_anual, null as clave, null as fecha_nacimiento, null as permisosBD FROM ANIMADOR";

        List<Empleado> resultados = new java.util.ArrayList<>();
        try (java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
            try (ResultSet rs = pstmt.executeQuery()) {
                while(rs.next()) {
                    resultados.add(mapRow(rs));
                }
            }
        }
        return resultados;
    }

    // Elimina al empleado de su tabla específica
    public boolean eliminarEmpleado(Connection conn, String dni, String tipoEmpleado) throws SQLException {
        String tabla = getTablaFromTipo(tipoEmpleado);
        if (tabla == null) return false;
        String sql = "DELETE FROM " + tabla + " WHERE dni = ?";
        return executeUpdate(conn, sql, dni);
    }

    // Busca un único empleado por DNI y tipo
    public Empleado obtenerEmpleado(Connection conn, String dni, String tipo) throws SQLException {
        String tabla = getTablaFromTipo(tipo);
        if (tabla == null) return null;

        String sql = "SELECT '" + tipo + "' as tipo, * FROM " + tabla + " WHERE dni = ?";
        return executeQuerySingle(conn, sql, dni);
    }

    // Actualiza los datos de un empleado. No permite cambiar el DNI (clave primaria).
    public boolean actualizarEmpleado(Connection conn, Empleado empleado) throws SQLException {
        String tabla = getTablaFromTipo(empleado.tipo());
        if (tabla == null) return false;

        String sql = "UPDATE " + tabla + " SET nombre = ?, apellido1 = ?, apellido2 = ?, telefono = ?, direccion = ?, " +
                "correo_electronico = ?, fecha_nacimiento = ?, permisosBD = ?, fecha_contratacion = ?, sueldo_anual = ? " +
                "WHERE dni = ?";

        return executeUpdate(conn, sql, empleado.nombre(), empleado.apellido1(), empleado.apellido2(),
                empleado.telefono(), empleado.direccion(), empleado.correoElectronico(),
                empleado.fechaNacimiento(), empleado.permisosBD(), empleado.fechaContratacion(),
                empleado.sueldoAnual(), empleado.dni());
    }

    // Verifica si un DNI ya existe en cualquiera de las tres tablas de empleados
    public boolean existeEmpleado(Connection conn, String dni) throws SQLException {
        String sql = "SELECT COUNT(*) FROM (" +
                "SELECT dni FROM RECEPCIONISTA WHERE dni = ? " +
                "UNION ALL " +
                "SELECT dni FROM LIMPIADOR WHERE dni = ? " +
                "UNION ALL " +
                "SELECT dni FROM ANIMADOR WHERE dni = ?" +
                ") as t";
        try (java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, dni);
            pstmt.setString(2, dni);
            pstmt.setString(3, dni);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    // Método auxiliar para saber a qué tabla SQL ir según el tipo de empleado
    private String getTablaFromTipo(String tipo) {
        if (tipo == null) return null;
        return switch (tipo.toUpperCase()) {
            case "RECEPCIONISTA" -> "RECEPCIONISTA";
            case "LIMPIADOR" -> "LIMPIADOR";
            case "ANIMADOR" -> "ANIMADOR";
            default -> null;
        };
    }
}