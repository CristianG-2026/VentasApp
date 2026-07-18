
PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS vendedores (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    nombres        TEXT NOT NULL,
    email          TEXT NOT NULL,
    password       TEXT NOT NULL,
    nombre_tienda  TEXT NOT NULL DEFAULT 'Mi tienda'
);

CREATE TABLE IF NOT EXISTS productos (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    vendedor_id   INTEGER NOT NULL,
    nombre        TEXT NOT NULL,
    descripcion   TEXT NOT NULL DEFAULT '',
    precio        REAL NOT NULL,
    stock         INTEGER NOT NULL,
    FOREIGN KEY (vendedor_id) REFERENCES vendedores(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS ordenes (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    vendedor_id   INTEGER NOT NULL,
    cliente       TEXT NOT NULL,
    total         REAL NOT NULL,
    estado        TEXT NOT NULL DEFAULT 'Pendiente',
    fecha         TEXT NOT NULL,
    FOREIGN KEY (vendedor_id) REFERENCES vendedores(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS resenias (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    vendedor_id    INTEGER NOT NULL,
    autor          TEXT NOT NULL,
    comentario     TEXT NOT NULL,
    calificacion   INTEGER NOT NULL,
    FOREIGN KEY (vendedor_id) REFERENCES vendedores(id) ON DELETE CASCADE
);

