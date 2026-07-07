package com.ciq.ui.automation.listeners;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;

import com.ciq.ui.automation.enums.Environment;
import com.ciq.ui.automation.enums.TestSuite;
import com.ciq.ui.automation.frameworkannotation.FrameworkAnnotations;
import com.ciq.ui.automation.frameworkannotation.FrameworkConfig;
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

        List<Environment> declared = Arrays.asList(fa.environments());
        List<Environment> excluded = Arrays.asList(fa.excludeEnvironments());
        boolean runsInAllEnvs = declared.contains(Environment.ALL);

        // --- groups (unchanged behaviour: env-* only for non-ALL tests, minus excluded) ---
        List<String> groups = new ArrayList<>();
        if (annotation.getGroups() != null) {
            groups.addAll(Arrays.asList(annotation.getGroups()));
        }
        for (TestSuite suite : fa.suites()) {
            groups.add(toGroupName(suite.name()));
        }
        if (!runsInAllEnvs) {
            for (Environment env : fa.environments()) {
                if (!excluded.contains(env)) {
                    groups.add("env-" + env.name());
                }
            }
        }
        if (!groups.isEmpty()) {
            annotation.setGroups(groups.toArray(new String[0]));
        }

        // --- applicable env set: appliesTo(X) = (ALL in declared || X in declared) && X not excluded ---
        Set<Environment> applicable = new LinkedHashSet<>();
        for (Environment e : Environment.values()) {
            if (e == Environment.ALL) continue;
            boolean included = runsInAllEnvs || declared.contains(e);
            if (included && !excluded.contains(e)) {
                applicable.add(e);
            }
        }
        if (applicable.isEmpty()) {           // e.g. environments={QA}, excludeEnvironments={QA}
            annotation.setEnabled(false);
            return;
        }

        // --- base target-env predicate: runs iff it applies to the resolved env ---
        Environment target = parseEnvOrNull(FrameworkConfig.resolveEnvOrNull());
        if (target != null && !applicable.contains(target)) {
            annotation.setEnabled(false);
            return;
        }

        // --- run-level CLI filters (JVM -D props only) ---
        Set<Environment> includeEnv = parseCsvEnvs(System.getProperty("includeEnv"));
        Set<Environment> excludeEnv = parseCsvEnvs(System.getProperty("excludeEnv"));
        if (!includeEnv.isEmpty() && includeEnv.stream().noneMatch(applicable::contains)) {
            annotation.setEnabled(false);
            return;
        }
        if (!excludeEnv.isEmpty() && excludeEnv.containsAll(applicable)) {
            annotation.setEnabled(false);
        }
    }

    private static String toGroupName(String enumName) {
        String lower = enumName.toLowerCase();
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    private static Environment parseEnvOrNull(String name) {
        if (name == null) return null;
        try {
            return Environment.valueOf(name.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static Set<Environment> parseCsvEnvs(String csv) {
        Set<Environment> out = new LinkedHashSet<>();
        if (csv == null || csv.isBlank()) return out;
        for (String tok : csv.split(",")) {
            String t = tok.trim().toUpperCase(Locale.ROOT);
            if (t.isEmpty()) continue;
            try {
                out.add(Environment.valueOf(t));
            } catch (IllegalArgumentException e) {
                System.err.println("[AnnotationTransformer] Ignoring unknown env in include/exclude filter: " + tok.trim());
            }
        }
        return out;
    }
}
