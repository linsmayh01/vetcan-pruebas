-- =====================================================
-- Base de datos VetCan (Clínica veterinaria)
-- Importar en phpMyAdmin: pestaña Importar -> este archivo
-- Se puede volver a importar para dejar los datos como al inicio
-- =====================================================
DROP DATABASE IF EXISTS vetcan;
CREATE DATABASE vetcan CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE vetcan;

CREATE TABLE usuarios (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    usuario   VARCHAR(30)  NOT NULL UNIQUE,
    clave     VARCHAR(30)  NOT NULL,
    nombre    VARCHAR(80)  NOT NULL,
    rol       VARCHAR(20)  NOT NULL DEFAULT 'Veterinario',
    bloqueado TINYINT(1)   NOT NULL DEFAULT 0
);

CREATE TABLE pacientes (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    codigo      VARCHAR(20)  NOT NULL UNIQUE,
    titulo      VARCHAR(100) NOT NULL,
    descripcion TEXT,
    especie   VARCHAR(20)  NOT NULL DEFAULT 'Perro',
    atencion   VARCHAR(10)  NOT NULL,
    estado      VARCHAR(20)  NOT NULL DEFAULT 'En espera',
    historia     TINYINT(1)   NOT NULL DEFAULT 0,
    usuario_id  INT NOT NULL,
    creado      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
);

-- Casos de prueba de login que deben FALLAR (pruebas basadas en datos, sesión 15)
CREATE TABLE casos_login (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    usuario          VARCHAR(30) NOT NULL,
    clave            VARCHAR(30) NOT NULL,
    mensaje_esperado VARCHAR(60) NOT NULL
);

INSERT INTO usuarios (usuario, clave, nombre, rol, bloqueado) VALUES
    ('ana',   '1234',  'Ana Quispe',    'Administrador', 0),
    ('luis',  'abcd',  'Luis Mamani',   'Veterinario',       0),
    ('rosa',  'r2026', 'Rosa Apaza',    'Veterinario',       0),
    ('pedro', '0000',  'Pedro Condori', 'Veterinario',       1);

INSERT INTO pacientes (codigo, titulo, especie, atencion, estado, usuario_id) VALUES
    ('PC-001', 'Rocky - Vacuna antirrábica',       'Perro', 'Consulta', 'En espera',    2),
    ('PC-002', 'Pepe - Revisión de plumaje',         'Ave',    'Emergencia',  'En consulta', 2),
    ('PC-003', 'Bugs - Control dental',      'Conejo',  'Control',  'Atendido',    3),
    ('PC-004', 'Max - Vacuna múltiple',            'Perro', 'Emergencia',  'En espera',    1),
    ('PC-005', 'Michi - Castración',           'Gato', 'Control',  'En espera',    3),
    ('PC-006', 'Luna - Control de peso', 'Gato', 'Emergencia',  'En consulta', 1),
    ('PC-007', 'Nina - Corte de uñas',        'Conejo',  'Consulta', 'Atendido',    2),
    ('PC-008', 'Toby - Vacuna para cachorros', 'Perro', 'Consulta', 'En espera',    3);

INSERT INTO casos_login (usuario, clave, mensaje_esperado) VALUES
    ('ana',   '9999', 'Usuario o clave incorrectos'),
    ('maria', '1234', 'Usuario o clave incorrectos'),
    ('',      '',     'Ingrese usuario y clave'),
    ('ana',   '',     'Ingrese usuario y clave'),
    ('pedro', '0000', 'Usuario bloqueado');
