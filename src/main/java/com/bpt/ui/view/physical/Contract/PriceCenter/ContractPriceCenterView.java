package com.bpt.ui.view.physical.Contract.PriceCenter;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.User;
import com.bpt.service.CommodityTypicalValueService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.PriceComponentService;
import com.bpt.service.ResourceComponentService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.view.physical.Contract.Cost.BrowseContractCostWindow;
import com.bpt.ui.view.physical.Contract.MainDetail.AddCommodityWindow;
import com.bpt.util.calculate.ExpressionCalculateService;
import com.constant.ItemConstants;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Alignment;

@SuppressWarnings("serial")
@Component
@UIScope
public class ContractPriceCenterView extends CustomComponent {


	private GridLayout grid;
	private ApplicationContext context;
	private TextField searchText;
	
	private Contract contract;

	private ContractresourceService contractresourceService;
	
	private CommodityTypicalValueService commodityTypicalValueService;
	
	private ContractShipmentEventService contractShipmentEventService;
	
	private ResourceComponentService resourceComponentService;
	
	private PriceComponentService priceComponentService;
	
	private ContractresourcePriceService contractresourcePriceService;
	
	private ExpressionCalculateService expressionCalculateService;
	
	private ContractCostService contractCostService;
	
	// 主布局
	private	VerticalLayout mainLayout ;
			
	public ContractPriceCenterView(@Autowired ApplicationContext context) {
		this.context = context;
		contract = new Contract();
		
		contractresourceService = context.getBean(ContractresourceService.class);
		
		commodityTypicalValueService = context.getBean(CommodityTypicalValueService.class);
		
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		
		priceComponentService = context.getBean(PriceComponentService.class);
		
		resourceComponentService = context.getBean(ResourceComponentService.class);
		
		contractresourcePriceService = context.getBean(ContractresourcePriceService.class);
		
		expressionCalculateService = context.getBean(ExpressionCalculateService.class);
		
		contractCostService = context.getBean(ContractCostService.class);
		
		setCaption("Price Center");		
		setSizeFull();
		
		// 主布局
	    mainLayout = new VerticalLayout();
	    mainLayout.addStyleName("erp-box-block erp-gridLayout v-scrollable erp-componentAutoHeight");
	    mainLayout.setSizeFull();
	    mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);
	}

	public void initDate(Contract contract){
		
		DecimalFormat df=new DecimalFormat("#.000");
		
		this.contract = contract;
		
		mainLayout.removeAllComponents();
		
		List<Contractresource> resourceList = contractresourceService.findByContract(contract);
		
		List<ContractShipmentEvent> shipeventList = contractShipmentEventService.findByContractAndParamenterUpdateNeed(contract,1);
		
		Item contractEvent = new Item();
		contractEvent.setId(ItemConstants.ITEM_CONTRACT); 
		
		ContractShipmentEvent contractShipEvent  = contractShipmentEventService.findByContractAndEventId(contract,contractEvent);
		
		int i = 1;
		for(Contractresource resourceItem:resourceList){
			
			
			/*--------------------------------------------------------------------------------*/
			//自定义容器
			ERPPanel panel = new ERPPanel();
			panel.setHeight("");
			panel.setPanelHeight("200");
			
			panel.setHeader("Commodity:"+resourceItem.getResourceRef());
			mainLayout.addComponent(panel);
			
			//选择
			CssLayout pppLayout = new CssLayout();
			pppLayout.addStyleName("erp-form-group erp-mb-0");
			ComboBox provisionalparameterPeriod = new ComboBox("Choose Parameter Period: ");
			provisionalparameterPeriod.addItem("Typical Value");
			for(ContractShipmentEvent shipevent:shipeventList){
				provisionalparameterPeriod.addItem(shipevent.getEventName());
			}
			pppLayout.addComponent(provisionalparameterPeriod);
			panel.addHeaderComponents(pppLayout);
			
			//临时价格
			Label provisionalPrice = new Label("Provisional Price");
			panel.addBodyContent(provisionalPrice);
			
			//表格
			Table provisionalPriceTable = new Table();
			provisionalPriceTable.setWidth("100%");
			panel.addBodyContent(provisionalPriceTable);
			provisionalPriceTable.addStyleName("erp-table erp-table-striped erp-mb-10");
			provisionalPriceTable.setColumnHeader("componentName","Component Name");
			provisionalPriceTable.setColumnHeader("componentDetail","Detail");
			provisionalPriceTable.setColumnHeader("uom","UOM");
			provisionalPriceTable.setColumnHeader("precision","Precision");
			provisionalPriceTable.setColumnHeader("value","Unit Value");
			provisionalPriceTable.setColumnHeader("totalValue","Total Value");
			provisionalPriceTable.setColumnHeader("action","Action");
			provisionalPriceTable.setColumnWidth("action", 100);	//设置操作栏宽度
			
			provisionalPriceTable.addStyleName("components-inside");
			
			provisionalPriceTable.addContainerProperty("componentName", Label.class,  null);
			provisionalPriceTable.addContainerProperty("componentDetail", Label.class,  null);
			provisionalPriceTable.addContainerProperty("uom",       Label.class, null);
			provisionalPriceTable.addContainerProperty("precision",        Label.class,    null);
			provisionalPriceTable.addContainerProperty("value",       Label.class, null);
			provisionalPriceTable.addContainerProperty("totalValue",       Label.class, null);
			provisionalPriceTable.addContainerProperty("action",        Button.class,    null);
			
			Item provisionalPriceType = new Item();
			provisionalPriceType.setId(ItemConstants.ITEM_PROVISIONAL_PRICE);
			List<ContractResourcePrice> provisionaltypicalValueList = contractresourcePriceService.findByContractResourceAndPriceType(resourceItem, provisionalPriceType);
			provisionalPriceTable.setPageLength(provisionalPriceTable.getItemIds().size());
			
			int j = 1;
			
			for(ContractResourcePrice typicalValue:provisionaltypicalValueList){
				Object[] linesTypical = new Object[7] ;

				linesTypical[0] = new Label(typicalValue.getComponentName());
				linesTypical[1] = new Label(typicalValue.getComponentDetail());
				linesTypical[2] = new Label(typicalValue.getUomType().getName());
				linesTypical[3] = new Label(typicalValue.getPrecision().toString());
				linesTypical[4] = new Label();
				linesTypical[5] = new Label();
				Button componentDetail = new Button("Detail");
				linesTypical[6] = componentDetail;
				componentDetail.setEnabled(false);
				componentDetail.addClickListener(e->{
					ViewPriceComponentDetailWindow viewPriceComponentDetailWindow = new ViewPriceComponentDetailWindow(context);
					viewPriceComponentDetailWindow.setWidth("1000");
					viewPriceComponentDetailWindow.initData(typicalValue,provisionalparameterPeriod.getValue().toString());
					UI.getCurrent().addWindow(viewPriceComponentDetailWindow);
				});
				provisionalPriceTable.addItem(linesTypical , new Integer(j));
	    		j++;
			}
			provisionalPriceTable.setPageLength(provisionalPriceTable.getItemIds().size());
			
			//底部布局
			VerticalLayout provisionalsummaryLayout = new VerticalLayout();
			provisionalsummaryLayout.setWidth("100%");
			panel.addBottomComponents(provisionalsummaryLayout,"right");
			//总价
			CssLayout ptsLayout = new CssLayout();
			ptsLayout.addStyleName("erp-pr-100");
			ptsLayout.setWidth("100%");
			provisionalsummaryLayout.addComponent(ptsLayout);
			
			Label provisionaltotalValueLabel = new Label("0.0");
			provisionaltotalValueLabel.setWidth("");
			provisionaltotalValueLabel.addStyleName("erp-fs-14 erp-txt-red erp-pull-right");
			ptsLayout.addComponent(provisionaltotalValueLabel);
			Label provisionaltotalLabel = new Label("Total Price: ");
			provisionaltotalLabel.setWidth("");
			provisionaltotalLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");
			ptsLayout.addComponent(provisionaltotalLabel);
			
			
			//按钮
			HorizontalLayout paLayout = new HorizontalLayout();
			paLayout.setWidth("100%");
			provisionalsummaryLayout.addComponent(paLayout);
			//按钮
			Button provisionalapprove = new Button("Approve Price");
			provisionalapprove.addStyleName("erp-btn erp-primary");
			paLayout.addComponent(provisionalapprove);
			paLayout.setComponentAlignment(provisionalapprove, Alignment.MIDDLE_RIGHT);
			
			provisionalapprove.addClickListener(e->{
				
				ApprovePriceViewWindow approvePriceViewWindow =new ApprovePriceViewWindow(context);
				approvePriceViewWindow.setWidth("500px");
				UI.getCurrent().addWindow(approvePriceViewWindow);
				
				/*	
				Item costType = new Item();
				costType.setId(ItemConstants.ITEM_PURCHASE);
				ContractCost contractCost;
				List<ContractCost> contractCosts = contractCostService.findByContractresourceAndCostType(resourceItem, costType);
				if(contractCosts.size() > 0){
					contractCost = contractCosts.get(0);
					contractCost.setDate(new Date());
					contractCost.setAmount(new Double(provisionaltotalValueLabel.getValue()));
					contractCost.setDetail("Provisional Price Base on "+provisionalparameterPeriod.getValue());	
					
					// 2017-02-14 BE-32
					contractCost.setUpdateBy(getCurrentUser());
					contractCost.setUpdateTime(new Date());
					
				}else{
					contractCost = new ContractCost();
					contractCost.setCostType(costType);
					contractCost.setCompany(contract.getCounterpartyId());
					contractCost.setDate(new Date());
					contractCost.setAmount(new Double(provisionaltotalValueLabel.getValue()));
					contractCost.setCurrency(resourceItem.getCurrency());
					contractCost.setContractresource(resourceItem);
					contractCost.setDetail("Provisional Price Base on "+provisionalparameterPeriod.getValue());
					
					// 2017-02-14 BE-32
					contractCost.setCreateBy(getCurrentUser());
					contractCost.setCreateTime(new Date());
					contractCost.setUpdateBy(getCurrentUser());
					contractCost.setUpdateTime(new Date());
				}
				
				contractCostService.save(contractCost);
				*/
			});
			
			//下拉选择事件
			provisionalparameterPeriod.addValueChangeListener(e -> {
				Double totalValue = 0.0;
				for (Iterator ids = provisionalPriceTable.getItemIds().iterator(); ids.hasNext();) {
				    int iid = (Integer) ids.next();
				    
				    com.vaadin.data.Item item = provisionalPriceTable.getItem(iid);
				    
				    Label ComponentDetail = (Label) (item.getItemProperty("componentDetail").getValue());
				    Label ComponentName = (Label) (item.getItemProperty("componentName").getValue());
				    Label value = (Label) (item.getItemProperty("value").getValue());
				    Label totalvalue = (Label) (item.getItemProperty("totalValue").getValue());
				    Label precision = (Label) (item.getItemProperty("precision").getValue());
				    Label uom = (Label) (item.getItemProperty("uom").getValue());
				    Button componentDetail = (Button) (item.getItemProperty("action").getValue());
				    
				    componentDetail.setEnabled(true);
				    
				    ContractResourcePrice contractResourcePrice = 
				    		contractresourcePriceService.findByContractResourceAndComponentNameAndComponentDetail(resourceItem, ComponentName.getValue(), ComponentDetail.getValue());
				    Double unitvalue =  
				    		expressionCalculateService.getPrice(contractResourcePrice, provisionalparameterPeriod.getValue().toString());
				    
					 BigDecimal b = new BigDecimal(unitvalue);
					 unitvalue = b.setScale(new Integer(precision.getValue()), BigDecimal.ROUND_HALF_UP).doubleValue();
					 
					 value.setValue(unitvalue.toString());
					 
					 if(uom.getValue().equals("WMT")){
						 Double amount = 0.0;
						 Double totalamount = 0.0;
						 if(provisionalparameterPeriod.getValue().toString().equals("Typical Value")){
							 amount = resourceItem.getQuantity();
						 }else{
							PriceIndex priceIndex = priceComponentService.findByComponentCode("WMT");
				    		ContractShipmentEvent event = contractShipmentEventService.findByContractAndEventName(contractResourcePrice.getContractResource().getContract(), provisionalparameterPeriod.getValue().toString());
				    		ResourceComponent resourceComponent = resourceComponentService.findByContractresourceAndEventAndPriceComponent(contractResourcePrice.getContractResource(), event,priceIndex);
				    		if(resourceComponent!=null){
				    			amount = resourceComponent.getValue();
				    		}
						 }
						 
						 totalamount = (new BigDecimal(unitvalue*amount)).setScale(new Integer(precision.getValue()), BigDecimal.ROUND_HALF_UP).doubleValue();
						 totalValue = totalValue + totalamount;
						 totalvalue.setValue(totalamount.toString());
					 }
					 if(uom.getValue().equals("DMT")){
						 Double amount = 0.0;
						 Double totalamount = 0.0;
						 if(provisionalparameterPeriod.getValue().toString().equals("Typical Value")){
							 amount = resourceItem.getQuantity();
						 }else{
							PriceIndex priceIndex = priceComponentService.findByComponentCode("DMT");
				    		ContractShipmentEvent event = contractShipmentEventService.findByContractAndEventName(contractResourcePrice.getContractResource().getContract(), provisionalparameterPeriod.getValue().toString());
				    		ResourceComponent resourceComponent = resourceComponentService.findByContractresourceAndEventAndPriceComponent(contractResourcePrice.getContractResource(), event,priceIndex);
				    		if(resourceComponent!=null){
				    			amount = resourceComponent.getValue();
				    		}
						 }
						 totalamount = (new BigDecimal(unitvalue*amount)).setScale(new Integer(precision.getValue()), BigDecimal.ROUND_HALF_UP).doubleValue();
						 totalValue = totalValue + totalamount;
						 totalvalue.setValue(totalamount.toString());	
					 }
					 if(uom.getValue().equals("WMTU")){
						 Double amount = 0.0;
						 Double totalamount = 0.0;
						 Double unit = 0.0;
						 if(provisionalparameterPeriod.getValue().toString().equals("Typical Value")){
							amount = resourceItem.getQuantity();
							PriceIndex priceIndex = priceComponentService.findByComponentCode("Fe");
							CommodityTypicalValue commodityTypicalValue = commodityTypicalValueService.findByCommodityAndPriceComponent(contractResourcePrice.getContractResource().getCommodity(), priceIndex);
				    		if(commodityTypicalValue!=null){
				    			unit = new Double(commodityTypicalValue.getStandardValue());
				    		}
						 }else{
							PriceIndex priceIndex = priceComponentService.findByComponentCode("WMT");
				    		ContractShipmentEvent event = contractShipmentEventService.findByContractAndEventName(contractResourcePrice.getContractResource().getContract(), provisionalparameterPeriod.getValue().toString());
				    		ResourceComponent resourceComponent = resourceComponentService.findByContractresourceAndEventAndPriceComponent(contractResourcePrice.getContractResource(), event,priceIndex);
				    		if(resourceComponent!=null){
				    			amount = resourceComponent.getValue();
				    		}
							PriceIndex unitIndex = priceComponentService.findByComponentCode("Fe");
				    		ResourceComponent unitComponent = resourceComponentService.findByContractresourceAndEventAndPriceComponent(contractResourcePrice.getContractResource(), event,unitIndex);
				    		if(unitComponent!=null){
				    			unit = unitComponent.getValue();
				    		}
						 }
						 totalamount = (new BigDecimal(unitvalue*amount*unit)).setScale(new Integer(precision.getValue()), BigDecimal.ROUND_HALF_UP).doubleValue();
						 totalValue = totalValue + totalamount;
						 totalvalue.setValue(totalamount.toString());	
					}
					 if(uom.getValue().equals("DMTU")){
						 Double amount = 0.0;
						 Double totalamount = 0.0;
						 Double unit = 0.0;
						 if(provisionalparameterPeriod.getValue().toString().equals("Typical Value")){
							amount = resourceItem.getQuantity();
							PriceIndex priceIndex = priceComponentService.findByComponentCode("Fe");
							CommodityTypicalValue commodityTypicalValue = commodityTypicalValueService.findByCommodityAndPriceComponent(contractResourcePrice.getContractResource().getCommodity(), priceIndex);
				    		if(commodityTypicalValue!=null){
				    			unit = new Double(commodityTypicalValue.getStandardValue());
				    		}
						 }else{
							PriceIndex priceIndex = priceComponentService.findByComponentCode("DMT");
				    		ContractShipmentEvent event = contractShipmentEventService.findByContractAndEventName(contractResourcePrice.getContractResource().getContract(), provisionalparameterPeriod.getValue().toString());
				    		ResourceComponent resourceComponent = resourceComponentService.findByContractresourceAndEventAndPriceComponent(contractResourcePrice.getContractResource(), event,priceIndex);
				    		if(resourceComponent!=null){
				    			amount = resourceComponent.getValue();
				    		}
							PriceIndex unitIndex = priceComponentService.findByComponentCode("Fe");
				    		ResourceComponent unitComponent = resourceComponentService.findByContractresourceAndEventAndPriceComponent(contractResourcePrice.getContractResource(), event,unitIndex);
				    		if(unitComponent!=null){
				    			unit = unitComponent.getValue();
				    		}
						 }
						 totalamount = (new BigDecimal(unitvalue*amount*unit)).setScale(new Integer(precision.getValue()), BigDecimal.ROUND_HALF_UP).doubleValue();
						 totalValue = totalValue + totalamount;
						 totalvalue.setValue(totalamount.toString());	
					}
				}
				totalValue = (new BigDecimal(totalValue)).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();	 
				provisionaltotalValueLabel.setValue(totalValue.toString());  
			});

			//自定义容器
			ERPPanel Fppanel = new ERPPanel();
			Fppanel.setHeight("");
			Fppanel.setPanelHeight("200");
			
			Fppanel.setHeader("Commodity:"+resourceItem.getResourceRef());
			mainLayout.addComponent(Fppanel);
			
			//最终价格
			Label finalPrice = new Label("Final Price");
			Fppanel.addBodyContent(finalPrice);
			
			
			
			//选择
			CssLayout fppLayout = new CssLayout();
			fppLayout.addStyleName("erp-form-group erp-mb-0");
			ComboBox finalparameterPeriod = new ComboBox("Choose Parameter Period: ");
			finalparameterPeriod.addItem("Typical Value");
			for(ContractShipmentEvent shipevent:shipeventList){
				finalparameterPeriod.addItem(shipevent.getEventName());
			}
			fppLayout.addComponent(finalparameterPeriod);
			Fppanel.addHeaderComponents(fppLayout);
			
			//底部布局
			VerticalLayout finalsummaryLayout = new VerticalLayout();
			finalsummaryLayout.setWidth("100%");
			Fppanel.addBottomComponents(finalsummaryLayout,"right");
			//总价
			CssLayout fptsLayout = new CssLayout();
			fptsLayout.addStyleName("erp-pr-100");
			fptsLayout.setWidth("100%");
			finalsummaryLayout.addComponent(fptsLayout);
			
			//按钮
			HorizontalLayout faLayout = new HorizontalLayout();
			faLayout.setWidth("100%");
			finalsummaryLayout.addComponent(faLayout);
			//按钮
			Button finalapprove = new Button("Approve Price");
			finalapprove.addStyleName("erp-btn erp-primary");
			faLayout.addComponent(finalapprove);
			faLayout.setComponentAlignment(finalapprove, Alignment.MIDDLE_RIGHT);
			
			//表格
			Table finalPriceTable = new Table();
			finalPriceTable.addStyleName("erp-table erp-table-striped erp-mb-10");
			finalPriceTable.setWidth("100%");
			Fppanel.addBodyContent(finalPriceTable);
			
			finalPriceTable.setColumnHeader("componentName","Component Name");
			finalPriceTable.setColumnHeader("componentDetail","Detail");
			finalPriceTable.setColumnHeader("uom","UOM");
			finalPriceTable.setColumnHeader("precision","Precision");
			
			finalPriceTable.setColumnHeader("value","Unit Value");
			finalPriceTable.setColumnHeader("totalValue","Total Value");
			finalPriceTable.setColumnHeader("action","Action");
			
			finalPriceTable.addStyleName("components-inside");
			
			finalPriceTable.addContainerProperty("componentName", Label.class,  null);
			finalPriceTable.addContainerProperty("componentDetail", Label.class,  null);
			finalPriceTable.addContainerProperty("uom",       Label.class, null);
			finalPriceTable.addContainerProperty("precision",        Label.class,    null);
			finalPriceTable.addContainerProperty("value",       Label.class, null);
			finalPriceTable.addContainerProperty("totalValue",       Label.class, null);
			finalPriceTable.addContainerProperty("action",        Button.class,    null);
			
			Item finalPriceType = new Item();
			finalPriceType.setId(ItemConstants.ITEM_FINAL_PRICE);
			List<ContractResourcePrice> finaltypicalValueList = contractresourcePriceService.findByContractResourceAndPriceType(resourceItem, finalPriceType);
			finalPriceTable.setPageLength(finalPriceTable.getItemIds().size());
			
			j = 1;
			
			for(ContractResourcePrice typicalValue:finaltypicalValueList){
				Object[] linesTypical = new Object[7] ;

				linesTypical[0] = new Label(typicalValue.getComponentName());
				linesTypical[1] = new Label(typicalValue.getComponentDetail());
				linesTypical[2] = new Label(typicalValue.getUomType().getName());
				linesTypical[3] = new Label(typicalValue.getPrecision().toString());
				linesTypical[4] = new Label();
				linesTypical[5] = new Label();
				Button componentDetail = new Button("Detail");
				componentDetail.setEnabled(false);
				componentDetail.addClickListener(e->{
					ViewPriceComponentDetailWindow viewPriceComponentDetailWindow = new ViewPriceComponentDetailWindow(context);
					viewPriceComponentDetailWindow.setWidth("1000");
					viewPriceComponentDetailWindow.initData(typicalValue,finalparameterPeriod.getValue().toString());
					UI.getCurrent().addWindow(viewPriceComponentDetailWindow);
				});
				linesTypical[6] = componentDetail;
				
				finalPriceTable.addItem(linesTypical , new Integer(j));
	    		j++;
			}
			
			finalPriceTable.setWidth("80%");
			finalPriceTable.setPageLength(finalPriceTable.getItemIds().size());
			
			
			Label finaltotalValueLabel = new Label("0.0");
			finaltotalValueLabel.setWidth("");
			finaltotalValueLabel.addStyleName("erp-fs-14 erp-txt-red erp-pull-right");
			fptsLayout.addComponent(finaltotalValueLabel);
			Label finaltotalLabel = new Label("Total Price: ");
			finaltotalLabel.setWidth("");
			finaltotalLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");
			fptsLayout.addComponent(finaltotalLabel);
			
			finalapprove.addClickListener(e->{
				Item costType = new Item();
				costType.setId(ItemConstants.ITEM_PURCHASE);
				ContractCost contractCost;
				List<ContractCost> contractCosts = contractCostService.findByContractresourceAndCostType(resourceItem, costType);
				if(contractCosts.size() > 0){
					contractCost = contractCosts.get(0);
					contractCost.setDate(new Date());
					contractCost.setAmount(new Double(finaltotalValueLabel.getValue()));
					contractCost.setDetail("Final Price Base on "+finalparameterPeriod.getValue());	
					
					// 2017-02-14 BE-32
					contractCost.setUpdateBy(getCurrentUser());
					contractCost.setUpdateTime(new Date());
				}else{
					contractCost = new ContractCost();
					contractCost.setCostType(costType);
					contractCost.setCompany(contract.getCounterpartyId());
					contractCost.setDate(new Date());
					contractCost.setAmount(new Double(finaltotalValueLabel.getValue()));
					contractCost.setCurrency(resourceItem.getCurrency());
					contractCost.setContractresource(resourceItem);
					contractCost.setDetail("Final Price Base on "+finalparameterPeriod.getValue());		
					
					// 2017-02-14 BE-32
					contractCost.setCreateBy(getCurrentUser());
					contractCost.setCreateTime(new Date());
					contractCost.setUpdateBy(getCurrentUser());
					contractCost.setUpdateTime(new Date());
				}
				
				contractCostService.save(contractCost);
			});
			
			finalparameterPeriod.addValueChangeListener(e -> {
				Double totalValue = 0.0;
				for (Iterator ids = finalPriceTable.getItemIds().iterator(); ids.hasNext();) {
				    int iid = (Integer) ids.next();
				    
				    com.vaadin.data.Item item = finalPriceTable.getItem(iid);
				    
				    Label ComponentDetail = (Label) (item.getItemProperty("componentDetail").getValue());
				    Label ComponentName = (Label) (item.getItemProperty("componentName").getValue());
				    Label value = (Label) (item.getItemProperty("value").getValue());
				    Label totalvalue = (Label) (item.getItemProperty("totalValue").getValue());
				    Label precision = (Label) (item.getItemProperty("precision").getValue());
				    Label uom = (Label) (item.getItemProperty("uom").getValue());
				    Button componentDetail = (Button) (item.getItemProperty("action").getValue());
				    
				    componentDetail.setEnabled(true);
				    
				    ContractResourcePrice contractResourcePrice = 
				    		contractresourcePriceService.findByContractResourceAndComponentNameAndComponentDetail(resourceItem, ComponentName.getValue(), ComponentDetail.getValue());
				    Double unitvalue =  
				    		expressionCalculateService.getPrice(contractResourcePrice, finalparameterPeriod.getValue().toString());
				    
					 BigDecimal b = new BigDecimal(unitvalue);
					 unitvalue = b.setScale(new Integer(precision.getValue()), BigDecimal.ROUND_HALF_UP).doubleValue();
					 
					 value.setValue(unitvalue.toString());
					 
					 if(uom.getValue().equals("WMT")){
						 Double amount = 0.0;
						 Double totalamount = 0.0;
						 if(finalparameterPeriod.getValue().toString().equals("Typical Value")){
							 amount = resourceItem.getQuantity();
						 }else{
							PriceIndex priceIndex = priceComponentService.findByComponentCode("WMT");
				    		ContractShipmentEvent event = contractShipmentEventService.findByContractAndEventName(contractResourcePrice.getContractResource().getContract(), finalparameterPeriod.getValue().toString());
				    		ResourceComponent resourceComponent = resourceComponentService.findByContractresourceAndEventAndPriceComponent(contractResourcePrice.getContractResource(), event,priceIndex);
				    		if(resourceComponent!=null){
				    			amount = resourceComponent.getValue();
				    		}
						 }
						 
						 totalamount = (new BigDecimal(unitvalue*amount)).setScale(new Integer(precision.getValue()), BigDecimal.ROUND_HALF_UP).doubleValue();
						 totalValue = totalValue + totalamount;
						 totalvalue.setValue(totalamount.toString());
					 }
					 if(uom.getValue().equals("DMT")){
						 Double amount = 0.0;
						 Double totalamount = 0.0;
						 if(finalparameterPeriod.getValue().toString().equals("Typical Value")){
							 amount = resourceItem.getQuantity();
						 }else{
							PriceIndex priceIndex = priceComponentService.findByComponentCode("DMT");
				    		ContractShipmentEvent event = contractShipmentEventService.findByContractAndEventName(contractResourcePrice.getContractResource().getContract(), finalparameterPeriod.getValue().toString());
				    		ResourceComponent resourceComponent = resourceComponentService.findByContractresourceAndEventAndPriceComponent(contractResourcePrice.getContractResource(), event,priceIndex);
				    		if(resourceComponent!=null){
				    			amount = resourceComponent.getValue();
				    		}
						 }
						 totalamount = (new BigDecimal(unitvalue*amount)).setScale(new Integer(precision.getValue()), BigDecimal.ROUND_HALF_UP).doubleValue();
						 totalValue = totalValue + totalamount;
						 totalvalue.setValue(totalamount.toString());	
					 }
					 if(uom.getValue().equals("WMTU")){
						 Double amount = 0.0;
						 Double totalamount = 0.0;
						 Double unit = 0.0;
						 if(finalparameterPeriod.getValue().toString().equals("Typical Value")){
							amount = resourceItem.getQuantity();
							PriceIndex priceIndex = priceComponentService.findByComponentCode("Fe");
							CommodityTypicalValue commodityTypicalValue = commodityTypicalValueService.findByCommodityAndPriceComponent(contractResourcePrice.getContractResource().getCommodity(), priceIndex);
				    		if(commodityTypicalValue!=null){
				    			unit = new Double(commodityTypicalValue.getStandardValue());
				    		}
						 }else{
							PriceIndex priceIndex = priceComponentService.findByComponentCode("WMT");
				    		ContractShipmentEvent event = contractShipmentEventService.findByContractAndEventName(contractResourcePrice.getContractResource().getContract(), finalparameterPeriod.getValue().toString());
				    		ResourceComponent resourceComponent = resourceComponentService.findByContractresourceAndEventAndPriceComponent(contractResourcePrice.getContractResource(), event,priceIndex);
				    		if(resourceComponent!=null){
				    			amount = resourceComponent.getValue();
				    		}
							PriceIndex unitIndex = priceComponentService.findByComponentCode("Fe");
				    		ResourceComponent unitComponent = resourceComponentService.findByContractresourceAndEventAndPriceComponent(contractResourcePrice.getContractResource(), event,unitIndex);
				    		if(unitComponent!=null){
				    			unit = unitComponent.getValue();
				    		}
						 }
						 totalamount = (new BigDecimal(unitvalue*amount*unit)).setScale(new Integer(precision.getValue()), BigDecimal.ROUND_HALF_UP).doubleValue();
						 totalValue = totalValue + totalamount;
						 totalvalue.setValue(totalamount.toString());	
					}
					 if(uom.getValue().equals("DMTU")){
						 Double amount = 0.0;
						 Double totalamount = 0.0;
						 Double unit = 0.0;
						 if(finalparameterPeriod.getValue().toString().equals("Typical Value")){
							amount = resourceItem.getQuantity();
							PriceIndex priceIndex = priceComponentService.findByComponentCode("Fe");
							CommodityTypicalValue commodityTypicalValue = commodityTypicalValueService.findByCommodityAndPriceComponent(contractResourcePrice.getContractResource().getCommodity(), priceIndex);
				    		if(commodityTypicalValue!=null){
				    			unit = new Double(commodityTypicalValue.getStandardValue());
				    		}
						 }else{
							PriceIndex priceIndex = priceComponentService.findByComponentCode("DMT");
				    		ContractShipmentEvent event = contractShipmentEventService.findByContractAndEventName(contractResourcePrice.getContractResource().getContract(), finalparameterPeriod.getValue().toString());
				    		ResourceComponent resourceComponent = resourceComponentService.findByContractresourceAndEventAndPriceComponent(contractResourcePrice.getContractResource(), event,priceIndex);
				    		if(resourceComponent!=null){
				    			amount = resourceComponent.getValue();
				    		}
							PriceIndex unitIndex = priceComponentService.findByComponentCode("Fe");
				    		ResourceComponent unitComponent = resourceComponentService.findByContractresourceAndEventAndPriceComponent(contractResourcePrice.getContractResource(), event,unitIndex);
				    		if(unitComponent!=null){
				    			unit = unitComponent.getValue();
				    		}
						 }
						 totalamount = (new BigDecimal(unitvalue*amount*unit)).setScale(new Integer(precision.getValue()), BigDecimal.ROUND_HALF_UP).doubleValue();
						 totalValue = totalValue + totalamount;
						 totalvalue.setValue(totalamount.toString());	
					}
				}
				totalValue = (new BigDecimal(totalValue)).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();	 
				finaltotalValueLabel.setValue(totalValue.toString());  
			});


		}
		
	}
	
	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	private User getCurrentUser() {
        return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
    }
}
