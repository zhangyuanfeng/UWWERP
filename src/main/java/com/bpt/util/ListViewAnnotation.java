package com.bpt.util;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
@Retention(RetentionPolicy.RUNTIME)
public @interface ListViewAnnotation {
	String pathName() default "";
//	FontAwesome pathIcon() default FontAwesome;
	String viewName() default "";
	String parentViewName() default "";
	Class rowEntityClass();
}
