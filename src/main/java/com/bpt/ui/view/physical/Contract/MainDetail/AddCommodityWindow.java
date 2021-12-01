package com.bpt.ui.view.physical.Contract.MainDetail;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Port;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.entity.User;
import com.bpt.service.BLDDMappingService;
import com.bpt.service.BLMappingService;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.BillLadingService;
import com.bpt.service.CommodityService;
import com.bpt.service.CommodityTypicalValueService;
import com.bpt.service.ContractCostPriceDetailService;
import com.bpt.service.ContractResourcePriceAmendService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceAmendService;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.DisportDeclarationService;
import com.bpt.service.ItemService;
import com.bpt.service.PortService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.ResourceComponentService;
import com.bpt.service.ResourcePriceQPService;
import com.bpt.service.ResourcePriceQpAmendService;
import com.bpt.ui.component.BigDecimalField;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.data.validator.StringLengthValidator;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.TextArea;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;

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
	private ErpComboBox loadPortValue;
	private ErpComboBox dischargingPortValue;
	private ErpComboBox basisPortValue;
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
	private BigDecimalField disportRateValue;
	
	private Label niTypeLabel;
	private ComboBox niTypeValue;

	private Button EdidCounterparty;
	private Button CloneCounterparty;
	private Button cancelCounterparty;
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
	
	private Table freightPriceTable;
	
	private Table commissionPriceTable;

	private BeanItemContainer<ContractResourcePrice> provisionalPriceContainer;

	private BeanItemContainer<ContractResourcePrice> finalPriceContainer;
	
	private BeanItemContainer<ContractResourcePrice> freightPriceContainer;
	
	private BeanItemContainer<ContractResourcePrice> commissionPriceContainer;
	
	private HorizontalLayout freightBtnLayout;
	
	private HorizontalLayout commissionBtnLayout;

	private Contractresource counterpartyResource;

	private ResourcePriceQPService resourcePriceQPService;

	private CommodityTypicalValueService commodityTypicalValueService;

	private ContractShipmentEventService contractShipmentEventService;

	private ResourceComponentService resourceComponentService;

	private ContractCostPriceDetailService contractCostPriceDetailService;

	private PortService portService;

	private Label ResourceRef;

	private String ResourceOrBatch;

	private Label CounterParty;
	private EditPriceComponentWindow editPriceComponentWindow;

	private BLDDMappingService bLDDMappingService;
	private DisportDeclarationService disportDeclarationService;
	private BLResourceMappingService bLResourceMappingService;
	private BLMappingService bLMappingService;
	private BillLadingService billLadingService;

	private final Logger logger = LoggerFactory.getLogger(AddCommodityWindow.class);

	public AddCommodityWindow(@Autowired ApplicationContext context) {
		super(); // Set window caption
		center();

		billLadingService = context.getBean(BillLadingService.class);
		bLMappingService = context.getBean(BLMappingService.class);
		bLDDMappingService = context.getBean(BLDDMappingService.class);
		itemService = context.getBean(ItemService.class);
		disportDeclarationService = context.getBean(DisportDeclarationService.class);
		commodityService = context.getBean(CommodityService.class);
		bLResourceMappingService = context.getBean(BLResourceMappingService.class);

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

		contractCostPriceDetailService = context.getBean(ContractCostPriceDetailService.class);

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
		
		CommodityValue.addValueChangeListener(e->{
			Item commoditygroup = (Item) CommodityValue.getValue();
			if(commoditygroup!=null&&commoditygroup.getId().intValue()==ItemEnum.getInstance().COMMODITY_GROUP_N.getId()) {
				niTypeLabel.setVisible(true);
				niTypeValue.setVisible(true);
			}else {
				niTypeLabel.setVisible(false);
				niTypeValue.setVisible(false);
			}
		});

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
		EdidCounterparty.addStyleName("erp-btn erp-primary");
		HorizontalLayout resouceLayout = new HorizontalLayout();
		resouceLayout.setSpacing(true);
		resouceLayout.addComponent(CounterpartyResourceValue);
		resouceLayout.addComponent(EdidCounterparty);

		EdidCounterparty.addClickListener(e -> {
			if (BrandValue.getValue() == null) {
				NotificationUtil.errorrYellowCenter("Please select a commodity and a brand!");
				return;
			}
			EditCounterpartyResourceWindow editCounterpartyResourceWindow = new EditCounterpartyResourceWindow(context);
			UI.getCurrent().addWindow(editCounterpartyResourceWindow);
			editCounterpartyResourceWindow.inint((com.bpt.entity.Commodity) BrandValue.getValue());
		});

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
					latestShipmentDateValue.setValue(counterResource.getLatestShipmentDate());
					latestArrivalPeriodDateValue.setValue(counterResource.getLatestArrivalPeriodDate());
					
					settlementValue.setValue(counterResource.getSettlement());
					feSettlementValue.setValue(counterResource.getFeSettlement());
					chemicalSettlementValue.setValue(counterResource.getChemicalSettlement());
					
					//销售PSU的镍矿同步所有数据
					if(	resourceItem.getContract().getCounterpartyId().getCompanyCode().equalsIgnoreCase("PSU") &&
						((Item)CommodityValue.getValue()).getId().intValue()==ItemEnum.getInstance().COMMODITY_GROUP_N.getId()){
						incotermsValue.setValue(counterResource.getIncoterms());
						basisPortValue.setValue(counterResource.getBasisPort());
						priceUintValue.setValue(counterResource.getPriceUint());
						dischargingPortValue.setValue(counterResource.getDischargingPort());
						isFloorPriceValue.setValue(counterResource.getIsFloorPrice());
						if (counterResource.getFloorPriceDetails() != null && !counterResource.getFloorPriceDetails().equals(""))
							floorPriceDetailsValue.setValue(counterResource.getFloorPriceDetails());

						if (counterResource.getTurntime() != null)
							turntimeValue.setValue(counterResource.getTurntime());

						if (counterResource.getDemurrageRate() != null)
							demurrageRateValue.setValue(counterResource.getDemurrageRate().toString());
						
						if (counterResource.getDisportRate() != null)
							disportRateValue.setBigDecimalValue(counterResource.getDisportRate());
				
						niTypeValue.setValue(counterResource.getNiType());

						// 2017-02-12 BE-63
						if (counterResource.getProvisionalQPRemarks() != null && !counterResource.getProvisionalQPRemarks().equals(""))
							ProvisionalQPRemarksValue.setValue(counterResource.getProvisionalQPRemarks());
						if (counterResource.getFinalQPRemarks() != null && !counterResource.getFinalQPRemarks().equals(""))
							FinalQPRemarksValue.setValue(counterResource.getFinalQPRemarks());

						if (counterResource.getMemo() == null || counterResource.getMemo().equals(""))
							memoValue.clear();
						else
							memoValue.setValue(counterResource.getMemo());

						if (counterResource.getLatestLcDateDesc() != null)
							latestLcDateDescValue.setValue(counterResource.getLatestLcDateDesc());
						if (counterResource.getLatestCiqDateDesc() != null)
							latestCiqDateDescValue.setValue(counterResource.getLatestCiqDateDesc());
			
					}
					
				}
			}
		});

		// 资源中文名
		Label commodityNameCn = new Label(StringConstants.Commodity_CN);
		commodityNameCn.addStyleName("erp-control-label");
		commodityNameCnValue = new TextField();
		commodityNameCnValue.setWidth("100%");
		commodityNameCnValue.addStyleName("erp-form-control");
		commodityNameCnValue.setEnabled(false);

		// ******************** Line 3 ****************
		Label Quantity = new Label(StringConstants.QUANTITY);
		QuantityValue = new TextField();
		QuantityValue.setRequired(true);
		QuantityValue.setRequiredError("Quantity can not be null.");
		QuantityValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Quantity is a BigDecimal and has 1-3 decimal places."));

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
		TolerPlusValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Plus is a BigDecimal and has 1-3 decimal places."));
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
		TolerMinusValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Minus is a BigDecimal and has 1-3 decimal places."));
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
		PriceShortFormValue.setRequired(true);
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
				new StringLengthValidator("The Price Short Form must be 0-500 characters.", 0, 500, true));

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
		loadPortValue = new ErpComboBox();
		loadPortValue.setRequired(true);
		loadPortValue.setRequiredError("Load Port can not be null.");
		BeanItemContainer<Port> loadPortContainer = new BeanItemContainer<Port>(Port.class);
		List<Port> loadPortValueList = portService.findAll();
		loadPortContainer.addAll(loadPortValueList);
		loadPortValue.setContainerDataSource(loadPortContainer);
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
		dischargingPortValue = new ErpComboBox();
		dischargingPortValue.setRequired(true);
		dischargingPortValue.setRequiredError("Discharging Port can not be null.");
		BeanItemContainer<Port> dischargingPortContainer = new BeanItemContainer<Port>(Port.class);
		List<Port> dischargingPortValueList = portService.findAll();
		dischargingPortContainer.addAll(dischargingPortValueList);
		dischargingPortValue.setContainerDataSource(dischargingPortContainer);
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

		basisPortValue = new ErpComboBox();
		basisPortValue.setVisible(false);
		basisPortValue.setRequired(true);
		basisPortValue.setRequiredError("Basic Port can not be null.");
		BeanItemContainer<Port> basisPortContainer = new BeanItemContainer<Port>(Port.class);
		List<Port> basisPortValueList = portService.findAll();
		basisPortContainer.addAll(basisPortValueList);
		basisPortValue.setContainerDataSource(basisPortContainer);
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
			
			freightPriceTable.setVisible(false);
			freightBtnLayout.setVisible(false);

			if (incotermsValue.getValue() == null) {
				return;
			}
			Item item = (Item) incotermsValue.getValue();
			if (item.getId() == ItemConstants.ITEM_INCOTERMS_CFR || item.getId() == ItemConstants.ITEM_INCOTERMS_CIF) {
				basisPortLabel.setVisible(true);
				basisPortValue.setVisible(true);
			} else {
				basisPortLabel.setVisible(false);
				basisPortValue.setVisible(false);
			}

			if (item.getId() == ItemEnum.getInstance().INCORTERM_TYPE_FOB.getId()) {
				freightPriceTable.setVisible(true);
				freightBtnLayout.setVisible(true);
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
		turntimeValue.addValidator(new StringLengthValidator("The turntime must be 1-250 characters.", 1, 250, false));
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

		// latestLcDateDesc
		Label latestLcDateDescLabel = new Label(StringConstants.LATEST_LC_DATE_DESC);
		latestLcDateDescLabel.addStyleName("erp-form-label");
		latestLcDateDescValue = new TextArea();
		latestLcDateDescValue.addStyleName("erp-form-control");
		latestLcDateDescValue.setWidth("100%");
		latestLcDateDescValue.setHeight("60px");

		Label latestCiqDateDescLabel = new Label(StringConstants.LATEST_CIQ_DATE_DESC);
		latestCiqDateDescLabel.addStyleName("erp-form-label");
		latestCiqDateDescValue = new TextArea();
		latestCiqDateDescValue.addStyleName("erp-form-control");
		latestCiqDateDescValue.setWidth("100%");
		latestCiqDateDescValue.setHeight("60px");
		
		// Disport Rate
		Label disportRateLabel = new Label(StringConstants.Disport_Rate);
		disportRateLabel.addStyleName("erp-form-label");
		disportRateValue = new BigDecimalField();
		disportRateValue.setRequired(true);
		disportRateValue.setRequiredError("Discharge Rate can not be null.");
		disportRateValue.addStyleName("erp-form-control");
		disportRateValue.addValueChangeListener(e -> {
			try {
				disportRateValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				disportRateValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		niTypeLabel = new Label(StringConstants.Ni_Type);
		niTypeLabel.addStyleName("erp-form-label");
		niTypeValue = new ComboBox();
		niTypeValue.setRequired(true);
		ItemGroup niTypeValueGroup = new ItemGroup();
		niTypeValueGroup.setId(ItemConstants.Group_NiType);
		List<Item> niTypeValueList = itemService.findByItemGroup(niTypeValueGroup);
		BeanItemContainer<Item> niTypeValueContainer = new BeanItemContainer<Item>(Item.class);
		niTypeValueContainer.addAll(niTypeValueList);
		niTypeValue.setContainerDataSource(niTypeValueContainer);
		niTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		niTypeValue.setItemCaptionPropertyId("name");;


		gridLayout.addComponent(Commodity, 0, 0);
		gridLayout.addComponent(CommodityValue, 1, 0);
		gridLayout.addComponent(Brand, 2, 0);
		gridLayout.addComponent(BrandValue, 3, 0);
		
		gridLayout.addComponent(CounterParty, 0, 1);
		gridLayout.addComponent(resouceLayout, 1, 1);
		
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
		
		gridLayout.addComponent(incotermsLabel, 0, 6);
		gridLayout.addComponent(incotermsValue, 1, 6);
		gridLayout.addComponent(basisPortLabel, 2, 6);
		gridLayout.addComponent(basisPortValue, 3, 6);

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
		
		gridLayout.addComponent(dischargingPortLabel, 0, 10);
		gridLayout.addComponent(dischargingPortValue, 1, 10);
		gridLayout.addComponent(latestArrivalPeriodDateLabel, 2, 10);
		gridLayout.addComponent(latestArrivalPeriodDateValue, 3, 10);

		gridLayout.addComponent(priceUintLabel, 2, 11);
		gridLayout.addComponent(priceUintValue, 3, 11);
		gridLayout.addComponent(feSettlementLabel, 0, 11);
		gridLayout.addComponent(feSettlementValue, 1, 11);

		gridLayout.addComponent(chemicalSettlementLabel, 0, 12);
		gridLayout.addComponent(chemicalSettlementValue, 1, 12);
		gridLayout.addComponent(turntimeLabel, 2, 12);
		gridLayout.addComponent(turntimeValue, 3, 12);
		
		gridLayout.addComponent(settlementLabel, 0, 13);
		gridLayout.addComponent(settlementValue, 1, 13);
		gridLayout.addComponent(demurrageRateLabel, 2, 13);
		gridLayout.addComponent(demurrageRateValue, 3, 13);
		
		gridLayout.addComponent(disportRateLabel, 0, 14);
		gridLayout.addComponent(disportRateValue, 1, 14);
		
		gridLayout.addComponent(niTypeLabel, 2, 14);
		gridLayout.addComponent(niTypeValue, 3, 14);
		
		gridLayout.addComponent(memoLabel, 0, 16);
		gridLayout.addComponent(memoValue, 1, 16, 3, 16);
		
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
					editPriceComponentWindow.initValue(elementData, AddCommodityWindow.this.resourceItem);
					editPriceComponentWindow.setWidth("1500");
					UI.getCurrent().addWindow(editPriceComponentWindow);
				});

				editButton.setStyleName("link");
				operationLayout.addComponents(editButton);
				// 首款价table的delete按钮
				ConfirmButton deleteButton = new ConfirmButton(StringConstants.DELETE, StringConstants.CONFIRM_DELETE);
				deleteButton.addClickListener(e -> {
					deleteProvisionalPrice(elementData);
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
					editPriceComponentWindow = new EditPriceComponentWindow(context);
					editPriceComponentWindow.initValue(elementData, resourceItem);
					editPriceComponentWindow.setWidth("1500");
					UI.getCurrent().addWindow(editPriceComponentWindow);
				});

				editButton.setStyleName("link");
				operationLayout.addComponents(editButton);
				// 尾款价table的delete按钮
				ConfirmButton deleteButton = new ConfirmButton(StringConstants.DELETE, StringConstants.CONFIRM_DELETE);
				deleteButton.addClickListener(e -> {
					deleteFinalPrice(elementData);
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
		
		// Price Term为FOB的资源增加 运费公式 
		freightPriceTable = new Table();
		
		freightPriceTable.setVisible(false);
		
		freightPriceTable.addStyleName("erp-table erp-table-striped");
		freightPriceTable.setCaption("Freight Price");
		freightPriceTable.setWidth("90%");
		freightPriceContainer = new BeanItemContainer<ContractResourcePrice>(ContractResourcePrice.class);
		freightPriceTable.setContainerDataSource(freightPriceContainer);
		freightPriceTable.setColumnHeader("componentName", StringConstants.COMPONENT_NAME);
		freightPriceTable.setColumnHeader("componentDetail", StringConstants.Detail);
		freightPriceTable.setColumnHeader("uom", StringConstants.UOM);
		freightPriceTable.setColumnHeader("precision", StringConstants.PRECISION);
		freightPriceTable.setColumnHeader("action", StringConstants.ACTION);

		freightPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractResourcePrice elementData = (ContractResourcePrice) itemId;
				if (elementData.getUomType() != null)
					return new Label(elementData.getUomType().getName());
				else
					return new Label();
			}
		});

		freightPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractResourcePrice elementData = (ContractResourcePrice) itemId;

				HorizontalLayout operationLayout = new HorizontalLayout();
				Button editButton = new Button(StringConstants.EDIT);
				editButton.addClickListener(e -> {
					editPriceComponentWindow = new EditPriceComponentWindow(context);
					editPriceComponentWindow.initValue(elementData, AddCommodityWindow.this.resourceItem);
					editPriceComponentWindow.setWidth("1500");
					UI.getCurrent().addWindow(editPriceComponentWindow);
				});

				editButton.setStyleName("link");
				operationLayout.addComponents(editButton);
				// 首款价table的delete按钮
				ConfirmButton deleteButton = new ConfirmButton(StringConstants.DELETE, StringConstants.CONFIRM_DELETE);
				deleteButton.addClickListener(e -> {
					deleteFreightPrice(elementData);
				});

				deleteButton.setStyleName("link");
				operationLayout.addComponents(deleteButton);
				return operationLayout;
			}
		});
		freightPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision", "action");

		freightBtnLayout = new HorizontalLayout();
		
		freightBtnLayout.setVisible(false);
		
		freightBtnLayout.setSpacing(true);

		Button addFreight = new Button(StringConstants.Add_New_Component);
		addFreight.addStyleName("erp-btn erp-primary erp-mb-15");
		freightBtnLayout.addComponent(addFreight);
		addFreight.addClickListener(e -> {
			editPriceComponentWindow = new EditPriceComponentWindow(context);
			Item priceType = ItemEnum.getInstance().FREIGHT_PRICE.getItem();

			editPriceComponentWindow.initNewValue(priceType, resourceItem);
			editPriceComponentWindow.setWidth("1500");
			UI.getCurrent().addWindow(editPriceComponentWindow);
		});

		Button selectFreight = new Button(StringConstants.Select_Price_Temple);
		selectFreight.addStyleName("erp-btn erp-dark erp-mb-15");
		freightBtnLayout.addComponent(selectFreight);
		selectFreight.addClickListener(e -> {
			AfterSelectPriceTemplate prvAfter = new AfterSelectPriceTemplate() {
				@Override
				public void afterSelected(List<ContractResourcePrice> contractResourcePrices) {
					resourceItem.addContractResourcePrice(contractResourcePrices);
					Item priceType = new Item();
					priceType.setId(ItemEnum.getInstance().FREIGHT_PRICE.getId());
					freightPriceContainer.addAll(getContractResourcePriceBy(resourceItem, priceType));
					freightPriceTable.setPageLength(freightPriceContainer.size());
				}
			};
			Item priceType = ItemEnum.getInstance().FREIGHT_PRICE.getItem();
			SelectPriceTempleWindow window = 
					context.getBean(SelectPriceTempleWindow.class, priceType, resourceItem, prvAfter);
			UI.getCurrent().addWindow(window);
		});

		mainLayout.addComponent(freightPriceTable);
		mainLayout.addComponent(freightBtnLayout);
		
		//commission price

		commissionPriceTable = new Table();
		
		commissionPriceTable.addStyleName("erp-table erp-table-striped");
		commissionPriceTable.setCaption("Commission Price");
		commissionPriceTable.setWidth("90%");
		commissionPriceContainer = new BeanItemContainer<ContractResourcePrice>(ContractResourcePrice.class);
		commissionPriceTable.setContainerDataSource(commissionPriceContainer);
		commissionPriceTable.setColumnHeader("componentName", StringConstants.COMPONENT_NAME);
		commissionPriceTable.setColumnHeader("componentDetail", StringConstants.Detail);
		commissionPriceTable.setColumnHeader("uom", StringConstants.UOM);
		commissionPriceTable.setColumnHeader("precision", StringConstants.PRECISION);
		commissionPriceTable.setColumnHeader("action", StringConstants.ACTION);

		commissionPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractResourcePrice elementData = (ContractResourcePrice) itemId;
				if (elementData.getUomType() != null)
					return new Label(elementData.getUomType().getName());
				else
					return new Label();
			}
		});

		commissionPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractResourcePrice elementData = (ContractResourcePrice) itemId;

				HorizontalLayout operationLayout = new HorizontalLayout();
				Button editButton = new Button(StringConstants.EDIT);
				editButton.addClickListener(e -> {
					editPriceComponentWindow = new EditPriceComponentWindow(context);
					editPriceComponentWindow.initValue(elementData, AddCommodityWindow.this.resourceItem);
					editPriceComponentWindow.setWidth("1500");
					UI.getCurrent().addWindow(editPriceComponentWindow);
				});

				editButton.setStyleName("link");
				operationLayout.addComponents(editButton);
				// 首款价table的delete按钮
				ConfirmButton deleteButton = new ConfirmButton(StringConstants.DELETE, StringConstants.CONFIRM_DELETE);
				deleteButton.addClickListener(e -> {
					deleteCommisionPrice(elementData);
				});

				deleteButton.setStyleName("link");
				operationLayout.addComponents(deleteButton);
				return operationLayout;
			}
		});
		commissionPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision", "action");

		commissionBtnLayout = new HorizontalLayout();
		commissionBtnLayout.setSpacing(true);

		Button addCommission = new Button(StringConstants.Add_New_Component);
		addCommission.addStyleName("erp-btn erp-primary erp-mb-15");
		commissionBtnLayout.addComponent(addCommission);
		addCommission.addClickListener(e -> {
			editPriceComponentWindow = new EditPriceComponentWindow(context);
			Item priceType = ItemEnum.getInstance().COMMISION_PRICE.getItem();

			editPriceComponentWindow.initNewValue(priceType, resourceItem);
			editPriceComponentWindow.setWidth("1500");
			UI.getCurrent().addWindow(editPriceComponentWindow);
		});

		Button selectCommission = new Button(StringConstants.Select_Price_Temple);
		selectCommission.addStyleName("erp-btn erp-dark erp-mb-15");
		commissionBtnLayout.addComponent(selectCommission);
		selectFreight.addClickListener(e -> {
			AfterSelectPriceTemplate prvAfter = new AfterSelectPriceTemplate() {
				@Override
				public void afterSelected(List<ContractResourcePrice> contractResourcePrices) {
					resourceItem.addContractResourcePrice(contractResourcePrices);
					Item priceType = new Item();
					priceType.setId(ItemEnum.getInstance().COMMISION_PRICE.getId());
					commissionPriceContainer.addAll(getContractResourcePriceBy(resourceItem, priceType));
					commissionPriceTable.setPageLength(commissionPriceContainer.size());
				}
			};
			Item priceType = ItemEnum.getInstance().COMMISION_PRICE.getItem();
			SelectPriceTempleWindow window = 
					context.getBean(SelectPriceTempleWindow.class, priceType, resourceItem, prvAfter);
			UI.getCurrent().addWindow(window);
		});

		mainLayout.addComponent(commissionPriceTable);
		mainLayout.addComponent(commissionBtnLayout);
		
		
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

	public void deleteFinalPrice(ContractResourcePrice elementData) {
		resourceItem.remove(elementData);
		Item priceType = new Item();
		priceType.setId(ItemConstants.ITEM_FINAL_PRICE);

		if (elementData.getId() != null) {
			resourcePriceQPService.deleteByContractResourcePrice(elementData);
			contractCostPriceDetailService.deleteByResourcePrice(elementData);
			contractresourcePriceService.delete(elementData);
		}

		finalPriceContainer.removeAllItems();
		finalPriceContainer.addAll(getContractResourcePriceBy(resourceItem, priceType));
		finalPriceTable.setPageLength(finalPriceContainer.size());
	}

	public void deleteProvisionalPrice(ContractResourcePrice elementData) {
		resourceItem.remove(elementData);
		Item priceType = new Item();
		priceType.setId(ItemConstants.ITEM_PROVISIONAL_PRICE);

		// 只有已经持久化的数据才可以这么干，需要先判断
		if (elementData.getId() != null) {
			resourcePriceQPService.deleteByContractResourcePrice(elementData);
			contractCostPriceDetailService.deleteByResourcePrice(elementData);
			contractresourcePriceService.delete(elementData);
		}

		provisionalPriceContainer.removeAllItems();
		provisionalPriceContainer.addAll(getContractResourcePriceBy(resourceItem, priceType));
		provisionalPriceTable.setPageLength(provisionalPriceContainer.size());
	}
	
	public void deleteFreightPrice(ContractResourcePrice elementData) {
		resourceItem.remove(elementData);
		Item priceType = new Item();
		priceType.setId(ItemEnum.getInstance().FREIGHT_PRICE.getId());

		// 只有已经持久化的数据才可以这么干，需要先判断
		if (elementData.getId() != null) {
			resourcePriceQPService.deleteByContractResourcePrice(elementData);
			contractCostPriceDetailService.deleteByResourcePrice(elementData);
			contractresourcePriceService.delete(elementData);
		}

		freightPriceContainer.removeAllItems();
		freightPriceContainer.addAll(getContractResourcePriceBy(resourceItem, priceType));
		freightPriceTable.setPageLength(freightPriceContainer.size());
	}
	
	public void deleteCommisionPrice(ContractResourcePrice elementData) {
		resourceItem.remove(elementData);
		Item priceType = new Item();
		priceType.setId(ItemEnum.getInstance().COMMISION_PRICE.getId());

		// 只有已经持久化的数据才可以这么干，需要先判断
		if (elementData.getId() != null) {
			resourcePriceQPService.deleteByContractResourcePrice(elementData);
			contractCostPriceDetailService.deleteByResourcePrice(elementData);
			contractresourcePriceService.delete(elementData);
		}

		freightPriceContainer.removeAllItems();
		freightPriceContainer.addAll(getContractResourcePriceBy(resourceItem, priceType));
		freightPriceTable.setPageLength(freightPriceContainer.size());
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
			
			if(PriceShortFormValue.getValue()==null){
				NotificationUtil.show("Price short form can not be null.");
				return;	
			}
			
			Item incoterms = (Item) incotermsValue.getValue();
			if (incoterms.getId() == ItemConstants.ITEM_INCOTERMS_CFR || incoterms.getId() == ItemConstants.ITEM_INCOTERMS_CIF) {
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

			if(memoValue.getValue()!=null && memoValue.getValue().length() > 250 ) {
				NotificationUtil.error("Notes could not be more than 250 char.");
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
			NotificationUtil.error("Demurrage Rate cannot be null");
			return;
		}
		
		if (disportRateValue.getValue().equals("")) {
			NotificationUtil.error("Discharge Rate cannot be null");
			return;
		}
		
		if(((Item)CommodityValue.getValue()).getId().intValue()==ItemEnum.getInstance().COMMODITY_GROUP_N.getId()&&
				niTypeValue.getValue()==null) {
			NotificationUtil.error("Ni Type cannot be null");
			return;
		}

		Integer commodityId = resourceItem.getCommodityId();

		resourceItem.setCommodityId(((Commodity) BrandValue.getValue()).getId());

		String quantityVal = new BigDecimal(QuantityValue.getValue()).toPlainString();
		resourceItem.setQuantity(new BigDecimal(QuantityValue.getValue() == null ? "0" : quantityVal));
		resourceItem.setBalQty(new BigDecimal(QuantityValue.getValue() == null ? "0" : quantityVal));
		resourceItem
				.setTolerancePlus(new BigDecimal(TolerPlusValue.getValue() == null ? "0" : TolerPlusValue.getValue()));
		resourceItem.setToleranceMinus(
				new BigDecimal(TolerMinusValue.getValue() == null ? "0" : TolerMinusValue.getValue()));
		resourceItem.setResourceRef(resourceId);
		resourceItem.setCurrency((Item) currencyValue.getValue());
		resourceItem.setUint((Item) unitValue.getValue());

		// 先将原有的对手资源记录下来，如果是出口资源，当进口资源发生改变的时候，还需要进行相关信息的删除操作。
		Contractresource oldCounterpartyResource = resourceItem.getCounterpartyResource();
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

		resourceItem.setLatestLcDateDesc(latestLcDateDescValue.getValue());
		resourceItem.setLatestCiqDateDesc(latestCiqDateDescValue.getValue());

		if (!StringUtils.isTrimEmpty(demurrageRateValue.getValue()))
			resourceItem.setDemurrageRate(demurrageRateValue.getValue());
		
		if (!StringUtils.isTrimEmpty(disportRateValue.getValue()))
			resourceItem.setDisportRate(disportRateValue.getBigDecimalValue());

		if (resourceItem.getCounterpartyResource() != null) {
			resourceItem.setShipName(resourceItem.getCounterpartyResource().getShipName());
		}
		
		resourceItem.setNiType((Item) niTypeValue.getValue());
		
		resourceItem = contractresourceService.save(resourceItem);
		
		clearBeforeUpdate(oldCounterpartyResource);

		// 根据情况更新合同指标值(如果修改中发生品种变化)
		if (!resourceItem.getCommodityId().equals(commodityId)) {
			resourceComponentService.updateContractValueResourceComponentByContractresource(resourceItem);
		}

		// 处理价格信息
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
				if (oldpriceItem != null
						&& !oldpriceItem.getComponentDetail().equalsIgnoreCase(finalPriceItem.getComponentDetail())) {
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
		
		for (ContractResourcePrice freightPriceItem : freightPriceContainer.getItemIds()) {
			if (freightPriceItem.getId() != null) {
				// 已有PRICE
				ContractResourcePrice oldpriceItem = contractresourcePriceService.findById(freightPriceItem.getId());
				if (oldpriceItem != null
						&& !oldpriceItem.getComponentDetail().equalsIgnoreCase(freightPriceItem.getComponentDetail())) {
					resourcePriceQPService.deleteByContractResourcePrice(oldpriceItem);
				}
			} else {
				// 新PRICE
				freightPriceItem.setContractResource(resourceItem);
			}
			ContractResourcePrice priceItem = contractresourcePriceService.save(freightPriceItem);
			for (ResourcePriceQp resourcePriceQp : freightPriceItem.getResourcePriceQps()) {
				resourcePriceQp.setContractResourcePrice(priceItem);
				resourcePriceQPService.save(resourcePriceQp);
			}
		}
		
		for (ContractResourcePrice commissionPriceItem : commissionPriceContainer.getItemIds()) {
			if (commissionPriceItem.getId() != null) {
				// 已有PRICE
				ContractResourcePrice oldpriceItem = contractresourcePriceService.findById(commissionPriceItem.getId());
				if (oldpriceItem != null
						&& !oldpriceItem.getComponentDetail().equalsIgnoreCase(commissionPriceItem.getComponentDetail())) {
					resourcePriceQPService.deleteByContractResourcePrice(oldpriceItem);
				}
			} else {
				// 新PRICE
				commissionPriceItem.setContractResource(resourceItem);
			}
			ContractResourcePrice priceItem = contractresourcePriceService.save(commissionPriceItem);
			for (ResourcePriceQp resourcePriceQp : commissionPriceItem.getResourcePriceQps()) {
				resourcePriceQp.setContractResourcePrice(priceItem);
				resourcePriceQPService.save(resourcePriceQp);
			}
		}

		// 这一步可能没必要，暂且保留
//		refreshCounterPartyResourceBal(resourceItem);

		// 更新当前对手资源的可供量
		if (resourceItem.getCounterpartyResource() != null) {
			refreshCounterPartyResourceBal(resourceItem.getCounterpartyResource());
		}

		// 更新之前对手资源的可供量
		if (counterpartyResource != null) {
			refreshCounterPartyResourceBal(counterpartyResource);
		}

		if (resourceItem.getCounterpartyResource() != null) {
			Item item = itemService.findById(ItemConstants.ITEM_VESSEL_NOMINATION);
			List<ContractShipmentEvent> eventList = contractShipmentEventService
					.findByContractresourceAndEventId(resourceItem.getCounterpartyResource(), item);

			List<ContractShipmentEvent> currenteventList = contractShipmentEventService
					.findByContractresourceAndEventId(resourceItem, item);
			if (eventList.size() > 0 && currenteventList.size() == 0) {
				ContractShipmentEvent contractShipmentEvent = eventList.get(0);
				ContractShipmentEvent event = new ContractShipmentEvent();
				event.setContract(resourceItem.getContract());
				event.setContractresource(resourceItem);
				event.setEventId(contractShipmentEvent.getEventId());
				event.setEventName(contractShipmentEvent.getEventName());
				event.setEventTime(new Date());
				event.setUpdatedTime(new Timestamp(new Date().getTime()));
				event.setUpdatedBy(getCurrentUser());
				event.setVessel(contractShipmentEvent.getVessel());
				event.setDemurrageRate(contractShipmentEvent.getDemurrageRate());
				event.setInsuredAmount(contractShipmentEvent.getInsuredAmount());
				event.setInsuranceCover(contractShipmentEvent.getInsuranceCover());
				event.setUponObl(contractShipmentEvent.getUponObl());
				contractShipmentEventService.save(event);
				
				resourceItem.setShipName(contractShipmentEvent.getVessel().getName());
				if(contractShipmentEvent.getDemurrageRate()!=null)
					resourceItem.setDemurrageRate(contractShipmentEvent.getDemurrageRate().toString());
				contractresourceService.save(resourceItem);
			}
		}
		
		List<ResourceComponent> componentlist = resourceComponentService.findByContractresourceAndComponentValueStage(resourceItem, "Contract Value");
		
		if(componentlist.size() < 2){
			resourceComponentService.initContractParament(resourceItem);
		}else {
			BigDecimal dmtValue = new BigDecimal("0");
	        BigDecimal wmtValue = new BigDecimal("0");
	        BigDecimal waterValue = new BigDecimal("0");
	        
	        String componentValueStage = "Contract Value";
	        
			 
	        PriceIndex WMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_WMT);
	        PriceIndex DMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_DMT);
	        PriceIndex water = priceComponentService.findById(ItemConstants.PRICE_INDEX_Moisture);
	        
	        CommodityTypicalValue waterTypeValue = commodityTypicalValueService.findByCommodityIdAndPriceComponent(resourceItem.getCommodityId(), water);
	        
	        if(waterTypeValue!=null&&waterTypeValue.getStandardValue()!=null) {
	        	waterValue = new BigDecimal(waterTypeValue.getStandardValue());
	        }
	 
	        ResourceComponent contractwmt =  resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(resourceItem, componentValueStage, WMT);
	        ResourceComponent contractdmt =  resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(resourceItem, componentValueStage, DMT);
	        
	        if(contractwmt==null || contractdmt == null) {
				resourceComponentService.initContractParament(resourceItem);
	        }else if((resourceItem.getUint().getName().equals("DMT")&&contractdmt.getValue().compareTo(resourceItem.getQuantity()) !=0 )||
	        		(resourceItem.getUint().getName().equals("WMT")&&contractwmt.getValue().compareTo(resourceItem.getQuantity()) !=0)) {
	        	 
		        // 根据unit确定输入的量是干吨还是湿吨量
		        if (resourceItem.getUint().getName().equals("DMT")) {
		            // 干吨
		            dmtValue = resourceItem.getQuantity();
		            // 反算湿吨
		            wmtValue = dmtValue.multiply(new BigDecimal("100")).divide((new BigDecimal("100").subtract(waterValue)), 3,
		                    RoundingMode.HALF_UP);
		        } else {
		            // 湿吨
		            wmtValue = resourceItem.getQuantity();
		            // 干吨
		            dmtValue = wmtValue.multiply(new BigDecimal("100").subtract(waterValue)).divide(new BigDecimal("100"), 3,
		                    RoundingMode.HALF_UP);
		        }
		        
		        ContractShipmentEvent contractShipEvent = contractShipmentEventService.findByContractAndEventId(
		        		resourceItem.getContract(), ItemEnum.getInstance().CONTRACT_CREATE.getItem());

		        contractdmt.setValue(dmtValue);
		        contractdmt.setMaxValue(dmtValue.multiply(new BigDecimal("100").add(resourceItem.getTolerancePlus()))
		                        .divide(new BigDecimal("100"), 3, RoundingMode.HALF_UP));
		        contractdmt.setMinValue(dmtValue.multiply(new BigDecimal("100").subtract(resourceItem.getToleranceMinus()))
		                        .divide(new BigDecimal("100"), 3, RoundingMode.HALF_UP));
		        resourceComponentService.save(contractdmt);
		 
		        contractwmt.setValue(wmtValue);
		        contractwmt.setMaxValue(wmtValue.multiply(new BigDecimal("100").add(resourceItem.getTolerancePlus()))
		                        .divide(new BigDecimal("100"), 3, RoundingMode.HALF_UP));
		        contractwmt.setMinValue(wmtValue.multiply(new BigDecimal("100").subtract(resourceItem.getToleranceMinus()))
		                        .divide(new BigDecimal("100"), 3, RoundingMode.HALF_UP));
		        resourceComponentService.save(contractwmt);
	        }
	       
	}


		commitAfter();
	}

	private void clearBeforeUpdate(Contractresource oldCounterpartyResource) {
		// 对于出口资源，判断他的进口资源是否发生改变。
		if (resourceItem.getContract().getRoleId().equals(ItemEnum.getInstance().CONTRACT_ROLE_SELLER.getItem())
				&& oldCounterpartyResource != null && (resourceItem.getCounterpartyResource() == null
						|| !resourceItem.getCounterpartyResource().equals(oldCounterpartyResource))) {
			contractresourceService.changeCounterPartyResource(resourceItem);
		}
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	public void initData(Contractresource initResourceItem) {
		this.resourceItem = initResourceItem;
		DecimalFormat df = new DecimalFormat("###,###,##0.000");
		resourceId = resourceItem.getResourceRef();
		if (resourceItem.getContract().getRoleId().getId() == 1) {
			EdidCounterparty.setEnabled(false);
			cancelCounterparty.setEnabled(false);
			CounterParty.setVisible(false);
			EdidCounterparty.setVisible(false);
			CloneCounterparty.setVisible(false);
			CounterpartyResourceValue.setVisible(false);
			cancelCounterparty.setVisible(false);
			// AllcateAmount.setVisible(false);
			// AllcateAmountValue.setVisible(false);
		} else {
			ResourceOrBatch = "Batch Ref.: ";
			EdidCounterparty.setEnabled(true);
			cancelCounterparty.setEnabled(true);
			CounterParty.setVisible(true);
			EdidCounterparty.setVisible(true);
			CloneCounterparty.setVisible(true);
			CounterpartyResourceValue.setVisible(true);
			cancelCounterparty.setVisible(true);
			// AllcateAmount.setVisible(true);
			// AllcateAmountValue.setVisible(true);
		}

		if (resourceItem.getCommodityId() != null) {
			Commodity commodity = commodityService.findById(resourceItem.getCommodityId());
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
		if (resourceItem.getCommodityId() != null) {
			Commodity comm = (Commodity) BrandValue.getValue();
			commodityNameCnValue.setValue(comm.getCnName());
		} else {
			commodityNameCnValue.setValue("");
		}

		QuantityValue.setValue(resourceItem.getQuantity().toPlainString());
		if (resourceItem.getTolerancePlus() != null)
			TolerPlusValue.setValue(resourceItem.getTolerancePlus().toString());
		if (resourceItem.getToleranceMinus() != null)
			TolerMinusValue.setValue(resourceItem.getToleranceMinus().toString());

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
		
		if (resourceItem.getDisportRate() != null)
			disportRateValue.setBigDecimalValue(resourceItem.getDisportRate());

		if (resourceItem.getCounterpartyResource() != null) {
			CounterpartyResourceValue.setValue(resourceItem.getCounterpartyResource().getResourceRef());
		}
		counterpartyResource = resourceItem.getCounterpartyResource();
		
		niTypeValue.setValue(resourceItem.getNiType());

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

		provisionalPriceContainer.addAll(provisionalPriceList);
		provisionalPriceTable.setPageLength(provisionalPriceTable.getItemIds().size());

		Item finalPriceType = new Item();
		finalPriceType.setId(ItemConstants.ITEM_FINAL_PRICE);

		List<ContractResourcePrice> finalPriceList = contractresourcePriceService
				.findByContractResourceAndPriceType(resourceItem, finalPriceType);

		finalPriceContainer.addAll(finalPriceList);

		finalPriceTable.setPageLength(finalPriceTable.getItemIds().size());
		
		Item freightPriceType = ItemEnum.getInstance().FREIGHT_PRICE.getItem();

		List<ContractResourcePrice> freightPriceList = contractresourcePriceService
				.findByContractResourceAndPriceType(resourceItem, freightPriceType);

		freightPriceContainer.addAll(freightPriceList);

		freightPriceTable.setPageLength(freightPriceTable.getItemIds().size());
		
		Item commissionPriceType = ItemEnum.getInstance().COMMISION_PRICE.getItem();

		List<ContractResourcePrice> comissionPriceList = contractresourcePriceService
				.findByContractResourceAndPriceType(resourceItem, commissionPriceType);

		commissionPriceContainer.addAll(comissionPriceList);

		commissionPriceTable.setPageLength(commissionPriceTable.getItemIds().size());
		
		

		// 为修改页面显示时提供数据
		this.resourceItem.addContractResourcePrice(provisionalPriceContainer.getItemIds());
		this.resourceItem.addContractResourcePrice(finalPriceContainer.getItemIds());
		this.resourceItem.addContractResourcePrice(freightPriceContainer.getItemIds());
		this.resourceItem.addContractResourcePrice(commissionPriceContainer.getItemIds());
		
		// 恢复
		this.resourceItem = initResourceItem;
	}

	public void initNewData(Contractresource resourceItem) {
		this.resourceItem = resourceItem;
		resourceId = resourceItem.getContract().getContractId();
		if (resourceItem.getContract().getRoleId().getId() == 1) {
			EdidCounterparty.setEnabled(false);
			cancelCounterparty.setEnabled(false);
			CloneCounterparty.setVisible(false);
			CounterParty.setVisible(false);
			EdidCounterparty.setVisible(false);
			CounterpartyResourceValue.setVisible(false);
			cancelCounterparty.setVisible(false);
			// AllcateAmount.setVisible(false);
			// AllcateAmountValue.setVisible(false);
		} else {
			EdidCounterparty.setEnabled(true);
			cancelCounterparty.setEnabled(true);
			CloneCounterparty.setEnabled(true);
			CounterParty.setVisible(true);
			EdidCounterparty.setVisible(true);
			CounterpartyResourceValue.setVisible(true);
			cancelCounterparty.setVisible(true);
			// AllcateAmount.setVisible(true);
			// AllcateAmountValue.setVisible(true);
			ResourceOrBatch = "Batch Ref.: ";
		}

		TolerPlusValue.setValue(resourceItem.getTolerancePlus().toString());
		TolerMinusValue.setValue(resourceItem.getToleranceMinus().toString());
		ResourceRef.setValue(ResourceOrBatch + resourceItem.getContract().getContractId());
		provisionalPriceTable.setPageLength(provisionalPriceTable.getItemIds().size());
		finalPriceTable.setPageLength(finalPriceTable.getItemIds().size());
		freightPriceTable.setPageLength(freightPriceTable.getItemIds().size());
		commissionPriceTable.setPageLength(commissionPriceTable.getItemIds().size());
		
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
		ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
		view.getMainSheet().refreshCommodity();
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
			logger.debug("5|" + price.getComponentName() + "|" + price.getPriceType().getId());
			if (price.getPriceType().getId() == ItemConstants.ITEM_PROVISIONAL_PRICE) {
				provisionalPriceContainer.addItem(price);
			}
		}

		provisionalPriceTable.setPageLength(provisionalPriceContainer.getItemIds().size());
	}
	
	public void refreshFreightPriceTable(List<ContractResourcePrice> contractResourcePrices) {
		freightPriceContainer.removeAllItems();
		for (ContractResourcePrice price : contractResourcePrices) {
			logger.debug("5|" + price.getComponentName() + "|" + price.getPriceType().getId());
			if (price.getPriceType().getId() == ItemEnum.getInstance().FREIGHT_PRICE.getId()) {
				freightPriceContainer.addItem(price);
			}
		}

		freightPriceTable.setPageLength(freightPriceContainer.getItemIds().size());
	}
	
	public void refreshCommissionPriceTable(List<ContractResourcePrice> contractResourcePrices) {
		commissionPriceContainer.removeAllItems();
		for (ContractResourcePrice price : contractResourcePrices) {
			logger.debug("5|" + price.getComponentName() + "|" + price.getPriceType().getId());
			if (price.getPriceType().getId() == ItemEnum.getInstance().COMMISION_PRICE.getId()) {
				commissionPriceContainer.addItem(price);
			}
		}

		commissionPriceTable.setPageLength(commissionPriceContainer.getItemIds().size());
	}

	// 每次"点×"关闭窗口时，清空价格模版集合，防止下次进来时有值导致不能选
	public void clearList() {
		resourceItem.getContractResourcePrices().clear();
	}

}