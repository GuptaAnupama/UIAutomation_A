package com.ciq.perf.automation.frameworkannotation;

import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import com.ciq.perf.automation.enums.CategoryType;


/**
 * <p>Framework Annotation is user built annotation which is annotated on top of test methods 
 * to log the author details and category details to the extent report.</p>
 * 
 * <p>Runtime retention value indicate that this annotation will be available at run time for
 * reflection operations.</p>
 **/

@Retention(RUNTIME)
@Target(METHOD)
@Documented

public @interface FrameworkAnnotations {
	
	/**
	 * @return Store author name who created test as String[]
	 */
	
	public String[] author();
	
	/**
	 * @return Stores the category in form of Enum Array.
	 */
	public CategoryType[] category();


}
