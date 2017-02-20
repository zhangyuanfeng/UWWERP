package com.bpt.ui.view.company.query;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.bpt.entity.Company;

public interface QueryCompanyView {

	public void initCompanyType(Integer companyTypeId);
	
	public void setPresenter(QueryCompanyViewPresenterImpl presenter);

	public void delete(Integer companyId);

	public QueryCompanyViewPresenterImpl getPresenter();

	public void search();

	public void showCompanyList(Page<Company> list);

	public Pageable getPageable();
	
	// 2017-02-20 BE-46
	public void showCompanyList(List<Company> list);
}
