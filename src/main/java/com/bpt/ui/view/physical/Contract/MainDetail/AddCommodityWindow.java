package com.bpt.ui.view.physical.Contract.MainDetail;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Commodity;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.service.CommodityService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.PriceComponentService;
import com.bpt.service.ResourcePriceQPService;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.vaadin.data.Property;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.event.ItemClickEvent;
import com.vaadin.event.ItemClickEvent.ItemClickListener;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
public class AddCommodityWindow extends Window {

	private ComboBox CommodityValue;
	private ComboBox BrandValue;
	private TextField QuantityValue;
	private TextField TolerPlusValue ;
	private TextField TolerMinusValue ;
	private TextField PriceShortFormValue ;
	private TextField CounterpartyResourceValue ;
	private TextField PriceFormulaValue;
	private ComboBox currencyValue;
	private Label CounterpartyBal;
	private Button EdidCounterparty;
	private Button submit;
	
	private ItemService itemService;
	
	private CommodityService commodityService;
	
	private ResourcePriceQPService resourcePriceQPService;
	
	private ContractresourceService contractresourceService;
	
	private PriceComponentService priceComponentService;
	
	private ApplicationContext context;
	
	private Contractresource resourceItem;
	
	private Table table ;
	
	private List<ResourcePriceQp> container;
	
	private Contractresource counterpartyResource;
	
	private boolean updatePriceQP = false;
	
	 private  Label ResourceRef;
	
	public AddCommodityWindow(@Autowired ApplicationContext context)  {  
		super(); // Set window caption			
		center();
		
		itemService = context.getBean(ItemService.class);
		
		commodityService = context.getBean(CommodityService.class);
		
		contractresourceService = context.getBean(ContractresourceService.class);
		
		resourcePriceQPService = context.getBean(ResourcePriceQPService.class);
	
		priceComponentService = context.getBean(PriceComponentService.class);
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		ResourceRef = new Label();
		mainLayout.addComponent(ResourceRef);
		ResourceRef.setValue("Resource Ref.: ");
		// 表单布局
		GridLayout gridLayout = new GridLayout(4, 6);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");

		Label Commodity = new Label("Commodity");
		gridLayout.addComponent(Commodity, 0, 0);
		gridLayout.setComponentAlignment(Commodity, Alignment.MIDDLE_CENTER);
		CommodityValue = new ComboBox();
		ItemGroup CommodityValueGroup = new ItemGroup();
		CommodityValueGroup.setId(3);
		List<Item> CommodityValueList = itemService.findByItemGroup(CommodityValueGroup);
		BeanItemContainer<Item> CommodityValueContainer = new BeanItemContainer<Item>(Item.class);
		CommodityValueContainer.addAll(CommodityValueList);
		CommodityValue.setContainerDataSource(CommodityValueContainer);
		CommodityValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		CommodityValue.setItemCaptionPropertyId("name");
		CommodityValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(CommodityValue, 1, 0);
		

		Label Brand = new Label("Brand");
		gridLayout.addComponent(Brand, 2, 0);
		gridLayout.setComponentAlignment(Brand, Alignment.MIDDLE_CENTER);
		BrandValue = new ComboBox();
		BrandValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(BrandValue, 3, 0);
		
		Label CounterParty = new Label("CounterParty Resource:");
		gridLayout.addComponent(CounterParty, 0, 1);
		gridLayout.setComponentAlignment(Commodity, Alignment.MIDDLE_CENTER);
		CounterpartyResourceValue = new TextField();
		CounterpartyResourceValue.addValidator(new RegexpValidator("^\\d{1,10}$","The CounterParty Resource is a positive integer."));
		CounterpartyResourceValue.setEnabled(false);
		gridLayout.addComponent(CounterpartyResourceValue, 1, 1);
		
		EdidCounterparty = new Button("Edit");

		gridLayout.addComponent(EdidCounterparty, 2,1);
		
		EdidCounterparty.addClickListener(e -> {
			EditCounterpartyResourceWindow editCounterpartyResourceWindow = new EditCounterpartyResourceWindow(context);
			UI.getCurrent().addWindow(editCounterpartyResourceWindow);
			editCounterpartyResourceWindow.inint((com.bpt.entity.Commodity) BrandValue.getValue());
		});
		
		CounterpartyBal = new Label();
		gridLayout.addComponent(CounterpartyBal, 3, 1);

		Label Quantity = new Label("Quantity");
		gridLayout.addComponent(Quantity, 0, 2);
		gridLayout.setComponentAlignment(Quantity, Alignment.MIDDLE_CENTER);
		QuantityValue = new TextField();
		QuantityValue.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$","The Quantity is a Double and has 1-3 decimal places."));
		gridLayout.addComponent(QuantityValue, 1, 2);	
		
		HorizontalLayout ToleranceLayout = new HorizontalLayout();
		
		Label Tolerplus = new Label("+");
		TolerPlusValue = new TextField();
		TolerPlusValue.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$","The Plus is a Double and has 1-3 decimal places."));
		TolerPlusValue.setWidth("100");
		Label TolerMinus = new Label("%/-");
		TolerMinusValue = new TextField();
		TolerMinusValue.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$","The Minus is a Double and has 1-3 decimal places."));
		TolerMinusValue.setWidth("100");
		Label TolerEnd = new Label("%");
			
		ToleranceLayout.addComponent(Tolerplus);
		ToleranceLayout.addComponent(TolerPlusValue);
		ToleranceLayout.addComponent(TolerMinus);
		ToleranceLayout.addComponent(TolerMinusValue);
		ToleranceLayout.addComponent(TolerEnd);
		
		gridLayout.addComponent(ToleranceLayout, 2, 2 , 3,2);
		
		Label PriceShortForm = new Label("Price Short Form:");
		gridLayout.addComponent(PriceShortForm, 0, 3);
		gridLayout.setComponentAlignment(Commodity, Alignment.MIDDLE_CENTER);
		PriceShortFormValue = new TextField();
		PriceShortFormValue.addValidator(new StringLengthValidator("The Price Short Form must be 0-250 letters.", 0, 250, true));
		PriceShortFormValue.setWidth("300");
		gridLayout.addComponent(PriceShortFormValue, 1, 3, 2 , 3);
		
		
		Label PriceFormula = new Label("Final Price Formula");
		gridLayout.addComponent(PriceFormula, 0, 4);
		gridLayout.setComponentAlignment(PriceFormula, Alignment.MIDDLE_CENTER);
		PriceFormulaValue = new TextField();
		PriceFormulaValue.addValidator(new StringLengthValidator("The Final Price Formula must be 0-255 letters.", 0, 255, true));
		PriceFormulaValue.setEnabled(false);
		PriceFormulaValue.setWidth("300");
		gridLayout.addComponent(PriceFormulaValue, 1,4,2,4);
		
		Label Currency = new Label("Currency"); 
		gridLayout.addComponent(Currency, 0, 5);
		gridLayout.setComponentAlignment(Currency, Alignment.MIDDLE_CENTER);
		currencyValue = new ComboBox();
		ItemGroup currencyValueGroup = new ItemGroup();
		currencyValueGroup.setId(2);
		List<Item> currencyValueList = itemService.findByItemGroup(currencyValueGroup);
		BeanItemContainer<Item> currencyValueContainer = new BeanItemContainer<Item>(Item.class);
		currencyValueContainer.addAll(currencyValueList);
		currencyValue.setContainerDataSource(currencyValueContainer);
		currencyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		currencyValue.setItemCaptionPropertyId("name");
		currencyValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(currencyValue, 1, 5);;
		
		Button EdidFormula = new Button("Edit");
		gridLayout.addComponent(EdidFormula, 3,4);
		
		EdidFormula.addClickListener(e -> {
			EditPriceFormulaWindow addShipPartyWindow = new EditPriceFormulaWindow(context);
			addShipPartyWindow.initValue(PriceFormulaValue.getValue());
			UI.getCurrent().addWindow(addShipPartyWindow);
		});
		
		
		table = new Table();
		
		table.setCaption("QP Detail");
		
		table.setColumnHeader("priceIndexName","Index Name");
		table.setColumnHeader("periodType","QP Type");
		table.setColumnHeader("referenceEvent","QP Event");
		table.setColumnHeader("daysBefore","Before Days");
		table.setColumnHeader("daysAfter","After Days");
		
		table.addStyleName("components-inside");

		table.addContainerProperty("priceIndexName", Label.class,  null);
		table.addContainerProperty("periodType", ComboBox.class,  null);
		table.addContainerProperty("daysBefore",       TextField.class, null);
		table.addContainerProperty("daysAfter",        TextField.class,    null);
		table.addContainerProperty("referenceEvent", ComboBox.class,  null);

		table.setVisibleColumns("priceIndexName","periodType", "referenceEvent","daysBefore","daysAfter");
			
		
		// 提交
		submit = new Button("Submit");
		submit.setWidth("100px");
		
		mainLayout.addComponents(gridLayout,table, submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);
		
		initEvent();
	}
	
	private void rebuildQPtable() {
		// TODO Auto-generated method stub
		StringTokenizer st = new StringTokenizer(PriceFormulaValue.getValue(), "(,)+-*/"); 
		Vector elements = new Vector();
		List<PriceIndex> PriceComponentList = new Vector();
		while( st.hasMoreElements() ){
		    String element = st.nextToken().trim();
		    if(!element.equals("Round")){
		    	Pattern pattern = Pattern.compile("^(-?\\d+)(\\.\\d+)?"); 		    	
		    	if(!pattern.matcher(element).matches()){
		    		PriceIndex component = priceComponentService.findByComponentCode(element);
	    			if(component!=null){
	    				if(component.getComponentType().getId()==14){
	    					if(!elements.contains(element)){
		    					elements.addElement(element);
	    					}
	       					PriceComponentList.add(component);
		    			}
		    		}
		    	}
		    }
		}
		
		boolean tableupdate = false;
		
		if(container == null){
			container = new Vector();
		}
		for(ResourcePriceQp qp:container){
			boolean has = false;
			for(PriceIndex component:PriceComponentList){
				if(qp.getPriceIndexNameId().equals(component)){
					has = true;
					break;
				}
			}
			if(!has){
				container.remove(qp);
				tableupdate = true;
			}
		}
		
		for(PriceIndex component:PriceComponentList){
			boolean has = false;
			for(ResourcePriceQp qp:container){
				if(qp.getPriceIndexNameId().equals(component)){
					has = true;
					break;
				}
			}
			if(!has){
				ResourcePriceQp newQP = new ResourcePriceQp();
				newQP.setPriceIndexNameId(component);
				newQP.setContractresource(resourceItem);
				container.add(newQP);
				tableupdate = true;
			}
		}
		
		if(tableupdate){
			updatePriceQP = true;
			refreshQPTable();
		}

	}

	private void initEvent() {
		submit.addClickListener(e -> {
			
			try {
				QuantityValue.validate();
				TolerPlusValue.validate();
				TolerMinusValue.validate();
				PriceShortFormValue.validate();
				PriceFormulaValue.validate();
				CounterpartyResourceValue.validate();
				
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				
				QuantityValue.setValidationVisible(true);
				TolerPlusValue.setValidationVisible(true);
				TolerMinusValue.setValidationVisible(true);
				PriceShortFormValue.setValidationVisible(true);
				PriceFormulaValue.setValidationVisible(true);
				CounterpartyResourceValue.setValidationVisible(true);
			}
			
			submit.setEnabled(false);
			
			resourceItem.setCommodity((Commodity) BrandValue.getValue());
			resourceItem.setQuantity(new Double(QuantityValue.getValue() == null ? "0" : QuantityValue.getValue()));
			resourceItem.setBalQty(new Double(QuantityValue.getValue() == null ? "0" : QuantityValue.getValue()));
			resourceItem.setTolerancePlus(new Double(TolerPlusValue.getValue() == null ? "0" : TolerPlusValue.getValue()));
			resourceItem.setToleranceMinus(new Double(TolerMinusValue.getValue() == null ? "0" : TolerMinusValue.getValue()));
			resourceItem.setPriceDetail(PriceShortFormValue.getValue());
			resourceItem.setPriceFormula(PriceFormulaValue.getValue());
			resourceItem.setResourceRef(resourceItem.getContract().getContractId()+((Commodity)BrandValue.getValue()).getShortName());
			resourceItem.setCurrency((Item) currencyValue.getValue());
			resourceItem.setCounterpartyResource(contractresourceService.findByResourceRef(CounterpartyResourceValue.getValue()));
			
			contractresourceService.save(resourceItem);
			
			if(resourceItem.getCounterpartyResource()!=null){
				refreshCounterPartyResourceBal(resourceItem.getCounterpartyResource());
			}
			if(counterpartyResource !=null){
				refreshCounterPartyResourceBal(counterpartyResource);
			}
			
			for (Iterator i = table.getItemIds().iterator(); i.hasNext();) {
			    int iid = (Integer) i.next();
			    
			    com.vaadin.data.Item item = table.getItem(iid);
			    ComboBox periodTypeValue = (ComboBox) (item.getItemProperty("periodType").getValue());
			    ComboBox referenceEventValue = (ComboBox) (item.getItemProperty("referenceEvent").getValue());
			    TextField daysBefore = (TextField) (item.getItemProperty("daysBefore").getValue());
			    TextField daysAfter = (TextField) (item.getItemProperty("daysAfter").getValue());	    
			    
			    container.get(iid).setPeriodTypeId((Item) periodTypeValue.getValue());
			    container.get(iid).setReferenceEventId((Item) referenceEventValue.getValue());
			    
			    if(daysBefore.getValue()!=null && !daysBefore.getValue().isEmpty()){
			    	container.get(iid).setDayBefore(new Integer(daysBefore.getValue()));
			    }
			    if(daysAfter.getValue()!=null && !daysAfter.getValue().isEmpty()){
			    	container.get(iid).setDayAfter(new Integer(daysAfter.getValue()));
			    }
			    
			    resourcePriceQPService.save(container.get(iid));
			}
			
		    commitAfter();						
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
	
	public void initData(Contractresource resourceItem){
		this.resourceItem = resourceItem;
		if(resourceItem.getContract().getRoleId().getId() == 1){
			EdidCounterparty.setEnabled(false);;
		}
		if(resourceItem.getCommodity()!=null)
			CommodityValue.setValue(resourceItem.getCommodity().getGroup());
		if(resourceItem.getResourceRef()!=null){
			ResourceRef.setValue("Resource Ref.: "+resourceItem.getResourceRef());
		}else{
			ResourceRef.setValue("Resource Ref.: "+resourceItem.getContract().getContractId());
		}
		BrandValue.setValue(resourceItem.getCommodity());
		QuantityValue.setValue(resourceItem.getQuantity().toString());
		if(resourceItem.getTolerancePlus()!=null)
			TolerPlusValue.setValue(resourceItem.getTolerancePlus().toString());
		if(resourceItem.getToleranceMinus()!=null)
				TolerMinusValue.setValue(resourceItem.getToleranceMinus().toString());
		PriceShortFormValue.setValue(resourceItem.getPriceDetail()); ;
		PriceFormulaValue.setValue(resourceItem.getPriceFormula());;
		currencyValue.setValue(resourceItem.getCurrency());
		if(resourceItem.getCounterpartyResource()!=null)
			CounterpartyResourceValue.setValue(resourceItem.getCounterpartyResource().getResourceRef());
		counterpartyResource = resourceItem.getCounterpartyResource();
		
		PriceFormulaValue.addValueChangeListener(e -> {
			rebuildQPtable();
		});
		
		BrandValue.addValueChangeListener(e -> {
			if(BrandValue.getValue()!=null){
				ResourceRef.setValue("Resource Ref.: "+resourceItem.getContract().getContractId()+((Commodity)BrandValue.getValue()).getShortName());
			}
		});
		
		container = resourcePriceQPService.findByContractresource(resourceItem);
		refreshQPTable();
	}
	
	public void initNewData(Contractresource resourceItem){
		this.resourceItem = resourceItem;
		if(resourceItem.getContract().getRoleId().getId() == 1){
			EdidCounterparty.setEnabled(false);
		}
		TolerPlusValue.setValue(resourceItem.getTolerancePlus().toString());
		TolerMinusValue.setValue(resourceItem.getToleranceMinus().toString());
		ResourceRef.setValue("Resource Ref.: "+resourceItem.getContract().getContractId());
		PriceFormulaValue.addValueChangeListener(e -> {
			rebuildQPtable();
		});
		BrandValue.addValueChangeListener(e -> {
			ResourceRef.setValue("Resource Ref.: "+resourceItem.getContract().getContractId()+((Commodity)BrandValue.getValue()).getShortName());
		});
		table.setPageLength(table.getItemIds().size());
	}
	
	public void refreshPriceFormula(String formula){
		PriceFormulaValue.setValue(formula);;
	}

	public void refreshCounterPartyResourceBal(Contractresource resource){
		Double useAmount = contractresourceService.findCounterPartyAmnout(resource);
		if(useAmount !=null){
			resource.setBalQty(resource.getQuantity() - useAmount);
		}else{
			resource.setBalQty(resource.getQuantity());
		}
		contractresourceService.save(resource);
	}
    //提交后关闭
	public void commitAfter() {
		close();	
		ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
		view.getMainSheet().refreshCommodity();
	}
	
	private void refreshQPTable(){
		table.removeAllItems();
		
		for (int i=0; i<container.size(); i++) {
			ResourcePriceQp elementData = container.get(i);
			Label priceIndexName = new Label(elementData.getPriceIndexNameId().getComponentCode());
		    ComboBox periodTypeValue = new ComboBox();
				ItemGroup periodTypeValueGroup = new ItemGroup();
				periodTypeValueGroup.setId(16);
				List<Item> periodTypeValueList = itemService.findByItemGroup(periodTypeValueGroup);
				BeanItemContainer<Item> periodTypeValueContainer = new BeanItemContainer<Item>(Item.class);
				periodTypeValueContainer.addAll(periodTypeValueList);
				periodTypeValue.setContainerDataSource(periodTypeValueContainer);
				periodTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
				periodTypeValue.setItemCaptionPropertyId("name");	
				periodTypeValue.setValue(elementData.getPeriodTypeId());
				
		    ComboBox referenceEventValue = new ComboBox();
				ItemGroup referenceEventValueGroup = new ItemGroup();
				referenceEventValueGroup.setId(9);
				List<Item> referenceEventValueGroupList = itemService.findByItemGroup(referenceEventValueGroup);
				BeanItemContainer<Item> referenceEventValueGroupListContainer = new BeanItemContainer<Item>(Item.class);
				referenceEventValueGroupListContainer.addAll(referenceEventValueGroupList);
				referenceEventValue.setContainerDataSource(referenceEventValueGroupListContainer);
				referenceEventValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
				referenceEventValue.setItemCaptionPropertyId("name");	
				referenceEventValue.setValue(elementData.getReferenceEventId());
				
			TextField daysBefore;
		    	if(elementData.getDayBefore()!=null)
		    		daysBefore = new TextField(elementData.getDayBefore().toString());
		    	else daysBefore = new TextField();
			
			TextField daysAfter;
		    	if(elementData.getDayAfter()!=null)
		    		daysAfter = new TextField(elementData.getDayAfter().toString());
		    	else daysAfter = new TextField();
		    	
		    	periodTypeValue.addValueChangeListener(e -> {
		    		Item item = (Item) periodTypeValue.getValue();
		    		if(item.getId() == 21 || item.getId() == 22 ){
		    			daysBefore.setEnabled(true);
		    			daysAfter.setEnabled(true);
		    		}else{
		    			daysBefore.setValue("");
		    			daysAfter.setValue("");	
		    			daysBefore.setEnabled(false);
		    			daysAfter.setEnabled(false);
		    		}
		    	});
		    	
		    	if(elementData.getPeriodTypeId()!=null){	
		    		if(elementData.getPeriodTypeId().getId() == 22 || elementData.getPeriodTypeId().getId() == 21 ){
		    			daysBefore.setEnabled(true);
		    			daysAfter.setEnabled(true);
		    		}else{
		    			daysBefore.setValue("");;
		    			daysAfter.setValue("");	
		    			daysBefore.setEnabled(false);
		    			daysAfter.setEnabled(false);
		    		}
		    	}
		    	
	    		table.addItem(new Object[] {priceIndexName, periodTypeValue,
				  referenceEventValue, daysBefore , daysAfter }, new Integer(i));
	    		
			}
			table.setPageLength(table.getItemIds().size());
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
		
	
}
