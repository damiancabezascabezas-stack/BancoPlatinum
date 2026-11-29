CREATE DATABASE IF NOT EXISTS Cuentas_clientes
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE Cuentas_clientes;

CREATE TABLE IF NOT EXISTS usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombreUsuario VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS ejecutivo (
    rutEjecutivo VARCHAR(12) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    departamento VARCHAR(100) NOT NULL,
    idUsuario INT NOT NULL UNIQUE,

    FOREIGN KEY (idUsuario)
        REFERENCES usuario(id)
);

CREATE TABLE IF NOT EXISTS Persona (
    Rut VARCHAR(12) PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL,
    apellido VARCHAR(80) NOT NULL,
    direccion VARCHAR(200) NOT NULL,
    correo VARCHAR(120) NOT NULL,
    telefono VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS CtaCorrient (
    idCuenta INT AUTO_INCREMENT PRIMARY KEY,
    RutCliente VARCHAR(12) NOT NULL,
    monto DECIMAL(15,2) NOT NULL DEFAULT 0,
    ejecutivo VARCHAR(12) NOT NULL,

    CHECK (monto >= 0),

    FOREIGN KEY (RutCliente)
        REFERENCES Persona(Rut),

    FOREIGN KEY (ejecutivo)
        REFERENCES ejecutivo(rutEjecutivo)
);

CREATE TABLE IF NOT EXISTS Transaccion (
    id INT AUTO_INCREMENT PRIMARY KEY,
    rutCliente VARCHAR(12) NOT NULL,
    `rutDueño` VARCHAR(12) NOT NULL,
    idCuenta INT NOT NULL,
    montoTranferecia DECIMAL(15,2) NOT NULL,
    cuentaTranferecia VARCHAR(30) NOT NULL,
    TipoCuenta VARCHAR(50) NOT NULL,
    bancoDestino VARCHAR(100) NOT NULL,
    fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CHECK (montoTranferecia > 0),

    FOREIGN KEY (rutCliente)
        REFERENCES Persona(Rut),

    FOREIGN KEY (`rutDueño`)
        REFERENCES Persona(Rut),

    FOREIGN KEY (idCuenta)
        REFERENCES CtaCorrient(idCuenta)
);