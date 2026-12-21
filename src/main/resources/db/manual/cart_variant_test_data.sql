-- DEVELOPMENT ONLY. Creates one additional Size=L variant with 10 available units
-- for the selected approved product. Run once against the local Catalog and Inventory databases.
-- Product selected by the user: f170f082-7e0c-458d-8130-dc354b7eb496

SET @product_id = 'f170f082-7e0c-458d-8130-dc354b7eb496';
SET @new_variant_id = UUID();
SET @test_sku_prefix = CONCAT('CARTTEST-', LEFT(REPLACE(@product_id, '-', ''), 8), '-');
SET @new_variant_sku = CONCAT(@test_sku_prefix, REPLACE(@new_variant_id, '-', ''));

-- Confirm this product has a default variant and an Inventory row before writing.
SELECT
    p.id AS product_id,
    p.name AS product_name,
    p.status,
    d.id AS default_variant_id,
    d.sku AS default_variant_sku,
    i.shop_id,
    i.available AS default_variant_available
FROM catalog_service.products p
JOIN catalog_service.product_variants d
    ON d.product_id = p.id
   AND d.is_default = 1
   AND d.active = 1
   AND d.deleted = 0
JOIN inventory_service.inventory_items i
    ON i.product_id = p.id
   AND i.variant_id = d.id
   AND i.deleted = 0
WHERE p.id = @product_id
  AND p.status = 'APPROVED'
  AND p.shop_active = 1
  AND p.deleted = 0;

START TRANSACTION;

INSERT INTO catalog_service.product_variants (
    id,
    product_id,
    sku,
    price_override,
    image_url,
    option_values,
    is_default,
    active,
    deleted,
    created_at,
    created_by,
    updated_at,
    updated_by
)
SELECT
    @new_variant_id,
    p.id,
    @new_variant_sku,
    NULL,
    p.image_url,
    JSON_OBJECT('Size', 'L'),
    0,
    1,
    0,
    NOW(),
    'cart-test',
    NOW(),
    'cart-test'
FROM catalog_service.products p
WHERE p.id = @product_id
  AND p.status = 'APPROVED'
  AND p.shop_active = 1
  AND p.deleted = 0
  AND EXISTS (
      SELECT 1
      FROM catalog_service.product_variants d
      JOIN inventory_service.inventory_items i
          ON i.product_id = d.product_id
         AND i.variant_id = d.id
         AND i.deleted = 0
      WHERE d.product_id = p.id
        AND d.is_default = 1
        AND d.active = 1
        AND d.deleted = 0
  );

INSERT INTO inventory_service.inventory_items (
    id,
    product_id,
    variant_id,
    shop_id,
    quantity_on_hand,
    quantity_reserved,
    price,
    counted,
    product_version,
    deleted,
    created_at,
    created_by,
    updated_at,
    updated_by,
    minimum_stock
)
SELECT
    UUID(),
    p.id,
    v.id,
    default_item.shop_id,
    10,
    0,
    p.price,
    default_item.counted,
    p.version,
    0,
    NOW(),
    'cart-test',
    NOW(),
    'cart-test',
    default_item.minimum_stock
FROM catalog_service.products p
JOIN catalog_service.product_variants v
    ON v.id = @new_variant_id
   AND v.product_id = p.id
JOIN catalog_service.product_variants d
    ON d.product_id = p.id
   AND d.is_default = 1
   AND d.deleted = 0
JOIN inventory_service.inventory_items default_item
    ON default_item.product_id = p.id
   AND default_item.variant_id = d.id
   AND default_item.deleted = 0
WHERE p.id = @product_id
  AND p.status = 'APPROVED'
  AND p.shop_active = 1
  AND p.deleted = 0;

COMMIT;

-- Verify the new variant and its available stock.
SELECT
    v.product_id,
    v.id AS variant_id,
    v.sku,
    v.option_values,
    i.quantity_on_hand,
    i.quantity_reserved,
    i.available
FROM catalog_service.product_variants v
LEFT JOIN inventory_service.inventory_items i
    ON i.variant_id = v.id
   AND i.deleted = 0
WHERE v.id = @new_variant_id;

-- Optional cleanup after testing. Uncomment and run separately if needed:
-- START TRANSACTION;
-- DELETE ci
-- FROM order_service.cart_items ci
-- JOIN catalog_service.product_variants v ON v.id = ci.variant_id
-- WHERE v.product_id = @product_id
--   AND v.sku LIKE CONCAT(@test_sku_prefix, '%');
-- DELETE i
-- FROM inventory_service.inventory_items i
-- JOIN catalog_service.product_variants v ON v.id = i.variant_id
-- WHERE v.product_id = @product_id
--   AND v.sku LIKE CONCAT(@test_sku_prefix, '%');
-- DELETE FROM catalog_service.product_variants
-- WHERE product_id = @product_id
--   AND sku LIKE CONCAT(@test_sku_prefix, '%');
-- COMMIT;
