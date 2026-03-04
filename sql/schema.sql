-- ============================================================
--  SubliStore - Base de Datos para Tienda de Sublimación
--  SQL Server 2019+
-- ============================================================

USE master;
GO

-- Crear base de datos si no existe
IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = 'SubliStore')
BEGIN
    CREATE DATABASE SubliStore
    COLLATE Latin1_General_CI_AS;
END
GO

USE SubliStore;
GO

-- ============================================================
-- TABLA: Categorias
-- ============================================================
IF OBJECT_ID('Categorias', 'U') IS NULL
CREATE TABLE Categorias (
    id_categoria    INT IDENTITY(1,1) PRIMARY KEY,
    nombre          VARCHAR(100) NOT NULL,
    descripcion     VARCHAR(255),
    activo          BIT DEFAULT 1,
    fecha_creacion  DATETIME DEFAULT GETDATE()
);
GO

-- ============================================================
-- TABLA: Productos
-- ============================================================
IF OBJECT_ID('Productos', 'U') IS NULL
CREATE TABLE Productos (
    id_producto     INT IDENTITY(1,1) PRIMARY KEY,
    id_categoria    INT FOREIGN KEY REFERENCES Categorias(id_categoria),
    nombre          VARCHAR(150) NOT NULL,
    descripcion     VARCHAR(500),
    precio_base     DECIMAL(10, 2) NOT NULL,
    costo           DECIMAL(10, 2),
    stock           INT DEFAULT 0,
    imagen_path     VARCHAR(255),
    activo          BIT DEFAULT 1,
    fecha_creacion  DATETIME DEFAULT GETDATE()
);
GO

-- ============================================================
-- TABLA: Clientes
-- ============================================================
IF OBJECT_ID('Clientes', 'U') IS NULL
CREATE TABLE Clientes (
    id_cliente      INT IDENTITY(1,1) PRIMARY KEY,
    nombre          VARCHAR(100) NOT NULL,
    apellido        VARCHAR(100) NOT NULL,
    telefono        VARCHAR(20),
    email           VARCHAR(150),
    direccion       VARCHAR(300),
    activo          BIT DEFAULT 1,
    fecha_registro  DATETIME DEFAULT GETDATE()
);
GO

-- ============================================================
-- TABLA: Pedidos
-- ============================================================
IF OBJECT_ID('Pedidos', 'U') IS NULL
CREATE TABLE Pedidos (
    id_pedido       INT IDENTITY(1,1) PRIMARY KEY,
    id_cliente      INT FOREIGN KEY REFERENCES Clientes(id_cliente),
    fecha_pedido    DATETIME DEFAULT GETDATE(),
    fecha_entrega   DATETIME,
    estado          VARCHAR(30) DEFAULT 'PENDIENTE'
                    CHECK (estado IN ('PENDIENTE','EN_PROCESO','LISTO','ENTREGADO','CANCELADO')),
    observaciones   VARCHAR(500),
    total           DECIMAL(10, 2) DEFAULT 0,
    adelanto        DECIMAL(10, 2) DEFAULT 0,
    saldo           AS (total - adelanto) PERSISTED
);
GO

-- ============================================================
-- TABLA: DetallePedido
-- ============================================================
IF OBJECT_ID('DetallePedido', 'U') IS NULL
CREATE TABLE DetallePedido (
    id_detalle      INT IDENTITY(1,1) PRIMARY KEY,
    id_pedido       INT FOREIGN KEY REFERENCES Pedidos(id_pedido),
    id_producto     INT FOREIGN KEY REFERENCES Productos(id_producto),
    cantidad        INT NOT NULL,
    precio_unitario DECIMAL(10, 2) NOT NULL,
    personalizacion VARCHAR(500),
    subtotal        AS (cantidad * precio_unitario) PERSISTED
);
GO

-- ============================================================
-- DATOS INICIALES - Categorias
-- ============================================================
INSERT INTO Categorias (nombre, descripcion) VALUES
('Tazas', 'Tazas de cerámica sublimables personalizadas'),
('Llaveros', 'Llaveros de aluminio o MDF para sublimación'),
('Camisetas', 'Camisetas de poliéster para sublimación'),
('Platos', 'Platos decorativos sublimables'),
('Cuadros', 'Cuadros y lienzos sublimables'),
('Almohadas', 'Cojines y almohadas personalizadas'),
('Tazas Mágicas', 'Tazas que cambian de color con el calor'),
('Puzzles', 'Rompecabezas personalizados'),
('Libretas', 'Libretas y cuadernos con tapa sublimable'),
('Otros', 'Otros productos sublimables');
GO

-- ============================================================
-- DATOS INICIALES - Productos
-- ============================================================
INSERT INTO Productos (id_categoria, nombre, descripcion, precio_base, costo, stock) VALUES
(1, 'Taza Blanca 11oz', 'Taza cerámica blanca clásica 11 onzas', 45.00, 15.00, 50),
(1, 'Taza Blanca 15oz', 'Taza cerámica blanca grande 15 onzas', 55.00, 20.00, 30),
(2, 'Llavero Rectangular', 'Llavero aluminio rectangular 3x7cm', 20.00, 5.00, 100),
(2, 'Llavero Corazón', 'Llavero aluminio forma corazón', 20.00, 5.00, 80),
(2, 'Llavero Circular', 'Llavero aluminio circular 5cm', 20.00, 5.00, 100),
(3, 'Camiseta Adulto', 'Camiseta poliéster adulto personalizada', 90.00, 35.00, 20),
(3, 'Camiseta Infantil', 'Camiseta poliéster niño/niña', 70.00, 25.00, 20),
(4, 'Plato Decorativo 20cm', 'Plato cerámica decorativo 20cm diámetro', 65.00, 22.00, 15),
(5, 'Cuadro 20x30cm', 'Cuadro sublimable 20x30cm', 80.00, 28.00, 10),
(7, 'Taza Mágica 11oz', 'Taza que cambia imagen con el calor', 65.00, 25.00, 25),
(6, 'Almohada 40x40cm', 'Cojín personalizado 40x40cm', 75.00, 30.00, 15),
(8, 'Puzzle 20x28cm', 'Rompecabezas personalizado 120 piezas', 85.00, 32.00, 10);
GO

-- ============================================================
-- DATOS INICIALES - Clientes de ejemplo
-- ============================================================
INSERT INTO Clientes (nombre, apellido, telefono, email, direccion) VALUES
('María', 'García', '555-1234', 'maria@email.com', 'Calle Principal 123'),
('Carlos', 'López', '555-5678', 'carlos@email.com', 'Av. Central 456'),
('Ana', 'Martínez', '555-9012', 'ana@email.com', 'Boulevard Norte 789');
GO

-- ============================================================
-- VISTA: Vista de pedidos con totales y cliente
-- ============================================================
IF OBJECT_ID('vw_Pedidos', 'V') IS NOT NULL DROP VIEW vw_Pedidos;
GO
CREATE VIEW vw_Pedidos AS
SELECT
    p.id_pedido,
    p.fecha_pedido,
    p.fecha_entrega,
    p.estado,
    p.total,
    p.adelanto,
    p.saldo,
    p.observaciones,
    c.id_cliente,
    c.nombre + ' ' + c.apellido AS cliente_nombre,
    c.telefono,
    (SELECT COUNT(*) FROM DetallePedido d WHERE d.id_pedido = p.id_pedido) AS num_items
FROM Pedidos p
INNER JOIN Clientes c ON p.id_cliente = c.id_cliente;
GO

PRINT 'Base de datos SubliStore creada exitosamente.';
GO
