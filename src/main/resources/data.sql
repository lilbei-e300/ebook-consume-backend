-- Xóa dữ liệu cũ (nếu cần)
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE system_logs;
TRUNCATE TABLE support_tickets;
TRUNCATE TABLE messages;
TRUNCATE TABLE reviews;
TRUNCATE TABLE transport_updates;
TRUNCATE TABLE order_items;
TRUNCATE TABLE orders;
TRUNCATE TABLE product_images;
TRUNCATE TABLE products;
TRUNCATE TABLE transporters;
TRUNCATE TABLE farmers;
TRUNCATE TABLE users;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. Thêm Users
INSERT INTO users (username, password_hash, email, full_name, phone, address, role, created_at, updated_at) VALUES
-- Admin
('admin', '$2y$10$P//QUZDEQvFc2bQISPCwnuwa5FMOdF2MF09ZOZdmPKcwzutOD.kfC', 'admin@example.com', 'Admin User', '0901234567', 'Hà Nội', 'admin', NOW(), NOW()),

-- Consumers (Người tiêu dùng)
('consumer1', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', 'consumer1@example.com', 'Nguyễn Văn A', '0912345678', 'Số 10, Đường Lê Lợi, Quận 1, TP.HCM', 'consumer', NOW(), NOW()),
('consumer2', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', 'consumer2@example.com', 'Trần Thị B', '0923456789', 'Số 20, Đường Nguyễn Huệ, Quận 1, TP.HCM', 'consumer', NOW(), NOW()),
('consumer3', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', 'consumer3@example.com', 'Lê Văn C', '0934567890', 'Số 30, Đường Trần Hưng Đạo, Quận 5, TP.HCM', 'consumer', NOW(), NOW()),

-- Farmers (Nông dân)
('farmer1', '$2y$10$P//QUZDEQvFc2bQISPCwnuwa5FMOdF2MF09ZOZdmPKcwzutOD.kfC', 'farmer1@example.com', 'Phạm Văn D', '0945678901', 'Xã An Phú, Huyện Củ Chi, TP.HCM', 'farmer', NOW(), NOW()),
('farmer2', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', 'farmer2@example.com', 'Hoàng Thị E', '0956789012', 'Xã Tân Thông Hội, Huyện Củ Chi, TP.HCM', 'farmer', NOW(), NOW()),
('farmer3', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', 'farmer3@example.com', 'Vũ Văn F', '0967890123', 'Xã Phú Mỹ Hưng, Huyện Củ Chi, TP.HCM', 'farmer', NOW(), NOW()),

-- Transporters (Đơn vị vận chuyển)
('transporter1', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', 'transporter1@example.com', 'Công ty Vận chuyển Nhanh', '0978901234', 'Quận 2, TP.HCM', 'transporter', NOW(), NOW()),
('transporter2', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', 'transporter2@example.com', 'Công ty Giao hàng Tiết kiệm', '0989012345', 'Quận 7, TP.HCM', 'transporter', NOW(), NOW());

-- 2. Thêm Farmers
INSERT INTO farmers (farmer_id, farm_name, farm_address, certification, bio) VALUES
(4, 'Trang trại Organic Phú Mỹ', 'Xã An Phú, Huyện Củ Chi, TP.HCM', 'VietGAP, Organic', 'Chuyên canh tác rau củ hữu cơ với hơn 10 năm kinh nghiệm. Không sử dụng thuốc trừ sâu và phân bón hóa học.'),
(5, 'Vườn Trái cây Hoàng Gia', 'Xã Tân Thông Hội, Huyện Củ Chi, TP.HCM', 'VietGAP', 'Vườn trái cây với nhiều loại trái cây nhiệt đới như xoài, sầu riêng, chôm chôm. Canh tác theo tiêu chuẩn VietGAP.'),
(6, 'Nông trại Vũ Phát', 'Xã Phú Mỹ Hưng, Huyện Củ Chi, TP.HCM', 'GlobalGAP', 'Chuyên sản xuất rau thủy canh và rau ăn lá các loại. Áp dụng công nghệ cao trong sản xuất nông nghiệp.');

-- 3. Thêm Transporters
INSERT INTO transporters (transporter_id, company_name, contact_info, status) VALUES
(7, 'Công ty Vận chuyển Nhanh', 'Hotline: 1900 1234, Email: contact@nhanh.com', 'ACTIVE'),
(8, 'Công ty Giao hàng Tiết kiệm', 'Hotline: 1900 5678, Email: contact@tietkiem.com', 'ACTIVE');

-- 4. Thêm Products
INSERT INTO products (farmer_id, name, description, price, stock, category, origin_info, qr_code, status, created_at, updated_at) VALUES
(4, 'Cải thìa hữu cơ', 'Cải thìa tươi ngon, trồng theo phương pháp hữu cơ, không thuốc trừ sâu', 15000.00, 100, 'Rau củ', 'Trồng tại Củ Chi, TP.HCM. Thu hoạch: 25-30 ngày sau khi gieo hạt', 'QR001', 'approved', NOW(), NOW()),
(4, 'Cà rốt hữu cơ', 'Cà rốt tươi ngon, giòn ngọt, trồng theo phương pháp hữu cơ', 20000.00, 80, 'Rau củ', 'Trồng tại Củ Chi, TP.HCM. Thu hoạch: 90-120 ngày sau khi gieo hạt', 'QR002', 'approved', NOW(), NOW()),
(4, 'Xà lách lô lô xanh', 'Xà lách lô lô xanh tươi mát, không thuốc trừ sâu', 12000.00, 120, 'Rau củ', 'Trồng tại Củ Chi, TP.HCM. Thu hoạch: 40-45 ngày sau khi gieo hạt', 'QR003', 'approved', NOW(), NOW()),
(5, 'Xoài cát Hòa Lộc', 'Xoài cát Hòa Lộc thơm ngon, ngọt đậm đà', 60000.00, 50, 'Trái cây', 'Trồng tại Củ Chi, TP.HCM. Thu hoạch theo mùa từ tháng 4 đến tháng 6', 'QR004', 'approved', NOW(), NOW()),
(5, 'Sầu riêng Ri6', 'Sầu riêng Ri6 thơm ngon, múi dày, hạt lép', 120000.00, 30, 'Trái cây', 'Trồng tại Củ Chi, TP.HCM. Thu hoạch theo mùa từ tháng 5 đến tháng 8', 'QR005', 'approved', NOW(), NOW()),
(6, 'Rau muống thủy canh', 'Rau muống thủy canh tươi ngon, an toàn', 10000.00, 150, 'Rau củ', 'Trồng tại Củ Chi, TP.HCM. Thu hoạch: 25-30 ngày sau khi gieo hạt', 'QR006', 'approved', NOW(), NOW()),
(6, 'Cải ngọt thủy canh', 'Cải ngọt thủy canh tươi ngon, an toàn', 12000.00, 130, 'Rau củ', 'Trồng tại Củ Chi, TP.HCM. Thu hoạch: 30-35 ngày sau khi gieo hạt', 'QR007', 'approved', NOW(), NOW());

-- 5. Thêm Product_Images
INSERT INTO product_images (product_id, image_url, uploaded_at) VALUES
(1, 'https://example.com/images/cai-thia-1.jpg', NOW()),
(1, 'https://example.com/images/cai-thia-2.jpg', NOW()),
(2, 'https://example.com/images/ca-rot-1.jpg', NOW()),
(2, 'https://example.com/images/ca-rot-2.jpg', NOW()),
(3, 'https://example.com/images/xa-lach-1.jpg', NOW()),
(4, 'https://example.com/images/xoai-1.jpg', NOW()),
(4, 'https://example.com/images/xoai-2.jpg', NOW()),
(5, 'https://example.com/images/sau-rieng-1.jpg', NOW()),
(6, 'https://example.com/images/rau-muong-1.jpg', NOW()),
(7, 'https://example.com/images/cai-ngot-1.jpg', NOW());

-- 6. Thêm Orders
INSERT INTO orders (consumer_id, farmer_id, transporter_id, total_amount, status, shipping_address, phone, created_at, updated_at) VALUES
(1, 4, 7, 45000.00, 'delivered', 'Số 10, Đường Lê Lợi, Quận 1, TP.HCM', '0912345678', NOW() - INTERVAL 10 DAY, NOW() - INTERVAL 8 DAY),
(2, 5, 7, 180000.00, 'delivered', 'Số 20, Đường Nguyễn Huệ, Quận 1, TP.HCM', '0923456789', NOW() - INTERVAL 8 DAY, NOW() - INTERVAL 6 DAY),
(3, 6, 8, 34000.00, 'delivered', 'Số 30, Đường Trần Hưng Đạo, Quận 5, TP.HCM', '0934567890', NOW() - INTERVAL 7 DAY, NOW() - INTERVAL 5 DAY),
(1, 5, 8, 120000.00, 'shipping', 'Số 10, Đường Lê Lợi, Quận 1, TP.HCM', '0912345678', NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 2 DAY),
(2, 4, 7, 32000.00, 'confirmed', 'Số 20, Đường Nguyễn Huệ, Quận 1, TP.HCM', '0923456789', NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 DAY),
(3, 6, NULL, 22000.00, 'pending', 'Số 30, Đường Trần Hưng Đạo, Quận 5, TP.HCM', '0934567890', NOW(), NOW());

-- 7. Thêm Order_Items
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(1, 1, 1, 15000.00),
(1, 2, 1, 20000.00),
(1, 3, 1, 10000.00),
(2, 4, 1, 60000.00),
(2, 5, 1, 120000.00),
(3, 6, 2, 10000.00),
(3, 7, 1, 12000.00),
(4, 5, 1, 120000.00),
(5, 1, 1, 15000.00),
(5, 3, 1, 12000.00),
(5, 2, 1, 5000.00),
(6, 6, 1, 10000.00),
(6, 7, 1, 12000.00);

-- 8. Thêm Transport_Updates
INSERT INTO transport_updates (order_id, transporter_id, status, update_time, issue_description, issue_images) VALUES
(1, 7, 'shipping', NOW() - INTERVAL 9 DAY, NULL, NULL),
(1, 7, 'delivered', NOW() - INTERVAL 8 DAY, NULL, NULL),
(2, 7, 'shipping', NOW() - INTERVAL 7 DAY, NULL, NULL),
(2, 7, 'delivered', NOW() - INTERVAL 6 DAY, NULL, NULL),
(3, 8, 'shipping', NOW() - INTERVAL 6 DAY, NULL, NULL),
(3, 8, 'delivered', NOW() - INTERVAL 5 DAY, NULL, NULL),
(4, 8, 'shipping', NOW() - INTERVAL 2 DAY, NULL, NULL);

-- 9. Thêm Reviews
INSERT INTO reviews (consumer_id, product_id, order_id, rating, comment, created_at, updated_at) VALUES
(1, 1, 1, 5, 'Cải thìa rất tươi và ngon, sẽ mua lại!', NOW() - INTERVAL 7 DAY, NOW() - INTERVAL 7 DAY),
(1, 2, 1, 4, 'Cà rốt ngọt và giòn, nhưng hơi nhỏ.', NOW() - INTERVAL 7 DAY, NOW() - INTERVAL 7 DAY),
(2, 4, 2, 5, 'Xoài ngọt và thơm, rất ngon!', NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 5 DAY),
(2, 5, 2, 5, 'Sầu riêng thơm ngon, múi dày và hạt lép.', NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 5 DAY),
(3, 6, 3, 4, 'Rau muống tươi ngon, nhưng hơi ít.', NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 4 DAY);

-- 10. Thêm Messages
INSERT INTO messages (sender_id, receiver_id, order_id, content, sent_at, is_read) VALUES
(1, 4, 1, 'Chào bạn, tôi muốn hỏi về thời gian giao hàng?', NOW() - INTERVAL 11 DAY, true),
(4, 1, 1, 'Chào bạn, đơn hàng sẽ được giao trong 1-2 ngày tới.', NOW() - INTERVAL 11 DAY, true),
(2, 5, 2, 'Xin chào, tôi muốn đổi địa chỉ giao hàng được không?', NOW() - INTERVAL 9 DAY, true),
(5, 2, 2, 'Chào bạn, bạn vui lòng cung cấp địa chỉ mới nhé.', NOW() - INTERVAL 9 DAY, true),
(3, 6, 3, 'Chào bạn, tôi muốn hỏi về cách bảo quản rau muống?', NOW() - INTERVAL 8 DAY, true),
(6, 3, 3, 'Chào bạn, bạn nên bảo quản trong tủ lạnh và sử dụng trong vòng 3-4 ngày.', NOW() - INTERVAL 8 DAY, true),
(1, 5, 4, 'Chào bạn, khi nào sầu riêng sẽ được giao?', NOW() - INTERVAL 3 DAY, true),
(5, 1, 4, 'Chào bạn, đơn hàng đã được giao cho đơn vị vận chuyển, dự kiến 1-2 ngày sẽ đến.', NOW() - INTERVAL 3 DAY, false);

-- 11. Thêm Support_Tickets
INSERT INTO support_tickets (user_id, subject, content, status, created_at, updated_at, resolved_at, type, priority_level) VALUES 
(1, 'Không nhận được đơn hàng', 'Tôi đã đặt hàng 3 ngày trước nhưng vẫn chưa nhận được.', 'RESOLVED', NOW() - INTERVAL 15 DAY, NOW() - INTERVAL 15 DAY, NOW() - INTERVAL 14 DAY, 'COMPLAINT', 2),
(2, 'Sản phẩm bị hư hỏng', 'Tôi nhận được sầu riêng bị dập, không thể sử dụng.', 'RESOLVED', NOW() - INTERVAL 10 DAY, NOW() - INTERVAL 10 DAY, NOW() - INTERVAL 9 DAY, 'COMPLAINT', 2),
(3, 'Không thể thanh toán', 'Tôi không thể thanh toán đơn hàng bằng thẻ tín dụng.', 'IN_PROGRESS', NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 2 DAY, NULL, 'TECHNICAL_ISSUE', 1),
(1, 'Yêu cầu hoàn tiền', 'Tôi muốn hoàn tiền cho đơn hàng vừa đặt.', 'PENDING', NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 DAY, NULL, 'QUESTION', 3);

-- 12. Thêm System_Logs
INSERT INTO system_logs (user_id, action, details, logged_at) VALUES
(1, 'LOGIN', 'Đăng nhập thành công', NOW() - INTERVAL 20 DAY),
(1, 'ORDER_CREATED', 'Tạo đơn hàng mới #1', NOW() - INTERVAL 10 DAY),
(2, 'LOGIN', 'Đăng nhập thành công', NOW() - INTERVAL 15 DAY),
(2, 'ORDER_CREATED', 'Tạo đơn hàng mới #2', NOW() - INTERVAL 8 DAY),
(3, 'LOGIN', 'Đăng nhập thành công', NOW() - INTERVAL 12 DAY),
(3, 'ORDER_CREATED', 'Tạo đơn hàng mới #3', NOW() - INTERVAL 7 DAY),
(4, 'LOGIN', 'Đăng nhập thành công', NOW() - INTERVAL 11 DAY),
(4, 'PRODUCT_UPDATED', 'Cập nhật sản phẩm #1', NOW() - INTERVAL 5 DAY),
(5, 'LOGIN', 'Đăng nhập thành công', NOW() - INTERVAL 9 DAY),
(5, 'PRODUCT_UPDATED', 'Cập nhật sản phẩm #4', NOW() - INTERVAL 4 DAY); 