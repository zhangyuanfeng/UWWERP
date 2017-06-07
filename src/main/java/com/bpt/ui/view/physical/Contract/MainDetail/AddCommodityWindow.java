package com.bpt.ui.view.physical.Contract.MainDetail;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.regex.Pattern;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.ContractResourcePriceAmend;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.ContractresourceAmend;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Port;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.entity.ResourcePriceQpAmend;
import com.bpt.service.CommodityService;
import com.bpt.service.CommodityTypicalValueService;
import com.bpt.service.ContractResourcePriceAmendService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceAmendService;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.PortService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.ResourceComponentService;
import com.bpt.service.ResourcePriceQPService;
import com.bpt.service.ResourcePriceQpAmendService;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.TextArea;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class AddCommodityWindow extends Window {

	private ComboBox CommodityValue;
	private ComboBox BrandValue;
	private ComboBox unitValue;
	private TextField QuantityValue;
	private TextField commodityNameCnValue;
	private TextField TolerPlusValue;
	private TextField TolerMinusValue;
	private TextField PriceShortFormValue;
	private TextArea priceFormulaValue;
	private TextArea floorPriceDetailsValue;
	private ComboBox loadPortValue;
	private ComboBox dischargingPortValue;
	private ComboBox basisPortValue;
	private ComboBox incotermsValue;
	private ComboBox settlementValue;
	private ComboBox priceUintValue;
	private ComboBox feSettlementValue;
	private ComboBox chemicalSettlementValue;
	private DateField laycanStartDateValue;
	private DateField laycanEndDateValue;
	private DateField latestShipmentDateValue;
	private DateField latestArrivalPeriodDateValue;
	private TextArea memoValue;
	private TextField CounterpartyResourceValue;
	private TextField ProvisionalQPRemarksValue;
	private TextField FinalQPRemarksValue;
	private ComboBox currencyValue;
	private Label CounterpartyBal;
	private CheckBox isFloorPriceValue;
	private TextField turntimeValue;
	private TextField demurrageRateValue;
	private TextArea latestLcDateDescValue;
	private TextArea latestCiqDateDescValue;

	private Button EdidCounterparty;
	private Button CloneCounterparty;
	private Button submit;

	private String resourceId;

	private ItemService itemService;

	private CommodityService commodityService;

	private ContractresourceService contractresourceService;

	private ContractresourceAmendService contractresourceAmendService;

	private ResourcePriceQpAmendService resourcePriceQpAmendService;

	private ContractResourcePriceAmendService contractResourcePriceAmendService;

	private PriceIndexService priceComponentService;

	private ContractresourcePriceService contractresourcePriceService;

	private Contractresource resourceItem;

	private Table provisionalPriceTable;

	private Table finalPriceTable;

	private BeanItemContainer<ContractResourcePrice> provisionalPriceContainer;

	private BeanItemContainer<ContractResourcePrice> finalPriceContainer;

	private Contractresource counterpartyResource;

	private ResourcePriceQPService resourcePriceQPService;

	private CommodityTypicalValueService commodityTypicalValueService;

	private ContractShipmentEventService contractShipmentEventService;

	private ResourceComponentService resourceComponentService;

	private PortService portService;

	private Label ResourceRef;

	private String ResourceOrBatch;

	private Label CounterParty;
	private EditPriceComponentWindow editPriceComponentWindow;

	public AddCommodityWindow(@Autowired ApplicationContext context) {
		super(); // Set window caption
		center();

		itemService = context.getBean(ItemService.class);

		commodityService = context.getBean(CommodityService.class);

		contractresourceService = context.getBean(ContractresourceService.class);

		priceComponentService = context.getBean(PriceIndexService.class);
		portService = context.getBean(PortService.class);
		contractresourcePriceService = context.getBean(ContractresourcePriceService.class);

		resourcePriceQPService = context.getBean(ResourcePriceQPService.class);

		commodityTypicalValueService = context.getBean(CommodityTypicalValueService.class);

		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);

		resourceComponentService = context.getBean(ResourceComponentService.class);

		contractresourceAmendService = context.getBean(ContractresourceAmendService.class);

		resourcePriceQpAmendService = context.getBean(ResourcePriceQpAmendService.class);

		contractResourcePriceAmendService = context.getBean(ContractResourcePriceAmendService.class);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15  erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setHeight("600px");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		ResourceRef = new Label();
		mainLayout.addComponent(ResourceRef);
		ResourceOrBatch = "Resource Ref.:";
		ResourceRef.setValue(ResourceOrBatch);
		// è¡¨å•å¸ƒå±€
		GridLayout gridLayout = new GridLayout(4, 23);
		gridLayout.addStyleName("erp-form");
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");

		// ******************** Line 1 ****************
		// Commodity
		Label Commodity = new Label(StringConstants.COMMODITY);
		CommodityValue = new ComboBox();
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

		// å•†å“
		Label Brand = new Label(StringConstants.Brand);
		BrandValue = new ComboBox();
		BrandValue.setRequired(true);
		BrandValue.setRequiredError("Brand can not be null.");
		BrandValue.setNullSelectionAllowed(false);

		BrandValue.addValueChangeListener(e -> {
			try {
				BrandValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				BrandValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		// ******************** Line 2 ****************
		CounterParty = new Label(StringConstants.RESOURCE_REF);
		CounterpartyResourceValue = new TextField();
		CounterpartyResourceValue.setEnabled(false);

		EdidCounterparty = new Button(StringConstants.Allocate);
		HorizontalLayout resouceLayout = new HorizontalLayout();
		resouceLayout.addComponent(CounterpartyResourceValue);
		resouceLayout.addComponent(EdidCounterparty);

		EdidCounterparty.addClickListener(e -> {
			if (BrandValue.getValue() == null) {
				NotificationUtil.errorrYellowCenter("Please select a commodity and a brand!");
				return;
			}
			EditCounterpartyResourceWindow editCounterpartyResourceWindow = new EditCounterpartyResourceWindow(context);

			editCounterpartyResourceWindow.setWidth("1000");
			UI.getCurrent().addWindow(editCounterpartyResourceWindow);
			editCounterpartyResourceWindow.inint((com.bpt.entity.Commodity) BrandValue.getValue());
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

		/*
		 * AllcateAmount = new Label("Allocate Amount"); AllcateAmountValue =
		 * new TextField();
		 * 
		 * AllcateAmountValue.addValidator( new
		 * RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
		 * "The Quantity is a Double and has 1-3 decimal places."));
		 * 
		 * AllcateAmountValue.addValueChangeListener(e -> { try { String str =
		 * AllcateAmountValue.getValue(); String newStr =
		 * AllcateAmountValue.getValue().trim().replaceAll(",", "");
		 * 
		 * if(!str.equals(newStr)){ AllcateAmountValue.setValue(newStr); return;
		 * }
		 * 
		 * AllcateAmountValue.validate(); submit.setEnabled(true); } catch
		 * (InvalidValueException invalidValueException) {
		 * NotificationUtil.show(invalidValueException.getMessage());
		 * AllcateAmountValue.setValidationVisible(true);
		 * submit.setEnabled(false); } });
		 */

		// 资源中文名
		Label commodityNameCn = new Label(StringConstants.Commodity_CN);
		commodityNameCn.addStyleName("erp-control-label");
		commodityNameCnValue = new TextField();
		commodityNameCnValue.addStyleName("erp-form-control");
		commodityNameCnValue.setEnabled(false);

		// ******************** Line 3 ****************
		Label Quantity = new Label(StringConstants.QUANTITY);
		QuantityValue = new TextField();
		QuantityValue.setRequired(true);
		QuantityValue.setRequiredError("Quantity can not be null.");
		QuantityValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Quantity is a Double and has 1-3 decimal places."));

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

		// æµ®åŠ¨
		HorizontalLayout ToleranceLayout = new HorizontalLayout();
		Label Tolerplus = new Label("+");
		TolerPlusValue = new TextField();
		TolerPlusValue.setRequired(true);
		TolerPlusValue.setRequiredError("Plus can not be null.");
		TolerPlusValue.addValidator(
				new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$", "The Plus is a Double and has 1-3 decimal places."));
		TolerPlusValue.setWidth("100");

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

		Label TolerMinus = new Label("%/-");
		TolerMinusValue = new TextField();
		TolerMinusValue.setRequired(true);
		TolerMinusValue.setRequiredError("Minus can not be null.");
		TolerMinusValue.addValidator(
				new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$", "The Minus is a Double and has 1-3 decimal places."));
		TolerMinusValue.setWidth("100");
		Label TolerEnd = new Label("%");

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

		ToleranceLayout.addComponent(Tolerplus);
		ToleranceLayout.addComponent(TolerPlusValue);
		ToleranceLayout.addComponent(TolerMinus);
		ToleranceLayout.addComponent(TolerMinusValue);
		ToleranceLayout.addComponent(TolerEnd);

		// ******************** Line 4 ****************
		// Unit
		Label unitForm = new Label(StringConstants.Unit);
		unitValue = new ComboBox();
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
		Item WMTItem = itemService.findById(ItemConstants.ITEM_WMT);
		unitValue.setValue(WMTItem);
		unitValue.addValueChangeListener(e -> {
			try {
				unitValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				unitValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		// Currency
		Label Currency = new Label(StringConstants.Currency);
		currencyValue = new ComboBox();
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
		Item usdCurreny = itemService.findById(ItemConstants.ITEM_USD);
		currencyValue.setValue(usdCurreny);

		currencyValue.addValueChangeListener(e -> {
			try {
				currencyValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				currencyValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		// ******************** Line 5 ****************
		Label PriceShortForm = new Label(StringConstants.Price_Short_Form);
		PriceShortFormValue = new TextField();
		PriceShortFormValue.addValidator(
				new StringLengthValidator("The Price Short Form must be 0-250 characters.", 0, 250, true));
		PriceShortFormValue.setWidth("100%");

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

		// ******************** Line 6 ****************
		// Price Details
		Label priceFormulaLabel = new Label(StringConstants.Price_Details);
		priceFormulaValue = new TextArea();
		priceFormulaValue.setWidth("100%");
		priceFormulaValue.setHeight("60px");
		priceFormulaValue.addValidator(
				new StringLengthValidator("The Price Short Form must be 0-250 characters.", 0, 250, true));

		priceFormulaValue.addValueChangeListener(e -> {
			try {
				priceFormulaValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				priceFormulaValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		// Load port Laycan Start
		Label laycanStartDateLabel = new Label(StringConstants.Laycan_Start_Date);
		laycanStartDateValue = new DateField();
		laycanStartDateValue.setDateFormat("yyyy-MM-dd");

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
		laycanEndDateValue = new DateField();
		laycanEndDateValue.setDateFormat("yyyy-MM-dd");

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

		// Load Port
		Label loadPortLabel = new Label(StringConstants.LOADING_PORT);
		loadPortValue = new ComboBox();
		loadPortValue.setRequired(true);
		loadPortValue.setRequiredError("Load Port can not be null.");
		BeanItemContainer<Port> loadPortContainer = new BeanItemContainer<Port>(Port.class);
		List<Port> loadPortValueList = portService.findAll();
		loadPortContainer.addAll(loadPortValueList);
		loadPortValue.setContainerDataSource(loadPortContainer);
		loadPortValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		loadPortValue.setItemCaptionPropertyId("name");
		loadPortValue.setNullSelectionAllowed(false);

		loadPortValue.addValueChangeListener(e -> {
			try {
				loadPortValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				loadPortValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		// Load Start
		// Label loadStartDateValueLabel = new Label("Load Start Date");
		// loadStartDateValue = new DateField();
		// loadStartDateValue.setDateFormat("yyyy-MM-dd");

		// Load End
		// Label loadEndDateValueLabel = new Label("Load End Date");
		// loadEndDateValue = new DateField();
		// loadEndDateValue.setDateFormat("yyyy-MM-dd");

		// Discharging Port
		Label dischargingPortLabel = new Label(StringConstants.BL_DISCHARGE_PORT);
		dischargingPortValue = new ComboBox();
		dischargingPortValue.setRequired(true);
		dischargingPortValue.setRequiredError("Discharging Port can not be null.");
		BeanItemContainer<Port> dischargingPortContainer = new BeanItemContainer<Port>(Port.class);
		List<Port> dischargingPortValueList = portService.findAll();
		dischargingPortContainer.addAll(dischargingPortValueList);
		dischargingPortValue.setContainerDataSource(dischargingPortContainer);
		dischargingPortValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		dischargingPortValue.setItemCaptionPropertyId("name");
		dischargingPortValue.setNullSelectionAllowed(false);

		dischargingPortValue.addValueChangeListener(e -> {
			try {
				dischargingPortValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				dischargingPortValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		// Discharge End
		// Label dischargeEndDateValueLabel = new Label("Discharge End Date");
		// dischargeEndDateValue = new DateField();
		// dischargeEndDateValue.setDateFormat("yyyy-MM-dd");

		// basis port
		Port qingdaoPort = portService.findById(ItemConstants.PORT_QINGDAO);
		Label basisPortLabel = new Label(StringConstants.BASIS_PORT);
		basisPortLabel.setVisible(false);

		basisPortValue = new ComboBox();
		basisPortValue.setVisible(false);
		basisPortValue.setRequired(true);
		basisPortValue.setRequiredError("Basic Port can not be null.");
		BeanItemContainer<Port> basisPortContainer = new BeanItemContainer<Port>(Port.class);
		List<Port> basisPortValueList = portService.findAll();
		basisPortContainer.addAll(basisPortValueList);
		basisPortValue.setContainerDataSource(basisPortContainer);
		basisPortValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		basisPortValue.setItemCaptionPropertyId("name");
		basisPortValue.setNullSelectionAllowed(false);
		basisPortValue.setValue(qingdaoPort);
		basisPortValue.addValueChangeListener(e -> {
			try {
				basisPortValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				basisPortValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		// Incoterms
		Label incotermsLabel = new Label(StringConstants.Incoterms);
		incotermsValue = new ComboBox();
		incotermsValue.setRequired(true);
		incotermsValue.setRequiredError("Incoterms can not be null.");
		ItemGroup incotermsValueGroup = new ItemGroup();
		incotermsValueGroup.setId(ItemConstants.GROUP_INCORTERM_TYPE);
		List<Item> incotermsValueList = itemService.findByItemGroup(incotermsValueGroup);
		BeanItemContainer<Item> incotermsContainer = new BeanItemContainer<Item>(Item.class);
		incotermsContainer.addAll(incotermsValueList);
		incotermsValue.setContainerDataSource(incotermsContainer);
		incotermsValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		incotermsValue.setItemCaptionPropertyId("name");
		incotermsValue.setNullSelectionAllowed(false);
		incotermsValue.addValueChangeListener((e) -> {
			basisPortValue.setRequired(false);
			basisPortValue.setValue(qingdaoPort);
			basisPortValue.setRequired(true);

			if (incotermsValue.getValue() == null) {
				return;
			}
			Item item = (Item) incotermsValue.getValue();
			if (item.getId() == ItemConstants.ITEM_INCOTERMS_CFR) {
				basisPortLabel.setVisible(true);
				basisPortValue.setVisible(true);
			} else {
				basisPortLabel.setVisible(false);
				basisPortValue.setVisible(false);
			}

		});

		// Settlement
		Label settlementLabel = new Label(StringConstants.Weight_Settlement);
		settlementValue = new ComboBox();
		settlementValue.setRequired(true);
		settlementValue.setRequiredError("Weight Settlement can not be null.");
		ItemGroup settlementValueGroup = new ItemGroup();
		settlementValueGroup.setId(ItemConstants.GROUP_WEIGHTP_SETTLEMENT);
		List<Item> settlementValueList = itemService.findByItemGroup(settlementValueGroup);
		BeanItemContainer<Item> settlementContainer = new BeanItemContainer<Item>(Item.class);
		settlementContainer.addAll(settlementValueList);
		settlementValue.setContainerDataSource(settlementContainer);
		settlementValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		settlementValue.setItemCaptionPropertyId("name");
		settlementValue.setNullSelectionAllowed(false);

		settlementValue.addValueChangeListener(e -> {
			try {
				settlementValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				settlementValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		// Unit Settlement
		Label priceUintLabel = new Label(StringConstants.Unit_Settlement);
		priceUintValue = new ComboBox();
		priceUintValue.setRequired(true);
		priceUintValue.setRequiredError("Unit Settlement can not be null.");
		ItemGroup priceUintValueGroup = new ItemGroup();
		priceUintValueGroup.setId(ItemConstants.GROUP_QUANTITY_TYPE);
		List<Item> priceUintValueList = itemService.findByItemGroup(priceUintValueGroup);
		BeanItemContainer<Item> priceUintValueContainer = new BeanItemContainer<Item>(Item.class);
		priceUintValueContainer.addAll(priceUintValueList);
		priceUintValue.setContainerDataSource(priceUintValueContainer);
		priceUintValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		priceUintValue.setItemCaptionPropertyId("name");
		priceUintValue.setNullSelectionAllowed(false);
		Item dmtUnit = itemService.findById(ItemConstants.ITEM_DMT);
		priceUintValue.setValue(dmtUnit);
		priceUintValue.addValueChangeListener(e -> {
			try {
				priceUintValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				priceUintValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		Label feSettlementLabel = new Label(StringConstants.Fe_Settlement);
		feSettlementValue = new ComboBox();
		feSettlementValue.setRequired(true);
		feSettlementValue.setRequiredError("Fe Settlement can not be null.");
		ItemGroup feSettlementValueGroup = new ItemGroup();
		feSettlementValueGroup.setId(ItemConstants.GROUP_FE_SETTLEMENT);
		List<Item> feSettlementValueList = itemService.findByItemGroup(feSettlementValueGroup);
		BeanItemContainer<Item> feSettlementValueContainer = new BeanItemContainer<Item>(Item.class);
		feSettlementValueContainer.addAll(feSettlementValueList);
		feSettlementValue.setContainerDataSource(feSettlementValueContainer);
		feSettlementValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		feSettlementValue.setItemCaptionPropertyId("name");
		feSettlementValue.setNullSelectionAllowed(false);
		feSettlementValue.addValueChangeListener(e -> {
			try {
				feSettlementValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				feSettlementValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		Label chemicalSettlementLabel = new Label(StringConstants.Chemical_Settlement);
		chemicalSettlementValue = new ComboBox();
		chemicalSettlementValue.setRequired(true);
		chemicalSettlementValue.setRequiredError("Chemical Settlement can not be null.");
		ItemGroup chemicalSettlementValueGroup = new ItemGroup();
		chemicalSettlementValueGroup.setId(ItemConstants.GROUP_CHEMICAL_SETTLEMENT);
		List<Item> chemicalSettlementValueList = itemService.findByItemGroup(chemicalSettlementValueGroup);
		BeanItemContainer<Item> chemicalSettlementValueContainer = new BeanItemContainer<Item>(Item.class);
		chemicalSettlementValueContainer.addAll(chemicalSettlementValueList);
		chemicalSettlementValue.setContainerDataSource(chemicalSettlementValueContainer);
		chemicalSettlementValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		chemicalSettlementValue.setItemCaptionPropertyId("name");
		chemicalSettlementValue.setNullSelectionAllowed(false);
		chemicalSettlementValue.addValueChangeListener(e -> {
			try {
				chemicalSettlementValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				chemicalSettlementValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		// Floor Price Applicable
		Label isFloorPriceLabel = new Label(StringConstants.Floor_Price_Applicable);
		isFloorPriceLabel.addStyleName("erp-form-label");
		isFloorPriceValue = new CheckBox();
		isFloorPriceValue.addStyleName("erp-checkbox");

		// Floor Price Details
		Label floorPriceDetailsLabel = new Label(StringConstants.Floor_Price_Details);
		floorPriceDetailsValue = new TextArea();
		floorPriceDetailsValue.setWidth("100%");
		floorPriceDetailsValue.setHeight("60px");

		// 2017-02-12 BE-63
		Label ProvisionalQPRemarks = new Label(StringConstants.Provisional_QP_Remarks);
		ProvisionalQPRemarksValue = new TextField();
		ProvisionalQPRemarksValue.addValidator(
				new StringLengthValidator("The Provisional QP Remarks must be 0-250 characters.", 0, 250, true));
		ProvisionalQPRemarksValue.setWidth("250px");

		ProvisionalQPRemarksValue.addValueChangeListener(e -> {
			try {
				ProvisionalQPRemarksValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				ProvisionalQPRemarksValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		// 2017-02-12 BE-63
		Label FinalQPRemarks = new Label(StringConstants.Final_QP_Remarks);
		FinalQPRemarksValue = new TextField();
		FinalQPRemarksValue.addValidator(
				new StringLengthValidator("The Final QP Remarks must be 0-250 characters.", 0, 250, true));
		FinalQPRemarksValue.setWidth("250px");

		FinalQPRemarksValue.addValueChangeListener(e -> {
			try {
				FinalQPRemarksValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				FinalQPRemarksValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		// Notes
		Label memoLabel = new Label(StringConstants.Notes);
		memoValue = new TextArea();
		memoValue.setWidth("100%");
		memoValue.setHeight("60px");

		Label turntimeLabel = new Label(StringConstants.Turntime);
		turntimeLabel.addStyleName("erp-form-label");
		turntimeValue = new TextField();
		turntimeValue.setRequired(true);
		turntimeValue.setRequiredError("Turntime can not be null.");
		turntimeValue.addStyleName("erp-form-control");
		turntimeValue
		.addValidator(new StringLengthValidator("The turntime must be 1-250 characters.", 1, 250, false));
		turntimeValue.addValueChangeListener(e -> {
			try {
				turntimeValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				turntimeValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		// Demurrage Rate
		Label demurrageRateLabel = new Label(StringConstants.Demurrage_Rate);
		demurrageRateLabel.addStyleName("erp-form-label");
		demurrageRateValue = new TextField();
		demurrageRateValue.setRequired(true);
		demurrageRateValue.setRequiredError("Demurrage Rate can not be null.");
		demurrageRateValue.addStyleName("erp-form-control");
		demurrageRateValue
				.addValidator(new StringLengthValidator("The Demurrage Rate must be 1-250 characters.", 1, 250, false));
		demurrageRateValue.addValueChangeListener(e -> {
			try {
				demurrageRateValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				demurrageRateValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		// Latest shipment Date
		Label latestShipmentDateLabel = new Label(StringConstants.Latest_shipment_Date);
		latestShipmentDateValue = new DateField();
		latestShipmentDateValue.setDateFormat("yyyy-MM-dd");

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
		latestArrivalPeriodDateValue = new DateField();
		latestArrivalPeriodDateValue.setDateFormat("yyyy-MM-dd");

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

		/*
		 * // latestLcDate Label latestLcDateLabel = new
		 * Label(StringConstants.LATEST_LC_DATE);
		 * latestLcDateLabel.addStyleName("erp-form-label"); latestLcDateValue =
		 * new DateField(); latestLcDateValue.addStyleName("erp-form-control");
		 */

		// latestLcDateDesc
		Label latestLcDateDescLabel = new Label(StringConstants.LATEST_LC_DATE_DESC);
		latestLcDateDescLabel.addStyleName("erp-form-label");
		latestLcDateDescValue = new TextArea();
		latestLcDateDescValue.addStyleName("erp-form-control");
		latestLcDateDescValue.setWidth("100%");
		latestLcDateDescValue.setHeight("60px");

		/*
		 * // latestCiqDate Label latestCiqDateLabel = new
		 * Label(StringConstants.LATEST_CIQ_DATE);
		 * latestCiqDateLabel.addStyleName("erp-form-label"); latestCiqDateValue
		 * = new DateField();
		 * latestCiqDateValue.addStyleName("erp-form-control");
		 */

		// latestCiqDateDesc
		Label latestCiqDateDescLabel = new Label(StringConstants.LATEST_CIQ_DATE_DESC);
		latestCiqDateDescLabel.addStyleName("erp-form-label");
		latestCiqDateDescValue = new TextArea();
		latestCiqDateDescValue.addStyleName("erp-form-control");
		latestCiqDateDescValue.setWidth("100%");
		latestCiqDateDescValue.setHeight("60px");

		gridLayout.addComponent(Commodity, 0, 0);
		gridLayout.addComponent(CommodityValue, 1, 0);
		gridLayout.addComponent(Brand, 2, 0);
		gridLayout.addComponent(BrandValue, 3, 0);
		gridLayout.addComponent(CounterParty, 0, 1);
		gridLayout.addComponent(resouceLayout, 1, 1);
		// gridLayout.addComponent(AllcateAmount, 2, 1);
		// gridLayout.addComponent(AllcateAmountValue, 3, 1);
		gridLayout.addComponent(commodityNameCn, 0, 2);
		gridLayout.addComponent(commodityNameCnValue, 1, 2, 3, 2);
		gridLayout.addComponent(Quantity, 0, 3);
		gridLayout.addComponent(QuantityValue, 1, 3);
		gridLayout.addComponent(ToleranceLayout, 2, 3, 3, 3);
		gridLayout.addComponent(unitForm, 0, 4);
		gridLayout.addComponent(unitValue, 1, 4);
		gridLayout.addComponent(Currency, 2, 4);
		gridLayout.addComponent(currencyValue, 3, 4);
		gridLayout.addComponent(PriceShortForm, 0, 5);
		gridLayout.addComponent(PriceShortFormValue, 1, 5, 3, 5);

		gridLayout.addComponent(priceFormulaLabel, 0, 7);
		gridLayout.addComponent(priceFormulaValue, 1, 7, 3, 7);

		gridLayout.addComponent(laycanStartDateLabel, 0, 8);
		gridLayout.addComponent(laycanStartDateValue, 1, 8);
		gridLayout.addComponent(laycanEndDateLabel, 2, 8);
		gridLayout.addComponent(laycanEndDateValue, 3, 8);
		gridLayout.addComponent(loadPortLabel, 0, 9);
		gridLayout.addComponent(loadPortValue, 1, 9);
		gridLayout.addComponent(latestShipmentDateLabel, 2, 9);
		gridLayout.addComponent(latestShipmentDateValue, 3, 9);
		// gridLayout.addComponent(loadStartDateValueLabel, 0, 8);
		// gridLayout.addComponent(loadStartDateValue, 1, 8);
		// gridLayout.addComponent(loadEndDateValueLabel, 2, 8);
		// gridLayout.addComponent(loadEndDateValue, 3, 8);
		gridLayout.addComponent(dischargingPortLabel, 0, 10);
		gridLayout.addComponent(dischargingPortValue, 1, 10);
		// gridLayout.addComponent(dischargeEndDateValueLabel, 2, 9);
		// gridLayout.addComponent(dischargeEndDateValue, 3, 9);
		gridLayout.addComponent(latestArrivalPeriodDateLabel, 2, 10);
		gridLayout.addComponent(latestArrivalPeriodDateValue, 3, 10);

		gridLayout.addComponent(incotermsLabel, 0, 6);
		gridLayout.addComponent(incotermsValue, 1, 6);
		gridLayout.addComponent(basisPortLabel, 2, 6);
		gridLayout.addComponent(basisPortValue, 3, 6);

		gridLayout.addComponent(settlementLabel, 0, 13);
		gridLayout.addComponent(settlementValue, 1, 13);
		gridLayout.addComponent(priceUintLabel, 2, 11);
		gridLayout.addComponent(priceUintValue, 3, 11);
		gridLayout.addComponent(feSettlementLabel, 0, 11);
		gridLayout.addComponent(feSettlementValue, 1, 11);

		gridLayout.addComponent(chemicalSettlementLabel, 0, 12);
		gridLayout.addComponent(chemicalSettlementValue, 1, 12);
		// gridLayout.addComponent(isFloorPriceLabel, 0, 13);
		// gridLayout.addComponent(isFloorPriceValue, 1, 13);
		// gridLayout.addComponent(floorPriceDetailsLabel, 0, 14);
		// gridLayout.addComponent(floorPriceDetailsValue, 1, 14, 3, 14);
		// gridLayout.addComponent(ProvisionalQPRemarks, 0, 15);
		// gridLayout.addComponent(ProvisionalQPRemarksValue, 1, 15);
		// gridLayout.addComponent(FinalQPRemarks, 2, 15);
		// gridLayout.addComponent(FinalQPRemarksValue, 3, 15);
		gridLayout.addComponent(memoLabel, 0, 16);
		gridLayout.addComponent(memoValue, 1, 16, 3, 16);
		gridLayout.addComponent(turntimeLabel, 2, 12);
		gridLayout.addComponent(turntimeValue, 3, 12);
		gridLayout.addComponent(demurrageRateLabel, 2, 13);
		gridLayout.addComponent(demurrageRateValue, 3, 13);
		/*
		 * gridLayout.addComponent(latestLcDateLabel, 0, 17);
		 * gridLayout.addComponent(latestLcDateValue, 1, 17);
		 */
		// gridLayout.addComponent(latestLcDateDescLabel, 0, 18);
		// gridLayout.addComponent(latestLcDateDescValue, 1, 18, 3, 18);
		/*
		 * gridLayout.addComponent(latestCiqDateLabel, 0, 19);
		 * gridLayout.addComponent(latestCiqDateValue, 1, 19);
		 */
		// gridLayout.addComponent(latestCiqDateDescLabel, 0, 19);
		// gridLayout.addComponent(latestCiqDateDescValue, 1, 19, 3, 19);
		// 首款价
		provisionalPriceTable = new Table();
		provisionalPriceTable.addStyleName("erp-table erp-table-striped");
		provisionalPriceTable.setCaption("Provisional Price");
		provisionalPriceTable.setWidth("90%");
		provisionalPriceContainer = new BeanItemContainer<ContractResourcePrice>(ContractResourcePrice.class);
		provisionalPriceTable.setContainerDataSource(provisionalPriceContainer);
		provisionalPriceTable.setColumnHeader("componentName", StringConstants.COMPONENT_NAME);
		provisionalPriceTable.setColumnHeader("componentDetail", StringConstants.Detail);
		provisionalPriceTable.setColumnHeader("uom", StringConstants.UOM);
		provisionalPriceTable.setColumnHeader("precision", StringConstants.PRECISION);
		provisionalPriceTable.setColumnHeader("action", StringConstants.ACTION);

		provisionalPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractResourcePrice elementData = (ContractResourcePrice) itemId;
				if (elementData.getUomType() != null)
					return new Label(elementData.getUomType().getName());
				else
					return new Label();
			}
		});

		provisionalPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractResourcePrice elementData = (ContractResourcePrice) itemId;

				HorizontalLayout operationLayout = new HorizontalLayout();
				Button editButton = new Button(StringConstants.EDIT);
				editButton.addClickListener(e -> {
					editPriceComponentWindow = new EditPriceComponentWindow(context);
					// 组装qp数据
					if ((AddCommodityWindow.this.resourceItem.getContract().getStatusId()
							.getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
							|| AddCommodityWindow.this.resourceItem.getContract().getStatusId()
									.getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject)
							&& elementData.getId() != null) {
						// 第一次点击时 缓存中没有数据
						// 不存在 第一次显示时 应取原始数据表中的数据

						if (elementData.getResourcePriceQps().size() == 0) {
							if (contractresourceAmendService
									.findOne(AddCommodityWindow.this.resourceItem.getId()) == null) {
								List<ResourcePriceQp> qps = resourcePriceQPService.findByPriceId(elementData);
								elementData.setResourcePriceQps(qps);
							} else {
								List<ResourcePriceQpAmend> list = resourcePriceQpAmendService
										.findByPriceId(elementData.getId());
								List<ResourcePriceQp> qpList = new ArrayList<ResourcePriceQp>();
								for (ResourcePriceQpAmend qpAmend : list) {
									ResourcePriceQp priceQp = new ResourcePriceQp();
									BeanUtils.copyProperties(qpAmend, priceQp);
									qpList.add(priceQp);
								}
								elementData.setResourcePriceQps(qpList);
							}
						}
					}
					editPriceComponentWindow.initValue(elementData, AddCommodityWindow.this.resourceItem);
					editPriceComponentWindow.setWidth("1500");
					UI.getCurrent().addWindow(editPriceComponentWindow);
				});

				editButton.setStyleName("link");
				operationLayout.addComponents(editButton);
				// 首款价table的delete按钮
				Button deleteButton = new Button(StringConstants.DELETE);
				deleteButton.addClickListener(e -> {
					UI.getCurrent().addWindow(buildDeleteProvisionalPriceMessageBox(elementData));

				});

				deleteButton.setStyleName("link");
				operationLayout.addComponents(deleteButton);
				return operationLayout;
			}
		});
		provisionalPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision", "action");

		HorizontalLayout proBtnLayout = new HorizontalLayout();
		proBtnLayout.setSpacing(true);

		Button addProvisional = new Button(StringConstants.Add_New_Component);
		addProvisional.addStyleName("erp-btn erp-primary erp-mb-15");
		proBtnLayout.addComponent(addProvisional);
		addProvisional.addClickListener(e -> {
			editPriceComponentWindow = new EditPriceComponentWindow(context);
			Item priceType = itemService.findById(ItemConstants.ITEM_PROVISIONAL_PRICE);

			// ä¸å†ç›´æŽ¥å­˜åº“
			// if(resourceItem.getId() == null){
			// resourceItem = contractresourceService.save(resourceItem);
			// }

			editPriceComponentWindow.initNewValue(priceType, resourceItem);
			editPriceComponentWindow.setWidth("1500");
			UI.getCurrent().addWindow(editPriceComponentWindow);
		});

		Button selectProvisional = new Button(StringConstants.Select_Price_Temple);
		selectProvisional.addStyleName("erp-btn erp-dark erp-mb-15");
		proBtnLayout.addComponent(selectProvisional);
		selectProvisional.addClickListener(e -> {
			AfterSelectPriceTemplate prvAfter = new AfterSelectPriceTemplate() {
				@Override
				public void afterSelected(List<ContractResourcePrice> contractResourcePrices) {
					resourceItem.addContractResourcePrice(contractResourcePrices);
					Item priceType = new Item();
					priceType.setId(ItemConstants.ITEM_PROVISIONAL_PRICE);
					provisionalPriceContainer.addAll(getContractResourcePriceBy(resourceItem, priceType));
					provisionalPriceTable.setPageLength(provisionalPriceContainer.size());
				}
			};
			Item priceType = itemService.findById(49);
			SelectPriceTempleWindow window = context.getBean(SelectPriceTempleWindow.class, priceType, resourceItem,
					prvAfter);
			UI.getCurrent().addWindow(window);
		});

		mainLayout.addComponents(gridLayout, provisionalPriceTable);
		mainLayout.addComponent(proBtnLayout);
		// 尾款价
		finalPriceTable = new Table();
		finalPriceTable.addStyleName("erp-table erp-table-striped");
		finalPriceTable.setCaption(StringConstants.Final_Price);
		finalPriceTable.setWidth("90%");
		finalPriceContainer = new BeanItemContainer<ContractResourcePrice>(ContractResourcePrice.class);
		finalPriceTable.setContainerDataSource(finalPriceContainer);
		finalPriceTable.setColumnHeader("componentName", StringConstants.COMPONENT_NAME);
		finalPriceTable.setColumnHeader("componentDetail", StringConstants.Detail);
		finalPriceTable.setColumnHeader("uom", StringConstants.UOM);
		finalPriceTable.setColumnHeader("precision", StringConstants.PRECISION);
		finalPriceTable.setColumnHeader("action", StringConstants.ACTION);

		finalPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractResourcePrice elementData = (ContractResourcePrice) itemId;
				if (elementData.getUomType() != null)
					return new Label(elementData.getUomType().getName());
				else
					return new Label();
			}
		});

		finalPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractResourcePrice elementData = (ContractResourcePrice) itemId;

				HorizontalLayout operationLayout = new HorizontalLayout();
				Button editButton = new Button("Edit");
				editButton.addClickListener(e -> {
					// if(resourceItem.getId() == null){
					// resourceItem =
					// contractresourceService.save(resourceItem);
					// }
					// 组装qp数据

					if ((AddCommodityWindow.this.resourceItem.getContract().getStatusId()
							.getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
							|| AddCommodityWindow.this.resourceItem.getContract().getStatusId()
									.getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject)
							&& elementData.getId() != null) {
						// 第一次点击时 缓存中没有数据
						if (elementData.getResourcePriceQps().size() == 0) {

							// 判断resource是否存在

							// 不存在 第一次显示时 应取原始数据表中的数据
							if (contractresourceAmendService
									.findOne(AddCommodityWindow.this.resourceItem.getId()) == null) {
								List<ResourcePriceQp> qps = resourcePriceQPService.findByPriceId(elementData);
								elementData.setResourcePriceQps(qps);
							} else {

								List<ResourcePriceQpAmend> list = resourcePriceQpAmendService
										.findByPriceId(elementData.getId());
								List<ResourcePriceQp> qpList = new ArrayList<ResourcePriceQp>();
								for (ResourcePriceQpAmend qpAmend : list) {
									ResourcePriceQp priceQp = new ResourcePriceQp();
									BeanUtils.copyProperties(qpAmend, priceQp);
									qpList.add(priceQp);
								}
								elementData.setResourcePriceQps(qpList);
							}
						}
					}
					editPriceComponentWindow = new EditPriceComponentWindow(context);
					editPriceComponentWindow.initValue(elementData, resourceItem);
					editPriceComponentWindow.setWidth("1500");
					UI.getCurrent().addWindow(editPriceComponentWindow);
				});

				editButton.setStyleName("link");
				operationLayout.addComponents(editButton);
				// 尾款价table的delete按钮
				Button deleteButton = new Button(StringConstants.DELETE);
				deleteButton.addClickListener(e -> {
					UI.getCurrent().addWindow(buildDeleteFinalPriceMessageBox(elementData));
				});

				deleteButton.setStyleName("link");
				operationLayout.addComponents(deleteButton);
				return operationLayout;
			}
		});
		finalPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision", "action");

		HorizontalLayout finalBtnLayout = new HorizontalLayout();
		finalBtnLayout.setSpacing(true);

		Button addFinal = new Button(StringConstants.Add_New_Component);
		addFinal.addStyleName("erp-btn erp-primary erp-mb-15");
		finalBtnLayout.addComponent(addFinal);
		addFinal.addClickListener(e -> {
			editPriceComponentWindow = new EditPriceComponentWindow(context);
			editPriceComponentWindow.setWidth("1500");
			Item priceType = itemService.findById(ItemConstants.ITEM_FINAL_PRICE);
			editPriceComponentWindow.initNewValue(priceType, resourceItem);
			UI.getCurrent().addWindow(editPriceComponentWindow);
		});

		Button selectFinal = new Button(StringConstants.Select_Price_Temple);
		selectFinal.addStyleName("erp-btn erp-dark erp-mb-15");
		finalBtnLayout.addComponent(selectFinal);

		selectFinal.addClickListener(e -> {
			AfterSelectPriceTemplate prvAfter = new AfterSelectPriceTemplate() {
				@Override
				public void afterSelected(List<ContractResourcePrice> contractResourcePrices) {
					resourceItem.addContractResourcePrice(contractResourcePrices);

					Item priceType = new Item();
					priceType.setId(ItemConstants.ITEM_FINAL_PRICE);
					finalPriceContainer.addAll(getContractResourcePriceBy(resourceItem, priceType));
					finalPriceTable.setPageLength(finalPriceContainer.size());
				}
			};
			Item priceType = itemService.findById(50);
			SelectPriceTempleWindow window = context.getBean(SelectPriceTempleWindow.class, priceType, resourceItem,
					prvAfter);
			UI.getCurrent().addWindow(window);
		});

		// 复制首款价
		Button copyProvisionalFinal = new Button(StringConstants.COPY_PROVISIONAL_PRICE);
		copyProvisionalFinal.addStyleName("erp-btn erp-primary erp-mb-15");
		finalBtnLayout.addComponent(copyProvisionalFinal);
		copyProvisionalFinal.addClickListener((e) -> {
			// 尾款类型
			Item finalPriceType = itemService.findById(ItemConstants.ITEM_FINAL_PRICE);

			// 首款类型
			Item provisionalPriceType = new Item();
			provisionalPriceType.setId(ItemConstants.ITEM_PROVISIONAL_PRICE);
			List<ContractResourcePrice> prices = getContractResourcePriceBy(resourceItem, provisionalPriceType);
			if (prices.size() == 0) {
				NotificationUtil.show("Please Add the Provisional Price Before!");
				return;
			}

			// PriceType类型一致的情况下，ComponentName不能重复。
			Set<String> componentNameSet = new HashSet<>();
			List<ContractResourcePrice> contractResourcePrices = getContractResourcePriceBy(resourceItem,
					finalPriceType);
			for (ContractResourcePrice contractResourcePrice : contractResourcePrices) {
				componentNameSet.add(contractResourcePrice.getComponentName());
			}

			for (ContractResourcePrice price : prices) {
				if (componentNameSet.contains(price.getComponentName())) {
					continue;
				}
				ContractResourcePrice finalPrice = new ContractResourcePrice();
				finalPrice.setContractResource(price.getContractResource());
				finalPrice.setComponentName(price.getComponentName());
				finalPrice.setComponentDetail(price.getComponentDetail());
				finalPrice.setUomType(price.getUomType());
				finalPrice.setPrecision(price.getPrecision());
				finalPrice.setIsFloorPrice(price.getIsFloorPrice());
				finalPrice.setPriceType(finalPriceType);
				resourceItem.addContractResourcePrice(finalPrice);
				componentNameSet.add(price.getComponentName());
			}

			finalPriceContainer.removeAllItems();
			finalPriceContainer.addAll(getContractResourcePriceBy(resourceItem, finalPriceType));
			finalPriceTable.setPageLength(finalPriceContainer.size());

		});

		mainLayout.addComponents(finalPriceTable);
		mainLayout.addComponent(finalBtnLayout);

		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-dark erp-mb-15");

		mainLayout.addComponents(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

		setCaption(StringConstants.Browse_view);
		setContent(mainLayout);
		setModal(true);

		initEvent();
	}

	private List<ContractResourcePrice> getContractResourcePriceBy(Contractresource resource, Item priceType) {
		List<ContractResourcePrice> contractResourcePrices = resource.getContractResourcePrices();
		List<ContractResourcePrice> temp = new ArrayList<>();
		for (ContractResourcePrice ccontractResourcePrice : contractResourcePrices) {
			if (ccontractResourcePrice.getPriceType().getId().equals(priceType.getId())) {
				temp.add(ccontractResourcePrice);
			}
		}

		return temp;
	}

	public MessageBox buildDeleteFinalPriceMessageBox(ContractResourcePrice elementData) {
		// 尾款价消息删除提示框
		MessageBox box = new MessageBox();
		box.setBtnDeleteIcon();
		box.setInfo("Are you sure you want to delete？");
		box.setYesBtnEvent(e -> {
			box.close();
			deleteFinalPrice(elementData);
		});
		box.setNoBtnEvent(e -> {
			box.close();
		});
		return box;
	}

	public void deleteFinalPrice(ContractResourcePrice elementData) {
		resourceItem.remove(elementData);
		Item priceType = new Item();
		priceType.setId(ItemConstants.ITEM_FINAL_PRICE);

		if (elementData.getId() != null) {
			resourcePriceQPService.deleteByContractResourcePrice(elementData);
			contractresourcePriceService.delete(elementData);
		}

		finalPriceContainer.removeAllItems();
		finalPriceContainer.addAll(getContractResourcePriceBy(resourceItem, priceType));
		finalPriceTable.setPageLength(finalPriceContainer.size());

		// finalPriceContainer.removeItem(elementData);
		// finalPriceTable.setPageLength(finalPriceContainer.size());
		// resourceItem.clearContractResourcePrice();
		// resourceItem.addContractResourcePrice(provisionalPriceContainer.getItemIds());
		// resourceItem.addContractResourcePrice(finalPriceContainer.getItemIds());
	}

	public MessageBox buildDeleteProvisionalPriceMessageBox(ContractResourcePrice elementData) {
		// 首款价消息删除提示框
		MessageBox box = new MessageBox();
		box.setBtnDeleteIcon();
		box.setInfo("Are you sure you want to delete？");
		box.setYesBtnEvent(e -> {
			box.close();
			deleteProvisionalPrice(elementData);
		});
		box.setNoBtnEvent(e -> {
			box.close();
		});
		return box;
	}

	public void deleteProvisionalPrice(ContractResourcePrice elementData) {
		resourceItem.remove(elementData);
		Item priceType = new Item();
		priceType.setId(ItemConstants.ITEM_PROVISIONAL_PRICE);

		// 只有已经持久化的数据才可以这么干，需要先判断
		if (elementData.getId() != null) {
			resourcePriceQPService.deleteByContractResourcePrice(elementData);
			contractresourcePriceService.delete(elementData);
		}

		provisionalPriceContainer.removeAllItems();
		provisionalPriceContainer.addAll(getContractResourcePriceBy(resourceItem, priceType));
		provisionalPriceTable.setPageLength(provisionalPriceContainer.size());
	}

	private void initEvent() {
		laycanStartDateValue.addValueChangeListener(e -> {
			if (laycanStartDateValue.getValue() != null) {
				Calendar calendar = Calendar.getInstance();
				calendar.setTime(laycanStartDateValue.getValue());
				calendar.add(Calendar.DATE, 9);
				laycanEndDateValue.setValue(calendar.getTime());
			}
		});

		submit.addClickListener(e -> {
			submit.setEnabled(false);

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
				NotificationUtil.show("Incoterms can not be null.");
				return;
			}
			Item incoterms = (Item) incotermsValue.getValue();
			if (incoterms.getId() == ItemConstants.ITEM_INCOTERMS_CFR) {
				if (basisPortValue.getValue() == null) {
					NotificationUtil.show("Basis Port can not be null.");
					return;
				}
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

			save();
		});

		// 2222
		CommodityValue.addValueChangeListener(e -> {
			List<Commodity> CommodityValueList = commodityService.findByGroupId((Item) CommodityValue.getValue());
			BeanItemContainer<Commodity> CommodityValueContainer = new BeanItemContainer<Commodity>(Commodity.class);
			CommodityValueContainer.addAll(CommodityValueList);
			BrandValue.setContainerDataSource(CommodityValueContainer);
			BrandValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
			BrandValue.setItemCaptionPropertyId("name");

			try {
				CommodityValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				CommodityValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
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

	private String checkPrice() {
		List<ContractResourcePrice> provisionalList = provisionalPriceContainer.getItemIds();
		List<ContractResourcePrice> finalList = finalPriceContainer.getItemIds();

		List<ContractResourcePrice> priceList = provisionalPriceContainer.getItemIds();
		if (!ObjectUtils.isEmpty(priceList)) {
			for (ContractResourcePrice price : priceList) {
				List<ResourcePriceQp> priceQpList = price.getResourcePriceQps();
				// resourcePriceQPService.findByContractResourcePrice(price);
				// 判断是否含有PriceIndex
				boolean hasNo = hasNoPriceIndex(price.getComponentDetail());
				if (ObjectUtils.isEmpty(priceQpList) && !hasNo)
					return "Provisional Price : The " + price.getComponentName()
							+ " of QP's Precision is greater than 0, and Type can not be null.";

				for (ResourcePriceQp qp : priceQpList) {
					if (qp.getPrecisionValue().intValue() <= 0)
						return "Provisional Price : The " + price.getComponentName() + " of " + qp.getPriceIndexName()
								+ "'s is Precision greater than 0.";

					if (qp.getPeriodTypeId() == null)
						return "Provisional Price : The " + price.getComponentName() + " of " + qp.getPriceIndexName()
								+ "'s Type can not be null.";
				}
			}
		}

		if (ObjectUtils.isEmpty(finalList)) {
			return "Please fill in the Final Price.";
		}

		for (ContractResourcePrice price : provisionalList) {
			List<ResourcePriceQp> priceQpList = price.getResourcePriceQps();

			if (StringUtils.isTrimEmpty(price.getComponentDetail()))
				return "Provisional Price : The Component Detail can not be null.";

			// 判断是否含有PriceIndex
			boolean hasNo = hasNoPriceIndex(price.getComponentDetail());
			if (ObjectUtils.isEmpty(priceQpList) && !hasNo)
				return "Provisional Price : The " + price.getComponentName()
						+ " of QP's Precision is greater than 0, and QP can not be null.";

			for (ResourcePriceQp qp : priceQpList) {
				if (qp.getPrecisionValue().intValue() <= 0)
					return "Provisional Price : The " + price.getComponentName() + " of " + qp.getPriceIndexName()
							+ "'s is Precision greater than 0.";

				if (qp.getPeriodTypeId() == null)
					return "Provisional Price : The " + price.getComponentName() + " of " + qp.getPriceIndexName()
							+ "'s Type can not be null.";
			}
		}

		for (ContractResourcePrice price : finalList) {
			List<ResourcePriceQp> priceQpList = price.getResourcePriceQps();

			if (StringUtils.isTrimEmpty(price.getComponentDetail()))
				return "Final Price : The Component Detail can not be null.";

			// 判断是否含有PriceIndex
			boolean hasNo = hasNoPriceIndex(price.getComponentDetail());
			if (ObjectUtils.isEmpty(priceQpList) && !hasNo)
				return "Final Price : The " + price.getComponentName()
						+ " of QP's Precision is greater than 0, and Type can not be null.";

			for (ResourcePriceQp qp : priceQpList) {
				if (qp.getPrecisionValue().intValue() <= 0)
					return "Final Price : The " + price.getComponentName() + " of " + qp.getPriceIndexName()
							+ "'s Precision is greater than 0.";

				if (qp.getPeriodTypeId() == null)
					return "Final Price : The " + price.getComponentName() + " of " + qp.getPriceIndexName()
							+ "'s Type can not be null.";
			}
		}

		priceList = finalPriceContainer.getItemIds();
		if (!ObjectUtils.isEmpty(priceList)) {
			for (ContractResourcePrice price : priceList) {
				List<ResourcePriceQp> priceQpList = price.getResourcePriceQps();
				// resourcePriceQPService.findByContractResourcePrice(price);
				// 判断是否含有PriceIndex
				boolean hasNo = hasNoPriceIndex(price.getComponentDetail());
				if (ObjectUtils.isEmpty(priceQpList) && !hasNo)
					return "Final Price : The " + price.getComponentName()
							+ " of QP's Precision is greater than 0, and Type can not be null.";

				for (ResourcePriceQp qp : priceQpList) {
					if (qp.getPrecisionValue().intValue() <= 0)
						return "Final Price : The " + price.getComponentName() + " of " + qp.getPriceIndexName()
								+ "'s Precision is greater than 0.";

					if (qp.getPeriodTypeId() == null)
						return "Final Price : The " + price.getComponentName() + " of " + qp.getPriceIndexName()
								+ "'s Type can not be null.";
				}
			}
		}

		return "";
	}

	private boolean hasNoPriceIndex(String componentDetail) {
		StringTokenizer st = new StringTokenizer(componentDetail, "(,)+-*/");
		while (st.hasMoreElements()) {
			String element = st.nextToken().trim();
			if (!element.equals("Round") && !element.equals("Max")) {
				Pattern pattern = Pattern.compile("^(-?\\d+)(\\.\\d+)?");
				if (!pattern.matcher(element).matches()) {
					PriceIndex component = priceComponentService.findByComponentCode(element);
					if (component != null) {
						if (component.getComponentType().getId() == 14) {
							return false;
						}
					}
				}
			}
		}

		return true;
	}

	private void save() {
		if (CommodityValue.getValue() == null || CommodityValue.getValue().equals("")) {
			NotificationUtil.error("Commodity cannot be null");
			return;
		}
		if (BrandValue.getValue() == null || BrandValue.getValue().equals("")) {
			NotificationUtil.error("Brand cannot be null");
			return;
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
		if (loadPortValue.getValue() == null || loadPortValue.getValue().equals("")) {
			NotificationUtil.error("Load Port cannot be null");
			return;
		}
		if (dischargingPortValue.getValue() == null || dischargingPortValue.getValue().equals("")) {
			NotificationUtil.error("Discharging Port cannot be null");
			return;
		}
		if (settlementValue.getValue() == null) {
			NotificationUtil.error("Settlement cannot be null");
			return;
		}

		if (priceUintValue.getValue() == null) {
			NotificationUtil.error("Uint Settlement cannot be null");
			return;
		}

		if (demurrageRateValue.getValue().equals("")) {
			NotificationUtil.error("Demurrage Ratecannot be null");
			return;
		}
		
		
		resourceItem.setCommodity((Commodity) BrandValue.getValue());
		
		String quantityVal = new BigDecimal(QuantityValue.getValue()).toPlainString();
		resourceItem.setQuantity(new Double(QuantityValue.getValue() == null ? "0" : quantityVal));
		resourceItem.setBalQty(new Double(QuantityValue.getValue() == null ? "0" : quantityVal));
		resourceItem.setTolerancePlus(new Double(TolerPlusValue.getValue() == null ? "0" : TolerPlusValue.getValue()));
		resourceItem
				.setToleranceMinus(new Double(TolerMinusValue.getValue() == null ? "0" : TolerMinusValue.getValue()));
		resourceItem.setResourceRef(resourceId);
		resourceItem.setCurrency((Item) currencyValue.getValue());
		resourceItem.setUint((Item) unitValue.getValue());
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

		if (basisPortValue.getValue() == null)
			resourceItem.setBasisPort(null);
		else
			resourceItem.setBasisPort((Port) basisPortValue.getValue());

		if (loadPortValue.getValue() == null)
			resourceItem.setLoadPort(null);
		else
			resourceItem.setLoadPort((Port) loadPortValue.getValue());

		if (priceUintValue.getValue() == null)
			resourceItem.setPriceUint(null);
		else
			resourceItem.setPriceUint((Item) priceUintValue.getValue());

		if (dischargingPortValue.getValue() == null)
			resourceItem.setDischargingPort(null);
		else
			resourceItem.setDischargingPort((Port) dischargingPortValue.getValue());

		resourceItem.setLaycanStartDate(laycanStartDateValue.getValue());
		resourceItem.setLaycanEndDate(laycanEndDateValue.getValue());
		resourceItem.setLatestShipmentDate(latestShipmentDateValue.getValue());
		resourceItem.setLatestArrivalPeriodDate(latestArrivalPeriodDateValue.getValue());

		if (memoValue.getValue() == null || memoValue.getValue().equals(""))
			resourceItem.setMemo(null);
		else
			resourceItem.setMemo(memoValue.getValue());

		if (settlementValue.getValue() == null)
			resourceItem.setSettlement(null);
		else
			resourceItem.setSettlement((Item) settlementValue.getValue());

		if (feSettlementValue.getValue() == null)
			resourceItem.setFeSettlement(null);
		else
			resourceItem.setFeSettlement((Item) feSettlementValue.getValue());

		if (chemicalSettlementValue.getValue() == null)
			resourceItem.setChemicalSettlement(null);
		else
			resourceItem.setChemicalSettlement((Item) chemicalSettlementValue.getValue());

		resourceItem.setIsFloorPrice(isFloorPriceValue.getValue());

		if (floorPriceDetailsValue.getValue().equals(""))
			resourceItem.setFloorPriceDetails(null);
		else
			resourceItem.setFloorPriceDetails(floorPriceDetailsValue.getValue());

		if (ProvisionalQPRemarksValue.getValue().equals(""))
			resourceItem.setProvisionalQPRemarks(null);
		else
			resourceItem.setProvisionalQPRemarks(ProvisionalQPRemarksValue.getValue());

		if (FinalQPRemarksValue.getValue().equals(""))
			resourceItem.setFinalQPRemarks(null);
		else
			resourceItem.setFinalQPRemarks(FinalQPRemarksValue.getValue());

		resourceItem.setTurntime(turntimeValue.getValue());

		// resourceItem.setLatestLcDate(latestLcDateValue.getValue());
		resourceItem.setLatestLcDateDesc(latestLcDateDescValue.getValue());
		// resourceItem.setLatestCiqDate(latestCiqDateValue.getValue());
		resourceItem.setLatestCiqDateDesc(latestCiqDateDescValue.getValue());

		if (!StringUtils.isTrimEmpty(demurrageRateValue.getValue()))
			resourceItem.setDemurrageRate(demurrageRateValue.getValue());

		if (resourceItem.getId() == null) {

			resourceItem = contractresourceService.save(resourceItem);

			List<CommodityTypicalValue> typicalValueList = commodityTypicalValueService
					.findByCommodity(resourceItem.getCommodity());

			boolean water = false;
			Double waterValue = 0.0;

			for (CommodityTypicalValue typicalValue : typicalValueList) {
				ResourceComponent resourcecomponent = new ResourceComponent();
				resourcecomponent.setContractresource(resourceItem);
				Item contractEvent = new Item();
				contractEvent.setId(ItemConstants.ITEM_CONTRACT);
				ContractShipmentEvent contractShipEvent = contractShipmentEventService
						.findByContractAndEventId(resourceItem.getContract(), contractEvent);
				resourcecomponent.setEvent(contractShipEvent);
				resourcecomponent.setPriceComponent(typicalValue.getPriceComponent());
				resourcecomponent.setValue(new Double(typicalValue.getStandardValue()));
				resourcecomponent.setMaxValue(new Double(typicalValue.getMaxValue()));
				resourcecomponent.setMinValue(new Double(typicalValue.getMinValue()));
				resourcecomponent.setComponentName("Contract Value");
				resourceComponentService.save(resourcecomponent);
				if (typicalValue.getPriceComponent().getId() == ItemConstants.PRICE_INDEX_Moisture) {
					water = true;
					waterValue = new Double(typicalValue.getStandardValue());
				}
			}

			if (((Item) unitValue.getValue()).getName().equals("DMT")) {
				ResourceComponent resourcecomponentDMT = new ResourceComponent();
				resourcecomponentDMT.setContractresource(resourceItem);
				Item contractEvent = new Item();
				contractEvent.setId(ItemConstants.ITEM_CONTRACT);
				ContractShipmentEvent contractShipEvent = contractShipmentEventService
						.findByContractAndEventId(resourceItem.getContract(), contractEvent);
				PriceIndex WMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_WMT);
				PriceIndex DMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_DMT);
				resourcecomponentDMT.setEvent(contractShipEvent);
				resourcecomponentDMT.setPriceComponent(DMT);
				Double DMTValue = resourceItem.getQuantity();
				resourcecomponentDMT.setValue(DMTValue);
				resourcecomponentDMT.setMaxValue(DMTValue * (100 + resourceItem.getTolerancePlus()) / 100);
				resourcecomponentDMT.setMinValue(DMTValue * (100 - resourceItem.getToleranceMinus()) / 100);
				resourcecomponentDMT.setComponentName("Contract Value");
				resourceComponentService.save(resourcecomponentDMT);

				Double WMTValue = DMTValue * 100 / (100 - waterValue);
				ResourceComponent resourcecomponentWMT = new ResourceComponent();
				resourcecomponentWMT.setContractresource(resourceItem);
				resourcecomponentWMT.setEvent(contractShipEvent);
				resourcecomponentWMT.setPriceComponent(WMT);
				resourcecomponentWMT.setValue(WMTValue);
				resourcecomponentWMT.setComponentName("Contract Value");
				resourcecomponentWMT.setMaxValue(WMTValue * (100 + resourceItem.getTolerancePlus()) / 100);
				resourcecomponentWMT.setMinValue(WMTValue * (100 - resourceItem.getToleranceMinus()) / 100);
				resourceComponentService.save(resourcecomponentWMT);

			} else if (((Item) unitValue.getValue()).getName().equals("WMT")) {
				ResourceComponent resourcecomponentDMT = new ResourceComponent();
				resourcecomponentDMT.setContractresource(resourceItem);
				Item contractEvent = new Item();
				contractEvent.setId(ItemConstants.ITEM_CONTRACT);
				ContractShipmentEvent contractShipEvent = contractShipmentEventService
						.findByContractAndEventId(resourceItem.getContract(), contractEvent);
				PriceIndex WMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_WMT);
				PriceIndex DMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_DMT);
				resourcecomponentDMT.setEvent(contractShipEvent);
				resourcecomponentDMT.setPriceComponent(DMT);
				Double WMTValue = resourceItem.getQuantity();
				Double DMTValue = WMTValue * (100 - waterValue) / 100;
				resourcecomponentDMT.setValue(DMTValue);
				resourcecomponentDMT.setComponentName("Contract Value");
				resourcecomponentDMT.setMaxValue(DMTValue * (100 + resourceItem.getTolerancePlus()) / 100);
				resourcecomponentDMT.setMinValue(DMTValue * (100 - resourceItem.getToleranceMinus()) / 100);
				resourceComponentService.save(resourcecomponentDMT);

				ResourceComponent resourcecomponentWMT = new ResourceComponent();
				resourcecomponentWMT.setContractresource(resourceItem);
				resourcecomponentWMT.setEvent(contractShipEvent);
				resourcecomponentWMT.setPriceComponent(WMT);
				resourcecomponentWMT.setValue(WMTValue);
				resourcecomponentWMT.setComponentName("Contract Value");
				resourcecomponentWMT.setMaxValue(WMTValue * (100 + resourceItem.getTolerancePlus()) / 100);
				resourcecomponentWMT.setMinValue(WMTValue * (100 - resourceItem.getToleranceMinus()) / 100);
				resourceComponentService.save(resourcecomponentWMT);
			}

		} else {

			// åˆ é™¤qpæ•°æ®
			// å…ˆåˆ é™¤æ‰€æœ‰å·²ç»å­˜åœ¨çš„è®°å½•

			// æ›´æ–°æ“ä½œ

			// Amend功能主要处理这个
			if (resourceItem.getContract().getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
					|| resourceItem.getContract().getStatusId()
							.getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject) {

				ContractresourceAmend contractresourceAmend = new ContractresourceAmend();
				BeanUtils.copyProperties(resourceItem, contractresourceAmend);
				contractresourceAmendService.save(contractresourceAmend);

				// 重建amend的价格信息
				contractResourcePriceAmendService.deleteByResourceId(contractresourceAmend.getId());

				List<ContractResourcePrice> prices = resourceItem.getContractResourcePrices();
				for (ContractResourcePrice price : prices) {
					ContractResourcePriceAmend contractResourcePriceAmend = new ContractResourcePriceAmend();
					BeanUtils.copyProperties(price, contractResourcePriceAmend);
					contractResourcePriceAmend.setContractResourceAmend(contractresourceAmend);
					contractResourcePriceAmend = contractResourcePriceAmendService.save(contractResourcePriceAmend);
					List<ResourcePriceQp> qps = price.getResourcePriceQps();
					for (ResourcePriceQp qp : qps) {
						ResourcePriceQpAmend resourcePriceQpAmend = new ResourcePriceQpAmend();
						BeanUtils.copyProperties(qp, resourcePriceQpAmend);
						// resourcePriceQpAmend.setContractResourcePriceAmend(contractResourcePriceAmend);
						resourcePriceQpAmend.setContractresourcePriceId(contractResourcePriceAmend.getId());
						resourcePriceQpAmendService.save(resourcePriceQpAmend);
					}
				}
				resourceItem = contractresourceService.findById(resourceItem.getId());
			} else {
				// 正常修改状态下 才重建原有的价格信息
				// resourcePriceQPService.deleteByContractresource(resourceItem);
				// contractresourcePriceService.deleteByContractResource(resourceItem);

				resourceItem = contractresourceService.save(resourceItem);
			}

			Item contractEvent = new Item();
			contractEvent.setId(ItemConstants.ITEM_CONTRACT);
			ContractShipmentEvent contractShipEvent = contractShipmentEventService
					.findByContractAndEventId(resourceItem.getContract(), contractEvent);

			List<CommodityTypicalValue> typicalValueList = commodityTypicalValueService
					.findByCommodity(resourceItem.getCommodity());

			for (CommodityTypicalValue typicalValue : typicalValueList) {
				ResourceComponent resourcecomponent = new ResourceComponent();
				resourcecomponent.setContractresource(resourceItem);
				resourcecomponent.setEvent(contractShipEvent);
				resourcecomponent.setPriceComponent(typicalValue.getPriceComponent());
				resourcecomponent.setValue(new Double(typicalValue.getStandardValue()));
				resourcecomponent.setComponentName("Contract Value");

				ResourceComponent resourcecomponentTypical = resourceComponentService
						.findByContractresourceAndEventAndPriceComponent(resourceItem, contractShipEvent,
								typicalValue.getPriceComponent());
				if (resourcecomponentTypical == null) {
					resourceComponentService.save(resourcecomponent);
				} else {
					break;
				}
			}

			PriceIndex WATER = priceComponentService.findById(ItemConstants.PRICE_INDEX_Moisture);

			ResourceComponent resourcecomponentWater = resourceComponentService
					.findByContractresourceAndEventAndPriceComponent(resourceItem, contractShipEvent, WATER);

			PriceIndex WMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_WMT);
			PriceIndex DMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_DMT);

			if (resourcecomponentWater != null) {

				Double waterValue = resourcecomponentWater.getValue();

				ResourceComponent resourcecomponentDMT = resourceComponentService
						.findByContractresourceAndEventAndPriceComponent(resourceItem, contractShipEvent, DMT);
				if (resourcecomponentDMT == null) {
					resourcecomponentDMT = new ResourceComponent();
					resourcecomponentDMT.setContractresource(resourceItem);
					resourcecomponentDMT.setEvent(contractShipEvent);
					resourcecomponentDMT.setPriceComponent(DMT);
				}

				ResourceComponent resourcecomponentWMT = resourceComponentService
						.findByContractresourceAndEventAndPriceComponent(resourceItem, contractShipEvent, WMT);
				if (resourcecomponentWMT == null) {
					resourcecomponentWMT = new ResourceComponent();
					resourcecomponentWMT.setContractresource(resourceItem);
					resourcecomponentWMT.setEvent(contractShipEvent);
					resourcecomponentWMT.setPriceComponent(WMT);
				}

				if (((Item) unitValue.getValue()).getName().equals("DMT")) {

					Double DMTValue = resourceItem.getQuantity();
					resourcecomponentDMT.setValue(DMTValue);
					resourcecomponentDMT.setMaxValue(DMTValue * (100 + resourceItem.getTolerancePlus()) / 100);
					resourcecomponentDMT.setMinValue(DMTValue * (100 - resourceItem.getToleranceMinus()) / 100);
					resourceComponentService.save(resourcecomponentDMT);
					Double WMTValue = DMTValue * 100 / (100 - waterValue);

					resourcecomponentWMT.setValue(WMTValue);
					resourcecomponentWMT.setMaxValue(WMTValue * (100 + resourceItem.getTolerancePlus()) / 100);
					resourcecomponentWMT.setMinValue(WMTValue * (100 - resourceItem.getToleranceMinus()) / 100);
					resourceComponentService.save(resourcecomponentWMT);

				} else if (((Item) unitValue.getValue()).getName().equals("WMT")) {

					Double WMTValue = resourceItem.getQuantity();
					Double DMTValue = WMTValue * (100 - waterValue) / 100;
					resourcecomponentDMT.setValue(DMTValue);
					resourcecomponentDMT.setMaxValue(DMTValue * (100 + resourceItem.getTolerancePlus()) / 100);
					resourcecomponentDMT.setMinValue(DMTValue * (100 - resourceItem.getToleranceMinus()) / 100);
					resourceComponentService.save(resourcecomponentDMT);

					resourcecomponentWMT.setValue(WMTValue);
					resourcecomponentWMT.setMaxValue(WMTValue * (100 + resourceItem.getTolerancePlus()) / 100);
					resourcecomponentWMT.setMinValue(WMTValue * (100 - resourceItem.getToleranceMinus()) / 100);
					resourceComponentService.save(resourcecomponentWMT);
				}
			}
		}

		// 处理价格信息
		if (resourceItem.getContract().getStatusId().getId() != ItemConstants.CONTRACT_STATUS_ContractAmend
				&& resourceItem.getContract().getStatusId()
						.getId() != ItemConstants.CONTRACT_STATUS_ContractAmendReject) {
			for (ContractResourcePrice provisionalPriceItem : provisionalPriceContainer.getItemIds()) {
				if (provisionalPriceItem.getId() != null) {
					// 已有PRICE
					ContractResourcePrice oldpriceItem = contractresourcePriceService
							.findById(provisionalPriceItem.getId());
					if (oldpriceItem != null && !oldpriceItem.getComponentDetail()
							.equalsIgnoreCase(provisionalPriceItem.getComponentDetail())) {
						resourcePriceQPService.deleteByContractResourcePrice(provisionalPriceItem);
					}

				} else {
					// 新PRICE
					provisionalPriceItem.setContractResource(resourceItem);
				}
				ContractResourcePrice priceItem = contractresourcePriceService.save(provisionalPriceItem);
				for (ResourcePriceQp resourcePriceQp : provisionalPriceItem.getResourcePriceQps()) {
					resourcePriceQp.setContractResourcePrice(priceItem);
					resourcePriceQPService.save(resourcePriceQp);
				}
			}

			for (ContractResourcePrice finalPriceItem : finalPriceContainer.getItemIds()) {
				if (finalPriceItem.getId() != null) {
					// 已有PRICE
					ContractResourcePrice oldpriceItem = contractresourcePriceService.findById(finalPriceItem.getId());
					if (oldpriceItem != null && !oldpriceItem.getComponentDetail()
							.equalsIgnoreCase(finalPriceItem.getComponentDetail())) {
						resourcePriceQPService.deleteByContractResourcePrice(oldpriceItem);
					}
				} else {
					// 新PRICE
					finalPriceItem.setContractResource(resourceItem);
				}
				ContractResourcePrice priceItem = contractresourcePriceService.save(finalPriceItem);
				for (ResourcePriceQp resourcePriceQp : finalPriceItem.getResourcePriceQps()) {
					resourcePriceQp.setContractResourcePrice(priceItem);
					resourcePriceQPService.save(resourcePriceQp);
				}
			}
		}

		refreshCounterPartyResourceBal(resourceItem);

		int flag = 1;
		if (resourceItem.getCounterpartyResource() != null) {
			flag = refreshCounterPartyResourceBal(resourceItem.getCounterpartyResource());
		}

		if (flag == 1) {
			if (counterpartyResource != null) {
				refreshCounterPartyResourceBal(counterpartyResource);
			}
			commitAfter();
		}

	}

	public void initData(Contractresource initResourceItem) {
		this.resourceItem = initResourceItem;
		DecimalFormat df = new DecimalFormat("###,###,##0.000");
		List<ContractResourcePriceAmend> amendProvisionalPriceList = null;
		List<ContractResourcePriceAmend> amendFinalPriceList = null;

		// 在amend的状态下 修改标注以后的数据
		if (this.resourceItem.getContract().getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
				|| this.resourceItem.getContract().getStatusId()
						.getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject) {

			ContractresourceAmend amendResouce = this.contractresourceAmendService.findOne(resourceItem.getId());
			if (amendResouce != null) {
				BeanUtils.copyProperties(amendResouce, resourceItem);
				amendProvisionalPriceList = this.contractResourcePriceAmendService
						.findByResourceIdType(resourceItem.getId(), ItemConstants.ITEM_PROVISIONAL_PRICE);
				amendFinalPriceList = this.contractResourcePriceAmendService.findByResourceIdType(resourceItem.getId(),
						ItemConstants.ITEM_FINAL_PRICE);
			}
		}

		resourceId = resourceItem.getResourceRef();
		if (resourceItem.getContract().getRoleId().getId() == 1) {
			EdidCounterparty.setEnabled(false);
			CounterParty.setVisible(false);
			EdidCounterparty.setVisible(false);
			CloneCounterparty.setVisible(false);
			CounterpartyResourceValue.setVisible(false);
			// AllcateAmount.setVisible(false);
			// AllcateAmountValue.setVisible(false);
		} else {
			ResourceOrBatch = "Batch Ref.: ";
			EdidCounterparty.setEnabled(true);
			CounterParty.setVisible(true);
			EdidCounterparty.setVisible(true);
			CloneCounterparty.setVisible(true);
			CounterpartyResourceValue.setVisible(true);
			// AllcateAmount.setVisible(true);
			// AllcateAmountValue.setVisible(true);
		}

		if (resourceItem.getCommodity() != null) {
			CommodityValue.setValue(resourceItem.getCommodity().getGroup());

			BrandValue.setValue(resourceItem.getCommodity());
			commodityNameCnValue.setValue(resourceItem.getCommodity().getCnName());

			loadPortValue.setValue(resourceItem.getCommodity().getLoadPort());
			dischargingPortValue.setValue(resourceItem.getCommodity().getDischargingPort());
		}
		if (resourceItem.getResourceRef() != null) {
			ResourceRef.setValue(ResourceOrBatch + resourceItem.getResourceRef());
		} else {
			ResourceRef.setValue(ResourceOrBatch + resourceItem.getContract().getContractId());
		}
		if (resourceItem.getCommodity() != null) {
			Commodity comm = (Commodity) BrandValue.getValue();
			commodityNameCnValue.setValue(comm.getCnName());
		} else {
			commodityNameCnValue.setValue("");
		}
		
		
		QuantityValue.setValue(new BigDecimal(resourceItem.getQuantity()).toPlainString());
		if (resourceItem.getTolerancePlus() != null)
			TolerPlusValue.setValue(NumberUtils.doubleToString(resourceItem.getTolerancePlus()));
		if (resourceItem.getToleranceMinus() != null)
			TolerMinusValue.setValue(NumberUtils.doubleToString(resourceItem.getToleranceMinus()));

		if (resourceItem.getPriceDetail() != null && !resourceItem.getPriceDetail().equals(""))
			PriceShortFormValue.setValue(resourceItem.getPriceDetail());

		if (resourceItem.getPriceFormula() != null && !resourceItem.getPriceFormula().equals(""))
			priceFormulaValue.setValue(resourceItem.getPriceFormula());

		currencyValue.setValue(resourceItem.getCurrency());
		unitValue.setValue(resourceItem.getUint());
		incotermsValue.setValue(resourceItem.getIncoterms());
		// basisPortValue需要在incotermsValue之后设置
		basisPortValue.setValue(resourceItem.getBasisPort());
		loadPortValue.setValue(resourceItem.getLoadPort());
		priceUintValue.setValue(resourceItem.getPriceUint());
		// loadStartDateValue.setValue(resourceItem.getLoadDateStart());
		// loadEndDateValue.setValue(resourceItem.getLoadDateEnd());
		dischargingPortValue.setValue(resourceItem.getDischargingPort());
		// dischargeEndDateValue.setValue(resourceItem.getUnloadDateEnd());
		laycanStartDateValue.setValue(resourceItem.getLaycanStartDate());
		laycanEndDateValue.setValue(resourceItem.getLaycanEndDate());
		latestShipmentDateValue.setValue(resourceItem.getLatestShipmentDate());
		latestArrivalPeriodDateValue.setValue(resourceItem.getLatestArrivalPeriodDate());
		settlementValue.setValue(resourceItem.getSettlement());
		feSettlementValue.setValue(resourceItem.getFeSettlement());
		chemicalSettlementValue.setValue(resourceItem.getChemicalSettlement());
		isFloorPriceValue.setValue(resourceItem.getIsFloorPrice());
		if (resourceItem.getFloorPriceDetails() != null && !resourceItem.getFloorPriceDetails().equals(""))
			floorPriceDetailsValue.setValue(resourceItem.getFloorPriceDetails());

		if (resourceItem.getTurntime() != null)
			turntimeValue.setValue(resourceItem.getTurntime());

		if (resourceItem.getDemurrageRate() != null)
			demurrageRateValue.setValue(resourceItem.getDemurrageRate().toString());

		if (resourceItem.getCounterpartyResource() != null) {
			CounterpartyResourceValue.setValue(resourceItem.getCounterpartyResource().getResourceRef());
			// AllcateAmountValue.setValue(NumberUtils.doubleToString(resourceItem.getQuantity()));
		}
		counterpartyResource = resourceItem.getCounterpartyResource();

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

		// 2017-02-12 BE-63
		if (resourceItem.getProvisionalQPRemarks() != null && !resourceItem.getProvisionalQPRemarks().equals(""))
			ProvisionalQPRemarksValue.setValue(resourceItem.getProvisionalQPRemarks());
		if (resourceItem.getFinalQPRemarks() != null && !resourceItem.getFinalQPRemarks().equals(""))
			FinalQPRemarksValue.setValue(resourceItem.getFinalQPRemarks());

		if (resourceItem.getMemo() == null || resourceItem.getMemo().equals(""))
			memoValue.clear();
		else
			memoValue.setValue(resourceItem.getMemo());

		// latestLcDateValue.setValue(resourceItem.getLatestLcDate());
		if (resourceItem.getLatestLcDateDesc() != null)
			latestLcDateDescValue.setValue(resourceItem.getLatestLcDateDesc());
		// latestCiqDateValue.setValue(resourceItem.getLatestCiqDate());
		if (resourceItem.getLatestCiqDateDesc() != null)
			latestCiqDateDescValue.setValue(resourceItem.getLatestCiqDateDesc());

		Item provisionalPriceType = new Item();
		provisionalPriceType.setId(ItemConstants.ITEM_PROVISIONAL_PRICE);

		List<ContractResourcePrice> provisionalPriceList = contractresourcePriceService
				.findByContractResourceAndPriceType(resourceItem, provisionalPriceType);

		if ((this.resourceItem.getContract().getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
				|| this.resourceItem.getContract().getStatusId()
						.getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject)
				&& amendProvisionalPriceList != null && amendProvisionalPriceList.size() > 0) {

			provisionalPriceList = new ArrayList<ContractResourcePrice>();
			for (ContractResourcePriceAmend amendResourcePrice : amendProvisionalPriceList) {
				ContractResourcePrice resourcePrice = new ContractResourcePrice();
				BeanUtils.copyProperties(amendResourcePrice, resourcePrice);

				List<ResourcePriceQpAmend> amendQps = resourcePriceQpAmendService
						.findByPriceId(amendResourcePrice.getId());
				List<ResourcePriceQp> qps = new ArrayList<ResourcePriceQp>();
				for (ResourcePriceQpAmend amendQp : amendQps) {
					ResourcePriceQp qp = new ResourcePriceQp();
					BeanUtils.copyProperties(amendQp, qp);
					qp.setContractResourcePrice(resourcePrice);
					qps.add(qp);
				}
				resourcePrice.setResourcePriceQps(qps);

				provisionalPriceList.add(resourcePrice);
			}
		}

		provisionalPriceContainer.addAll(provisionalPriceList);
		provisionalPriceTable.setPageLength(provisionalPriceTable.getItemIds().size());

		Item finalPriceType = new Item();
		finalPriceType.setId(ItemConstants.ITEM_FINAL_PRICE);

		List<ContractResourcePrice> finalPriceList = contractresourcePriceService
				.findByContractResourceAndPriceType(resourceItem, finalPriceType);

		if ((this.resourceItem.getContract().getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
				|| this.resourceItem.getContract().getStatusId()
						.getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject)
				&& amendFinalPriceList != null && amendFinalPriceList.size() > 0) {

			finalPriceList = new ArrayList<ContractResourcePrice>();
			for (ContractResourcePriceAmend amendResource : amendFinalPriceList) {
				ContractResourcePrice resourcePrice = new ContractResourcePrice();
				BeanUtils.copyProperties(amendResource, resourcePrice);
				finalPriceList.add(resourcePrice);
			}
		}

		finalPriceContainer.addAll(finalPriceList);

		finalPriceTable.setPageLength(finalPriceTable.getItemIds().size());

		// 为修改页面显示时提供数据
		this.resourceItem.addContractResourcePrice(provisionalPriceContainer.getItemIds());
		this.resourceItem.addContractResourcePrice(finalPriceContainer.getItemIds());

		// 恢复
		this.resourceItem = initResourceItem;
	}

	public void initNewData(Contractresource resourceItem) {
		this.resourceItem = resourceItem;
		resourceId = resourceItem.getContract().getContractId();
		if (resourceItem.getContract().getRoleId().getId() == 1) {
			EdidCounterparty.setEnabled(false);
			CloneCounterparty.setVisible(false);
			CounterParty.setVisible(false);
			EdidCounterparty.setVisible(false);
			CounterpartyResourceValue.setVisible(false);
			// AllcateAmount.setVisible(false);
			// AllcateAmountValue.setVisible(false);
		} else {
			EdidCounterparty.setEnabled(true);
			CloneCounterparty.setEnabled(true);
			CounterParty.setVisible(true);
			EdidCounterparty.setVisible(true);
			CounterpartyResourceValue.setVisible(true);
			// AllcateAmount.setVisible(true);
			// AllcateAmountValue.setVisible(true);
			ResourceOrBatch = "Batch Ref.: ";
		}

		TolerPlusValue.setValue(NumberUtils.doubleToString(resourceItem.getTolerancePlus()));
		TolerMinusValue.setValue(NumberUtils.doubleToString(resourceItem.getToleranceMinus()));
		ResourceRef.setValue(ResourceOrBatch + resourceItem.getContract().getContractId());
		provisionalPriceTable.setPageLength(provisionalPriceTable.getItemIds().size());
		finalPriceTable.setPageLength(finalPriceTable.getItemIds().size());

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

	public int refreshCounterPartyResourceBal(Contractresource resource) {
		Double useAmount = contractresourceService.findCounterPartyAmnout(resource);

		if (useAmount != null) {
			resource.setBalQty(resource.getQuantity() - useAmount);
		} else {
			resource.setBalQty(resource.getQuantity());
		}
		contractresourceService.save(resource);
		return 1;
	}

	public void commitAfter() {
		close();
		ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
		if (this.resourceItem.getContract().getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
				|| this.resourceItem.getContract().getStatusId()
						.getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject) {
			view.getMainSheet().initDate(this.resourceItem.getContract());
		} else {

			view.getMainSheet().refreshCommodity();
		}
	}

	public void addProvisionalPrice(ContractResourcePrice contractResourcePrice) {
		provisionalPriceContainer.addBean(contractResourcePrice);
	}

	public void addFinalPrice(ContractResourcePrice contractResourcePrice) {
		finalPriceContainer.addBean(contractResourcePrice);
	}

	public TextField getCounterpartyResourceValue() {
		return CounterpartyResourceValue;
	}

	public void setCounterpartyResourceValue(TextField counterpartyResourceValue) {
		CounterpartyResourceValue = counterpartyResourceValue;
	}

	public Label getCounterpartyBal() {
		return CounterpartyBal;
	}

	public void setCounterpartyBal(Label counterpartyBal) {
		CounterpartyBal = counterpartyBal;
	}

	public EditPriceComponentWindow getEditPriceComponentWindow() {
		return editPriceComponentWindow;
	}

	public void setEditPriceComponentWindow(EditPriceComponentWindow editPriceComponentWindow) {
		this.editPriceComponentWindow = editPriceComponentWindow;
	}

	public void refreshFinalPriceTable(List<ContractResourcePrice> contractResourcePrices) {
		finalPriceContainer.removeAllItems();
		for (ContractResourcePrice price : contractResourcePrices) {
			if (price.getPriceType().getId() == ItemConstants.ITEM_FINAL_PRICE) {
				finalPriceContainer.addItem(price);
			}
		}

		finalPriceTable.setPageLength(finalPriceTable.getItemIds().size());
	}

	public void refreshProvisionalPriceTable(List<ContractResourcePrice> contractResourcePrices) {
		provisionalPriceContainer.removeAllItems();
		for (ContractResourcePrice price : contractResourcePrices) {
			System.out.println("5|" + price.getComponentName() + "|" + price.getPriceType().getId());
			if (price.getPriceType().getId() == ItemConstants.ITEM_PROVISIONAL_PRICE) {
				provisionalPriceContainer.addItem(price);
			}
		}

		provisionalPriceTable.setPageLength(provisionalPriceContainer.getItemIds().size());
	}

	// 每次"点×"关闭窗口时，清空价格模版集合，防止下次进来时有值导致不能选
	public void clearList() {
		resourceItem.getContractResourcePrices().clear();
	}

}