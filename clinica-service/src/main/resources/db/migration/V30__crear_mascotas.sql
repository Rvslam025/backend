CREATE TABLE mascotas (
    id               BIGSERIAL     PRIMARY KEY,
    dueno_id         BIGINT        NOT NULL,
    dueno_nombre     VARCHAR(100)  NOT NULL,
    nombre           VARCHAR(60)   NOT NULL,
    especie          VARCHAR(20)   NOT NULL,
    raza             VARCHAR(60)   NOT NULL DEFAULT '',
    sexo             VARCHAR(10)   NOT NULL,
    fecha_nacimiento DATE,
    peso             NUMERIC(5, 2),
    activa           BOOLEAN       NOT NULL DEFAULT TRUE,
    fecha_registro   DATE          NOT NULL DEFAULT CURRENT_DATE,
    CONSTRAINT ck_mascotas_especie CHECK (especie IN ('Perro', 'Gato', 'Ave', 'Conejo', 'Otro')),
    CONSTRAINT ck_mascotas_sexo CHECK (sexo IN ('Macho', 'Hembra')),
    CONSTRAINT ck_mascotas_peso CHECK (peso IS NULL OR peso > 0)
);

CREATE INDEX ix_mascotas_dueno ON mascotas (dueno_id);
CREATE INDEX ix_mascotas_registro ON mascotas (fecha_registro);
