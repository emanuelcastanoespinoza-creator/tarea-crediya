CREATE TABLE IF NOT EXISTS roles (
    id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE
);

INSERT IGNORE INTO roles (nombre) VALUES ('Cliente'), ('Asesor'), ('Administrador');

CREATE TABLE IF NOT EXISTS usuarios (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombres             VARCHAR(100)  NOT NULL,
    apellidos           VARCHAR(100)  NOT NULL,
    documento_identidad VARCHAR(30)   NOT NULL UNIQUE,
    fecha_nacimiento    DATE          NULL,
    direccion           VARCHAR(200)  NULL,
    telefono            VARCHAR(30)   NULL,
    correo_electronico  VARCHAR(150)  NOT NULL UNIQUE,
    salario_base        DECIMAL(12,2) NOT NULL,
    id_rol              BIGINT        NOT NULL,
    CONSTRAINT fk_usuarios_rol FOREIGN KEY (id_rol) REFERENCES roles (id)
);
