# LabLibre - Sistema de Gestión de Préstamos de Laboratorio

Proyecto desarrollado para el **Parcial del Tercer Corte** de la asignatura **Programación 1** (Facultad de Ingeniería - Universidad Libre).

## Información del Proyecto
* **Estudiante:** Santiago Chaparro Téllez
* **Variante:** Variante 2 — Préstamos de laboratorio (`LabLibre`)
* **Patrón de diseño aplicado:** Strategy (Políticas de cálculo de multa: Normal, Docente y Semana de exámenes)
* **Motor de base de datos:** MySQL 8+ (ejecutado localmente mediante XAMPP / MariaDB)
* **Tecnologías:** Java (JDK 17+), Swing (Interfaz gráfica) y JDBC

---

## Estructura del Proyecto
El código está organizado siguiendo una arquitectura por capas y paquetes:
* `modelo/`: Jerarquía de clases con clase abstracta `Material` y subclases `Libro`, `Portatil` y `Kit`, interfaz `Asegurable` y entidad `Prestamo`.
* `patron/`: Implementación del patrón **Strategy** (`PoliticaMulta`, `MultaNormal`, `MultaDocente` y `MultaSemanaExamenes`).
* `excepciones/`: Excepciones personalizadas de negocio (`PlazoExcedidoException`, `DevolucionInvalidaException`, `MaterialNoDisponibleException`).
* `persistencia/`: Clase de conexión JDBC (`ConexionBD`) e implementación del patrón DAO (`PrestamoDAO`, `PrestamoDAOImpl`).
* `vista/`: Interfaz gráfica de escritorio en Swing (`VentanaLabLibre`) y clase principal (`Main`).
* `lib/`: Librería externa `mysql-connector-j` necesaria para la conexión JDBC.
* `LabLibreDB.sql`: Script SQL para la creación de la base de datos y sus tablas (`materiales` y `prestamos`).

---

## Requisitos Previos
1. Tener instalado **Java JDK 17** o superior.
2. Tener instalado **MySQL** (por ejemplo, a través de **XAMPP** o **MySQL Workbench**).
3. Contar con el conector JDBC de MySQL (`mysql-connector-j-x.x.x.jar`) en la carpeta `lib/` y agregado al *Classpath* / *Referenced Libraries* del proyecto.

---

## Instalación y Ejecución

### 1. Configurar la Base de Datos
1. Inicie el servicio de **MySQL** desde el panel de control de XAMPP (o su gestor local).
2. Abra **MySQL Workbench** o **phpMyAdmin** (`http://localhost/phpmyadmin`).
3. Ejecute el contenido del archivo `LabLibreDB.sql` ubicado en la raíz de este repositorio para crear la base de datos `lablibre` junto con las tablas `materiales` y `prestamos`.
4. Si su usuario de MySQL tiene contraseña distinta a vacía, actualice las credenciales en `persistencia/ConexionBD.java`:
   ```java
   private static final String USER = "root";
   private static final String PASSWORD = "";
   ```

### 2. Ejecutar la Aplicación
* **Desde Visual Studio Code / IDE:**
  1. Abra la carpeta raíz del proyecto.
  2. Verifique que el archivo `mysql-connector-j-*.jar` esté agregado en **Java Projects $\rightarrow$ Referenced Libraries**.
  3. Abra `vista/Main.java` y haga clic en **Run** (o presione `F5`).

* **Desde la terminal (PowerShell / CMD):**
  Ubicado en la carpeta raíz del proyecto, compile y ejecute incluyendo el conector en el classpath:
  ```bash
  mkdir bin
  javac -d bin excepciones/*.java patron/*.java modelo/*.java persistencia/*.java vista/*.java
  java -cp "bin;lib/*" vista.Main
  ```