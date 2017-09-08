package com.bpt.ui.component;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 该注解用来扩展Table的功能，当Table中的某一列为主键或者编号时，你想点击它来打开或跳转到相应的界面的场景下可以使用该注解。
 * 
 * @author 宋永
 *
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface EntityKey {

	public enum KeyType {
		ID, CODE;
	}

	/**
	 * Key的类型，有的是主键id，有的是编码code.
	 * 
	 * @author 宋永
	 *
	 */
	public KeyType keyType();

	public enum EntityType {
		CONTRACT, LC, COST, INVOICE, PAYMENT;
	}

	/**
	 * Entity的类型，常见的罗列了几种，如Contract, LC, COST, INVOICE, PAYMENT等。
	 * 
	 * @author 宋永
	 *
	 */
	public EntityType entityType();

	public enum ViewType {
		VIEW, WINDOW;
	}

	/**
	 * 展示界面的类型，可能是View,可能是Window
	 * 
	 * @author 宋永
	 *
	 */
	public ViewType viewType();

	/**
	 * 界面的名称
	 * 
	 * @return
	 */
	public String viewName();
}
