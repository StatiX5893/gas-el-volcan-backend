-- Ejecutar UNA sola vez, con respaldo previo, ANTES de levantar esta versión
-- sobre una base de datos que ya tenga productos.
USE gas_el_volcan;

CREATE TABLE IF NOT EXISTS categorias (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL UNIQUE
);

INSERT IGNORE INTO categorias (nombre)
SELECT DISTINCT TRIM(categoria) FROM productos;

ALTER TABLE productos ADD COLUMN categoria_id BIGINT;

UPDATE productos p
JOIN categorias c ON c.nombre = TRIM(p.categoria)
SET p.categoria_id = c.id
WHERE p.id > 0;

ALTER TABLE productos
    MODIFY categoria_id BIGINT NOT NULL,
    ADD CONSTRAINT fk_producto_categoria FOREIGN KEY (categoria_id) REFERENCES categorias (id),
    DROP COLUMN categoria;
