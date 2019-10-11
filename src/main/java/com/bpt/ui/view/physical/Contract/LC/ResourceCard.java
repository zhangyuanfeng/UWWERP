package com.bpt.ui.view.physical.Contract.LC;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.StringTokenizer;
import java.util.Vector;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ItemService;
import com.bpt.service.LCResourceService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.ResourceComponentService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.util.FormatUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.bpt.util.calculate.ExpressionCalculateService;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.data.validator.StringLengthValidator;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class ResourceCard extends CustomComponent {
	private Contractresource resource;
	private Letterofcredit lc;
	private ResourceCardRefresh resourceCardRefresh;

	private String uint;
	private BigDecimal moisture;
	private String uintSettlement;

	private Label resourceRefValue;
	private ComboBox provisionalQuantityPeriod;
	private ComboBox provisionalparameterPeriod;

	private Label totalQtyValue;
	private Label balQtyValue;
	private TextField qtyValue;
	private TextField positive;
	private TextField negative;
	private Label moistureValue;
	private TextField ppCalculationValue;
	private TextField priceValue;
	private Label contractRefValue;
	private Label priceUintValue;
	private Label totalamountValue;

	@Autowired
	private ResourceComponentService resourceComponentService;
	@Autowired
	private ContractresourcePriceService contractresourcePriceService;
	@Autowired
	private PriceIndexService priceComponentService;
	@Autowired
	private ExpressionCalculateService expressionCalculateService;
	@Autowired
	private BLResourceMappingService bLResourceMappingService;
	@Autowired
	private LCResourceService lcResourceService;
	@Autowired
	private ItemService itemService;

	private Item provisionalPriceType;
	private List<ContractResourcePrice> provisionaltypicalValueList;

	public ResourceCard() {

	}

	@PostConstruct
	private void init() {
		initUI();
	}

	public void initUI() {
		VerticalLayout cardStyle = new VerticalLayout();
		cardStyle.setWidth("100%");
		cardStyle.addStyleName("erp-card");

		// 头部
		CssLayout cardHeader = new CssLayout();
		cardStyle.addComponent(cardHeader);
		cardHeader.addStyleName("erp-card-header");
		cardHeader.setWidth("100%");

		resourceRefValue = new Label();
		cardHeader.addComponents(resourceRefValue);
		resourceRefValue.addStyleName("erp-fs-14 erp-pull-left");
		resourceRefValue.setWidth("");

		// 头部组件容器
		CssLayout cardHeaderComponentContainer = new CssLayout();
		cardHeaderComponentContainer.addStyleName("erp-pull-right");
		cardHeader.addComponent(cardHeaderComponentContainer);

		CssLayout cppLayout = new CssLayout();
		cardHeaderComponentContainer.addComponent(cppLayout);
		cppLayout.addStyleName("erp-form-group erp-mb-0");
		cppLayout.addStyleName("erp-pull-right");

		provisionalQuantityPeriod = new ComboBox("Choose Quantity Period: ");
		cppLayout.addComponent(provisionalQuantityPeriod);
		provisionalQuantityPeriod.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		provisionalQuantityPeriod.setNullSelectionAllowed(false);

		provisionalparameterPeriod = new ComboBox("Choose Parameter Period: ");
		cppLayout.addComponent(provisionalparameterPeriod);
		provisionalparameterPeriod.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		provisionalparameterPeriod.setNullSelectionAllowed(false);

		// 身体
		CssLayout cardBody = new CssLayout();
		cardStyle.addComponent(cardBody);
		cardStyle.setExpandRatio(cardBody, 1.0f);
		cardBody.addStyleName("erp-card-body erp-p-15 erp-componentAutoHeight");
		cardBody.setWidth("100%");

		VerticalLayout body = new VerticalLayout();
		cardBody.addComponent(body);
		body.addComponent(buildGridLayout());

		// 底部
		CssLayout cardBottom = new CssLayout();
		cardStyle.addComponent(cardBottom);
		cardBottom.addStyleName("erp-card-footer");
		cardBottom.setWidth("100%");

		CssLayout btLayout = new CssLayout();
		cardBottom.addComponent(btLayout);
		btLayout.setWidth("100%");
		btLayout.addStyleName("erp-pull-right");

		ConfirmButton RemoveButton = new ConfirmButton(StringConstants.DELETE, StringConstants.CONFIRM_DELETE);
		btLayout.addComponent(RemoveButton);
		RemoveButton.addStyleName("erp-btn erp-primary");
		RemoveButton.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");
		RemoveButton.addClickListener(e -> {
			resourceCardRefresh.refreshCards(this);
		});

		setCompositionRoot(cardStyle);
		setSizeFull();

		provisionalparameterPeriod.addValueChangeListener(e -> {
			UpdatePirce(provisionalQuantityPeriod, provisionaltypicalValueList, resource, provisionalparameterPeriod,
					provisionalPriceType);
		});

		provisionalQuantityPeriod.addValueChangeListener(e -> {
			UpdatePirce(provisionalQuantityPeriod, provisionaltypicalValueList, resource, provisionalparameterPeriod,
					provisionalPriceType);
		});
	}

	private GridLayout buildGridLayout() {
		Label totalQty = new Label(StringConstants.Total_Quantity);
		// totalQty.addStyleName("erp-control-label");
		totalQtyValue = new Label();
		// totalQtyValue.addStyleName("erp-form-control");

		Label balQty = new Label(StringConstants.BAL_Quantity);
		// balQty.addStyleName("erp-control-label");
		balQtyValue = new Label();
		// balQtyValue.addStyleName("erp-form-control");

		Label qty = new Label(StringConstants.QUANTITY);
		// qty.addStyleName("erp-control-label");
		HorizontalLayout quantityLayout = new HorizontalLayout();
		// quantityLayout.setWidth("100%");

		qtyValue = new TextField();
		quantityLayout.addComponent(qtyValue);
		qtyValue.setId("quantity");
		qtyValue.setRequired(true);
		qtyValue.setRequiredError("Quantity can not be null.");
		qtyValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,8})?$",
				"Quantity must be a decimal up to eight places precision"));

		Label plus = new Label("+");
		quantityLayout.addComponent(plus);
		quantityLayout.setComponentAlignment(plus, Alignment.MIDDLE_RIGHT);

		positive = new TextField();
		quantityLayout.addComponent(positive);
		positive.setId("positive");
		positive.setWidth("60px");
		positive.setRequired(true);
		positive.setRequiredError("Quantity Positive Tolerance can not be null.");
		positive.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,2})?$",
				"Quantity Positive Tolerance must be a decimal up to two places precision"));

		Label symbol = new Label("% / -");
		quantityLayout.addComponent(symbol);
		quantityLayout.setComponentAlignment(symbol, Alignment.MIDDLE_CENTER);

		negative = new TextField();
		quantityLayout.addComponent(negative);
		negative.setId("negative");
		negative.setWidth("60px");
		negative.setRequired(true);
		negative.setRequiredError("Quantity Negative Tolerance can not be null.");
		negative.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,2})?$",
				"Quantity Negative Tolerance must be a decimal up to two places precision"));

		Label percent = new Label("%");
		quantityLayout.addComponent(percent);
		quantityLayout.setComponentAlignment(percent, Alignment.MIDDLE_LEFT);

		Label ppCalculation = new Label(StringConstants.Provisional_Price_Remark);
		ppCalculationValue = new TextField();
		ppCalculationValue.setRequired(true);
		ppCalculationValue.setRequiredError("Provisional Price Remark can not be null.");
		ppCalculationValue.addValidator(
				new StringLengthValidator("Provisional Price Remark must be 1-250 characters.", 1, 250, false));

		Label moistureLabel = new Label(StringConstants.WATER);
		moistureValue = new Label();

		Label price = new Label(StringConstants.Provisional_Price);
		priceValue = new TextField();
		priceValue.setRequired(true);
		priceValue.setRequiredError("Provisional Price can not be null.");
		priceValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,8})?$",
				"Provisional Price must be a decimal up to eight places precision"));

		Label contractRef = new Label(StringConstants.CONTRACT_REFERENCE);
		contractRefValue = new Label();

		Label priceUint = new Label(StringConstants.Uint_Settlement);
		priceUintValue = new Label();

		Label totalamount = new Label(StringConstants.Total_Amount);
		totalamountValue = new Label();

		priceValue.addValueChangeListener(e -> {
			try {
				priceValue.validate();

				if (!StringUtils.isTrimEmpty(qtyValue.getValue()) && !StringUtils.isTrimEmpty(priceValue.getValue())
						&& moisture != null) {
					if ((qtyValue.getValue().matches("^[-+]?[0-9]+(.\\d{0,8})?"))) {
						BigDecimal newtotalAmount = CountAmount(new BigDecimal(priceValue.getValue()),
								new BigDecimal(qtyValue.getValue()), uintSettlement);
						totalamountValue.setValue(FormatUtil.formatBigDecimal(newtotalAmount));
					} else {
						NotificationUtil.error("Quantity must be a decimal up to eight places precision");
						return;
					}
				}

			} catch (InvalidValueException e2) {
				NotificationUtil.error(e2.getMessage());
				priceValue.setValidationVisible(true);

				return;
			}
		});

		qtyValue.addValueChangeListener(e -> {
			try {
				qtyValue.validate();

				if (!StringUtils.isTrimEmpty(priceValue.getValue()) && !StringUtils.isTrimEmpty(qtyValue.getValue())
						&& moisture != null) {
					if ((priceValue.getValue().matches("^[-+]?[0-9]+(.\\d{0,8})?"))) {

						BigDecimal newtotalAmount = CountAmount(new BigDecimal(priceValue.getValue()),
								new BigDecimal(qtyValue.getValue()), uintSettlement);
						totalamountValue.setValue(FormatUtil.formatBigDecimal(newtotalAmount));

					} else {
						NotificationUtil.error("Provisional Price must be a decimal up to eight places precision");
						return;
					}
				}
			} catch (InvalidValueException e2) {
				NotificationUtil.show(e2.getMessage());
				qtyValue.setValidationVisible(true);
			}
		});

		positive.addValueChangeListener(e -> {
			try {
				positive.validate();

			} catch (InvalidValueException e2) {
				NotificationUtil.show(e2.getMessage());
				positive.setValidationVisible(true);
			}
		});

		negative.addValueChangeListener(e -> {
			try {
				negative.validate();

			} catch (InvalidValueException e2) {
				NotificationUtil.show(e2.getMessage());
				negative.setValidationVisible(true);
			}
		});

		ppCalculationValue.addValueChangeListener(e -> {
			try {
				ppCalculationValue.validate();

			} catch (InvalidValueException e2) {
				NotificationUtil.show(e2.getMessage());
				ppCalculationValue.setValidationVisible(true);
			}
		});

		GridLayout gridLayout = new GridLayout(6, 3);
		gridLayout.addStyleName("erp-form");
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");

		gridLayout.setColumnExpandRatio(0, 1.5f);
		gridLayout.setColumnExpandRatio(1, 1.5f);
		gridLayout.setColumnExpandRatio(2, 1.5f);
		gridLayout.setColumnExpandRatio(3, 2.0f);
		gridLayout.setColumnExpandRatio(4, 1.5f);
		gridLayout.setColumnExpandRatio(5, 2.0f);

		gridLayout.addComponent(totalQty, 0, 0);
		gridLayout.addComponent(totalQtyValue, 1, 0);

		gridLayout.addComponent(balQty, 2, 0);
		gridLayout.addComponent(balQtyValue, 3, 0);

		gridLayout.addComponent(qty, 4, 0);
		gridLayout.addComponent(quantityLayout, 5, 0);

		gridLayout.addComponent(ppCalculation, 0, 1);
		gridLayout.addComponent(ppCalculationValue, 1, 1);

		gridLayout.addComponent(moistureLabel, 2, 1);
		gridLayout.addComponent(moistureValue, 3, 1);

		gridLayout.addComponent(price, 4, 1);
		gridLayout.addComponent(priceValue, 5, 1);

		gridLayout.addComponent(contractRef, 0, 2);
		gridLayout.addComponent(contractRefValue, 1, 2);

		gridLayout.addComponent(priceUint, 2, 2);
		gridLayout.addComponent(priceUintValue, 3, 2);

		gridLayout.addComponent(totalamount, 4, 2);
		gridLayout.addComponent(totalamountValue, 5, 2);

		return gridLayout;
	}

	public void init(LcResourceMapping lcResourceMapping, ResourceCardRefresh resourceCardRefresh) {
		this.resource = lcResourceMapping.getResource();
		this.lc = lcResourceMapping.getLetterofcredit();
		this.resourceCardRefresh = resourceCardRefresh;

		this.uint = "WMT";
		if (resource.getUint() != null && resource.getUint().getName().startsWith("DMT"))
			this.uint = "DMT";

		this.uintSettlement = "WMT";
		if (resource.getPriceUint() != null && resource.getPriceUint().getName().startsWith("DMT")) {
			this.uintSettlement = "DMT";
		}

		resourceRefValue.setValue("Resource Ref.: " + resource.getResourceRef());

		provisionalPriceType = new Item();
		provisionalPriceType.setId(ItemConstants.ITEM_PROVISIONAL_PRICE);

		provisionaltypicalValueList = contractresourcePriceService.findByContractResourceAndPriceType(resource,
				provisionalPriceType);

		provisionalQuantityPeriod.removeAllItems();
		provisionalQuantityPeriod.removeAllItems();

		List<String> ComponentNamelist = resourceComponentService.QueryDistinctComponetNameByContractresource(resource);

		Map<String, String> nameMap = new HashMap<String, String>();
		nameMap.put("Contract Value", "Contract Value");

		if (!ObjectUtils.isEmpty(ComponentNamelist)) {
			for (String componentName : ComponentNamelist) {
				if (StringUtils.isTrimEmpty(componentName)) {
					continue;
				}

				StringTokenizer st = new StringTokenizer(componentName, "|");
				Vector<String> elements = new Vector<>();
				while (st.hasMoreElements()) {
					elements.addElement(st.nextToken().trim());
				}

				String tmp = "Contract Value";

				if (elements.size() >= 3) {
					String flag = (String) elements.get(1);
					if (flag.equals("Load")) {
						tmp = "Load";
					}

					// if(flag.equals("Disport")){
					// tmp = "Disport";
					// }
				}

				if (nameMap.containsKey(tmp)) {
					continue;
				} else {
					nameMap.put(tmp, componentName);
				}
			}
		}

		Iterator<Entry<String, String>> iterator = nameMap.entrySet().iterator();
		while (iterator.hasNext()) {
			Entry<String, String> entry = iterator.next();

			provisionalQuantityPeriod.addItem(entry.getValue());
			provisionalQuantityPeriod.setItemCaption(entry.getValue(), entry.getKey());

			provisionalparameterPeriod.addItem(entry.getValue());
			provisionalparameterPeriod.setItemCaption(entry.getValue(), entry.getKey());
		}

		DecimalFormat qtyFormat = new DecimalFormat("############0.000");
		DecimalFormat format = new DecimalFormat("############0.00");
		DecimalFormat priceFormat = new DecimalFormat("############0.00000000");

		if (lcResourceMapping == null || lcResourceMapping.getAmount() == null) {
			provisionalQuantityPeriod.select("Contract Value");
			provisionalparameterPeriod.select("Contract Value");
			qtyValue.setValue(balQtyValue.getValue());

			BigDecimal tolerancePlus = resource.getTolerancePlus() == null ? new BigDecimal("0")
					: resource.getTolerancePlus();
			positive.setValue(format.format(tolerancePlus));
			BigDecimal toleranceMinus = resource.getToleranceMinus() == null ? new BigDecimal("0")
					: resource.getToleranceMinus();
			negative.setValue(format.format(toleranceMinus));

			BigDecimal price = new BigDecimal(priceValue.getValue());
			BigDecimal bal = new BigDecimal(qtyValue.getValue());
			BigDecimal totalamount = CountAmount(price, bal, uintSettlement);
			totalamountValue.setValue(format.format(totalamount));
		} else {
			ppCalculationValue.setValue(lcResourceMapping.getProvisionalPriceCalculation());
			priceValue.setValue(lcResourceMapping.getAmount().toString());
			qtyValue.setValue(lcResourceMapping.getQunatity().toString());
			positive.setValue(lcResourceMapping.getPositiveTolerance().toString());
			negative.setValue(lcResourceMapping.getNegativeTolerance().toString());
			if (lcResourceMapping.getProvisionalPrice() != null) {
				totalamountValue.setValue(lcResourceMapping.getProvisionalPrice().toString());
			} else {
				totalamountValue.setValue("");
			}
			if (lcResourceMapping.getMoisture() != null) {
				moistureValue.setValue(lcResourceMapping.getMoisture().toString());
			} else {
				moistureValue.setValue("");
			}
		}

		contractRefValue.setValue(resource.getContract().getContractId());
		priceUintValue.setValue(uintSettlement);

	}

	public void initEdit(LcResourceMapping lcResourceMapping, ResourceCardRefresh resourceCardRefresh) {
		this.resource = lcResourceMapping.getResource();
		this.lc = lcResourceMapping.getLetterofcredit();
		this.resourceCardRefresh = resourceCardRefresh;

		this.uint = "WMT";
		if (resource.getUint() != null && resource.getUint().getName().startsWith("DMT"))
			this.uint = "DMT";

		this.uintSettlement = "WMT";
		if (resource.getPriceUint() != null && resource.getPriceUint().getName().startsWith("DMT")) {
			this.uintSettlement = "DMT";
		}

		resourceRefValue.setValue("Resource Ref.: " + resource.getResourceRef());

		provisionalPriceType = new Item();
		provisionalPriceType.setId(ItemConstants.ITEM_PROVISIONAL_PRICE);

		provisionaltypicalValueList = contractresourcePriceService.findByContractResourceAndPriceType(resource,
				provisionalPriceType);

		provisionalQuantityPeriod.removeAllItems();
		provisionalQuantityPeriod.removeAllItems();

		List<String> ComponentNamelist = resourceComponentService.QueryDistinctComponetNameByContractresource(resource);

		Map<String, String> nameMap = new HashMap<String, String>();
		nameMap.put("Contract Value", "Contract Value");

		if (!ObjectUtils.isEmpty(ComponentNamelist)) {
			for (String componentName : ComponentNamelist) {
				if (StringUtils.isTrimEmpty(componentName)) {
					continue;
				}

				StringTokenizer st = new StringTokenizer(componentName, "|");
				Vector<String> elements = new Vector<>();
				while (st.hasMoreElements()) {
					elements.addElement(st.nextToken().trim());
				}

				String tmp = "Contract Value";

				if (elements.size() >= 3) {
					String flag = (String) elements.get(1);
					if (flag.equals("Load")) {
						tmp = "Load";
					}

					// if(flag.equals("Disport")){
					// tmp = "Disport";
					// }
				}

				if (nameMap.containsKey(tmp)) {
					continue;
				} else {
					nameMap.put(tmp, componentName);
				}
			}
		}

		Iterator<Entry<String, String>> iterator = nameMap.entrySet().iterator();
		while (iterator.hasNext()) {
			Entry<String, String> entry = iterator.next();

			provisionalQuantityPeriod.addItem(entry.getValue());
			provisionalQuantityPeriod.setItemCaption(entry.getValue(), entry.getKey());

			provisionalparameterPeriod.addItem(entry.getValue());
			provisionalparameterPeriod.setItemCaption(entry.getValue(), entry.getKey());
		}

		DecimalFormat qtyFormat = new DecimalFormat("############0.000");
		DecimalFormat format = new DecimalFormat("############0.00");
		DecimalFormat priceFormat = new DecimalFormat("############0.00000");

		BigDecimal totalQty = resource.getQuantity() == null ? new BigDecimal("0") : resource.getQuantity();
		totalQtyValue.setValue(qtyFormat.format(totalQty));

		Item stausBank = itemService.findById(ItemConstants.ITEM_LC_BANK_REJECT);
		Item stausCancel = itemService.findById(ItemConstants.ITEM_LC_BANK_Cancel);

		List<Item> status = new Vector<>();
		status.add(stausBank);
		status.add(stausCancel);

		BigDecimal used = new BigDecimal("0");
		if (lc != null) {
			used = lcResourceService.findTotalAmountByLCAndResourceAndLC(status, resource, lc);
		} else {
			used = lcResourceService.findTotalAmountByLCAndResource(status, resource);
		}

		BigDecimal bal = totalQty;
		if (used != null)
			bal = bal.subtract(used);

		balQtyValue.setValue(qtyFormat.format(bal));

		// qtyValue.setValue(balQtyValue.getValue());
		qtyValue.setValue(lcResourceMapping.getQunatity().toString());

		/*
		 * if(lcResourceMapping.getQunatity()!=null &&
		 * !lcResourceMapping.equals("")){
		 * qtyValue.setValue(lcResourceMapping.getQunatity().toString()); }
		 */

		positive.setValue(format.format(lcResourceMapping.getPositiveTolerance()));

		negative.setValue(format.format(lcResourceMapping.getNegativeTolerance()));

		if (lcResourceMapping.getProvisionalPriceCalculation() != null)
			ppCalculationValue.setValue(lcResourceMapping.getProvisionalPriceCalculation());

		BigDecimal m = lcResourceMapping.getMoisture() == null ? new BigDecimal("0") : lcResourceMapping.getMoisture();
		moisture = m;

		moistureValue.setValue(priceFormat.format(m));

		BigDecimal p = lcResourceMapping.getProvisionalPrice() == null ? new BigDecimal("0")
				: lcResourceMapping.getProvisionalPrice();
		priceValue.setValue(priceFormat.format(p));

		contractRefValue.setValue(resource.getContract().getContractId());

		priceUintValue.setValue(uintSettlement);

		BigDecimal amount = lcResourceMapping.getAmount() == null ? new BigDecimal("0") : lcResourceMapping.getAmount();
		totalamountValue.setValue(format.format(amount));
	}

	private void UpdatePirce(ComboBox provisionalQuantityPeriod, List<ContractResourcePrice> contractResourcePrices,
			Contractresource resourceItem, ComboBox provisionalparameterPeriod, Item priceType) {
		if (provisionalQuantityPeriod.getValue() == null || provisionalparameterPeriod.getValue() == null) {
			return;
		}

		DecimalFormat qtyFormat = new DecimalFormat("############0.000");
		DecimalFormat format = new DecimalFormat("############0.00");
		DecimalFormat priceFormat = new DecimalFormat("############0.00000");

		PriceIndex moistureIndex = priceComponentService.findByComponentCode("Moisture");
		ResourceComponent moistureComponent = resourceComponentService
				.findByContractresourceAndComponentNameAndPriceComponent(resource,
						(String) provisionalparameterPeriod.getValue(), moistureIndex);
		
		//获取水份
		moisture = new BigDecimal(0);
		if (moistureComponent != null && moistureComponent.getValue() != null)
			moisture = moistureComponent.getValue();

		moistureValue.setValue(priceFormat.format(moisture));

		BigDecimal totalValue = new BigDecimal("0");
		BigDecimal totalQty = new BigDecimal("0");
		BigDecimal unitPrice = new BigDecimal("0");

		//获取非水份
		BigDecimal noMoisture = new BigDecimal("100");
		if (moisture.compareTo(new BigDecimal(0)) > 0)
			noMoisture = new BigDecimal(100).subtract(moisture);
		
		BigDecimal WMTamount = new BigDecimal(0);
		BigDecimal DMTamount = new BigDecimal(0);

		//获取湿吨，界面上显示的也是湿吨
		PriceIndex priceIndex = priceComponentService.findByComponentCode("WMT");
		ResourceComponent resourceComponent = resourceComponentService
				.findByContractresourceAndComponentNameAndPriceComponent(resourceItem,
						(String) provisionalQuantityPeriod.getValue(), priceIndex);

//		if (resourceComponent != null) {
//			WMTamount = resourceComponent.getValue();
//		}
//
//		if (uint.startsWith("WMT")) {
			if (!provisionalQuantityPeriod.getValue().equals("Contract Value")) {
				BigDecimal totalBLQty = bLResourceMappingService.getLoadTotalQty(resourceItem);
				WMTamount = (totalBLQty == null ? new BigDecimal("0") : totalBLQty);
			}else{
				WMTamount = resourceItem.getQuantity();
			}
//		}

		//获取干吨
		DMTamount = noMoisture.multiply(WMTamount).divide(new BigDecimal(100), 5, BigDecimal.ROUND_HALF_UP);
		
		if (!ObjectUtils.isEmpty(contractResourcePrices)) {
			for (ContractResourcePrice contractResourcePrice : contractResourcePrices) {
				String componentName = StringUtils.ObjectToString(contractResourcePrice.getComponentName());
				String uomType = contractResourcePrice.getUomType() == null ? ""
						: contractResourcePrice.getUomType().getName();
				Integer precision = contractResourcePrice.getPrecision() == null ? 0
						: contractResourcePrice.getPrecision();
				//价格公式通过计算产生的单价
				BigDecimal unitValue = expressionCalculateService.getPrice(contractResourcePrice,
						provisionalparameterPeriod.getValue().toString()).getValue();

				BigDecimal price = new BigDecimal(0);
				if (unitValue != null)
					price = unitValue.setScale(precision, BigDecimal.ROUND_HALF_UP);

				BigDecimal amount = new BigDecimal(0);
				BigDecimal totalamount = new BigDecimal(0);
				BigDecimal unit = new BigDecimal(1);
				if (contractResourcePrice.getUomType().getName().equals("Total")) {
					amount = new BigDecimal(1);
				} else {
					if (resourceComponent != null) {
						if (uomType.startsWith("WMT")) {
							amount = WMTamount;
						} else if (uomType.startsWith("BL")) {
							amount = bLResourceMappingService.getLoadTotalQty(resourceItem);
							if (amount==null||amount.compareTo(new BigDecimal("0")) <= 0) {
								ResourceComponent resourceContractComponent = resourceComponentService
										.findByContractresourceAndComponentNameAndPriceComponent(resourceItem,
												"Contract Value", priceIndex);
								amount = resourceContractComponent.getValue();
							}
						} else {
							amount = DMTamount;
						}
					}

					// DMTU or WMTU
					if (uomType.length() == 4) {
						PriceIndex unitIndex = priceComponentService.findByComponentCode("Fe");
						ResourceComponent unitComponent = null;
						if (unitIndex != null)
							unitComponent = resourceComponentService
									.findByContractresourceAndComponentNameAndPriceComponent(
											contractResourcePrice.getContractResource(), "Contract Value", unitIndex);

						if (unitComponent != null && unitComponent.getValue() != null) {
							unit = unitComponent.getValue();
						}
					}
				}

				totalamount = price.multiply(amount).multiply(unit).setScale(precision, BigDecimal.ROUND_HALF_UP);

				totalValue = totalValue.add(totalamount);
			}
		}
		totalamountValue.setValue(format.format(totalValue));
		
		if (totalValue != null) {
			if (uintSettlement.equals("DMT")) {
				if (DMTamount.compareTo(new BigDecimal(0)) > 0)
					unitPrice = totalValue.divide(DMTamount, 8, BigDecimal.ROUND_HALF_UP);
			} else {
				if (WMTamount.compareTo(new BigDecimal(0)) > 0)
					unitPrice = totalValue.divide(WMTamount, 8, BigDecimal.ROUND_HALF_UP);
			}
		}
		priceValue.setValue(FormatUtil.formatBigDecimalForNumber(unitPrice));

//		if (uint.startsWith("DMT"))
//			totalQtyValue.setValue(qtyFormat.format(DMTamount));
//		else
			totalQtyValue.setValue(qtyFormat.format(WMTamount));

		if (new BigDecimal(totalQtyValue.getValue()).compareTo(new BigDecimal("0")) == 0) {
			totalQty = resourceItem.getQuantity() == null ? new BigDecimal(0) : resourceItem.getQuantity();
			totalQtyValue.setValue(qtyFormat.format(totalQty));
		}

		Item stausBank = itemService.findById(ItemConstants.ITEM_LC_BANK_REJECT);
		Item stausCancel = itemService.findById(ItemConstants.ITEM_LC_BANK_Cancel);

		List<Item> status = new Vector<>();
		status.add(stausBank);
		status.add(stausCancel);

		BigDecimal bal = WMTamount;
//		if (uint.startsWith("DMT"))
//			bal = DMTamount;

		if (bal.compareTo(new BigDecimal(0)) == 0) {
			bal = new BigDecimal(totalQtyValue.getValue());
		}

		BigDecimal used = new BigDecimal(0);
		if (lc != null) {
			used = lcResourceService.findTotalAmountByLCAndResourceAndLC(status, resource, lc);
		} else {
			used = lcResourceService.findTotalAmountByLCAndResource(status, resource);
		}
		if (used != null)
			bal = bal.subtract(used);

		balQtyValue.setValue(qtyFormat.format(bal));
	}

	private BigDecimal CountAmount(BigDecimal price, BigDecimal qty, String uintSettlement) {
		BigDecimal amount = price.multiply(qty).setScale(2, BigDecimal.ROUND_HALF_UP);

		if (StringUtils.isTrimEmpty(uintSettlement) || StringUtils.isTrimEmpty(uint))
			return amount;

		BigDecimal moistureTmp = new BigDecimal(100);

		if (moisture.compareTo(new BigDecimal(0)) > 0)
			moistureTmp = new BigDecimal(100).subtract(moisture);

		if (uintSettlement.equals("DMT")) {
			// qty 转DWT 计算
			amount = price.multiply(qty).multiply(moistureTmp).divide(new BigDecimal(100), 2, BigDecimal.ROUND_HALF_UP);
		}

		return amount;
	}

	public Contractresource getResource() {
		return resource;
	}

	public void setResource(Contractresource resource) {
		this.resource = resource;
	}

	public boolean checkCard() {
		try {
			qtyValue.validate();
			positive.validate();
			negative.validate();
			priceValue.validate();
			ppCalculationValue.validate();

		} catch (InvalidValueException e2) {
			NotificationUtil.error(e2.getMessage());
			qtyValue.setValidationVisible(true);
			priceValue.setValidationVisible(true);
			positive.setValidationVisible(true);
			negative.setValidationVisible(true);
			ppCalculationValue.setValidationVisible(true);

			return false;
		}

		return true;
	}

	public LcResourceMapping getLcResourceMapping() {
		LcResourceMapping LCDetail = new LcResourceMapping();

		LCDetail.setProvisionalPrice(new BigDecimal(priceValue.getValue().replace(",", "")));
		LCDetail.setMoisture(new BigDecimal(moistureValue.getValue().replace(",", "")));
		LCDetail.setQunatity(new BigDecimal(qtyValue.getValue().replace(",", "")));
		LCDetail.setPositiveTolerance(new BigDecimal(positive.getValue().replace(",", "")));
		LCDetail.setNegativeTolerance(new BigDecimal(negative.getValue().replace(",", "")));
		LCDetail.setResource(resource);
		LCDetail.setProvisionalPriceCalculation(ppCalculationValue.getValue());

		LCDetail.setAmount(new BigDecimal(totalamountValue.getValue().replace(",", "")));

		return LCDetail;
	}
}
