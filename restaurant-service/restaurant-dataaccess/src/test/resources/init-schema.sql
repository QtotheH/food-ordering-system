-- File này để khởi tạo schema giả để test có thể chạy
CREATE SCHEMA IF NOT EXISTS restaurant_service;

-- Phải tạo kiểu order_status trước khi Hibernate cố gắng tạo bảng "orders"
-- Bởi Testcontainer sẽ không tự biết được kiểu 'order_status' như trong db thật
CREATE TYPE order_approval_status AS ENUM ('APPROVED','REJECTED');