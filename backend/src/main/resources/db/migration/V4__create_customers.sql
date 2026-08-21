CREATE TABLE customers (
    id BIGINT NOT NULL AUTO_INCREMENT,

    customer_code VARCHAR(50) NOT NULL,
    name VARCHAR(200) NOT NULL,

    email VARCHAR(150),
    phone VARCHAR(30),

    billing_address VARCHAR(500),
    shipping_address VARCHAR(500),

    tax_number VARCHAR(100),

    credit_limit DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    outstanding_balance DECIMAL(15, 2) NOT NULL DEFAULT 0.00,

    active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT pk_customers PRIMARY KEY (id),
    CONSTRAINT uk_customers_code UNIQUE (customer_code),

    CONSTRAINT chk_customers_credit_limit
        CHECK (credit_limit >= 0),

    CONSTRAINT chk_customers_outstanding_balance
        CHECK (outstanding_balance >= 0)
);

CREATE INDEX idx_customers_name
    ON customers(name);

CREATE INDEX idx_customers_email
    ON customers(email);

CREATE INDEX idx_customers_phone
    ON customers(phone);

CREATE INDEX idx_customers_active
    ON customers(active);