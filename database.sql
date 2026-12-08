-- ============================================================
--  Script de base de datos - Sistema de Alquiler de Herramientas
--  TP Final - Programacion 2
--  Motor: MySQL / MariaDB
-- ============================================================
--  NOTA: Con spring.jpa.hibernate.ddl-auto=update la app crea
--  automaticamente estas tablas al arrancar. Este script sirve
--  para crear la base manualmente o para la entrega del TP.
-- ============================================================

CREATE DATABASE IF NOT EXISTS alquiler_herramientas
    CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE alquiler_herramientas;

-- -------- Tabla: categoria --------
CREATE TABLE IF NOT EXISTS categoria (
    id_categoria BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(100) NOT NULL UNIQUE,
    descripcion  VARCHAR(250)
);

-- -------- Tabla: cliente --------
CREATE TABLE IF NOT EXISTS cliente (
    id_cliente   BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(100) NOT NULL,
    apellido     VARCHAR(100) NOT NULL,
    razon_social VARCHAR(150),
    cuil_cuit    VARCHAR(20) UNIQUE,
    telefono     VARCHAR(50),
    email        VARCHAR(120),
    direccion    VARCHAR(200),
    tipo_cliente VARCHAR(50),
    activo       BIT NOT NULL DEFAULT 1
);

-- -------- Tabla: empleado --------
CREATE TABLE IF NOT EXISTS empleado (
    id_empleado BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL,
    apellido    VARCHAR(100) NOT NULL,
    username    VARCHAR(60) NOT NULL UNIQUE,
    password    VARCHAR(120) NOT NULL,
    rol         VARCHAR(20) NOT NULL,
    activo      BIT NOT NULL DEFAULT 1
);

-- -------- Tabla: herramienta --------
CREATE TABLE IF NOT EXISTS herramienta (
    id_herramienta      BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre              VARCHAR(120) NOT NULL,
    descripcion         VARCHAR(300),
    id_categoria        BIGINT,
    marca               VARCHAR(80),
    modelo              VARCHAR(80),
    precio_por_dia      DECIMAL(12,2) NOT NULL,
    cantidad_total      INT NOT NULL DEFAULT 0,
    cantidad_disponible INT NOT NULL DEFAULT 0,
    cantidad_prestada   INT NOT NULL DEFAULT 0,
    estado              VARCHAR(20) NOT NULL DEFAULT 'DISPONIBLE',
    activo              BIT NOT NULL DEFAULT 1,
    CONSTRAINT fk_herramienta_categoria FOREIGN KEY (id_categoria)
        REFERENCES categoria (id_categoria)
);

-- -------- Tabla: prestamo --------
CREATE TABLE IF NOT EXISTS prestamo (
    id_prestamo               BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_cliente                BIGINT NOT NULL,
    fecha_inicio              DATE NOT NULL,
    cantidad_dias             INT NOT NULL,
    fecha_devolucion_prevista DATE NOT NULL,
    fecha_devolucion_real     DATE,
    importe_total             DECIMAL(14,2) NOT NULL DEFAULT 0,
    estado                    VARCHAR(20) NOT NULL DEFAULT 'ACTIVO',
    CONSTRAINT fk_prestamo_cliente FOREIGN KEY (id_cliente)
        REFERENCES cliente (id_cliente)
);

-- -------- Tabla: detalle_prestamo --------
CREATE TABLE IF NOT EXISTS detalle_prestamo (
    id_detalle              BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_prestamo             BIGINT NOT NULL,
    id_herramienta          BIGINT NOT NULL,
    cantidad                INT NOT NULL,
    precio_por_dia_aplicado DECIMAL(12,2) NOT NULL,
    subtotal                DECIMAL(14,2) NOT NULL DEFAULT 0,
    CONSTRAINT fk_detalle_prestamo FOREIGN KEY (id_prestamo)
        REFERENCES prestamo (id_prestamo),
    CONSTRAINT fk_detalle_herramienta FOREIGN KEY (id_herramienta)
        REFERENCES herramienta (id_herramienta)
);

-- ============================================================
--  Datos de ejemplo (opcional - la app tambien los carga sola)
-- ============================================================
INSERT INTO categoria (nombre, descripcion) VALUES
    ('Electricas', 'Herramientas con motor electrico'),
    ('Manuales', 'Herramientas de uso manual'),
    ('Construccion', 'Equipos para obra');

INSERT INTO herramienta (nombre, descripcion, id_categoria, marca, modelo, precio_por_dia, cantidad_total, cantidad_disponible, cantidad_prestada, estado, activo) VALUES
    ('Taladro percutor', 'Taladro 750W con percusion', 1, 'Bosch', 'GSB 550', 1500.00, 5, 5, 0, 'DISPONIBLE', 1),
    ('Amoladora angular', 'Amoladora 115mm', 1, 'DeWalt', 'DWE4120', 1200.00, 4, 4, 0, 'DISPONIBLE', 1),
    ('Martillo', 'Martillo de carpintero', 2, 'Stanley', 'STHT51512', 300.00, 10, 10, 0, 'DISPONIBLE', 1),
    ('Juego de llaves', 'Set de llaves combinadas', 2, 'Bahco', '111M', 450.00, 6, 6, 0, 'DISPONIBLE', 1),
    ('Hormigonera', 'Mezcladora de 130L', 3, 'Lusqtoff', 'LHA130', 3500.00, 2, 2, 0, 'DISPONIBLE', 1),
    ('Andamio tubular', 'Modulo de andamio 2m', 3, 'Generico', 'AT-2', 800.00, 8, 8, 0, 'DISPONIBLE', 1);

INSERT INTO cliente (nombre, apellido, cuil_cuit, telefono, email, direccion, tipo_cliente, activo) VALUES
    ('Juan', 'Perez', '20-30111222-3', '11-5555-1111', 'juan.perez@mail.com', 'Av. Siempreviva 742', 'PARTICULAR', 1),
    ('Maria', 'Gomez', '27-28999888-4', '11-5555-2222', 'maria.gomez@mail.com', 'Calle Falsa 123', 'PARTICULAR', 1);

INSERT INTO empleado (nombre, apellido, username, password, rol, activo) VALUES
    ('Admin', 'Sistema', 'admin', 'admin123', 'ADMINISTRADOR', 1),
    ('Carlos', 'Lopez', 'clopez', '1234', 'EMPLEADO', 1);
