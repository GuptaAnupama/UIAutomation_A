package com.ciq.ui.automation.listeners;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Method;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.ITestAnnotation;
import org.testng.annotations.Test;

import com.ciq.ui.automation.enums.CategoryType;
import com.ciq.ui.automation.enums.Environment;
import com.ciq.ui.automation.enums.TestSuite;
import com.ciq.ui.automation.frameworkannotation.FrameworkAnnotations;

public class AnnotationTransformerTest {

    @Test
    public void addsSanityGroupWhenSanitySuiteAnnotated() throws Exception {
        AnnotationTransformer transformer = new AnnotationTransformer();
        ITestAnnotation annotation = mock(ITestAnnotation.class);
        when(annotation.getGroups()).thenReturn(new String[] { "UITest" });
        Method method = TestFixtures.class.getDeclaredMethod("sanityOnlyTest");

        transformer.transform(annotation, null, null, method);

        ArgumentCaptor<String[]> captor = ArgumentCaptor.forClass(String[].class);
        verify(annotation).setGroups(captor.capture());
        assertThat(captor.getValue()).contains("Sanity");
    }

    @Test
    public void addsEnvQaGroupWhenQaEnvironmentAnnotated() throws Exception {
        AnnotationTransformer transformer = new AnnotationTransformer();
        ITestAnnotation annotation = mock(ITestAnnotation.class);
        when(annotation.getGroups()).thenReturn(new String[] { "UITest" });
        Method method = TestFixtures.class.getDeclaredMethod("qaOnlyTest");

        transformer.transform(annotation, null, null, method);

        ArgumentCaptor<String[]> captor = ArgumentCaptor.forClass(String[].class);
        verify(annotation).setGroups(captor.capture());
        assertThat(captor.getValue()).contains("env-QA");
    }

    @Test
    public void disablesTestWhenSystemEnvDoesNotMatch() throws Exception {
        System.setProperty("env", "DEMO");
        try {
            AnnotationTransformer transformer = new AnnotationTransformer();
            ITestAnnotation annotation = mock(ITestAnnotation.class);
            when(annotation.getGroups()).thenReturn(new String[] { "UITest" });
            Method method = TestFixtures.class.getDeclaredMethod("qaOnlyTest");

            transformer.transform(annotation, null, null, method);

            verify(annotation).setEnabled(false);
        } finally {
            System.clearProperty("env");
        }
    }

    @Test
    public void leavesTestEnabledWhenEnvironmentsContainsAll() throws Exception {
        System.setProperty("env", "PROD");
        try {
            AnnotationTransformer transformer = new AnnotationTransformer();
            ITestAnnotation annotation = mock(ITestAnnotation.class);
            when(annotation.getGroups()).thenReturn(new String[] { "UITest" });
            Method method = TestFixtures.class.getDeclaredMethod("anyEnvTest");

            transformer.transform(annotation, null, null, method);

            verify(annotation, org.mockito.Mockito.never()).setEnabled(false);
        } finally {
            System.clearProperty("env");
        }
    }

    private static class TestFixtures {
        @FrameworkAnnotations(
            author = {"unit"},
            category = { CategoryType.Login },
            suites = { TestSuite.SANITY }
        )
        void sanityOnlyTest() {}

        @FrameworkAnnotations(
            author = {"unit"},
            category = { CategoryType.Login },
            environments = { Environment.QA }
        )
        void qaOnlyTest() {}

        @FrameworkAnnotations(
            author = {"unit"},
            category = { CategoryType.Login }
        )
        void anyEnvTest() {}  // defaults to environments = { ALL }

        @FrameworkAnnotations(
            author = {"unit"},
            category = { CategoryType.Login },
            excludeEnvironments = { Environment.PROD }
        )
        void allButProdTest() {}   // environments defaults to { ALL }

        @FrameworkAnnotations(
            author = {"unit"},
            category = { CategoryType.Login },
            environments = { Environment.QA },
            excludeEnvironments = { Environment.QA }
        )
        void impossibleTest() {}   // include QA, exclude QA -> applies to nothing
    }

    @Test
    public void disablesAllTestOnlyWhenExcludeCoversEveryApplicableEnv() throws Exception {
        System.setProperty("env", "PROD");
        try {
            AnnotationTransformer t = new AnnotationTransformer();
            ITestAnnotation ann = mock(ITestAnnotation.class);
            when(ann.getGroups()).thenReturn(new String[] { "UITest" });
            Method m = TestFixtures.class.getDeclaredMethod("allButProdTest");
            t.transform(ann, null, null, m);
            verify(ann).setEnabled(false);   // PROD excluded, target=PROD -> disabled
        } finally {
            System.clearProperty("env");
        }
    }

    @Test
    public void keepsAllButProdTestUnderQa() throws Exception {
        System.setProperty("env", "QA");
        try {
            AnnotationTransformer t = new AnnotationTransformer();
            ITestAnnotation ann = mock(ITestAnnotation.class);
            when(ann.getGroups()).thenReturn(new String[] { "UITest" });
            Method m = TestFixtures.class.getDeclaredMethod("allButProdTest");
            t.transform(ann, null, null, m);
            verify(ann, org.mockito.Mockito.never()).setEnabled(false);
        } finally {
            System.clearProperty("env");
        }
    }

    @Test
    public void disablesImpossibleTest() throws Exception {
        AnnotationTransformer t = new AnnotationTransformer();
        ITestAnnotation ann = mock(ITestAnnotation.class);
        when(ann.getGroups()).thenReturn(new String[] { "UITest" });
        Method m = TestFixtures.class.getDeclaredMethod("impossibleTest");
        t.transform(ann, null, null, m);
        verify(ann).setEnabled(false);
    }

    @Test
    public void excludeEnvCliDropsQaOnlyButKeepsAll() throws Exception {
        System.setProperty("env", "QA");
        System.setProperty("excludeEnv", "QA");
        try {
            AnnotationTransformer t = new AnnotationTransformer();
            // ALL test: applies to {QA,DEMO,PERF,PROD}; excludeEnv=QA does NOT cover all -> kept
            ITestAnnotation allAnn = mock(ITestAnnotation.class);
            when(allAnn.getGroups()).thenReturn(new String[] { "UITest" });
            t.transform(allAnn, null, null, TestFixtures.class.getDeclaredMethod("anyEnvTest"));
            verify(allAnn, org.mockito.Mockito.never()).setEnabled(false);
            // QA-only test: applicable={QA}, excludeEnv=QA covers every applicable env -> dropped
            ITestAnnotation qaAnn = mock(ITestAnnotation.class);
            when(qaAnn.getGroups()).thenReturn(new String[] { "UITest" });
            t.transform(qaAnn, null, null, TestFixtures.class.getDeclaredMethod("qaOnlyTest"));
            verify(qaAnn).setEnabled(false);
        } finally {
            System.clearProperty("env");
            System.clearProperty("excludeEnv");
        }
    }

    @Test
    public void includeEnvCliDisablesWhenNoApplicableMatch() throws Exception {
        System.setProperty("env", "QA");
        System.setProperty("includeEnv", "DEMO");
        try {
            AnnotationTransformer t = new AnnotationTransformer();
            // qaOnlyTest applies to {QA}; includeEnv=DEMO has no overlap -> disabled
            ITestAnnotation ann = mock(ITestAnnotation.class);
            when(ann.getGroups()).thenReturn(new String[] { "UITest" });
            t.transform(ann, null, null, TestFixtures.class.getDeclaredMethod("qaOnlyTest"));
            verify(ann).setEnabled(false);
        } finally {
            System.clearProperty("env");
            System.clearProperty("includeEnv");
        }
    }
}
