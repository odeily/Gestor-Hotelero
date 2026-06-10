package db.migration;

import org.flywaydb.core.Flyway;
import java.sql.Connection;
import java.sql.DriverManager;
// Clase necesaria para que el module-info.java no dé error con la línea 'opens db.migration

public class FlywayMarker {

    public static void runFlyWay() {
        // Vamos a rellenar las tabls con FLYWAY
        try {
            // Verificar conexión a la base de datos
            try (Connection testConn = DriverManager.getConnection(
                    "jdbc:postgresql://localhost:5432/gestion_hotel_db",
                    "admin_hotel",
                    "password123")) {
                System.out.println("✅ Conexión a base de datos establecida correctamente.");
            }

            // Ejecutar Flyway siempre: solo aplica migraciones pendientes
            Flyway flyway = Flyway.configure()
                    .dataSource(
                            "jdbc:postgresql://localhost:5432/gestion_hotel_db",
                            "admin_hotel",
                            "password123"
                    )
                    .locations("classpath:db/migration")
                    .validateOnMigrate(false)
                    .load();

            flyway.migrate();
            System.out.println("✅ Flyway migrate ejecutado. Base de datos sincronizada.");

        } catch (Exception e) {
            System.err.println("ERROR: No se pudo conectar a la base de datos. ¿Está Docker encendido?");
            e.printStackTrace();
        }
    }
}
