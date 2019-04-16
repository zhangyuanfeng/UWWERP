package com.bpt.ui.view.physical.Contract.MainDetail;

import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.entity.User;
import com.bpt.service.ContractService;
import com.bpt.service.UserService;
import com.constant.StringConstants;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class ChangeOperationUser extends Window{
	// 提交
	private Button submitButton;
	
	private Contract contract;
	
	private ComboBox newOperationUserValue;
	
	private Label operationUserValue;
	
	@Autowired
	private ContractService contractService;
	
	@Autowired
	private UserService userService;
	
	@PostConstruct
	public void init() {
		center();
		setModal(true);
		
		Panel panel = new Panel();
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		
		GridLayout operationInfo = new GridLayout(2, 2);
		operationInfo.addStyleName("erp-form-view");
		operationInfo.setWidth("100%");
		
		Label operationLabel = new Label();
		operationLabel.addStyleName("erp-control-label");
		operationLabel.setValue(StringConstants.OPERATION_USERR);
		operationUserValue = new Label();
		operationUserValue.addStyleName("erp-form-control");
		
		Label newoperationLabel = new Label();
		newoperationLabel.addStyleName("erp-control-label");
		newoperationLabel.setValue("New "+StringConstants.OPERATION_USERR);
		newOperationUserValue = new ComboBox();
		newOperationUserValue.addStyleName("erp-form-control");
		newOperationUserValue.setRequired(true);
		newOperationUserValue.setRequiredError("Operation User can not be null.");
		List<User> OperationUserValueList = userService.findAll();
		BeanItemContainer<User> OperationUserValueContainer = new BeanItemContainer<User>(User.class);
		OperationUserValueContainer.addAll(OperationUserValueList);
		newOperationUserValue.setContainerDataSource(OperationUserValueContainer);
		newOperationUserValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		newOperationUserValue.setItemCaptionPropertyId("userid");
		
		operationInfo.addComponent(operationLabel, 0, 0);
		operationInfo.addComponent(operationUserValue, 1, 0);
		
		operationInfo.addComponent(newoperationLabel, 0, 1);
		operationInfo.addComponent(newOperationUserValue, 1, 1);
		
		mainLayout.addComponent(operationInfo);
		
		// 提交
		submitButton = new Button(StringConstants.SUBMIT);
		submitButton.addStyleName("erp-btn erp-dark");
		// submitButton.setWidth("100px");

		mainLayout.addComponents(submitButton);
		mainLayout.setComponentAlignment(submitButton, Alignment.MIDDLE_CENTER);
		
		submitButton.addClickListener(e -> {
			submitButton.setEnabled(false);
			contract.setOperationUserId((User) newOperationUserValue.getValue());
			contractService.save(contract);
			close();
		});
		
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);
	}
	
	public void initData(Contract contract) {
		this.contract = contract;
		if(contract.getOperationUserId()!=null) {
			operationUserValue.setValue(contract.getOperationUserId().getUserid());
			newOperationUserValue.setValue(contract.getOperationUserId());
		}
	}
}
