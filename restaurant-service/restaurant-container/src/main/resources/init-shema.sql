-- SCHEMA: restaurant_service
	-- =====================================================
	-- Xóa nếu tồn tại (tùy chọn)
	-- DROP SCHEMA IF EXISTS restaurant_service CASCADE;

	CREATE SCHEMA IF NOT EXISTS restaurant_service
        AUTHORIZATION postgres;

	-- =====================================================
	-- TABLE: menu_items (aggregate root)
	-- =====================================================
	CREATE TABLE IF NOT EXISTS restaurant_service.menu_item (
	    id UUID NOT NULL,
	    restaurant_id UUID NOT NULL,
	    name VARCHAR(256) NOT NULL,
	    price NUMERIC(10,2) NOT NULL,
	    quantity INTEGER NOT NULL,
	    CONSTRAINT items_pkey PRIMARY KEY (id)
	);