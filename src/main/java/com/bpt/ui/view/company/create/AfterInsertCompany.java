package com.bpt.ui.view.company.create;

import com.bpt.entity.Company;

public interface AfterInsertCompany {

	// 当新增公司后调用
	public void afterInsert(Company company);
}
