-- DEVELOPMENT ONLY. Back up the affected databases before running.
-- Hard-deletes only the legacy default variant for the jacket product shown by the user.
-- Keeps product-level data, other variants (including the CARTTEST Size=L variant),
-- and order history. Cart rows and Inventory history for this variant are deleted.

SET @product_id = 'f170f082-7e0c-458d-8130-dc354b7eb496';
SET @variant_id = @product_id;

START TRANSACTION;

SELECT COUNT(*) = 1
INTO @safe_to_delete
FROM catalog_service.products p
JOIN catalog_service.product_variants v
    ON v.product_id = p.id
   AND v.id = @variant_id
   AND v.is_default = 1
   AND v.active = 1
   AND v.deleted = 0
   AND v.sku = 'GM-JACKET-2026'
   AND JSON_LENGTH(v.option_values) = 0
JOIN inventory_service.inventory_items i
    ON i.product_id = p.id
   AND i.variant_id = v.id
WHERE p.id = @product_id
  AND p.deleted = 0
  AND i.quantity_on_hand = 50
  AND i.quantity_reserved = 0
  AND NOT EXISTS (
      SELECT 1
      FROM inventory_service.stock_reservations r
      WHERE r.variant_id = @variant_id
        AND r.status = 'RESERVED'
  );

SELECT @safe_to_delete AS safe_to_delete;

DELETE FROM order_service.cart_items
WHERE variant_id = @variant_id
  AND @safe_to_delete = 1;

DELETE FROM inventory_service.stock_reservations
WHERE variant_id = @variant_id
  AND @safe_to_delete = 1;

DELETE FROM inventory_service.inventory_stock_movements
WHERE variant_id = @variant_id
  AND @safe_to_delete = 1;

DELETE FROM inventory_service.inventory_stock_batches
WHERE variant_id = @variant_id
  AND @safe_to_delete = 1;

DELETE FROM inventory_service.inventory_items
WHERE product_id = @product_id
  AND variant_id = @variant_id
  AND @safe_to_delete = 1;

DELETE FROM catalog_service.product_variants
WHERE product_id = @product_id
  AND id = @variant_id
  AND is_default = 1
  AND sku = 'GM-JACKET-2026'
  AND @safe_to_delete = 1;

COMMIT;

-- safe_to_delete must be 1 for the removal to have happened.
-- The remaining variants should be only the variants with IDs distinct from the product ID.
SELECT
    v.id AS variant_id,
    v.sku,
    v.option_values,
    i.quantity_on_hand,
    i.available
FROM catalog_service.product_variants v
LEFT JOIN inventory_service.inventory_items i
    ON i.variant_id = v.id
WHERE v.product_id = @product_id
  AND v.deleted = 0
ORDER BY v.is_default DESC, v.id;
