-- ============================================
-- 在线旅游行程规划与旅行社协同管理平台
-- 数据库初始化脚本
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS travel_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE travel_platform;

-- ============================================
-- 1. 用户与权限模块
-- ============================================

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码(加密)',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    phone VARCHAR(20) NOT NULL COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(255) COMMENT '头像URL',
    role VARCHAR(20) NOT NULL COMMENT '角色: TOURIST-游客, AGENCY-旅行社, GUIDE-导游, FINANCE-财务',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_role (role),
    INDEX idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 游客扩展信息表
CREATE TABLE IF NOT EXISTS tourist_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL UNIQUE COMMENT '用户ID',
    id_card VARCHAR(18) COMMENT '身份证号',
    age INT COMMENT '年龄',
    gender TINYINT COMMENT '性别: 0-女, 1-男',
    address VARCHAR(255) COMMENT '地址',
    preference_tags VARCHAR(500) COMMENT '偏好标签(逗号分隔)',
    total_orders INT DEFAULT 0 COMMENT '总订单数',
    total_spend DECIMAL(12,2) DEFAULT 0.00 COMMENT '总消费金额',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='游客信息表';

-- 旅行社信息表
CREATE TABLE IF NOT EXISTS agency_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL UNIQUE COMMENT '用户ID',
    agency_name VARCHAR(100) NOT NULL COMMENT '旅行社名称',
    license_no VARCHAR(50) NOT NULL COMMENT '经营许可证号',
    legal_person VARCHAR(50) COMMENT '法人代表',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    address VARCHAR(255) COMMENT '地址',
    description TEXT COMMENT '简介',
    logo VARCHAR(255) COMMENT 'logo URL',
    rating DECIMAL(3,2) DEFAULT 5.00 COMMENT '评分(满分5)',
    total_orders INT DEFAULT 0 COMMENT '总订单数',
    complaint_rate DECIMAL(5,2) DEFAULT 0.00 COMMENT '投诉率(%)',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_agency_name (agency_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='旅行社信息表';

-- 导游信息表
CREATE TABLE IF NOT EXISTS guide_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL UNIQUE COMMENT '用户ID',
    guide_no VARCHAR(50) NOT NULL COMMENT '导游证号',
    agency_id BIGINT COMMENT '所属旅行社ID',
    age INT COMMENT '年龄',
    gender TINYINT COMMENT '性别: 0-女, 1-男',
    experience INT DEFAULT 0 COMMENT '从业年限',
    languages VARCHAR(200) COMMENT '擅长语言(逗号分隔)',
    specialty VARCHAR(200) COMMENT '专长(逗号分隔)',
    intro TEXT COMMENT '个人简介',
    rating DECIMAL(3,2) DEFAULT 5.00 COMMENT '评分(满分5)',
    total_tours INT DEFAULT 0 COMMENT '总带团次数',
    current_load INT DEFAULT 0 COMMENT '当前负载(带团数)',
    max_load INT DEFAULT 3 COMMENT '最大同时带团数',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_agency_id (agency_id),
    INDEX idx_rating (rating)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='导游信息表';

-- 财务人员信息表
CREATE TABLE IF NOT EXISTS finance_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL UNIQUE COMMENT '用户ID',
    department VARCHAR(50) COMMENT '部门',
    position VARCHAR(50) COMMENT '职位',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='财务人员信息表';

-- ============================================
-- 2. 基础资源模块
-- ============================================

-- 景点表
CREATE TABLE IF NOT EXISTS scenic_spot (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '景点ID',
    name VARCHAR(100) NOT NULL COMMENT '景点名称',
    city VARCHAR(50) NOT NULL COMMENT '所在城市',
    address VARCHAR(255) COMMENT '详细地址',
    level VARCHAR(20) COMMENT '景区等级(5A/4A/3A)',
    category VARCHAR(50) COMMENT '景点类型(自然风光/历史文化/主题乐园等)',
    description TEXT COMMENT '景点描述',
    cover_image VARCHAR(255) COMMENT '封面图片',
    images TEXT COMMENT '图片列表(JSON数组)',
    latitude DECIMAL(10,6) COMMENT '纬度',
    longitude DECIMAL(10,6) COMMENT '经度',
    ticket_price DECIMAL(10,2) NOT NULL COMMENT '门票价格',
    open_time VARCHAR(100) COMMENT '开放时间',
    play_hours DECIMAL(3,1) COMMENT '建议游玩时长(小时)',
    popularity INT DEFAULT 0 COMMENT '热度值',
    rating DECIMAL(3,2) DEFAULT 4.50 COMMENT '评分(满分5)',
    review_count INT DEFAULT 0 COMMENT '评论数',
    tags VARCHAR(500) COMMENT '标签(逗号分隔)',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-下架, 1-上架',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_city (city),
    INDEX idx_category (category),
    INDEX idx_popularity (popularity),
    INDEX idx_level (level)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='景点表';

-- 酒店表
CREATE TABLE IF NOT EXISTS hotel (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '酒店ID',
    name VARCHAR(100) NOT NULL COMMENT '酒店名称',
    city VARCHAR(50) NOT NULL COMMENT '所在城市',
    address VARCHAR(255) COMMENT '详细地址',
    star_level INT COMMENT '星级(1-5)',
    category VARCHAR(50) COMMENT '酒店类型(经济型/商务型/度假型等)',
    description TEXT COMMENT '酒店描述',
    cover_image VARCHAR(255) COMMENT '封面图片',
    images TEXT COMMENT '图片列表(JSON数组)',
    latitude DECIMAL(10,6) COMMENT '纬度',
    longitude DECIMAL(10,6) COMMENT '经度',
    phone VARCHAR(20) COMMENT '联系电话',
    facilities TEXT COMMENT '设施(JSON数组)',
    rating DECIMAL(3,2) DEFAULT 4.50 COMMENT '评分(满分5)',
    review_count INT DEFAULT 0 COMMENT '评论数',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_city (city),
    INDEX idx_star_level (star_level),
    INDEX idx_rating (rating)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='酒店表';

-- 酒店房型表
CREATE TABLE IF NOT EXISTS hotel_room (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '房型ID',
    hotel_id BIGINT NOT NULL COMMENT '酒店ID',
    room_type VARCHAR(50) NOT NULL COMMENT '房型名称(标准间/大床房/套房等)',
    bed_type VARCHAR(50) COMMENT '床型',
    room_size INT COMMENT '房间面积(㎡)',
    max_guests INT DEFAULT 2 COMMENT '最多入住人数',
    price_per_night DECIMAL(10,2) NOT NULL COMMENT '每晚价格',
    total_rooms INT DEFAULT 10 COMMENT '总房间数',
    available_rooms INT DEFAULT 10 COMMENT '可用房间数',
    breakfast_included TINYINT DEFAULT 0 COMMENT '是否含早: 0-否, 1-是',
    images TEXT COMMENT '房型图片(JSON数组)',
    description TEXT COMMENT '房型描述',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-下架, 1-上架',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_hotel_id (hotel_id),
    INDEX idx_price (price_per_night)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='酒店房型表';

-- 交通班次表
CREATE TABLE IF NOT EXISTS transportation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '交通ID',
    type VARCHAR(20) NOT NULL COMMENT '交通类型: FLIGHT-飞机, TRAIN-火车, BUS-大巴, SHIP-轮船',
    transport_no VARCHAR(50) NOT NULL COMMENT '班次号(航班号/车次等)',
    departure_city VARCHAR(50) NOT NULL COMMENT '出发城市',
    arrival_city VARCHAR(50) NOT NULL COMMENT '到达城市',
    departure_station VARCHAR(100) COMMENT '出发站点',
    arrival_station VARCHAR(100) COMMENT '到达站点',
    departure_time DATETIME NOT NULL COMMENT '出发时间',
    arrival_time DATETIME NOT NULL COMMENT '到达时间',
    duration_minutes INT COMMENT '行程时长(分钟)',
    price DECIMAL(10,2) NOT NULL COMMENT '票价',
    total_seats INT DEFAULT 50 COMMENT '总座位数',
    available_seats INT DEFAULT 50 COMMENT '可用座位数',
    carrier VARCHAR(100) COMMENT '承运商',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-取消, 1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_type (type),
    INDEX idx_departure_city (departure_city),
    INDEX idx_arrival_city (arrival_city),
    INDEX idx_departure_time (departure_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='交通班次表';

-- ============================================
-- 3. 行程规划模块
-- ============================================

-- 行程方案表
CREATE TABLE IF NOT EXISTS itinerary_plan (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '方案ID',
    plan_no VARCHAR(50) NOT NULL UNIQUE COMMENT '方案编号',
    tourist_id BIGINT NOT NULL COMMENT '游客用户ID',
    destination VARCHAR(100) NOT NULL COMMENT '目的地城市',
    departure_city VARCHAR(50) COMMENT '出发城市',
    people_count INT NOT NULL COMMENT '人数',
    budget DECIMAL(12,2) NOT NULL COMMENT '预算',
    travel_days INT NOT NULL COMMENT '旅行天数',
    start_date DATE COMMENT '出发日期',
    end_date DATE COMMENT '结束日期',
    preferences TEXT COMMENT '偏好设置(JSON)',
    total_price DECIMAL(12,2) NOT NULL COMMENT '方案总价',
    hotel_total_price DECIMAL(12,2) DEFAULT 0.00 COMMENT '酒店总价',
    scenic_total_price DECIMAL(12,2) DEFAULT 0.00 COMMENT '景点总价',
    transport_total_price DECIMAL(12,2) DEFAULT 0.00 COMMENT '交通总价',
    guide_total_price DECIMAL(12,2) DEFAULT 0.00 COMMENT '导游服务费',
    other_fee DECIMAL(12,2) DEFAULT 0.00 COMMENT '其他费用',
    status VARCHAR(20) DEFAULT 'DRAFT' COMMENT '状态: DRAFT-草稿, CONFIRMED-已确认, ORDERED-已下单, CANCELLED-已取消',
    match_score DECIMAL(5,2) COMMENT '匹配度评分',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_tourist_id (tourist_id),
    INDEX idx_destination (destination),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='行程方案表';

-- 行程日表明细表
CREATE TABLE IF NOT EXISTS itinerary_day (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    plan_id BIGINT NOT NULL COMMENT '方案ID',
    day_num INT NOT NULL COMMENT '第几天',
    date DATE COMMENT '日期',
    title VARCHAR(200) COMMENT '当日标题',
    description TEXT COMMENT '当日描述',
    morning_activity TEXT COMMENT '上午行程',
    afternoon_activity TEXT COMMENT '下午行程',
    evening_activity TEXT COMMENT '晚间行程',
    breakfast_included TINYINT DEFAULT 1 COMMENT '是否含早餐',
    lunch_included TINYINT DEFAULT 0 COMMENT '是否含午餐',
    dinner_included TINYINT DEFAULT 0 COMMENT '是否含晚餐',
    hotel_id BIGINT COMMENT '当日入住酒店ID',
    hotel_room_id BIGINT COMMENT '当日入住房型ID',
    hotel_price DECIMAL(10,2) COMMENT '当日酒店费用',
    sort_order INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_plan_id (plan_id),
    INDEX idx_day_num (day_num)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='行程日表';

-- 行程景点关联表
CREATE TABLE IF NOT EXISTS itinerary_scenic (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    plan_id BIGINT NOT NULL COMMENT '方案ID',
    day_id BIGINT NOT NULL COMMENT '日行程ID',
    scenic_id BIGINT NOT NULL COMMENT '景点ID',
    scenic_name VARCHAR(100) COMMENT '景点名称(冗余)',
    visit_time DATETIME COMMENT '游览时间',
    duration_minutes INT COMMENT '游览时长(分钟)',
    ticket_price DECIMAL(10,2) COMMENT '门票单价',
    quantity INT DEFAULT 1 COMMENT '数量(人数)',
    subtotal DECIMAL(10,2) COMMENT '小计',
    time_period VARCHAR(20) COMMENT '时段: MORNING-上午, AFTERNOON-下午, EVENING-晚上',
    sort_order INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_plan_id (plan_id),
    INDEX idx_day_id (day_id),
    INDEX idx_scenic_id (scenic_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='行程景点关联表';

-- 行程交通关联表
CREATE TABLE IF NOT EXISTS itinerary_transport (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    plan_id BIGINT NOT NULL COMMENT '方案ID',
    day_id BIGINT COMMENT '日行程ID',
    transport_id BIGINT NOT NULL COMMENT '交通ID',
    transport_type VARCHAR(20) COMMENT '交通类型',
    transport_no VARCHAR(50) COMMENT '班次号',
    is_departure TINYINT DEFAULT 0 COMMENT '是否出发交通',
    is_return TINYINT DEFAULT 0 COMMENT '是否返程交通',
    ticket_price DECIMAL(10,2) COMMENT '票价',
    quantity INT DEFAULT 1 COMMENT '数量(人数)',
    subtotal DECIMAL(10,2) COMMENT '小计',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_plan_id (plan_id),
    INDEX idx_transport_id (transport_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='行程交通关联表';

-- 行程导游关联表
CREATE TABLE IF NOT EXISTS itinerary_guide (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    plan_id BIGINT NOT NULL UNIQUE COMMENT '方案ID',
    guide_id BIGINT NOT NULL COMMENT '导游ID',
    guide_name VARCHAR(50) COMMENT '导游姓名(冗余)',
    service_fee DECIMAL(10,2) COMMENT '服务费用',
    service_days INT COMMENT '服务天数',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态: PENDING-待确认, ACCEPTED-已接受, REJECTED-已拒绝',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_plan_id (plan_id),
    INDEX idx_guide_id (guide_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='行程导游关联表';

-- ============================================
-- 4. 订单与合同模块
-- ============================================

-- 订单表
CREATE TABLE IF NOT EXISTS travel_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单编号',
    plan_id BIGINT NOT NULL COMMENT '方案ID',
    tourist_id BIGINT NOT NULL COMMENT '游客用户ID',
    agency_id BIGINT COMMENT '旅行社ID',
    guide_id BIGINT COMMENT '导游ID',
    order_type VARCHAR(20) DEFAULT 'ITINERARY' COMMENT '订单类型',
    total_amount DECIMAL(12,2) NOT NULL COMMENT '订单总金额',
    paid_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '已支付金额',
    discount_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '优惠金额',
    refund_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '退款金额',
    people_count INT COMMENT '人数',
    start_date DATE COMMENT '开始日期',
    end_date DATE COMMENT '结束日期',
    destination VARCHAR(100) COMMENT '目的地',
    status VARCHAR(30) DEFAULT 'PENDING_PAYMENT' COMMENT '订单状态: PENDING_PAYMENT-待支付, PAID-已支付, CONFIRMED-已确认, IN_PROGRESS-进行中, COMPLETED-已完成, CANCELLED-已取消, REFUNDING-退款中, REFUNDED-已退款',
    pay_time DATETIME COMMENT '支付时间',
    pay_method VARCHAR(20) COMMENT '支付方式',
    contract_id BIGINT COMMENT '关联合同ID',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_order_no (order_no),
    INDEX idx_tourist_id (tourist_id),
    INDEX idx_agency_id (agency_id),
    INDEX idx_guide_id (guide_id),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 电子合同表
CREATE TABLE IF NOT EXISTS electronic_contract (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '合同ID',
    contract_no VARCHAR(50) NOT NULL UNIQUE COMMENT '合同编号',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    order_no VARCHAR(50) COMMENT '订单编号(冗余)',
    agency_id BIGINT NOT NULL COMMENT '旅行社ID',
    tourist_id BIGINT NOT NULL COMMENT '游客ID',
    contract_title VARCHAR(200) NOT NULL COMMENT '合同标题',
    contract_content TEXT COMMENT '合同内容(HTML)',
    template_id BIGINT COMMENT '合同模板ID',
    party_a_name VARCHAR(100) COMMENT '甲方名称(旅行社)',
    party_a_signature VARCHAR(255) COMMENT '甲方签章图片',
    party_a_sign_time DATETIME COMMENT '甲方签署时间',
    party_b_name VARCHAR(100) COMMENT '乙方名称(游客)',
    party_b_signature VARCHAR(255) COMMENT '乙方签名图片',
    party_b_sign_time DATETIME COMMENT '乙方签署时间',
    status VARCHAR(20) DEFAULT 'DRAFT' COMMENT '状态: DRAFT-草稿, PENDING_SIGN-待签署, SIGNED-已签署, CANCELLED-已取消',
    sign_deadline DATETIME COMMENT '签署截止时间',
    contract_file VARCHAR(255) COMMENT '合同文件URL',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_contract_no (contract_no),
    INDEX idx_order_id (order_id),
    INDEX idx_agency_id (agency_id),
    INDEX idx_tourist_id (tourist_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='电子合同表';

-- ============================================
-- 5. 带团管理模块
-- ============================================

-- 带团任务表
CREATE TABLE IF NOT EXISTS tour_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '任务ID',
    task_no VARCHAR(50) NOT NULL UNIQUE COMMENT '任务编号',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    guide_id BIGINT NOT NULL COMMENT '导游ID',
    plan_id BIGINT NOT NULL COMMENT '方案ID',
    tour_name VARCHAR(200) COMMENT '团名',
    people_count INT COMMENT '人数',
    start_date DATE COMMENT '开始日期',
    end_date DATE COMMENT '结束日期',
    destination VARCHAR(100) COMMENT '目的地',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态: PENDING-待领取, ACCEPTED-已领取, IN_PROGRESS-进行中, COMPLETED-已完成, CANCELLED-已取消',
    accept_time DATETIME COMMENT '领取时间',
    start_time DATETIME COMMENT '开始时间',
    complete_time DATETIME COMMENT '完成时间',
    current_day INT DEFAULT 0 COMMENT '当前第几天',
    progress INT DEFAULT 0 COMMENT '进度百分比',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_task_no (task_no),
    INDEX idx_guide_id (guide_id),
    INDEX idx_order_id (order_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='带团任务表';

-- 签到记录表
CREATE TABLE IF NOT EXISTS check_in_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    task_id BIGINT NOT NULL COMMENT '任务ID',
    guide_id BIGINT NOT NULL COMMENT '导游ID',
    scenic_id BIGINT COMMENT '景点ID',
    scenic_name VARCHAR(100) COMMENT '景点名称',
    day_num INT COMMENT '第几天',
    check_in_time DATETIME NOT NULL COMMENT '签到时间',
    check_in_type VARCHAR(20) DEFAULT 'SCENIC' COMMENT '签到类型: SCENIC-景点, HOTEL-酒店, MEETING-集合',
    latitude DECIMAL(10,6) COMMENT '签到纬度',
    longitude DECIMAL(10,6) COMMENT '签到经度',
    location_address VARCHAR(255) COMMENT '签到地点描述',
    photo VARCHAR(255) COMMENT '签到照片',
    remark VARCHAR(500) COMMENT '备注',
    people_present INT COMMENT '在场人数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_task_id (task_id),
    INDEX idx_guide_id (guide_id),
    INDEX idx_check_in_time (check_in_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='签到记录表';

-- 动态发布表
CREATE TABLE IF NOT EXISTS tour_dynamic (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '动态ID',
    task_id BIGINT NOT NULL COMMENT '任务ID',
    guide_id BIGINT NOT NULL COMMENT '导游ID',
    day_num INT COMMENT '第几天',
    scenic_id BIGINT COMMENT '景点ID',
    scenic_name VARCHAR(100) COMMENT '景点名称',
    content TEXT COMMENT '动态内容',
    images TEXT COMMENT '图片列表(JSON数组)',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    comment_count INT DEFAULT 0 COMMENT '评论数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_task_id (task_id),
    INDEX idx_guide_id (guide_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='带团动态表';

-- 行程进度表
CREATE TABLE IF NOT EXISTS tour_progress (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    task_id BIGINT NOT NULL UNIQUE COMMENT '任务ID',
    total_days INT COMMENT '总天数',
    current_day INT DEFAULT 0 COMMENT '当前天数',
    total_scenics INT COMMENT '景点总数',
    visited_scenics INT DEFAULT 0 COMMENT '已游览景点数',
    overall_progress INT DEFAULT 0 COMMENT '整体进度(%)',
    day_progress TEXT COMMENT '每日进度详情(JSON)',
    last_update_time DATETIME COMMENT '最后更新时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_task_id (task_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='行程进度表';

-- ============================================
-- 6. 评分与投诉模块
-- ============================================

-- 导游评分表
CREATE TABLE IF NOT EXISTS guide_rating (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    guide_id BIGINT NOT NULL COMMENT '导游ID',
    tourist_id BIGINT NOT NULL COMMENT '游客ID',
    overall_score DECIMAL(3,2) NOT NULL COMMENT '综合评分(1-5)',
    service_attitude DECIMAL(3,2) COMMENT '服务态度',
    professional_level DECIMAL(3,2) COMMENT '专业水平',
    punctuality DECIMAL(3,2) COMMENT '守时程度',
    explanation_skill DECIMAL(3,2) COMMENT '讲解能力',
    content TEXT COMMENT '评价内容',
    images TEXT COMMENT '评价图片(JSON数组)',
    is_anonymous TINYINT DEFAULT 0 COMMENT '是否匿名',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_guide_id (guide_id),
    INDEX idx_order_id (order_id),
    INDEX idx_tourist_id (tourist_id),
    INDEX idx_overall_score (overall_score)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='导游评分表';

-- 旅行社评分表
CREATE TABLE IF NOT EXISTS agency_rating (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    agency_id BIGINT NOT NULL COMMENT '旅行社ID',
    tourist_id BIGINT NOT NULL COMMENT '游客ID',
    overall_score DECIMAL(3,2) NOT NULL COMMENT '综合评分(1-5)',
    itinerary_design DECIMAL(3,2) COMMENT '行程设计',
    service_quality DECIMAL(3,2) COMMENT '服务质量',
    cost_performance DECIMAL(3,2) COMMENT '性价比',
    content TEXT COMMENT '评价内容',
    is_anonymous TINYINT DEFAULT 0 COMMENT '是否匿名',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_agency_id (agency_id),
    INDEX idx_order_id (order_id),
    INDEX idx_tourist_id (tourist_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='旅行社评分表';

-- 投诉表
CREATE TABLE IF NOT EXISTS complaint (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '投诉ID',
    complaint_no VARCHAR(50) NOT NULL UNIQUE COMMENT '投诉编号',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    tourist_id BIGINT NOT NULL COMMENT '投诉人ID',
    agency_id BIGINT NOT NULL COMMENT '被投诉旅行社ID',
    guide_id BIGINT COMMENT '被投诉导游ID',
    type VARCHAR(50) NOT NULL COMMENT '投诉类型: SERVICE-服务态度, ITINERARY-行程问题, HOTEL-酒店问题, TRANSPORT-交通问题, OTHER-其他',
    title VARCHAR(200) NOT NULL COMMENT '投诉标题',
    content TEXT NOT NULL COMMENT '投诉内容',
    evidence_images TEXT COMMENT '证据图片(JSON数组)',
    priority VARCHAR(20) DEFAULT 'NORMAL' COMMENT '优先级: LOW-低, NORMAL-中, HIGH-高, URGENT-紧急',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态: PENDING-待处理, ASSIGNED-已分派, PROCESSING-处理中, COMPLETED-已完成, CLOSED-已关闭',
    handler_id BIGINT COMMENT '处理人ID(旅行社主管)',
    handle_content TEXT COMMENT '处理内容',
    handle_time DATETIME COMMENT '处理时间',
    tourist_confirm TINYINT DEFAULT 0 COMMENT '游客是否确认: 0-未确认, 1-已确认',
    tourist_confirm_time DATETIME COMMENT '游客确认时间',
    satisfaction_score INT COMMENT '满意度评分(1-5)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_complaint_no (complaint_no),
    INDEX idx_tourist_id (tourist_id),
    INDEX idx_agency_id (agency_id),
    INDEX idx_status (status),
    INDEX idx_type (type),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投诉表';

-- 投诉处理记录表
CREATE TABLE IF NOT EXISTS complaint_handle_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    complaint_id BIGINT NOT NULL COMMENT '投诉ID',
    operator_id BIGINT NOT NULL COMMENT '操作人ID',
    operator_role VARCHAR(20) COMMENT '操作人角色',
    action VARCHAR(50) NOT NULL COMMENT '操作: ASSIGN-分派, PROCESS-处理, REPLY-回复, COMPLETE-完成, CONFIRM-确认关闭',
    content TEXT COMMENT '操作内容',
    images TEXT COMMENT '图片(JSON)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    INDEX idx_complaint_id (complaint_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投诉处理记录表';

-- ============================================
-- 7. 财务报表模块
-- ============================================

-- 月度绩效报表
CREATE TABLE IF NOT EXISTS monthly_performance (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    report_month VARCHAR(7) NOT NULL COMMENT '统计月份(YYYY-MM)',
    agency_id BIGINT NOT NULL COMMENT '旅行社ID',
    agency_name VARCHAR(100) COMMENT '旅行社名称(冗余)',
    order_count INT DEFAULT 0 COMMENT '订单量',
    total_revenue DECIMAL(12,2) DEFAULT 0.00 COMMENT '总收入',
    avg_order_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '平均客单价',
    completed_orders INT DEFAULT 0 COMMENT '完成订单数',
    cancelled_orders INT DEFAULT 0 COMMENT '取消订单数',
    complaint_count INT DEFAULT 0 COMMENT '投诉数',
    complaint_rate DECIMAL(5,2) DEFAULT 0.00 COMMENT '投诉率(%)',
    avg_rating DECIMAL(3,2) DEFAULT 0.00 COMMENT '平均评分',
    new_tourists INT DEFAULT 0 COMMENT '新增游客数',
    ranking INT COMMENT '排名',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_month_agency (report_month, agency_id),
    INDEX idx_report_month (report_month),
    INDEX idx_agency_id (agency_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='月度绩效报表';

-- ============================================
-- 8. 消息通知模块
-- ============================================

-- 消息表
CREATE TABLE IF NOT EXISTS sys_message (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '消息ID',
    receiver_id BIGINT NOT NULL COMMENT '接收人ID',
    receiver_role VARCHAR(20) COMMENT '接收人角色',
    type VARCHAR(50) NOT NULL COMMENT '消息类型: PLAN_NEW-新方案, ORDER_STATUS-订单状态, CONTRACT_SIGN-合同签署, TASK_ASSIGN-任务分派, PROGRESS_UPDATE-进度更新, COMPLAINT_STATUS-投诉状态, FINANCE_REPORT-财务报表, SYSTEM-系统通知',
    title VARCHAR(200) NOT NULL COMMENT '消息标题',
    content TEXT COMMENT '消息内容',
    related_type VARCHAR(50) COMMENT '关联业务类型',
    related_id BIGINT COMMENT '关联业务ID',
    is_read TINYINT DEFAULT 0 COMMENT '是否已读: 0-未读, 1-已读',
    read_time DATETIME COMMENT '阅读时间',
    push_status VARCHAR(20) DEFAULT 'PENDING' COMMENT '推送状态: PENDING-待推送, PUSHED-已推送, FAILED-推送失败',
    push_time DATETIME COMMENT '推送时间',
    has_voucher TINYINT DEFAULT 0 COMMENT '是否有凭证',
    voucher_url VARCHAR(255) COMMENT '凭证下载地址',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_receiver_id (receiver_id),
    INDEX idx_type (type),
    INDEX idx_is_read (is_read),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统消息表';

-- ============================================
-- 9. 初始化数据
-- ============================================

-- 初始化管理员和测试用户
INSERT INTO sys_user (username, password, real_name, phone, email, role, status) VALUES
('admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '系统管理员', '13800000000', 'admin@travel.com', 'ADMIN', 1),
('tourist1', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '张三', '13800000001', 'zhangsan@test.com', 'TOURIST', 1),
('tourist2', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '李四', '13800000002', 'lisi@test.com', 'TOURIST', 1),
('agency1', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '环球旅行社', '13800000010', 'agency1@test.com', 'AGENCY', 1),
('agency2', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '阳光旅行社', '13800000011', 'agency2@test.com', 'AGENCY', 1),
('guide1', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '王导游', '13800000020', 'guide1@test.com', 'GUIDE', 1),
('guide2', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '李导游', '13800000021', 'guide2@test.com', 'GUIDE', 1),
('finance1', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '财务小王', '13800000030', 'finance1@test.com', 'FINANCE', 1);

-- 初始化游客信息
INSERT INTO tourist_info (user_id, id_card, age, gender, address, preference_tags) VALUES
(2, '110101199001011234', 30, 1, '北京市朝阳区', '自然风光,历史文化,美食'),
(3, '110101199205055678', 28, 0, '北京市海淀区', '主题乐园,购物,休闲度假');

-- 初始化旅行社信息
INSERT INTO agency_info (user_id, agency_name, license_no, legal_person, contact_phone, address, description, rating, total_orders) VALUES
(4, '环球国际旅行社有限公司', 'L-BJ-CJ00001', '赵总', '010-88888888', '北京市朝阳区建国路88号', '环球国际旅行社是国内领先的综合性旅游服务企业，提供国内外旅游、酒店预订、机票预订等一站式服务。', 4.8, 156),
(5, '阳光假期旅行社有限公司', 'L-BJ-CJ00002', '钱总', '010-66666666', '北京市海淀区中关村大街1号', '阳光假期旅行社专注于高品质旅游产品，以阳光服务为理念，为游客提供贴心、专业的旅游体验。', 4.6, 98);

-- 初始化导游信息
INSERT INTO guide_info (user_id, guide_no, agency_id, age, gender, experience, languages, specialty, intro, rating, total_tours, current_load, max_load) VALUES
(6, 'D1101001001', 1, 32, 1, 8, '普通话,英语', '历史文化,自然风光', '资深导游，从业8年，熟悉北京及周边各大景点，讲解生动有趣，服务热情周到。', 4.9, 235, 0, 3),
(7, 'D1101001002', 1, 28, 0, 5, '普通话,英语,日语', '主题乐园,美食购物', '亲和力强，善于沟通，尤其擅长亲子团和购物团的接待工作。', 4.7, 120, 0, 3);

-- 初始化财务信息
INSERT INTO finance_info (user_id, department, position) VALUES
(8, '财务部', '财务主管');

-- 初始化景点数据
INSERT INTO scenic_spot (name, city, address, level, category, description, ticket_price, open_time, play_hours, popularity, rating, tags, status) VALUES
('故宫博物院', '北京', '北京市东城区景山前街4号', '5A', '历史文化', '北京故宫是中国明清两代的皇家宫殿，旧称紫禁城，是中国古代宫廷建筑之精华。', 60.00, '08:30-17:00', 4.0, 9500, 4.9, '历史文化,世界遗产,必游', 1),
('八达岭长城', '北京', '北京市延庆区G6京藏高速58号出口', '5A', '历史文化', '八达岭长城是明长城中保存最好的一段，也是最具代表性的一段。', 45.00, '07:30-18:00', 3.5, 9200, 4.8, '历史文化,世界遗产,必游', 1),
('颐和园', '北京', '北京市海淀区新建宫门路19号', '5A', '历史文化', '颐和园是中国清朝时期皇家园林，前身为清漪园，以昆明湖、万寿山为基址。', 30.00, '06:30-18:00', 3.0, 8800, 4.7, '历史文化,皇家园林', 1),
('天坛公园', '北京', '北京市东城区天坛路甲1号', '5A', '历史文化', '天坛公园是明清两代皇帝祭天、祈谷的场所，是中国现存最大的古代祭祀性建筑群。', 15.00, '06:00-22:00', 2.5, 8500, 4.6, '历史文化,祭祀建筑', 1),
('南锣鼓巷', '北京', '北京市东城区南锣鼓巷胡同', '4A', '历史文化', '南锣鼓巷是北京最古老的街区之一，是我国唯一完整保存着元代胡同院落肌理的棋盘式传统民居区。', 0.00, '全天开放', 2.0, 9000, 4.5, '胡同文化,美食购物', 1),
('鸟巢(国家体育场)', '北京', '北京市朝阳区国家体育场南路1号', '4A', '现代建筑', '国家体育场俗称鸟巢，是2008年北京奥运会主体育场。', 50.00, '09:00-19:00', 1.5, 8000, 4.4, '现代建筑,奥运遗产', 1),
('西湖', '杭州', '浙江省杭州市西湖区', '5A', '自然风光', '西湖是中国大陆首批国家重点风景名胜区和中国十大风景名胜之一。', 0.00, '全天开放', 4.0, 9800, 4.9, '自然风光,世界遗产,必游', 1),
('灵隐寺', '杭州', '浙江省杭州市西湖区灵隐路法云弄1号', '4A', '历史文化', '灵隐寺是中国佛教著名寺院，又名云林寺，是杭州最早的名刹。', 30.00, '07:00-18:15', 2.0, 8600, 4.7, '历史文化,佛教圣地', 1),
('千岛湖', '杭州', '浙江省杭州市淳安县境内', '5A', '自然风光', '千岛湖风景区，又称新安江水库，是为建新安江水电站拦蓄新安江下游而成的人工湖。', 150.00, '08:00-17:00', 6.0, 8200, 4.6, '自然风光,水上娱乐', 1),
('外滩', '上海', '上海市黄浦区中山东一路', '5A', '现代建筑', '外滩是上海市中心的一个区域，由一段沿黄浦江的马路和沿路的建筑和设施组成。', 0.00, '全天开放', 2.0, 9600, 4.8, '现代建筑,夜景,必游', 1),
('东方明珠', '上海', '上海市浦东新区世纪大道1号', '5A', '现代建筑', '东方明珠广播电视塔是上海的标志性建筑之一，塔高468米。', 160.00, '08:00-21:30', 2.0, 9400, 4.7, '现代建筑,城市地标', 1),
('迪士尼乐园', '上海', '上海市浦东新区川沙镇黄赵路310号', '5A', '主题乐园', '上海迪士尼乐园是中国内地首座迪士尼主题乐园。', 399.00, '08:30-20:30', 10.0, 9900, 4.9, '主题乐园,亲子游,必游', 1);

-- 初始化酒店数据
INSERT INTO hotel (name, city, address, star_level, category, description, phone, rating, status) VALUES
('北京王府井希尔顿酒店', '北京', '北京市东城区王府井东街8号', 5, '商务型', '位于王府井商业中心，交通便利，周边购物餐饮设施齐全。', '010-58128888', 4.7, 1),
('北京全季酒店(三里屯店)', '北京', '北京市朝阳区工人体育场北路甲6号', 4, '经济型', '位于三里屯核心商圈，时尚简约，性价比高。', '010-85638888', 4.5, 1),
('北京如家酒店(西单店)', '北京', '北京市西城区西单北大街120号', 3, '经济型', '位于西单商业区，交通便利，价格实惠。', '010-66012222', 4.2, 1),
('杭州西湖索菲特大酒店', '杭州', '浙江省杭州市西湖区曙光路120号', 5, '度假型', '毗邻西湖，风景优美，设施豪华。', '0571-87998888', 4.8, 1),
('杭州桔子水晶酒店(武林广场店)', '杭州', '浙江省杭州市拱墅区延安路508号', 4, '商务型', '位于武林广场CBD，交通便利，设计现代。', '0571-88008888', 4.6, 1),
('上海外滩华尔道夫酒店', '上海', '上海市黄浦区中山东一路2号', 5, '豪华型', '坐落于外滩历史建筑群中，奢华典雅，江景房可俯瞰外滩和陆家嘴。', '021-63229988', 4.9, 1),
('上海如家精选酒店(南京东路店)', '上海', '上海市黄浦区南京东路450号', 3, '经济型', '位于南京东路步行街，交通便利，购物方便。', '021-63518888', 4.3, 1);

-- 初始化酒店房型数据
INSERT INTO hotel_room (hotel_id, room_type, bed_type, room_size, max_guests, price_per_night, total_rooms, available_rooms, breakfast_included) VALUES
(1, '豪华大床房', '大床', 45, 2, 1280.00, 20, 15, 1),
(1, '标准双床房', '双床', 40, 2, 1180.00, 25, 20, 1),
(1, '行政套房', '大床', 80, 2, 2680.00, 5, 3, 1),
(2, '高级大床房', '大床', 28, 2, 458.00, 30, 25, 0),
(2, '标准双床房', '双床', 25, 2, 428.00, 25, 22, 0),
(3, '商务大床房', '大床', 22, 2, 268.00, 40, 35, 0),
(3, '标准双人房', '双床', 20, 2, 248.00, 35, 30, 0),
(4, '豪华湖景大床房', '大床', 50, 2, 1580.00, 15, 10, 1),
(4, '标准双床房', '双床', 42, 2, 1280.00, 20, 15, 1),
(5, '豪华大床房', '大床', 32, 2, 598.00, 25, 20, 0),
(5, '双床房', '双床', 28, 2, 558.00, 20, 18, 0),
(6, '豪华江景大床房', '大床', 55, 2, 2880.00, 10, 6, 1),
(6, '豪华套房', '大床', 100, 2, 5880.00, 3, 2, 1),
(7, '精选大床房', '大床', 25, 2, 358.00, 30, 28, 0),
(7, '双床房', '双床', 22, 2, 328.00, 25, 22, 0);

-- 初始化交通班次数据
INSERT INTO transportation (type, transport_no, departure_city, arrival_city, departure_station, arrival_station, departure_time, arrival_time, duration_minutes, price, total_seats, available_seats, carrier) VALUES
('FLIGHT', 'CA1234', '北京', '上海', '北京首都机场T3', '上海浦东机场T2', '2024-07-15 08:00:00', '2024-07-15 10:15:00', 135, 890.00, 180, 150, '中国国航'),
('FLIGHT', 'MU5678', '北京', '上海', '北京大兴机场', '上海虹桥机场T2', '2024-07-15 14:30:00', '2024-07-15 16:45:00', 135, 820.00, 200, 180, '东方航空'),
('FLIGHT', 'CA9876', '上海', '北京', '上海虹桥机场T2', '北京首都机场T3', '2024-07-20 09:00:00', '2024-07-20 11:20:00', 140, 920.00, 180, 160, '中国国航'),
('TRAIN', 'G1', '北京', '上海', '北京南站', '上海虹桥站', '2024-07-15 07:00:00', '2024-07-15 11:36:00', 276, 553.00, 1200, 1000, '中国铁路'),
('TRAIN', 'G5', '北京', '上海', '北京南站', '上海站', '2024-07-15 08:00:00', '2024-07-15 12:28:00', 268, 576.00, 1200, 1100, '中国铁路'),
('TRAIN', 'G2', '上海', '北京', '上海虹桥站', '北京南站', '2024-07-20 07:00:00', '2024-07-20 11:36:00', 276, 553.00, 1200, 900, '中国铁路'),
('FLIGHT', 'CA1357', '北京', '杭州', '北京首都机场T3', '杭州萧山机场T3', '2024-07-15 07:30:00', '2024-07-15 09:45:00', 135, 780.00, 180, 140, '中国国航'),
('TRAIN', 'G31', '北京', '杭州', '北京南站', '杭州东站', '2024-07-15 08:30:00', '2024-07-15 13:15:00', 285, 538.00, 1200, 1050, '中国铁路'),
('FLIGHT', 'CA2468', '杭州', '北京', '杭州萧山机场T3', '北京首都机场T3', '2024-07-20 10:00:00', '2024-07-20 12:15:00', 135, 800.00, 180, 150, '中国国航'),
('TRAIN', 'G32', '杭州', '北京', '杭州东站', '北京南站', '2024-07-20 08:00:00', '2024-07-20 12:28:00', 268, 538.00, 1200, 950, '中国铁路');
