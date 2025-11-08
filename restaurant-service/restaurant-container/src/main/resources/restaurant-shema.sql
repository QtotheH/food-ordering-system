-- =====================================================
-- SCHEMA: restaurant_service
-- =====================================================
-- Xóa nếu tồn tại (tùy chọn)
-- DROP SCHEMA IF EXISTS restaurant_service CASCADE;

CREATE SCHEMA IF NOT EXISTS restaurant_service
    AUTHORIZATION postgres;

-- =====================================================
-- ENUM: order_status
-- =====================================================
CREATE TYPE order_status AS ENUM(
 'PENDING',
 'PAID',
 'APPROVED',
 'CANCELLING',
 'CANCELLED'
);
CREATE CAST (varchar AS order_status) WITH INOUT AS IMPLICIT;

-- =====================================================
-- ENUM: order_approval_status
-- =====================================================
CREATE TYPE order_approval_status AS ENUM(
 'PENDING',
 'APPROVED',
 'REJECTED'
);
CREATE CAST (varchar AS order_approval_status) WITH INOUT AS IMPLICIT;

-- =====================================================
-- TABLE: restaurant (aggregate root)
-- =====================================================
CREATE TABLE IF NOT EXISTS restaurant_service.restaurant (
    id UUID NOT NULL,
    CONSTRAINT restaurant_pkey PRIMARY KEY (id)
);

-- =====================================================
-- TABLE: product (child entity)
-- =====================================================
CREATE TABLE IF NOT EXISTS restaurant_service.product (
    id UUID NOT NULL,
    restaurant_id UUID NOT NULL,
    name VARCHAR(255) NOT NULL,
    price NUMERIC(10,2) NOT NULL,
    quantity INTEGER NOT NULL,
    CONSTRAINT product_pkey PRIMARY KEY (id),
    CONSTRAINT fk_product_restaurant FOREIGN KEY (restaurant_id)
        REFERENCES restaurant_service.restaurant (id)
        ON DELETE CASCADE
);

-- =====================================================
-- TABLE: order_approval (aggregate root riêng)
-- =====================================================
CREATE TABLE IF NOT EXISTS restaurant_service.order_approval (
    id UUID NOT NULL,
    restaurant_id UUID NOT NULL,
    order_id UUID NOT NULL UNIQUE,
    order_status order_status NOT NULL,
    approval_status order_approval_status NOT NULL,
    price NUMERIC(10,2) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT order_approval_pkey PRIMARY KEY (id)
);

-- =====================================================
-- INDEXES for performance
-- =====================================================
CREATE INDEX IF NOT EXISTS idx_order_approval_restaurant_id
    ON restaurant_service.order_approval (restaurant_id);

CREATE INDEX IF NOT EXISTS idx_order_approval_order_id
    ON restaurant_service.order_approval (order_id);

CREATE INDEX IF NOT EXISTS idx_product_restaurant_id
    ON restaurant_service.product (restaurant_id);
