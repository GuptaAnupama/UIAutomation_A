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
    }
}
