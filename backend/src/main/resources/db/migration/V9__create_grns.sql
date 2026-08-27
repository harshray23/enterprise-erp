CREATE TABLE grns (
    id BIGINT NOT NULL AUTO_INCREMENT,

    grn_number VARCHAR(50) NOT NULL,
    purchase_order_id BIGINT NOT NULL,

    receipt_date DATE NOT NULL,

    status VARCHAR(30) NOT NULL DEFAULT 'POSTED',

    notes VARCHAR(1000),

    created_by BIGINT,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT pk_grns
        PRIMARY KEY (id),

    CONSTRAINT uk_grns_number
        UNIQUE (grn_number),

    CONSTRAINT fk_grns_purchase_order
        FOREIGN KEY (purchase_order_id)
        REFERENCES purchase_orders(id),

    CONSTRAINT fk_grns_user
        FOREIGN KEY (created_by)
        REFERENCES users(id)
);

CREATE INDEX idx_grns_purchase_order
    ON grns(purchase_order_id);

CREATE INDEX idx_grns_receipt_date
    ON grns(receipt_date);

CREATE INDEX idx_grns_status
    ON grns(status);


CREATE TABLE grn_items (
    id BIGINT NOT NULL AUTO_INCREMENT,

    grn_id BIGINT NOT NULL,
    purchase_order_item_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,

    quantity DECIMAL(15, 3) NOT NULL,

    unit_cost DECIMAL(15, 2) NOT NULL DEFAULT 0.00,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_grn_items
        PRIMARY KEY (id),

    CONSTRAINT fk_grn_items_grn
        FOREIGN KEY (grn_id)
        REFERENCES grns(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_grn_items_purchase_order_item
        FOREIGN KEY (purchase_order_item_id)
        REFERENCES purchase_order_items(id),

    CONSTRAINT fk_grn_items_product
        FOREIGN KEY (product_id)
        REFERENCES products(id),

    CONSTRAINT chk_grn_items_quantity
        CHECK (quantity > 0),

    CONSTRAINT chk_grn_items_unit_cost
        CHECK (unit_cost >= 0)
);

CREATE INDEX idx_grn_items_grn
    ON grn_items(grn_id);

CREATE INDEX idx_grn_items_purchase_order_item
    ON grn_items(purchase_order_item_id);

CREATE INDEX idx_grn_items_product
    ON grn_items(product_id);