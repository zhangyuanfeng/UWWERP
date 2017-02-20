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
//		2017-02-20 BE-46
//		Page<Company> list = companyService.findAll(companyView.getPageable());
		List<Company> list = companyService.findAll();
		companyView.showCompanyList(list);
	}

	public void delete(Integer companyId) {
		companyService.delete(companyId);
		Page<Company> list = companyService.findAll(companyView.getPageable());
		companyView.showCompanyList(list.getContent());
	}

	public void search(String condition) {
/*
 * 		2017-02-20 BE-46
 * 		if (condition.isEmpty()) {
			companyView.showCompanyList(companyService.findByCompanyTypeId(companyType.getId(), companyView.getPageable()));
		} else {
			List<Condition> conditionList = new ArrayList<Condition>();
			conditionList.addAll(KeyDecodeUtil.decode(companyType.getId().toString()));
			conditionList.addAll(KeyDecodeUtil.decode(condition));
			
			Page<Company> list = companyService.findByCompanyTypeAndCondition(conditionList, companyView.getPageable());
			companyView.showCompanyList(list);
		}
*/		
		if (condition.isEmpty()) {
			companyView.showCompanyList(companyService.findByCompanyTypeId(companyType.getId(), null).getContent());
		} else {
			List<Condition> conditionList = new ArrayList<Condition>();
			conditionList.addAll(KeyDecodeUtil.decode(companyType.getId().toString()));
			conditionList.addAll(KeyDecodeUtil.decode(condition));
			
			Page<Company> list = companyService.findByCompanyTypeAndCondition(conditionList, null);
			companyView.showCompanyList(list.getContent());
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
