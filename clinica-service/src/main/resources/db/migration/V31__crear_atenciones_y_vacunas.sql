CREATE TABLE atenciones (
    id              BIGSERIAL     PRIMARY KEY,
    mascota_id      BIGINT        NOT NULL,
    cita_id         BIGINT,
    fecha           DATE          NOT NULL DEFAULT CURRENT_DATE,
    motivo          VARCHAR(255)  NOT NULL,
    diagnostico     VARCHAR(500)  NOT NULL,
    tratamiento     VARCHAR(500)  NOT NULL DEFAULT '',
    medicamentos    VARCHAR(500)  NOT NULL DEFAULT '',
    peso            NUMERIC(5, 2),
    proximo_control DATE,
    registrada_por  VARCHAR(100)  NOT NULL,
    registrada_en   TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_atenciones_mascota FOREIGN KEY (mascota_id) REFERENCES mascotas (id) ON DELETE RESTRICT,
    CONSTRAINT fk_atenciones_cita FOREIGN KEY (cita_id) REFERENCES citas (id) ON DELETE SET NULL,
    CONSTRAINT ck_atenciones_peso CHECK (peso IS NULL OR peso > 0)
);

CREATE INDEX ix_atenciones_mascota ON atenciones (mascota_id);
CREATE INDEX ix_atenciones_fecha ON atenciones (fecha);

CREATE TABLE vacunas (
    id                BIGSERIAL    PRIMARY KEY,
    mascota_id        BIGINT       NOT NULL,
    atencion_id       BIGINT,
    nombre            VARCHAR(80)  NOT NULL,
    fecha_aplicacion  DATE         NOT NULL,
    fecha_vencimiento DATE         NOT NULL,
    CONSTRAINT fk_vacunas_mascota FOREIGN KEY (mascota_id) REFERENCES mascotas (id) ON DELETE RESTRICT,
    CONSTRAINT fk_vacunas_atencion FOREIGN KEY (atencion_id) REFERENCES atenciones (id) ON DELETE SET NULL,
    CONSTRAINT ck_vacunas_fechas CHECK (fecha_vencimiento > fecha_aplicacion)
);

CREATE INDEX ix_vacunas_mascota ON vacunas (mascota_id);
CREATE INDEX ix_vacunas_vencimiento ON vacunas (fecha_vencimiento);
