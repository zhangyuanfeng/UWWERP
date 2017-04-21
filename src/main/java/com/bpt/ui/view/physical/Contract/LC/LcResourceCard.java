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

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.PriceComponentService;
import com.bpt.service.ResourceComponentService;
import com.bpt.util.NumberUtils;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.bpt.util.calculate.ExpressionCalculateService;
import com.constant.ItemConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class LcResourceCard extends CustomComponent {
	private Contractresource resource;
	
	private Label resourceRefValue;
	private ComboBox provisionalQuantityPeriod;
	private ComboBox provisionalparameterPeriod;
	private BeanItemContainer<LcResourceMapping> LcResourceMappingContainer;
	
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
	
	private Item provisionalPriceType;
	private List<ContractResourcePrice> provisionaltypicalValueList;

	public LcResourceCard() {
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
		
		provisionalparameterPeriod = new ComboBox("Choose Parameter Period: ");
		cppLayout.addComponent(provisionalparameterPeriod);
		provisionalparameterPeriod.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		
		// 身体
		CssLayout cardBody = new CssLayout();
		cardStyle.addComponent(cardBody);
		cardStyle.setExpandRatio(cardBody, 1.0f);
		cardBody.addStyleName("erp-card-body");
		cardBody.setWidth("100%");
		
		VerticalLayout body = new VerticalLayout();
		cardBody.addComponent(body);
		body.addComponent(buildTable());
		
		// 底部
		CssLayout cardBottom = new CssLayout();
		cardStyle.addComponent(cardBottom);
		cardBottom.addStyleName("erp-card-footer");
		cardBottom.setWidth("100%");
		
		VerticalLayout provisionalsummaryLayout = new VerticalLayout();
		cardBottom.addComponent(provisionalsummaryLayout);
		provisionalsummaryLayout.setWidth("100%");
		provisionalsummaryLayout.addStyleName("erp-pull-right");

		// 鎬讳环
		CssLayout ptsLayout = new CssLayout();
		ptsLayout.addStyleName("erp-pr-100");
		ptsLayout.setWidth("100%");
		provisionalsummaryLayout.addComponent(ptsLayout);

		Label provisionaltotalValueLabel = new Label("0.00");
		provisionaltotalValueLabel.setWidth("");
		provisionaltotalValueLabel.addStyleName("erp-fs-14 erp-txt-red erp-pull-right");
		ptsLayout.addComponent(provisionaltotalValueLabel);
		Label provisionaltotalLabel = new Label("Total Price: ");
		provisionaltotalLabel.setWidth("");
		provisionaltotalLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");
		ptsLayout.addComponent(provisionaltotalLabel);
		
		Label provisionalunitValueLabel = new Label("0.00000");
		provisionalunitValueLabel.setWidth("");
		provisionalunitValueLabel.addStyleName("erp-fs-14 erp-txt-red erp-pull-right");
		ptsLayout.addComponent(provisionalunitValueLabel);
		Label provisionalunitLabel = new Label("Unit Price: ");
		provisionalunitLabel.setWidth("");
		provisionalunitLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");
		ptsLayout.addComponent(provisionalunitLabel);
		
		Label provisionalqtyValueLabel = new Label("0.000");
		provisionalqtyValueLabel.setWidth("");
		provisionalqtyValueLabel.addStyleName("erp-fs-14 erp-txt-red erp-pull-right");
		ptsLayout.addComponent(provisionalqtyValueLabel);
		Label provisionalqtyLabel = new Label("Total Quantity: ");
		provisionalqtyLabel.setWidth("");
		provisionalqtyLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");
		ptsLayout.addComponent(provisionalqtyLabel);
		
		setCompositionRoot(cardStyle);
		setSizeFull();
		
		provisionalparameterPeriod.addValueChangeListener(e -> {
			UpdatePirce(provisionalQuantityPeriod, provisionaltypicalValueList,
					resource, provisionalparameterPeriod, provisionaltotalValueLabel,
					provisionalunitValueLabel, provisionalPriceType, provisionalqtyValueLabel);
		});

		provisionalQuantityPeriod.addValueChangeListener(e -> {
			UpdatePirce(provisionalQuantityPeriod, provisionaltypicalValueList,
					resource, provisionalparameterPeriod, provisionaltotalValueLabel,
					provisionalunitValueLabel, provisionalPriceType, provisionalqtyValueLabel);
		});
	}
	
	private Table buildTable() {
		Table table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setWidth("100%");
		LcResourceMappingContainer = new BeanItemContainer<LcResourceMapping>(LcResourceMapping.class);
		table.setContainerDataSource(LcResourceMappingContainer);

		table.setColumnHeader("qunatity","Quantity");
		table.setColumnHeader("price","Provisional Price");
		table.setColumnHeader("ppCalculation","Provisional Price Remark");
		table.setColumnHeader("priceUint","Uint Settlement");

		table.addGeneratedColumn("qunatity", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				
				DecimalFormat decimalFormat = new DecimalFormat("###,###,###,###,##0.000");
				Double qunatity = elementData.getQunatity() == null ? 0D : elementData.getQunatity();

				StringBuffer sb = new StringBuffer();
				sb.append(decimalFormat.format(qunatity));
				if (elementData.getPositiveTolerance() != null)
					sb.append(" ")
					.append("+").append(NumberUtils.doubleToString(elementData.getPositiveTolerance())).append("%");
				if (elementData.getNegativeTolerance() != null)
					sb.append(elementData.getPositiveTolerance() == null ? " " : "/")
					.append("-").append(NumberUtils.doubleToString(elementData.getNegativeTolerance())).append("%");

				return new Label(sb.toString());
			}
		});

		table.addGeneratedColumn("price", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				
				DecimalFormat decimalFormat = new DecimalFormat("###,###,###,###,##0.00000");
				Double amount = elementData.getAmount() == null ? 0D : elementData.getAmount();
				
				return new Label(decimalFormat.format(amount));
			}
		});

		table.addGeneratedColumn("ppCalculation", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				
				return new Label(StringUtils.ObjectToString(elementData.getProvisionalPriceCalculation()));
			}
		});
		
		table.addGeneratedColumn("priceUint", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	LcResourceMapping elementData = (LcResourceMapping) itemId;
		    	if (elementData.getResource().getPriceUint() != null)
		    		return new Label();
		    	else 
		    		return new Label(elementData.getResource().getPriceUint().getName());
		    }
		});
	
		table.setVisibleColumns("qunatity", "price", "ppCalculation","priceUint");
		table.setPageLength(table.getItemIds().size());

		return table;
	}

	public void init(LcResourceMapping lcResourceMapping) {
		this.resource = lcResourceMapping.getResource();
		
		resourceRefValue.setValue("Resource Ref.: " + lcResourceMapping.getResource().getResourceRef());

		provisionalQuantityPeriod.removeAllItems();
		provisionalQuantityPeriod.removeAllItems();

		List<String> ComponentNamelist = resourceComponentService
				.QueryDistinctComponetNameByContractresource(resource);
		
		Map<String, String> nameMap = new HashMap<String, String>();
	
		for (String componentName : ComponentNamelist) {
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
				
//				if(flag.equals("Disport")){	
//					tmp = "Disport";
//				}
			}
			
			if (nameMap.containsKey(tmp)) {
				continue ;
			} else {
				nameMap.put(tmp, componentName);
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
		
		LcResourceMappingContainer.addItem(lcResourceMapping);
		
		provisionalPriceType = new Item();
		provisionalPriceType.setId(ItemConstants.ITEM_PROVISIONAL_PRICE);
		
		provisionaltypicalValueList = contractresourcePriceService
				.findByContractResourceAndPriceType(resource, provisionalPriceType);
	}
	
	private void UpdatePirce(ComboBox provisionalQuantityPeriod,
            List<ContractResourcePrice> contractResourcePrices, Contractresource resourceItem,
            ComboBox provisionalparameterPeriod, Label totalValueLabel, Label unitValueLabel,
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

		BigDecimal WMTamount = new BigDecimal(0);
		BigDecimal DMTamount = new BigDecimal(0);

		if (resourceComponent != null) {
			WMTamount = new BigDecimal(resourceComponent.getValue());
			PriceIndex unitIndex = priceComponentService.findByComponentCode("Moisture");
			ResourceComponent unitComponent = resourceComponentService
					.findByContractresourceAndComponentNameAndPriceComponent(resourceItem,
							(String) provisionalparameterPeriod.getValue(), unitIndex);
			if (unitComponent != null) {
				BigDecimal moisture = new BigDecimal(100 - unitComponent.getValue());
				DMTamount = moisture.multiply(WMTamount).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
			}
		}
		// -----------------------

		if (!ObjectUtils.isEmpty(contractResourcePrices)) {
			for (ContractResourcePrice contractResourcePrice : contractResourcePrices) {

				// 鏍规嵁浠锋牸鍏紡璁＄畻value
				Double unitvalue = expressionCalculateService.getPrice(contractResourcePrice,
						provisionalparameterPeriod.getValue().toString());

				BigDecimal b = new BigDecimal(unitvalue);
				unitvalue = b.setScale(contractResourcePrice.getPrecision(), BigDecimal.ROUND_HALF_UP).doubleValue();
				// 璁剧疆value
				contractResourcePrice.setValue(unitvalue);

				Double amount = 0.0;
				Double totalamount = 0.0;
				Double unit = 1.0;
				if (contractResourcePrice.getUomType().getName().equals("Total")) {
					amount = 1.0;
				} else {
					if (resourceComponent != null) {
						if (contractResourcePrice.getUomType().getName().startsWith("WMT")) {
							// Freight 閲嶉噺濮嬬粓鍙栬娓垨鍚堝悓鍊�
							if (contractResourcePrice.getComponentName().contains("Freight")
									&& !provisionalQuantityPeriod.getValue().equals("Contract Value")) {
								amount = bLResourceMappingService.getLoadTotalQty(resourceItem);
							} else {
								amount = resourceComponent.getValue();
							}
						} else {
							amount = DMTamount.doubleValue();
						}
					}

					// DMTU or WMTU
					if (contractResourcePrice.getUomType().getName().length() == 4) {
						PriceIndex unitIndex = priceComponentService.findByComponentCode("Fe");
						ResourceComponent unitComponent = resourceComponentService
								.findByContractresourceAndComponentNameAndPriceComponent(
										contractResourcePrice.getContractResource(),
										(String) provisionalparameterPeriod.getValue(), unitIndex);
						if (unitComponent != null) {
							unit = unitComponent.getValue();
						}
					}
				}

				totalamount = (new BigDecimal(unitvalue * amount * unit))
						.setScale(contractResourcePrice.getPrecision(), BigDecimal.ROUND_HALF_UP).doubleValue();
				contractResourcePrice.setTotalValue(totalamount);
				
				totalQty = new BigDecimal(totalQty).add(new BigDecimal(amount)).doubleValue();
				
				totalValue = totalValue + totalamount;
			}
		}
		
		totalValue = (new BigDecimal(totalValue)).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
		totalValueLabel.setValue(format.format(totalValue));
		
		if (totalQty > 0)
			unitPrice = (new BigDecimal(totalValue).divide(new BigDecimal(totalQty), 5, BigDecimal.ROUND_HALF_UP)).doubleValue();
		unitValueLabel.setValue(priceFormat.format(unitPrice));
		
		qtyValueLabel.setValue(qtyFormat.format(totalQty));
	}
}
