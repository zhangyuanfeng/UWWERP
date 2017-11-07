package com.bpt.ui.view.physical.insurance.vesselinsurance;

import java.math.BigDecimal;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Ship;
import com.bpt.service.ItemService;
import com.bpt.service.ShipService;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class VesselInsuranceRequestWindow extends Window {

	@Autowired
	private ShipService shipService;
	@Autowired
	private ItemService itemService;

	private VesselInsuranceRequest request;

	private TextField resourceRefValue;
	private TextField insuranceRefValue;
	private ComboBox vesselValue;
	private ComboBox insuranceCoverValue;
	private TextField insuredAmountFromValue;
	private TextField insuredAmountToValue;
	private DateField vesselDateFromValue;
	private DateField vesselDateToValue;
	private DateField insuranceIssueDateFromValue;
	private DateField insuranceIssueDateToValue;

	private BeanItemContainer<Ship> vesselContainer;
	private BeanItemContainer<Item> insuranceCoverContainer;

	private Button sumbit;
	private Button clear;

	public VesselInsuranceRequestWindow(VesselInsuranceRequest request) {
		this.request = request;
	}

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
		initData();
	}

	private void initUI() {
		setModal(true);
		center();
		setCaption(StringConstants.Set_Condition);
		setWidth("1000px");
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);

		GridLayout gridLayout = buildInput();
		mainLayout.addComponent(gridLayout);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");

		HorizontalLayout btnLayout = new HorizontalLayout();
		btnLayout.setWidth("100%");
		mainLayout.addComponent(btnLayout);

		clear = new Button(StringConstants.CLEAR);
		clear.addStyleName("erp-btn erp-dark");
		clear.setWidth("200px");
		btnLayout.addComponent(clear);
		btnLayout.setComponentAlignment(clear, Alignment.MIDDLE_CENTER);

		sumbit = new Button(StringConstants.SUBMIT);
		sumbit.addStyleName("erp-btn erp-primary");
		sumbit.setWidth("200px");
		btnLayout.addComponent(sumbit);
		btnLayout.setComponentAlignment(sumbit, Alignment.MIDDLE_CENTER);

	}

	private GridLayout buildInput() {
		GridLayout gridLayout = new GridLayout(5, 4);
		gridLayout.addStyleName("erp-form");

		// 资源号
		Label resourceRefLabel = new Label(StringConstants.RESOURCE_REF);
		gridLayout.addComponent(resourceRefLabel, 0, 0);
		resourceRefValue = new TextField();
		gridLayout.addComponent(resourceRefValue, 1, 0);

		// 资源号
		Label insuranceRefLabel = new Label(StringConstants.Insurance_Ref);
		gridLayout.addComponent(insuranceRefLabel, 2, 0);
		insuranceRefValue = new TextField();
		gridLayout.addComponent(insuranceRefValue, 3, 0);

		Label vesselLabel = new Label(StringConstants.Vessel);
		gridLayout.addComponent(vesselLabel, 0, 1);
		vesselValue = new ComboBox();
		vesselContainer = new BeanItemContainer<Ship>(Ship.class);
		vesselValue.setContainerDataSource(vesselContainer);
		vesselValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		vesselValue.setItemCaptionPropertyId("name");
		gridLayout.addComponent(vesselValue, 1, 1);

		Label vesselDateLabel = new Label(StringConstants.VESSEL_DATE);
		gridLayout.addComponent(vesselDateLabel, 2, 1);
		HorizontalLayout vesselDateLayout = new HorizontalLayout();
		gridLayout.addComponent(vesselDateLayout, 3, 1, 4, 1);

		vesselDateFromValue = new DateField();
		vesselDateFromValue.setDateFormat("yyyy-MM-dd");
		vesselDateLayout.addComponent(vesselDateFromValue);

		vesselDateLayout.addComponent(new Label(" — "));

		vesselDateToValue = new DateField();
		vesselDateToValue.setDateFormat("yyyy-MM-dd");
		vesselDateLayout.addComponent(vesselDateToValue);

		Label insuranceCoverLabel = new Label(StringConstants.Insurance_Cover);
		gridLayout.addComponent(insuranceCoverLabel, 0, 2);
		insuranceCoverValue = new ComboBox();
		insuranceCoverContainer = new BeanItemContainer<Item>(Item.class);
		insuranceCoverValue.setContainerDataSource(insuranceCoverContainer);
		insuranceCoverValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		insuranceCoverValue.setItemCaptionPropertyId("name");
		gridLayout.addComponent(insuranceCoverValue, 1, 2);

		Label insuredAmountLabel = new Label(StringConstants.Insured_Amount);
		gridLayout.addComponent(insuredAmountLabel, 2, 2);
		HorizontalLayout insuredAmountLayout = new HorizontalLayout();
		gridLayout.addComponent(insuredAmountLayout, 3, 2, 4, 2);

		// From
		insuredAmountFromValue = new TextField();
		insuredAmountFromValue.addValidator(
				new RegexpValidator("^(\\-?)\\d{1,10}(.\\d{0,2})?$", "Insured Amount must be a decimal."));
		insuredAmountLayout.addComponent(insuredAmountFromValue);

		insuredAmountLayout.addComponent(new Label(" — "));

		// To
		insuredAmountToValue = new TextField();
		insuredAmountToValue.addValidator(
				new RegexpValidator("^(\\-?)\\d{1,10}(.\\d{0,2})?$", "Insured Amount must be a decimal."));
		insuredAmountLayout.addComponent(insuredAmountToValue);

		Label insuranceIssueDateLabel = new Label(StringConstants.INSURANCE_ISSUE_DATE);
		gridLayout.addComponent(insuranceIssueDateLabel, 0, 3);
		HorizontalLayout insuranceIssueDateLayout = new HorizontalLayout();
		gridLayout.addComponent(insuranceIssueDateLayout, 1, 3, 4, 3);

		insuranceIssueDateFromValue = new DateField();
		insuranceIssueDateFromValue.setDateFormat("yyyy-MM-dd");
		insuranceIssueDateLayout.addComponent(insuranceIssueDateFromValue);

		insuranceIssueDateLayout.addComponent(new Label(" — "));

		insuranceIssueDateToValue = new DateField();
		insuranceIssueDateToValue.setDateFormat("yyyy-MM-dd");
		insuranceIssueDateLayout.addComponent(insuranceIssueDateToValue);

		gridLayout.setColumnExpandRatio(0, 2);
		gridLayout.setColumnExpandRatio(1, 1);
		gridLayout.setColumnExpandRatio(2, 2);
		gridLayout.setColumnExpandRatio(3, 1);
		gridLayout.setColumnExpandRatio(4, 1);

		return gridLayout;
	}

	private void initEvent() {
		sumbit.addClickListener(e -> {
			//
			if (!resourceRefValue.getValue().trim().equals(""))
				request.setResourceRef(resourceRefValue.getValue().trim());
			else
				request.setResourceRef(null);

			//
			if (!insuranceRefValue.getValue().trim().equals(""))
				request.setInsuranceRef(insuranceRefValue.getValue().trim());
			else
				request.setInsuranceRef(null);

			//
			if (vesselValue.getValue() != null)
				request.setVessel((Ship) vesselValue.getValue());
			else
				request.setVessel(null);

			//
			request.setVesselDateFrom(vesselDateFromValue.getValue());

			request.setVesselDateTo(vesselDateToValue.getValue());

			//
			if (insuranceCoverValue.getValue() != null)
				request.setInsuranceCover((Item) insuranceCoverValue.getValue());
			else
				request.setInsuranceCover(null);

			//
			if (!StringUtils.isTrimEmpty(insuredAmountFromValue.getValue()))
				request.setInsuranceAmountFrom(new BigDecimal(insuredAmountFromValue.getValue()));
			else
				request.setInsuranceAmountFrom(null);

			if (!StringUtils.isTrimEmpty(insuredAmountToValue.getValue()))
				request.setInsuranceAmountTo(new BigDecimal(insuredAmountToValue.getValue()));
			else
				request.setInsuranceAmountTo(null);

			//
			request.setInsuranceIssueDateFrom(insuranceIssueDateFromValue.getValue());

			request.setInsuranceIssueDateTo(insuranceIssueDateToValue.getValue());

			close();
		});

		clear.addClickListener((e) -> {
			resourceRefValue.setValue("");
			insuranceRefValue.setValue("");
			vesselValue.setValue(null);
			insuranceCoverValue.setValue(null);
			insuredAmountFromValue.setValue("");
			insuredAmountToValue.setValue("");

			vesselDateFromValue.setValue(null);
			vesselDateToValue.setValue(null);
			insuranceIssueDateFromValue.setValue(null);
			insuranceIssueDateToValue.setValue(null);

		});
	}

	private void initData() {
		vesselContainer.removeAllItems();
		vesselContainer.addAll(shipService.findAll());

		// 初始化投保条款
		ItemGroup contractTypeGroup = new ItemGroup();
		contractTypeGroup.setId(ItemConstants.GROUP_INSURANCE_COVER);
		List<Item> insuranceCoverList = itemService.findByItemGroup(contractTypeGroup);
		insuranceCoverContainer.removeAllItems();
		insuranceCoverContainer.addAll(insuranceCoverList);

		if (!StringUtils.isTrimEmpty(request.getResourceRef()))
			resourceRefValue.setValue(request.getResourceRef());

		//
		if (!StringUtils.isTrimEmpty(request.getInsuranceRef()))
			insuranceRefValue.setValue(request.getInsuranceRef());

		//
		if (request.getVessel() != null)
			vesselValue.setValue(request.getVessel());

		//
		if (request.getInsuranceCover() != null)
			insuranceCoverValue.setValue(request.getInsuranceCover());

		//
		if (request.getInsuranceAmountFrom() != null)
			insuredAmountFromValue.setValue(request.getInsuranceAmountFrom().toString());
		if (request.getInsuranceAmountTo() != null)
			insuredAmountToValue.setValue(request.getInsuranceAmountTo().toString());

		//
		if (request.getInsuranceIssueDateFrom() != null)
			insuranceIssueDateFromValue.setValue(request.getInsuranceIssueDateFrom());

		if (request.getInsuranceIssueDateTo() != null)
			insuranceIssueDateToValue.setValue(request.getInsuranceIssueDateTo());

		//
		if (request.getVesselDateFrom() != null)
			vesselDateFromValue.setValue(request.getVesselDateFrom());

		if (request.getVesselDateTo() != null)
			vesselDateToValue.setValue(request.getVesselDateTo());
	}

}
