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