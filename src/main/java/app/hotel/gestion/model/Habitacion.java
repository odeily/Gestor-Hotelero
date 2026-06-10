package app.hotel.gestion.model;

// Un Record nos permite crear clases cuya unica mision va a ser transportar datos
// Java genera automáticamente los getters, el constructor, equals, hashCode y toString
public record Habitacion(int numPuerta, int capacidad, String gama, double precio, int metrosCuadrados, boolean balcon, String titular) {}
