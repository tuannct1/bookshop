-- ==============================================================================
-- Dữ liệu đơn hàng giả lập nhiều tháng / tuần / ngày trước cho Báo cáo Doanh thu
-- Mốc thời gian tham chiếu: 2026-06-01 đến 2026-12-05
-- Tất cả đơn giả lập có note = '[SAMPLE_DATA]' để dễ dàng dọn dẹp khi cần.
-- ==============================================================================

SET NAMES utf8mb4;

DROP PROCEDURE IF EXISTS seed_revenue_sample_orders;
DELIMITER $$

CREATE PROCEDURE seed_revenue_sample_orders()
BEGIN
    DECLARE v_order_id BIGINT;

    -- Helper macro pattern: insert order + 2 order_details matching real book IDs (4,12,13,14,15,16,17,18,19)
    -- Xóa dữ liệu mẫu cũ nếu chạy lại script
    DELETE FROM order_details WHERE order_id IN (SELECT id FROM orders WHERE note = '[SAMPLE_DATA]');
    DELETE FROM orders WHERE note = '[SAMPLE_DATA]';

    -- ======================== THÁNG 06/2026 ========================
    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Nguyễn Văn An', '123 Lê Lợi, Q.1, TP.HCM', '0901234501', 'COD', 'PAID', 'DELIVERED', 385000, '[SAMPLE_DATA]', 2, '2026-06-05 10:15:00', '2026-06-08 14:00:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 4, 1, 300000, 300000), (v_order_id, 16, 1, 85000, 85000);

    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Trần Thị Bình', '45 Nguyễn Huệ, Q.1, TP.HCM', '0901234502', 'VNPAY', 'PAID', 'DELIVERED', 600000, '[SAMPLE_DATA]', 3, '2026-06-14 15:30:00', '2026-06-16 09:20:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 18, 2, 300000, 600000);

    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Lê Minh Châu', '88 Hai Bà Trưng, Hà Nội', '0901234503', 'MOMO', 'PAID', 'DELIVERED', 494000, '[SAMPLE_DATA]', 4, '2026-06-22 11:45:00', '2026-06-25 16:10:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 14, 2, 200000, 400000), (v_order_id, 13, 2, 47000, 94000);

    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Phạm Quốc Dũng', '12 Trần Phú, Đà Nẵng', '0901234504', 'COD', 'UNPAID', 'CANCELED', 300000, '[SAMPLE_DATA]', 5, '2026-06-28 19:00:00', '2026-06-28 20:00:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 19, 3, 100000, 300000);

    -- ======================== THÁNG 07/2026 ========================
    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Hoàng Gia Huy', '56 Lý Tự Trọng, Q.1, TP.HCM', '0901234505', 'VNPAY', 'PAID', 'DELIVERED', 1085000, '[SAMPLE_DATA]', 2, '2026-07-04 09:20:00', '2026-07-06 11:00:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 15, 1, 1000000, 1000000), (v_order_id, 16, 1, 85000, 85000);

    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Vũ Ngọc Lan', '77 Cầu Giấy, Hà Nội', '0901234506', 'COD', 'PAID', 'DELIVERED', 364000, '[SAMPLE_DATA]', 3, '2026-07-12 14:10:00', '2026-07-15 10:30:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 4, 1, 300000, 300000), (v_order_id, 12, 2, 32000, 64000);

    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Đỗ Thanh Mai', '29 Pasteur, Q.3, TP.HCM', '0901234507', 'BANK_TRANSFER', 'PAID', 'DELIVERED', 500000, '[SAMPLE_DATA]', 4, '2026-07-19 16:40:00', '2026-07-21 15:00:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 18, 1, 300000, 300000), (v_order_id, 19, 2, 100000, 200000);

    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Bùi Minh Nhật', '104 Kim Mã, Hà Nội', '0901234508', 'VNPAY', 'PAID', 'DELIVERED', 494000, '[SAMPLE_DATA]', 5, '2026-07-26 20:05:00', '2026-07-28 18:00:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 14, 2, 200000, 400000), (v_order_id, 13, 2, 47000, 94000);

    -- ======================== THÁNG 08/2026 ========================
    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Ngô Hải Yến', '18 Võ Văn Tần, Q.3, TP.HCM', '0901234509', 'COD', 'PAID', 'DELIVERED', 255000, '[SAMPLE_DATA]', 2, '2026-08-03 11:00:00', '2026-08-06 09:45:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 16, 3, 85000, 255000);

    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Đặng Hữu Phước', '210 Xã Đàn, Hà Nội', '0901234510', 'VNPAY', 'PAID', 'DELIVERED', 2400000, '[SAMPLE_DATA]', 3, '2026-08-11 13:25:00', '2026-08-13 17:15:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 17, 1, 2300000, 2300000), (v_order_id, 19, 1, 100000, 100000);

    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Lý Thu Thảo', '63 Nguyễn Văn Linh, Đà Nẵng', '0901234511', 'MOMO', 'PAID', 'DELIVERED', 600000, '[SAMPLE_DATA]', 4, '2026-08-18 10:15:00', '2026-08-20 12:30:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 14, 3, 200000, 600000);

    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Trịnh Quang Vinh', '91 Phan Xích Long, TP.HCM', '0901234512', 'COD', 'PAID', 'DELIVERED', 426000, '[SAMPLE_DATA]', 5, '2026-08-25 17:50:00', '2026-08-28 11:20:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 18, 1, 300000, 300000), (v_order_id, 13, 2, 47000, 94000), (v_order_id, 12, 1, 32000, 32000);

    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Mai Phương Linh', '15 Láng Hạ, Hà Nội', '0901234513', 'COD', 'UNPAID', 'CANCELED', 300000, '[SAMPLE_DATA]', 2, '2026-08-29 14:00:00', '2026-08-29 15:00:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 4, 1, 300000, 300000);

    -- ======================== THÁNG 09/2026 ========================
    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Phan Anh Tuấn', '34 Điện Biên Phủ, TP.HCM', '0901234514', 'VNPAY', 'PAID', 'DELIVERED', 1300000, '[SAMPLE_DATA]', 3, '2026-09-04 09:40:00', '2026-09-06 16:00:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 15, 1, 1000000, 1000000), (v_order_id, 4, 1, 300000, 300000);

    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Cao Mỹ Dung', '82 Trần Hưng Đạo, Hà Nội', '0901234515', 'COD', 'PAID', 'DELIVERED', 485000, '[SAMPLE_DATA]', 4, '2026-09-10 15:20:00', '2026-09-13 10:15:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 19, 4, 100000, 400000), (v_order_id, 16, 1, 85000, 85000);

    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Dương Văn Khánh', '19 Lê Duẩn, Đà Nẵng', '0901234516', 'BANK_TRANSFER', 'PAID', 'DELIVERED', 700000, '[SAMPLE_DATA]', 5, '2026-09-18 11:10:00', '2026-09-20 14:40:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 18, 1, 300000, 300000), (v_order_id, 14, 2, 200000, 400000);

    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Tạ Bích Ngọc', '50 Cách Mạng Tháng 8, TP.HCM', '0901234517', 'MOMO', 'PAID', 'DELIVERED', 394000, '[SAMPLE_DATA]', 2, '2026-09-25 18:30:00', '2026-09-27 12:00:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 4, 1, 300000, 300000), (v_order_id, 13, 2, 47000, 94000);

    -- ======================== THÁNG 10/2026 (ĐỦ 4 TUẦN) ========================
    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Nguyễn Hữu Thành', '11 Nguyễn Trãi, Hà Nội', '0901234518', 'VNPAY', 'PAID', 'DELIVERED', 670000, '[SAMPLE_DATA]', 3, '2026-10-03 10:05:00', '2026-10-05 16:30:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 14, 2, 200000, 400000), (v_order_id, 16, 2, 85000, 170000), (v_order_id, 19, 1, 100000, 100000);

    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Lê Thị Hạnh', '72 Hoàng Diệu, Đà Nẵng', '0901234519', 'COD', 'PAID', 'DELIVERED', 600000, '[SAMPLE_DATA]', 4, '2026-10-10 14:25:00', '2026-10-12 09:50:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 18, 2, 300000, 600000);

    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Phạm Tuấn Kiệt', '205 Cộng Hòa, TP.HCM', '0901234520', 'VNPAY', 'PAID', 'DELIVERED', 1194000, '[SAMPLE_DATA]', 5, '2026-10-16 19:15:00', '2026-10-18 15:10:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 15, 1, 1000000, 1000000), (v_order_id, 19, 1, 100000, 100000), (v_order_id, 13, 2, 47000, 94000);

    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Võ Thanh Tâm', '44 Lý Thường Kiệt, Hà Nội', '0901234521', 'MOMO', 'PAID', 'DELIVERED', 470000, '[SAMPLE_DATA]', 2, '2026-10-23 11:45:00', '2026-10-25 14:00:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 16, 2, 85000, 170000), (v_order_id, 4, 1, 300000, 300000);

    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Trần Bảo Long', '99 Hai Bà Trưng, TP.HCM', '0901234522', 'COD', 'UNPAID', 'CANCELED', 200000, '[SAMPLE_DATA]', 3, '2026-10-29 16:30:00', '2026-10-29 18:00:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 14, 1, 200000, 200000);

    -- ======================== THÁNG 11/2026 (30 NGÀY QUA + CÁC TUẦN TRƯỚC) ========================
    -- Tuần 45/2026 (02/11 - 08/11)
    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Đoàn Minh Quân', '14 Trần Duy Hưng, Hà Nội', '0901234523', 'VNPAY', 'PAID', 'DELIVERED', 685000, '[SAMPLE_DATA]', 4, '2026-11-04 09:30:00', '2026-11-06 11:20:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 18, 1, 300000, 300000), (v_order_id, 19, 3, 100000, 300000), (v_order_id, 16, 1, 85000, 85000);

    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Nguyễn Thị Kim Chi', '67 Nguyễn Thị Minh Khai, TP.HCM', '0901234524', 'COD', 'PAID', 'DELIVERED', 494000, '[SAMPLE_DATA]', 5, '2026-11-07 15:10:00', '2026-11-09 10:00:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 14, 2, 200000, 400000), (v_order_id, 13, 2, 47000, 94000);

    -- Tuần 46/2026 (09/11 - 15/11)
    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Lê Hoàng Nam', '33 Bà Triệu, Hà Nội', '0901234525', 'MOMO', 'PAID', 'DELIVERED', 1300000, '[SAMPLE_DATA]', 2, '2026-11-10 11:20:00', '2026-11-12 16:45:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 15, 1, 1000000, 1000000), (v_order_id, 4, 1, 300000, 300000);

    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Trần Ngọc Ánh', '150 Võ Thị Sáu, TP.HCM', '0901234526', 'VNPAY', 'PAID', 'DELIVERED', 570000, '[SAMPLE_DATA]', 3, '2026-11-12 17:40:00', '2026-11-14 13:15:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 19, 4, 100000, 400000), (v_order_id, 16, 2, 85000, 170000);

    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Phạm Gia Bảo', '22 Bạch Đằng, Đà Nẵng', '0901234527', 'COD', 'PAID', 'DELIVERED', 364000, '[SAMPLE_DATA]', 4, '2026-11-14 20:00:00', '2026-11-17 09:30:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 18, 1, 300000, 300000), (v_order_id, 12, 2, 32000, 64000);

    -- Tuần 47/2026 (16/11 - 22/11)
    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Vũ Minh Đức', '58 Thái Hà, Hà Nội', '0901234528', 'BANK_TRANSFER', 'PAID', 'DELIVERED', 800000, '[SAMPLE_DATA]', 5, '2026-11-17 10:15:00', '2026-11-19 14:20:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 14, 2, 200000, 400000), (v_order_id, 19, 4, 100000, 400000);

    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Đỗ Phương Uyên', '88 Nam Kỳ Khởi Nghĩa, TP.HCM', '0901234529', 'VNPAY', 'PAID', 'DELIVERED', 2470000, '[SAMPLE_DATA]', 2, '2026-11-19 14:50:00', '2026-11-21 11:10:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 17, 1, 2300000, 2300000), (v_order_id, 16, 2, 85000, 170000);

    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Bùi Tiến Dũng', '120 Nguyễn Văn Cừ, Hà Nội', '0901234530', 'COD', 'UNPAID', 'CANCELED', 300000, '[SAMPLE_DATA]', 3, '2026-11-21 16:00:00', '2026-11-21 17:30:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 4, 1, 300000, 300000);

    -- Tuần 48/2026 (23/11 - 29/11 - Tuần trước)
    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Nguyễn Khánh Linh', '71 Lê Lợi, Q.1, TP.HCM', '0901234531', 'VNPAY', 'PAID', 'DELIVERED', 900000, '[SAMPLE_DATA]', 4, '2026-11-24 09:10:00', '2026-11-26 15:00:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 18, 2, 300000, 600000), (v_order_id, 19, 3, 100000, 300000);

    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Hoàng Nhật Minh', '19 Phạm Ngọc Thạch, Hà Nội', '0901234532', 'COD', 'PAID', 'DELIVERED', 541000, '[SAMPLE_DATA]', 5, '2026-11-26 13:35:00', '2026-11-28 10:25:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 14, 2, 200000, 400000), (v_order_id, 13, 3, 47000, 141000);

    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Trần Gia Hân', '40 Nguyễn Đình Chiểu, TP.HCM', '0901234533', 'MOMO', 'PAID', 'DELIVERED', 1170000, '[SAMPLE_DATA]', 2, '2026-11-28 18:20:00', '2026-11-30 11:00:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 15, 1, 1000000, 1000000), (v_order_id, 16, 2, 85000, 170000);

    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Lê Minh Trí', '55 Trần Quốc Toản, Đà Nẵng', '0901234534', 'VNPAY', 'PAID', 'SHIPPING', 464000, '[SAMPLE_DATA]', 3, '2026-11-29 20:10:00', '2026-11-30 09:00:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 4, 1, 300000, 300000), (v_order_id, 19, 1, 100000, 100000), (v_order_id, 12, 2, 32000, 64000);

    -- ======================== THÁNG 12/2026 (TUẦN NÀY: 30/11 - 05/12) ========================
    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Phạm Thảo Vy', '16 Lý Tự Trọng, Q.1, TP.HCM', '0901234535', 'VNPAY', 'PAID', 'DELIVERED', 800000, '[SAMPLE_DATA]', 4, '2026-11-30 10:45:00', '2026-12-02 15:20:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 18, 2, 300000, 600000), (v_order_id, 14, 1, 200000, 200000);

    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Ngô Quốc Bảo', '92 Chùa Bộc, Hà Nội', '0901234536', 'COD', 'PAID', 'DELIVERED', 670000, '[SAMPLE_DATA]', 5, '2026-12-01 14:15:00', '2026-12-03 11:00:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 19, 5, 100000, 500000), (v_order_id, 16, 2, 85000, 170000);

    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Đặng Thu Trang', '31 Nguyễn Huệ, TP.HCM', '0901234537', 'MOMO', 'PAID', 'DELIVERED', 1394000, '[SAMPLE_DATA]', 2, '2026-12-02 16:30:00', '2026-12-04 10:15:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 15, 1, 1000000, 1000000), (v_order_id, 4, 1, 300000, 300000), (v_order_id, 13, 2, 47000, 94000);

    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Võ Minh Khoa', '75 Lê Lợi, Đà Nẵng', '0901234538', 'VNPAY', 'PAID', 'PROCESSING', 700000, '[SAMPLE_DATA]', 3, '2026-12-03 19:00:00', '2026-12-04 08:30:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 14, 2, 200000, 400000), (v_order_id, 18, 1, 300000, 300000);

    INSERT INTO orders (receiver_name, receiver_address, receiver_phone, payment_method, payment_status, status, total_price, note, user_id, created_at, updated_at)
    VALUES ('Bùi Ngọc Anh', '18 Tôn Đức Thắng, Hà Nội', '0901234539', 'BANK_TRANSFER', 'PAID', 'DELIVERED', 535000, '[SAMPLE_DATA]', 4, '2026-12-04 11:20:00', '2026-12-05 09:45:00');
    SET v_order_id = LAST_INSERT_ID();
    INSERT INTO order_details (order_id, book_id, quantity, price, subtotal) VALUES (v_order_id, 19, 3, 100000, 300000), (v_order_id, 16, 2, 85000, 170000), (v_order_id, 12, 2, 32000, 64000);
    UPDATE orders SET total_price = 534000 WHERE id = v_order_id;

END$$
DELIMITER ;

CALL seed_revenue_sample_orders();
DROP PROCEDURE IF EXISTS seed_revenue_sample_orders;
