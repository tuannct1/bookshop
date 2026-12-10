-- ==============================================================================
-- SQL Script: Dữ liệu sách phong phú cho dự án Bookshop
-- ==============================================================================

-- 1. Thêm danh mục
INSERT IGNORE INTO categories (id, name, description, created_at, updated_at) VALUES
(1, 'Văn học Trong Nước', 'Các tác phẩm văn học của tác giả Việt Nam', NOW(), NOW()),
(2, 'Văn học Nước Ngoài', 'Các tác phẩm văn học kinh điển thế giới', NOW(), NOW()),
(3, 'Khoa học - Viễn tưởng', 'Sách khám phá khoa học và viễn tưởng', NOW(), NOW()),
(4, 'Kinh tế - Kỹ năng', 'Sách kinh doanh kỹ năng sống và phát triển bản thân', NOW(), NOW()),
(5, 'Công nghệ Thông tin', 'Sách lập trình công nghệ và kỹ thuật phần mềm', NOW(), NOW());

-- 2. Thêm nhà xuất bản
INSERT IGNORE INTO publishers (id, name, created_at, updated_at) VALUES
(1, 'NXB Trẻ', NOW(), NOW()),
(2, 'NXB Kim Đồng', NOW(), NOW()),
(3, 'NXB Nhã Nam', NOW(), NOW()),
(4, 'NXB Văn Học', NOW(), NOW()),
(5, 'NXB Thế Giới', NOW(), NOW()),
(6, 'NXB Dân Trí', NOW(), NOW()),
(7, 'NXB Bách Khoa', NOW(), NOW());

-- 3. Thêm tác giả
INSERT IGNORE INTO authors (id, name, created_at, updated_at) VALUES
(1, 'Nguyễn Nhật Ánh', NOW(), NOW()),
(2, 'Tô Hoài', NOW(), NOW()),
(3, 'Vũ Trọng Phụng', NOW(), NOW()),
(4, 'Nam Cao', NOW(), NOW()),
(5, 'Nguyễn Ngọc Tư', NOW(), NOW()),
(6, 'J.K. Rowling', NOW(), NOW()),
(7, 'Paulo Coelho', NOW(), NOW()),
(8, 'Antoine de Saint-Exupéry', NOW(), NOW()),
(9, 'Haruki Murakami', NOW(), NOW()),
(10, 'Stephen Hawking', NOW(), NOW()),
(11, 'Carl Sagan', NOW(), NOW()),
(12, 'Lưu Từ Hân', NOW(), NOW()),
(13, 'Dale Carnegie', NOW(), NOW()),
(14, 'James Clear', NOW(), NOW()),
(15, 'Robert Kiyosaki', NOW(), NOW()),
(16, 'Robert C. Martin', NOW(), NOW()),
(17, 'Craig Walls', NOW(), NOW());
