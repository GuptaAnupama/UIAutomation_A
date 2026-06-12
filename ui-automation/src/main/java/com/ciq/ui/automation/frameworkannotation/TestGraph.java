package com.ciq.ui.automation.frameworkannotation;

import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

/**
 * Dependency-graph metadata for a test (class or method). Mirrored from QMetry
 * custom fields. Edges are built from ACTION/state fields only — verification
 * (expectedResult) never participates in dependencies.
 */
@Retention(RUNTIME)
@Target({ TYPE, METHOD })
@Documented
public @interface TestGraph {
    String pageUnderTest()      default "";
    String[] pagesTouched()     default {};
    String[] dependsOn()        default {};   // other test refs whose ACTION steps must run first
    String[] produces()         default {};   // state/data artifacts created by action steps
    String[] consumes()         default {};   // state/data artifacts required
    String[] requirementLinks() default {};   // Jira keys (CIQ-XXXX)
    String precondition()       default "";
    String postcondition()      default "";
}
