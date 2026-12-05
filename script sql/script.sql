-- =====================================================
-- Script base de datos: Embotelladora
-- Proyecto: ExamenEmbotelladora (JavaFX + Maven + MySQL)
-- =====================================================

-- Nota: si la BD ya existe, MySQL puede mostrar Note 1007 (inofensivo).
CREATE DATABASE IF NOT EXISTS embotelladora
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;

USE embotelladora;

-- =====================================================
-- Tabla: cliente
-- =====================================================
CREATE TABLE cliente (
    rut       VARCHAR(15)  NOT NULL,
    nombre    VARCHAR(100) NOT NULL,
    direccion VARCHAR(150) NOT NULL,
    telefono  VARCHAR(20)  NOT NULL,
    PRIMARY KEY (rut)
);

-- =====================================================
-- Tabla: producto
-- tipo_bebida esperado por el código: Carbonatada, Natural, Agua
-- =====================================================
CREATE TABLE producto (
    codigo                 VARCHAR(15)   NOT NULL,
    tipo_bebida            VARCHAR(30)   NOT NULL,
    nombre                 VARCHAR(100)  NOT NULL,
    precio_unitario        DECIMAL(10,2) NOT NULL,
    stock                  INT           NOT NULL DEFAULT 0,
    volumen_ml             INT           NOT NULL,
    nivel_gasificacion     DECIMAL(10,2) NULL,
    sabor                  VARCHAR(50)   NULL,
    porcentaje_fruta       DECIMAL(5,2)  NULL,
    contiene_conservantes  TINYINT       NULL,
    tipo_agua              VARCHAR(30)   NULL,
    origen                 VARCHAR(100)  NULL,
    PRIMARY KEY (codigo),
    CONSTRAINT chk_producto_precio CHECK (precio_unitario > 0),
    CONSTRAINT chk_producto_stock  CHECK (stock >= 0),
    CONSTRAINT chk_producto_vol    CHECK (volumen_ml > 0)
);

-- =====================================================
-- Tabla: despacho
-- "detalles" se deja con DEFAULT '' para compatibilidad
-- con el INSERT actual del código, que no incluye esa columna.
-- =====================================================
CREATE TABLE despacho (
    num_despacho INT AUTO_INCREMENT  NOT NULL,
    fecha        DATE         NOT NULL,
    rut_cliente  VARCHAR(15)  NOT NULL,
    detalles     VARCHAR(200) NOT NULL DEFAULT '',
    estado       VARCHAR(30)  NOT NULL DEFAULT 'PENDIENTE',
    PRIMARY KEY (num_despacho),
    CONSTRAINT fk_despacho_cliente
        FOREIGN KEY (rut_cliente) REFERENCES cliente(rut)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

-- =====================================================
-- Tabla: detalle_despacho
-- =====================================================
CREATE TABLE detalle_despacho (
    id_detalle_despacho INT AUTO_INCREMENT  NOT NULL,
    producto_codigo     VARCHAR(15)   NOT NULL,
    cantidad            DECIMAL(10,2) NOT NULL,
    precio_unitario     DECIMAL(10,2) NOT NULL,
    fk_num_despacho     INT   NOT NULL,
    PRIMARY KEY (id_detalle_despacho),
    CONSTRAINT fk_detalle_despacho
        FOREIGN KEY (fk_num_despacho) REFERENCES despacho(num_despacho)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_detalle_producto
        FOREIGN KEY (producto_codigo) REFERENCES producto(codigo)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_detalle_cantidad CHECK (cantidad > 0),
    CONSTRAINT chk_detalle_precio   CHECK (precio_unitario >= 0)
);

-- =====================================================
-- Datos de prueba: 4 clientes
-- =====================================================
INSERT INTO cliente (rut, nombre, direccion, telefono) VALUES
('11.111.111-1', 'Ana Pérez',      'Av. Central 123, Santiago',      '+56 9 1111 1111'),
('22.222.222-2', 'Luis Gómez',     'Calle Norte 456, Valparaíso',    '+56 9 2222 2222'),
('33.333.333-3', 'María Torres',   'Pasaje Sur 789, Concepción',     '+56 9 3333 3333'),
('44.444.444-4', 'Carlos Rojas',   'Av. Los Pinos 321, La Serena',   '+56 9 4444 4444');

-- =====================================================
-- Datos de prueba: 4 productos
-- =====================================================
INSERT INTO producto (
    codigo, tipo_bebida, nombre, precio_unitario, stock, volumen_ml,
    nivel_gasificacion, sabor, porcentaje_fruta, contiene_conservantes,
    tipo_agua, origen
) VALUES
('P001', 'Agua',         'Agua Mineral Andina', 1200.00, 100, 1500, NULL, NULL, NULL, NULL, 'Mineral',    'Cordillera'),
('P002', 'Carbonatada',  'Cola Fresca',         1500.00,  80, 1500, 3.50, 'Cola', NULL, NULL, NULL,         NULL),
('P003', 'Natural',      'Jugo Naranja Viva',   1800.00,  60, 1000, NULL, NULL, 45.00, 0,   NULL,         NULL),
('P004', 'Carbonatada',  'Limonada Gas',        1600.00,  50, 1500, 2.80, 'Limón', NULL, NULL, NULL,        NULL);

-- =====================================================
-- Datos de prueba: 4 despachos
-- =====================================================
INSERT INTO despacho (num_despacho, fecha, rut_cliente, detalles, estado) VALUES
('1', '2026-11-20', '11.111.111-1', '', 'PENDIENTE'),
('2', '2026-11-21', '22.222.222-2', '', 'CONFIRMADO'),
('3', '2026-11-22', '33.333.333-3', '', 'PENDIENTE'),
('4', '2026-11-23', '44.444.444-4', '', 'PENDIENTE');

-- =====================================================
-- Datos de prueba: 4 detalles de despacho
-- =====================================================
INSERT INTO detalle_despacho (producto_codigo, cantidad, precio_unitario, fk_num_despacho) VALUES
('P001', 10, 1200.00, 1),
('P002',  5, 1500.00, 2),
('P003',  8, 1800.00, 3),
('P004', 12, 1600.00, 4);

-- =====================================================
-- Verificación rápida
-- =====================================================
SELECT * FROM cliente;
SELECT * FROM producto;
SELECT * FROM despacho;
SELECT * FROM detalle_despacho;