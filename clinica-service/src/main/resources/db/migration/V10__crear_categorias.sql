CREATE TABLE categorias (
    id          SERIAL       PRIMARY KEY,
    nombre      VARCHAR(30)  NOT NULL,
    descripcion VARCHAR(255) NOT NULL DEFAULT '',
    activa      BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_categorias_nombre UNIQUE (nombre)
);

INSERT INTO categorias (nombre, descripcion) VALUES
    ('Consultas',       'Atención general, urgencias, controles y segunda opinión médica.'),
    ('Vacunación',      'Esquemas completos y refuerzos para perros y gatos.'),
    ('Cirugía',         'Cirugía menor y esterilizaciones con anestesia.'),
    ('Desparasitación', 'Tratamientos internos y externos según el peso.'),
    ('Exámenes',        'Hemogramas, perfiles bioquímicos, radiografías y ecografías.'),
    ('Otros',           'Limpieza dental, microchip y hospitalización.');

ALTER TABLE servicios ADD COLUMN categoria_id INTEGER;

UPDATE servicios s SET categoria_id = c.id FROM categorias c WHERE c.nombre = s.categoria;

ALTER TABLE servicios ALTER COLUMN categoria_id SET NOT NULL;
ALTER TABLE servicios
    ADD CONSTRAINT fk_servicios_categoria FOREIGN KEY (categoria_id) REFERENCES categorias (id) ON DELETE RESTRICT;
ALTER TABLE servicios DROP CONSTRAINT ck_servicios_categoria;
ALTER TABLE servicios DROP COLUMN categoria;

CREATE INDEX ix_servicios_categoria ON servicios (categoria_id);
