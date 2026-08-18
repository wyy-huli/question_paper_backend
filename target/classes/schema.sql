-- ============================================================
-- 建表脚本（执行前注意：DROP TABLE语句会清空所有数据，仅供首次初始化或重置使用！）
-- 生产环境：以下10行DROP TABLE默认不执行，需要清库时手动删除前面的--开启
-- ============================================================
-- DROP TABLE IF EXISTS answer_option;
-- DROP TABLE IF EXISTS answer_detail;
-- DROP TABLE IF EXISTS answer;
-- DROP TABLE IF EXISTS visit_log;
-- DROP TABLE IF EXISTS `option`;
-- DROP TABLE IF EXISTS question;
-- DROP TABLE IF EXISTS employee;
-- DROP TABLE IF EXISTS department;
-- DROP TABLE IF EXISTS system_config;

-- 部门表（二级结构）
CREATE TABLE IF NOT EXISTS department (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '部门ID',
    name VARCHAR(100) NOT NULL COMMENT '部门名称',
    parent_id BIGINT DEFAULT 0 COMMENT '上级部门ID（0表示一级部门）',
    level TINYINT NOT NULL COMMENT '层级（1=一级部门，2=二级部门）',
    sort_order INT DEFAULT 0 COMMENT '排序',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除（0=否，1=是）',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_parent_id (parent_id),
    KEY idx_level (level)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- 员工表
CREATE TABLE IF NOT EXISTS employee (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '员工ID',
    name VARCHAR(50) NOT NULL COMMENT '员工姓名',
    dept_id BIGINT NOT NULL COMMENT '所属部门ID',
    sort_order INT DEFAULT 0 COMMENT '排序',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除（0=否，1=是）',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (dept_id) REFERENCES department(id),
    KEY idx_dept_id (dept_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工表';

-- 题目表（含版本控制）
CREATE TABLE IF NOT EXISTS question (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '题目ID',
    title VARCHAR(500) NOT NULL COMMENT '题目内容',
    type VARCHAR(20) NOT NULL COMMENT '题目类型（single=单选，multiple=多选）',
    sort_order INT NOT NULL COMMENT '排序',
    version INT DEFAULT 1 COMMENT '版本号（修改时递增）',
    is_active TINYINT DEFAULT 1 COMMENT '是否当前版本（1=是，0=否）',
    has_other TINYINT DEFAULT 0 COMMENT '是否有"其他"选项（0=否，1=是）',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_version_active (version, is_active),
    KEY idx_sort_order (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题目表';

-- 选项表
CREATE TABLE IF NOT EXISTS `option` (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '选项ID',
    question_id BIGINT NOT NULL COMMENT '所属题目ID',
    content VARCHAR(200) NOT NULL COMMENT '选项内容',
    sort_order INT NOT NULL COMMENT '排序',
    version INT DEFAULT 1 COMMENT '版本号（与题目版本同步）',
    is_other TINYINT DEFAULT 0 COMMENT '是否为"其他"选项（0=否，1=是）',
    is_active TINYINT DEFAULT 1 COMMENT '是否当前版本（1=是，0=否）',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (question_id) REFERENCES question(id),
    KEY idx_question_id (question_id),
    KEY idx_version (version),
    KEY idx_is_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='选项表';

-- 答题记录表（支持多次提交）
CREATE TABLE IF NOT EXISTS answer (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '答题记录ID',
    name VARCHAR(50) NOT NULL COMMENT '答题人姓名',
    id_card VARCHAR(18) COMMENT '答题人身份证号',
    dept_id BIGINT NOT NULL COMMENT '所属部门ID',
    status VARCHAR(20) DEFAULT 'visited' COMMENT '答题状态（visited=已访问，saved=已保存，submitted=已提交）',
    question_version INT NOT NULL COMMENT '答题时的题目版本',
    submit_time DATETIME COMMENT '提交时间',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '首次访问时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后保存时间',
    FOREIGN KEY (dept_id) REFERENCES department(id),
    KEY idx_name_dept (name, dept_id),
    KEY idx_status (status),
    KEY idx_submit_time (submit_time),
    KEY idx_question_version (question_version)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='答题记录表';

-- 答题详情表
CREATE TABLE IF NOT EXISTS answer_detail (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '详情ID',
    answer_id BIGINT NOT NULL COMMENT '答题记录ID',
    question_id BIGINT NOT NULL COMMENT '题目ID',
    other_text VARCHAR(500) COMMENT '其他选项补充内容',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (answer_id) REFERENCES answer(id),
    FOREIGN KEY (question_id) REFERENCES question(id),
    KEY idx_answer_id (answer_id),
    KEY idx_question_id (question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='答题详情表';

-- 答题选项关联表
CREATE TABLE IF NOT EXISTS answer_option (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '关联ID',
    answer_detail_id BIGINT NOT NULL COMMENT '答题详情ID',
    option_id BIGINT NOT NULL COMMENT '选项ID',
    is_other TINYINT DEFAULT 0 COMMENT '是否为"其他"选项（0=否，1=是）',
    FOREIGN KEY (answer_detail_id) REFERENCES answer_detail(id),
    FOREIGN KEY (option_id) REFERENCES `option`(id),
    KEY idx_detail_id (answer_detail_id),
    KEY idx_option_id (option_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='答题选项关联表';

-- 访问日志表
CREATE TABLE IF NOT EXISTS visit_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '日志ID',
    ip_address VARCHAR(50) COMMENT '访问IP',
    visit_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '访问时间',
    answer_id BIGINT COMMENT '关联的答题记录ID（填写姓名部门后关联）',
    KEY idx_visit_time (visit_time),
    KEY idx_answer_id (answer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='访问日志表';

-- 部门IP网段表
CREATE TABLE IF NOT EXISTS dept_ip_range (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    dept_id BIGINT NOT NULL COMMENT '二级部门ID',
    cidr VARCHAR(50) NOT NULL COMMENT 'CIDR网段，如 157.8.90.0/27',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (dept_id) REFERENCES department(id),
    KEY idx_dept_id (dept_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门IP网段表';

-- 系统配置表
CREATE TABLE IF NOT EXISTS system_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '配置ID',
    config_key VARCHAR(50) NOT NULL UNIQUE COMMENT '配置键',
    config_value VARCHAR(500) COMMENT '配置值',
    description VARCHAR(200) COMMENT '配置说明',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 调研参与者白名单表
CREATE TABLE IF NOT EXISTS participant (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    id_card VARCHAR(18) NOT NULL COMMENT '身份证号',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_name_idcard (name, id_card)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='调研参与者白名单';
