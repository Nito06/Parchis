-- Script SQL de referencia para la base de datos UsuariosData (SQLite)
-- El sistema inicializa automáticamente UsuariosData.db con este esquema al iniciar.

CREATE TABLE IF NOT EXISTS usuarios (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT NOT NULL UNIQUE COLLATE NOCASE,
    contrasena TEXT NOT NULL,
    numero_login INTEGER NOT NULL DEFAULT 0,
    numero_partidas INTEGER NOT NULL DEFAULT 0,
    numero_victorias INTEGER NOT NULL DEFAULT 0,
    puntos_acumulados INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS partidas_registradas (
    partida_id TEXT NOT NULL,
    nombre_usuario TEXT NOT NULL COLLATE NOCASE,
    PRIMARY KEY (partida_id, nombre_usuario)
);

-- Usuario inicial predeterminado: admin / admin
INSERT OR IGNORE INTO usuarios
(nombre, contrasena, numero_login, numero_partidas, numero_victorias, puntos_acumulados)
VALUES ('admin', 'admin', 0, 0, 0, 0);
