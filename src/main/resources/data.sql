INSERT INTO categorias (nombre_categoria, codigo_prefijo)
SELECT 'Laptop', 'LAP' WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE codigo_prefijo = 'LAP');

INSERT INTO categorias (nombre_categoria, codigo_prefijo)
SELECT 'Servidor', 'SERV' WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE codigo_prefijo = 'SERV');

INSERT INTO categorias (nombre_categoria, codigo_prefijo)
SELECT 'Monitor', 'MON' WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE codigo_prefijo = 'MON');

INSERT INTO categorias (nombre_categoria, codigo_prefijo)
SELECT 'Celular', 'CEL' WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE codigo_prefijo = 'CEL');