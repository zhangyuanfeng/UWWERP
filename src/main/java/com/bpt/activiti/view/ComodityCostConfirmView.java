package com.bpt.activiti.view;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.regex.Pattern;

import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.runtime.ProcessInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.User;
import com.bpt.service.CommodityTypicalValueService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.PriceComponentService;
import com.bpt.service.ResourceComponentService;
import com.bpt.ui.view.physical.Contract.PriceCenter.ViewPriceComponentDetailWindow;
import com.bpt.util.calculate.ExpressionCalculateService;
import com.constant.ItemConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.OptionGroup;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;

import fr.expression4j.basic.MathematicalElement;

@SuppressWarnings("serial")
@Component
@UIScope
public class ComodityCostConfirmView  extends CustomComponent{
	
	private ApplicationContext context;
	
	private ComboBox costTypeValue;
	
	private Label PriceDetailLayer;
	
	private OptionGroup costType;
	
	private ItemService itemService;
	
	private Table componenttable;
	
	private Table pricetable;
	
	private Label QuantityPeriodLabel;
	
	private Label ParameterPeriodLabel ;
	
	private Label TotalPrice;
	
	private Button apply;
	
	private Double amount;
	
	private ContractresourceService contractresourceService;
	
	private CommodityTypicalValueService commodityTypicalValueService;
	
	private ContractShipmentEventService contractShipmentEventService;
	
	private ResourceComponentService resourceComponentService;
	
	private PriceComponentService priceComponentService;
	
	private ContractresourcePriceService contractresourcePriceService;
	
	private ExpressionCalculateService expressionCalculateService;
	
	private ContractCostService contractCostService;
	
	@Autowired
	private RepositoryService repositoryService;

	@Autowired
	private FormService formService;
	
	 private Label CostCenterLabel;
	    private Label CommodityLabel;
	    private Label CounterpartyLabel;
	    private Label ChargeTimeLabel ;
	    private Label AmountLabel;
	    private Label CurrencyLabel;
	    private Label detailLabel;
	    private Label statusLabel;
	
	public ComodityCostConfirmView(@Autowired ApplicationContext context)  {  
		super(); // Set window caption			
		this.context = context;
		
		contractresourceService = context.getBean(ContractresourceService.class);
		
		commodityTypicalValueService = context.getBean(CommodityTypicalValueService.class);
		
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		
		priceComponentService = context.getBean(PriceComponentService.class);
		
		resourceComponentService = context.getBean(ResourceComponentService.class);
		
		contractresourcePriceService = context.getBean(ContractresourcePriceService.class);
		
		expressionCalculateService = context.getBean(ExpressionCalculateService.class);
		
		contractCostService = context.getBean(ContractCostService.class);
		
		repositoryService = context.getBean(RepositoryService.class);
		
		repositoryService = context.getBean(RepositoryService.class);
		
		formService = context.getBean(FormService.class);
		
		itemService = context.getBean(ItemService.class);
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		
		PriceDetailLayer = new Label("Commodity Cost Detail");
		mainLayout.addComponent(PriceDetailLayer);
		mainLayout.setComponentAlignment(PriceDetailLayer, Alignment.BOTTOM_CENTER);
		
		// 表单布局放在垂直布局中
		GridLayout gridLayout = new GridLayout(4, 4);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("90%");
		mainLayout.addComponent(gridLayout);
		
		Label CostCenter = new Label("Commodity Ref");
		CostCenter.addStyleName("erp-form-label");
		gridLayout.addComponent(CostCenter, 0, 0);
		CostCenterLabel=new Label();
		CostCenterLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(CostCenterLabel, 1, 0);
		
		Label Commodity = new Label("Cost Type");
		Commodity.addStyleName("erp-form-label");
		gridLayout.addComponent(Commodity, 2, 0);
		CommodityLabel=new Label();
		CommodityLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(CommodityLabel, 3, 0);
		
		Label Counterparty = new Label("Counterparty");
		gridLayout.addComponent(Counterparty, 0, 1);
		Counterparty.addStyleName("erp-form-label");
		CounterpartyLabel = new Label();
		CounterpartyLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(CounterpartyLabel, 1, 1);
		
		Label ChargeTime = new Label("Charge Time");
		gridLayout.addComponent(ChargeTime, 2, 1);
		ChargeTimeLabel = new Label();
		ChargeTime.addStyleName("erp-form-label");
		ChargeTimeLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(ChargeTimeLabel, 3, 1);
		
		Label Amount = new Label("Amount"); 
		gridLayout.addComponent(Amount, 0, 2);
		AmountLabel = new Label(); 
		Amount.addStyleName("erp-form-label");
		AmountLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(AmountLabel, 1, 2);
		
		Label Currency = new Label("Currency"); 
		gridLayout.addComponent(Currency, 2, 2);
		CurrencyLabel = new Label(); 
		Currency.addStyleName("erp-form-label");
		CurrencyLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(CurrencyLabel, 3, 2);
		
		Label detail = new Label("Detail");
		gridLayout.addComponent(detail, 0, 3);
		detailLabel = new Label();
		detail.addStyleName("erp-form-label");
		detailLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(detailLabel, 1, 3);		
		
		Label status = new Label("Status");
		gridLayout.addComponent(status, 2, 3);
		statusLabel = new Label();
		status.addStyleName("erp-form-label");
		statusLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(statusLabel, 3, 3);	
		
		ParameterPeriodLabel = new Label();
		
		ParameterPeriodLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");
		
		QuantityPeriodLabel = new Label();
		
		QuantityPeriodLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");
		
		mainLayout.addComponent(QuantityPeriodLabel);
		
		mainLayout.addComponent(ParameterPeriodLabel);

		pricetable = new Table();
		
		pricetable.setCaption("Price Detail");
		
		pricetable.addStyleName("erp-table erp-table-striped erp-mb-10");
		pricetable.setColumnHeader("componentName","Component Name");
		pricetable.setColumnHeader("componentDetail","Formula");
		pricetable.setColumnHeader("uom","UOM");
		pricetable.setColumnHeader("precision","Precision");
		pricetable.setColumnHeader("value","Unit Value");
		pricetable.setColumnHeader("totalValue","Total Value");

		pricetable.addStyleName("components-inside");
		
		pricetable.addContainerProperty("componentName", Label.class,  null);
		pricetable.addContainerProperty("componentDetail", Label.class,  null);
		pricetable.addContainerProperty("uom",       Label.class, null);
		pricetable.addContainerProperty("precision",        Label.class,    null);
		pricetable.addContainerProperty("value",       Label.class, null);
		pricetable.addContainerProperty("totalValue",       Label.class, null);
		pricetable.addContainerProperty("action",        Button.class,    null);
		
		mainLayout.addComponent(pricetable);
		
		TotalPrice = new Label();
		mainLayout.addComponent(TotalPrice);
				
		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setCompositionRoot(panel);
	}
	
	public void initData(ContractCost contractCost){
		
  	  DecimalFormat df = new DecimalFormat("##,###.00"); 
  	  if(contractCost.getContractresource()!=null)
  		  CostCenterLabel.setValue(contractCost.getContractresource().getResourceRef());
  	  else if (contractCost.getContract()!=null)
  		  CostCenterLabel.setValue(contractCost.getContract().getContractId());
  	  if(contractCost.getCostType()!=null)
  		  CommodityLabel.setValue(contractCost.getCostType().getName());
  	  if(contractCost.getCompany()!=null)
  		  CounterpartyLabel.setValue(contractCost.getCompany().getCompanyName());
  	  if(contractCost.getDate()!=null)
  		  ChargeTimeLabel.setValue(contractCost.getDate().toString());
  	  if(contractCost.getAmount()!=null)
  		  AmountLabel.setValue(df.format(contractCost.getAmount()));
  	  if(contractCost.getCurrency()!=null)
  		  CurrencyLabel.setValue(contractCost.getCurrency().getName());
  	  if(contractCost.getDetail()!=null)
  		  detailLabel.setValue(contractCost.getDetail());
  	  if(contractCost.getStatus()!=null)
  		  statusLabel.setValue(contractCost.getStatus().getName());
  	  
		Contractresource contractResource = contractCost.getContractresource();
		
		ContractShipmentEvent Pevent = contractShipmentEventService.findById(contractCost.getParameterPeriod());
		
		ContractShipmentEvent Qevent = contractShipmentEventService.findById(contractCost.getQuantityPeriod());
				
		String ParameterPeriod = Pevent.getEventName();
		
		String QuantityPeriod = Qevent.getEventName();
		
		Item PriceType = contractCost.getCostType();
		
		List<ContractResourcePrice> provisionaltypicalValueList = contractresourcePriceService.findByContractResourceAndPriceType(contractResource, PriceType);
			
		int k = 1;
	
		QuantityPeriodLabel.setValue("Quantity Period:"+QuantityPeriod);
		
		ParameterPeriodLabel.setValue("Parameter Period:"+ParameterPeriod);
		
		for(ContractResourcePrice typicalValue:provisionaltypicalValueList){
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
				viewPriceComponentDetailWindow.initData(typicalValue,ParameterPeriod,QuantityPeriod);
				UI.getCurrent().addWindow(viewPriceComponentDetailWindow);
			});
			linesTypical[6] = componentDetail;

			pricetable.addItem(linesTypical , new Integer(k));
    		k++;
    		
		}
		
		UpdatePirce(QuantityPeriod, pricetable, contractResource , ParameterPeriod, TotalPrice);
			
		pricetable.setPageLength(pricetable.getItemIds().size());
	}
	
	private void UpdatePirce(String provisionalQuantityPeriod, Table provisionalPriceTable, Contractresource resourceItem,String provisionalparameterPeriod, Label provisionaltotalValueLabel){

		Double totalValue = 0.0;
		
		DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");
			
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
			    		expressionCalculateService.getPrice(contractResourcePrice, provisionalparameterPeriod);
			    
				 BigDecimal b = new BigDecimal(unitvalue);
				 unitvalue = b.setScale(new Integer(precision.getValue()), BigDecimal.ROUND_HALF_UP).doubleValue();
				 
				 value.setValue(unitvalue.toString());
				 
				Double amount = 0.0;
				Double totalamount = 0.0;
				Double unit = 1.0;
				if(uom.getValue().toString().equals("Total")){
					amount = 1.0;
				}else{
					PriceIndex priceIndex = priceComponentService.findByComponentCode("WMT");
				    ContractShipmentEvent event = contractShipmentEventService.findByContractAndEventName(contractResourcePrice.getContractResource().getContract(), provisionalQuantityPeriod);
				    ResourceComponent resourceComponent = resourceComponentService.findByContractresourceAndEventAndPriceComponent(contractResourcePrice.getContractResource(), event,priceIndex);
				    if(resourceComponent!=null){
				    	if(uom.getValue().toString().startsWith("WMT")){
				    		amount = resourceComponent.getValue();
				    	}else{
				    		ContractShipmentEvent Pevent = contractShipmentEventService.findByContractAndEventName(contractResourcePrice.getContractResource().getContract(), provisionalparameterPeriod);
							PriceIndex unitIndex = priceComponentService.findByComponentCode("Moisture");
				    		ResourceComponent unitComponent = resourceComponentService.findByContractresourceAndEventAndPriceComponent(contractResourcePrice.getContractResource(), Pevent,unitIndex);
				    		amount = resourceComponent.getValue() * (100 - unitComponent.getValue())/100;
				    	}
				    }
				    
				    //DMTU or WMTU
				    if(uom.getValue().toString().length() == 4){
				    	ContractShipmentEvent Pevent = contractShipmentEventService.findByContractAndEventName(contractResourcePrice.getContractResource().getContract(), provisionalparameterPeriod);
						PriceIndex unitIndex = priceComponentService.findByComponentCode("Fe");
			    		ResourceComponent unitComponent = resourceComponentService.findByContractresourceAndEventAndPriceComponent(contractResourcePrice.getContractResource(), Pevent,unitIndex);
			    		if(unitComponent!=null){
			    			unit = unitComponent.getValue();
			    		}
				    }
				}
			    
				totalamount = (new BigDecimal(unitvalue*amount*unit)).setScale(new Integer(precision.getValue()), BigDecimal.ROUND_HALF_UP).doubleValue();
				totalValue = totalValue + totalamount;
				totalvalue.setValue(decimalFormat.format(totalamount));	
				
			}
			totalValue = (new BigDecimal(totalValue)).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();	 
			amount = totalValue;
			provisionaltotalValueLabel.setValue("Total Price: "+decimalFormat.format(totalValue));  
	}
	
	private User getCurrentUser() {
        return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
    }
	
}
