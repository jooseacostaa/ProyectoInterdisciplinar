-- LocalPixel: esquema inicial propuesto para MySQL/MariaDB (InnoDB).
-- Ejecutar en una base nueva y vacía. No es una migración.
-- Ejecutado y verificado en MySQL 8.4.3 de Laragon el 2026-11-03.

CREATE DATABASE IF NOT EXISTS localpixel
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE localpixel;

CREATE TABLE cliente (
    id INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(80) NOT NULL,
    correo VARCHAR(254) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_cliente_correo UNIQUE (correo)
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE TABLE pedido (
    id INT NOT NULL AUTO_INCREMENT,
    cliente_id INT NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    dominio_deseado VARCHAR(253) NOT NULL,
    descripcion VARCHAR(1000) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (cliente_id)
        REFERENCES cliente (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE TABLE servicio (
    id INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_servicio_nombre UNIQUE (nombre)
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

INSERT INTO servicio (nombre) VALUES ('Sitio corporativo'), ('Tienda online'), ('Portfolio');

CREATE TABLE pedido_servicio (
    pedido_id INT NOT NULL,
    servicio_id INT NOT NULL,
    PRIMARY KEY (pedido_id, servicio_id),
    CONSTRAINT fk_pedido_servicio_pedido FOREIGN KEY (pedido_id)
        REFERENCES pedido (id)
        ON DELETE CASCADE ON UPDATE RESTRICT,
    CONSTRAINT fk_pedido_servicio_servicio FOREIGN KEY (servicio_id)
        REFERENCES servicio (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
