package com.mycompany.pbl.config;

import java.nio.file.Files;
import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class DatabaseSetupConfig implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseSetupConfig.class);

    @Value("${spring.datasource.url}")
    private String datasourceUrl;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (datasourceUrl != null && datasourceUrl.contains("h2:file")) {
            Path dataDir = Path.of("data");
            if (!Files.exists(dataDir)) {
                Files.createDirectories(dataDir);
            }
            log.info("Database: syncstay (H2 file at {}/syncstay.mv.db)", dataDir.toAbsolutePath());
            log.info("H2 console: http://localhost:8080/h2-console — JDBC URL: jdbc:h2:file:./data/syncstay");
        } else if (datasourceUrl != null && datasourceUrl.contains("h2:mem")) {
            log.info("Database: syncstay (in-memory H2 — data clears when the app stops)");
        } else if (datasourceUrl != null && datasourceUrl.contains("mysql")) {
            log.info("Database: syncstay (MySQL) — {}", maskPassword(datasourceUrl));
        } else {
            log.info("Database URL: {}", datasourceUrl);
        }
    }

    private static String maskPassword(String url) {
        return url.replaceAll("password=[^&]*", "password=***");
    }
}
