package com.bpt.ui.view.company.query;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.service.CompanyService;
import com.bpt.util.KeyDecodeUtil;

@Component
@Scope("prototype")
public class QueryCompanyViewPresenterImpl implements QueryCompanyViewPresneter {

	@Autowired
	private CompanyService companyService;

	private QueryCompanyView companyView;

	public QueryCompanyViewPresenterImpl() {

	}

	public QueryCompanyViewPresenterImpl(QueryCompanyViewImpl companyView) {
		this.companyView = companyView;
	}

	public void findAll() {
		Page<Company> list = companyService.findAll(companyView.getPageable());
		companyView.showPartyList(list);
	}

	public void delete(Integer companyId) {
		companyService.delete(companyId);
		Page<Company> list = companyService.findAll(companyView.getPageable());
		companyView.showPartyList(list);
	}

	public void search(String condition) {
		if (condition.isEmpty()) {
			companyView.showPartyList(companyService.findAll(companyView.getPageable()));
		} else {
			Page<Company> list = companyService.findByAndCondition(KeyDecodeUtil.decode(condition), companyView.getPageable());
			companyView.showPartyList(list);
		}
	}

}
