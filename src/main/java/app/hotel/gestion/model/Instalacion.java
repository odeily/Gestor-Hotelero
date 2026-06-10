package app.hotel.gestion.model;

// Un Record es una forma compacta de crear clases que solo sirven para transportar datos
// Java genera automáticamente los getters (nombre(), aforoMax()), el constructor, equals, hashCode y toString
public record Instalacion(
        int idInstalacion, // ID que viene de la base de datos
        String nombre,      // Nombre de la zona o instalación
        int aforoMax        // Límite de personas permitido
) {}