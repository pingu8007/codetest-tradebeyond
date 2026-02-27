CREATE TABLE store_user (
    user_id   BIGSERIAL PRIMARY KEY,
    username  VARCHAR(255)
);

CREATE TABLE store_category (
    category_id   BIGSERIAL PRIMARY KEY,
    category_name VARCHAR(255),
    tax_rate      NUMERIC(19, 4)
);

CREATE TABLE store_product (
    product_id  BIGSERIAL PRIMARY KEY,
    category_id BIGINT,
    unit_price  NUMERIC(19, 4)
);

CREATE TABLE store_order (
    order_id     BIGSERIAL PRIMARY KEY,
    user_id      BIGINT,
    product_id   BIGINT,
    order_amount NUMERIC(19, 4)
);
