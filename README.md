#  🏨 Sistema de Gestión Hotelera (CLIL1_Hotel)

Sistema para la gestión diaria de un hotel desde la perspectiva de los empleados desarrollada para las prácticas de la asignatura Bases de Datos II. Dispone de múltiples ventanas para administrar reservas, clientes, personal, incidencias, catálogo de servicios, organización de actividades y muchas otras. La aplicación está construida con **JavaFX** siguiendo el modelo vista controlador y utiliza **Flyway** (dependencia integrada con Gradle) para la gestión de versiones de la base de datos y la carga automática de datos.

### 👥 Contribuidores
*   **Pablo Araújo Rodríguez**
*   **Odei Alcalde Rodríguez**
*   **Pablo Alonso González**
*   **Lucas Arestiño Lorenzo**
*   **Alejandro Alonso Muiños**
*   **Joel Amorín Rodríguez**

---

## 📓 ¿Cómo correr la aplicacion?

1. Crea una conexion con tu base de datos local mediante **DBeaver** (o cualquier cliente SQL) en el puerto 5432 con el nombre `gestion_hotel_db`.
2. Crea un nuevo rol de usuario llamado `admin_hotel` con contraseña `password123`, para crear el usuario  corriendo el siguiente script SQL sobre la base de datos:
    ```bash
   CREATE USER admin_hotel WITH PASSWORD 'password123' SUPERUSER;
    ```
3. NO ES NECESARIO EJECUTAR LOS SCRIPTS SQL ANUALMENTE para crear las tablas. El proyecto utiliza **Flyway**, lo que significa que al arrancar la aplicación por primera vez, las tablas y los datos de prueba se crearán automáticamente.
4. Abre NeatBeans o el editor de código de tu preferencia y accede a la clase que contiene el metodo main (`src/main/java/app/hotel/gestion/util/Launcher.java`) dale al botón `RUN` o `PLAY` (también se puede ejecutar por terminal con el siguiente comando en Linux)
    ```bash
    ./gradlew run
    ```
5. Si todo funciono correctamente deberias ver por terminal la siguiente salida junto con los mensajes en rojo de Flyway:
> ✅ Flyway migrate ejecutado. Base de datos sincronizada.

> **OPCIONAL**: 
> Si tienes Docker instalado, puedes alojar la base de datos desde él, Flyway también se encargará en este caso de crear y llenar las tablas)
```bash
# Para levantar el contenedor
sudo docker compose up -d
# Para borar el contendor
sudo docker compose down -v
```

### 🔑 Usuarios de Ejemplo
Puedes acceder al sistema con los siguientes perfiles de prueba:

*   **Recepcionista:**
    *   **DNI:** `77889900J`
    *   **Clave:** `admin123`
*   **Limpiador:**
    *   **DNI:** `44556677G`
    *   **Clave:** `limp123`
*   **Animador:**
    *   **DNI:** `22334455E`
    *   **Clave:** `pass123`

---

## 🏗️ Estructura del Proyecto
<center>  
    <img src="src/main/resources/images/esquemaFlujo.png" alt="Esquema Flujo">
</center>  
<center> 
    <img src="src/main/resources/images/paqueteUtil.png" alt="Paquete Util">
</center>

## 🌲 Árbol de Directorios

```text
.
└── main
    ├── java
    │   ├── app
    │   │   └── hotel
    │   │       └── gestion
    │   │           ├── app         # Punto de entrada
    │   │           ├── controller  # CONTROLADORES: Escuchan los clics de la interfaz y mandan órdenes a los Servicios.
    │   │           ├── dao         # MODELO (DAOs): Los únicos autorizados para lanzar consultas sobre la base de datos.
    │   │           ├── model       # MODELO (Entidades): Las clases de datos puros (Cliente, Habitación, Reserva).
    │   │           ├── service     # MODELO (Negocio): Toman decisiones y manejan las transacciones atómicas.
    │   │           └── util        # Herramientas utiles: ConexionDB, cifrado de contraseñas, SceneManager, etc.
    │   └── db
    │       └── migration           # Clase vacia para que FLYWAY corra correctamente
    └── resources
        ├── db
        │   └── migration             # Scripts SQL (V1, V2...) para generar la base de datos y sus tablas.
        ├── images                    # Imagenes para el README.md.
        ├── styles                    # VISTA (Diseño): Hoja CSS para dar estilo.
        └── views                     # VISTA (Estructura): Archivos .fxml organizados.
            ├── admin_dashboard       
            ├── animador_dashboard    
            ├── limpiador_dashboard   
            ├── login                 
            ├── recepcionista_dashboard 
            └── shared_views          
```

---

## 📊 Reparto de trabajo sobre ventanas

| Estado  | Tarea / Módulo                          | Responsable        |
|:-------:|:----------------------------------------|:-------------------|
|    ✅    | **Autenticación de Usuarios**           | `Pablo Araujo`     |
|    ✅    | Fichar Entrada/Salida                   | `Odei Alcalde`     |
|    ✅    | **Ventana Principal: Recepcionista**    | `Pablo Araujo`     |
|    ✅    | **Incidencias**                         | `Odei Alcalde`     |
|    ✅    | **Ventana de Reservas**                 | `Pablo Alonso`     |
|    ✅    | **Registro de Clientes**                | `Pablo Araujo`     |
|    ✅    | **Lanzar Oferta**                       | `Odei Alcalde`     |
|    ✅    | **Check Out**                           | `Pablo Alonso`     |
|    ✅    | **Ventana de Habitaciones**             | `Pablo Alonso`     |
|    ✅    | **Catálogo de Instalaciones**           | `Lucas Arestiño`   |
|    ✅    | Modificar Instalación                   | `Alejandro Alonso` |
|    ✅    | **Lista de Clientes**                   | `Pablo Araujo`     |
|    ✅    | Confirmar Borrado Cliente               | `Alejandro Alonso` |
|    ✅    | **Registrar Empleado**                  | `Lucas Arestiño`   |
|    ✅    | Historial de Ofertas de Cliente         | `Odei Alcalde`     |
|    ✅    | Registro de Consumo de Servicios        | `Joel Amorín`      |
|    ✅    | **Ventana de Empleados**                | `Lucas Arestiño`   |
|    ✅    | **Confirmación de Borrado de Empleado** | `Lucas Arestiño`   |
|    ✅    | Modificar Empleado                      | `Alejandro Alonso` |
|    ✅    | Consulta de Actividades                 | `Alejandro Alonso` |
|    ✅    | **Visualizar Servicios**                | `Pablo Alonso`     |
|    ✅    | **Gestionar Incidencias**               | `Odei Alcalde`     |
|    ✅    | **Ventana Principal: Limpiador**        | `Lucas Arestiño`   |
|    ✅    | Ventana de Carga de Trabajo Limpiadores | `Joel Amorín`      |
|    ✅    | **Gestionar Limpiadores**               | `Alejandro Alonso` |
|    ✅    | Registro de Limpieza                    | `Joel Amorín`      |
|    ✅    | **Ventana Principal: Animador**         | `Lucas Arestiño`   |
|    ✅    | **Organizar Actividad**                 | `Lucas Arestiño`   |
|    ✅    | **Gestionar Animadores**                | `Pablo Alonso`     |

* ✅ **Completado**
* 🏗️ **En construcción**
