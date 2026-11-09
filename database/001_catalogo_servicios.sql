-- Aplicar una vez sobre el esquema anterior de LocalPixel, con la API parada.
USE localpixel;

INSERT INTO servicio (nombre)
VALUES ('Sitio corporativo'), ('Tienda online'), ('Portfolio') AS nuevo
ON DUPLICATE KEY UPDATE nombre = nuevo.nombre;

-- Conservar el tipo anterior de cada pedido como un servicio asociado.
INSERT INTO servicio (nombre)
SELECT DISTINCT p.tipo_pagina FROM pedido p
WHERE NOT EXISTS (SELECT 1 FROM servicio s WHERE s.nombre = p.tipo_pagina);

INSERT INTO pedido_servicio (pedido_id, servicio_id)
SELECT p.id, s.id FROM pedido p JOIN servicio s ON s.nombre = p.tipo_pagina
WHERE NOT EXISTS (
    SELECT 1 FROM pedido_servicio ps WHERE ps.pedido_id = p.id AND ps.servicio_id = s.id
);

ALTER TABLE pedido DROP COLUMN tipo_pagina;
