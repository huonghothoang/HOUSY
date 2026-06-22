USE master;
GO

IF EXISTS (SELECT name FROM sys.databases WHERE name = N'HOUSY')
BEGIN
    ALTER DATABASE HOUSY SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE HOUSY;
END
GO

CREATE DATABASE HOUSY;
GO

USE HOUSY;
GO

CREATE TABLE Roles (
                       role_id INT PRIMARY KEY,
                       role_name NVARCHAR(50) NOT NULL
);

CREATE TABLE Tags (
                      tag_id   INT IDENTITY(1,1) PRIMARY KEY,
                      tag_name NVARCHAR(255) NOT NULL
);

CREATE TABLE Houses (
                        house_id    INT IDENTITY(1,1) PRIMARY KEY,
                        house_name  NVARCHAR(255) NOT NULL,
                        invite_code NVARCHAR(255) UNIQUE
);

CREATE TABLE Users (
                       user_id   INT IDENTITY(1,1) PRIMARY KEY,
                       username  NVARCHAR(50) UNIQUE NOT NULL,
                       password  NVARCHAR(255) NOT NULL,
                       full_name NVARCHAR(100),
                       role_id   INT CONSTRAINT fk_Roles_role_id_Users FOREIGN KEY REFERENCES Roles(role_id),
                       title     NVARCHAR(255),
                       age       INT,
                       email     NVARCHAR(100),
                       phone     NVARCHAR(20),
                       avatar    NVARCHAR(255),
                       caption   NVARCHAR(255),
                       tag_id    INT CONSTRAINT fk_Tags_tag_id_Users FOREIGN KEY REFERENCES Tags(tag_id),
                       house_id  INT CONSTRAINT fk_Houses_house_id_Users FOREIGN KEY REFERENCES Houses(house_id) ON DELETE CASCADE
);

CREATE TABLE Rooms (
                       room_id   INT IDENTITY(1,1) PRIMARY KEY,
                       house_id  INT CONSTRAINT fk_Houses_house_id_Rooms FOREIGN KEY REFERENCES Houses(house_id) ON DELETE NO ACTION,
                       room_name NVARCHAR(255) NOT NULL,
                       location  NVARCHAR(255),
                       tag_id    INT CONSTRAINT fk_Tags_tag_id_Rooms FOREIGN KEY REFERENCES Tags(tag_id),
                       Manager   INT CONSTRAINT fk_Users_user_id_Rooms FOREIGN KEY REFERENCES Users(user_id) ON DELETE NO ACTION
);

CREATE TABLE Devices (
                         device_id   INT IDENTITY(1,1) PRIMARY KEY,
                         house_id    INT CONSTRAINT fk_Houses_house_id_Devices FOREIGN KEY REFERENCES Houses(house_id) ON DELETE CASCADE,
                         device_name NVARCHAR(255) NOT NULL,
                         device_type NVARCHAR(255),
                         location    INT,
                         owner       NVARCHAR(255),
                         tag_id      INT CONSTRAINT fk_Tags_tag_id_Devices FOREIGN KEY REFERENCES Tags(tag_id),
                         value       DECIMAL(18, 2)
);

CREATE TABLE Chores (
                        chore_id    INT IDENTITY(1,1) PRIMARY KEY,
                        tag_id      INT CONSTRAINT fk_Tags_tag_id_Chores FOREIGN KEY REFERENCES Tags(tag_id),
                        chore_name  NVARCHAR(255) NOT NULL,
                        location    NVARCHAR(255),
                        deliver_id  INT CONSTRAINT fk_Users_deliver_id_Chores FOREIGN KEY REFERENCES Users(user_id) ON DELETE NO ACTION,
                        receiver_id INT CONSTRAINT fk_Users_receiver_id_Chores FOREIGN KEY REFERENCES Users(user_id) ON DELETE NO ACTION,
                        start_at    DATETIME,
                        finish_at   DATETIME,
                        status      NVARCHAR(50)
);

CREATE TABLE Notes (
                       note_id      INT IDENTITY(1,1) PRIMARY KEY,
                       tag_id       INT CONSTRAINT fk_Tags_tag_id_Notes FOREIGN KEY REFERENCES Tags(tag_id),
                       user_id      INT CONSTRAINT fk_Users_user_id_Notes FOREIGN KEY REFERENCES Users(user_id) ON DELETE CASCADE,
                       note_content NVARCHAR(255) NOT NULL,
                       send_at      DATETIME DEFAULT GETDATE(),
                       description  NVARCHAR(255)
);

CREATE TABLE Balances (
                          balance_id INT IDENTITY(1,1) PRIMARY KEY,
                          house_id   INT CONSTRAINT fk_Houses_house_id_Balances FOREIGN KEY REFERENCES Houses(house_id) ON DELETE CASCADE,
                          amount     DECIMAL(18, 2) DEFAULT 0
);

CREATE TABLE Ledgers (
                         ledger_id   INT IDENTITY(1,1) PRIMARY KEY,
                         balance_id  INT CONSTRAINT fk_Balances_balance_id_Ledgers FOREIGN KEY REFERENCES Balances(balance_id) ON DELETE CASCADE,
                         ledger_name NVARCHAR(255) NOT NULL,
                         time        DATETIME DEFAULT GETDATE(),
                         tag_id      INT CONSTRAINT fk_Tags_tag_id_Ledgers FOREIGN KEY REFERENCES Tags(tag_id),
                         amount      DECIMAL(18, 2) NOT NULL
);
GO

CREATE TRIGGER trg_AfterDeleteUser_Cleanup
    ON Users
    AFTER DELETE
AS
BEGIN
    SET NOCOUNT ON;
UPDATE Chores SET receiver_id = NULL WHERE receiver_id IN (SELECT user_id FROM deleted);
UPDATE Chores SET deliver_id = NULL WHERE deliver_id IN (SELECT user_id FROM deleted);
UPDATE Rooms SET Manager = NULL WHERE Manager IN (SELECT user_id FROM deleted);
END;
GO



INSERT INTO Roles (role_id, role_name) VALUES
(1, N'Chủ hộ'),
(2, N'Thành viên');
GO

INSERT INTO Tags (tag_name) VALUES
(N'Vệ sinh'),
(N'Quan hệ'),
(N'Sắm sửa'),
(N'Sửa chữa'),
(N'Nấu nướng'),
(N'Hoạt động tốt'),
(N'Cần sửa chữa'),
(N'Hỏng'),
(N'Lương'),
(N'Thưởng'),
(N'Kinh doanh'),
(N'Quà tặng'),
(N'Tiền chợ'),
(N'Tiền học'),
(N'Điện nước'),
(N'Giải trí'),
(N'Ở nhà'),
(N'Đi làm'),
(N'Đi học'),
(N'Đi chợ'),
(N'Đi vắng'),
(N'Đang ngủ'),
(N'Thông báo chung'),
(N'Thực phẩm & Ăn uống'),
(N'Sửa chữa & Bảo trì'),
(N'Vui chơi & Giải trí'),
(N'Khẩn cấp'),
(N'Khác');
GO

SELECT * FROM Roles;
SELECT * FROM Tags;
GO


INSERT INTO Houses (house_name, invite_code) VALUES
                                                 (N'Nhà số 42 Ngõ 180 Hoàng Quốc Việt', N'HQV180'),
                                                 (N'Căn hộ 1205 Tòa CH2 KĐT Ciputra', N'CIP120'),
                                                 (N'Nhà số 15 Đường Số 4 KĐT Phú Mỹ Hưng', N'PMH015');
GO

INSERT INTO Users (username, password, full_name, role_id, title, age, email, phone, avatar, caption, tag_id, house_id) VALUES
                                                                                                                            (N'minhnguyen', N'123', N'Nguyễn Quang Minh', 1, N'Bố', 42, N'minh.nguyen@gmail.com', N'0913234567', N'👨', N'Trách nhiệm và yêu thương', 18, 1),
                                                                                                                            (N'thanhhang', N'123', N'Phạm Thị Thanh Hằng', 2, N'Mẹ', 39, N'hang.pham@gmail.com', N'0988765432', N'👩', N'Giữ lửa cho tổ ấm', 17, 1),
                                                                                                                            (N'ducmanh', N'123', N'Nguyễn Đức Mạnh', 2, N'Con trai lớn', 16, N'manh.nd@gmail.com', N'0866554433', N'👦', N'Tập trung học hành', 19, 1),
                                                                                                                            (N'linhchi', N'123', N'Nguyễn Linh Chi', 2, N'Con gái út', 10, N'chi.nl@gmail.com', N'0355443322', N'👧', N'Chăm ngoan học giỏi', 19, 1),

                                                                                                                            (N'robertbr', N'123', N'Robert Brown', 1, N'Father', 45, N'robert.brown@yahoo.com', N'0904123456', N'👨', N'Hard work pays off', 18, 2),
                                                                                                                            (N'thuylinh', N'123', N'Trần Thủy Linh', 2, N'Mother', 40, N'linh.tran@gmail.com', N'0912987654', N'👩', N'Love my family', 17, 2),
                                                                                                                            (N'kevinbr', N'123', N'Kevin Brown', 2, N'Son', 14, N'kevin.brown@student.edu', N'0833112233', N'👦', N'Gaming and soccer', 19, 2),
                                                                                                                            (N'amybrown', N'123', N'Amy Brown', 2, N'Daughter', 8, N'amy.brown@student.edu', N'0855223344', N'👧', N'Be happy always', 19, 2),

                                                                                                                            (N'hoangle', N'123', N'Lê Minh Hoàng', 1, N'Chồng', 30, N'hoang.le@gmail.com', N'0966445566', N'👨', N'Xây dựng tương lai', 18, 3),
                                                                                                                            (N'ngocmai', N'123', N'Vũ Ngọc Mai', 2, N'Vợ', 28, N'mai.vu@gmail.com', N'0977112233', N'👩', N'Từng bước hoàn thiện', 17, 3);
GO

INSERT INTO Rooms (house_id, room_name, location, tag_id, Manager) VALUES
                                                                       (1, N'Phòng khách tầng 1', N'Tầng 1', 6, 1),
                                                                       (1, N'Phòng bếp', N'Tầng 1 phía sau', 6, 2),
                                                                       (1, N'Phòng ngủ master', N'Tầng 2 phía trước', 6, 1),
                                                                       (1, N'Phòng ngủ con trai', N'Tầng 2 phía sau', 6, 3),
                                                                       (1, N'Phòng ngủ con gái', N'Tầng 3 phía trước', 6, 4),
                                                                       (1, N'Phòng thờ và sân phơi', N'Tầng 4', 6, 2),

                                                                       (2, N'Living Room', N'Gần cửa ra vào', 6, 5),
                                                                       (2, N'Kitchen Area', N'Cạnh ban công phụ', 6, 6),
                                                                       (2, N'Master Bedroom', N'Cuối hành lang bên trái', 6, 5),
                                                                       (2, N'Kids Bedroom', N'Đối diện phòng master', 6, 6),

                                                                       (3, N'Phòng khách liền bếp', N'Tầng 1', 6, 9),
                                                                       (3, N'Phòng ngủ chính', N'Tầng 2', 6, 10),
                                                                       (3, N'Phòng làm việc', N'Tầng 2 phía sau', 6, 9),
                                                                       (3, N'Sân thượng', N'Tầng 3', 6, 10);
GO

INSERT INTO Devices (house_id, device_name, device_type, location, owner, tag_id, value) VALUES
                                                                                             (1, N'Tivi Sony 65 inch OLED', N'Điện tử', 1, N'Cả nhà', 6, 32000000.00),
                                                                                             (1, N'Tủ lạnh Panasonic Inverter 550L', N'Gia dụng', 2, N'Mẹ', 6, 24500000.00),
                                                                                             (1, N'Máy rửa bát Bosch Series 6', N'Gia dụng', 2, N'Mẹ', 6, 18200000.00),
                                                                                             (1, N'Điều hòa Daikin 12000BTU', N'Điện lạnh', 3, N'Bố Mẹ', 7, 13500000.00),
                                                                                             (1, N'Máy giặt LG lồng ngang 10kg', N'Gia dụng', 6, N'Mẹ', 6, 11200000.00),
                                                                                             (1, N'Bình nóng lạnh Ariston 30L', N'Điện tắm', 3, N'Cả nhà', 6, 38000000.00),
                                                                                             (1, N'Máy lọc nước Kangaroo Macca', N'Gia dụng', 2, N'Cả nhà', 8, 6500000.00),
                                                                                             (1, N'Laptop Asus ROG Strix', N'Máy tính', 4, N'Con trai', 6, 28000000.00),
                                                                                             (1, N'Đèn chùm phòng khách', N'Chiếu sáng', 1, N'Bố', 6, 7500000.00),
                                                                                             (1, N'Lò vi sóng Sharp Inverter', N'Gia dụng', 2, N'Mẹ', 6, 3400000.00),

                                                                                             (2, N'Samsung Smart TV 55 inch', N'Electronics', 7, N'Family', 6, 15500000.00),
                                                                                             (2, N'Hitachi Refrigerator 400L', N'Appliance', 8, N'Mother', 6, 19800000.00),
                                                                                             (2, N'Electrolux Washing Machine', N'Appliance', 8, N'Mother', 7, 9500000.00),
                                                                                             (2, N'Panasonic Air Conditioner', N'Climate', 9, N'Parents', 6, 12000000.00),
                                                                                             (2, N'Dell XPS 13 Laptop', N'Computer', 9, N'Father', 6, 31000000.00),
                                                                                             (2, N'iPad Air 5', N'Tablet', 10, N'Kids', 6, 14500000.00),
                                                                                             (2, N'PlayStation 5 Console', N'Gaming', 7, N'Son', 6, 15000000.00),
                                                                                             (2, N'Dyson Vacuum Cleaner V12', N'Appliance', 7, N'Family', 6, 16800000.00),
                                                                                             (2, N'Philips Air Fryer XXL', N'Appliance', 8, N'Mother', 6, 5200000.00),
                                                                                             (2, N'Water Purifier Coway', N'Appliance', 8, N'Family', 6, 8900000.00),

                                                                                             (3, N'Tivi LG Nanocell 55 inch', N'Điện tử', 11, N'Cả nhà', 6, 14200000.00),
                                                                                             (3, N'Tủ lạnh Aqua Song Song 460L', N'Gia dụng', 11, N'Vợ', 6, 13500000.00),
                                                                                             (3, N'Bếp từ đôi Bosch', N'Gia dụng', 11, N'Vợ', 6, 12800000.00),
                                                                                             (3, N'Điều hòa Casper 9000BTU', N'Điện lạnh', 12, N'Cả nhà', 6, 6800000.00),
                                                                                             (3, N'Máy hút bụi cầm tay Xiaomi', N'Gia dụng', 11, N'Cả nhà', 6, 2900000.00),
                                                                                             (3, N'Loa Marshall Acton 3', N'Âm thanh', 11, N'Chồng', 6, 6500000.00),
                                                                                             (3, N'PC Setup làm việc văn phòng', N'Máy tính', 13, N'Chồng', 6, 18500000.00),
                                                                                             (3, N'Robot hút bụi Deebot T10', N'Gia dụng', 11, N'Cả nhà', 7, 8200000.00),
                                                                                             (3, N'Nồi cơm điện cao tần Tiger', N'Gia dụng', 11, N'Vợ', 6, 5600000.00),
                                                                                             (3, N'Máy sấy tóc Panasonic Ionity', N'Gia dụng', 12, N'Vợ', 6, 1500000.00);
GO

INSERT INTO Chores (tag_id, chore_name, location, deliver_id, receiver_id, start_at, finish_at, status) VALUES
                                                                                                            (1, N'Lau dọn phòng khách chuẩn bị cuối tuần', N'Phòng khách t1', 2, 3, '2026-05-25 08:00:00', '2026-05-25 11:00:00', N'Hoàn thành'),
                                                                                                            (5, N'Chuẩn bị bữa sáng cho cả nhà', N'Phòng bếp', 2, 2, '2026-05-26 06:15:00', '2026-05-26 07:00:00', N'Hoàn thành'),
                                                                                                            (1, N'Rửa bát đĩa sau bữa tối', N'Phòng bếp', 2, 3, '2026-05-26 19:30:00', '2026-05-26 20:15:00', N'Chưa hoàn thành'),
                                                                                                            (1, N'Giặt đồ và phơi quần áo', N'Sân phơi tầng 4', 2, 4, '2026-05-26 08:30:00', '2026-05-26 09:30:00', N'Hoàn thành'),
                                                                                                            (4, N'Gọi thợ sửa máy lọc nước bị rò dòng', N'Phòng bếp', 1, 1, '2026-05-26 14:00:00', '2026-05-27 17:00:00', N'Chưa hoàn thành'),
                                                                                                            (1, N'Dọn dẹp bàn học và phòng ngủ cá nhân', N'Phòng ngủ con trai', 1, 3, '2026-05-24 15:00:00', '2026-05-24 16:00:00', N'Hoàn thành'),
                                                                                                            (1, N'Đổ rác sinh hoạt buổi tối', N'Cổng nhà', 2, 4, '2026-05-26 20:30:00', '2026-05-26 21:00:00', N'Chưa hoàn thành'),
                                                                                                            (5, N'Đi chợ mua thực phẩm tích trữ tuần mới', N'Chợ dân sinh', 2, 2, '2026-05-24 07:30:00', '2026-05-24 09:30:00', N'Hoàn thành'),
                                                                                                            (1, N'Tưới cây ban công các tầng', N'Ban công', 1, 4, '2026-05-26 17:30:00', '2026-05-26 18:00:00', N'Hoàn thành'),
                                                                                                            (1, N'Lau kính cửa sổ phòng khách', N'Phòng khách t1', 2, 3, '2026-05-23 09:00:00', '2026-05-23 11:30:00', N'Hoàn thành'),

                                                                                                            (1, N'Vacuum cleaner the whole house', N'Living Room', 6, 7, '2026-05-25 09:00:00', '2026-05-25 10:30:00', N'Hoàn thành'),
                                                                                                            (5, N'Prepare family dinner Sunday', N'Kitchen Area', 6, 6, '2026-05-24 16:30:00', '2026-05-24 18:30:00', N'Hoàn thành'),
                                                                                                            (1, N'Wash the dishes', N'Kitchen Area', 6, 7, '2026-05-26 20:00:00', '2026-05-26 20:45:00', N'Chưa hoàn thành'),
                                                                                                            (1, N'Do the laundry', N'Kitchen Area', 6, 8, '2026-05-26 08:00:00', '2026-05-26 09:00:00', N'Hoàn thành'),
                                                                                                            (1, N'Clean the kids bedroom', N'Kids Bedroom', 6, 7, '2026-05-23 14:00:00', '2026-05-23 15:30:00', N'Hoàn thành'),
                                                                                                            (1, N'Take out the trash bins', N'Outside Door', 5, 7, '2026-05-26 21:00:00', '2026-05-26 21:15:00', N'Chưa hoàn thành'),
                                                                                                            (5, N'Grocery shopping at supermarket', N'WinMart', 6, 6, '2026-05-23 09:30:00', '2026-05-23 11:00:00', N'Hoàn thành'),
                                                                                                            (1, N'Water the backyard plants', N'Backyard', 5, 8, '2026-05-26 17:00:00', '2026-05-26 17:30:00', N'Hoàn thành'),
                                                                                                            (4, N'Fix the kitchen light flickering', N'Kitchen Area', 6, 5, '2026-05-25 19:00:00', '2026-05-25 19:30:00', N'Hoàn thành'),
                                                                                                            (1, N'Clean the refrigerator interior', N'Kitchen Area', 6, 6, '2026-05-22 15:00:00', '2026-05-22 16:30:00', N'Hoàn thành'),

                                                                                                            (1, N'Hút bụi lau sàn nhà chung cư', N'Phòng khách liền bếp', 10, 9, '2026-05-26 18:30:00', '2026-05-26 19:15:00', N'Hoàn thành'),
                                                                                                            (5, N'Nấu cơm tối cơm gia đình', N'Phòng khách liền bếp', 10, 10, '2026-05-26 18:00:00', '2026-05-26 19:00:00', N'Hoàn thành'),
                                                                                                            (1, N'Rửa chén bát sau ăn', N'Phòng khách liền bếp', 10, 9, '2026-05-26 19:45:00', '2026-05-26 20:15:00', N'Chưa hoàn thành'),
                                                                                                            (1, N'Phơi quần áo sang ban công', N'Sân thượng', 10, 10, '2026-05-26 07:30:00', '2026-05-26 08:00:00', N'Hoàn thành'),
                                                                                                            (1, N'Vệ sinh sạch sẽ nhà tắm', N'Phòng ngủ chính', 10, 9, '2026-05-24 10:00:00', '2026-05-24 11:00:00', N'Hoàn thành'),
                                                                                                            (1, N'Thu gom rác mang xuống hầm chung cư', N'Hành lang', 10, 9, '2026-05-26 21:15:00', '2026-05-26 21:30:00', N'Chưa hoàn thành'),
                                                                                                            (1, N'Lau bàn làm việc và giá sách', N'Phòng làm việc', 9, 9, '2026-05-24 14:00:00', '2026-05-24 15:00:00', N'Hoàn thành'),
                                                                                                            (5, N'Đặt đồ ăn sáng qua app Grab', N'Phòng khách liền bếp', 9, 9, '2026-05-26 07:00:00', '2026-05-26 07:15:00', N'Hoàn thành'),
                                                                                                            (1, N'Sắp xếp lại tủ quần áo mùa đông', N'Phòng ngủ chính', 10, 10, '2026-05-23 14:00:00', '2026-05-23 17:00:00', N'Hoàn thành'),
                                                                                                            (4, N'Kiểm tra robot hút bụi bị kẹt tóc', N'Phòng khách liền bếp', 10, 9, '2026-05-25 20:00:00', '2026-05-25 20:30:00', N'Hoàn thành');
GO

INSERT INTO Notes (tag_id, user_id, note_content, send_at, description) VALUES
                                                                            (23, 2, N'Bố nhớ ghé tiệm tạp hóa mua hộ mẹ chai nước mắm Nam Ngư nhé.', '2026-05-26 16:30:00', N'Nhắc nhở mua sắm'),
                                                                            (23, 1, N'Chiều nay bố có cuộc họp đột xuất nên sẽ về muộn khoảng 30 phút.', '2026-05-26 17:00:00', N'Thông báo lịch trình'),
                                                                            (23, 3, N'Con đã xin phép thầy giáo nghỉ học thêm tối nay vì hơi đau đầu.', '2026-05-26 15:15:00', N'Xin nghỉ học'),
                                                                            (23, 2, N'Cuối tuần này cả nhà mình đi ăn giỗ ông nội ở bên Đông Anh nhé.', '2026-05-25 20:00:00', N'Lịch gia đình'),
                                                                            (23, 4, N'Mẹ ơi hôm nay con được điểm 10 môn Toán kiểm tra 1 tiết ạ!', '2026-05-26 11:45:00', N'Khoe điểm số'),
                                                                            (27, 2, N'Nước sinh hoạt tầng 3 chảy hơi yếu, bố kiểm tra lại phao cơ xem sao.', '2026-05-26 08:30:00', N'Cảnh báo sửa chữa'),
                                                                            (23, 1, N'Lương tháng này bố đã chuyển vào tài khoản tiền chợ của mẹ rồi nhé.', '2026-05-25 10:00:00', N'Chuyển tiền'),
                                                                            (23, 3, N'Con làm rơi mất chìa khóa cổng phụ, tí về mở cửa giúp con.', '2026-05-26 17:20:00', N'Sự cố nhỏ'),
                                                                            (23, 2, N'Đã đóng xong tiền học phí tháng 5 cho cả hai anh em nha bố.', '2026-05-24 14:30:00', N'Học phí đóng xong'),
                                                                            (23, 4, N'Tối nay mẹ nấu món sườn xào chua ngọt con thích đúng không ạ?', '2026-05-26 16:00:00', N'Hỏi thực đơn'),

                                                                            (23, 6, N'Robert, please remember to pay the electricity bill before Thursday.', '2026-05-26 09:00:00', N'Bill payment reminder'),
                                                                            (23, 5, N'I will have a business dinner tonight, don''t wait for me for supper.', '2026-05-26 15:40:00', N'Late coming home'),
                                                                            (23, 7, N'I finished all my homework, can I play video games now mom?', '2026-05-26 16:50:00', N'Permission request'),
                                                                            (23, 6, N'We need to buy more fresh milk and bread tomorrow morning.', '2026-05-26 21:00:00', N'Shopping list item'),
                                                                            (23, 8, N'Mom, I lost my English notebook at primary school today.', '2026-05-26 16:10:00', N'School issue notification'),
                                                                            (27, 6, N'The washing machine makes a strange noise, it needs check soon.', '2026-05-25 11:20:00', N'Machine warning'),
                                                                            (23, 5, N'Family picnic planned for this Saturday if the weather stays clear.', '2026-05-24 19:30:00', N'Weekend schedule'),
                                                                            (23, 7, N'Dad, please help me fix my broken bicycle chain this evening.', '2026-05-26 17:45:00', N'Fix request'),
                                                                            (23, 6, N'Sent monthly pocket money to Kevin''s allowance card today.', '2026-05-25 08:30:00', N'Allowance transferred'),
                                                                            (23, 8, N'Can we have pizza for lunch this Sunday afternoon?', '2026-05-26 14:20:00', N'Food request'),

                                                                            (23, 10, N'Anh ơi hôm nay shipper giao thùng sữa nước, anh nhận hộ em nhé.', '2026-05-26 10:15:00', N'Nhận hàng hộ'),
                                                                            (23, 9, N'Chiều anh đi làm về sớm rẽ qua siêu thị mua cuộn túi đựng rác nha.', '2026-05-26 15:30:00', N'Nhờ mua đồ'),
                                                                            (23, 10, N'Tối nay em có hẹn ăn buffet với mấy đứa bạn thân cùng đại học.', '2026-05-26 16:20:00', N'Báo lịch cá nhân'),
                                                                            (23, 9, N'Anh vừa đăng ký bảo dưỡng định kỳ cho con xe VinFast tuần sau rồi.', '2026-05-25 14:00:00', N'Bảo dưỡng xe'),
                                                                            (23, 10, N'Chuyển khoản thanh toán tiền phí dịch vụ chung cư tháng này rồi anh.', '2026-05-24 11:30:00', N'Tiền nhà chung cư'),
                                                                            (27, 10, N'Robot hút bụi tự dưng không tự chạy về đốc sạc được, anh xem thử.', '2026-05-26 09:45:00', N'Lỗi thiết bị'),
                                                                            (23, 9, N'Tháng này công ty thưởng dự án tốt, tối hai đứa đi ăn lẩu ăn mừng.', '2026-05-26 11:00:00', N'Tin vui công việc'),
                                                                            (23, 10, N'Em đặt mua cái thớt gỗ mới trên Shopee, chắc mai họ giao tới.', '2026-05-25 17:15:00', N'Mua sắm Shopee'),
                                                                            (23, 9, N'Cuối tuần này mình về quê ngoại thăm ông bà tầm 2 ngày được không?', '2026-05-24 20:30:00', N'Bàn lịch về quê'),
                                                                            (23, 10, N'Trời đổ mưa to rồi, nhớ rút đồ phơi ở ban công vào phòng anh ơi.', '2026-05-26 14:50:00', N'Nhắc nhở thời tiết');
GO

INSERT INTO Balances (house_id, amount) VALUES
                                            (1, 15450000.00),
                                            (2, 21800000.00),
                                            (3, 8900000.00);
GO

INSERT INTO Ledgers (balance_id, ledger_name, time, tag_id, amount) VALUES
                                                                        (1, N'Nhận lương tháng 5', '2026-05-25 09:00:00', 9, 28000000.00),
                                                                        (1, N'Tiền đóng học phí cho Mạnh và Chi', '2026-05-25 14:15:00', 14, -4500000.00),
                                                                        (1, N'Thanh toán hóa đơn điện nước tháng trước', '2026-05-26 08:30:00', 15, -2350000.00),
                                                                        (1, N'Tiền đi chợ mua thực phẩm tươi sống', '2026-05-26 09:15:00', 13, -480000.00),
                                                                        (1, N'Mua máy rửa bát Bosch hỗ trợ vợ', '2026-05-20 11:00:00', 3, -18200000.00),
                                                                        (1, N'Tiền thưởng doanh số quý 1 của chồng', '2026-05-22 10:30:00', 10, 8500000.00),
                                                                        (1, N'Cả nhà đi ăn nhà hàng King BBQ tối chủ nhật', '2026-05-24 19:30:00', 16, -1650000.00),
                                                                        (1, N'Đóng quỹ phụ huynh lớp con gái út', '2026-05-23 08:00:00', 14, -500000.00),
                                                                        (1, N'Thu tiền thanh lý chiếc xe đạp cũ của con', '2026-05-21 16:00:00', 11, 1200000.00),
                                                                        (1, N'Mua sắm quần áo mùa hè cho các con', '2026-05-19 15:00:00', 3, -2800000.00),

                                                                        (2, N'Monthly paycheck Robert', '2026-05-25 08:30:00', 9, 45000000.00),
                                                                        (2, N'Paid apartment electricity bill', '2026-05-26 09:10:00', 15, -3100000.00),
                                                                        (2, N'Supermarket grocery shopping', '2026-05-26 10:30:00', 13, -1250000.00),
                                                                        (2, N'Bought PlayStation 5 for Kevin', '2026-05-24 14:00:00', 3, -15000000.00),
                                                                        (2, N'Thuy Linh monthly salary', '2026-05-25 10:00:00', 9, 22000000.00),
                                                                        (2, N'Family cinema tickets and popcorn', '2026-05-23 20:00:00', 16, -650000.00),
                                                                        (2, N'Bought Dyson vacuum cleaner V12', '2026-05-18 11:30:00', 3, -16800000.00),
                                                                        (2, N'Paid international school bus fee', '2026-05-22 08:00:00', 14, -4200000.00),
                                                                        (2, N'Gift cash from grandfather birthday', '2026-05-20 19:00:00', 12, 5000000.00),
                                                                        (2, N'Car fuel and toll payment', '2026-05-24 17:30:00', 28, -950000.00),

                                                                        (3, N'Lương tháng công ty công nghệ', '2026-05-25 11:30:00', 9, 18500000.00),
                                                                        (3, N'Thanh toán phí dịch vụ quản lý chung cư', '2026-05-26 08:00:00', 15, -1100000.00),
                                                                        (3, N'Mua đồ ăn tối lẩu thái hai người', '2026-05-26 19:00:00', 13, -550000.00),
                                                                        (3, N'Thu nhập từ làm thêm đồ họa freelancer', '2026-05-23 15:00:00', 11, 4500000.00),
                                                                        (3, N'Tiền điện và internet tháng 5', '2026-05-26 10:00:00', 15, -1450000.00),
                                                                        (3, N'Mua bếp từ đôi Bosch mới thay bếp cũ', '2026-05-15 14:30:00', 3, -12800000.00),
                                                                        (3, N'Đăng ký khóa học tiếng Trung trực tuyến cho vợ', '2026-05-22 20:00:00', 14, -3200000.00),
                                                                        (3, N'Mua loa Marshall Acton 3 decor phòng nghe', '2026-05-17 16:00:00', 3, -6500000.00),
                                                                        (3, N'Tiền mừng đám cưới bạn thân đại học', '2026-05-24 12:00:00', 28, -1000000.00),
                                                                        (3, N'Tiền thưởng nóng hoàn thành dự án xuất sắc', '2026-05-20 09:30:00', 10, 3000000.00);
GO