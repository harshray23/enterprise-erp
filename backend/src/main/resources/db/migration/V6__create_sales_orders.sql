CREATE TABLE sales_orders (
    id BIGINT NOT NULL AUTO_INCREMENT,

    order_number VARCHAR(50) NOT NULL,
    customer_id BIGINT NOT NULL,

    order_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',

    subtotal DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    tax_amount DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    total_amount DECIMAL(15, 2) NOT NULL DEFAULT 0.00,

    notes VARCHAR(1000),

    created_by BIGINT,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT pk_sales_orders PRIMARY KEY (id),

    CONSTRAINT uk_sales_orders_number
        UNIQUE (order_number),

    CONSTRAINT fk_sales_orders_customer
        FOREIGN KEY (customer_id)
        REFERENCES customers(id),

    CONSTRAINT fk_sales_orders_user
        FOREIGN KEY (created_by)
        REFERENCES users(id)
);

CREATE INDEX idx_sales_orders_customer
    ON sales_orders(customer_id);

CREATE INDEX idx_sales_orders_date
    ON sales_orders(order_date);

CREATE INDEX idx_sales_orders_status
    ON sales_orders(status);


CREATE TABLE sales_order_items (
    id BIGINT NOT NULL AUTO_INCREMENT,

    sales_order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,

    quantity DECIMAL(15, 3) NOT NULL,
    unit_price DECIMAL(15, 2) NOT NULL,
    tax_rate DECIMAL(5, 2) NOT NULL DEFAULT 0.00,

    line_subtotal DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    line_tax DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    line_total DECIMAL(15, 2) NOT NULL DEFAULT 0.00,

    CONSTRAINT pk_sales_order_items PRIMARY KEY (id),

    CONSTRAINT fk_sales_order_items_order
        FOREIGN KEY (sales_order_id)
        REFERENCES sales_orders(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_sales_order_items_product
        FOREIGN KEY (product_id)
        REFERENCES products(id),

    CONSTRAINT chk_sales_order_items_quantity
        CHECK (quantity > 0)
);

CREATE INDEX idx_sales_order_items_order
    ON sales_order_items(sales_order_id);

CREATE INDEX idx_sales_order_items_product
    ON sales_order_items(product_id);