CREATE TABLE product_stocks (
                                id BIGSERIAL PRIMARY KEY,

                                product_id BIGINT NOT NULL,
                                pickup_point_id BIGINT NOT NULL,

                                quantity INTEGER NOT NULL DEFAULT 0,

                                CONSTRAINT fk_product_stocks_product
                                    FOREIGN KEY (product_id)
                                        REFERENCES products(id)
                                        ON DELETE CASCADE,

                                CONSTRAINT fk_product_stocks_pickup_point
                                    FOREIGN KEY (pickup_point_id)
                                        REFERENCES pickup_points(id)
                                        ON DELETE CASCADE,

                                CONSTRAINT uq_product_stocks_product_point
                                    UNIQUE (product_id, pickup_point_id),

                                CONSTRAINT chk_product_stocks_quantity
                                    CHECK (quantity >= 0)
);

CREATE INDEX idx_product_stocks_pickup_point
    ON product_stocks(pickup_point_id);

INSERT INTO product_stocks (
    product_id,
    pickup_point_id,
    quantity
)
SELECT
    p.id,
    pp.id,
    10
FROM products p
         CROSS JOIN pickup_points pp
WHERE pp.active = TRUE;