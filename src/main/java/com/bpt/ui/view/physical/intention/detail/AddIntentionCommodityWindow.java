package com.bpt.ui.view.physical.intention.detail;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Commodity;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Port;
import com.bpt.service.CommodityService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.PortService;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.ui.view.physical.intention.IntentionDetail;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.data.validator.StringLengthValidator;
import com.vaadin.v7.shared.ui.datefield.Resolution;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.CssLayout;
import com.vaadin.v7.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.TextArea;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class AddIntentionCommodityWindow extends Window {

	@Autowired
	private ItemService itemService;
	@Autowired
	private CommodityService commodityService;
	@Autowired
	private ContractresourceService contractresourceService;
	// @Autowired
	// private ContractresourcePriceService contractresourcePriceService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private PortService portService;

	private Contractresource resourceItem;
	private Contractresource counterpartyResource;

	private String resourceId;

	private ComboBox CommodityValue;
	private ComboBox BrandValue;
	private TextField QuantityValue;
	private TextField commodityNameCnValue;
	private ComboBox unitValue;
	private TextField TolerPlusValue;
	private TextField TolerMinusValue;
	private TextField PriceShortFormValue;
	private TextArea priceFormulaValue;
	private TextField CounterpartyResourceValue;
	private ComboBox currencyValue;
	private ComboBox incotermsValue;
	private CheckBox buybackValue;
	private Button EdidCounterparty;
	private Button CloneCounterparty;
	private Button cancelCounterparty;
	private Button submit;
	private Label ResourceRef;
	// private Label AllcateAmount;
	// private TextField AllcateAmountValue;
	private String ResourceOrBatch;
	private Label CounterParty;
	private ErpComboBox loadPortValue;
	private ErpComboBox dischargingPortValue;
	private DateField laycanStartDateValue;
	private DateField laycanEndDateValue;
	private DateField latestShipmentDateValue;
	private DateField latestArrivalPeriodDateValue;
	private DateField qpMonthValue;
	private TextArea memoValue;
	private Label buyback;
	
	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	private void initUI() {
		setCaption(StringConstants.ADD_COMMODITY);
		center();
		setModal(true);
		setWidth("1100px");

		Panel panel = new Panel();
		setContent(panel);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		// 资源号
		ResourceOrBatch = "Resource Ref:";
		ResourceRef = new Label();
		ResourceRef.addStyleName("erp-control-label");
		ResourceRef.setValue(ResourceOrBatch);
		mainLayout.addComponent(ResourceRef);

		// 表单布局
		GridLayout gridLayout = new GridLayout(4, 12);
		gridLayout.addStyleName("erp-form");
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");
		mainLayout.addComponent(gridLayout);

		// ******************** Line 1 ****************
		// 商品大类
		Label Commodity = new Label(StringConstants.COMMODITY);
		Commodity.addStyleName("erp-control-label");
		gridLayout.addComponent(Commodity, 0, 0);
		gridLayout.setComponentAlignment(Commodity, Alignment.MIDDLE_CENTER);
		CommodityValue = new ComboBox();
		CommodityValue.addStyleName("erp-form-control");
		CommodityValue.setRequired(true);
		CommodityValue.setRequiredError("Commodity can not be null.");
		ItemGroup CommodityValueGroup = new ItemGroup();
		CommodityValueGroup.setId(ItemConstants.GROUP_COMMODITY_TYPE);
		List<Item> CommodityValueList = itemService.findByItemGroup(CommodityValueGroup);
		BeanItemContainer<Item> CommodityValueContainer = new BeanItemContainer<Item>(Item.class);
		CommodityValueContainer.addAll(CommodityValueList);
		CommodityValue.setContainerDataSource(CommodityValueContainer);
		CommodityValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		CommodityValue.setItemCaptionPropertyId("name");
		CommodityValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(CommodityValue, 1, 0);

		// 商品
		Label Brand = new Label(StringConstants.Brand);
		Brand.addStyleName("erp-control-label");
		gridLayout.addComponent(Brand, 2, 0);
		gridLayout.setComponentAlignment(Brand, Alignment.MIDDLE_CENTER);
		BrandValue = new ComboBox();
		BrandValue.addStyleName("erp-form-control");
		BrandValue.setRequired(true);
		BrandValue.setRequiredError("Brand can not be null.");
		BrandValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(BrandValue, 3, 0);

		// ******************** Line 2 ****************
		// 关联资源号
		CounterParty = new Label(StringConstants.RESOURCE_REF);
		CounterParty.addStyleName("erp-control-label");
		gridLayout.addComponent(CounterParty, 0, 1);
		gridLayout.setComponentAlignment(Commodity, Alignment.MIDDLE_CENTER);

		// 选择资源
		HorizontalLayout resouceLayout = new HorizontalLayout();
		resouceLayout.setSpacing(true);
		gridLayout.addComponent(resouceLayout, 1, 1);

		CounterpartyResourceValue = new TextField();
		CounterpartyResourceValue.addStyleName("erp-form-control");
		CounterpartyResourceValue.setEnabled(false);
		resouceLayout.addComponent(CounterpartyResourceValue);

		EdidCounterparty = new Button(StringConstants.Allocate);
		EdidCounterparty.addStyleName("erp-btn erp-primary");
		resouceLayout.addComponent(EdidCounterparty);

		cancelCounterparty = new Button(StringConstants.CANCEL_ALLOCATE);
		cancelCounterparty.addStyleName("erp-btn erp-dark");
		resouceLayout.addComponent(cancelCounterparty);
		cancelCounterparty.addClickListener((e) -> {
			CounterpartyResourceValue.setValue("");
		});

		CloneCounterparty = new Button(StringConstants.Copy_Data);
		CloneCounterparty.addStyleName("erp-btn erp-secondary");
		resouceLayout.addComponent(CloneCounterparty);

		CloneCounterparty.addClickListener(e -> {
			if (CounterpartyResourceValue.getValue() != null) {
				Contractresource counterResource = contractresourceService
						.findByResourceRef(CounterpartyResourceValue.getValue());
				if (counterResource != null) {
					unitValue.setValue(counterResource.getUint());
					currencyValue.setValue(counterResource.getCurrency());
					loadPortValue.setValue(counterResource.getLoadPort());
					dischargingPortValue.setValue(counterResource.getDischargingPort());
					laycanStartDateValue.setValue(counterResource.getLaycanStartDate());
					laycanEndDateValue.setValue(counterResource.getLaycanEndDate());
					;
					latestShipmentDateValue.setValue(counterResource.getLatestShipmentDate());
					;
					latestArrivalPeriodDateValue.setValue(counterResource.getLatestArrivalPeriodDate());
				}
			}
		});

		/**
		 * 去掉此字段 // 设置选择资源的分配量 AllcateAmount = new Label("Allocate Amount");
		 * AllcateAmount.addStyleName("erp-control-label");
		 * gridLayout.addComponent(AllcateAmount, 2, 1);
		 * 
		 * AllcateAmountValue = new TextField();
		 * AllcateAmountValue.addStyleName("erp-form-control");
		 * AllcateAmountValue.addValidator( new
		 * RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$", "The Quantity is a
		 * BigDecimal and has 1-3 decimal places."));
		 * gridLayout.addComponent(AllcateAmountValue, 3, 1);
		 **/

		// 资源中文名
		Label commodityNameCn = new Label(StringConstants.Commodity_CN);
		commodityNameCn.addStyleName("erp-control-label");
		gridLayout.addComponent(commodityNameCn, 0, 2);
		gridLayout.setComponentAlignment(commodityNameCn, Alignment.MIDDLE_CENTER);
		commodityNameCnValue = new TextField();
		commodityNameCnValue.addStyleName("erp-form-control");
		commodityNameCnValue.setEnabled(false);
		gridLayout.addComponent(commodityNameCnValue, 1, 2);
		
		buyback = new Label(StringConstants.BuyBack);
		buyback.addStyleName("erp-control-label");
		gridLayout.addComponent(buyback, 2, 2);
		gridLayout.setComponentAlignment(buyback, Alignment.MIDDLE_CENTER);
		buybackValue = new CheckBox("Non-Count Resource");
		buybackValue.setValue(false);
		gridLayout.addComponent(buybackValue, 3, 2);

		// ******************** Line 3 ****************
		// 数量
		Label Quantity = new Label(StringConstants.QUANTITY);
		Quantity.addStyleName("erp-control-label");
		gridLayout.addComponent(Quantity, 0, 3);
		gridLayout.setComponentAlignment(Quantity, Alignment.MIDDLE_CENTER);
		QuantityValue = new TextField();
		QuantityValue.addStyleName("erp-form-control");
		QuantityValue.setRequired(true);
		QuantityValue.setRequiredError("Quantity can not be null.");
		QuantityValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Quantity is a BigDecimal and has 1-3 decimal places."));
		gridLayout.addComponent(QuantityValue, 1, 3);

		// 浮动
		CssLayout ToleranceLayout = new CssLayout();
		ToleranceLayout.addStyleName("erp-form-group erp-form-control-required erp-clearfix");
		gridLayout.addComponent(ToleranceLayout, 2, 3, 3, 3);
		Label Tolerplus = new Label("+");
		Tolerplus.setWidth("");
		Tolerplus.addStyleName("erp-form-label erp-pull-left");
		TolerPlusValue = new TextField();
		TolerPlusValue.addStyleName("erp-form-control erp-pull-left");
		TolerPlusValue.setRequired(true);
		TolerPlusValue.setRequiredError("Plus can not be null.");
		TolerPlusValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Plus is a BigDecimal and has 1-3 decimal places."));
		TolerPlusValue.setWidth("100");

		Label TolerMinus = new Label("%/-");
		TolerMinus.setWidth("");
		TolerMinus.addStyleName("erp-form-label erp-pull-left");
		TolerMinusValue = new TextField();
		TolerMinusValue.addStyleName("erp-form-control erp-pull-left");
		TolerMinusValue.setRequired(true);
		TolerMinusValue.setRequiredError("Minus can not be null.");
		TolerMinusValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Minus is a BigDecimal and has 1-3 decimal places."));
		TolerMinusValue.setWidth("100");
		Label TolerEnd = new Label("%");
		TolerEnd.setWidth("");
		TolerEnd.addStyleName("erp-form-label erp-pull-left");

		ToleranceLayout.addComponent(Tolerplus);
		ToleranceLayout.addComponent(TolerPlusValue);
		ToleranceLayout.addComponent(TolerMinus);
		ToleranceLayout.addComponent(TolerMinusValue);
		ToleranceLayout.addComponent(TolerEnd);

		// ******************** Line 4 ****************
		// 重量单位
		Label unitForm = new Label(StringConstants.Unit);
		unitForm.addStyleName("erp-control-label");
		gridLayout.addComponent(unitForm, 0, 4);
		gridLayout.setComponentAlignment(unitForm, Alignment.MIDDLE_CENTER);
		unitValue = new ComboBox();
		unitValue.addStyleName("erp-form-control");
		unitValue.setRequired(true);
		unitValue.setRequiredError("Unit can not be null.");
		ItemGroup unitValueGroup = new ItemGroup();
		unitValueGroup.setId(ItemConstants.GROUP_QUANTITY_TYPE);
		List<Item> unitValueList = itemService.findByItemGroup(unitValueGroup);
		BeanItemContainer<Item> unitValueContainer = new BeanItemContainer<Item>(Item.class);
		unitValueContainer.addAll(unitValueList);
		unitValue.setContainerDataSource(unitValueContainer);
		unitValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		unitValue.setItemCaptionPropertyId("name");
		unitValue.setNullSelectionAllowed(false);
		unitValue.setValue(itemService.findById(ItemConstants.ITEM_WMT));
		gridLayout.addComponent(unitValue, 1, 4);

		Item WMT = itemService.findByItemGroupAndName(unitValueGroup, "WMT");
		unitValue.select(WMT);

		// Currency
		Label Currency = new Label(StringConstants.Currency);
		Currency.addStyleName("erp-control-label");
		gridLayout.addComponent(Currency, 2, 4);
		gridLayout.setComponentAlignment(Currency, Alignment.MIDDLE_CENTER);
		currencyValue = new ComboBox();
		currencyValue.addStyleName("erp-form-control");
		currencyValue.setRequired(true);
		currencyValue.setRequiredError("Currency can not be null.");
		ItemGroup currencyValueGroup = new ItemGroup();
		currencyValueGroup.setId(ItemConstants.GROUP_CURRENCY_TYPE);
		List<Item> currencyValueList = itemService.findByItemGroup(currencyValueGroup);
		BeanItemContainer<Item> currencyValueContainer = new BeanItemContainer<Item>(Item.class);
		currencyValueContainer.addAll(currencyValueList);
		currencyValue.setContainerDataSource(currencyValueContainer);
		currencyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		currencyValue.setItemCaptionPropertyId("name");
		currencyValue.setNullSelectionAllowed(false);
		currencyValue.setValue(itemService.findById(ItemConstants.ITEM_USD));
		gridLayout.addComponent(currencyValue, 3, 4);

		Item USD = itemService.findByItemGroupAndName(currencyValueGroup, "USD");
		currencyValue.select(USD);

		// ******************** Line 5 ****************
		// Price Short
		Label PriceShortForm = new Label(StringConstants.Price_Short_Form);
		PriceShortForm.addStyleName("erp-control-label");
		gridLayout.addComponent(PriceShortForm, 0, 5);
		gridLayout.setComponentAlignment(PriceShortForm, Alignment.MIDDLE_CENTER);
		PriceShortFormValue = new TextField();
		PriceShortFormValue.addStyleName("erp-form-control");
		PriceShortFormValue.setRequired(true);
		PriceShortFormValue.setRequiredError("Price Short Form can not be null.");
		PriceShortFormValue.addValidator(
				new StringLengthValidator("The Price Short Form must be 0-500 characters.", 0, 500, true));
		gridLayout.addComponent(PriceShortFormValue, 1, 5);
		
		Label qpMonthLabel = new Label(StringConstants.QP_Month);
		qpMonthLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(qpMonthLabel, 2, 5);
		gridLayout.setComponentAlignment(qpMonthLabel, Alignment.MIDDLE_CENTER);
		qpMonthValue = new DateField();
		qpMonthValue.setResolution(Resolution.MONTH);
		qpMonthValue.addStyleName("erp-form-control");
		qpMonthValue.setDateFormat("yyyy-MM");
		gridLayout.addComponent(qpMonthValue, 3, 5);

		// ******************** Line 6 ****************
		// Price Details
		Label priceFormulaLabel = new Label(StringConstants.Price_Details);
		priceFormulaLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(priceFormulaLabel, 0, 6);
		gridLayout.setComponentAlignment(priceFormulaLabel, Alignment.MIDDLE_CENTER);
		priceFormulaValue = new TextArea();
		priceFormulaValue.setWidth("100%");
		priceFormulaValue.setHeight("60px");
		priceFormulaValue.addValidator(
				new StringLengthValidator("The Price Short Form must be 0-250 characters.", 0, 250, true));
		gridLayout.addComponent(priceFormulaValue, 1, 6, 3, 6);

		// Load Port
		Label loadPortLabel = new Label(StringConstants.Load_Port);
		loadPortLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(loadPortLabel, 0, 7);
		gridLayout.setComponentAlignment(loadPortLabel, Alignment.MIDDLE_CENTER);
		loadPortValue = new ErpComboBox();
		loadPortValue.addStyleName("erp-form-control");
		loadPortValue.setRequired(true);
		loadPortValue.setRequiredError("Load Port can not be null.");
		BeanItemContainer<Port> loadPortContainer = new BeanItemContainer<Port>(Port.class);
		List<Port> loadPortValueList = portService.findAll();
		loadPortContainer.addAll(loadPortValueList);
		loadPortValue.setContainerDataSource(loadPortContainer);		
		loadPortValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(loadPortValue, 1, 7);

		// Discharging Port
		Label dischargingPortLabel = new Label(StringConstants.Discharging_Port);
		dischargingPortLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(dischargingPortLabel, 2, 7);
		gridLayout.setComponentAlignment(dischargingPortLabel, Alignment.MIDDLE_CENTER);
		dischargingPortValue = new ErpComboBox();
		dischargingPortValue.addStyleName("erp-form-control");
		dischargingPortValue.setRequired(true);
		dischargingPortValue.setRequiredError("Discharging Port can not be null.");
		BeanItemContainer<Port> dischargingPortContainer = new BeanItemContainer<Port>(Port.class);
		List<Port> dischargingPortValueList = portService.findAll();
		dischargingPortContainer.addAll(dischargingPortValueList);
		dischargingPortValue.setContainerDataSource(dischargingPortContainer);
		dischargingPortValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(dischargingPortValue, 3, 7);

		// Load port Laycan Start
		Label laycanStartDateLabel = new Label(StringConstants.Laycan_Start_Date);
		laycanStartDateLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(laycanStartDateLabel, 0, 8);
		gridLayout.setComponentAlignment(laycanStartDateLabel, Alignment.MIDDLE_CENTER);
		laycanStartDateValue = new DateField();
		laycanStartDateValue.addStyleName("erp-form-control");
		laycanStartDateValue.setDateFormat("yyyy-MM-dd");
		gridLayout.addComponent(laycanStartDateValue, 1, 8);

		laycanStartDateValue.addValueChangeListener(e -> {
			if (laycanStartDateValue.getValue() != null) {
				if (laycanEndDateValue.getValue() != null) {
					if (laycanStartDateValue.getValue().compareTo(laycanEndDateValue.getValue()) > 0) {
						NotificationUtil.show("Laycan Start Date must be less than Laycan End Date.");
						submit.setEnabled(false);
						return;
					} else {
						submit.setEnabled(true);
					}
				} else {
					Calendar c = Calendar.getInstance();
					c.setTime(laycanStartDateValue.getValue());
					c.set(Calendar.DAY_OF_YEAR, c.get(Calendar.DAY_OF_YEAR) + 9);
					laycanEndDateValue.setValue(c.getTime());
				}

				if (latestShipmentDateValue.getValue() != null) {
					if (laycanStartDateValue.getValue().compareTo(latestShipmentDateValue.getValue()) > 0) {
						NotificationUtil.show("Laycan Start Date must be less than Latest shipment Date.");
						submit.setEnabled(false);
						return;
					} else {
						submit.setEnabled(true);
					}
				}

				if (latestArrivalPeriodDateValue.getValue() != null) {
					if (laycanStartDateValue.getValue().compareTo(latestArrivalPeriodDateValue.getValue()) > 0) {
						NotificationUtil.show("Laycan Start Date must be less than Latest Arrival Date.");
						submit.setEnabled(false);
						return;
					} else {
						submit.setEnabled(true);
					}
				}
			}
		});

		// Load port Laycan End
		Label laycanEndDateLabel = new Label(StringConstants.Laycan_End_Date);
		laycanEndDateLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(laycanEndDateLabel, 2, 8);
		gridLayout.setComponentAlignment(laycanEndDateLabel, Alignment.MIDDLE_CENTER);
		laycanEndDateValue = new DateField();
		laycanEndDateValue.addStyleName("erp-form-control");
		laycanEndDateValue.setDateFormat("yyyy-MM-dd");
		gridLayout.addComponent(laycanEndDateValue, 3, 8);

		laycanEndDateValue.addValueChangeListener(e -> {
			if (laycanEndDateValue.getValue() != null) {
				if (laycanStartDateValue.getValue() != null) {
					if (laycanStartDateValue.getValue().compareTo(laycanEndDateValue.getValue()) > 0) {
						NotificationUtil.show("Laycan End Date must be greater than Laycan Start Date.");
						submit.setEnabled(false);
						return;
					} else {
						submit.setEnabled(true);
					}
				}

				if (latestShipmentDateValue.getValue() != null) {
					if (laycanEndDateValue.getValue().compareTo(latestShipmentDateValue.getValue()) > 0) {
						NotificationUtil.show("Laycan End Date must be less than Latest shipment Date.");
						submit.setEnabled(false);
						return;
					} else {
						submit.setEnabled(true);
					}
				}

				if (latestArrivalPeriodDateValue.getValue() != null) {
					if (laycanEndDateValue.getValue().compareTo(latestArrivalPeriodDateValue.getValue()) > 0) {
						NotificationUtil.show("Laycan End Date must be less than Latest Arrival Date.");
						submit.setEnabled(false);
						return;
					} else {
						submit.setEnabled(true);
					}
				}
			}

		});

		// Latest shipment Date
		Label latestShipmentDateLabel = new Label(StringConstants.Latest_shipment_Date);
		latestShipmentDateLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(latestShipmentDateLabel, 0, 9);
		gridLayout.setComponentAlignment(latestShipmentDateLabel, Alignment.MIDDLE_CENTER);
		latestShipmentDateValue = new DateField();
		latestShipmentDateValue.addStyleName("erp-form-control");
		latestShipmentDateValue.setDateFormat("yyyy-MM-dd");
		gridLayout.addComponent(latestShipmentDateValue, 1, 9);

		latestShipmentDateValue.addValueChangeListener(e -> {
			if (latestShipmentDateValue.getValue() != null) {
				if (laycanStartDateValue.getValue() != null) {
					if (laycanStartDateValue.getValue().compareTo(latestShipmentDateValue.getValue()) > 0) {
						NotificationUtil.show("Latest Shipment Date must be greater than Laycan Start Date.");
						submit.setEnabled(false);
						return;
					} else {
						submit.setEnabled(true);
					}
				}

				if (laycanEndDateValue.getValue() != null) {
					if (laycanEndDateValue.getValue().compareTo(latestShipmentDateValue.getValue()) > 0) {
						NotificationUtil.show("Latest Shipment Date must be greater than Laycan End Date.");
						submit.setEnabled(false);
						return;
					} else {
						submit.setEnabled(true);
					}
				}

				if (latestArrivalPeriodDateValue.getValue() != null) {
					if (latestShipmentDateValue.getValue().compareTo(latestArrivalPeriodDateValue.getValue()) > 0) {
						NotificationUtil.show("Latest Shipment Date must be less than Latest Arrival Date.");
						submit.setEnabled(false);
						return;
					} else {
						submit.setEnabled(true);
					}
				}
			}

		});

		// Latest Arrival Date
		Label latestArrivalPeriodDateLabel = new Label(StringConstants.Latest_Arrival_Date);
		latestArrivalPeriodDateLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(latestArrivalPeriodDateLabel, 2, 9);
		gridLayout.setComponentAlignment(latestArrivalPeriodDateLabel, Alignment.MIDDLE_CENTER);
		latestArrivalPeriodDateValue = new DateField();
		latestArrivalPeriodDateValue.addStyleName("erp-form-control");
		latestArrivalPeriodDateValue.setDateFormat("yyyy-MM-dd");
		gridLayout.addComponent(latestArrivalPeriodDateValue, 3, 9);

		latestArrivalPeriodDateValue.addValueChangeListener(e -> {
			if (latestArrivalPeriodDateValue.getValue() != null) {
				if (laycanStartDateValue.getValue() != null) {
					if (laycanStartDateValue.getValue().compareTo(latestArrivalPeriodDateValue.getValue()) > 0) {
						NotificationUtil.show("Latest Arrival Date must be greater than Laycan Start Date.");
						submit.setEnabled(false);
						return;
					} else {
						submit.setEnabled(true);
					}
				}

				if (laycanEndDateValue.getValue() != null) {
					if (laycanEndDateValue.getValue().compareTo(latestArrivalPeriodDateValue.getValue()) > 0) {
						NotificationUtil.show("Latest Arrival Date must be greater than Laycan End Date.");
						submit.setEnabled(false);
						return;
					} else {
						submit.setEnabled(true);
					}
				}

				if (latestShipmentDateValue.getValue() != null) {
					if (latestShipmentDateValue.getValue().compareTo(latestArrivalPeriodDateValue.getValue()) > 0) {
						NotificationUtil.show("Latest Arrival Date must be greater than Latest Shipment Date.");
						submit.setEnabled(false);
						return;
					} else {
						submit.setEnabled(true);
					}
				}
			}

		});

		// Incoterms
		Label incotermsLabel = new Label(StringConstants.Incoterms);
		incotermsLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(incotermsLabel, 0, 10);
		gridLayout.setComponentAlignment(incotermsLabel, Alignment.MIDDLE_CENTER);
		incotermsValue = new ComboBox();
		incotermsValue.setRequired(true);
		incotermsValue.setRequiredError("Incoterms can not be null.");
		incotermsValue.addStyleName("erp-form-control");
		ItemGroup incotermsValueGroup = new ItemGroup();
		incotermsValueGroup.setId(ItemConstants.GROUP_INCORTERM_TYPE);
		List<Item> incotermsValueList = itemService.findByItemGroup(incotermsValueGroup);
		BeanItemContainer<Item> incotermsContainer = new BeanItemContainer<Item>(Item.class);
		incotermsContainer.addAll(incotermsValueList);
		incotermsValue.setContainerDataSource(incotermsContainer);
		incotermsValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		incotermsValue.setItemCaptionPropertyId("name");
		incotermsValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(incotermsValue, 1, 10);

		// Notes
		Label memoLabel = new Label(StringConstants.Notes);
		memoLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(memoLabel, 0, 11);
		gridLayout.setComponentAlignment(memoLabel, Alignment.MIDDLE_CENTER);
		memoValue = new TextArea();
		memoValue.setWidth("100%");
		memoValue.setHeight("60px");
		gridLayout.addComponent(memoValue, 1, 11, 3, 11);

		// 提交
		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-primary");
		// submit.setWidth("100px");

		mainLayout.addComponents(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

		panel.setContent(mainLayout);

	}

	public void initData(Contractresource resourceItem) {
		this.resourceItem = resourceItem;
		resourceId = resourceItem.getResourceRef();
		if (resourceItem.getContract().getRoleId().getId() == 1) {
			EdidCounterparty.setEnabled(false);
			CounterParty.setVisible(false);
			EdidCounterparty.setVisible(false);
			cancelCounterparty.setVisible(false);
			CloneCounterparty.setVisible(false);
			CounterpartyResourceValue.setVisible(false);
			// AllcateAmount.setVisible(false);
			// AllcateAmountValue.setVisible(false);
			buyback.setVisible(true);
			buybackValue.setVisible(true);
		} else {
			ResourceOrBatch = "Batch Ref.: ";
			EdidCounterparty.setEnabled(true);
			CounterParty.setVisible(true);
			EdidCounterparty.setVisible(true);
			cancelCounterparty.setVisible(true);
			CloneCounterparty.setVisible(true);
			CounterpartyResourceValue.setVisible(true);
			buyback.setVisible(false);
			buybackValue.setVisible(false);
			
			// AllcateAmount.setVisible(true);
			// AllcateAmountValue.setVisible(true);
		}
		Commodity commodity = commodityService.findById(resourceItem.getCommodityId());
		if (commodity != null) {
			CommodityValue.setValue(commodity.getGroup());

			BrandValue.setValue(commodity);
			commodityNameCnValue.setValue(commodity.getCnName());

			loadPortValue.setValue(commodity.getLoadPort());
			dischargingPortValue.setValue(commodity.getDischargingPort());
		}
		if (resourceItem.getResourceRef() != null) {
			ResourceRef.setValue(ResourceOrBatch + resourceItem.getResourceRef());
		} else {
			ResourceRef.setValue(ResourceOrBatch + resourceItem.getContract().getContractId());
		}
		QuantityValue.setValue(resourceItem.getQuantity().toString());
		if (resourceItem.getTolerancePlus() != null)
			TolerPlusValue.setValue(resourceItem.getTolerancePlus().toString());
		if (resourceItem.getToleranceMinus() != null)
			TolerMinusValue.setValue(resourceItem.getToleranceMinus().toString());

		currencyValue.setValue(resourceItem.getCurrency());
		unitValue.setValue(resourceItem.getUint());
		if (resourceItem.getCounterpartyResource() != null) {
			CounterpartyResourceValue.setValue(resourceItem.getCounterpartyResource().getResourceRef());
		}

		if (resourceItem.getPriceDetail() == null || resourceItem.getPriceDetail().equals(""))
			PriceShortFormValue.clear();
		else
			PriceShortFormValue.setValue(resourceItem.getPriceDetail());

		if (resourceItem.getPriceFormula() == null || resourceItem.getPriceFormula().equals(""))
			priceFormulaValue.clear();
		else
			priceFormulaValue.setValue(resourceItem.getPriceFormula());
		incotermsValue.setValue(resourceItem.getIncoterms());
		loadPortValue.setValue(resourceItem.getLoadPort());
		dischargingPortValue.setValue(resourceItem.getDischargingPort());
		laycanStartDateValue.setValue(resourceItem.getLaycanStartDate());
		laycanEndDateValue.setValue(resourceItem.getLaycanEndDate());
		latestShipmentDateValue.setValue(resourceItem.getLatestShipmentDate());
		latestArrivalPeriodDateValue.setValue(resourceItem.getLatestArrivalPeriodDate());
		qpMonthValue.setValue(resourceItem.getQpMonth());

		if(resourceItem.getBuyback()!=null&&resourceItem.getBuyback().equalsIgnoreCase("true")){
			buybackValue.setValue(true);
		}
		
		if (resourceItem.getMemo() == null || resourceItem.getMemo().equals(""))
			memoValue.clear();
		else
			memoValue.setValue(resourceItem.getMemo());

		BrandValue.addValueChangeListener(e -> {
			if (BrandValue.getValue() != null) {
				Commodity commodityValue = (Commodity) BrandValue.getValue();

				resourceId = contractresourceService.findResourceRef(resourceItem.getContract(), commodityValue);

				ResourceRef.setValue(ResourceOrBatch + resourceId);
				commodityNameCnValue.setValue(commodityValue.getCnName());

				loadPortValue.setValue(commodityValue.getLoadPort());
				dischargingPortValue.setValue(commodityValue.getDischargingPort());
			}
		});
	}

	private void initEvent() {
		EdidCounterparty.addClickListener(e -> {
			if (BrandValue.getValue() == null || BrandValue.getValue().equals("")) {
				NotificationUtil.show("Please select a Brand ");
				return;
			}
			EditIntentionCounterpartyResourceWindow editIntentionCounterpartyResourceWindow = new EditIntentionCounterpartyResourceWindow(
					context);
			// editIntentionCounterpartyResourceWindow.setWidth("1000");
			UI.getCurrent().addWindow(editIntentionCounterpartyResourceWindow);
			editIntentionCounterpartyResourceWindow.inint((com.bpt.entity.Commodity) BrandValue.getValue());
			editIntentionCounterpartyResourceWindow.setTextField(CounterpartyResourceValue);
		});

		/*
		 * AllcateAmountValue.addValueChangeListener(e -> { try { String str =
		 * AllcateAmountValue.getValue(); String newStr =
		 * AllcateAmountValue.getValue().trim().replaceAll(",", "");
		 * 
		 * if(!str.equals(newStr)){ AllcateAmountValue.setValue(newStr); return;
		 * } AllcateAmountValue.validate(); submit.setEnabled(true); } catch
		 * (InvalidValueException invalidValueException) {
		 * NotificationUtil.show(invalidValueException.getMessage());
		 * AllcateAmountValue.setValidationVisible(true);
		 * submit.setEnabled(false); } });
		 */

		QuantityValue.addValueChangeListener(e -> {
			try {
				String str = QuantityValue.getValue();
				String newStr = QuantityValue.getValue().trim().replaceAll(",", "");

				if (!str.equals(newStr)) {
					QuantityValue.setValue(newStr);
					return;
				}
				QuantityValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				QuantityValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		TolerPlusValue.addValueChangeListener(e -> {
			try {
				String str = TolerPlusValue.getValue();
				String newStr = TolerPlusValue.getValue().trim().replaceAll(",", "");

				if (!str.equals(newStr)) {
					TolerPlusValue.setValue(newStr);
					return;
				}
				TolerPlusValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				TolerPlusValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		TolerMinusValue.addValueChangeListener(e -> {
			try {
				String str = TolerMinusValue.getValue();
				String newStr = TolerMinusValue.getValue().trim().replaceAll(",", "");

				if (!str.equals(newStr)) {
					TolerMinusValue.setValue(newStr);
					return;
				}
				TolerMinusValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				TolerMinusValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		PriceShortFormValue.addValueChangeListener(e -> {
			try {
				PriceShortFormValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				PriceShortFormValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		submit.addClickListener(e -> {
			String msg = checkDate();
			if (!StringUtils.isTrimEmpty(msg)) {
				NotificationUtil.show(msg);
				submit.setEnabled(true);
				return;
			}

			if (laycanStartDateValue.getValue() == null && latestShipmentDateValue.getValue() == null
					&& latestArrivalPeriodDateValue.getValue() == null) {
				NotificationUtil
						.error("Laycan Dates, Latest Shipment Date, Lastest Arrival Date must have at least one set.");
				return;
			}

			if (laycanStartDateValue.getValue() != null && laycanEndDateValue.getValue() == null) {
				NotificationUtil.error("Laycan End Date can not be null.");
				return;
			}

			if (incotermsValue.getValue() == null) {
				NotificationUtil.error("Incoterms can not be null.");
				return;
			}

			save();

		});

		CommodityValue.addValueChangeListener(e -> {
			List<Commodity> CommodityValueList = commodityService.findByGroupId((Item) CommodityValue.getValue());
			BeanItemContainer<Commodity> CommodityValueContainer = new BeanItemContainer<Commodity>(Commodity.class);
			CommodityValueContainer.addAll(CommodityValueList);
			BrandValue.setContainerDataSource(CommodityValueContainer);
			BrandValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
			BrandValue.setItemCaptionPropertyId("name");

		});

	}

	private String checkDate() {
		List<Date> dateList = new ArrayList<Date>();
		List<String> dateNameList = new ArrayList<String>();

		if (laycanStartDateValue.getValue() != null) {
			dateList.add(laycanStartDateValue.getValue());
			dateNameList.add("Laycan Start Date");
		}
		if (laycanEndDateValue.getValue() != null) {
			dateList.add(laycanEndDateValue.getValue());
			dateNameList.add("Laycan End Date");
		}

		if (latestShipmentDateValue.getValue() != null) {
			dateList.add(latestShipmentDateValue.getValue());
			dateNameList.add("Latest shipment Date");
		}

		if (latestArrivalPeriodDateValue.getValue() != null) {
			dateList.add(latestArrivalPeriodDateValue.getValue());
			dateNameList.add("Latest Arrival Date");
		}

		if (dateList.size() <= 1)
			return "";

		for (int f = 0; f < dateList.size() - 1; f++) {
			for (int s = f + 1; s < dateList.size(); s++) {
				if (dateList.get(f).compareTo(dateList.get(s)) > 0) {
					return dateNameList.get(f) + " must be less than " + dateNameList.get(s) + ".";
				}
			}
		}

		return "";
	}

	private void save() {
		// submit.setEnabled(false);

		if (CommodityValue.getValue() == null || CommodityValue.getValue().equals("")) {
			NotificationUtil.error("Commodity cannot be null");
			return;
		}
		if (BrandValue.getValue() == null || BrandValue.getValue().equals("")) {
			NotificationUtil.error("Brand cannot be null");
			return;
		}else{
			Commodity commodity = (Commodity) BrandValue.getValue();
			if(resourceItem!=null&&resourceId!=null){
				if(!contractresourceService.verfiyDupResource(resourceItem.getContract(), resourceId, commodity)){
					NotificationUtil.error("Same Brand Resource exsit in this Contract");
					return;
				}
			}
		}
		
		if (QuantityValue.getValue() == null || QuantityValue.getValue().equals("")) {
			NotificationUtil.error("Quantity cannot be null");
			return;
		}
		if (unitValue.getValue() == null || unitValue.getValue().equals("")) {
			NotificationUtil.error("Unit cannot be null");
			return;
		}
		if (currencyValue.getValue() == null || currencyValue.getValue().equals("")) {
			NotificationUtil.error("Currency cannot be null");
			return;
		}
		if (PriceShortFormValue.getValue() == null || PriceShortFormValue.getValue().equals("")) {
			NotificationUtil.error("Price Short Form can not be null.");
			return;
		}
		if (loadPortValue.getValue() == null || loadPortValue.getValue().equals("")) {
			NotificationUtil.error("Load Port cannot be null");
			return;
		}
		if (dischargingPortValue.getValue() == null || dischargingPortValue.getValue().equals("")) {
			NotificationUtil.error("Discharging Port cannot be null");
			return;
		}

		resourceItem.setCommodityId(((Commodity) BrandValue.getValue()).getId());
		resourceItem.setQuantity(new BigDecimal(QuantityValue.getValue() == null || QuantityValue.getValue().equals("")
				? "0" : QuantityValue.getValue()));
		resourceItem.setBalQty(new BigDecimal(QuantityValue.getValue() == null || QuantityValue.getValue().equals("")
				? "0" : QuantityValue.getValue()));
		resourceItem
				.setTolerancePlus(new BigDecimal(TolerPlusValue.getValue() == null ? "0" : TolerPlusValue.getValue()));
		resourceItem.setToleranceMinus(
				new BigDecimal(TolerMinusValue.getValue() == null ? "0" : TolerMinusValue.getValue()));

		resourceItem.setResourceRef(resourceId);
		resourceItem.setCurrency((Item) currencyValue.getValue());
		resourceItem.setUint((Item) unitValue.getValue());
		
		resourceItem.setBuyback(buybackValue.getValue().toString());
		
		// 在设置新的对手资源时，因将之前的对手资源保存起来
		counterpartyResource = resourceItem.getCounterpartyResource();		
		resourceItem.setCounterpartyResource(
				contractresourceService.findByResourceRef(CounterpartyResourceValue.getValue()));
		if (PriceShortFormValue.getValue() == null || PriceShortFormValue.getValue().equals(""))
			resourceItem.setPriceDetail(null);
		else
			resourceItem.setPriceDetail(PriceShortFormValue.getValue());

		if (priceFormulaValue.getValue() == null || priceFormulaValue.getValue().equals(""))
			resourceItem.setPriceFormula(null);
		else
			resourceItem.setPriceFormula(priceFormulaValue.getValue());

		if (incotermsValue.getValue() == null)
			resourceItem.setIncoterms(null);
		else
			resourceItem.setIncoterms((Item) incotermsValue.getValue());

		if (loadPortValue.getValue() == null)
			resourceItem.setLoadPort(null);
		else
			resourceItem.setLoadPort((Port) loadPortValue.getValue());

		if (dischargingPortValue.getValue() == null)
			resourceItem.setDischargingPort(null);
		else
			resourceItem.setDischargingPort((Port) dischargingPortValue.getValue());

		resourceItem.setQpMonth(qpMonthValue.getValue());
		resourceItem.setLaycanStartDate(laycanStartDateValue.getValue());
		resourceItem.setLaycanEndDate(laycanEndDateValue.getValue());
		resourceItem.setLatestShipmentDate(latestShipmentDateValue.getValue());
		resourceItem.setLatestArrivalPeriodDate(latestArrivalPeriodDateValue.getValue());
		if (memoValue.getValue() == null || memoValue.getValue().equals(""))
			resourceItem.setMemo(null);
		else
			resourceItem.setMemo(memoValue.getValue());

		resourceItem = contractresourceService.save(resourceItem);		
		
		// 这一步可能没必要，暂且保留
		refreshCounterPartyResourceBal(resourceItem);

		// 更新之前对手资源的可供量
		if (counterpartyResource != null) {
			refreshCounterPartyResourceBal(counterpartyResource);
		}

		// 更新当前对手资源的可供量
		if (resourceItem.getCounterpartyResource() != null) {
			refreshCounterPartyResourceBal(resourceItem.getCounterpartyResource());
		}

		commitAfter();
	}

	public int refreshCounterPartyResourceBal(Contractresource resource) {
		BigDecimal useAmount = contractresourceService.findCounterPartyAmnout(resource);
		if (useAmount != null) {
			resource.setBalQty(resource.getQuantity().subtract(useAmount));
		} else {
			resource.setBalQty(resource.getQuantity());
		}
		contractresourceService.save(resource);
		return 1;
	}

	public void commitAfter() {
		close();
		if( UI.getCurrent().getNavigator().getCurrentView().getClass()== IntentionDetail.class ){
			IntentionDetail view = (IntentionDetail) UI.getCurrent().getNavigator().getCurrentView();
			view.getMainSheet().refreshCommodity();
		}
	}

	public void initNewData(Contractresource resourceItem) {
		this.resourceItem = resourceItem;
		resourceId = resourceItem.getContract().getContractId();
		if (resourceItem.getContract().getRoleId().getId() == 1) {
			EdidCounterparty.setEnabled(false);
			CounterParty.setVisible(false);
			EdidCounterparty.setVisible(false);
			CounterpartyResourceValue.setVisible(false);
			CloneCounterparty.setVisible(false);
			cancelCounterparty.setVisible(false);
			// AllcateAmount.setVisible(false);
			// AllcateAmountValue.setVisible(false);
			buyback.setVisible(true);
			buybackValue.setVisible(true);
		} else {
			ResourceOrBatch = "Batch Ref.: ";
			buyback.setVisible(false);
			buybackValue.setVisible(false);
		}
		TolerPlusValue.setValue(resourceItem.getTolerancePlus().toString());
		TolerMinusValue.setValue(resourceItem.getToleranceMinus().toString());
		ResourceRef.setValue(ResourceOrBatch + resourceItem.getContract().getContractId());

		BrandValue.addValueChangeListener(e -> {
			if (BrandValue.getValue() != null) {
				Commodity commodity = (Commodity) BrandValue.getValue();

				resourceId = contractresourceService.findResourceRef(resourceItem.getContract(), commodity);

				ResourceRef.setValue(ResourceOrBatch + resourceId);
				commodityNameCnValue.setValue(commodity.getCnName());

				loadPortValue.setValue(commodity.getLoadPort());
				dischargingPortValue.setValue(commodity.getDischargingPort());
			}
		});
	}

}
