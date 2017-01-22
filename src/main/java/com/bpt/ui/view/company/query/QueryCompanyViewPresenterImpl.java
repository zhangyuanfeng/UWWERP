package com.bpt.ui.view.company.query;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.service.CompanyService;
import com.bpt.service.ItemService;
import com.bpt.util.Condition;
import com.bpt.util.KeyDecodeUtil;

@Component
@Scope("prototype")
public class QueryCompanyViewPresenterImpl implements QueryCompanyViewPresneter {

	private Item companyType;
	
	@Autowired
	private ItemService itemService;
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
/*		if (condition.isEmpty()) {
			companyView.showPartyList(companyService.findAll(companyView.getPageable()));
		} else {
			Page<Company> list = companyService.findByAndCondition(KeyDecodeUtil.decode(condition), companyView.getPageable());
			companyView.showPartyList(list);
		}
*/	
		if (condition.isEmpty()) {
			companyView.showPartyList(companyService.findByCompanyTypeId(companyType.getId(), companyView.getPageable()));
		} else {
			List<Condition> conditionList = new ArrayList<Condition>();
			conditionList.addAll(KeyDecodeUtil.decode(companyType.getId().toString()));
			conditionList.addAll(KeyDecodeUtil.decode(condition));
			
			Page<Company> list = companyService.findByCompanyTypeAndCondition(conditionList, companyView.getPageable());
			companyView.showPartyList(list);
		}
		
	}

	@Override
	public void initCompanyType(Integer companyTypeId) {
		companyType = itemService.findById(companyTypeId);
	}

	public Item getCompanyType() {
		return this.companyType;
	}
}
