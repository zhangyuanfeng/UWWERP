package com.bpt.ui.view.user.company.query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.UserCompany;
import com.bpt.service.UserCompanyService;
import com.bpt.util.KeyDecodeUtil;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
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
		
		HorizontalLayout operateLayout = new HorizontalLayout();
		mainLayout.addComponent(operateLayout);

		confirm = new Button("Confirm");
		cancel = new Button("Cancel");
		
		operateLayout.addComponents(confirm, cancel);

		setCaption("Delete Company");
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
