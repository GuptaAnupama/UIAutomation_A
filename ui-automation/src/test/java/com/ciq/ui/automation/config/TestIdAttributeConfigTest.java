package com.ciq.ui.automation.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.Test;

import com.ciq.ui.automation.enums.ConfigProperties;
import com.ciq.ui.automation.utils.PropertyUtils;

/**
 * Guards the configurable test-id attribute. The framework defaults to
 * "data-testid"; PlaywrightManager applies it via selectors().setTestIdAttribute().
 */
public class TestIdAttributeConfigTest {

    @Test
    public void testIdAttributeDefaultsToDataTestId() {
        String value = PropertyUtils.getValue(ConfigProperties.TESTIDATTRIBUTE);
        assertThat(value).isEqualTo("data-testid");
    }
}
