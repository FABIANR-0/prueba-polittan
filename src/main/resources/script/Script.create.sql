CREATE TABLE coupon
(
    id                   BIGSERIAL PRIMARY KEY,
    code                 VARCHAR(50)    NOT NULL UNIQUE,
    description          VARCHAR(255),

    discount_type        VARCHAR(20)    NOT NULL CHECK (discount_type IN ('PERCENTAGE', 'FIXED_AMOUNT')),
    discount_value       NUMERIC(10, 2) NOT NULL,
    max_discount_amount  NUMERIC(10, 2),
    min_purchase_amount  NUMERIC(10, 2)          DEFAULT 0,

    usage_limit          INTEGER,
    usage_count          INTEGER        NOT NULL DEFAULT 0,

    valid_from           TIMESTAMP      NOT NULL,
    valid_until          TIMESTAMP      NOT NULL,

    status               VARCHAR(20)    NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE', 'EXPIRED')),

    created_at           TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at           TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Índices
CREATE INDEX idx_status ON coupon (status);
CREATE INDEX idx_valid_range ON coupon (valid_from, valid_until);

-- Comentario de la tabla
COMMENT
ON TABLE coupon IS 'Almacena los cupones de descuento disponibles para aplicar en compras';

-- Comentarios de columnas
COMMENT
ON COLUMN coupon.id IS 'Identificador interno autogenerado del cupón';
COMMENT
ON COLUMN coupon.code IS 'Código único que el cliente ingresa para aplicar el cupón';
COMMENT
ON COLUMN coupon.description IS 'Descripción legible del cupón (opcional)';
COMMENT
ON COLUMN coupon.discount_type IS 'Tipo de descuento: PERCENTAGE (porcentaje) o FIXED_AMOUNT (valor fijo)';
COMMENT
ON COLUMN coupon.discount_value IS 'Valor del descuento: porcentaje (ej. 10.00 = 10%) o monto fijo según discount_type';
COMMENT
ON COLUMN coupon.max_discount_amount IS 'Tope máximo de descuento en dinero, aplica solo cuando discount_type es PERCENTAGE';
COMMENT
ON COLUMN coupon.min_purchase_amount IS 'Monto mínimo de compra requerido para poder aplicar el cupón';
COMMENT
ON COLUMN coupon.usage_limit IS 'Cantidad máxima de veces que el cupón puede usarse en total (NULL = ilimitado)';
COMMENT
ON COLUMN coupon.usage_count IS 'Cantidad de veces que el cupón ha sido usado hasta el momento';
COMMENT
ON COLUMN coupon.valid_from IS 'Fecha y hora desde la cual el cupón es válido';
COMMENT
ON COLUMN coupon.valid_until IS 'Fecha y hora hasta la cual el cupón es válido';
COMMENT
ON COLUMN coupon.status IS 'Estado actual del cupón: ACTIVE, INACTIVE o EXPIRED';
COMMENT
ON COLUMN coupon.created_at IS 'Fecha y hora de creación del registro';
COMMENT
ON COLUMN coupon.updated_at IS 'Fecha y hora de la última actualización del registro';

CREATE TABLE product
(
    id         BIGSERIAL PRIMARY KEY,
    name       VARCHAR(100)   NOT NULL,
    price      NUMERIC(10, 2) NOT NULL,
    stock      INTEGER        NOT NULL DEFAULT 0,

    created_at TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);
COMMENT
    ON TABLE product IS 'Productos registrados';


CREATE TABLE client
(
    id         BIGSERIAL PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name  VARCHAR(100) NOT NULL,
    email      VARCHAR(150) NOT NULL UNIQUE,
    phone      VARCHAR(20),

    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

COMMENT
    ON TABLE client IS 'Clientes registrados';

CREATE TABLE purchase
(
    id         BIGSERIAL PRIMARY KEY,

    client_id  BIGINT         NOT NULL REFERENCES client (id),
    product_id BIGINT         NOT NULL REFERENCES product (id),
    coupon_id  BIGINT REFERENCES coupon (id),

    quantity   INTEGER        NOT NULL,

    subtotal   NUMERIC(10, 2) NOT NULL,
    discount   NUMERIC(10, 2) NOT NULL DEFAULT 0,
    total      NUMERIC(10, 2) NOT NULL,

    created_at TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);
COMMENT
    ON TABLE purchase IS 'Ventas realizadas';


INSERT INTO client (first_name, last_name, email, phone)
VALUES
    ('Juan', 'Pérez', 'juan.perez@email.com', '3001111111'),
    ('María', 'Gómez', 'maria.gomez@email.com', '3002222222'),
    ('Carlos', 'Rodríguez', 'carlos.rodriguez@email.com', '3003333333'),
    ('Ana', 'Martínez', 'ana.martinez@email.com', '3004444444'),
    ('Laura', 'Sánchez', 'laura.sanchez@email.com', '3005555555');

INSERT INTO product (name, price, stock)
VALUES
    ('Laptop Lenovo ThinkPad', 3500.00, 10),
    ('Mouse Logitech G203', 120.00, 50),
    ('Teclado Mecánico Redragon', 250.00, 30),
    ('Monitor Samsung 24"', 850.00, 15),
    ('Audífonos Sony WH-CH520', 320.00, 20);


INSERT INTO coupon (
    code,
    description,
    discount_type,
    discount_value,
    max_discount_amount,
    min_purchase_amount,
    usage_limit,
    usage_count,
    valid_from,
    valid_until,
    status
)
VALUES
    (
        'WELCOME10',
        '10% de descuento',
        'PERCENTAGE',
        10.00,
        100.00,
        100.00,
        100,
        0,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP + INTERVAL '30 days',
        'ACTIVE'
    ),
    (
        'SAVE50',
        'Descuento fijo de $50',
        'FIXED_AMOUNT',
        50.00,
        NULL,
        200.00,
        50,
        0,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP + INTERVAL '30 days',
        'ACTIVE'
    ),
    (
        'BLACKFRIDAY',
        '20% de descuento',
        'PERCENTAGE',
        20.00,
        300.00,
        500.00,
        500,
        0,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP + INTERVAL '15 days',
        'ACTIVE'
    );
