CREATE TABLE inventory_transactions (
    id BIGINT NOT NULL AUTO_INCREMENT,

    product_id BIGINT NOT NULL,

    transaction_type VARCHAR(30) NOT NULL,

    quantity DECIMAL(15, 3) NOT NULL,

    quantity_before DECIMAL(15, 3) NOT NULL,
    quantity_after DECIMAL(15, 3) NOT NULL,

    reference_type VARCHAR(50),
    reference_id BIGINT,
    reference_number VARCHAR(100),

    notes VARCHAR(1000),

    created_by BIGINT,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_inventory_transactions
        PRIMARY KEY (id),

    CONSTRAINT fk_inventory_transactions_product
        FOREIGN KEY (product_id)
        REFERENCES products(id),

    CONSTRAINT fk_inventory_transactions_user
        FOREIGN KEY (created_by)
        REFERENCES users(id),

    CONSTRAINT chk_inventory_transactions_quantity
        CHECK (quantity > 0),

    CONSTRAINT chk_inventory_transactions_quantity_before
        CHECK (quantity_before >= 0),

    CONSTRAINT chk_inventory_transactions_quantity_after
        CHECK (quantity_after >= 0)
);

CREATE INDEX idx_inventory_transactions_product
    ON inventory_transactions(product_id);

CREATE INDEX idx_inventory_transactions_type
    ON inventory_transactions(transaction_type);

CREATE INDEX idx_inventory_transactions_reference
    ON inventory_transactions(reference_type, reference_id);

CREATE INDEX idx_inventory_transactions_created_at
    ON inventory_transactions(created_at);