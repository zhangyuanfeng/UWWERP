package com.bpt.ui.view.user.company.create;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.UserCompany;
import com.bpt.service.UserCompanyService;
import com.bpt.util.ObjectUtils;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class CreateUserCompanyPresenterImpl implements CreateUserCompanyPresenter {

	private CreateUserCompanyWindow view;

	@Autowired
	private UserCompanyService userCompanyService;

	public CreateUserCompanyPresenterImpl(CreateUserCompanyWindow view) {
		this.view = view;
	}

	@Override
	public void submit(List<UserCompany> userCompanys) {
		if (!ObjectUtils.isEmpty(userCompanys)) {
			
			List<UserCompany> list = new ArrayList<UserCompany>();
			
			for (UserCompany tmp : userCompanys) {
				if (userCompanyService.findByCompany(tmp.getCompany()) != null) {
					continue;
				}
				
				list.add(tmp);
			}
			
			if (ObjectUtils.isEmpty(list)) {
				view.showInfo(StringConstants.USER_COMPANY_ALREADY_EXISTS);
				view.submitEnable();
				return;
			} else {
				userCompanyService.save(list);
				view.submitAfter();
			}
		}
	}

	@Override
	public List<UserCompany> getUserCompanyList() {
		return userCompanyService.findAll();
	}
}
