package com.bpt.ui.view.physical.Contract.MainDetail;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.regex.Pattern;

import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.PriceComponentDetail;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ItemService;
import com.bpt.service.PriceComponentDetailService;
import com.bpt.service.PriceComponentService;
import com.bpt.service.ResourcePriceQPService;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class EditPriceComponentWindow extends Window  {
	public final static String ADD_TradePriceComponent_VIEW = "addTradePriceCompnent";
	
	private PriceComponentDetailService priceComponentDetailService;
	
	private PriceComponentService priceComponentService;
	
	
	
	private ItemService itemService;
	
	private ComboBox ComponentNameValue;
	
	private TextField PriceFormulaValue;
	
	private TextField PrecisionValue;
	
	private ComboBox uomTypeValue;
	
	private Item PriceType;
	// 提交
	private Button submitButton;
	
	private Table table;
	
	// 返回
	private Button back;
	
	private ApplicationContext context;
	
	private ResourcePriceQPService resourcePriceQPService;
	
	private ContractResourcePrice contractResourcePrice;
	
	private ContractShipmentEventService contractShipmentEventService;
	
	private List<ResourcePriceQp> container;

	private boolean updatePriceQP = false;
	
	private Contractresource contractResource;
	
	private Set<String> priceSet = new HashSet<String>();
	
	public EditPriceComponentWindow(@Autowired ApplicationContext context) {
		super(); // Set window caption			
		center();
		
		this.context = context;
		priceComponentDetailService = context.getBean(PriceComponentDetailService.class);
		resourcePriceQPService = context.getBean(ResourcePriceQPService.class);
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		itemService =  context.getBean(ItemService.class);
		priceComponentService = context.getBean(PriceComponentService.class);

		Panel panel = new Panel();
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		
		GridLayout gridLayout = new GridLayout(3, 4);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");
		
		Label ComponentName = new Label("Component Name");
		gridLayout.addComponent(ComponentName, 0,0);
		
		ComponentNameValue = new ComboBox();
		gridLayout.addComponent(ComponentNameValue, 1, 0);
		
		ComponentNameValue.addValueChangeListener(e -> {
			try {
				ComponentNameValue.validate();
				submitButton.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				ComponentNameValue.setValidationVisible(true);
				submitButton.setEnabled(false);
			}
		});
		
		Label PriceFormula = new Label("Component Detail");
		gridLayout.addComponent(PriceFormula, 0,1);
		PriceFormulaValue = new TextField();
		PriceFormulaValue.addValidator(new StringLengthValidator("The Component Detail Form must be 0-255 characters.", 0, 255, true));
		PriceFormulaValue.setEnabled(false);
		PriceFormulaValue.setWidth("500");
		gridLayout.addComponent(PriceFormulaValue, 1,1);
		
		PriceFormulaValue.addValueChangeListener(e -> {
			try {
				PriceFormulaValue.validate();
				submitButton.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				PriceFormulaValue.setValidationVisible(true);
				submitButton.setEnabled(false);
			}
			
			if(PriceFormulaValue.getValue()!=null)
				rebuildQPtable();
		});
		
		Button EdidFormula = new Button("Edit");
		gridLayout.addComponent(EdidFormula, 2,1);
		
		EdidFormula.addClickListener(e -> {
			EditPriceFormulaWindow addShipPartyWindow = new EditPriceFormulaWindow(context);
			addShipPartyWindow.initValue(PriceFormulaValue.getValue());
			addShipPartyWindow.setWidth("800");
			UI.getCurrent().addWindow(addShipPartyWindow);
		});
		
		Label uomType = new Label("UOM Type");
		gridLayout.addComponent(uomType, 0,2);
		
		uomTypeValue = new ComboBox();
		ItemGroup uomTypeValueGroup = new ItemGroup();
		uomTypeValueGroup.setId(ItemConstants.GROUP_UOM_TYPE);
		List<Item> uomTypeValueList = itemService.findByItemGroup(uomTypeValueGroup);
		BeanItemContainer<Item> uomTypeValueContainer = new BeanItemContainer<Item>(Item.class);
		uomTypeValueContainer.addAll(uomTypeValueList);
		uomTypeValue.setContainerDataSource(uomTypeValueContainer);
		uomTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		uomTypeValue.setItemCaptionPropertyId("name");
		uomTypeValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(uomTypeValue, 1, 2);
		
		
		Label precision = new Label("Precision");
		gridLayout.addComponent(precision, 0,3);
		PrecisionValue = new TextField();
		PrecisionValue.addValidator(new RegexpValidator("^\\d{1,10}$","The Precision is a positive integer."));
		PrecisionValue.setWidth("300");
		gridLayout.addComponent(PrecisionValue, 1,3);
		
		PrecisionValue.addValueChangeListener(e -> {
			try {
				PrecisionValue.validate();
				submitButton.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				PrecisionValue.setValidationVisible(true);
				submitButton.setEnabled(false);
			}
		});
		
		mainLayout.addComponent(gridLayout);
				
		
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setCaption("QP Detail");
		
		table.setColumnHeader("priceIndexName","Index Name");
		table.setColumnHeader("precision","Index Precision");
		table.setColumnHeader("periodType","QP Type");
		table.setColumnHeader("referenceEvent","QP Event");
		table.setColumnHeader("daysBefore","Before Days");
		table.setColumnHeader("daysAfter","After Days");
		table.setColumnHeader("dateStart","Start Date");
		table.setColumnHeader("dateEnd","End Date");
		
		table.addStyleName("components-inside");

		table.addContainerProperty("priceIndexName", Label.class, null);
		table.addContainerProperty("precision", TextField.class, null);
		table.addContainerProperty("periodType", ComboBox.class, null);
		table.addContainerProperty("daysBefore", TextField.class, null);
		table.addContainerProperty("daysAfter", TextField.class, null);
		table.addContainerProperty("dateStart", DateField.class, null);
		table.addContainerProperty("dateEnd", DateField.class, null);
		table.addContainerProperty("referenceEvent", ComboBox.class,  null);

		table.setVisibleColumns("priceIndexName","precision","periodType", "referenceEvent","daysBefore","daysAfter","dateStart","dateEnd");
		table.setPageLength(table.getItemIds().size());
		mainLayout.addComponent(table);
		// 提交
		submitButton = new Button("Submit");
		submitButton.addStyleName("erp-btn erp-dark");
		//submitButton.setWidth("100px");
		
		mainLayout.addComponents(submitButton);
		mainLayout.setComponentAlignment(submitButton, Alignment.MIDDLE_CENTER);
		
		submitButton.addClickListener(e -> {
			
			submitButton.setEnabled(false);
			if(contractResourcePrice.getId() == null){
				PriceComponentDetail priceComponentDetail = (PriceComponentDetail)ComponentNameValue.getValue();
				if (priceComponentDetail != null) {
					contractResourcePrice.setComponentName(priceComponentDetail.getComponentName());
					
					if (priceSet.contains(priceComponentDetail.getComponentName())) {
						Notification.show(priceComponentDetail.getComponentName() + " already exists.");
						return ;
					}
				}
			}
			
			contractResourcePrice.setComponentDetail(PriceFormulaValue.getValue());
			contractResourcePrice.setUomType((Item) uomTypeValue.getValue());
			if (!StringUtils.isTrimEmpty(PrecisionValue.getValue()))
				contractResourcePrice.setPrecision(new Integer(PrecisionValue.getValue()));
					
//			if(contractResourcePrice.getContractResource().getId()==null){
//				contractResourcePrice.setContractResource(null);
//			}
//			
			//保存资源价格信息
//			contractResourcePrice = contractresourcePriceService.save(contractResourcePrice);
//			contractResourcePrice.setContractResource(contractResource);
			


			
			//BE-252 不再直接单独存储QP价格信息
			//resourcePriceQPService.deleteByContractResourcePrice(contractResourcePrice);
			
			for (Iterator i = table.getItemIds().iterator(); i.hasNext();) {
			    int iid = (Integer) i.next();
			    
			    com.vaadin.data.Item item = table.getItem(iid);
			    ComboBox periodTypeValue = (ComboBox) (item.getItemProperty("periodType").getValue());
			    ComboBox referenceEventValue = (ComboBox) (item.getItemProperty("referenceEvent").getValue());
			    TextField daysBefore = (TextField) (item.getItemProperty("daysBefore").getValue());
			    TextField daysAfter = (TextField) (item.getItemProperty("daysAfter").getValue());	
			    Label indexName = (Label) (item.getItemProperty("priceIndexName").getValue());
			    DateField startDate = (DateField) (item.getItemProperty("dateStart").getValue());	
			    DateField endDate = (DateField) (item.getItemProperty("dateEnd").getValue());	
			    TextField precisionValue = (TextField) (item.getItemProperty("precision").getValue());
			    
			    try {
			    	precisionValue.validate();
			    	periodTypeValue.validate();
				} catch (InvalidValueException invalidValueException) {
					Notification.show(invalidValueException.getMessage());
					precisionValue.setValidationVisible(true);
					periodTypeValue.setValidationVisible(true);
					submitButton.setEnabled(true);
					
					return ;
				}
			    
			    PriceIndex priceIndex = priceComponentService.findByComponentCode(indexName.getValue());
			    ResourcePriceQp resourcePriceQp = container.get(iid);
			    if (periodTypeValue != null)
			    	resourcePriceQp.setPeriodTypeId((Item) periodTypeValue.getValue());
			    if (referenceEventValue != null)
			    resourcePriceQp.setReferenceEventId((Item) referenceEventValue.getValue());
			    if (priceIndex != null)
			    	resourcePriceQp.setPriceIndexName(priceIndex.getComponentCode());
			    resourcePriceQp.setPriceIndexNameId(priceIndex);
			    if(precisionValue.getValue()!=null){
			    	resourcePriceQp.setPrecisionValue(NumberUtils.toInt(precisionValue.getValue()));
			    }
			    
			    if(daysBefore.getValue()!=null && !daysBefore.getValue().isEmpty()){
			    	resourcePriceQp.setDayBefore(new Integer(daysBefore.getValue()));
			    }
			    if(daysAfter.getValue()!=null && !daysAfter.getValue().isEmpty()){
			    	resourcePriceQp.setDayAfter(new Integer(daysAfter.getValue()));
			    }
			    

			    resourcePriceQp.setStartDay(startDate.getValue());
			    resourcePriceQp.setEndDay(endDate.getValue());
			    
			    //BE-252 数据不直接入库 存储在关联的price对象中
			    contractResourcePrice.addResourcePriceQp(resourcePriceQp);
			   // resourcePriceQPService.save(resourcePriceQp);
			}


			//保存价格信息至当前的资源单对象中
			if (contractResourcePrice.getId()!=null){
				//更新操作时
				this.contractResource.updateContractResourcePrice(contractResourcePrice);
			}else{
				//新增操作时
				this.contractResource.addContractResourcePrice(contractResourcePrice);
			}
			
			//刷新父页面
			ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
			
			if(contractResourcePrice.getPriceType().getName().equals("Provisional Price")){
				view.getMainSheet().getAddShipPartyWindow().refreshProvisionalPriceTable(contractResource.getContractResourcePrices());
			}
//			
			if(contractResourcePrice.getPriceType().getName().equals("Final Price")){
				view.getMainSheet().getAddShipPartyWindow().refreshFinalPriceTable(contractResource.getContractResourcePrices());
			}
			
			close();
		});
		
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);
	}
	
	public void initValue(ContractResourcePrice contractResourcePrice,Contractresource resourceItem){
		this.contractResourcePrice = contractResourcePrice; 
		this.contractResource = resourceItem;//contractResourcePrice.getContractResource();
		this.priceSet = priceSet;
		List<PriceComponentDetail> ComponentNameList = priceComponentDetailService.findByComponentType(contractResourcePrice.getPriceType());
		BeanItemContainer<PriceComponentDetail> ComponentNameContainer = new BeanItemContainer<PriceComponentDetail>(PriceComponentDetail.class);
		ComponentNameContainer.addAll(ComponentNameList);
		if (!ObjectUtils.isEmpty(ComponentNameList)) {
			for (PriceComponentDetail detail : ComponentNameList) {
				if (!StringUtils.equals(contractResourcePrice.getComponentName(), detail.getComponentName()) 
						&& priceSet.contains(detail.getComponentName()))
					ComponentNameContainer.removeItem(detail);
			}
		}
		ComponentNameValue.setContainerDataSource(ComponentNameContainer);
		ComponentNameValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		ComponentNameValue.setItemCaptionPropertyId("componentName");
		ComponentNameValue.setNullSelectionAllowed(false);
		
		ComponentNameValue.addValueChangeListener(e -> {
			PriceComponentDetail priceComponentDetail = (PriceComponentDetail)ComponentNameValue.getValue();
			PriceFormulaValue.setValue(priceComponentDetail.getComponentDetail());
		});
		
		ComponentNameValue.setValue(priceComponentDetailService.findByComponentNameAndType(contractResourcePrice.getComponentName(),contractResourcePrice.getPriceType()));
		uomTypeValue.setValue(contractResourcePrice.getUomType());
		if (contractResourcePrice.getPrecision() != null)
			PrecisionValue.setValue(contractResourcePrice.getPrecision().toString());
		PriceFormulaValue.setValue(contractResourcePrice.getComponentDetail());
		container = resourcePriceQPService.findByContractResourcePrice(contractResourcePrice);
		if(container!=null&&container.size()>0){
			refreshQPTable();
		}else{
			rebuildQPtable();
		}
	}
	
	public void initNewValue(Item PriceType, Contractresource resourceItem, Set<String> priceSet){
		this.contractResourcePrice = new ContractResourcePrice(); 
		contractResourcePrice.setPriceType(PriceType);
		this.contractResource = resourceItem;
		contractResourcePrice.setContractResource(resourceItem);
		this.PriceType = PriceType;
		this.priceSet = priceSet;
		List<PriceComponentDetail> ComponentNameList = priceComponentDetailService.findByComponentType(PriceType);
		BeanItemContainer<PriceComponentDetail> ComponentNameContainer = new BeanItemContainer<PriceComponentDetail>(PriceComponentDetail.class);
		ComponentNameContainer.addAll(ComponentNameList);
		if (!ObjectUtils.isEmpty(ComponentNameList)) {
			for (PriceComponentDetail detail : ComponentNameList) {
				if (priceSet.contains(detail.getComponentName()))
					ComponentNameContainer.removeItem(detail);
			}
		}
		ComponentNameValue.setContainerDataSource(ComponentNameContainer);
		ComponentNameValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		ComponentNameValue.setItemCaptionPropertyId("componentName");
		ComponentNameValue.setNullSelectionAllowed(false);
		
		ComponentNameValue.addValueChangeListener(e -> {
			PriceComponentDetail priceComponentDetail = (PriceComponentDetail)ComponentNameValue.getValue();
			if(priceComponentDetail.getComponentDetail()!=null){
				PriceFormulaValue.setValue(priceComponentDetail.getComponentDetail());
			}else{
				PriceFormulaValue.setValue("");
			}
		});
	}
	
	private void refreshQPTable(){
		table.removeAllItems();
		for (int i=0; i<container.size(); i++) {
			ResourcePriceQp elementData = container.get(i);
			Label priceIndexName = new Label(elementData.getPriceIndexNameId().getComponentCode());
			TextField precision = new TextField();
			precision.setRequired(true);
			precision.setRequiredError("The Precision can not be null.");
			precision.addValidator(new RegexpValidator("^\\d{1,10}$","The Precision is a positive integer."));
			if(elementData.getPrecisionValue()!=null)
				precision.setValue(elementData.getPrecisionValue().toString());
			precision.addValueChangeListener(e -> {
				try {
					precision.validate();
					submitButton.setEnabled(true);
				} catch (InvalidValueException invalidValueException) {
					Notification.show(invalidValueException.getMessage());
					precision.setValidationVisible(true);
					submitButton.setEnabled(false);
				}
			});
			
			
		    ComboBox periodTypeValue = new ComboBox();
		    periodTypeValue.setRequired(true);
			periodTypeValue.setRequiredError("The QP Type can not be null.");
			ItemGroup periodTypeValueGroup = new ItemGroup();
			periodTypeValueGroup.setId(ItemConstants.GROUP_QUOTATION_PERIOD_TYPE);
			List<Item> periodTypeValueList = itemService.findByItemGroup(periodTypeValueGroup);
			BeanItemContainer<Item> periodTypeValueContainer = new BeanItemContainer<Item>(Item.class);
			periodTypeValueContainer.addAll(periodTypeValueList);
			periodTypeValue.setContainerDataSource(periodTypeValueContainer);
			periodTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
			periodTypeValue.setItemCaptionPropertyId("name");	
			periodTypeValue.setValue(elementData.getPeriodTypeId());
			
			periodTypeValue.addValueChangeListener(e -> {
				try {
					periodTypeValue.validate();
					submitButton.setEnabled(true);
				} catch (InvalidValueException invalidValueException) {
					Notification.show(invalidValueException.getMessage());
					periodTypeValue.setValidationVisible(true);
					submitButton.setEnabled(false);
				}
			});
				
			ComboBox referenceEventValue = new ComboBox();
		    ItemGroup referenceEventValueGroup = new ItemGroup();
		    referenceEventValueGroup.setId(ItemConstants.GROUP_QP_EVENT_TYPE);
			List<Item> referenceEventValueList = itemService.findByItemGroup(referenceEventValueGroup);
			BeanItemContainer<Item> referenceEventValueContainer = new BeanItemContainer<Item>(Item.class);
			referenceEventValueContainer.addAll(referenceEventValueList);
			referenceEventValue.setContainerDataSource(referenceEventValueContainer);
			referenceEventValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
				referenceEventValue.setItemCaptionPropertyId("name");	
				referenceEventValue.setValue(elementData.getReferenceEventId());
				
			TextField daysBefore = new TextField();
		    	
		    	daysBefore.addValidator(new RegexpValidator("^\\d{1,10}$","The Before Days Value is a positive Integer"));
		    	daysBefore.addValueChangeListener(e -> {
			        try {
			        	daysBefore.validate();
			        	submitButton.setEnabled(true);
			        	
			        } catch (InvalidValueException e2) {
			            Notification.show(e2.getMessage());
			            daysBefore.setValidationVisible(true);
			            submitButton.setEnabled(false);
			        }
				});
		    	
			TextField daysAfter = new TextField();
		    	
		    daysAfter.addValidator(new RegexpValidator("^\\d{1,10}$","The After Days Value is a positive Integer"));
		    daysAfter.addValueChangeListener(e -> {
			      try {
			        daysAfter.validate();
			        submitButton.setEnabled(true);
			      } catch (InvalidValueException e2) {
			        Notification.show(e2.getMessage());
			        daysAfter.setValidationVisible(true);
			         submitButton.setEnabled(false);
			      }
				});
		    	
		    DateField startDate = new DateField();
		    
		    DateField EndDay = new DateField();
		    	
		    periodTypeValue.addValueChangeListener(e -> {
		    	Item item = (Item) periodTypeValue.getValue();
		    	if(item.getId() == ItemConstants.ITEM_QP_Continue_Period || item.getId() == ItemConstants.ITEM_QP_UnContinue_Period ||
		    			item.getId() == ItemConstants.ITEM_QP_Continue_Index || item.getId() == ItemConstants.ITEM_QP_UnContinue_Index){
		    		daysBefore.setEnabled(true);
		    		daysAfter.setEnabled(true);
		    		startDate.setEnabled(false);
		    		EndDay.setEnabled(false);
		    		startDate.setValue(null);
		    		EndDay.setValue(null);
		    		if(elementData.getDayAfter()!=null)
		    			daysAfter.setValue(elementData.getDayAfter().toString());
		    		if(elementData.getDayBefore()!=null)
		    			daysBefore.setValue(elementData.getDayBefore().toString());
		    		referenceEventValue.setEnabled(true);
		    	}else if(item.getId() == ItemConstants.ITEM_QP_Event_Month || item.getId() == ItemConstants.ITEM_QP_Event_MonthPlus1
	    				|| item.getId() == ItemConstants.ITEM_QP_Event_MonthPlus2|| item.getId() == ItemConstants.ITEM_QP_Event_MonthPlus3	
	    				|| item.getId() == ItemConstants.ITEM_QP_Event_MonthPlus4){
		    		daysBefore.setValue("");
		    		daysAfter.setValue("");	
		    		daysBefore.setEnabled(false);
		    		daysAfter.setEnabled(false);
		    		startDate.setEnabled(false);
		    		EndDay.setEnabled(false);
		    		startDate.setValue(null);
		    		EndDay.setValue(null);
		    		referenceEventValue.setEnabled(true);
		    	}else if(item.getId() == ItemConstants.ITEM_QP_Date_Range ){
		    		startDate.setEnabled(true);
		    		EndDay.setEnabled(true);
	    			startDate.setValue(elementData.getStartDay());
	    			EndDay.setValue(elementData.getEndDay());
		    		daysBefore.setEnabled(false);
		    		daysAfter.setEnabled(false);
		    		referenceEventValue.setValue(null);
		    		referenceEventValue.setEnabled(false);
		    	}
		    	});
		    	
		    	if(elementData.getPeriodTypeId()!=null){	
		    		if(elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Continue_Period || elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_UnContinue_Period ||
		    				elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Continue_Index || elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_UnContinue_Index	){
		    			daysBefore.setEnabled(true);
		    			daysAfter.setEnabled(true);
		    			startDate.setEnabled(false);
		    			EndDay.setEnabled(false);
		    			startDate.setValue(null);
		    			EndDay.setValue(null);
		    			if(elementData.getDayAfter()!=null)
		    				daysAfter.setValue(elementData.getDayAfter().toString());
		    			if(elementData.getDayBefore()!=null)
		    				daysBefore.setValue(elementData.getDayBefore().toString());
		    			referenceEventValue.setEnabled(true);
		    		}else if(elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_Month || elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus1
		    				|| elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus2|| elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus3	
		    				|| elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus4){
		    			daysBefore.setValue("");
		    			daysAfter.setValue("");	
		    			daysBefore.setEnabled(false);
		    			daysAfter.setEnabled(false);
		    			startDate.setEnabled(false);
		    			EndDay.setEnabled(false);
		    			startDate.setValue(null);
		    			EndDay.setValue(null);
		    			referenceEventValue.setEnabled(true);
		    		}else if(elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Date_Range ){
		    			startDate.setEnabled(true);
		    			EndDay.setEnabled(true);
		    			startDate.setValue(elementData.getStartDay());
		    			EndDay.setValue(elementData.getEndDay());
		    			daysBefore.setEnabled(false);
		    			daysAfter.setEnabled(false);
		    			referenceEventValue.setValue(null);
		    			referenceEventValue.setEnabled(false);
		    		}
		    	}
		    	
	    		table.addItem(new Object[] {priceIndexName, precision, periodTypeValue,
				  referenceEventValue, daysBefore , daysAfter,startDate,EndDay }, new Integer(i));
	    		
			}
			table.setPageLength(table.getItemIds().size());
		}

    private void rebuildQPtable() {
        // TODO Auto-generated method stub
        StringTokenizer st = new StringTokenizer(PriceFormulaValue.getValue(), "(,)+-*/"); 
        Vector elements = new Vector();
        List<PriceIndex> PriceComponentList = new Vector();
        while( st.hasMoreElements() ){
            String element = st.nextToken().trim();
            if(!element.equals("Round")&&!element.equals("Max")){
                Pattern pattern = Pattern.compile("^(-?\\d+)(\\.\\d+)?");                 
                if(!pattern.matcher(element).matches()){
                    PriceIndex component = priceComponentService.findByComponentCode(element);
                    if(component!=null){
                        if(component.getComponentType().getId()==14){
                            if(!elements.contains(element)){
                                elements.addElement(element);
                                PriceComponentList.add(component);
                            }
                        }
                    }
                }
            }
        }
        
        boolean tableupdate = false;
        
        if(container == null){
            container = new Vector();
        }
        
        List<ResourcePriceQp> newContainer = new Vector();
        
        newContainer.addAll(container);
        
        for(ResourcePriceQp qp:container){
            boolean has = false;
            for(PriceIndex component:PriceComponentList){
                if(qp.getPriceIndexNameId().equals(component)){
                    has = true;
                    break;
                }
            }
            if(!has){
            	newContainer.remove(qp);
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
                newQP.setContractResourcePrice(contractResourcePrice);
                newContainer.add(newQP);
                tableupdate = true;
            }
        }
        
        container = newContainer;

        if(tableupdate){
            updatePriceQP = true;
            refreshQPTable();
        }
 
    }
    
    public void refreshPriceFormula(String formula){
        PriceFormulaValue.setValue(formula);;
    }
}
