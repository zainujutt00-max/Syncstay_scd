package com.mycompany.pbl.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class BrowserLauncherTest {

    @AfterEach
    void clearProperty() {
        System.clearProperty("syncstay.openBrowser");
    }

    @Test
    void skipsBrowserWhenPropertyUnset() {
        BrowserLauncher launcher = new BrowserLauncher();
        ReflectionTestUtils.setField(launcher, "serverPort", 8080);
        System.clearProperty("syncstay.openBrowser");
        launcher.onApplicationEvent(null);
    }

    @Test
    void attemptsBrowserWhenPropertyTrue() {
        BrowserLauncher launcher = new BrowserLauncher();
        ReflectionTestUtils.setField(launcher, "serverPort", 8080);
        System.setProperty("syncstay.openBrowser", "true");
        launcher.onApplicationEvent(null);
    }
}
