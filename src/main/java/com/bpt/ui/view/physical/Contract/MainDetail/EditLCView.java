package com.bpt.ui.view.physical.Contract.MainDetail;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractResourcePriceForcast;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.LCRequest;
import com.bpt.entity.User;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourcePriceForecastService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.LCRequestService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.intention.queryrespond.OfferResponse;
import com.bpt.util.NotificationUtil;
import com.constant.ContractStatusEnum;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.shared.ui.datefield.Resolution;
import com.vaadin.v7.ui.DateField;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
public class EditLCView extends Window {
	
	private LCRequest lcRequest;

	private ContractresourceService contractresourceService;
	private LCRequestService lcRequestService;
	private ContractShipmentEventService contractShipmentEventService;
	private BLResourceMappingService blResourceMappingService;
	private ContractresourcePriceForecastService contractresourcePriceForecastService;
	
	private Label intentionRefField;
	private DateField resourceMonthDateField;
	private TextField priceField;
	private TextField commentField;
	
	
	private Button submit;
	private Button cancel;
	
	public EditLCView(@Autowired ApplicationContext context) {
		super();
		
		contractresourceService = context.getBean(ContractresourceService.class);
		lcRequestService = context.getBean(LCRequestService.class);
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		blResourceMappingService = context.getBean(BLResourceMappingService.class);
		contractresourcePriceForecastService = context.getBean(ContractresourcePriceForecastService.class);
		
		initUI();
		initEvent();
	}
	
	private void initUI() {
		center();
		setCaption("Edit Request LC Information");
		
		Label intentionRefLabel = new Label(StringConstants.CONTRACT_RESOURCE_REF);
		intentionRefField = new Label();
		
		Label resourceMonthDateLabel = new Label(StringConstants.Request_LC_ISSUE_Date);
		resourceMonthDateField = new DateField();
		resourceMonthDateField.setResolution(Resolution.DAY);
		resourceMonthDateField.setRequired(true);
		resourceMonthDateField.setRequiredError(StringConstants.Request_Date + " can not be null.");
		resourceMonthDateField.setValue(new Date());
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15 erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);
		
		// 表单布局
		GridLayout gridLayout = new GridLayout(2, 4);
		mainLayout.addComponent(gridLayout);
		gridLayout.addStyleName("erp-form");
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");
		
		gridLayout.addComponent(intentionRefLabel, 0, 0);
		gridLayout.addComponent(intentionRefField, 1, 0);
	
		gridLayout.addComponent(resourceMonthDateLabel, 0, 1);
		gridLayout.addComponent(resourceMonthDateField, 1, 1);
		
		Label priceLabel = new Label(StringConstants.PRICE);
		priceField = new TextField();
		priceField.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,8})?$",
				"The Quantity is a BigDecimal and has 1-8 decimal places."));
		
		gridLayout.addComponent(priceLabel, 0, 2);
		gridLayout.addComponent(priceField, 1, 2);
		
		Label commentLabel = new Label(StringConstants.Comment);
		commentField = new TextField();
		gridLayout.addComponent(commentLabel, 0, 3);
		gridLayout.addComponent(commentField, 1, 3);
		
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

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	
	private void initEvent() {
		submit.addClickListener(e -> {
			submit.setEnabled(false);
			
			lcRequest.setLatestIssueDate(resourceMonthDateField.getValue());
			lcRequest.setEditStatus(1);
			lcRequest.setUpdateDate(new Date());
			lcRequest.setVersion(lcRequest.getVersion()+1);
			lcRequest.setUpdateUser(getCurrentUser());
			if(priceField.getValue()!=null)
				lcRequest.setLcPrice(new BigDecimal(priceField.getValue()));
			lcRequest.setComment(commentField.getValue());
			
			lcRequestService.save(lcRequest);
			commitAfter();
		});
		
		cancel.addClickListener(e -> {
			commitAfter();
		});
	}
	
	public void initData(LCRequest lcrequest) {
		this.lcRequest = lcrequest;
		
		intentionRefField.setValue(lcRequest.getResource().getResourceRef());
		resourceMonthDateField.setValue(lcRequest.getLatestIssueDate());
		if(lcRequest.getLcPrice()!=null)
			priceField.setValue(lcRequest.getLcPrice().toString());
		commentField.setValue(lcRequest.getComment());
		
	}
	
	private void commitAfter() {
		close();
		ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
		view.getMainSheet().refreshCommodity();
	}
}
