package com.bpt.ui.view.user.company.query;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.UserCompany;
import com.bpt.service.UserCompanyService;
import com.constant.StringConstants;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class DeleteUserCompanyWindow extends Window {

	private Button confirm;
	private Button cancel;
	
	@Autowired
	private UserCompanyService userCompanyService;
	
	private UserCompany userCompany;
	
	public DeleteUserCompanyWindow(UserCompany userCompany) {
		this.userCompany = userCompany;
	}
	
	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	private void initUI() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("300px");
		mainLayout.setMargin(true);
		mainLayout.setSpacing(true);
		
		Label prompt = new Label("Confirm to delete the company : " + userCompany.getCompany().getCompanyName() + " .");
		mainLayout.addComponent(prompt);
		prompt.setWidth("100%");
		
		HorizontalLayout operateLayout = new HorizontalLayout();
		mainLayout.addComponent(operateLayout);
		operateLayout.setWidth("100%");

		confirm = new Button(StringConstants.Confirm);
		cancel = new Button(StringConstants.Cancel);
		
		operateLayout.addComponents(confirm, cancel);
		operateLayout.setComponentAlignment(confirm, Alignment.MIDDLE_CENTER);
		operateLayout.setComponentAlignment(cancel, Alignment.MIDDLE_CENTER);

		setCaption(StringConstants.Delete_Company);
		center();
		setModal(true);
		setContent(mainLayout);
	}

	private void initEvent() {
		cancel.addClickListener(e -> {
			close();
		});

		confirm.addClickListener(e -> {
			confirm.setEnabled(false);
			
			userCompanyService.delete(userCompany.getId());
			
			close();
			QueryUserCompanyViewImpl view = (QueryUserCompanyViewImpl) UI.getCurrent().getNavigator().getCurrentView();
			view.search();
		});
	}
}
