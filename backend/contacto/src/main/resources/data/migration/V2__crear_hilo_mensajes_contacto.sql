-- ============================================================
-- V2: Hilo de conversación bidireccional para los mensajes de contacto
-- ============================================================

CREATE TABLE contacto_mensaje_hilo (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    contacto_id BIGINT NOT NULL,
    emisor_rol VARCHAR(30) NOT NULL,
    emisor_nombre VARCHAR(100) NOT NULL,
    contenido VARCHAR(1000) NOT NULL,
    leido BOOLEAN NOT NULL DEFAULT FALSE,
    fecha_envio DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_contacto_mensaje_hilo_contacto
        FOREIGN KEY (contacto_id) REFERENCES contactos (id)
        ON DELETE CASCADE
);

CREATE INDEX idx_contacto_mensaje_hilo_contacto
    ON contacto_mensaje_hilo (contacto_id);

-- Migra el mensaje inicial de cada ticket existente al nuevo hilo.
INSERT INTO contacto_mensaje_hilo (
    contacto_id,
    emisor_rol,
    emisor_nombre,
    contenido,
    leido,
    fecha_envio
)
SELECT
    id,
    'USUARIO',
    LEFT(nombre, 100),
    LEFT(mensaje, 1000),
    leido,
    fecha_envio
FROM contactos;

-- Migra las respuestas del administrador ya existentes (por ejemplo, el
-- caso de Carlos Andrés Muñoz) para conservar el historial completo.
INSERT INTO contacto_mensaje_hilo (
    contacto_id,
    emisor_rol,
    emisor_nombre,
    contenido,
    leido,
    fecha_envio
)
SELECT
    id,
    'ADMINISTRADOR',
    'Administrador NutriVida',
    LEFT(respuesta, 1000),
    TRUE,
    COALESCE(fecha_respuesta, fecha_envio)
FROM contactos
WHERE respuesta IS NOT NULL
  AND TRIM(respuesta) <> '';
