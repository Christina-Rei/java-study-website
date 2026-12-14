package com.zhixue.init;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据库初始化器。
 *
 * <p>应用启动时检测空库，自动执行：
 * <ol>
 *   <li>{@code schema.sql}：建库建表、CHECK 约束、统计视图、触发器；</li>
 *   <li>{@code seed.sql}：导入种子数据（56 知识点 / 36 详解 / 9 片段 / 8 题目 / 演示用户）。</li>
 * </ol>
 * 幂等：仅当 {@code knowledge_point} 表不存在时建表，仅当该表为空时导入种子数据，
 * 重复启动不会重复插入。脚本按行读取并支持 mysql 客户端风格的 {@code DELIMITER} 指令（触发器场景）。</p>
 */
@Component
public class DatabaseInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseInitializer.class);

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    @Value("${zhixue.db.init-enabled:true}")
    private boolean initEnabled;

    @Value("${zhixue.db.init-schema:db/schema.sql}")
    private String schemaPath;

    @Value("${zhixue.db.init-seed:db/seed.sql}")
    private String seedPath;

    public DatabaseInitializer(DataSource dataSource, JdbcTemplate jdbcTemplate) {
        this.dataSource = dataSource;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (!initEnabled) {
            log.info("[数据库初始化] 已关闭 (zhixue.db.init-enabled=false)");
            return;
        }
        if (!tableExists("knowledge_point")) {
            log.info("[数据库初始化] 首次启动，执行 {} 建库建表...", schemaPath);
            runScript(new ClassPathResource(schemaPath));
        }
        if (tableExists("knowledge_point") && count("knowledge_point") == 0) {
            log.info("[数据库初始化] 知识库为空，执行 {} 导入种子数据...", seedPath);
            runScript(new ClassPathResource(seedPath));
        }
        runScript(new ClassPathResource("db/assistant.sql"));
        log.info("[数据库初始化] 完成。");
    }

    private boolean tableExists(String table) {
        Integer c = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = ?",
                Integer.class, table);
        return c != null && c > 0;
    }

    private long count(String table) {
        Long c = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM `" + table + "`", Long.class);
        return c == null ? 0 : c;
    }

    /**
     * 逐语句执行 SQL 脚本。
     * <p>分割规则：按行读取；遇到 {@code DELIMITER <x>} 指令切换语句分隔符；
     * 当一行以当前分隔符结尾时视为一条完整语句并执行。
     * 因此触发器（{@code BEGIN ... END$$}）内部的 {@code ;} 不会造成错误拆分。</p>
     */
    private void runScript(ClassPathResource resource) throws Exception {
        List<String> statements = new ArrayList<>();
        String delimiter = ";";
        StringBuilder buffer = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.toUpperCase().startsWith("DELIMITER")) {
                    delimiter = trimmed.substring("DELIMITER".length()).trim();
                    continue;
                }
                if (trimmed.isEmpty() || trimmed.startsWith("--") || trimmed.startsWith("#")) {
                    continue;
                }
                buffer.append(line).append('\n');
                if (trimmed.endsWith(delimiter)) {
                    String sql = buffer.toString();
                    sql = sql.substring(0, sql.length() - delimiter.length() - 1).trim();
                    if (!sql.isEmpty()) {
                        statements.add(sql);
                    }
                    buffer.setLength(0);
                }
            }
        }

        try (Connection conn = dataSource.getConnection(); Statement st = conn.createStatement()) {
            for (String sql : statements) {
                // JDBC 已选择目标数据库，避免切回脚本默认库。
                if (sql.startsWith("CREATE DATABASE ") || sql.startsWith("USE ")) continue;
                if (sql.startsWith("ALTER TABLE ai_") && sql.contains("ADD COLUMN")) {
                    String[] words = sql.split("\\s+");
                    try (var rs = conn.getMetaData().getColumns(conn.getCatalog(), null, words[2], words[5])) {
                        if (rs.next()) continue;
                    }
                }
                st.execute(sql);
            }
        }
        log.info("[数据库初始化] 已执行 {} 条语句 ({})", statements.size(), resource.getFilename());
    }
}
