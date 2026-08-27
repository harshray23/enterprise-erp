CREATE TABLE purchase_orders (
    id BIGINT NOT NULL AUTO_INCREMENT,

    order_number VARCHAR(50) NOT NULL,
    supplier_id BIGINT NOT NULL,

    order_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',

    subtotal DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    tax_amount DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    total_amount DECIMAL(15, 2) NOT NULL DEFAULT 0.00,

    expected_date DATE,

    notes VARCHAR(1000),

    created_by BIGINT,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT pk_purchase_orders PRIMARY KEY (id),

    CONSTRAINT uk_purchase_orders_number
        UNIQUE (order_number),

    CONSTRAINT fk_purchase_orders_supplier
        FOREIGN KEY (supplier_id)
        REFERENCES suppliers(id),

    CONSTRAINT fk_purchase_orders_user
        FOREIGN KEY (created_by)
        REFERENCES users(id)
);

CREATE INDEX idx_purchase_orders_supplier
    ON purchase_orders(supplier_id);

CREATE INDEX idx_purchase_orders_date
    ON purchase_orders(order_date);

CREATE INDEX idx_purchase_orders_status
    ON purchase_orders(status);


CREATE TABLE purchase_order_items (
    id BIGINT NOT NULL AUTO_INCREMENT,

    purchase_order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,

    quantity DECIMAL(15, 3) NOT NULL,
    received_quantity DECIMAL(15, 3) NOT NULL DEFAULT 0.000,

    unit_price DECIMAL(15, 2) NOT NULL,
    tax_rate DECIMAL(5, 2) NOT NULL DEFAULT 0.00,

    line_subtotal DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    line_tax DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    line_total DECIMAL(15, 2) NOT NULL DEFAULT 0.00,

    CONSTRAINT pk_purchase_order_items PRIMARY KEY (id),

    CONSTRAINT fk_purchase_order_items_order
        FOREIGN KEY (purchase_order_id)
        REFERENCES purchase_orders(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_purchase_order_items_product
        FOREIGN KEY (product_id)
        REFERENCES products(id),

    CONSTRAINT chk_purchase_order_items_quantity
        CHECK (quantity > 0),

    CONSTRAINT chk_purchase_order_items_received
        CHECK (
            received_quantity >= 0
            AND received_quantity <= quantity
        )
);

CREATE INDEX idx_purchase_order_items_order
    ON purchase_order_items(purchase_order_id);

CREATE INDEX idx_purchase_order_items_product
    ON purchase_order_items(product_id);