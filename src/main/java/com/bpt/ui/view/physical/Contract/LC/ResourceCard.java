package com.bpt.ui.view.physical.Contract.LC;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.PostConstruct;

import java.util.StringTokenizer;
import java.util.Vector;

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
import com.bpt.service.PriceComponentService;
import com.bpt.service.ResourceComponentService;
import com.bpt.ui.component.MessageBox;
import com.bpt.util.NotificationUtil;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.bpt.util.calculate.ExpressionCalculateService;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class ResourceCard extends CustomComponent {
	private Contractresource resource;
	private ResourceCardRefresh resourceCardRefresh;
	
	private Label resourceRefValue;
	private ComboBox provisionalQuantityPeriod;
	private ComboBox provisionalparameterPeriod;
	
	private Label totalQtyValue;
	private Label balQtyValue;
	private TextField qtyValue;
	private TextField positive;
	private TextField negative;
	private Label provisionalqtyValue;
	private TextField ppCalculationValue;
	private TextField priceValue;
	private Label provisionalunitValue;
	private Label contractRefValue;
	private Label priceUintValue;
	private Label totalamountValue;
	private Label provisionalamountValue;
	
	@Autowired
	private ResourceComponentService resourceComponentService;
	@Autowired
	private ContractresourcePriceService contractresourcePriceService;
	@Autowired
	private PriceComponentService priceComponentService;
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

		Button RemoveButton = new Button("Remove");
		btLayout.addComponent(RemoveButton);
		RemoveButton.addStyleName("erp-btn erp-primary");
		RemoveButton.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");
		RemoveButton.addClickListener(e -> {
			// 调用删除提示
			UI.getCurrent().addWindow(buildCommitMessageBox());
		});
		
		setCompositionRoot(cardStyle);
		setSizeFull();
		
		provisionalparameterPeriod.addValueChangeListener(e -> {
			UpdatePirce(provisionalQuantityPeriod, provisionaltypicalValueList,
					resource, provisionalparameterPeriod, provisionalamountValue,
					priceValue, provisionalPriceType, provisionalqtyValue);
		});

		provisionalQuantityPeriod.addValueChangeListener(e -> {
			UpdatePirce(provisionalQuantityPeriod, provisionaltypicalValueList,
					resource, provisionalparameterPeriod, provisionalamountValue,
					priceValue, provisionalPriceType, provisionalqtyValue);
		});
	}
	
	private GridLayout buildGridLayout() {
		Label totalQty = new Label("Total Quantity : ");
//		totalQty.addStyleName("erp-control-label");
		totalQtyValue = new Label();
//		totalQtyValue.addStyleName("erp-form-control");
		
		Label balQty = new Label("Balance Quantity : ");
//		balQty.addStyleName("erp-control-label");
		balQtyValue = new Label();
//		balQtyValue.addStyleName("erp-form-control");
		
		Label qty = new Label("Quantity : ");
//		qty.addStyleName("erp-control-label");
		HorizontalLayout quantityLayout = new HorizontalLayout();
//		quantityLayout.setWidth("100%");
		
		qtyValue = new TextField();
		quantityLayout.addComponent(qtyValue);
		qtyValue.setId("quantity");
		qtyValue.setRequired(true);
		qtyValue.setRequiredError("Quantity can not be null.");
		qtyValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,5})?$", "Quantity must be a decimal up to five places precision"));

		Label plus = new Label("+");
		quantityLayout.addComponent(plus);
		quantityLayout.setComponentAlignment(plus, Alignment.MIDDLE_RIGHT);

		positive = new TextField();
		quantityLayout.addComponent(positive);
		positive.setId("positive");
		positive.setWidth("60px");
		positive.setRequired(true);
		positive.setRequiredError("Quantity Positive Tolerance can not be null.");
		positive.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,2})?$", "Quantity Positive Tolerance must be a decimal up to two places precision"));
		
		Label symbol = new Label("% / -");
		quantityLayout.addComponent(symbol);
		quantityLayout.setComponentAlignment(symbol, Alignment.MIDDLE_CENTER);

		negative = new TextField();
		quantityLayout.addComponent(negative);
		negative.setId("negative");
		negative.setWidth("60px");
		negative.setRequired(true);
		negative.setRequiredError("Quantity Negative Tolerance can not be null.");
		negative.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,2})?$", "Quantity Negative Tolerance must be a decimal up to two places precision"));

		Label percent = new Label("%");
		quantityLayout.addComponent(percent);
		quantityLayout.setComponentAlignment(percent, Alignment.MIDDLE_LEFT);
		
		Label provisionalqty = new Label("Reference Quantity (WMT) : ");
//		provisionalqty.addStyleName("erp-control-label");
		provisionalqtyValue = new Label();
//		provisionalqtyValue.addStyleName("erp-form-control");
		
		Label ppCalculation = new Label("Provisional Price Remark : ");
//		ppCalculation.addStyleName("erp-control-label");
		ppCalculation.setWidthUndefined();
		HorizontalLayout ppCalculationLayout = new HorizontalLayout();
//		ppCalculationLayout.setWidth("100%");
		
		ppCalculationValue = new TextField();
		ppCalculationLayout.addComponent(ppCalculationValue);
		ppCalculationValue.setRequired(true);
		ppCalculationValue.setRequiredError("Provisional Price Remark can not be null.");
		ppCalculationValue.addValidator(new StringLengthValidator("Provisional Price Remark must be 1-250 characters.", 1, 250, false));

		Label price = new Label("Provisional Price : ");
//		price.addStyleName("erp-control-label");
		HorizontalLayout priceLayout = new HorizontalLayout();
//		priceLayout.setWidth("100%");
		
		priceValue = new TextField();
		priceLayout.addComponent(priceValue);
		priceValue.setRequired(true);
		priceValue.setRequiredError("Provisional Price can not be null.");
		priceValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,5})?$", "Provisional Price must be a decimal up to five places precision"));

		Label provisionalunit = new Label("Reference Price : ");
//		provisionalunit.addStyleName("erp-control-label");
		provisionalunitValue = new Label();
//		provisionalunitValue.addStyleName("erp-form-control");
		
		Label contractRef = new Label("Contract Ref. : ");
//		contractRef.addStyleName("erp-control-label");
		contractRefValue = new Label();
//		contractRefValue.addStyleName("erp-form-control");
		
		Label priceUint = new Label("Uint Settlement : ");
//		priceUint.addStyleName("erp-control-label");
		priceUintValue = new Label();
//		priceUintValue.addStyleName("erp-form-control");
		
		Label totalamount = new Label("Total Amount : ");
//		totalamount.addStyleName("erp-control-label");
		totalamountValue = new Label();
//		totalamountValue.addStyleName("erp-form-control");
		
		Label provisionalamount = new Label("Reference Amount : ");
//		provisionalamount.addStyleName("erp-control-label");
		provisionalamountValue = new Label();
//		provisionalamountValue.addStyleName("erp-form-control");
		
		DecimalFormat qtyFormat = new DecimalFormat("############0.000");
		DecimalFormat format = new DecimalFormat("############0.00");
		DecimalFormat priceFormat = new DecimalFormat("############0.00000");
		
		priceValue.addValueChangeListener(e -> {
	        try {
				priceValue.validate();
	        	
	        	if (!StringUtils.isTrimEmpty(qtyValue.getValue()) && !StringUtils.isTrimEmpty(priceValue.getValue())) {
					if((qtyValue.getValue().matches("^[-+]?[0-9]+(.\\d{0,5})?"))){
						BigDecimal priceTmp = new BigDecimal(priceValue.getValue());
						Double newtotalAmount = priceTmp.multiply(new BigDecimal(qtyValue.getValue()))
								.setScale(3, BigDecimal.ROUND_HALF_UP).doubleValue();
						totalamountValue.setValue(qtyFormat.format(newtotalAmount));
					} else {
						NotificationUtil.error("Quantity must be a decimal up to five places precision");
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
				
				if (!StringUtils.isTrimEmpty(priceValue.getValue()) && !StringUtils.isTrimEmpty(qtyValue.getValue())) {
					if((priceValue.getValue().matches("^[-+]?[0-9]+(.\\d{0,5})?"))){
						BigDecimal priceTmp = new BigDecimal(priceValue.getValue());
						Double newtotalAmount = priceTmp.multiply(new BigDecimal(qtyValue.getValue()))
								.setScale(3, BigDecimal.ROUND_HALF_UP).doubleValue();
						totalamountValue.setValue(qtyFormat.format(newtotalAmount));
					} else {
						NotificationUtil.error("Provisional Price must be a decimal up to five places precision");
						return;
					}
				}
			} catch (InvalidValueException e2) {
				Notification.show(e2.getMessage());
				qtyValue.setValidationVisible(true);
			}
		});

		positive.addValueChangeListener(e -> {
			try {
				positive.validate();

			} catch (InvalidValueException e2) {
				Notification.show(e2.getMessage());
				positive.setValidationVisible(true);
			}
		});

		negative.addValueChangeListener(e -> {
			try {
				negative.validate();

			} catch (InvalidValueException e2) {
				Notification.show(e2.getMessage());
				negative.setValidationVisible(true);
			}
		});

		ppCalculationValue.addValueChangeListener(e -> {
			try {
				ppCalculationValue.validate();

			} catch (InvalidValueException e2) {
				Notification.show(e2.getMessage());
				ppCalculationValue.setValidationVisible(true);
			}
		});
		
		GridLayout gridLayout = new GridLayout(6, 3);
		gridLayout.addStyleName("erp-form");
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");
		
		gridLayout.setColumnExpandRatio(0, 1.0f);
		gridLayout.setColumnExpandRatio(1, 2.0f);
		gridLayout.setColumnExpandRatio(2, 1.5f);
		gridLayout.setColumnExpandRatio(3, 2.0f);
		gridLayout.setColumnExpandRatio(4, 1.5f);
		gridLayout.setColumnExpandRatio(5, 2.0f);
		
		gridLayout.addComponent(totalQty, 0, 0);
		gridLayout.addComponent(totalQtyValue, 1,0);
		
		gridLayout.addComponent(balQty, 2, 0);
		gridLayout.addComponent(balQtyValue, 3, 0);
		
		gridLayout.addComponent(qty, 4, 0);
		gridLayout.addComponent(quantityLayout, 5, 0);
		
//		gridLayout.addComponent(provisionalqty, 0, 1);
//		gridLayout.addComponent(provisionalqtyValue, 1, 1);
		
		gridLayout.addComponent(ppCalculation, 0, 1);
//		gridLayout.addComponent(ppCalculationLayout, 1, 1);
		gridLayout.addComponent(ppCalculationValue, 1, 1);
		
		gridLayout.addComponent(price, 4, 1);
//		gridLayout.addComponent(priceLayout, 5, 1);
		gridLayout.addComponent(priceValue, 5, 1);
		
//		gridLayout.addComponent(provisionalunit, 3, 2);
//		gridLayout.addComponent(provisionalunitValue, 3, 3);
		
		gridLayout.addComponent(contractRef, 0, 2);
		gridLayout.addComponent(contractRefValue, 1, 2);
		
		gridLayout.addComponent(priceUint, 2, 2);
		gridLayout.addComponent(priceUintValue, 3, 2);
		
		gridLayout.addComponent(totalamount, 4, 2);
		gridLayout.addComponent(totalamountValue, 5, 2);
		
//		gridLayout.addComponent(provisionalamount, 3, 4);
//		gridLayout.addComponent(provisionalamountValue, 3, 5);
		
		return gridLayout;
	}

	public void init(LcResourceMapping lcResourceMapping, ResourceCardRefresh resourceCardRefresh) {
		this.resource = lcResourceMapping.getResource();
		this.resourceCardRefresh = resourceCardRefresh;
		
		Letterofcredit lc = lcResourceMapping.getLetterofcredit();
		
		resourceRefValue.setValue("Resource Ref.: " + resource.getResourceRef());

		provisionalQuantityPeriod.removeAllItems();
		provisionalQuantityPeriod.removeAllItems();

		List<String> ComponentNamelist = resourceComponentService
				.QueryDistinctComponetNameByContractresource(resource);
		
		Map<String, String> nameMap = new HashMap<String, String>();
		nameMap.put("Contract Value", "Contract Value");
	
		if (!ObjectUtils.isEmpty(ComponentNamelist)) {
			for (String componentName : ComponentNamelist) {
				if (StringUtils.isTrimEmpty(componentName)) {
					continue;
				}
				
				StringTokenizer st = new StringTokenizer(componentName, "|"); 	
	    		Vector<String> elements = new Vector<>();
	    		while( st.hasMoreElements() ){
	    		    elements.addElement(st.nextToken().trim());
	    		}
				
				String tmp = "Contract Value";
				
				if(elements.size() >= 3) {
					String flag = (String) elements.get(1);
					if(flag.equals("Load")){
						tmp = "Load";
					}
					
//					if(flag.equals("Disport")){	
//						tmp = "Disport";
//					}
				}
				
				if (nameMap.containsKey(tmp)) {
					continue ;
				} else {
					nameMap.put(tmp, componentName);
				}
			}
		}
		
		Iterator<Entry<String,String>> iterator = nameMap.entrySet().iterator();
		while (iterator.hasNext()) {
			Entry<String,String> entry = iterator.next();
			
			provisionalQuantityPeriod.addItem(entry.getValue());
			provisionalQuantityPeriod.setItemCaption(entry.getValue(), entry.getKey());
			
			provisionalparameterPeriod.addItem(entry.getValue());
			provisionalparameterPeriod.setItemCaption(entry.getValue(), entry.getKey());
		}
		
		provisionalQuantityPeriod.select("Contract Value");
		provisionalparameterPeriod.select("Contract Value");
		
		provisionalPriceType = new Item();
		provisionalPriceType.setId(ItemConstants.ITEM_PROVISIONAL_PRICE);
		
		provisionaltypicalValueList = contractresourcePriceService
				.findByContractResourceAndPriceType(resource, provisionalPriceType);
		
		DecimalFormat qtyFormat = new DecimalFormat("############0.000");
		DecimalFormat format = new DecimalFormat("############0.00");
		DecimalFormat priceFormat = new DecimalFormat("############0.00000");
		
//		Double quantityValue = CountQuantity(resource);
//		quantityValue = quantityValue == null ? 0D : quantityValue;
		
		Double quantityValue = resource.getQuantity() == null ? 0D : resource.getQuantity();
		totalQtyValue.setValue(qtyFormat.format(quantityValue));
		
		Item stausBank = itemService.findById(ItemConstants.ITEM_LC_BANK_REJECT);
		Item stausCancel = itemService.findById(ItemConstants.ITEM_LC_BANK_Cancel);
		
		List<Item> status = new Vector<>();
		status.add(stausBank);
		status.add(stausCancel);
		
		Double bal = quantityValue;
		
		Double used ;
		if(lc!=null){
			used = lcResourceService.findTotalAmountByLCAndResourceAndLC(status, resource, lc);
		}else{
			used = lcResourceService.findTotalAmountByLCAndResource(status, resource);
		}
		if(used !=null)
			bal = bal - used;
		
		balQtyValue.setValue(qtyFormat.format(bal));
		
		qtyValue.setValue(qtyFormat.format(bal));
		
		Double tolerancePlus = resource.getTolerancePlus() == null ? 0D : resource.getTolerancePlus();
		positive.setValue(format.format(tolerancePlus));
		
		Double toleranceMinus = resource.getToleranceMinus() == null ? 0D : resource.getToleranceMinus();
		negative.setValue(format.format(toleranceMinus));
		
		if (lcResourceMapping.getProvisionalPriceCalculation() != null)
		ppCalculationValue.setValue(lcResourceMapping.getProvisionalPriceCalculation());
		
		BigDecimal price = new BigDecimal(priceValue.getValue());
//		priceValue.setValue(provisionalunitValue.getValue());
		
		contractRefValue.setValue(resource.getContract().getContractId());
		
		if (resource.getPriceUint() != null)
			priceUintValue.setValue(resource.getPriceUint().getName());
		
		BigDecimal totalamount = price.multiply(new BigDecimal(bal))
				.setScale(3, BigDecimal.ROUND_HALF_UP);
		totalamountValue.setValue(qtyFormat.format(totalamount.doubleValue()));
	}
	
	private Double CountQuantity(Contractresource resourceItem) {
		BigDecimal WMTamount = new BigDecimal(0);
		
		PriceIndex priceIndex = priceComponentService.findByComponentCode(StringConstants.WMT);	
		ResourceComponent resourceComponent = null;
		if (priceIndex != null){
			resourceComponent = 
			resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(resourceItem, "Contract Value", priceIndex);
		}
		
		if (resourceComponent != null && resourceComponent.getValue() != null) {
			WMTamount = new BigDecimal(resourceComponent.getValue());
		} else {
			Double quantity = resourceItem.getQuantity() == null ? 0D : resourceItem.getQuantity();
			WMTamount = new BigDecimal(quantity);
		}
	
		if(resourceItem.getPriceUint().getId() == ItemConstants.ITEM_DMT){
			BigDecimal DMTamount = new BigDecimal(0);
			
			PriceIndex moistureIndex = priceComponentService.findByComponentCode(StringConstants.WATER);
			ResourceComponent moistureComponent = 
					resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(resourceItem, "Contract Value", moistureIndex);
			if(moistureComponent !=null && moistureComponent.getValue() != null){
				BigDecimal moisture = new BigDecimal(100).subtract(new BigDecimal(moistureComponent.getValue()));
				DMTamount = moisture.multiply(WMTamount).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
			}
			
			return DMTamount.doubleValue();
		}else{
			return WMTamount.doubleValue();
		}
	}
	
	private void UpdatePirce(ComboBox provisionalQuantityPeriod,
            List<ContractResourcePrice> contractResourcePrices, Contractresource resourceItem,
            ComboBox provisionalparameterPeriod, Label totalValueLabel, TextField unitValueLabel,
            Item priceType, Label qtyValueLabel) {
		if (provisionalQuantityPeriod.getValue() == null || provisionalparameterPeriod.getValue() == null) {
			return;
		}

		Double totalValue = 0.0;
		Double totalQty = 0.0;
		Double unitPrice = 0.0;

		DecimalFormat qtyFormat = new DecimalFormat("############0.000");
		DecimalFormat format = new DecimalFormat("############0.00");
		DecimalFormat priceFormat = new DecimalFormat("############0.00000");

		PriceIndex priceIndex = priceComponentService.findByComponentCode("WMT");
		ResourceComponent resourceComponent = resourceComponentService
				.findByContractresourceAndComponentNameAndPriceComponent(resourceItem,
						(String) provisionalQuantityPeriod.getValue(), priceIndex);
		
		PriceIndex moistureIndex = priceComponentService.findByComponentCode("Moisture");
		ResourceComponent moistureComponent = resourceComponentService
				.findByContractresourceAndComponentNameAndPriceComponent(resourceItem,
						(String) provisionalparameterPeriod.getValue(), moistureIndex);

		BigDecimal WMTamount = new BigDecimal(0);
		BigDecimal DMTamount = new BigDecimal(0);

		if (resourceComponent != null) {
			WMTamount = new BigDecimal(resourceComponent.getValue());

			if (moistureComponent != null && moistureComponent.getValue() != null) {
				BigDecimal moisture = new BigDecimal(100).subtract(new BigDecimal(moistureComponent.getValue()));
				DMTamount = moisture.multiply(WMTamount).divide(new BigDecimal(100), 5, BigDecimal.ROUND_HALF_UP);
			}
		}

		if (!ObjectUtils.isEmpty(contractResourcePrices)) {
			for (ContractResourcePrice contractResourcePrice : contractResourcePrices) {
				String componentName = StringUtils.ObjectToString(contractResourcePrice.getComponentName());
				String uomType = contractResourcePrice.getUomType() == null ? "" : contractResourcePrice.getUomType().getName();
				Integer precision = contractResourcePrice.getPrecision() == null ? 0 : contractResourcePrice.getPrecision();

				Double unitValue = expressionCalculateService.getPrice(contractResourcePrice,
						provisionalparameterPeriod.getValue().toString());

				BigDecimal price = new BigDecimal(0);
				if (unitValue != null)
					price = new BigDecimal(unitValue).setScale(precision, BigDecimal.ROUND_HALF_UP);

				Double amount = 0.0;
				Double totalamount = 0.0;
				Double unit = 1.0;
				if (contractResourcePrice.getUomType().getName().equals("Total")) {
					amount = 1.0;
				} else {
					if (resourceComponent != null) {
						if (uomType.startsWith("WMT")) {
							//Freight 重量始终取装港或合同值
							if (componentName.contains("Freight")
									&& !provisionalQuantityPeriod.getValue().equals("Contract Value")) {
								amount = bLResourceMappingService.getLoadTotalQty(resourceItem);
							} else {
								amount = WMTamount.doubleValue();
							}
						} else {
							amount = DMTamount.doubleValue();
						}
					}

					// DMTU or WMTU
					if (uomType.length() == 4) {
						PriceIndex unitIndex = priceComponentService.findByComponentCode("Fe");
						ResourceComponent unitComponent = null;
						if (unitIndex != null)
							unitComponent = 
							resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(contractResourcePrice.getContractResource(), "Contract Value", unitIndex);

						if(unitComponent != null && unitComponent.getValue() != null){
							unit = unitComponent.getValue();
						}
					}
				}

				totalamount =  price.multiply(new BigDecimal(amount)).multiply(new BigDecimal(unit))
						.setScale(precision, BigDecimal.ROUND_HALF_UP).doubleValue();
				contractResourcePrice.setTotalValue(totalamount);
				
				totalQty = new BigDecimal(totalQty).add(new BigDecimal(amount)).doubleValue();
				
				totalValue = totalValue + totalamount;
			}
		}
		
		BigDecimal moisture = new BigDecimal(0);
		if (moistureComponent != null && moistureComponent.getValue() != null) {
			moisture = new BigDecimal(100).subtract(new BigDecimal(moistureComponent.getValue()));
		}
		
//		if(resourceItem.getUint() != null && resourceItem.getUint().getId() == ItemConstants.ITEM_DMT){
//
//			totalValue = new BigDecimal(totalValue).multiply(new BigDecimal(100))
//					.divide(moisture, 2, BigDecimal.ROUND_HALF_UP).doubleValue();
//		} else {
//			totalValue = (new BigDecimal(totalValue)).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
//		}
//		
//		totalValueLabel.setValue(format.format(totalValue));
		
		if (totalQty > 0) {
			if(resourceItem.getUint() != null && resourceItem.getUint().getId() == ItemConstants.ITEM_DMT){
				unitPrice = new BigDecimal(unitPrice).multiply(new BigDecimal(100))
						.divide(moisture, 2, BigDecimal.ROUND_HALF_UP).doubleValue();
			} else {
				unitPrice = (new BigDecimal(totalValue).divide(new BigDecimal(totalQty), 5, BigDecimal.ROUND_HALF_UP)).doubleValue();
			}
		}
			
		unitValueLabel.setValue(priceFormat.format(unitPrice));
		
//		if(resourceItem.getUint() != null && resourceItem.getUint().getId() == ItemConstants.ITEM_DMT){
//			totalQty = new BigDecimal(totalQty).multiply(new BigDecimal(100))
//					.divide(moisture, 2, BigDecimal.ROUND_HALF_UP).doubleValue();
//		} else {
//			totalQty = (new BigDecimal(totalValue)).setScale(3, BigDecimal.ROUND_HALF_UP).doubleValue();
//		}
//		
//		qtyValueLabel.setValue(qtyFormat.format(totalQty));
	}
	
	private MessageBox buildCommitMessageBox(){
		MessageBox box = new MessageBox();
		box.setBtnConfirmIcon();
		box.setInfo("Are you sure you want to delete ?");
		box.setYesBtnEvent(e ->{
			box.close();
			resourceCardRefresh.refreshCards(this);
		});
		box.setNoBtnEvent(e->{box.close();});
		return box;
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
		
		LCDetail.setAmount(new Double(priceValue.getValue()));
		LCDetail.setQunatity(new Double(qtyValue.getValue()));
		LCDetail.setPositiveTolerance(new Double(positive.getValue()));
		LCDetail.setNegativeTolerance(new Double(negative.getValue()));
		LCDetail.setResource(resource);
		LCDetail.setProvisionalPriceCalculation(ppCalculationValue.getValue());
		
		return LCDetail;
	}
}
