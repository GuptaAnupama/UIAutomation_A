package com.ciq.ui.automation.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import com.ciq.ui.automation.frameworkannotation.FrameworkConfig;

/**
 * Verifies env-resolution chain in FrameworkConfig:
 *   -Denv=<X>  > config.properties automation_dev_env > IllegalStateException (fail loud)
 */
public class FrameworkConfigTest {

    @AfterMethod
    public void clearEnvSystemProperty() {
        System.clearProperty("env");
    }

    @Test
    public void systemPropertyEnvWins() {
        System.setProperty("env", "qa");
        String url = FrameworkConfig.baseUrl();
        assertThat(url).contains("qa.constructiviq.com");
    }

    @Test
    public void automationDevEnvFromConfigDrivesWhenNoSystemEnv() {
        // config.properties has `automation_dev_env=qa`; -Denv is cleared by @AfterMethod
        System.clearProperty("env");
        String url = FrameworkConfig.baseUrl();
        assertThat(url).contains("qa.constructiviq.com");
    }
}
