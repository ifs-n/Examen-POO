CREATE TABLE Solicitante (
    codigo VARCHAR2(10) NOT NULL,
    nombre VARCHAR2(100) NOT NULL,
    correo VARCHAR2(100) NOT NULL,
    CONSTRAINT Solicitante_PK PRIMARY KEY (codigo),
    CONSTRAINT Solicitante_cod_CK CHECK (REGEXP_LIKE(codigo, '^ENT-[0-9]{4}$')),
    CONSTRAINT Solicitante_mail_CK CHECK (correo LIKE '%_@__%.__%')
);

CREATE TABLE OrdenRecuperacion (
    codigo              VARCHAR2(10) NOT NULL,
    descripcion         VARCHAR2(255) NOT NULL,
    cantidad_de_equipos NUMBER(3) NOT NULL,
    estado              VARCHAR2(20) DEFAULT 'Pendiente' NOT NULL,
    Solicitante_codigo  VARCHAR2(10) NOT NULL,
    CONSTRAINT OrdenRec_PK PRIMARY KEY (codigo),
    CONSTRAINT OrdenRec_Sol_FK FOREIGN KEY (Solicitante_codigo) REFERENCES Solicitante (codigo),
    CONSTRAINT OrdenRec_cod_CK CHECK (REGEXP_LIKE(codigo, '^REC-[0-9]{4}$')),
    CONSTRAINT OrdenRec_cant_CK CHECK (cantidad_de_equipos BETWEEN 1 AND 100),
    CONSTRAINT OrdenRec_est_CK CHECK (estado IN ('Pendiente', 'En proceso', 'Finalizada'))
);

CREATE TABLE RecuperacionDisco (
    OrdenRecuperacion_codigo VARCHAR2(10) NOT NULL,
    gigabytes                NUMBER(3) NOT NULL,
    prioridad                VARCHAR2(15) NOT NULL,
    CONSTRAINT RecDisco_PK PRIMARY KEY (OrdenRecuperacion_codigo),
    CONSTRAINT RecDisco_Orden_FK FOREIGN KEY (OrdenRecuperacion_codigo) REFERENCES OrdenRecuperacion (codigo),
    CONSTRAINT RecDisco_gb_CK CHECK (gigabytes BETWEEN 1 AND 500),
    CONSTRAINT RecDisco_prio_CK CHECK (prioridad IN ('normal', 'urgente'))
);

CREATE TABLE RecuperacionMemoria (
    OrdenRecuperacion_codigo VARCHAR2(10) NOT NULL,
    medio                    VARCHAR2(10) NOT NULL,
    entrega                  VARCHAR2(20) NOT NULL,
    CONSTRAINT RecMem_PK PRIMARY KEY (OrdenRecuperacion_codigo),
    CONSTRAINT RecMem_Orden_FK FOREIGN KEY (OrdenRecuperacion_codigo) REFERENCES OrdenRecuperacion (codigo),
    CONSTRAINT RecMem_medio_CK CHECK (medio IN ('USB', 'SD')),
    CONSTRAINT RecMem_ent_CK CHECK (entrega IN ('digital', 'copia física'))
);