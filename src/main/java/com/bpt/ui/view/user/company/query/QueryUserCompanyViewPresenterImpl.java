package com.bpt.ui.view.user.company.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import com.bpt.entity.UserCompany;
import com.bpt.service.UserCompanyService;
import com.bpt.util.KeyDecodeUtil;

@Component
@Scope("prototype")
public class QueryUserCompanyViewPresenterImpl implements QueryUserCompanyViewPresneter {

	@Autowired
	private UserCompanyService userCompanyService;

	private QueryUserCompanyView companyView;

	public QueryUserCompanyViewPresenterImpl() {

	}

	public QueryUserCompanyViewPresenterImpl(QueryUserCompanyViewImpl companyView) {
		this.companyView = companyView;
	}

	public void findAll() {
		List<UserCompany> list = userCompanyService.findAll();
		companyView.showCompanyList(list);
	}

	public void search(String condition) {
		if (condition.isEmpty()) {
			companyView.showCompanyList(userCompanyService.findAll());
		} else {
			Page<UserCompany> list = userCompanyService.findByAndCondition(KeyDecodeUtil.decode(condition), null);
			companyView.showCompanyList(list.getContent());
		}
	}
	
	public void delete(UserCompany elementData){
		userCompanyService.delete(elementData.getId());
	}
}
