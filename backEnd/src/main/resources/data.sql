INSERT OR IGNORE INTO users (id, username, password, nickname, role) VALUES
(1, 'zhangsan', '123456', '张三', 'ADMIN'),
(2, 'lisi', 'password', '李四', 'USER'),
(3, 'wangwu', 'test123', '王五', 'USER');

INSERT OR IGNORE INTO devices (name, type, room, status, user_id) VALUES
('客厅顶灯', 'LIGHT', '客厅', 1, 1),
('客厅空调', 'AC', '客厅', 0, 1),
('卧室台灯', 'LIGHT', '主卧', 0, 1),
('厨房排风扇', 'FAN', '厨房', 0, 1),
('大门摄像头', 'CAMERA', '门口', 1, 1),
('书房智能插座', 'PLUG', '书房', 0, 1),
('主卧空调', 'AC', '主卧', 1, 2),
('阳台晾衣架', 'OTHER', '阳台', 0, 2),
('客厅电视', 'TV', '客厅', 0, 2),
('儿童房小夜灯', 'LIGHT', '儿童房', 1, 2);
