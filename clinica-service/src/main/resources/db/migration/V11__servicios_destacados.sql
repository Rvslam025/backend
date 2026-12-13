ALTER TABLE servicios ADD COLUMN destacado BOOLEAN NOT NULL DEFAULT FALSE;

INSERT INTO servicios (codigo, categoria_id, nombre, especie, duracion, precio, observaciones)
SELECT 'SV006', c.id, 'Control de peso', 'Perro / Gato', '20 min', 9000, 'Incluye pauta de alimentación'
FROM categorias c WHERE c.nombre = 'Consultas'
ON CONFLICT (codigo) DO NOTHING;

UPDATE servicios SET destacado = TRUE WHERE codigo IN ('SV001', 'VA001', 'DE005', 'SV006');
