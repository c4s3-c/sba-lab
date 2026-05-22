-- Ejecutado una sola vez al inicializar el contenedor.
-- Flyway gestiona el schema y las migraciones.
-- Aquí solo habilitamos extensiones necesarias.

CREATE EXTENSION IF NOT EXISTS "pgcrypto";
