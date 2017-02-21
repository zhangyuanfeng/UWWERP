package com.bpt.ui.view.user.company.create;

import java.util.List;

import com.bpt.entity.UserCompany;

public interface CreateUserCompanyWindow {
	
	public void showInfo(String info);

	public void submitAfter();
	
	public void submitEnable();
	
	public void setUserCompanyList(List<UserCompany> userCompanyList);
}
