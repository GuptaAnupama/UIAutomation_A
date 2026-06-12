package com.ciq.ui.automation.listeners;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;

import com.ciq.ui.automation.enums.Environment;
import com.ciq.ui.automation.enums.TestSuite;
import com.ciq.ui.automation.frameworkannotation.FrameworkAnnotations;
import com.ciq.ui.automation.utils.DataProviderUtils;

public class AnnotationTransformer implements IAnnotationTransformer {

    @SuppressWarnings("rawtypes")
    @Override
    public void transform(ITestAnnotation annotation, Class testClass,
                          Constructor testConstructor, Method testMethod) {
        annotation.setDataProvider("getData");
        annotation.setDataProviderClass(DataProviderUtils.class);
        annotation.setRetryAnalyzer(RetryFailedTests.class);

        if (testMethod == null) return;
        FrameworkAnnotations fa = testMethod.getAnnotation(FrameworkAnnotations.class);
        if (fa == null) return;

        List<String> groups = new ArrayList<>();
        if (annotation.getGroups() != null) {
            groups.addAll(Arrays.asList(annotation.getGroups()));
        }
        for (TestSuite suite : fa.suites()) {
            groups.add(toGroupName(suite.name()));
        }
        boolean runsInAllEnvs = Arrays.asList(fa.environments()).contains(Environment.ALL);
        String currentEnv = System.getProperty("env");
        if (!runsInAllEnvs) {
            for (Environment env : fa.environments()) {
                groups.add("env-" + env.name());
            }
            if (currentEnv != null && !currentEnv.isEmpty()) {
                boolean matchesCurrent = Arrays.stream(fa.environments())
                    .anyMatch(e -> e.name().equalsIgnoreCase(currentEnv));
                if (!matchesCurrent) {
                    annotation.setEnabled(false);
                }
            }
        }
        if (!groups.isEmpty()) {
            annotation.setGroups(groups.toArray(new String[0]));
        }
    }

    private static String toGroupName(String enumName) {
        String lower = enumName.toLowerCase();
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }
}
