package com.bpt.ui.view.user.company.create;

import java.util.List;

import com.bpt.entity.UserCompany;

public interface CreateUserCompanyPresenter {
	
	public void submit(List<UserCompany> userCompanys);
	
	public List<UserCompany> getUserCompanyList();
}
