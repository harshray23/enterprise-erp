CREATE TABLE invoices (
    id BIGINT NOT NULL AUTO_INCREMENT,

    invoice_number VARCHAR(50) NOT NULL,
    sales_order_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,

    invoice_date DATE NOT NULL,

    status VARCHAR(30) NOT NULL DEFAULT 'ISSUED',

    subtotal DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    tax_amount DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    total_amount DECIMAL(15, 2) NOT NULL DEFAULT 0.00,

    notes VARCHAR(1000),

    created_by BIGINT,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT pk_invoices
        PRIMARY KEY (id),

    CONSTRAINT uk_invoices_number
        UNIQUE (invoice_number),

    CONSTRAINT uk_invoices_sales_order
        UNIQUE (sales_order_id),

    CONSTRAINT fk_invoices_sales_order
        FOREIGN KEY (sales_order_id)
        REFERENCES sales_orders(id),

    CONSTRAINT fk_invoices_customer
        FOREIGN KEY (customer_id)
        REFERENCES customers(id),

    CONSTRAINT fk_invoices_user
        FOREIGN KEY (created_by)
        REFERENCES users(id)
);

CREATE INDEX idx_invoices_customer
    ON invoices(customer_id);

CREATE INDEX idx_invoices_date
    ON invoices(invoice_date);

CREATE INDEX idx_invoices_status
    ON invoices(status);


CREATE TABLE invoice_items (
    id BIGINT NOT NULL AUTO_INCREMENT,

    invoice_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,

    quantity DECIMAL(15, 3) NOT NULL,
    unit_price DECIMAL(15, 2) NOT NULL,
    tax_rate DECIMAL(5, 2) NOT NULL DEFAULT 0.00,

    line_subtotal DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    line_tax DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    line_total DECIMAL(15, 2) NOT NULL DEFAULT 0.00,

    CONSTRAINT pk_invoice_items
        PRIMARY KEY (id),

    CONSTRAINT fk_invoice_items_invoice
        FOREIGN KEY (invoice_id)
        REFERENCES invoices(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_invoice_items_product
        FOREIGN KEY (product_id)
        REFERENCES products(id),

    CONSTRAINT chk_invoice_items_quantity
        CHECK (quantity > 0),

    CONSTRAINT chk_invoice_items_unit_price
        CHECK (unit_price >= 0)
);

CREATE INDEX idx_invoice_items_invoice
    ON invoice_items(invoice_id);

CREATE INDEX idx_invoice_items_product
    ON invoice_items(product_id);