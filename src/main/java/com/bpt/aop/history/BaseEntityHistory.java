package com.bpt.aop.history;

import java.util.Date;

import com.bpt.entity.User;

public interface BaseEntityHistory {

	/**
	 * 粘贴
	 * 
	 * @param obj
	 */
	public void paste(Object obj);

	public void setVersion(Integer version);

	public void setUpdateUser(User user);

	public void setUpdateDate(Date date);
}
