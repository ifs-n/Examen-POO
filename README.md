# Examen-POO
Repositorio para examen de Programación orientada a objetos - Java
# ️ TecnoRescate — Sistema de Gestión de Recuperación de Datos

Aplicación de escritorio desarrollada en **Java** y **JavaFX** para la gestión integral de órdenes de recuperación de datos (discos de almacenamiento y memorias extraíbles), entidades solicitantes, control de capacidad operativa del taller y cálculo automático de costos y descuentos.

---

##  Tabla de Contenidos

- [Características Principales](#-características-principales)
- [Tecnologías Utilizadas](#-tecnologías-utilizadas)
- [Arquitectura y Estructura del Proyecto](#-arquitectura-y-estructura-del-proyecto)
- [Reglas de Negocio y Validaciones](#-reglas-de-negocio-y-validaciones)
- [Configuración de la Base de Datos](#-configuración-de-la-base-de-datos)
- [Instalación y Ejecución](#-instalación-y-ejecución)

---

##  Características Principales

- **Gestión CRUD de Órdenes:** Registro, visualización en tabla (`TableView`), edición con formulario precargado y eliminación con confirmación de seguridad.
- **Gestión Integrada de Solicitantes:** Selección de solicitantes existentes o registro de nuevas entidades (`ENT-XXXX`) directamente durante la creación de una solicitud.
- **Formularios Dinámicos por Tipo de Orden:** Habilitación y bloqueo automático de campos específicos según el tipo seleccionado (`RecuperacionDisco` o `RecuperacionMemoria`).
- **Búsqueda en Tiempo Real:** Filtrado instantáneo por código de orden (`REC-XXXX`), código de entidad (`ENT-XXXX`) o nombre del solicitante sin necesidad de botones de confirmación.
- **Control de Flujo de Estados:** Progresión secuencial estricta (`Pendiente` $\rightarrow$ `En proceso` $\rightarrow$ `Finalizada`) con bloqueo de edición sobre órdenes finalizadas.
- **Cálculo Automático de Tarifas y Descuentos:** Cálculo dinámico del valor total en pesos chilenos (CLP) según el tipo de soporte, prioridad/entrega y aplicación automática del **10% de descuento** por fidelidad.
- **Interfaz Personalizada:** Hoja de estilos CSS propia (`estilo.css`) aplicada en la vista principal y en el formulario modal.

---

##  Tecnologías Utilizadas

| Tecnología / Librería | Versión | Propósito |
| :--- | :--- | :--- |
| **Java** | `16+` | Lenguaje principal de desarrollo (`maven-compiler-plugin` 3.13.0) |
| **JavaFX (`controls` / `fxml`)** | `21.0.6` | Interfaz gráfica de escritorio y vistas declarativas FXML |
| **MySQL** | `8.x` | Motor de base de datos relacional |
| **MySQL Connector/J** | `8.4.0` | Driver JDBC para persistencia de datos |
| **Apache Maven** | `3.x` | Gestión de dependencias y ciclo de vida (`javafx-maven-plugin` 0.0.8) |
| **JUnit Jupiter** | `5.12.1` | Pruebas unitarias |

---

## ️ Arquitectura y Estructura del Proyecto

El proyecto está organizado bajo el sistema de módulos de Java (`module-info.java`) y una arquitectura en capas que separa la interfaz gráfica, la lógica de negocio y el acceso a datos:

```text
Examen-POO/
├── src/
│   └── main/
│       ├── java/
│       │   ├── cl/duoc/tecnorescate/
│       │   │   ├── app/
│       │   │   │   ├── App.java                    # Clase principal de la aplicación JavaFX
│       │   │   │   └── Launcher.java               # Punto de entrada auxiliar para ejecución
│       │   │   ├── connection/
│       │   │   │   └── ConexionBD.java             # Gestión de conexión JDBC con MySQL
│       │   │   ├── controller/
│       │   │   │   ├── MainController.java         # Controlador de la vista principal, tabla y buscador
│       │   │   │   └── ControllerSolicitudes.java  # Controlador del modal de registro y edición
│       │   │   ├── dao/
│       │   │   │   ├── AccesoDatosException.java   # Excepción personalizada de persistencia
│       │   │   │   ├── OrdenDAO.java               # Contrato genérico DAO para órdenes
│       │   │   │   ├── RecuperacionDiscoDAO.java   # Implementación JDBC para órdenes de disco
│       │   │   │   ├── RecuperacionMemoriaDAO.java # Implementación JDBC para órdenes de memoria
│       │   │   │   └── SolicitanteDAO.java         # Implementación JDBC para solicitantes
│       │   │   ├── model/
│       │   │   │   ├── OrdenRecuperacion.java      # Clase abstracta base 
│       │   │   │   ├── RecuperacionDisco.java      # Subtipo para discos
│       │   │   │   ├── RecuperacionMemoria.java    # Subtipo para memorias
│       │   │   │   ├── Resumible.java              # Interfaz de negocio para resúmenes
│       │   │   │   └── Solicitante.java            # Entidad relacionada
│       │   │   └── repository/
│       │   │       └── OrdenRepository.java        # Reglas de negocio, cupos, descuentos y correlación
│       │   └── module-info.java                    # Descriptor del módulo Java
│       └── resources/
│           └── view/
│               ├── estilo.css                      # Hoja de estilos CSS personalizada
│               ├── main-view.fxml                  # Vista principal de gestión
│               └── registro-solicitud.fxml         # Vista secundaria modal de registro/edición
├── mvnw                                            
├── mvnw.cmd                                        
├── pom.xml                                         # Configuración de Maven y dependencias
└── README.md                                       # Documentación del proyecto
```

---

##  Reglas de Negocio y Validaciones

### 1. Tarifas y Cálculo de Valor (`calcularValor()`)
* **Recuperación de Disco (`RecuperacionDisco`):**
  $$\text{Valor} = \text{Equipos} \times \text{Gigabytes} \times \text{Tarifa}$$
  * Prioridad `normal`: **$50 CLP** por GB/equipo.
  * Prioridad `urgente`: **$150 CLP** por GB/equipo.
* **Recuperación de Memoria (`RecuperacionMemoria`):**
  $$\text{Valor} = \text{Equipos} \times (\text{Tarifa Medio} + \text{Recargo Entrega})$$
  * Medio `USB`: **$2.000 CLP** | Medio `SD`: **$3.500 CLP**.
  * Entrega `digital`: **$0 CLP** | Entrega `copia física`: **$500 CLP**.

### 2. Restricciones de Capacidad y Descuentos
* **Límite por Solicitante:** Máximo **5 solicitudes activas** en total (sumando Disco y Memoria, excluyendo las órdenes en estado `Finalizada`).
* **Límite Global del Taller:** Máximo **10 solicitudes de disco activas** y **8 solicitudes de memoria activas** simultáneamente en el sistema.
* **Descuento por Volumen:** Se aplica automáticamente un **10% de descuento** sobre el valor de las órdenes cuando el solicitante posee **3 o más solicitudes activas**.

### 3. Validaciones de Integridad
* **Códigos Correlativos:** Formato `REC-0001` (inmutable tras el registro) para órdenes y `ENT-0001` para solicitantes.
* **Rangos Numéricos:** Cantidad de equipos entre `1` y `100`; capacidad de disco entre `1` y `500` GB.
* **Datos de Solicitante:** Nombre obligatorio y correo electrónico con formato válido (`usuario@dominio.ext`), evitando registros duplicados.

---

## ️ Configuración de la Base de Datos

El esquema relacional utiliza herencia de tabla por subclase (`OrdenRecuperacion` $\rightarrow$ `RecuperacionDisco` / `RecuperacionMemoria`) con restricciones `CHECK` a nivel de motor InnoDB.

Ejecuta el siguiente script en tu servidor **MySQL 8.x** antes de iniciar la aplicación:

```sql
CREATE DATABASE IF NOT EXISTS tecnorescate
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE tecnorescate;

CREATE TABLE Solicitante (
    codigo VARCHAR(10) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(100) NOT NULL,
    CONSTRAINT Solicitante_PK PRIMARY KEY (codigo),
    CONSTRAINT Solicitante_cod_CK CHECK (codigo REGEXP '^ENT-[0-9]{4}$'),
    CONSTRAINT Solicitante_mail_CK CHECK (correo LIKE '%_@__%.__%')
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE OrdenRecuperacion (
    codigo              VARCHAR(10)  NOT NULL,
    descripcion         VARCHAR(255) NOT NULL,
    cantidad_de_equipos INT          NOT NULL,
    estado              VARCHAR(20)  NOT NULL DEFAULT 'Pendiente',
    Solicitante_codigo  VARCHAR(10)  NOT NULL,
    CONSTRAINT OrdenRec_PK PRIMARY KEY (codigo),
    CONSTRAINT OrdenRec_Sol_FK FOREIGN KEY (Solicitante_codigo)
        REFERENCES Solicitante (codigo),
    CONSTRAINT OrdenRec_cod_CK CHECK (codigo REGEXP '^REC-[0-9]{4}$'),
    CONSTRAINT OrdenRec_cant_CK CHECK (cantidad_de_equipos BETWEEN 1 AND 100),
    CONSTRAINT OrdenRec_est_CK CHECK (estado IN ('Pendiente', 'En proceso', 'Finalizada'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE RecuperacionDisco (
    OrdenRecuperacion_codigo VARCHAR(10) NOT NULL,
    gigabytes                INT         NOT NULL,
    prioridad                VARCHAR(15) NOT NULL,
    CONSTRAINT RecDisco_PK PRIMARY KEY (OrdenRecuperacion_codigo),
    CONSTRAINT RecDisco_Orden_FK FOREIGN KEY (OrdenRecuperacion_codigo)
        REFERENCES OrdenRecuperacion (codigo),
    CONSTRAINT RecDisco_gb_CK CHECK (gigabytes BETWEEN 1 AND 500),
    CONSTRAINT RecDisco_prio_CK CHECK (prioridad IN ('normal', 'urgente'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE RecuperacionMemoria (
    OrdenRecuperacion_codigo VARCHAR(10) NOT NULL,
    medio                    VARCHAR(10) NOT NULL,
    entrega                  VARCHAR(20) NOT NULL,
    CONSTRAINT RecMem_PK PRIMARY KEY (OrdenRecuperacion_codigo),
    CONSTRAINT RecMem_Orden_FK FOREIGN KEY (OrdenRecuperacion_codigo)
        REFERENCES OrdenRecuperacion (codigo),
    CONSTRAINT RecMem_medio_CK CHECK (medio IN ('USB', 'SD')),
    CONSTRAINT RecMem_ent_CK CHECK (entrega IN ('digital', 'copia física'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```
---

##  Instalación y Ejecución

### Requisitos Previos
- **JDK 16** o superior instalado y configurado en `JAVA_HOME`.
- **MySQL Server 8.0+** en ejecución con el esquema `tecnorescate` creado.
- **Apache Maven 3.8+** (opcional si utilizas el *Maven Wrapper* `mvnw` incluido en el repositorio).

### Pasos para Ejecutar
1. Clona o descarga el repositorio en tu equipo:
   ```bash
   git clone [https://github.com/tu-usuario/Examen-POO.git](https://github.com/tu-usuario/Examen-POO.git)
   cd Examen-POO
   ```
2. Compila el proyecto y ejecuta la aplicación mediante el plugin de JavaFX (o usando `./mvnw` / `mvnw.cmd`):
   ```bash
   mvn clean javafx:run
   ```
   *(En Windows sin Maven global instalado, puedes usar `.\mvnw.cmd clean javafx:run`; en Linux/macOS `./mvnw clean javafx:run`).*

3. Para ejecutar las pruebas unitarias:
   ```bash
   mvn test
   ```