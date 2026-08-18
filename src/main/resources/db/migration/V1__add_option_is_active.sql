-- 为 option 表添加 is_active 字段（版本控制）
-- 执行时间：首次部署版本控制功能时执行

-- 添加 is_active 字段
ALTER TABLE `option` ADD COLUMN IF NOT EXISTS is_active TINYINT DEFAULT 1 COMMENT '是否当前版本（1=是，0=否）';

-- 添加索引
ALTER TABLE `option` ADD INDEX IF NOT EXISTS idx_is_active (is_active);

-- 将所有现有选项标记为生效
UPDATE `option` SET is_active = 1 WHERE is_active IS NULL;