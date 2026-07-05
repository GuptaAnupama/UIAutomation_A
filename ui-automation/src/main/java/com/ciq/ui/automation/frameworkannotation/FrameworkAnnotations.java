package com.ciq.ui.automation.frameworkannotation;

import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import com.ciq.ui.automation.enums.CategoryType;
import com.ciq.ui.automation.enums.Environment;
import com.ciq.ui.automation.enums.TestSuite;

/**
 * Method-level metadata for tests. Single source of truth for ExtentReports
 * categorization, suite assignment, and environment scoping. The
 * AnnotationTransformer listener bridges suites/environments to TestNG
 * groups and env-conditional execution at registration time.
 */
@Retention(RUNTIME)
@Target(METHOD)
@Documented
public @interface FrameworkAnnotations {
    String[] author();
    CategoryType[] category();
    TestSuite[] suites() default {};
    Environment[] environments() default { Environment.ALL };
    Environment[] excludeEnvironments() default { };
}
