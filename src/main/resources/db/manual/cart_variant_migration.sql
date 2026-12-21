-- Run against order_service after taking a backup.
-- Hibernate has already added variant_id and variant_label_snapshot in this database.
-- Existing product-only cart rows map to their default variant (variant_id = product_id).

UPDATE cart_items
SET variant_id = product_id
WHERE variant_id IS NULL OR variant_id = '';

ALTER TABLE cart_items
    DROP INDEX uk_cart_items_cart_product,
    MODIFY COLUMN variant_id VARCHAR(36) NOT NULL,
    ADD UNIQUE KEY uk_cart_items_cart_variant (cart_id, variant_id);

SELECT COUNT(*) AS cart_items_without_variant
FROM cart_items
WHERE variant_id IS NULL OR variant_id = '';
