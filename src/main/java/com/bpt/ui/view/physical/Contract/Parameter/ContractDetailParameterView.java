package com.bpt.ui.view.physical.Contract.Parameter;

import java.text.DecimalFormat;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.service.CommodityTypicalValueService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.PriceComponentService;
import com.bpt.service.ResourceComponentService;
import com.bpt.ui.component.ERPPanel;
import com.vaadin.data.Property;
import com.vaadin.data.Property.ValueChangeEvent;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class ContractDetailParameterView extends CustomComponent {


	private GridLayout grid;
	private ApplicationContext context;
	private TextField searchText;
	
	private Contract contract;

	private ContractresourceService contractresourceService;
	
	private CommodityTypicalValueService commodityTypicalValueService;
	
	private ContractShipmentEventService contractShipmentEventService;
	
	private ResourceComponentService resourceComponentService;
	
	private PriceComponentService priceComponentService;
	
	private Boolean isSell;
	
	// 主布局
	private VerticalLayout mainLayout ;
			
	public ContractDetailParameterView(@Autowired ApplicationContext context) {
		this.context = context;
		contract = new Contract();
		
		contractresourceService = context.getBean(ContractresourceService.class);
		
		commodityTypicalValueService = context.getBean(CommodityTypicalValueService.class);
		
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		
		priceComponentService = context.getBean(PriceComponentService.class);
		
		resourceComponentService = context.getBean(ResourceComponentService.class);
		
		setCaption("Parameter");	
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
		
		if(contract.getRoleId().getId() == 1){
			isSell = false;
		}else{
			isSell = true;
		}
		
		mainLayout.removeAllComponents();
		
		List<Contractresource> resourceList = contractresourceService.findByContract(contract);
		
		List<ContractShipmentEvent> shipeventList = contractShipmentEventService.findByContractAndParamenterUpdateNeed(contract,1);
		

		Item contractEvent = new Item();
		contractEvent.setId(26); 
		
		ContractShipmentEvent contractShipEvent  = contractShipmentEventService.findByContractAndEventId(contract,contractEvent);
		
	
		//标题
		int i = 1;
		for(Contractresource resourceItem:resourceList){
			//自定义容器
			ERPPanel panel = new ERPPanel();
			panel.setHeight("");
			panel.setPanelHeight("200");
			panel.setWidth("100%");
			//panel.addStyleName("erp-pull-left erp-mr-15");
			mainLayout.addComponent(panel);
			
			
			List<ContractShipmentEvent> resourceeventList = new Vector() ;
			if(resourceItem.getCounterpartyResource() !=null){
				resourceeventList = contractShipmentEventService.findByContractAndParamenterUpdateNeed(resourceItem.getCounterpartyResource().getContract(),1);
			}
			
			//Label Commodity = new Label();
			//Commodity.addStyleName("erp-fs-14 erp-pull-left");
			if(!isSell){
				//Commodity.setValue("Commodity "+i+" Resource Id:"+resourceItem.getResourceRef());
				panel.setHeader("Commodity "+i+" Resource Id:"+resourceItem.getResourceRef());
			}else{
				if(resourceItem.getCounterpartyResource()!=null){
				//	Commodity.setValue("Commodity "+i+" Batch Id:"+resourceItem.getResourceRef()+" Resource Id:"+resourceItem.getCounterpartyResource().getResourceRef());
					panel.setHeader("Commodity "+i+" Batch Id:"+resourceItem.getResourceRef()+" Resource Id:"+resourceItem.getCounterpartyResource().getResourceRef());
				}else{
				//	Commodity.setValue("Commodity "+i+" Batch Id:"+resourceItem.getResourceRef()+" No Resource Allocate.");
					panel.setHeader("Commodity "+i+" Batch Id:"+resourceItem.getResourceRef()+" No Resource Allocate.");
				}
			}
			//operation.addComponent(Commodity);
			
			List<CommodityTypicalValue> typicalValueList = commodityTypicalValueService.findByCommodity(resourceItem.getCommodity());
			
			
			
			//save按钮
			Button save = new Button("Save");
			save.addStyleName("erp-btn erp-dark erp-mr-5");
			panel.addHeaderComponents(save);
			//add按钮
			Button addOneRow = new Button("Add Component");
			addOneRow.addStyleName("erp-btn erp-primary");
			panel.addBottomComponents(addOneRow, null);
			
			
			
			//表格
			Table table = new Table();
			table.addStyleName("erp-table erp-table-striped erp-mb-10");
			table.setColumnHeader("ParameterName","Parameter Name");
			table.setColumnHeader("TypicalValue","Typical Value");
			table.setColumnHeader("MaxValue","Max Value");
			table.setColumnHeader("MinValue","Min Value");
			
			BeanItemContainer<PriceIndex> elementName = new BeanItemContainer<PriceIndex>(PriceIndex.class);
			Item componentGroup = new Item();
			componentGroup.setId(15);
			elementName.addAll(priceComponentService.findByComponentType(componentGroup));
			
			table.addStyleName("components-inside");
			
			table.addContainerProperty("ParameterName", ComboBox.class, null);
			table.addContainerProperty("TypicalValue", Label.class, null);
			table.addContainerProperty("MaxValue", TextField.class, null);
			table.addContainerProperty("MinValue", TextField.class, null);
			
			ComboBox ParameterName = new ComboBox();
			ParameterName.setContainerDataSource(elementName);
			ParameterName.setItemCaptionMode(ItemCaptionMode.PROPERTY);
			ParameterName.setItemCaptionPropertyId("componentCode");	
			PriceIndex WMT = priceComponentService.findById(4);
			ParameterName.setValue(WMT);
			ParameterName.setEnabled(false);
			Label TypicalValue = new Label();
			Double maxQuantity = resourceItem.getQuantity()*(1+resourceItem.getTolerancePlus()/100);
			TextField MaxValue = new TextField(maxQuantity.toString());
			MaxValue.setValue(df.format(maxQuantity));
			MaxValue.setEnabled(false);
			Double minQuantity = resourceItem.getQuantity()*(1-resourceItem.getToleranceMinus()/100);
			TextField MinValue = new TextField();
			MinValue.setValue(df.format(minQuantity));
			MinValue.setEnabled(false);
			
			List<Object> titleList = new Vector();
			titleList.add(ParameterName);
			titleList.add(TypicalValue);
			titleList.add(MaxValue);
			titleList.add(MinValue);
			
			List<Object> visableList = new Vector();
			visableList.add("ParameterName");
			visableList.add("TypicalValue");
			visableList.add("MaxValue");
			visableList.add("MinValue");
			
			if(!isSell){
				if(shipeventList.size()>0){
					for(ContractShipmentEvent shipevent:shipeventList){
						ResourceComponent resourcecomponent = resourceComponentService.findByContractresourceAndEventAndPriceComponent(resourceItem,shipevent, WMT);			
						table.setColumnHeader(shipevent.getEventName(),shipevent.getEventName());
						table.addContainerProperty(shipevent.getEventName(), TextField.class,  null);
						TextField oneTextField = new TextField();
						if(resourcecomponent!=null && resourcecomponent.getValue()!=null)
							oneTextField.setValue(df.format(resourcecomponent.getValue()));
						titleList.add(oneTextField);
						visableList.add(shipevent.getEventName());
					}
				}
			}else{
				if(resourceeventList !=null){
					for(ContractShipmentEvent shipevent:resourceeventList){
						ResourceComponent resourcecomponent = resourceComponentService.findByContractresourceAndEventAndPriceComponent(resourceItem,shipevent, WMT);			
						table.setColumnHeader(shipevent.getEventName(),shipevent.getEventName());
						table.addContainerProperty(shipevent.getEventName(), TextField.class,  null);
						TextField oneTextField = new TextField();
						if(resourcecomponent!=null && resourcecomponent.getValue()!=null)
							oneTextField.setValue(df.format(resourcecomponent.getValue()));
						titleList.add(oneTextField);
						visableList.add(shipevent.getEventName());
					}
				}
				
			}
				
			Object[] lines = new Object[titleList.size()] ;
			
			for(int k = 0;k<titleList.size();k++){
				lines[k] = titleList.get(k);
			}
				  
    		table.addItem(lines , new Integer(0));
			
			int j = 1;
			for(CommodityTypicalValue typicalValue:typicalValueList){
				ComboBox ParameterNameTypical = new ComboBox();
				ParameterNameTypical.setContainerDataSource(elementName);
				ParameterNameTypical.setItemCaptionMode(ItemCaptionMode.PROPERTY);
				ParameterNameTypical.setItemCaptionPropertyId("componentCode");	
				ParameterNameTypical.setValue(typicalValue.getPriceComponent());
				ParameterNameTypical.setEnabled(false);
				Label TypicalValueTypical = new Label(typicalValue.getStandardValue().toString());
				
				ResourceComponent resourcecomponent = resourceComponentService.findByContractresourceAndEventAndPriceComponent(resourceItem, contractShipEvent,typicalValue.getPriceComponent());
				
				
				TextField MaxValueTypical = new TextField();
				MaxValueTypical.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$","The Max Value is a Double and has 1-3 decimal places."));
				MaxValueTypical.addValueChangeListener(e1 -> {
			        try {
			        	MaxValueTypical.validate();
			        	save.setEnabled(true);
			        	
			        } catch (InvalidValueException e2) {
			            Notification.show(e2.getMessage());
			            MaxValueTypical.setValidationVisible(true);
			            save.setEnabled(false);
			        }
				});
				if (resourcecomponent!=null && resourcecomponent.getMaxValue()!=null)
					MaxValueTypical.setValue(df.format(resourcecomponent.getMaxValue()));	
				
				TextField MinValueTypical = new TextField();
				MinValueTypical.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$","The Max Value is a Double and has 1-3 decimal places."));
				MinValueTypical.addValueChangeListener(e1 -> {
			        try {
			        	MinValueTypical.validate();
			        	save.setEnabled(true);
			        	
			        } catch (InvalidValueException e2) {
			            Notification.show(e2.getMessage());
			            MinValueTypical.setValidationVisible(true);
			            save.setEnabled(false);
			        }
				});
				
				
				if (resourcecomponent!=null && resourcecomponent.getMinValue()!=null)
					MinValueTypical.setValue(df.format(resourcecomponent.getMinValue()));	
				
				List<Object> titleListTypical = new Vector();
				titleListTypical.add(ParameterNameTypical);
				titleListTypical.add(TypicalValueTypical);
				titleListTypical.add(MaxValueTypical);
				titleListTypical.add(MinValueTypical);
				
				if(!isSell){
					if(shipeventList.size()>0){
						for(ContractShipmentEvent shipevent:shipeventList){
							ResourceComponent resourcecomponentEvent = resourceComponentService.findByContractresourceAndEventAndPriceComponent(resourceItem, shipevent,typicalValue.getPriceComponent());
							TextField oneTextField = new TextField();
							if(resourcecomponentEvent!=null && resourcecomponentEvent.getValue()!=null)
								oneTextField.setValue(df.format(resourcecomponentEvent.getValue()));
							titleListTypical.add(oneTextField);
						}
					}
				}else{
					if(resourceeventList !=null){
						for(ContractShipmentEvent shipevent:resourceeventList){
							ResourceComponent resourcecomponentEvent = resourceComponentService.findByContractresourceAndEventAndPriceComponent(resourceItem.getCounterpartyResource(), shipevent,typicalValue.getPriceComponent());
							TextField oneTextField = new TextField();
							oneTextField.setEnabled(false);
							if(resourcecomponentEvent!=null && resourcecomponentEvent.getValue()!=null)
								oneTextField.setValue(df.format(resourcecomponentEvent.getValue()));
							titleListTypical.add(oneTextField);
						}
					}
				}
				
				Object[] linesTypical = new Object[titleListTypical.size()] ;
				
				for(int k = 0;k<titleListTypical.size();k++){
					linesTypical[k] = titleListTypical.get(k);
				}
	    		table.addItem(linesTypical , new Integer(j));
	    		j++;
			}
			List<PriceIndex> addtionItemList;
			if(isSell){
				addtionItemList = resourceComponentService.QueryDistinctCompontByContractresource(resourceItem.getCounterpartyResource(),resourceItem.getCommodity());
			}else{
				addtionItemList = resourceComponentService.QueryDistinctCompontByContractresource(resourceItem,resourceItem.getCommodity());
			}		
			for(PriceIndex addtionItem: addtionItemList){
				if(!addtionItem.getComponentCode().equals("WMT")){
				ComboBox ParameterNameTypical = new ComboBox();
				ParameterNameTypical.setContainerDataSource(elementName);
				ParameterNameTypical.setItemCaptionMode(ItemCaptionMode.PROPERTY);
				ParameterNameTypical.setItemCaptionPropertyId("componentCode");	
				ParameterNameTypical.setValue(addtionItem);
				ParameterNameTypical.setEnabled(false);
				Label TypicalValueTypical = new Label();
				
				ResourceComponent resourcecomponent = resourceComponentService.findByContractresourceAndEventAndPriceComponent(resourceItem, contractShipEvent,addtionItem);

				TextField MaxValueTypical = new TextField();
				MaxValueTypical.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$","The Max Value is a Double and has 1-3 decimal places."));
				MaxValueTypical.addValueChangeListener(e1 -> {
			        try {
			        	MaxValueTypical.validate();
			        	save.setEnabled(true);
			        	
			        } catch (InvalidValueException e2) {
			            Notification.show(e2.getMessage());
			            MaxValueTypical.setValidationVisible(true);
			            save.setEnabled(false);
			        }
				});
				if (resourcecomponent!=null && resourcecomponent.getMaxValue()!=null)
					MaxValueTypical.setValue(df.format(resourcecomponent.getMaxValue()));	
				
				TextField MinValueTypical = new TextField();
				MinValueTypical.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$","The Max Value is a Double and has 1-3 decimal places."));
				MinValueTypical.addValueChangeListener(e1 -> {
			        try {
			        	MinValueTypical.validate();
			        	save.setEnabled(true);
			        	
			        } catch (InvalidValueException e2) {
			            Notification.show(e2.getMessage());
			            MinValueTypical.setValidationVisible(true);
			            save.setEnabled(false);
			        }
				});
				if (resourcecomponent!=null && resourcecomponent.getMinValue()!=null)
					MinValueTypical.setValue(df.format(resourcecomponent.getMinValue()));	
				
				List<Object> titleListTypical = new Vector();
				titleListTypical.add(ParameterNameTypical);
				titleListTypical.add(TypicalValueTypical);
				titleListTypical.add(MaxValueTypical);
				titleListTypical.add(MinValueTypical);
				
				if(!isSell){
					if(shipeventList.size()>0){
						for(ContractShipmentEvent shipevent:shipeventList){
							ResourceComponent resourcecomponentEvent = resourceComponentService.findByContractresourceAndEventAndPriceComponent(resourceItem, shipevent,addtionItem);
							TextField oneTextField = new TextField();
							if(resourcecomponentEvent!=null && resourcecomponentEvent.getValue()!=null)
								oneTextField.setValue(df.format(resourcecomponentEvent.getValue()));
							titleListTypical.add(oneTextField);
						}
					}
				}else{
					if(resourceeventList !=null){
						for(ContractShipmentEvent shipevent:resourceeventList){
							ResourceComponent resourcecomponentEvent = resourceComponentService.findByContractresourceAndEventAndPriceComponent(resourceItem.getCounterpartyResource(), shipevent,addtionItem);
							TextField oneTextField = new TextField();
							oneTextField.setEnabled(false);
							if(resourcecomponentEvent!=null && resourcecomponentEvent.getValue()!=null)
								oneTextField.setValue(df.format(resourcecomponentEvent.getValue()));
							titleListTypical.add(oneTextField);
						}
					}
				}
				
				Object[] linesTypical = new Object[titleListTypical.size()] ;
				
				for(int k = 0;k<titleListTypical.size();k++){
					linesTypical[k] = titleListTypical.get(k);
				}
	    		table.addItem(linesTypical , new Integer(j));
	    		j++;
				}
			}
			
			Object[] title = new Object[visableList.size()] ;
			
			for(int k = 0;k<visableList.size();k++){
				title[k] = visableList.get(k);
			}
			
			table.setVisibleColumns(title);
			panel.addBodyContent(table);
			
			
			if(isSell){
				addOneRow.setVisible(false);
			}
			
			addOneRow.addClickListener(e -> {
				ComboBox ParameterNameTypical = new ComboBox();
				ParameterNameTypical.setContainerDataSource(elementName);
				ParameterNameTypical.setItemCaptionMode(ItemCaptionMode.PROPERTY);
				ParameterNameTypical.setItemCaptionPropertyId("componentCode");	
				ParameterNameTypical.setNullSelectionAllowed(false);
				Label TypicalValueTypical = new Label();
				TextField MaxValueTypical = new TextField();
				MaxValueTypical.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$","The Max Value is a Double and has 1-3 decimal places."));
				MaxValueTypical.addValueChangeListener(new Property.ValueChangeListener() {
					public void valueChange(ValueChangeEvent event) {
				        try {
				        	MaxValueTypical.validate();
				        	save.setEnabled(true);
				        	
				        } catch (InvalidValueException e2) {
				            Notification.show(e2.getMessage());
				            MaxValueTypical.setValidationVisible(true);
				            save.setEnabled(false);
				        }
					}
				});
				TextField MinValueTypical = new TextField();
				MinValueTypical.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$","The Min Value is a Double and has 1-3 decimal places."));
				MinValueTypical.addValueChangeListener(new Property.ValueChangeListener() {
					public void valueChange(ValueChangeEvent event) {
				        try {
				        	MinValueTypical.validate();
				        	save.setEnabled(true);
				        	
				        } catch (InvalidValueException e2) {
				            Notification.show(e2.getMessage());
				            MinValueTypical.setValidationVisible(true);
				            save.setEnabled(false);
				        }
					}
				});
				List<Object> titleListTypical = new Vector();
				titleListTypical.add(ParameterNameTypical);
				titleListTypical.add(TypicalValueTypical);
				titleListTypical.add(MaxValueTypical);
				titleListTypical.add(MinValueTypical);
				
				if(shipeventList.size()>0){
					for(ContractShipmentEvent shipevent:shipeventList){
						TextField oneTextField = new TextField();
						titleListTypical.add(oneTextField);
					}
				}
				
				Object[] linesTypical = new Object[titleListTypical.size()] ;
				
				for(int k = 0;k<titleListTypical.size();k++){
					linesTypical[k] = titleListTypical.get(k);
				}
	    		table.addItem(linesTypical , new Integer(table.getItemIds().size()));
	    		table.setPageLength(table.getItemIds().size());
				}
			);
			
			save.addClickListener(e -> {
								
				for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
				    int iid = (Integer) ids.next();
				    
				    com.vaadin.data.Item item = table.getItem(iid);
				    
				    ComboBox priceComponentValue = (ComboBox) (item.getItemProperty("ParameterName").getValue());
				    
				    PriceIndex priceComponent = (PriceIndex) priceComponentValue.getValue();
				    
				    if(iid != 0){
						ResourceComponent resourcecomponent = resourceComponentService.findByContractresourceAndEventAndPriceComponent(resourceItem, contractShipEvent,priceComponent);

					    TextField MaxValueValue = (TextField) (item.getItemProperty("MaxValue").getValue());
					    TextField MinValueValue = (TextField) (item.getItemProperty("MinValue").getValue());
					    
					    if(resourcecomponent!=null){
					    	if(MaxValueValue.getValue()!=null&&!MaxValueValue.getValue().isEmpty())
					    		resourcecomponent.setMaxValue(new Double(MaxValueValue.getValue()));
					    	if(MinValueValue.getValue()!=null&&!MinValueValue.getValue().isEmpty())
					    		resourcecomponent.setMinValue(new Double(MinValueValue.getValue()));
					    	resourceComponentService.save(resourcecomponent);
					    }else{
					    	ResourceComponent newresourcecomponent = new ResourceComponent();
					    	newresourcecomponent.setContractresource(resourceItem);
					    	newresourcecomponent.setPriceComponent(priceComponent);
					    	newresourcecomponent.setEvent(contractShipEvent);
					    	if(MaxValueValue.getValue()!=null&&!MaxValueValue.getValue().isEmpty())
					    		newresourcecomponent.setMaxValue(new Double(MaxValueValue.getValue()));
					    	if(MinValueValue.getValue()!=null&&!MinValueValue.getValue().isEmpty())
					    		newresourcecomponent.setMinValue(new Double(MinValueValue.getValue()));   
					    	resourceComponentService.save(newresourcecomponent);
					    }
				    }
				    if(!isSell){
						if(shipeventList.size()>0){
								for(ContractShipmentEvent shipevent:shipeventList){
									ResourceComponent resourcecomponentEvent = resourceComponentService.findByContractresourceAndEventAndPriceComponent(resourceItem,shipevent,priceComponent);
									TextField ComponentValue = (TextField) (item.getItemProperty(shipevent.getEventName()).getValue());
									if(resourcecomponentEvent!=null){
								    	if(ComponentValue.getValue()!=null&&!ComponentValue.getValue().isEmpty())
								    		resourcecomponentEvent.setValue(new Double(ComponentValue.getValue()));
								    	resourceComponentService.save(resourcecomponentEvent);
								    }else{
								    	ResourceComponent newresourcecomponentEvent = new ResourceComponent();
								    	newresourcecomponentEvent.setContractresource(resourceItem);
								    	newresourcecomponentEvent.setPriceComponent(priceComponent);
								    	newresourcecomponentEvent.setEvent(shipevent);
								    	if(ComponentValue.getValue()!=null&&!ComponentValue.getValue().isEmpty())
								    		newresourcecomponentEvent.setValue(new Double(ComponentValue.getValue()));
								    	resourceComponentService.save(newresourcecomponentEvent);
								    }
								}
							}
					 }else{
							if(resourceItem.getCounterpartyResource() !=null){
								if(priceComponent.getComponentCode().equals("WMT")){
									List<ContractShipmentEvent> resourceeventsaveList = contractShipmentEventService.findByContractAndParamenterUpdateNeed(resourceItem.getCounterpartyResource().getContract(),1);
									for(ContractShipmentEvent shipevent:resourceeventsaveList){
										ResourceComponent resourcecomponentEvent = resourceComponentService.findByContractresourceAndEventAndPriceComponent(resourceItem,shipevent,priceComponent);
										TextField ComponentValue = (TextField) (item.getItemProperty(shipevent.getEventName()).getValue());
										if(resourcecomponentEvent!=null){
									    	if(ComponentValue.getValue()!=null&&!ComponentValue.getValue().isEmpty())
									    		resourcecomponentEvent.setValue(new Double(ComponentValue.getValue()));
									    	resourceComponentService.save(resourcecomponentEvent);
									    }else{
									    	ResourceComponent newresourcecomponentEvent = new ResourceComponent();
									    	newresourcecomponentEvent.setContractresource(resourceItem);
									    	newresourcecomponentEvent.setPriceComponent(priceComponent);
									    	newresourcecomponentEvent.setEvent(shipevent);
									    	if(ComponentValue.getValue()!=null&&!ComponentValue.getValue().isEmpty())
									    		newresourcecomponentEvent.setValue(new Double(ComponentValue.getValue()));
									    	resourceComponentService.save(newresourcecomponentEvent);
									    }
									}
								}
							}
					 }
				}
				    
			});
			table.setPageLength(table.getItemIds().size());
			i++;
		}
		
	}
	
	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}


}
