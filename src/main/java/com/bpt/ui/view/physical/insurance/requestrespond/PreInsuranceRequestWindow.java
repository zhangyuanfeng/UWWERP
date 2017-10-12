package com.bpt.ui.view.physical.insurance.requestrespond;

import java.math.BigDecimal;
import java.text.DecimalFormat;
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
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class PreInsuranceRequestWindow extends Window {

	@Autowired
	private ShipService shipService;
	@Autowired
	private ItemService itemService;

	private TextField resourceRefValue;
	private ComboBox vesselValue;
	private ComboBox insuranceCoverValue;
	private TextField insuredAmountFromValue;
	private TextField insuredAmountToValue;
	private ComboBox preInsurancedValue;
	private DateField createDateFromValue;
	private DateField createDateToValue;

	private BeanItemContainer<Ship> vesselContainer;
	private BeanItemContainer<Item> insuranceCoverContainer;

	private Button sumbit;

	private PreInsuranceRequest request;
	private PreInsuranceSearch preInsuranceSearch;

	public PreInsuranceRequestWindow(PreInsuranceSearch preInsuranceSearch) {
		this.preInsuranceSearch = preInsuranceSearch;
	}

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
		initData();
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
		
		request = preInsuranceSearch.getPreInsuranceRequest();
		
		if (!StringUtils.isTrimEmpty(request.getResourceRef()))
			resourceRefValue.setValue(request.getResourceRef());
		
		if (request.getVessel() != null)
			vesselValue.setValue(request.getVessel());
		
		if (request.getInsuranceCover() != null)
			insuranceCoverValue.setValue(request.getInsuranceCover());
		
		if (request.getInsuredAmountFrom() != null)
			insuredAmountFromValue.setValue(request.getInsuredAmountFrom().toString());
		
		if (request.getInsuredAmountTo() != null)
			insuredAmountToValue.setValue(request.getInsuredAmountTo().toString());
		
		if (!StringUtils.isTrimEmpty(request.getPreInsuranced()))
			preInsurancedValue.setValue(request.getPreInsuranced());
		
		if (request.getCreateDateFrom() != null)
			createDateFromValue.setValue(request.getCreateDateFrom());
		
		if (request.getCreateDateTo() != null)
			createDateToValue.setValue(request.getCreateDateTo());
	}

	private void initEvent() {
		sumbit.addClickListener(e -> {

			if (!resourceRefValue.getValue().trim().equals(""))
				request.setResourceRef(resourceRefValue.getValue());
			else
				request.setResourceRef(null);

			if (vesselValue.getValue() != null)
				request.setVessel((Ship) vesselValue.getValue());
			else
				request.setVessel(null);
			
			if (insuranceCoverValue.getValue() != null)
				request.setInsuranceCover((Item) insuranceCoverValue.getValue());
			else
				request.setInsuranceCover(null);
			
			if (!StringUtils.isTrimEmpty(insuredAmountFromValue.getValue()))
				request.setInsuredAmountFrom(new BigDecimal(insuredAmountFromValue.getValue()));
			else
				request.setInsuredAmountFrom(null);

			if (!StringUtils.isTrimEmpty(insuredAmountToValue.getValue()))
				request.setInsuredAmountTo(new BigDecimal(insuredAmountToValue.getValue()));
			else
				request.setInsuredAmountTo(null);
			

			if (preInsurancedValue.getValue() != null) {
				String preInsuranced = preInsurancedValue.getValue().toString();
				if (preInsuranced.equals("Yes")) {
					request.setPreInsuranced("Yes");
				} else {
					request.setPreInsuranced("");
				}
			}
			else
				request.setPreInsuranced(null);

			if (createDateFromValue.getValue() != null)
				request.setCreateDateFrom(createDateFromValue.getValue());
			else
				request.setCreateDateFrom(null);

			if (createDateToValue.getValue() != null)
				request.setCreateDateTo(createDateToValue.getValue());
			else
				request.setCreateDateTo(null);

			preInsuranceSearch.updateData();

			close();
		});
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
		vesselContainer = new BeanItemContainer<Ship>(Ship.class);
		vesselValue.setContainerDataSource(vesselContainer);
		vesselValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		vesselValue.setItemCaptionPropertyId("name");
		gridLayout.addComponent(vesselValue, 3, 0);

		Label insuranceCoverLabel = new Label(StringConstants.Insurance_Cover);
		gridLayout.addComponent(insuranceCoverLabel, 0, 1);
		insuranceCoverValue = new ComboBox();
		insuranceCoverContainer = new BeanItemContainer<Item>(Item.class);
		insuranceCoverValue.setContainerDataSource(insuranceCoverContainer);
		insuranceCoverValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		insuranceCoverValue.setItemCaptionPropertyId("name");
		gridLayout.addComponent(insuranceCoverValue, 1, 1);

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

		Label preInsurancedLabel = new Label(StringConstants.Pre_Insuranced);
		gridLayout.addComponent(preInsurancedLabel, 0, 2);
		preInsurancedValue = new ComboBox();
		gridLayout.addComponent(preInsurancedValue, 1, 2);
		
		preInsurancedValue.addItem("Yes");
		preInsurancedValue.addItem("NULL");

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
}
