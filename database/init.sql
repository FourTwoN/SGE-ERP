-- ERP 42N x Stratio - Database Schema and Seed Data

-- Drop tables if exist (for clean initialization)
DROP TABLE IF EXISTS movimientos_caja CASCADE;
DROP TABLE IF EXISTS movimientos_stock CASCADE;
DROP TABLE IF EXISTS factura_compra_detalles CASCADE;
DROP TABLE IF EXISTS facturas_compra CASCADE;
DROP TABLE IF EXISTS factura_detalles CASCADE;
DROP TABLE IF EXISTS facturas CASCADE;
DROP TABLE IF EXISTS productos CASCADE;
DROP TABLE IF EXISTS proveedores CASCADE;
DROP TABLE IF EXISTS clientes CASCADE;
DROP TABLE IF EXISTS usuarios CASCADE;

-- Users table
CREATE TABLE usuarios (
    id SERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nombre VARCHAR(255) NOT NULL,
    rol VARCHAR(50) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

-- Clients table
CREATE TABLE clientes (
    id SERIAL PRIMARY KEY,
    razon_social VARCHAR(255) NOT NULL,
    cuit VARCHAR(15) NOT NULL UNIQUE,
    direccion VARCHAR(255),
    telefono VARCHAR(50),
    email VARCHAR(255),
    condicion_iva VARCHAR(50) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Suppliers table
CREATE TABLE proveedores (
    id SERIAL PRIMARY KEY,
    razon_social VARCHAR(255) NOT NULL,
    cuit VARCHAR(15) NOT NULL UNIQUE,
    direccion VARCHAR(255),
    telefono VARCHAR(50),
    email VARCHAR(255),
    condicion_iva VARCHAR(50) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Products table
CREATE TABLE productos (
    id SERIAL PRIMARY KEY,
    codigo VARCHAR(50) NOT NULL UNIQUE,
    nombre VARCHAR(255) NOT NULL,
    descripcion TEXT,
    precio_venta DECIMAL(15,2) NOT NULL,
    precio_costo DECIMAL(15,2) NOT NULL,
    stock_actual DECIMAL(15,2) NOT NULL DEFAULT 0,
    stock_minimo DECIMAL(15,2) NOT NULL DEFAULT 0,
    unidad_medida VARCHAR(20) NOT NULL,
    es_servicio BOOLEAN NOT NULL DEFAULT FALSE,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Sales invoices table
CREATE TABLE facturas (
    id SERIAL PRIMARY KEY,
    tipo VARCHAR(1) NOT NULL,
    punto_venta VARCHAR(4) NOT NULL,
    numero VARCHAR(8) NOT NULL,
    fecha DATE NOT NULL,
    fecha_vencimiento DATE,
    cliente_id INTEGER NOT NULL REFERENCES clientes(id),
    subtotal DECIMAL(15,2) NOT NULL DEFAULT 0,
    descuento DECIMAL(15,2) NOT NULL DEFAULT 0,
    subtotal_neto DECIMAL(15,2) NOT NULL DEFAULT 0,
    iva21 DECIMAL(15,2) NOT NULL DEFAULT 0,
    iva105 DECIMAL(15,2) NOT NULL DEFAULT 0,
    total DECIMAL(15,2) NOT NULL DEFAULT 0,
    estado VARCHAR(20) NOT NULL,
    observaciones TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Sales invoice details table
CREATE TABLE factura_detalles (
    id SERIAL PRIMARY KEY,
    factura_id INTEGER NOT NULL REFERENCES facturas(id) ON DELETE CASCADE,
    producto_id INTEGER NOT NULL REFERENCES productos(id),
    descripcion VARCHAR(255) NOT NULL,
    cantidad DECIMAL(15,2) NOT NULL,
    precio_unitario DECIMAL(15,2) NOT NULL,
    descuento DECIMAL(15,2) NOT NULL DEFAULT 0,
    subtotal DECIMAL(15,2) NOT NULL,
    alicuota_iva DECIMAL(5,2) NOT NULL DEFAULT 21.00
);

-- Purchase invoices table
CREATE TABLE facturas_compra (
    id SERIAL PRIMARY KEY,
    tipo_comprobante VARCHAR(50) NOT NULL,
    numero VARCHAR(50) NOT NULL,
    fecha DATE NOT NULL,
    fecha_vencimiento DATE,
    proveedor_id INTEGER NOT NULL REFERENCES proveedores(id),
    subtotal DECIMAL(15,2) NOT NULL DEFAULT 0,
    iva DECIMAL(15,2) NOT NULL DEFAULT 0,
    total DECIMAL(15,2) NOT NULL DEFAULT 0,
    estado VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Purchase invoice details table
CREATE TABLE factura_compra_detalles (
    id SERIAL PRIMARY KEY,
    factura_compra_id INTEGER NOT NULL REFERENCES facturas_compra(id) ON DELETE CASCADE,
    producto_id INTEGER REFERENCES productos(id),
    descripcion VARCHAR(255) NOT NULL,
    cantidad DECIMAL(15,2) NOT NULL,
    precio_unitario DECIMAL(15,2) NOT NULL,
    subtotal DECIMAL(15,2) NOT NULL,
    alicuota_iva DECIMAL(5,2) NOT NULL DEFAULT 21.00
);

-- Stock movements table
CREATE TABLE movimientos_stock (
    id SERIAL PRIMARY KEY,
    producto_id INTEGER NOT NULL REFERENCES productos(id),
    tipo VARCHAR(20) NOT NULL,
    cantidad DECIMAL(15,2) NOT NULL,
    stock_anterior DECIMAL(15,2) NOT NULL,
    stock_posterior DECIMAL(15,2) NOT NULL,
    documento_referencia VARCHAR(50),
    motivo TEXT,
    fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Cash movements table
CREATE TABLE movimientos_caja (
    id SERIAL PRIMARY KEY,
    fecha DATE NOT NULL,
    tipo VARCHAR(10) NOT NULL,
    medio_pago VARCHAR(20) NOT NULL,
    monto DECIMAL(15,2) NOT NULL,
    cuenta VARCHAR(50) NOT NULL,
    descripcion TEXT,
    documento_referencia VARCHAR(50),
    factura_venta_id INTEGER REFERENCES facturas(id),
    factura_compra_id INTEGER REFERENCES facturas_compra(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes
CREATE INDEX idx_clientes_cuit ON clientes(cuit);
CREATE INDEX idx_proveedores_cuit ON proveedores(cuit);
CREATE INDEX idx_productos_codigo ON productos(codigo);
CREATE INDEX idx_facturas_fecha ON facturas(fecha);
CREATE INDEX idx_facturas_cliente ON facturas(cliente_id);
CREATE INDEX idx_facturas_estado ON facturas(estado);
CREATE INDEX idx_facturas_compra_fecha ON facturas_compra(fecha);
CREATE INDEX idx_movimientos_caja_fecha ON movimientos_caja(fecha);

-- ============================================
-- SEED DATA
-- ============================================

-- Admin user (password: admin123)
INSERT INTO usuarios (email, password, nombre, rol, activo) VALUES
('admin@erp.com', '$2a$10$N.Qh8xq7RkN6xzV5vY3Z.OxuKgZX0rLwvKjJ5N8E.0xLqK3P7LJ2S', 'Administrador', 'ADMIN', true);

-- Clients
INSERT INTO clientes (razon_social, cuit, direccion, telefono, email, condicion_iva, activo) VALUES
('Distribuidora Norte S.A.', '30-71234567-8', 'Av. Corrientes 1234, CABA', '011-4321-5678', 'contacto@distnorte.com', 'RESPONSABLE_INSCRIPTO', true),
('Comercial Sur S.R.L.', '30-71234568-9', 'Av. Rivadavia 5678, CABA', '011-4567-8901', 'ventas@comsur.com', 'RESPONSABLE_INSCRIPTO', true),
('Martinez Juan Carlos', '20-12345678-9', 'Calle 50 N° 123, La Plata', '0221-456-7890', 'jmartinez@gmail.com', 'MONOTRIBUTO', true),
('Tecnologia Digital S.A.', '30-71234569-0', 'Av. Santa Fe 2345, CABA', '011-5678-9012', 'info@tecdigital.com', 'RESPONSABLE_INSCRIPTO', true),
('Supermercados Familia', '30-71234570-1', 'Av. San Martin 789, Rosario', '0341-678-9012', 'compras@superfamilia.com', 'RESPONSABLE_INSCRIPTO', true),
('Ferreteria El Constructor', '20-23456789-0', 'Calle Belgrano 456, Cordoba', '0351-789-0123', 'elconstructor@gmail.com', 'MONOTRIBUTO', true),
('Electronica Total S.A.', '30-71234571-2', 'Av. Colon 1234, Mar del Plata', '0223-890-1234', 'ventas@etotal.com', 'RESPONSABLE_INSCRIPTO', true),
('Gonzalez Maria Eugenia', '27-34567890-1', 'San Lorenzo 567, Mendoza', '0261-901-2345', 'megonzalez@yahoo.com', 'CONSUMIDOR_FINAL', true),
('Importaciones del Este S.A.', '30-71234572-3', 'Puerto Madero 890, CABA', '011-6789-0123', 'import@ideste.com', 'RESPONSABLE_INSCRIPTO', true),
('Mayorista Central S.R.L.', '30-71234573-4', 'Av. 9 de Julio 456, CABA', '011-7890-1234', 'central@maycentral.com', 'RESPONSABLE_INSCRIPTO', true);

-- Suppliers
INSERT INTO proveedores (razon_social, cuit, direccion, telefono, email, condicion_iva, activo) VALUES
('Proveedora Nacional S.A.', '30-81234567-8', 'Parque Industrial KM 5, Buenos Aires', '011-1234-5678', 'ventas@provnac.com', 'RESPONSABLE_INSCRIPTO', true),
('Importaciones ABC S.R.L.', '30-81234568-9', 'Zona Franca, La Plata', '0221-234-5678', 'compras@impabc.com', 'RESPONSABLE_INSCRIPTO', true),
('Distribuidora Mayorista', '30-81234569-0', 'Av. Industrial 1000, Rosario', '0341-345-6789', 'pedidos@dismay.com', 'RESPONSABLE_INSCRIPTO', true),
('Tecnoinsumos S.A.', '30-81234570-1', 'Av. Tecnologica 500, Cordoba', '0351-456-7890', 'ventas@tecnoinsumos.com', 'RESPONSABLE_INSCRIPTO', true),
('Materiales del Centro', '20-45678901-2', 'Calle Principal 200, San Luis', '0266-567-8901', 'matcentro@gmail.com', 'MONOTRIBUTO', true);

-- Products
INSERT INTO productos (codigo, nombre, descripcion, precio_venta, precio_costo, stock_actual, stock_minimo, unidad_medida, es_servicio, activo) VALUES
('PROD001', 'Monitor LED 24"', 'Monitor LED Full HD 24 pulgadas', 150000.00, 100000.00, 25, 5, 'UNIDAD', false, true),
('PROD002', 'Teclado USB', 'Teclado USB español Latinoamerica', 15000.00, 8000.00, 50, 10, 'UNIDAD', false, true),
('PROD003', 'Mouse Optico', 'Mouse optico USB 1000 DPI', 8000.00, 4000.00, 80, 15, 'UNIDAD', false, true),
('PROD004', 'Cable HDMI 2m', 'Cable HDMI 2.0 de 2 metros', 5000.00, 2500.00, 100, 20, 'UNIDAD', false, true),
('PROD005', 'Notebook 15.6"', 'Notebook Core i5, 8GB RAM, 256GB SSD', 800000.00, 600000.00, 10, 3, 'UNIDAD', false, true),
('PROD006', 'Impresora Laser', 'Impresora laser monocromatica', 250000.00, 180000.00, 8, 2, 'UNIDAD', false, true),
('PROD007', 'Papel A4 Resma', 'Resma papel A4 500 hojas 75g', 5000.00, 3500.00, 200, 50, 'UNIDAD', false, true),
('PROD008', 'Cartucho Tinta Negro', 'Cartucho de tinta negra original', 12000.00, 8000.00, 30, 10, 'UNIDAD', false, true),
('PROD009', 'Pendrive 32GB', 'Pendrive USB 3.0 32GB', 8000.00, 5000.00, 60, 15, 'UNIDAD', false, true),
('PROD010', 'Auriculares Bluetooth', 'Auriculares inalambricos Bluetooth 5.0', 35000.00, 20000.00, 40, 10, 'UNIDAD', false, true),
('PROD011', 'Webcam HD', 'Webcam 1080p con microfono', 45000.00, 28000.00, 20, 5, 'UNIDAD', false, true),
('PROD012', 'Disco SSD 256GB', 'Disco solido SATA 256GB', 55000.00, 38000.00, 15, 5, 'UNIDAD', false, true),
('PROD013', 'Memoria RAM 8GB', 'Memoria RAM DDR4 8GB 3200MHz', 45000.00, 32000.00, 25, 5, 'UNIDAD', false, true),
('PROD014', 'Fuente 500W', 'Fuente de poder ATX 500W certificada', 35000.00, 22000.00, 18, 5, 'UNIDAD', false, true),
('PROD015', 'Gabinete ATX', 'Gabinete ATX con ventilacion', 40000.00, 25000.00, 12, 3, 'UNIDAD', false, true),
('SERV001', 'Instalacion de Software', 'Servicio de instalacion y configuracion de software', 25000.00, 0.00, 0, 0, 'SERVICIO', true, true),
('SERV002', 'Soporte Tecnico Hora', 'Hora de soporte tecnico on-site', 15000.00, 0.00, 0, 0, 'HORA', true, true),
('SERV003', 'Mantenimiento Preventivo', 'Servicio de mantenimiento preventivo PC', 35000.00, 0.00, 0, 0, 'SERVICIO', true, true),
('PROD016', 'Router WiFi', 'Router WiFi doble banda AC1200', 55000.00, 35000.00, 22, 5, 'UNIDAD', false, true),
('PROD017', 'Switch 8 puertos', 'Switch Gigabit 8 puertos', 28000.00, 18000.00, 15, 5, 'UNIDAD', false, true);

-- Sales invoices
INSERT INTO facturas (tipo, punto_venta, numero, fecha, fecha_vencimiento, cliente_id, subtotal, descuento, subtotal_neto, iva21, iva105, total, estado, observaciones) VALUES
('A', '0001', '00000001', '2025-01-05', '2025-02-05', 1, 165000.00, 0, 165000.00, 34650.00, 0, 199650.00, 'COBRADA', 'Primera venta del mes'),
('A', '0001', '00000002', '2025-01-08', '2025-02-08', 2, 850000.00, 50000.00, 800000.00, 168000.00, 0, 968000.00, 'COBRADA', 'Venta equipos completos'),
('B', '0001', '00000003', '2025-01-10', '2025-02-10', 3, 23000.00, 0, 23000.00, 0, 0, 23000.00, 'COBRADA', NULL),
('A', '0001', '00000004', '2025-01-12', '2025-02-12', 4, 295000.00, 0, 295000.00, 61950.00, 0, 356950.00, 'EMITIDA', NULL),
('A', '0001', '00000005', '2025-01-15', '2025-02-15', 5, 520000.00, 20000.00, 500000.00, 105000.00, 0, 605000.00, 'EMITIDA', 'Cliente preferencial'),
('B', '0001', '00000006', '2025-01-18', NULL, 6, 48000.00, 0, 48000.00, 0, 0, 48000.00, 'COBRADA', NULL),
('A', '0001', '00000007', '2025-01-20', '2025-02-20', 7, 180000.00, 0, 180000.00, 37800.00, 0, 217800.00, 'EMITIDA', NULL),
('C', '0001', '00000008', '2025-01-22', NULL, 8, 35000.00, 0, 35000.00, 0, 0, 35000.00, 'COBRADA', 'Consumidor final'),
('A', '0001', '00000009', '2025-01-25', '2025-02-25', 9, 1200000.00, 100000.00, 1100000.00, 231000.00, 0, 1331000.00, 'EMITIDA', 'Venta mayorista'),
('A', '0001', '00000010', '2025-01-28', '2025-02-28', 10, 450000.00, 0, 450000.00, 94500.00, 0, 544500.00, 'BORRADOR', 'Pendiente revision'),
('A', '0001', '00000011', '2025-02-01', '2025-03-01', 1, 280000.00, 0, 280000.00, 58800.00, 0, 338800.00, 'EMITIDA', NULL),
('A', '0001', '00000012', '2025-02-05', '2025-03-05', 2, 95000.00, 0, 95000.00, 19950.00, 0, 114950.00, 'COBRADA', NULL),
('B', '0001', '00000013', '2025-02-08', NULL, 3, 15000.00, 0, 15000.00, 0, 0, 15000.00, 'COBRADA', NULL),
('A', '0001', '00000014', '2025-02-10', '2025-03-10', 4, 620000.00, 30000.00, 590000.00, 123900.00, 0, 713900.00, 'EMITIDA', NULL),
('A', '0001', '00000015', '2025-02-12', '2025-03-12', 5, 175000.00, 0, 175000.00, 36750.00, 0, 211750.00, 'EMITIDA', NULL);

-- Sales invoice details
INSERT INTO factura_detalles (factura_id, producto_id, descripcion, cantidad, precio_unitario, descuento, subtotal, alicuota_iva) VALUES
(1, 1, 'Monitor LED 24"', 1, 150000.00, 0, 150000.00, 21.00),
(1, 3, 'Mouse Optico', 1, 8000.00, 0, 8000.00, 21.00),
(1, 2, 'Teclado USB', 1, 15000.00, 8000.00, 7000.00, 21.00),
(2, 5, 'Notebook 15.6"', 1, 800000.00, 0, 800000.00, 21.00),
(2, 3, 'Mouse Optico', 2, 8000.00, 0, 16000.00, 21.00),
(2, 2, 'Teclado USB', 2, 15000.00, 0, 30000.00, 21.00),
(2, 4, 'Cable HDMI 2m', 1, 5000.00, 1000.00, 4000.00, 21.00),
(3, 2, 'Teclado USB', 1, 15000.00, 0, 15000.00, 21.00),
(3, 3, 'Mouse Optico', 1, 8000.00, 0, 8000.00, 21.00),
(4, 6, 'Impresora Laser', 1, 250000.00, 0, 250000.00, 21.00),
(4, 11, 'Webcam HD', 1, 45000.00, 0, 45000.00, 21.00),
(5, 5, 'Notebook 15.6"', 1, 800000.00, 280000.00, 520000.00, 21.00),
(6, 16, 'Instalacion de Software', 2, 25000.00, 2000.00, 48000.00, 21.00),
(7, 1, 'Monitor LED 24"', 1, 150000.00, 0, 150000.00, 21.00),
(7, 9, 'Pendrive 32GB', 4, 8000.00, 2000.00, 30000.00, 21.00),
(8, 10, 'Auriculares Bluetooth', 1, 35000.00, 0, 35000.00, 21.00),
(9, 5, 'Notebook 15.6"', 2, 800000.00, 400000.00, 1200000.00, 21.00),
(10, 12, 'Disco SSD 256GB', 5, 55000.00, 0, 275000.00, 21.00),
(10, 13, 'Memoria RAM 8GB', 4, 45000.00, 5000.00, 175000.00, 21.00),
(11, 1, 'Monitor LED 24"', 2, 150000.00, 20000.00, 280000.00, 21.00),
(12, 17, 'Soporte Tecnico Hora', 5, 15000.00, 0, 75000.00, 21.00),
(12, 7, 'Papel A4 Resma', 4, 5000.00, 0, 20000.00, 21.00),
(13, 2, 'Teclado USB', 1, 15000.00, 0, 15000.00, 21.00),
(14, 5, 'Notebook 15.6"', 1, 800000.00, 180000.00, 620000.00, 21.00),
(15, 6, 'Impresora Laser', 1, 250000.00, 75000.00, 175000.00, 21.00);

-- Purchase invoices
INSERT INTO facturas_compra (tipo_comprobante, numero, fecha, fecha_vencimiento, proveedor_id, subtotal, iva, total, estado) VALUES
('Factura A', '0001-00012345', '2025-01-02', '2025-02-02', 1, 500000.00, 105000.00, 605000.00, 'PAGADA'),
('Factura A', '0003-00005678', '2025-01-05', '2025-02-05', 2, 1200000.00, 252000.00, 1452000.00, 'PAGADA'),
('Factura A', '0001-00023456', '2025-01-10', '2025-02-10', 3, 350000.00, 73500.00, 423500.00, 'PENDIENTE'),
('Factura A', '0002-00034567', '2025-01-15', '2025-02-15', 4, 280000.00, 58800.00, 338800.00, 'PENDIENTE'),
('Factura C', '0001-00045678', '2025-01-20', NULL, 5, 95000.00, 0, 95000.00, 'PAGADA'),
('Factura A', '0001-00056789', '2025-01-25', '2025-02-25', 1, 420000.00, 88200.00, 508200.00, 'PENDIENTE'),
('Factura A', '0003-00067890', '2025-02-01', '2025-03-01', 2, 680000.00, 142800.00, 822800.00, 'PENDIENTE'),
('Factura A', '0001-00078901', '2025-02-05', '2025-03-05', 3, 150000.00, 31500.00, 181500.00, 'PAGADA'),
('Factura A', '0002-00089012', '2025-02-08', '2025-03-08', 4, 230000.00, 48300.00, 278300.00, 'PENDIENTE'),
('Factura A', '0001-00090123', '2025-02-10', '2025-03-10', 1, 560000.00, 117600.00, 677600.00, 'PENDIENTE');

-- Purchase invoice details
INSERT INTO factura_compra_detalles (factura_compra_id, producto_id, descripcion, cantidad, precio_unitario, subtotal, alicuota_iva) VALUES
(1, 1, 'Monitor LED 24"', 5, 100000.00, 500000.00, 21.00),
(2, 5, 'Notebook 15.6"', 2, 600000.00, 1200000.00, 21.00),
(3, 7, 'Papel A4 Resma', 50, 3500.00, 175000.00, 21.00),
(3, 8, 'Cartucho Tinta Negro', 10, 8000.00, 80000.00, 21.00),
(3, 9, 'Pendrive 32GB', 19, 5000.00, 95000.00, 21.00),
(4, 12, 'Disco SSD 256GB', 5, 38000.00, 190000.00, 21.00),
(4, 13, 'Memoria RAM 8GB', 3, 30000.00, 90000.00, 21.00),
(5, NULL, 'Insumos de oficina varios', 1, 95000.00, 95000.00, 0),
(6, 2, 'Teclado USB', 30, 8000.00, 240000.00, 21.00),
(6, 3, 'Mouse Optico', 45, 4000.00, 180000.00, 21.00),
(7, 10, 'Auriculares Bluetooth', 20, 20000.00, 400000.00, 21.00),
(7, 11, 'Webcam HD', 10, 28000.00, 280000.00, 21.00),
(8, 4, 'Cable HDMI 2m', 60, 2500.00, 150000.00, 21.00),
(9, 14, 'Fuente 500W', 10, 22000.00, 220000.00, 21.00),
(9, 15, 'Gabinete ATX', 1, 10000.00, 10000.00, 21.00),
(10, 1, 'Monitor LED 24"', 4, 100000.00, 400000.00, 21.00),
(10, 6, 'Impresora Laser', 1, 160000.00, 160000.00, 21.00);

-- Stock movements (initial entries)
INSERT INTO movimientos_stock (producto_id, tipo, cantidad, stock_anterior, stock_posterior, documento_referencia, motivo, fecha) VALUES
(1, 'ENTRADA', 30, 0, 30, 'INV-INICIAL', 'Inventario inicial', '2025-01-01 00:00:00'),
(2, 'ENTRADA', 80, 0, 80, 'INV-INICIAL', 'Inventario inicial', '2025-01-01 00:00:00'),
(3, 'ENTRADA', 100, 0, 100, 'INV-INICIAL', 'Inventario inicial', '2025-01-01 00:00:00'),
(4, 'ENTRADA', 150, 0, 150, 'INV-INICIAL', 'Inventario inicial', '2025-01-01 00:00:00'),
(5, 'ENTRADA', 15, 0, 15, 'INV-INICIAL', 'Inventario inicial', '2025-01-01 00:00:00'),
(6, 'ENTRADA', 10, 0, 10, 'INV-INICIAL', 'Inventario inicial', '2025-01-01 00:00:00'),
(7, 'ENTRADA', 250, 0, 250, 'INV-INICIAL', 'Inventario inicial', '2025-01-01 00:00:00'),
(8, 'ENTRADA', 40, 0, 40, 'INV-INICIAL', 'Inventario inicial', '2025-01-01 00:00:00'),
(9, 'ENTRADA', 80, 0, 80, 'INV-INICIAL', 'Inventario inicial', '2025-01-01 00:00:00'),
(10, 'ENTRADA', 50, 0, 50, 'INV-INICIAL', 'Inventario inicial', '2025-01-01 00:00:00'),
(11, 'ENTRADA', 25, 0, 25, 'INV-INICIAL', 'Inventario inicial', '2025-01-01 00:00:00'),
(12, 'ENTRADA', 20, 0, 20, 'INV-INICIAL', 'Inventario inicial', '2025-01-01 00:00:00'),
(13, 'ENTRADA', 30, 0, 30, 'INV-INICIAL', 'Inventario inicial', '2025-01-01 00:00:00'),
(14, 'ENTRADA', 22, 0, 22, 'INV-INICIAL', 'Inventario inicial', '2025-01-01 00:00:00'),
(15, 'ENTRADA', 15, 0, 15, 'INV-INICIAL', 'Inventario inicial', '2025-01-01 00:00:00'),
(19, 'ENTRADA', 25, 0, 25, 'INV-INICIAL', 'Inventario inicial', '2025-01-01 00:00:00'),
(20, 'ENTRADA', 18, 0, 18, 'INV-INICIAL', 'Inventario inicial', '2025-01-01 00:00:00');

-- Cash movements
INSERT INTO movimientos_caja (fecha, tipo, medio_pago, monto, cuenta, descripcion, documento_referencia, factura_venta_id, factura_compra_id) VALUES
('2025-01-01', 'INGRESO', 'EFECTIVO', 500000.00, 'CAJA', 'Saldo inicial caja', 'SALDO-INICIAL', NULL, NULL),
('2025-01-01', 'INGRESO', 'TRANSFERENCIA', 2000000.00, 'BANCO_NACION', 'Saldo inicial banco', 'SALDO-INICIAL', NULL, NULL),
('2025-01-05', 'INGRESO', 'EFECTIVO', 199650.00, 'CAJA', 'Cobro factura A-0001-00000001', 'A-0001-00000001', 1, NULL),
('2025-01-08', 'INGRESO', 'TRANSFERENCIA', 968000.00, 'BANCO_NACION', 'Cobro factura A-0001-00000002', 'A-0001-00000002', 2, NULL),
('2025-01-10', 'INGRESO', 'EFECTIVO', 23000.00, 'CAJA', 'Cobro factura B-0001-00000003', 'B-0001-00000003', 3, NULL),
('2025-01-02', 'EGRESO', 'TRANSFERENCIA', 605000.00, 'BANCO_NACION', 'Pago factura compra 0001-00012345', 'FC-0001-00012345', NULL, 1),
('2025-01-05', 'EGRESO', 'TRANSFERENCIA', 1452000.00, 'BANCO_NACION', 'Pago factura compra 0003-00005678', 'FC-0003-00005678', NULL, 2),
('2025-01-18', 'INGRESO', 'EFECTIVO', 48000.00, 'CAJA', 'Cobro factura B-0001-00000006', 'B-0001-00000006', 6, NULL),
('2025-01-20', 'EGRESO', 'EFECTIVO', 95000.00, 'CAJA', 'Pago factura compra 0001-00045678', 'FC-0001-00045678', NULL, 5),
('2025-01-22', 'INGRESO', 'EFECTIVO', 35000.00, 'CAJA', 'Cobro factura C-0001-00000008', 'C-0001-00000008', 8, NULL),
('2025-01-25', 'EGRESO', 'EFECTIVO', 50000.00, 'CAJA', 'Gastos administrativos', 'GASTO-001', NULL, NULL),
('2025-02-05', 'INGRESO', 'TRANSFERENCIA', 114950.00, 'BANCO_NACION', 'Cobro factura A-0001-00000012', 'A-0001-00000012', 12, NULL),
('2025-02-05', 'EGRESO', 'TRANSFERENCIA', 181500.00, 'BANCO_NACION', 'Pago factura compra 0001-00078901', 'FC-0001-00078901', NULL, 8),
('2025-02-08', 'INGRESO', 'EFECTIVO', 15000.00, 'CAJA', 'Cobro factura B-0001-00000013', 'B-0001-00000013', 13, NULL),
('2025-02-10', 'EGRESO', 'EFECTIVO', 25000.00, 'CAJA', 'Servicios publicos', 'GASTO-002', NULL, NULL);

-- Update stock based on sales (simulate some sales reducing stock)
UPDATE productos SET stock_actual = 25 WHERE id = 1;
UPDATE productos SET stock_actual = 50 WHERE id = 2;
UPDATE productos SET stock_actual = 80 WHERE id = 3;
UPDATE productos SET stock_actual = 100 WHERE id = 4;
UPDATE productos SET stock_actual = 10 WHERE id = 5;
UPDATE productos SET stock_actual = 8 WHERE id = 6;
UPDATE productos SET stock_actual = 200 WHERE id = 7;
UPDATE productos SET stock_actual = 30 WHERE id = 8;
UPDATE productos SET stock_actual = 60 WHERE id = 9;
UPDATE productos SET stock_actual = 40 WHERE id = 10;
UPDATE productos SET stock_actual = 20 WHERE id = 11;
UPDATE productos SET stock_actual = 15 WHERE id = 12;
UPDATE productos SET stock_actual = 25 WHERE id = 13;
UPDATE productos SET stock_actual = 18 WHERE id = 14;
UPDATE productos SET stock_actual = 12 WHERE id = 15;
UPDATE productos SET stock_actual = 22 WHERE id = 19;
UPDATE productos SET stock_actual = 15 WHERE id = 20;

-- Set a product with low stock for alerts
UPDATE productos SET stock_actual = 3, stock_minimo = 5 WHERE id = 5;

COMMIT;
