CREATE TABLE purchase_transaction (
    id            UUID          NOT NULL PRIMARY KEY,
    description   VARCHAR(50)   NOT NULL,
    transaction_date DATE        NOT NULL,
    amount_usd    DECIMAL(19,2) NOT NULL
);
