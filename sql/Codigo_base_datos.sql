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
                                   codigo             VARCHAR(10)  NOT NULL,
                                   descripcion        VARCHAR(255) NOT NULL,
                                   cantidad_de_equipos INT         NOT NULL,
                                   estado             VARCHAR(20)  NOT NULL DEFAULT 'Pendiente',
                                   Solicitante_codigo VARCHAR(10)  NOT NULL,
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

-- Insert de datos a la base

INSERT INTO Solicitante (codigo, nombre, correo) VALUES
                                                     ('ENT-0001', 'Camila Rojas', 'camila.rojas@correo.cl'),
                                                     ('ENT-0002', 'Diego Morales', 'diego.morales@empresa.cl');


INSERT INTO OrdenRecuperacion (codigo, descripcion, cantidad_de_equipos, estado, Solicitante_codigo) VALUES
                                                                                                         ('REC-0001', 'HDD SATA con partición corrupta y sectores dañados', 1, 'Pendiente', 'ENT-0001'),
                                                                                                         ('REC-0002', 'SSD NVMe con borrado accidental de archivos contables', 2, 'En proceso', 'ENT-0001'),
                                                                                                         ('REC-0003', 'Pendrive USB con sistema de archivos RAW', 3, 'Pendiente', 'ENT-0002'),
                                                                                                         ('REC-0004', 'Tarjeta SD de cámara con fotos eliminadas', 1, 'Finalizada', 'ENT-0002');


INSERT INTO RecuperacionDisco (OrdenRecuperacion_codigo, gigabytes, prioridad) VALUES
                                                                                   ('REC-0001', 250, 'normal'),
                                                                                   ('REC-0002', 480, 'urgente');

INSERT INTO RecuperacionMemoria (OrdenRecuperacion_codigo, medio, entrega) VALUES
                                                                               ('REC-0003', 'USB', 'digital'),
                                                                               ('REC-0004', 'SD', 'copia física');
-- Creacion usuario

CREATE USER IF NOT EXISTS 'alumno_java'@'localhost' IDENTIFIED BY 'ExamenPOO_2026';

GRANT SELECT, INSERT, UPDATE, DELETE ON `tecnorescate`.* TO 'alumno_java'@'localhost';