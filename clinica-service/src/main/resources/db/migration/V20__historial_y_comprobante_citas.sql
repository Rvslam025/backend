ALTER TABLE citas ADD COLUMN motivo VARCHAR(255) NOT NULL DEFAULT '';
ALTER TABLE citas ADD COLUMN comprobante VARCHAR(20);

UPDATE citas SET comprobante = 'VSM-' || LPAD(id::text, 6, '0');

ALTER TABLE citas ADD CONSTRAINT uk_citas_comprobante UNIQUE (comprobante);

CREATE TABLE citas_historial (
    id             BIGSERIAL    PRIMARY KEY,
    cita_id        BIGINT       NOT NULL,
    estado         VARCHAR(15)  NOT NULL,
    fecha          DATE         NOT NULL,
    hora           TIME         NOT NULL,
    detalle        VARCHAR(255) NOT NULL DEFAULT '',
    registrado_por VARCHAR(100) NOT NULL,
    registrado_en  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_historial_cita FOREIGN KEY (cita_id) REFERENCES citas (id) ON DELETE CASCADE
);

INSERT INTO citas_historial (cita_id, estado, fecha, hora, detalle, registrado_por, registrado_en)
SELECT id, estado, fecha, hora, 'Solicitud registrada', cliente_nombre, creada_en FROM citas;

CREATE INDEX ix_historial_cita ON citas_historial (cita_id);
