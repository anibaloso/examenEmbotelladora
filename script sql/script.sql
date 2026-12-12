-- Esquema MySQL para el sistema de gestion de la embotelladora.
-- Para una instalacion nueva; no elimina ni migra tablas preexistentes.

CREATE DATABASE IF NOT EXISTS embotelladora
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_general_ci;

USE embotelladora;

CREATE TABLE cliente (
    rut       VARCHAR(15)  NOT NULL,
    nombre    VARCHAR(100) NOT NULL,
    direccion VARCHAR(150) NOT NULL,
    telefono  VARCHAR(20)  NOT NULL,
    PRIMARY KEY (rut)
) ENGINE = InnoDB;

CREATE TABLE producto (
    codigo                VARCHAR(15)   NOT NULL,
    tipo_bebida           ENUM('Carbonatada', 'Natural', 'Agua') NOT NULL,
    nombre                VARCHAR(100)  NOT NULL,
    precio_unitario       DECIMAL(10,2) NOT NULL,
    stock                 INT           NOT NULL DEFAULT 0,
    volumen_ml            INT           NOT NULL,
    nivel_gasificacion    DECIMAL(10,2) NULL,
    sabor                 VARCHAR(50)   NULL,
    porcentaje_fruta      DECIMAL(5,2)  NULL,
    contiene_conservantes BOOLEAN       NULL,
    tipo_agua             VARCHAR(30)   NULL,
    origen                VARCHAR(100)  NULL,
    PRIMARY KEY (codigo),
    CONSTRAINT chk_producto_precio CHECK (precio_unitario > 0),
    CONSTRAINT chk_producto_stock CHECK (stock >= 0),
    CONSTRAINT chk_producto_volumen CHECK (volumen_ml > 0)
) ENGINE = InnoDB;

CREATE TABLE despacho (
    num_despacho INT          NOT NULL AUTO_INCREMENT,
    fecha        DATE         NOT NULL,
    rut_cliente  VARCHAR(15)  NOT NULL,
    detalles     VARCHAR(200) NOT NULL DEFAULT '',
    estado       ENUM('INGRESADO','PENDIENTE', 'CONFIRMADO', 'CANCELADO')
                               NOT NULL DEFAULT 'INGRESADO',
    PRIMARY KEY (num_despacho),
    CONSTRAINT fk_despacho_cliente
        FOREIGN KEY (rut_cliente) REFERENCES cliente(rut)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE = InnoDB;

CREATE TABLE detalle_despacho (
    id_detalle_despacho INT         NOT NULL AUTO_INCREMENT,
    producto_codigo     VARCHAR(15) NOT NULL,
    cantidad            INT         NOT NULL,
    precio_unitario     DECIMAL(10,2) NOT NULL,
    fk_num_despacho     INT         NOT NULL,
    PRIMARY KEY (id_detalle_despacho),
    INDEX idx_detalle_despacho_numero (fk_num_despacho),
    INDEX idx_detalle_despacho_producto (producto_codigo),
    CONSTRAINT fk_detalle_despacho
        FOREIGN KEY (fk_num_despacho) REFERENCES despacho(num_despacho)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_detalle_producto
        FOREIGN KEY (producto_codigo) REFERENCES producto(codigo)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_detalle_cantidad CHECK (cantidad > 0),
    CONSTRAINT chk_detalle_precio CHECK (precio_unitario > 0)
) ENGINE = InnoDB;

-- Clientes de prueba
INSERT INTO cliente (rut, nombre, direccion, telefono) VALUES
('11.111.111-1', 'Ana Perez', 'Av. Central 123, Santiago', '+56 9 1111 1111'),
('22.222.222-2', 'Luis Gomez', 'Calle Norte 456, Valparaiso', '+56 9 2222 2222'),
('33.333.333-3', 'Maria Torres', 'Pasaje Sur 789, Concepcion', '+56 9 3333 3333'),
('44.444.444-4', 'Carlos Rojas', 'Av. Los Pinos 321, La Serena', '+56 9 4444 4444');

-- El stock de productos es el saldo disponible actual.
-- Los saldos de P002 y P003 ya consideran el despacho confirmado N. 3.
INSERT INTO producto (
    codigo, tipo_bebida, nombre, precio_unitario, stock, volumen_ml,
    nivel_gasificacion, sabor, porcentaje_fruta, contiene_conservantes,
    tipo_agua, origen
) VALUES
('B001', 'Carbonatada', 'Cola clasica', 1200.00, 500, 1500, 3.50, 'Cola', NULL, NULL, NULL, NULL),
('B002', 'Carbonatada', 'Naranja', 1100.00, 290, 1500, 3.00, 'Naranja', NULL, NULL, NULL, NULL),
('B003', 'Natural', 'Jugo de manzana', 1500.00, 195, 1000, NULL, NULL, 45.00, FALSE, NULL, NULL),
('B004', 'Agua', 'Agua mineral', 800.00, 100, 1500, NULL, NULL, NULL, NULL, 'Mineral', 'Cordillera');

-- Despachos de prueba: uno confirmable, uno con stock insuficiente,
-- uno confirmado para historial y uno cancelado.
INSERT INTO despacho (num_despacho, fecha, rut_cliente, detalles, estado) VALUES
(1, '2026-12-01', '11.111.111-1', 'Cola clasica x100, Agua mineral x20', 'PENDIENTE'),
(2, '2026-12-02', '22.222.222-2', 'Cola clasica x50, Agua mineral x101', 'PENDIENTE'),
(3, '2026-12-03', '33.333.333-3', 'Naranja x10, Jugo de manzana x5', 'CONFIRMADO'),
(4, '2026-12-04', '44.444.444-4', 'Jugo de manzana x5', 'CANCELADO');

INSERT INTO detalle_despacho (
    producto_codigo, cantidad, precio_unitario, fk_num_despacho
) VALUES
('B001', 100, 1200.00, 1),
('B004', 20, 800.00, 1),
('B001', 50, 1200.00, 2),
('B004', 101, 800.00, 2),
('B002', 10, 1100.00, 3),
('B003', 5, 1500.00, 3),
('B003', 5, 1500.00, 4);

-- Consulta rapida para revisar los datos cargados.
SELECT * FROM cliente;
SELECT * FROM producto;
SELECT * FROM despacho;
SELECT * FROM detalle_despacho;
