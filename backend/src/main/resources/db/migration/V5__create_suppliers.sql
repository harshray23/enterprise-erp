CREATE TABLE suppliers (
    id BIGINT NOT NULL AUTO_INCREMENT,

    supplier_code VARCHAR(50) NOT NULL,
    name VARCHAR(200) NOT NULL,

    email VARCHAR(150),
    phone VARCHAR(30),

    address VARCHAR(500),

    tax_number VARCHAR(100),

    payment_terms_days INT NOT NULL DEFAULT 0,

    outstanding_balance DECIMAL(15, 2) NOT NULL DEFAULT 0.00,

    active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT pk_suppliers PRIMARY KEY (id),
    CONSTRAINT uk_suppliers_code UNIQUE (supplier_code),

    CONSTRAINT chk_suppliers_payment_terms
        CHECK (payment_terms_days >= 0),

    CONSTRAINT chk_suppliers_outstanding_balance
        CHECK (outstanding_balance >= 0)
);

CREATE INDEX idx_suppliers_name
    ON suppliers(name);

CREATE INDEX idx_suppliers_email
    ON suppliers(email);

CREATE INDEX idx_suppliers_active
    ON suppliers(active);