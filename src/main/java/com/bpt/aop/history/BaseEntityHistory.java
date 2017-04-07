package com.bpt.aop.history;

import java.util.Date;

public interface BaseEntityHistory {

	/**
	 * 粘贴
	 * 
	 * @param obj
	 */
	public void paste(Object obj);

	public void setVersion(Integer version);

	public void setUpdateUserId(Integer userId);

	public void setUpdateDate(Date date);

	public void setOperationType(Integer type);
}
