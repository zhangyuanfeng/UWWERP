package com.bpt.ui.view.company.query;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.bpt.entity.Company;

public interface QueryCompanyView {

	public void initCompanyType(Integer companyTypeId);
	
	public void setPresenter(QueryCompanyViewPresenterImpl presenter);

	public void delete(Integer companyId);

	public QueryCompanyViewPresenterImpl getPresenter();

	public void search();

	public void showPartyList(Page<Company> list);

	public Pageable getPageable();
}
