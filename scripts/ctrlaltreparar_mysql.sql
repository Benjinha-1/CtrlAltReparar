CREATE DATABASE IF NOT EXISTS ctrlaltreparar_eft_v2 CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ctrlaltreparar_eft_v2;

CREATE TABLE IF NOT EXISTS proveedor (
    rut VARCHAR(10) PRIMARY KEY,
    empresa VARCHAR(120) NOT NULL,
    telefono CHAR(9) NOT NULL,
    correo VARCHAR(254) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS producto (
    codigo CHAR(7) PRIMARY KEY,
    tipo ENUM('PT', 'RM', 'SD', 'FP', 'VT') NOT NULL,
    marca VARCHAR(20) NOT NULL,
    precio INT NOT NULL CHECK (precio > 0),
    garantia_meses INT NOT NULL CHECK (garantia_meses IN (0, 3, 6, 12, 24)),
    rut VARCHAR(10) NOT NULL,
    estado ENUM('EN_BODEGA', 'RESERVADO', 'EN_INSTALACION', 'ENTREGADO')
        NOT NULL DEFAULT 'EN_BODEGA',
    INDEX (tipo, estado),
    FOREIGN KEY (rut) REFERENCES proveedor(rut)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pasta_termica (
    codigo CHAR(7) PRIMARY KEY,
    gramos INT NOT NULL CHECK (gramos BETWEEN 1 AND 30),
    conductividad DOUBLE NOT NULL CHECK (conductividad BETWEEN 1 AND 14),
    tipo_pasta VARCHAR(20) NOT NULL CHECK (tipo_pasta IN ('Silicona','Metálica','Cerámica','Metal líquido')),
    FOREIGN KEY (codigo) REFERENCES producto(codigo) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS memoria_ram (
    codigo CHAR(7) PRIMARY KEY,
    capacidad_ram_gb INT NOT NULL CHECK (capacidad_ram_gb IN (4,8,16,32,64)),
    tecnologia VARCHAR(4) NOT NULL CHECK (tecnologia IN ('DDR3','DDR4','DDR5')),
    velocidad_mhz INT NOT NULL CHECK (velocidad_mhz BETWEEN 1333 AND 6400),
    formato VARCHAR(7) NOT NULL CHECK (formato IN ('DIMM','SO-DIMM')),
    FOREIGN KEY (codigo) REFERENCES producto(codigo) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS disco_ssd (
    codigo CHAR(7) PRIMARY KEY,
    capacidad_ssd_gb INT NOT NULL CHECK (capacidad_ssd_gb IN (120,240,480,512,1000,2000)),
    interfaz VARCHAR(10) NOT NULL CHECK (interfaz IN ('SATA','M.2 NVMe')),
    lectura_mbs INT NOT NULL CHECK (lectura_mbs BETWEEN 400 AND 7000),
    FOREIGN KEY (codigo) REFERENCES producto(codigo) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS fuente_poder (
    codigo CHAR(7) PRIMARY KEY,
    potencia_w INT NOT NULL CHECK (potencia_w BETWEEN 350 AND 1200),
    certificacion VARCHAR(25) NOT NULL CHECK (certificacion IN ('Sin certificación','80+ White','80+ Bronze','80+ Gold','80+ Platinum')),
    modular BOOLEAN NOT NULL CHECK (modular IN (0,1)),
    FOREIGN KEY (codigo) REFERENCES producto(codigo) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ventilador (
    codigo CHAR(7) PRIMARY KEY,
    tamano_mm INT NOT NULL CHECK (tamano_mm IN (80,92,120,140)),
    rpm INT NOT NULL CHECK (rpm BETWEEN 500 AND 2500),
    rgb BOOLEAN NOT NULL CHECK (rgb IN (0,1)),
    FOREIGN KEY (codigo) REFERENCES producto(codigo) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Fila de coordinación para comprobar y guardar cupos en la misma transacción.
CREATE TABLE IF NOT EXISTS control_inventario (
    id INT PRIMARY KEY
) ENGINE=InnoDB;

INSERT IGNORE INTO control_inventario (id) VALUES (1);


-- Proveedores precargados (RUT y datos ficticios) para elegirlos desde el ComboBox.
-- INSERT IGNORE permite ejecutar el script varias veces sin duplicar ni fallar.
INSERT IGNORE INTO proveedor (rut, empresa, telefono, correo) VALUES
    ('76123456-7', 'TecnoPartes Chile',      '911111111', 'ventas@tecnopartes.example.com'),
    ('77234567-K', 'Componentes Santiago',   '922222222', 'contacto@componentessantiago.example.com'),
    ('78345678-5', 'Hardware Express',       '933333333', 'pedidos@hardwareexpress.example.com'),
    ('79456789-3', 'MicroRepuestos Norte',   '944444444', 'info@microrepuestosnorte.example.com'),
    ('80567890-1', 'Distribuidora PCMax',    '955555555', 'ventas@pcmax.example.com'),
    ('81678901-9', 'Insumos Tech Sur',       '966666666', 'soporte@insumostechsur.example.com');
