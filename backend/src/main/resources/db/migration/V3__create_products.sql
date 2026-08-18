CREATE TABLE products (
    id BIGINT NOT NULL AUTO_INCREMENT,

    sku VARCHAR(100) NOT NULL,
    name VARCHAR(200) NOT NULL,
    description VARCHAR(1000),

    category VARCHAR(100),
    unit VARCHAR(50),

    purchase_price DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    selling_price DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    tax_rate DECIMAL(5, 2) NOT NULL DEFAULT 0.00,

    current_stock DECIMAL(15, 3) NOT NULL DEFAULT 0.000,
    minimum_stock DECIMAL(15, 3) NOT NULL DEFAULT 0.000,
    maximum_stock DECIMAL(15, 3),

    active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT pk_products PRIMARY KEY (id),
    CONSTRAINT uk_products_sku UNIQUE (sku),

    CONSTRAINT chk_products_purchase_price
        CHECK (purchase_price >= 0),

    CONSTRAINT chk_products_selling_price
        CHECK (selling_price >= 0),

    CONSTRAINT chk_products_tax_rate
        CHECK (tax_rate >= 0),

    CONSTRAINT chk_products_current_stock
        CHECK (current_stock >= 0),

    CONSTRAINT chk_products_minimum_stock
        CHECK (minimum_stock >= 0),

    CONSTRAINT chk_products_maximum_stock
        CHECK (
            maximum_stock IS NULL
            OR maximum_stock >= minimum_stock
        )
);

CREATE INDEX idx_products_name
    ON products(name);

CREATE INDEX idx_products_category
    ON products(category);

CREATE INDEX idx_products_active
    ON products(active);

CREATE INDEX idx_products_stock
    ON products(current_stock, minimum_stock);