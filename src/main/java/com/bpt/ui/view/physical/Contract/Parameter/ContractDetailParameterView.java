package com.bpt.ui.view.physical.Contract.Parameter;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.BLDDMapping;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.service.BLDDMappingService;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.BillLadingService;
import com.bpt.service.CommodityTypicalValueService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.DisportDeclarationService;
import com.bpt.service.ItemService;
import com.bpt.service.PriceComponentService;
import com.bpt.service.ResourceComponentService;
import com.bpt.ui.component.ERPPanel;
import com.constant.ItemConstants;
import com.vaadin.data.Property;
import com.vaadin.data.Property.ValueChangeEvent;
import com.vaadin.data.Property.ValueChangeListener;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Select;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings({ "serial", "deprecation" })
@Component
@UIScope
public class ContractDetailParameterView extends CustomComponent {

	private Contract contract;

	private ContractresourceService contractresourceService;

	private CommodityTypicalValueService commodityTypicalValueService;

	private ContractShipmentEventService contractShipmentEventService;

	private ResourceComponentService resourceComponentService;

	private PriceComponentService priceComponentService;
	
	private BLResourceMappingService blResourceMappingService;
	
	private BLDDMappingService blDDMappingService;
	
	private BillLadingService billLadingService;
	
	private DisportDeclarationService disportDeclarationService;
	
	private ItemService itemService;

	private Boolean isSell;

	// 主布局
	private VerticalLayout mainLayout;

	public ContractDetailParameterView(@Autowired ApplicationContext context) {
		contract = new Contract();

		contractresourceService = context.getBean(ContractresourceService.class);

		commodityTypicalValueService = context.getBean(CommodityTypicalValueService.class);

		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);

		priceComponentService = context.getBean(PriceComponentService.class);

		resourceComponentService = context.getBean(ResourceComponentService.class);
		
		blResourceMappingService= context.getBean(BLResourceMappingService.class);
		
		blDDMappingService = context.getBean(BLDDMappingService.class);
		
		itemService = context.getBean(ItemService.class);
		
		billLadingService = context.getBean(BillLadingService.class);
		
		disportDeclarationService = context.getBean(DisportDeclarationService.class);

		setCaption("Parameter");
		setSizeFull();

		// 主布局
		mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block erp-gridLayout v-scrollable erp-componentAutoHeight");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);
	}

	@SuppressWarnings("unused")
	public void initDate(Contract contract) {

		DecimalFormat df = new DecimalFormat("##.###");

		this.contract = contract;

		if (contract.getRoleId().getId() == 1) {
			isSell = false;
		} else {
			isSell = true;
		}

		mainLayout.removeAllComponents();

		List<Contractresource> resourceList = contractresourceService.findByContract(contract);

		Item contractEvent = new Item();
		contractEvent.setId(ItemConstants.ITEM_CONTRACT);

		ContractShipmentEvent contractShipEvent = contractShipmentEventService.findByContractAndEventId(contract,
				contractEvent);

		// 标题
		int i = 1;
		for (Contractresource resourceItem : resourceList) {
			// 自定义容器
			ERPPanel panel = new ERPPanel();
			panel.setHeight("");
			panel.setPanelHeight("500");
			panel.setWidth("100%");
			mainLayout.addComponent(panel);

			List<ContractShipmentEvent> resourceeventList = null;

			Item actualResult = itemService.findById(ItemConstants.ITEM_Actual_Results);
			
			List<ContractShipmentEvent> resulteventList = contractShipmentEventService.findByContractresourceAndEventId(resourceItem, actualResult);
			
			List<Ladingbill> blList = blResourceMappingService.findBLByResource(resourceItem);

			if (resourceItem.getCounterpartyResource() != null) {
				resourceeventList = contractShipmentEventService
						.findByContractAndParamenterUpdateNeed(resourceItem.getCounterpartyResource().getContract(), 1);
			}

			if (!isSell) {
				panel.setHeader("Commodity " + i + " Resource Id:" + resourceItem.getResourceRef());
			} else {
				if (resourceItem.getCounterpartyResource() != null) {
					panel.setHeader("Commodity " + i + " Batch Id:" + resourceItem.getResourceRef() + " Resource Id:"
							+ resourceItem.getCounterpartyResource().getResourceRef());
				} else {
					panel.setHeader(
							"Commodity " + i + " Batch Id:" + resourceItem.getResourceRef() + " No Resource Allocate.");
				}
			}

			// save按钮
			Button save = new Button("Save");
			save.addStyleName("erp-btn erp-dark erp-mr-5");
			panel.addHeaderComponents(save);
			// add按钮
			Button addOneRow = new Button("Add Component");
			addOneRow.addStyleName("erp-btn erp-primary");
			panel.addBottomComponents(addOneRow, null);

			// 表格
			Table table = new Table();
			table.addStyleName("erp-table erp-table-striped erp-mb-10");
			table.setColumnHeader("ParameterName", "Parameter Name");
			table.setColumnHeader("TypicalValue", "Contract Value");
			table.setColumnHeader("MaxValue", "Max Value");
			table.setColumnHeader("MinValue", "Min Value");

			// 指标元素
			BeanItemContainer<PriceIndex> elementName = new BeanItemContainer<PriceIndex>(PriceIndex.class);
			Item componentGroup = new Item();
			componentGroup.setId(ItemConstants.ITEM_COMMODITY_COMPONENT);
			elementName.addAll(priceComponentService.findByComponentType(componentGroup));

			table.addStyleName("components-inside");

			table.addContainerProperty("ParameterName", ComboBox.class, null);
			table.addContainerProperty("TypicalValue", TextField.class, null);
			table.addContainerProperty("MaxValue", TextField.class, null);
			table.addContainerProperty("MinValue", TextField.class, null);

			List<Object> visableList = new Vector();
			visableList.add("ParameterName");
			visableList.add("TypicalValue");
			visableList.add("MaxValue");
			visableList.add("MinValue");

			List<ResourceComponent> typicalComponent = resourceComponentService
					.findByContractresourceAndEvent(resourceItem, contractShipEvent);
			//下拉框对象
			List<String> selectList = new ArrayList<String>();
			//对应的resource event
			List<String> commodityList = new ArrayList<String>();
			
			for (Ladingbill bl : blList) {
				visableList.add(bl.getBlRef()+"|Load|"+bl.getLoadingPort().getName());
				table.addContainerProperty(bl.getBlRef()+"|Load|"+bl.getLoadingPort().getName(), TextField.class, null);
			}

			
			if (!isSell) {
				List<Contractresource> sellResourcelist = contractresourceService.findByCounterpartyResource(resourceItem);
				
				for(Contractresource sellResource:sellResourcelist){
					List<Ladingbill> sellblList = blResourceMappingService.findBLByResource(sellResource);
					for(Ladingbill sellbl:sellblList){
						List<BLDDMapping> blDDMapList = blDDMappingService.findByBl(sellbl);
						for(BLDDMapping blDDMap:blDDMapList){
							visableList.add(sellbl.getBlRef()+"|Disport|"+blDDMap.getDisportDeclaration().getPort().getName());
							table.addContainerProperty(sellbl.getBlRef()+"|Disport|"+blDDMap.getDisportDeclaration().getPort().getName(), TextField.class, null);
						}
					}
				}
			} else {
				List<Ladingbill> sellblList = blResourceMappingService.findBLByResource(resourceItem);
				for(Ladingbill sellbl:sellblList){
					List<BLDDMapping> blDDMapList = blDDMappingService.findByBl(sellbl);
					for(BLDDMapping blDDMap:blDDMapList){
						visableList.add(sellbl.getBlRef()+"|Disport|"+blDDMap.getDisportDeclaration().getPort().getName());
						table.addContainerProperty(sellbl.getBlRef()+"|Disport|"+blDDMap.getDisportDeclaration().getPort().getName(), TextField.class, null);
					}
				}
			}
			
			for(ContractShipmentEvent resultevent : resulteventList){
				visableList.add(resultevent.getEventName());
				table.addContainerProperty(resultevent.getEventName(), TextField.class, null);
			}
			
			
			/*
			if (!isSell) {
				if (shipeventList.size() > 0) {
					for (ContractShipmentEvent shipevent : shipeventList) {
						if (contractShipEvent != null) {
							if (!shipevent.getEventId().equals(contractShipEvent.getEventId())) {
								visableList.add(shipevent.getEventName());
								table.addContainerProperty(shipevent.getEventName(), TextField.class, null);
							}
						}
					}
				}
			} else {
				if (resourceeventList != null) {
					//添加event指标
					for (ContractShipmentEvent shipevent : shipeventList) {
						if (contractShipEvent != null) {
							if (!shipevent.getEventId().equals(contractShipEvent.getEventId())) {
								visableList.add(shipevent.getEventName());
								table.addContainerProperty(shipevent.getEventName(), TextField.class, null);
								commodityList.add(shipevent.getEventName());
							}
						}
					}
					//获取下拉框对象内容
					for (ContractShipmentEvent shipevent : resourceeventList) {
						if (contractShipEvent != null) {
							if (!shipevent.getEventId().equals(contractShipEvent.getEventId())) {
								selectList.add(shipevent.getEventName());
							}
						}
					}
					if (selectList.size() > 0) {
						for (String commodityName : commodityList) {
							Select select = new Select(commodityName);
							for (String selectName : selectList) {
								//判断resource的event与sell合同的event
//								if (commodityName.equals(selectName)) {
									for (String selectItemName : selectList) {
										select.addItem(selectItemName);
//									}
									select.addValueChangeListener(new ValueChangeListener() {
										@SuppressWarnings("unchecked")
										public void valueChange(ValueChangeEvent event) {
											String changeValue = (String) event.getProperty().getValue();
											int rnum = 1;
											List<ContractShipmentEvent> resourceeventList2 = contractShipmentEventService
													.findByContractAndParamenterUpdateNeed(
															resourceItem.getCounterpartyResource().getContract(), 1);
											//获取resource数据
											for (ResourceComponent typicalValue : typicalComponent) {
												for (ContractShipmentEvent resource : resourceeventList2) {
													if (resource != null) {
														if (!resource.getEventId()
																.equals(contractShipEvent.getEventId())) {
//															if (select.getCaption().equals(resource.getEventName())) {
																ContractShipmentEvent cseResource = null;
																for (ContractShipmentEvent resourcecse : resourceeventList2) {
																	if (resourcecse.getEventName()
																			.equals(changeValue)) {
																		cseResource = resourcecse;
																		break;
																	}
																}
																ResourceComponent resourcecomponentEvent = resourceComponentService
																		.findByContractresourceAndEventAndPriceComponent(
																				resourceItem.getCounterpartyResource(),
																				cseResource,
																				typicalValue.getPriceComponent());
																if (resourcecomponentEvent != null) {
																	TextField newText = new TextField();
																	newText.addValidator(new RegexpValidator(
																			"^\\d{1,10}(.\\d{0,3})?$",
																			"The newText is a Double and has 1-3 decimal places."));
																	newText.setValue(df
																			.format(resourcecomponentEvent.getValue()));
																	table.getItem(rnum)
																			.getItemProperty(commodityName)
																			.setValue(newText);
																} else {
																	TextField newText = new TextField();
																	newText.addValidator(new RegexpValidator(
																			"^\\d{1,10}(.\\d{0,3})?$",
																			"The newText is a Double and has 1-3 decimal places."));
																	newText.setValue("");
																	table.getItem(rnum)
																			.getItemProperty(commodityName)
																			.setValue(newText);
																}
//															}
														}
													}
												}
												rnum++;
											}
										}
									});
								}
							}
							mainLayout.addComponent(select);
						}
					}
				}
			}
			*/
			
			int j = 1;
			for (ResourceComponent typicalValue : typicalComponent) {
				ComboBox ParameterNameTypical = new ComboBox();
				ParameterNameTypical.setContainerDataSource(elementName);
				ParameterNameTypical.setItemCaptionMode(ItemCaptionMode.PROPERTY);
				ParameterNameTypical.setItemCaptionPropertyId("componentCode");
				ParameterNameTypical.setValue(typicalValue.getPriceComponent());
				ParameterNameTypical.setEnabled(false);
				TextField TypicalValueTypical = new TextField();
				TypicalValueTypical.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$",
						"The Max Value is a Double and has 1-3 decimal places."));
				if (typicalValue.getValue() != null)
					TypicalValueTypical.setValue(df.format(typicalValue.getValue()));
				TypicalValueTypical.addValueChangeListener(e1 -> {
					try {
						TypicalValueTypical.validate();
						save.setEnabled(true);

					} catch (InvalidValueException e2) {
						Notification.show(e2.getMessage());
						TypicalValueTypical.setValidationVisible(true);
						save.setEnabled(false);
					}
				});

				TextField MaxValueTypical = new TextField();
				MaxValueTypical.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$",
						"The Max Value is a Double and has 1-3 decimal places."));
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
				if (typicalValue != null && typicalValue.getMaxValue() != null)
					MaxValueTypical.setValue(df.format(typicalValue.getMaxValue()));

				TextField MinValueTypical = new TextField();
				MinValueTypical.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$",
						"The Max Value is a Double and has 1-3 decimal places."));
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

				if (typicalValue != null && typicalValue.getMinValue() != null)
					MinValueTypical.setValue(df.format(typicalValue.getMinValue()));

				List<Object> titleListTypical = new Vector();
				titleListTypical.add(ParameterNameTypical);
				titleListTypical.add(TypicalValueTypical);
				titleListTypical.add(MaxValueTypical);
				titleListTypical.add(MinValueTypical);
				
				for (Ladingbill bl : blList) {
					ResourceComponent resourcecomponentEvent = resourceComponentService
							.findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(resourceItem, bl, null ,
									typicalValue.getPriceComponent());
					TextField oneTextField = new TextField();
					if (resourcecomponentEvent != null && resourcecomponentEvent.getValue() != null)
						oneTextField.setValue(df.format(resourcecomponentEvent.getValue()));
					titleListTypical.add(oneTextField);
				}

				
				if (!isSell) {
					List<Contractresource> sellResourcelist = contractresourceService.findByCounterpartyResource(resourceItem);
					
					for(Contractresource sellResource:sellResourcelist){
						List<Ladingbill> sellblList = blResourceMappingService.findBLByResource(sellResource);
						for(Ladingbill sellbl:sellblList){
							List<BLDDMapping> blDDMapList = blDDMappingService.findByBl(sellbl);
							for(BLDDMapping blDDMap:blDDMapList){
								ResourceComponent resourcecomponentEvent = resourceComponentService
										.findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(resourceItem, sellbl, blDDMap.getDisportDeclaration() ,
												typicalValue.getPriceComponent());
								TextField oneTextField = new TextField();
								if (resourcecomponentEvent != null && resourcecomponentEvent.getValue() != null)
									oneTextField.setValue(df.format(resourcecomponentEvent.getValue()));
								titleListTypical.add(oneTextField);}
						}
					}
				} else {
					List<Ladingbill> sellblList = blResourceMappingService.findBLByResource(resourceItem);
					for(Ladingbill sellbl:sellblList){
						List<BLDDMapping> blDDMapList = blDDMappingService.findByBl(sellbl);
						for(BLDDMapping blDDMap:blDDMapList){
							ResourceComponent resourcecomponentEvent = resourceComponentService
									.findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(resourceItem, sellbl, blDDMap.getDisportDeclaration() ,
											typicalValue.getPriceComponent());
							TextField oneTextField = new TextField();
							if (resourcecomponentEvent != null && resourcecomponentEvent.getValue() != null)
								oneTextField.setValue(df.format(resourcecomponentEvent.getValue()));
							titleListTypical.add(oneTextField);}
					}
				}
				
				for(ContractShipmentEvent resultevent : resulteventList){
					ResourceComponent resourcecomponentEvent = resourceComponentService
							.findByContractresourceAndEventAndPriceComponent(resourceItem, resultevent,
									typicalValue.getPriceComponent());
					TextField oneTextField = new TextField();
					if (resourcecomponentEvent != null && resourcecomponentEvent.getValue() != null)
						oneTextField.setValue(df.format(resourcecomponentEvent.getValue()));
					titleListTypical.add(oneTextField);
				}
				
				
				Object[] linesTypical = new Object[titleListTypical.size()];

				for (int k = 0; k < titleListTypical.size(); k++) {
					linesTypical[k] = titleListTypical.get(k);
				}
				table.addItem(linesTypical, new Integer(j));
				j++;
			}

			List<PriceIndex> addtionItemList;

			Object[] title = new Object[visableList.size()];

			for (int k = 0; k < visableList.size(); k++) {
				title[k] = visableList.get(k);
			}

			table.setVisibleColumns(title);
			panel.addBodyContent(table);

			if (isSell) {
				addOneRow.setVisible(false);
			}
			addOneRow.addClickListener(e -> {
				ComboBox ParameterNameTypical = new ComboBox();
				ParameterNameTypical.setContainerDataSource(elementName);
				ParameterNameTypical.setItemCaptionMode(ItemCaptionMode.PROPERTY);
				ParameterNameTypical.setItemCaptionPropertyId("componentCode");
				ParameterNameTypical.setNullSelectionAllowed(false);
				TextField TypicalValueTypical = new TextField();
				TextField MaxValueTypical = new TextField();

				MaxValueTypical.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$",
						"The Max Value is a Double and has 1-3 decimal places."));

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
				MinValueTypical.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$",
						"The Min Value is a Double and has 1-3 decimal places."));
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

				for (Ladingbill bl : blList) {
					TextField oneTextField = new TextField();
					titleListTypical.add(oneTextField);
				}

				
				if (!isSell) {
					List<Contractresource> sellResourcelist = contractresourceService.findByCounterpartyResource(resourceItem);
					
					for(Contractresource sellResource:sellResourcelist){
						List<Ladingbill> sellblList = blResourceMappingService.findBLByResource(sellResource);
						for(Ladingbill sellbl:sellblList){
							List<BLDDMapping> blDDMapList = blDDMappingService.findByBl(sellbl);
							for(BLDDMapping blDDMap:blDDMapList){
								TextField oneTextField = new TextField();
								titleListTypical.add(oneTextField);}
						}
					}
				} else {
					List<Ladingbill> sellblList = blResourceMappingService.findBLByResource(resourceItem);
					for(Ladingbill sellbl:sellblList){
						List<BLDDMapping> blDDMapList = blDDMappingService.findByBl(sellbl);
						for(BLDDMapping blDDMap:blDDMapList){
							TextField oneTextField = new TextField();
							titleListTypical.add(oneTextField);}
					}
				}
				
				for(ContractShipmentEvent resultevent : resulteventList){
					TextField oneTextField = new TextField();
					titleListTypical.add(oneTextField);
				}

				Object[] linesTypical = new Object[titleListTypical.size()];

				for (int k = 0; k < titleListTypical.size(); k++) {
					linesTypical[k] = titleListTypical.get(k);
				}
				table.addItem(linesTypical, new Integer(table.getItemIds().size()) + 1);
				table.setPageLength(table.getItemIds().size());
			});

			save.addClickListener(e -> {

				for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
					int iid = (Integer) ids.next();

					com.vaadin.data.Item item = table.getItem(iid);

					ComboBox priceComponentValue = (ComboBox) (item.getItemProperty("ParameterName").getValue());

					PriceIndex priceComponent = (PriceIndex) priceComponentValue.getValue();

					if (iid != 0) {
						ResourceComponent resourcecomponent = resourceComponentService
								.findByContractresourceAndEventAndPriceComponent(resourceItem, contractShipEvent,
										priceComponent);

						TextField MinValueValue = (TextField) (item.getItemProperty("MinValue").getValue());
						TextField MaxValueValue = (TextField) (item.getItemProperty("MaxValue").getValue());
						TextField ContractValue = (TextField) (item.getItemProperty("TypicalValue").getValue());

						if (resourcecomponent != null) {
							if (ContractValue.getValue() != null && !ContractValue.getValue().isEmpty()){
								resourcecomponent.setValue(new Double(ContractValue.getValue()));
							}else{
								resourcecomponent.setValue(new Double(0));
							}
							if (MaxValueValue.getValue() != null && !MaxValueValue.getValue().isEmpty())
								resourcecomponent.setMaxValue(new Double(MaxValueValue.getValue()));
							if (MinValueValue.getValue() != null && !MinValueValue.getValue().isEmpty())
								resourcecomponent.setMinValue(new Double(MinValueValue.getValue()));
							resourceComponentService.save(resourcecomponent);
						} else {
							ResourceComponent newresourcecomponent = new ResourceComponent();
							newresourcecomponent.setContractresource(resourceItem);
							newresourcecomponent.setPriceComponent(priceComponent);
							newresourcecomponent.setEvent(contractShipEvent);
							if (ContractValue.getValue() != null && !ContractValue.getValue().isEmpty()){
								newresourcecomponent.setValue(new Double(ContractValue.getValue()));
							}else{
								newresourcecomponent.setValue(0.0);
							}
							if (MaxValueValue.getValue() != null && !MaxValueValue.getValue().isEmpty())
								newresourcecomponent.setMaxValue(new Double(MaxValueValue.getValue()));
							if (MinValueValue.getValue() != null && !MinValueValue.getValue().isEmpty())
								newresourcecomponent.setMinValue(new Double(MinValueValue.getValue()));
							resourceComponentService.save(newresourcecomponent);
						}
					}
					
					for(Object visableName :visableList){
						String name = (String) visableName;
						if(!name.equals("MinValue")&&!name.equals("MaxValue")&&!name.equals("TypicalValue")&&!name.equals("ParameterName")){
							StringTokenizer st = new StringTokenizer(name, "|"); 	
				    		Vector elements = new Vector();
				    		while( st.hasMoreElements() ){
				    		    elements.addElement(st.nextToken().trim());
				    		}
							if(elements.size() >= 3){
								String flag = (String) elements.get(1);
								if(flag.equals("Load")){
									TextField ComponentValue = (TextField) (item
											.getItemProperty(visableName).getValue());
									Ladingbill bl = billLadingService.findByResourceAndBlRef(resourceItem, (String) elements.get(0));
									ResourceComponent resourcecomponentEvent = resourceComponentService
											.findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(resourceItem, bl, null,priceComponent);
									if(resourcecomponentEvent!=null){
										if (ComponentValue.getValue() != null && !ComponentValue.getValue().isEmpty()){
											resourcecomponentEvent.setValue(new Double(ComponentValue.getValue()));
										}else{
											resourcecomponentEvent.setValue(null);
										}
										resourceComponentService.save(resourcecomponentEvent);
									}else {
										ResourceComponent newresourcecomponentEvent = new ResourceComponent();
										newresourcecomponentEvent.setContractresource(resourceItem);
										newresourcecomponentEvent.setPriceComponent(priceComponent);
										newresourcecomponentEvent.setBl(bl);
										if (ComponentValue.getValue() != null && !ComponentValue.getValue().isEmpty()){
											newresourcecomponentEvent.setValue(new Double(ComponentValue.getValue()));
											resourceComponentService.save(newresourcecomponentEvent);
										}
									}
								}
								
								if(flag.equals("Disport")){
									TextField ComponentValue = (TextField) (item
											.getItemProperty(visableName).getValue());
									
									Ladingbill bl = billLadingService.findByResourceAndBlRef(resourceItem, (String) elements.get(0));
									
									DisportDeclaration dd = disportDeclarationService.findByResourceAndPortName(resourceItem, (String) elements.get(2));
									
									ResourceComponent resourcecomponentEvent = resourceComponentService
											.findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(resourceItem, bl, dd ,priceComponent);
									if(resourcecomponentEvent!=null){
										if (ComponentValue.getValue() != null && !ComponentValue.getValue().isEmpty()){
											resourcecomponentEvent.setValue(new Double(ComponentValue.getValue()));
										}else{
											resourcecomponentEvent.setValue(null);
										}
										resourceComponentService.save(resourcecomponentEvent);
									}else {
										ResourceComponent newresourcecomponentEvent = new ResourceComponent();
										newresourcecomponentEvent.setContractresource(resourceItem);
										newresourcecomponentEvent.setPriceComponent(priceComponent);
										newresourcecomponentEvent.setBl(bl);
										newresourcecomponentEvent.setDisportDeclaration(dd);
										if (ComponentValue.getValue() != null && !ComponentValue.getValue().isEmpty()){
											newresourcecomponentEvent.setValue(new Double(ComponentValue.getValue()));
											resourceComponentService.save(newresourcecomponentEvent);
										}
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
