package com.example.questionpaper.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 数据库升级器：在 DataInitializer 之前执行，检测表结构并执行 ALTER
 * 保证旧版本数据库升级到新版本时幂等、无损
 */
@Component
@Order(0)
public class DatabaseUpgrader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseUpgrader.class);

    private final JdbcTemplate jdbcTemplate;

    public DatabaseUpgrader(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) throws Exception {
        ensureAnswerIdCardColumn();
    }

    private void ensureAnswerIdCardColumn() {
        try {
            Integer cnt = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM information_schema.COLUMNS " +
                            "WHERE TABLE_SCHEMA = DATABASE() " +
                            "AND TABLE_NAME = 'answer' " +
                            "AND COLUMN_NAME = 'id_card'",
                    Integer.class);
            if (cnt != null && cnt > 0) {
                log.info("[DBUpgrade] answer.id_card 列已存在，跳过 ALTER");
                return;
            }
            log.info("[DBUpgrade] answer 表缺少 id_card 列，执行 ALTER TABLE answer ADD COLUMN id_card VARCHAR(18) AFTER name");
            jdbcTemplate.execute("ALTER TABLE answer ADD COLUMN id_card VARCHAR(18) COMMENT '答题人身份证号' AFTER name");
            log.info("[DBUpgrade] answer.id_card 列添加成功");
        } catch (Exception e) {
            // 打印完整堆栈，便于排查
            log.error("[DBUpgrade] ALTER answer.id_card 失败，请手动执行：ALTER TABLE answer ADD COLUMN id_card VARCHAR(18) COMMENT '答题人身份证号' AFTER name", e);
            // 启动不阻断，但记录严重告警
        }
    }
}
