package com.ciq.ui.automation.frameworkannotation;

public class FrameworkConfigTest {

    @org.testng.annotations.Test
    public void resolveEnvOrNullUsesSystemPropertyUppercased() {
        System.setProperty("env", "demo");
        try {
            org.assertj.core.api.Assertions.assertThat(
                com.ciq.ui.automation.frameworkannotation.FrameworkConfig.resolveEnvOrNull())
                .isEqualTo("DEMO");
        } finally {
            System.clearProperty("env");
        }
    }

    @org.testng.annotations.Test
    public void resolveEnvOrNullFallsBackToConfigWhenNoSystemProperty() {
        System.clearProperty("env");
        // config.properties ships automation_dev_env=qa
        org.assertj.core.api.Assertions.assertThat(
            com.ciq.ui.automation.frameworkannotation.FrameworkConfig.resolveEnvOrNull())
            .isEqualTo("QA");
    }

}
