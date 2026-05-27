CREATE TABLE products (
    id          BIGSERIAL PRIMARY KEY,
    sku         VARCHAR(50)    NOT NULL UNIQUE,
    name        VARCHAR(255)   NOT NULL,
    price       NUMERIC(15,2)  NOT NULL CHECK (price >= 0),
    created_at  TIMESTAMP      NOT NULL DEFAULT now()
);

CREATE TABLE promotions (
    id              BIGSERIAL PRIMARY KEY,
    name            VARCHAR(255)   NOT NULL,
    description     TEXT,
    type            VARCHAR(50)    NOT NULL,
    config          JSONB          NOT NULL,
    priority        INT            NOT NULL DEFAULT 0,
    is_active       BOOLEAN        NOT NULL DEFAULT true,
    created_at      TIMESTAMP      NOT NULL DEFAULT now()
);

CREATE TABLE coupons (
    id              BIGSERIAL PRIMARY KEY,
    code            VARCHAR(50)    NOT NULL UNIQUE,
    discount_amount NUMERIC(15,2)  NOT NULL CHECK (discount_amount >= 0),
    is_active       BOOLEAN        NOT NULL DEFAULT true,
    expires_at      TIMESTAMP,
    created_at      TIMESTAMP      NOT NULL DEFAULT now()
);

CREATE TABLE orders (
    id              BIGSERIAL PRIMARY KEY,
    customer_type   VARCHAR(20)    NOT NULL,
    coupon_code     VARCHAR(50),
    subtotal        NUMERIC(15,2)  NOT NULL,
    total_discount  NUMERIC(15,2)  NOT NULL DEFAULT 0,
    final_price     NUMERIC(15,2)  NOT NULL,
    created_at      TIMESTAMP      NOT NULL DEFAULT now()
);

CREATE TABLE order_items (
    id          BIGSERIAL PRIMARY KEY,
    order_id    BIGINT         NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    sku         VARCHAR(50)    NOT NULL,
    price       NUMERIC(15,2)  NOT NULL,
    quantity    INT            NOT NULL CHECK (quantity > 0),
    line_total  NUMERIC(15,2)  NOT NULL
);
