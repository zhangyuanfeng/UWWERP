package com.bpt.aop.history;

public interface BaseEntity {

	/**
	 * 比较对象是否一样，比较的内容:对象的所有属性值
	 * 
	 * @param obj
	 * @return
	 */
	public boolean entityEqual(Object obj);

	/**
	 * 返回对象的主键：id
	 * 
	 * @return
	 */
	public Integer getId();

}
