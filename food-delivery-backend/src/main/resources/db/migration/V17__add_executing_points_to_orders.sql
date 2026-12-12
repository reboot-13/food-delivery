ALTER TABLE orders
    ADD COLUMN executing_point_id BIGINT,
    ADD COLUMN executing_point_title VARCHAR(100),
    ADD COLUMN executing_point_address VARCHAR(255),
    ADD COLUMN executing_point_latitude DECIMAL(9, 6),
    ADD COLUMN executing_point_longitude DECIMAL(9, 6);

ALTER TABLE orders
    ADD CONSTRAINT fk_orders_executing_point
        FOREIGN KEY (executing_point_id)
            REFERENCES pickup_points(id)
            ON DELETE SET NULL;