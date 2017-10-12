package com.bpt.ui.view.physical.confirmPreInsurance.search;

import java.math.BigDecimal;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Item;
import com.bpt.entity.Ship;
import com.bpt.service.ItemService;
import com.bpt.service.ShipService;
import com.bpt.ui.view.physical.confirmPreInsurance.ConfirmPreInsuranceView;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class ConfirmPreInsuranceSearch extends Window {

	@Autowired
	private ShipService shipService;
	@Autowired
	private ItemService itemService;

	private TextField resourceRefValue;
	private ComboBox vesselValue;
	private TextField sellContractRefValue;
	private ComboBox incotermsValue;
	private TextField insuredAmountFromValue;
	private TextField insuredAmountToValue;
	private DateField createDateFromValue;
	private DateField createDateToValue;

	private BeanItemContainer<Ship> vesselContainer;
	private BeanItemContainer<Item> incotermsContainer;

	private Button sumbit;

	private ConfirmPreInsuranceRequest request;

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	private void initEvent() {
		sumbit.addClickListener(e -> {

			if (!StringUtils.isTrimEmpty(resourceRefValue.getValue()))
				request.setResourceRef(resourceRefValue.getValue());
			else
				request.setResourceRef(null);

			if (vesselValue.getValue() != null)
				request.setVessel((Ship) vesselValue.getValue());
			else
				request.setVessel(null);
			
			if (!StringUtils.isTrimEmpty(sellContractRefValue.getValue()))
				request.setSellContractRef(sellContractRefValue.getValue());
			else
				request.setSellContractRef(null);
			
			if (incotermsValue.getValue() != null) 
				request.setIncoterms((Item) incotermsValue.getValue());
			else
				request.setIncoterms(null);
			
			if (!StringUtils.isTrimEmpty(insuredAmountFromValue.getValue()))
				request.setInsuredAmountFrom(new BigDecimal(insuredAmountFromValue.getValue()));
			else
				request.setInsuredAmountFrom(null);

			if (!StringUtils.isTrimEmpty(insuredAmountToValue.getValue()))
				request.setInsuredAmountTo(new BigDecimal(insuredAmountToValue.getValue()));
			else
				request.setInsuredAmountTo(null);

			if (createDateFromValue.getValue() != null)
				request.setCreateDateFrom(createDateFromValue.getValue());
			else
				request.setCreateDateFrom(null);

			if (createDateToValue.getValue() != null)
				request.setCreateDateTo(createDateToValue.getValue());
			else
				request.setCreateDateTo(null);

			sureAfter();
		});
	}
	
	public void sureAfter() {
		close();
		ConfirmPreInsuranceView view = (ConfirmPreInsuranceView) UI.getCurrent().getNavigator().getCurrentView();
		view.search(request);
	}

	private void initUI() {
		setModal(true);
		center();
		setWidth("1000px");
		setCaption(StringConstants.Set_Condition);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);

		GridLayout gridLayout = buildInput();
		mainLayout.addComponent(gridLayout);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");

		sumbit = new Button(StringConstants.SUBMIT);
		sumbit.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(sumbit);
		mainLayout.setComponentAlignment(sumbit, Alignment.MIDDLE_CENTER);
	}

	private GridLayout buildInput() {
		GridLayout gridLayout = new GridLayout(5, 3);
		gridLayout.addStyleName("erp-form");

		// 资源号
		Label resourceRefLabel = new Label(StringConstants.RESOURCE_REF);
		gridLayout.addComponent(resourceRefLabel, 0, 0);
		resourceRefValue = new TextField();
		gridLayout.addComponent(resourceRefValue, 1, 0);

		Label vesselLabel = new Label(StringConstants.NAMEA_OF_VESSEL);
		gridLayout.addComponent(vesselLabel, 2, 0);
		vesselValue = new ComboBox();
		List<Ship> vesselList = shipService.findAll();
		vesselContainer = new BeanItemContainer<Ship>(Ship.class);
		vesselContainer.addAll(vesselList);
		vesselValue.setContainerDataSource(vesselContainer);
		vesselValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		vesselValue.setItemCaptionPropertyId("name");
		gridLayout.addComponent(vesselValue, 3, 0);

		Label contractRefLabel = new Label(StringConstants.SALES_CONTRACT_REF);
		gridLayout.addComponent(contractRefLabel, 0, 1);
		sellContractRefValue = new TextField();
		gridLayout.addComponent(sellContractRefValue, 1, 1);

		Label insuredAmountLabel = new Label(StringConstants.Insured_Amount);
		gridLayout.addComponent(insuredAmountLabel, 2, 1);
		HorizontalLayout insuredAmountLayout = new HorizontalLayout();
		gridLayout.addComponent(insuredAmountLayout, 3, 1, 4, 1);
		
		// From
		insuredAmountFromValue = new TextField();
		insuredAmountFromValue.addValidator(new RegexpValidator("^[-+]?[0-10]+(.\\d{0,2})?$", "Insured Amount must be a decimal up to two places precision"));
		insuredAmountLayout.addComponent(insuredAmountFromValue);
		
		insuredAmountLayout.addComponent(new Label(" — "));

		// To
		insuredAmountToValue = new TextField();
		insuredAmountToValue.addValidator(new RegexpValidator("^[-+]?[0-10]+(.\\d{0,2})?$", "Insured Amount must be a decimal up to two places precision"));
		insuredAmountLayout.addComponent(insuredAmountToValue);

		Label tradeTermsLabel = new Label(StringConstants.TRADE_TERMS);
		gridLayout.addComponent(tradeTermsLabel, 0, 2);
		incotermsValue = new ComboBox();
		List<Item> incotermsList = itemService.findByGroup(ItemConstants.GROUP_INCORTERM_TYPE);
		incotermsContainer = new BeanItemContainer<Item>(Item.class);
		incotermsContainer.addAll(incotermsList);
		incotermsValue.setContainerDataSource(incotermsContainer);
		incotermsValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		incotermsValue.setItemCaptionPropertyId("name");
		gridLayout.addComponent(incotermsValue, 1, 2);

		Label createDateLabel = new Label(StringConstants.CREATE_DATE);
		gridLayout.addComponent(createDateLabel, 2, 2);
		HorizontalLayout createDateLayout = new HorizontalLayout();
		gridLayout.addComponent(createDateLayout, 3, 2, 4, 2);
		
		createDateFromValue = new DateField();
		createDateFromValue.setDateFormat("yyyy-MM-dd");
		createDateLayout.addComponent(createDateFromValue);
		
		createDateLayout.addComponent(new Label(" — "));
		
		createDateToValue = new DateField();
		createDateToValue.setDateFormat("yyyy-MM-dd");
		createDateLayout.addComponent(createDateToValue);

		return gridLayout;
	}

	public void initData(ConfirmPreInsuranceRequest confirmPreInsuranceRequest) {
		this.request = confirmPreInsuranceRequest;
		
		if (!StringUtils.isTrimEmpty(request.getResourceRef()))
			resourceRefValue.setValue(request.getResourceRef());
		
		if (request.getVessel() != null)
			vesselValue.setValue(request.getVessel());
		
		if (!StringUtils.isTrimEmpty(request.getSellContractRef()))
			sellContractRefValue.setValue(request.getSellContractRef());
		
		if (request.getIncoterms() != null)
			incotermsValue.setValue(request.getIncoterms());
		
		if (request.getInsuredAmountFrom() != null)
			insuredAmountFromValue.setValue(request.getInsuredAmountFrom().toString());
		
		if (request.getInsuredAmountTo() != null)
			insuredAmountToValue.setValue(request.getInsuredAmountTo().toString());
		
		if (request.getCreateDateFrom() != null)
			createDateFromValue.setValue(request.getCreateDateFrom());
		
		if (request.getCreateDateTo() != null)
			createDateToValue.setValue(request.getCreateDateTo());
	}
}
