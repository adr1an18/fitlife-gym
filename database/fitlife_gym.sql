-- ==========================================================
-- FITLIFE GYM - BASE DE DATOS COMPLETA (9 ENTIDADES)
-- Motor: MySQL 8.0+ | Base de datos: bdgimnasio
-- Contraseña de todos los usuarios de prueba: fitlife123
-- ==========================================================

CREATE DATABASE IF NOT EXISTS bdgimnasio;
USE bdgimnasio;

-- 1. Usuarios del sistema (Spring Security y roles)
CREATE TABLE IF NOT EXISTS tb_usuario (
    id_usuario INT NOT NULL AUTO_INCREMENT,
    nombre_usuario VARCHAR(50) NOT NULL,
    contrasena VARCHAR(100) NOT NULL,
    correo VARCHAR(100) NOT NULL,
    rol VARCHAR(20) NOT NULL,
    estado TINYINT(1) NOT NULL DEFAULT 1,
    fec_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_cliente INT NULL,
    PRIMARY KEY (id_usuario),
    CONSTRAINT uq_usuario_nombre UNIQUE (nombre_usuario)
) ENGINE=InnoDB;

-- 2. Clientes del gimnasio
CREATE TABLE IF NOT EXISTS tb_cliente (
    id_cliente INT NOT NULL AUTO_INCREMENT,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    dni VARCHAR(8) NOT NULL,
    telefono VARCHAR(30) NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    PRIMARY KEY (id_cliente),
    CONSTRAINT uq_cliente_dni UNIQUE (dni)
) ENGINE=InnoDB;

-- 3. Planes de membresía
CREATE TABLE IF NOT EXISTS tb_plan (
    id_plan INT NOT NULL AUTO_INCREMENT,
    nombre_plan VARCHAR(100) NOT NULL,
    descripcion VARCHAR(500) NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    duracion_meses INT NOT NULL,
    PRIMARY KEY (id_plan),
    CONSTRAINT ck_plan_precio CHECK (precio >= 0),
    CONSTRAINT ck_plan_duracion CHECK (duracion_meses > 0)
) ENGINE=InnoDB;

-- 4. Entrenadores
CREATE TABLE IF NOT EXISTS tb_entrenador (
    id_entrenador INT NOT NULL AUTO_INCREMENT,
    id_usuario INT NULL,
    nombres VARCHAR(100) NOT NULL,
    especialidad VARCHAR(100) NOT NULL,
    experiencia INT NOT NULL,
    foto VARCHAR(100) NULL,
    PRIMARY KEY (id_entrenador),
    CONSTRAINT fk_entrenador_usuario
        FOREIGN KEY (id_usuario) REFERENCES tb_usuario(id_usuario)
) ENGINE=InnoDB;

-- 5. Matrículas (relación Cliente - Plan)
CREATE TABLE IF NOT EXISTS tb_matricula (
    id_matricula INT NOT NULL AUTO_INCREMENT,
    id_cliente INT NOT NULL,
    id_plan INT NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    PRIMARY KEY (id_matricula),
    CONSTRAINT fk_matricula_cliente
        FOREIGN KEY (id_cliente) REFERENCES tb_cliente(id_cliente),
    CONSTRAINT fk_matricula_plan
        FOREIGN KEY (id_plan) REFERENCES tb_plan(id_plan),
    CONSTRAINT ck_matricula_fechas CHECK (fecha_fin >= fecha_inicio)
) ENGINE=InnoDB;

-- 6. Clases grupales
CREATE TABLE IF NOT EXISTS tb_clase (
    id_clase INT NOT NULL AUTO_INCREMENT,
    id_entrenador INT NOT NULL,
    nombre_clase VARCHAR(100) NOT NULL,
    dia_semana VARCHAR(20) NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    cupo_maximo INT NOT NULL,
    PRIMARY KEY (id_clase),
    CONSTRAINT fk_clase_entrenador
        FOREIGN KEY (id_entrenador) REFERENCES tb_entrenador(id_entrenador)
) ENGINE=InnoDB;

-- 7. Rutinas asignadas
CREATE TABLE IF NOT EXISTS tb_rutina (
    id_rutina INT NOT NULL AUTO_INCREMENT,
    id_cliente INT NOT NULL,
    id_entrenador INT NOT NULL,
    nombre_rutina VARCHAR(100) NOT NULL,
    descripcion VARCHAR(500) NULL,
    fecha_asignacion DATE NOT NULL,
    PRIMARY KEY (id_rutina),
    CONSTRAINT fk_rutina_cliente
        FOREIGN KEY (id_cliente) REFERENCES tb_cliente(id_cliente),
    CONSTRAINT fk_rutina_entrenador
        FOREIGN KEY (id_entrenador) REFERENCES tb_entrenador(id_entrenador)
) ENGINE=InnoDB;

-- 8. Control de asistencias
CREATE TABLE IF NOT EXISTS tb_asistencia (
    id_asistencia INT NOT NULL AUTO_INCREMENT,
    id_cliente INT NOT NULL,
    fecha DATE NOT NULL,
    hora_ingreso TIME NOT NULL,
    hora_salida TIME NULL,
    PRIMARY KEY (id_asistencia),
    CONSTRAINT fk_asistencia_cliente
        FOREIGN KEY (id_cliente) REFERENCES tb_cliente(id_cliente)
) ENGINE=InnoDB;

-- 9. Pagos de matrículas
CREATE TABLE IF NOT EXISTS tb_pago (
    id_pago INT NOT NULL AUTO_INCREMENT,
    id_matricula INT NOT NULL,
    monto DECIMAL(10,2) NOT NULL,
    fecha_pago DATE NOT NULL,
    metodo_pago VARCHAR(30) NOT NULL,
    PRIMARY KEY (id_pago),
    CONSTRAINT fk_pago_matricula
        FOREIGN KEY (id_matricula) REFERENCES tb_matricula(id_matricula)
) ENGINE=InnoDB;

-- ==========================================================
-- DATOS INICIALES DE PRUEBA
-- ==========================================================
START TRANSACTION;

INSERT IGNORE INTO tb_cliente (id_cliente, nombres, apellidos, dni, telefono, fecha_nacimiento) VALUES
(1, 'Luis', 'Perez', '70000001', '999111222', '2000-05-12'),
(2, 'Maria', 'Gomez', '70000002', '999333444', '1998-11-03'),
(3, 'Carlos', 'Ramos', '70000003', '999555666', '2001-02-20');

INSERT IGNORE INTO tb_usuario (id_usuario, nombre_usuario, contrasena, correo, rol, id_cliente) VALUES
(1, 'admin', '$2a$10$UCInIqNDjXiMYS22H8Hm9OGpdPuCiDk9DCEt7KisTlCqJ9d6xtFUq', 'admin@fitlife.com', 'ADMINISTRADOR', NULL),
(2, 'entrenador', '$2a$10$UCInIqNDjXiMYS22H8Hm9OGpdPuCiDk9DCEt7KisTlCqJ9d6xtFUq', 'entrenador@fitlife.com', 'ENTRENADOR', NULL),
(3, 'cliente', '$2a$10$UCInIqNDjXiMYS22H8Hm9OGpdPuCiDk9DCEt7KisTlCqJ9d6xtFUq', 'cliente@fitlife.com', 'CLIENTE', 1),
(4, 'entrenador1', '$2a$10$UCInIqNDjXiMYS22H8Hm9OGpdPuCiDk9DCEt7KisTlCqJ9d6xtFUq', 'adrian@fitlife.com', 'ENTRENADOR', NULL),
(5, 'entrenador2', '$2a$10$UCInIqNDjXiMYS22H8Hm9OGpdPuCiDk9DCEt7KisTlCqJ9d6xtFUq', 'antoni@fitlife.com', 'ENTRENADOR', NULL),
(6, 'entrenador3', '$2a$10$UCInIqNDjXiMYS22H8Hm9OGpdPuCiDk9DCEt7KisTlCqJ9d6xtFUq', 'jose@fitlife.com', 'ENTRENADOR', NULL),
(7, 'entrenador4', '$2a$10$UCInIqNDjXiMYS22H8Hm9OGpdPuCiDk9DCEt7KisTlCqJ9d6xtFUq', 'alexis@fitlife.com', 'ENTRENADOR', NULL);

INSERT IGNORE INTO tb_plan (id_plan, nombre_plan, descripcion, precio, duracion_meses) VALUES
(1, 'Plan Basico', 'Acceso a zona de pesas y cardio', 79.00, 1),
(2, 'Plan Estandar', 'Basico + clases grupales', 129.00, 3),
(3, 'Plan Premium', 'Estandar + rutina con entrenador', 199.00, 6),
(4, 'Plan Anual', 'Acceso total durante todo el ano', 349.00, 12),
(5, 'Plan Estudiante', 'Descuento con carne universitario', 59.00, 1),
(6, 'Plan Pareja', 'Dos personas, un solo pago', 219.00, 3),
(7, 'Plan Semestral', 'Acceso total por seis meses', 289.00, 6),
(8, 'Plan Funcional', 'Clases funcionales y de baile', 99.00, 1);

INSERT IGNORE INTO tb_entrenador (id_entrenador, id_usuario, nombres, especialidad, experiencia, foto) VALUES
(1, 4, 'Adrian', 'Musculacion', 5, 'entrenador1.jpg'),
(2, 5, 'Antoni', 'Cardio y resistencia', 3, 'entrenador2.jpg'),
(3, 6, 'Jose', 'Entrenamiento funcional', 4, 'entrenador3.jpg'),
(4, 7, 'Alexis', 'Baile y zumba', 6, 'entrenador4.jpg');

INSERT IGNORE INTO tb_matricula (id_matricula, id_cliente, id_plan, fecha_inicio, fecha_fin) VALUES
(1, 1, 1, '2026-08-05', '2026-09-05'),
(2, 2, 2, '2026-09-10', '2026-12-10'),
(3, 3, 2, '2026-09-18', '2026-12-18'),
(4, 1, 3, '2026-10-01', '2027-04-01');

INSERT IGNORE INTO tb_clase (id_clase, id_entrenador, nombre_clase, dia_semana, hora_inicio, hora_fin, cupo_maximo) VALUES
(1, 1, 'Musculacion avanzada', 'Lunes', '07:00:00', '08:30:00', 15),
(2, 2, 'Spinning', 'Martes', '18:00:00', '19:00:00', 20),
(3, 3, 'Funcional', 'Miercoles', '19:00:00', '20:00:00', 18),
(4, 4, 'Zumba', 'Jueves', '20:00:00', '21:00:00', 25),
(5, 1, 'Crossfit', 'Viernes', '06:30:00', '07:30:00', 12);

INSERT IGNORE INTO tb_rutina (id_rutina, id_cliente, id_entrenador, nombre_rutina, descripcion, fecha_asignacion) VALUES
(1, 1, 1, 'Hipertrofia basica', 'Pecho y espalda, tres dias por semana', '2026-10-02'),
(2, 2, 3, 'Funcional inicial', 'Circuito de cuerpo completo', '2026-09-12'),
(3, 3, 2, 'Resistencia', 'Cardio cuatro dias por semana', '2026-09-20');

INSERT IGNORE INTO tb_asistencia (id_asistencia, id_cliente, fecha, hora_ingreso, hora_salida) VALUES
(1, 1, '2026-10-05', '07:05:00', '08:40:00'),
(2, 2, '2026-10-05', '18:00:00', '19:10:00'),
(3, 3, '2026-10-06', '19:00:00', '20:05:00'),
(4, 1, '2026-10-07', '07:00:00', '08:30:00');

INSERT IGNORE INTO tb_pago (id_pago, id_matricula, monto, fecha_pago, metodo_pago) VALUES
(1, 1, 79.00, '2026-08-05', 'Efectivo'),
(2, 2, 129.00, '2026-09-10', 'Yape'),
(3, 3, 129.00, '2026-09-18', 'Tarjeta'),
(4, 4, 199.00, '2026-10-01', 'Yape');

COMMIT;

