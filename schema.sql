DROP DATABASE IF EXISTS pedidos_db;
CREATE DATABASE IF NOT EXISTS pedidos_db;
USE pedidos_db;

CREATE TABLE categoria (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255),
    eliminado BOOLEAN DEFAULT FALSE,
    created_at DATETIME
);

CREATE TABLE producto (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    precio DOUBLE NOT NULL,
    descripcion VARCHAR(255),
    stock INT NOT NULL,
    imagen VARCHAR(255),
    disponible BOOLEAN DEFAULT TRUE,
    categoria_id BIGINT,
    eliminado BOOLEAN DEFAULT FALSE,
    created_at DATETIME,
    FOREIGN KEY (categoria_id) REFERENCES categoria(id)
);

CREATE TABLE usuario (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    mail VARCHAR(100) UNIQUE NOT NULL,
    celular VARCHAR(50),
    password VARCHAR(100),
    rol ENUM('ADMIN','USUARIO'),
    eliminado BOOLEAN DEFAULT FALSE,
    created_at DATETIME
);

CREATE TABLE pedido (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    fecha DATE,
    estado ENUM('PENDIENTE','CONFIRMADO','TERMINADO','CANCELADO'),
    total DOUBLE,
    forma_pago ENUM('TARJETA','TRANSFERENCIA','EFECTIVO'),
    usuario_id BIGINT NOT NULL,
    eliminado BOOLEAN DEFAULT FALSE,
    created_at DATETIME,
    FOREIGN KEY (usuario_id) REFERENCES usuario(id)
);

CREATE TABLE detalle_pedido (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    cantidad INT NOT NULL,
    subtotal DOUBLE NOT NULL,
    producto_id BIGINT NOT NULL,
    pedido_id BIGINT NOT NULL,
    eliminado BOOLEAN DEFAULT FALSE,
    created_at DATETIME,
    FOREIGN KEY (producto_id) REFERENCES producto(id),
    FOREIGN KEY (pedido_id) REFERENCES pedido(id)
);



INSERT INTO categoria (nombre, descripcion, eliminado, created_at) 
VALUES
('Pizzas', 'Variedad de pizzas artesanales', false, NOW()),
('Hamburguesas', 'Hamburguesas caseras y combos', false, NOW()),
('Bebidas', 'Gaseosas, jugos y cervezas', false, NOW()),
('Postres', 'Postres caseros y helados', false, NOW());

INSERT INTO producto (nombre, precio, descripcion, stock, imagen, disponible, categoria_id, eliminado, created_at)
VALUES ('Pizza Muzzarella', 8500, 'Pizza clásica con queso', 20, 'pizza_muzzarella.jpg', true, 1, false, NOW()),
('Pizza Napolitana', 9200, 'Pizza con tomate fresco y ajo', 15, 'pizza_napolitana.jpg', true, 1, false, NOW()),
('Hamburguesa Simple', 6500, 'Carne, queso y pan artesanal', 30, 'burger_simple.jpg', true, 2, false, NOW()),
('Hamburguesa Doble', 8900, 'Doble carne, cheddar y panceta', 25, 'burger_doble.jpg', true, 2, false, NOW()),
('Coca Cola 1.5L', 2800, 'Gaseosa Coca Cola', 40, 'coca.jpg', true, 3, false, NOW()),
('Sprite 1.5L', 2600, 'Gaseosa Sprite', 35, 'sprite.jpg', true, 3, false, NOW()),
('Helado Chocolate', 3500, 'Helado artesanal sabor chocolate', 18, 'helado_choco.jpg', true, 4, false, NOW()),
('Brownie con Helado', 4200, 'Brownie tibio con bocha de helado', 12, 'brownie.jpg', true, 4, false, NOW());

INSERT INTO usuario (nombre, apellido, mail, celular, password, rol, eliminado, created_at)
VALUES ('Cristian', 'Rodriguez', 'cristian@mail.com', '2615551111', '1234', 'ADMIN', false, NOW()),
('Lucia', 'Fernandez', 'lucia@mail.com', '2615552222', 'abcd', 'USUARIO', false, NOW()),
('Martin', 'Gomez', 'martin@mail.com', '2615553333', 'pass123', 'USUARIO', false, NOW()),
('Sofia', 'Lopez', 'sofia@mail.com', '2615554444', 'sofia123', 'USUARIO', false, NOW());

INSERT INTO pedido (fecha, estado, total, forma_pago, usuario_id, eliminado, created_at)
VALUES (CURDATE(), 'PENDIENTE', 15000, 'EFECTIVO', 2, false, NOW()),
(CURDATE(), 'CONFIRMADO', 11700, 'TARJETA', 3, false, NOW()),
(CURDATE(), 'TERMINADO', 12400, 'TRANSFERENCIA', 4, false, NOW());

INSERT INTO detalle_pedido (cantidad, subtotal, producto_id, pedido_id, eliminado, created_at)
VALUES (1, 8500, 1, 1, false, NOW()),
(1, 2800, 5, 1, false, NOW()),
(1, 3500, 7, 1, false, NOW()),
(1, 8900, 4, 2, false, NOW()),
(1, 2800, 5, 2, false, NOW()),
(1, 9200, 2, 3, false, NOW()),
(1, 3200, 6, 3, false, NOW());