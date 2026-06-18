package com.mycompany.pbl.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.test.util.ReflectionTestUtils;

class DatabaseSetupConfigTest {

    @Test
    void logsFileDatabaseMode() throws Exception {
        DatabaseSetupConfig config = new DatabaseSetupConfig();
        ReflectionTestUtils.setField(config, "datasourceUrl",
                "jdbc:h2:file:./data/syncstay;DB_CLOSE_DELAY=-1");
        config.run(new DefaultApplicationArguments(new String[0]));
    }

    @Test
    void logsInMemoryMode() throws Exception {
        DatabaseSetupConfig config = new DatabaseSetupConfig();
        ReflectionTestUtils.setField(config, "datasourceUrl",
                "jdbc:h2:mem:syncstay;DB_CLOSE_DELAY=-1");
        config.run(new DefaultApplicationArguments(new String[0]));
    }

    @Test
    void logsMysqlMode() throws Exception {
        DatabaseSetupConfig config = new DatabaseSetupConfig();
        ReflectionTestUtils.setField(config, "datasourceUrl",
                "jdbc:mysql://localhost:3306/syncstay?password=secret");
        config.run(new DefaultApplicationArguments(new String[0]));
    }

    @Test
    void logsGenericUrl() throws Exception {
        DatabaseSetupConfig config = new DatabaseSetupConfig();
        ReflectionTestUtils.setField(config, "datasourceUrl", "jdbc:postgresql://localhost/db");
        config.run(new DefaultApplicationArguments(new String[0]));
    }
}
