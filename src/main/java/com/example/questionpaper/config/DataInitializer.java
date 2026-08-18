package com.example.questionpaper.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 生产环境数据初始化器
 * 应用启动时检测 department 表是否为空，为空则自动执行 data-prod.sql 初始化正式数据
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final JdbcTemplate jdbcTemplate;

    public DataInitializer(DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    @Override
    public void run(String... args) {
        try {
            Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM department", Integer.class);
            if (count != null && count > 0) {
                log.info("数据已存在（department 表 {} 条），跳过初始化", count);
                return;
            }

            log.info("检测到空库，开始执行正式数据初始化...");
            executeSqlFile("data-prod.sql");
            log.info("正式数据初始化完成");

            // 验证
            Integer deptCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM department", Integer.class);
            Integer questionCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM question", Integer.class);
            Integer optionCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM `option`", Integer.class);
            Integer configCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM system_config", Integer.class);
            log.info("初始化结果：部门 {} 条，题目 {} 条，选项 {} 条，系统配置 {} 条",
                    deptCount, questionCount, optionCount, configCount);

        } catch (Exception e) {
            log.error("正式数据初始化失败：{}", e.getMessage(), e);
            log.error("应用将继续启动，请手动检查数据库并执行 data-prod.sql");
        }
    }

    /**
     * 读取 classpath 下的 SQL 文件并逐条执行
     */
    private void executeSqlFile(String filename) throws Exception {
        Resource resource = new ClassPathResource(filename);
        if (!resource.exists()) {
            throw new RuntimeException("SQL 文件不存在：" + filename);
        }

        String sqlContent;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            sqlContent = reader.lines().collect(Collectors.joining("\n"));
        }

        // 按分号拆分 SQL 语句，过滤注释行和空行
        List<String> sqlStatements = splitSqlStatements(sqlContent);

        for (String sql : sqlStatements) {
            if (!sql.trim().isEmpty()) {
                jdbcTemplate.execute(sql);
            }
        }
    }

    /**
     * 将 SQL 文件内容按分号拆分为独立语句，过滤纯注释行
     */
    private List<String> splitSqlStatements(String content) {
        List<String> statements = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        for (String line : content.split("\n")) {
            String trimmed = line.trim();
            // 跳过纯注释行
            if (trimmed.startsWith("--") || trimmed.isEmpty()) {
                continue;
            }
            current.append(line).append("\n");

            // 以分号结尾表示一条完整 SQL
            if (trimmed.endsWith(";")) {
                String sql = current.toString().trim();
                if (!sql.isEmpty()) {
                    statements.add(sql.substring(0, sql.length() - 1));
                }
                current = new StringBuilder();
            }
        }

        return statements;
    }
}
