ALTER TABLE citas ADD COLUMN mascota_id BIGINT;

ALTER TABLE citas
    ADD CONSTRAINT fk_citas_mascota FOREIGN KEY (mascota_id) REFERENCES mascotas (id) ON DELETE RESTRICT;

CREATE INDEX ix_citas_mascota ON citas (mascota_id);
