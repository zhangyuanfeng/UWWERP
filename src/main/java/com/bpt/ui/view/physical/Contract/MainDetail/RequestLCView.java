package com.bpt.ui.view.physical.Contract.MainDetail;

import java.util.Date;
import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.entity.User;
import com.bpt.service.ContractService;
import com.bpt.service.ContractresourceService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.intention.queryrespond.OfferResponse;
import com.bpt.util.NotificationUtil;
import com.constant.ContractStatusEnum;
import com.constant.StringConstants;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.shared.ui.datefield.Resolution;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
public class RequestLCView extends Window {
	
	private Contractresource resourceItem;

	private ContractresourceService contractresourceService;
	
	private TextField intentionRefField;
	private DateField resourceMonthDateField;
	
	private Button submit;
	private Button cancel;
	
	public RequestLCView(@Autowired ApplicationContext context) {
		super();
		
		contractresourceService = context.getBean(ContractresourceService.class);
		
		initUI();
		initEvent();
	}
	
	private void initUI() {
		center();
		setCaption("Edit Market Element Value");
		
		Label intentionRefLabel = new Label(StringConstants.OFFER_REF);
		intentionRefField = new TextField();
		intentionRefField.setEnabled(false);
		
		Label resourceMonthDateLabel = new Label(StringConstants.Request_LC_ISSUE_Date);
		resourceMonthDateField = new DateField();
		resourceMonthDateField.setResolution(Resolution.DAY);
		resourceMonthDateField.setRequired(true);
		resourceMonthDateField.setRequiredError(StringConstants.Request_Date + " can not be null.");
		resourceMonthDateField.setValue(new Date());
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15 erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);
		mainLayout.setHeight("170px");
		
		// 表单布局
		GridLayout gridLayout = new GridLayout(2, 2);
		mainLayout.addComponent(gridLayout);
		gridLayout.addStyleName("erp-form");
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");
		
		gridLayout.addComponent(intentionRefLabel, 0, 0);
		gridLayout.addComponent(intentionRefField, 1, 0);
		gridLayout.addComponent(resourceMonthDateLabel, 0, 1);
		gridLayout.addComponent(resourceMonthDateField, 1, 1);
		
		HorizontalLayout operationLayout = new HorizontalLayout();
		mainLayout.addComponent(operationLayout);
		operationLayout.addStyleName("erp-pb-20");
		mainLayout.setComponentAlignment(operationLayout, Alignment.MIDDLE_CENTER);
		
		submit = new Button(StringConstants.SUBMIT);
		operationLayout.addComponent(submit);
		submit.addStyleName("erp-btn erp-secondary erp-mr-5");
		
		cancel = new Button(StringConstants.CANCEL);
		operationLayout.addComponent(cancel);
		cancel.addStyleName("erp-btn erp-primary");
		
		setContent(mainLayout);
		setModal(true);
	}

	private void initEvent() {
		submit.addClickListener(e -> {
			submit.setEnabled(false);
			resourceItem.setIsRequestLc(true);
			resourceItem.setRequestLCIssueDate(resourceMonthDateField.getValue());
			
			contractresourceService.save(resourceItem);
			commitAfter();
		});
		
		cancel.addClickListener(e -> {
			commitAfter();
		});
	}
	
	public void initData(Contractresource resourceItem) {
		this.resourceItem = resourceItem;
		
		intentionRefField.setValue(resourceItem.getResourceRef());
	}
	
	private void commitAfter() {
		close();
		ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
		view.getMainSheet().refreshCommodity();
	}
}
