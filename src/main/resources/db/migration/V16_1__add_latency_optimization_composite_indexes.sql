-- ============================================================================
-- BazaarHub Multi-Vendor Marketplace - Database Migration V16_1
-- Target Tables: categories, products, orders, seller_orders
-- Target DB    : MariaDB 11.8.9+ / MySQL 8.0+
-- Description  : Add composite indexes justified by EXPLAIN query plans to
--                eliminate filesorts and reverse full-index scans on hot reads.
-- Safety       : Fully idempotent (CREATE INDEX IF NOT EXISTS), non-destructive
-- ============================================================================

-- 1. Categories: eliminate filesort on active category pagination and parent filtering
CREATE INDEX IF NOT EXISTS `idx_categories_status_order_name`
  ON `categories` (`status`, `display_order`, `name`);

CREATE INDEX IF NOT EXISTS `idx_categories_status_parent_order_name`
  ON `categories` (`status`, `parent_id`, `display_order`, `name`);

-- 2. Products: eliminate full index scan over DRAFT/INACTIVE/PENDING rows on storefront reads
CREATE INDEX IF NOT EXISTS `idx_products_public_created_at`
  ON `products` (`status`, `approval_status`, `created_at`);

CREATE INDEX IF NOT EXISTS `idx_products_public_category_created_at`
  ON `products` (`status`, `approval_status`, `category_id`, `created_at`);

-- 3. Orders: eliminate full reverse-created_at index scan when listing customer orders
CREATE INDEX IF NOT EXISTS `idx_orders_customer_created_at`
  ON `orders` (`customer_id`, `created_at`);

CREATE INDEX IF NOT EXISTS `idx_orders_customer_status_created_at`
  ON `orders` (`customer_id`, `order_status`, `created_at`);

-- 4. Seller Orders: eliminate filesort when listing merchant sub-orders
CREATE INDEX IF NOT EXISTS `idx_seller_orders_seller_created_at`
  ON `seller_orders` (`seller_id`, `created_at`);

CREATE INDEX IF NOT EXISTS `idx_seller_orders_seller_status_created_at`
  ON `seller_orders` (`seller_id`, `status`, `created_at`);
