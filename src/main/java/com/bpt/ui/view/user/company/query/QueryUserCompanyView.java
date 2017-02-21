package com.bpt.ui.view.user.company.query;

import java.util.List;

import com.bpt.entity.UserCompany;

public interface QueryUserCompanyView {

	public void setPresenter(QueryUserCompanyViewPresenterImpl presenter);

	public QueryUserCompanyViewPresenterImpl getPresenter();

	public void search();

	public void showCompanyList(List<UserCompany> list);
}
