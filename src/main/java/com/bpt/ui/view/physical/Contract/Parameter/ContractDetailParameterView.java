package com.bpt.ui.view.physical.Contract.Parameter;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.BLDDMapping;
import com.bpt.entity.BLResourceMapping;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.service.BLDDMappingService;
import com.bpt.service.BLMappingService;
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
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.vaadin.data.Property;
import com.vaadin.data.Property.ValueChangeEvent;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.server.Page;
import com.vaadin.shared.Position;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Notification;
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

	private BLMappingService blMappingService;

	private ItemService itemService;

	private Boolean isSell;

	// 主布局
	private VerticalLayout mainLayout;
	// 标记更新
	private Set<String> loadCol = new HashSet<String>();
	private Set<String> updateCol = new HashSet<String>();
	private boolean updating = false;

	public ContractDetailParameterView(@Autowired ApplicationContext context) {
		contract = new Contract();

		contractresourceService = context.getBean(ContractresourceService.class);

		commodityTypicalValueService = context.getBean(CommodityTypicalValueService.class);

		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);

		priceComponentService = context.getBean(PriceComponentService.class);

		resourceComponentService = context.getBean(ResourceComponentService.class);

		blResourceMappingService = context.getBean(BLResourceMappingService.class);

		blDDMappingService = context.getBean(BLDDMappingService.class);

		blMappingService = context.getBean(BLMappingService.class);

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

		if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractPosted) {
			this.setEnabled(false);
		} else {
			this.setEnabled(true);
		}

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

			Item actualResult = itemService.findById(ItemConstants.ITEM_ACTUAL_RESULTS);

			List<ContractShipmentEvent> resulteventList = contractShipmentEventService
					.findByContractresourceAndEventId(resourceItem, actualResult);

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

			if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractPosted) {
				save.setVisible(false);
				addOneRow.setVisible(false);
			}

			// 表格
			Table table = new Table();
			table.addStyleName("erp-table erp-table-striped erp-mb-10");
			table.setColumnHeader("ParameterName", "Parameter Name");
			table.setColumnHeader("TypicalValue", "Contract Value");
			table.setColumnHeader("MaxValue", "Max Value");
			table.setColumnHeader("MinValue", "Min Value");

			// 指标元素
			List<PriceIndex> elementNameList = new Vector();
			Item componentGroup = new Item();
			componentGroup.setId(ItemConstants.ITEM_QUANTITY_COMPONENT);
			elementNameList.addAll(priceComponentService.findByComponentType(componentGroup));
			componentGroup.setId(ItemConstants.ITEM_COMMODITY_COMPONENT);
			elementNameList.addAll(priceComponentService.findByComponentType(componentGroup));
			componentGroup.setId(ItemConstants.ITEM_PHYSICAL_COMPONENT);
			elementNameList.addAll(priceComponentService.findByComponentType(componentGroup));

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
			// 下拉框对象
			List<String> selectList = new ArrayList<String>();
			// 对应的resource event
			List<String> commodityList = new ArrayList<String>();

			for (Ladingbill bl : blList) {
				visableList.add(bl.getBlRef() + "|Load|" + bl.getLoadingPort().getName());
				table.addContainerProperty(bl.getBlRef() + "|Load|" + bl.getLoadingPort().getName(), TextField.class,
						null);

				loadCol.add(bl.getBlRef() + "|Load|" + bl.getLoadingPort().getName());

				if (!isSell) {
					List<Ladingbill> sellblList = blMappingService.findByParentBL(bl);
					for (Ladingbill sellbl : sellblList) {
						List<BLDDMapping> blDDMapList = blDDMappingService.findByBl(sellbl);
						for (BLDDMapping blDDMap : blDDMapList) {
							visableList.add(sellbl.getBlRef() + "|Disport|"
									+ blDDMap.getDisportDeclaration().getPort().getName());
							table.addContainerProperty(
									sellbl.getBlRef() + "|Disport|"
											+ blDDMap.getDisportDeclaration().getPort().getName(),
									TextField.class, null);
							for (ContractShipmentEvent resultevent : resulteventList) {
								visableList.add(bl.getBlRef()+"|"+resultevent.getEventName()+"|"+blDDMap.getDisportDeclaration().getPort().getName());
								table.addContainerProperty(bl.getBlRef()+"|"+resultevent.getEventName()+"|"+blDDMap.getDisportDeclaration().getPort().getName(), TextField.class, null);
							}
						}
					}
				} else {
						List<BLDDMapping> blDDMapList = blDDMappingService.findByBl(bl);
						for(BLDDMapping blDDMap:blDDMapList){
							visableList.add(bl.getBlRef()+"|Disport|"+blDDMap.getDisportDeclaration().getPort().getName());
							table.addContainerProperty(bl.getBlRef()+"|Disport|"+blDDMap.getDisportDeclaration().getPort().getName(), TextField.class, null);
							for (ContractShipmentEvent resultevent : resulteventList) {
								visableList.add(bl.getBlRef()+"|"+resultevent.getEventName()+"|"+blDDMap.getDisportDeclaration().getPort().getName());
								table.addContainerProperty(bl.getBlRef()+"|"+resultevent.getEventName()+"|"+blDDMap.getDisportDeclaration().getPort().getName(), TextField.class, null);
							}
						
						}
				}



			}

			int j = 1;

			if (blList.size() > 0) {
				PriceIndex BLsize = priceComponentService.findById(ItemConstants.PRICE_COMPONENT_BL);

				ComboBox ParameterNameTypical = new ComboBox();
				BeanItemContainer<PriceIndex> elementName = new BeanItemContainer<PriceIndex>(PriceIndex.class);
				elementName.addAll(elementNameList);
				ParameterNameTypical.setContainerDataSource(elementName);
				ParameterNameTypical.setItemCaptionMode(ItemCaptionMode.PROPERTY);
				ParameterNameTypical.setItemCaptionPropertyId("componentCode");
				ParameterNameTypical.setValue(BLsize);
				ParameterNameTypical.setEnabled(false);

				TextField TypicalValueTypical = new TextField();
				TypicalValueTypical.setEnabled(false);

				TextField MaxValueTypical = new TextField();
				MaxValueTypical.setEnabled(false);

				TextField MinValueTypical = new TextField();
				MinValueTypical.setEnabled(false);

				List<Object> titleListTypical = new Vector();
				titleListTypical.add(ParameterNameTypical);
				titleListTypical.add(TypicalValueTypical);
				titleListTypical.add(MaxValueTypical);
				titleListTypical.add(MinValueTypical);

				for (Ladingbill bl : blList) {
					ResourceComponent resourcecomponentEvent = resourceComponentService
							.findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(resourceItem, bl, null,
									BLsize);
					TextField oneTextField = new TextField();
					if (resourcecomponentEvent != null && resourcecomponentEvent.getValue() != null)
						oneTextField.setValue(df.format(resourcecomponentEvent.getValue()));
					else
						oneTextField.setValue(df.format(bl.getWeight()));
					titleListTypical.add(oneTextField);

					oneTextField.addValueChangeListener(e1 -> {
						if (updating) {
							if (updateCol.size() == 0) {
								updating = false;
							}
						} else {
							updating = true;

							updateCol.addAll(loadCol);
							updateCol.remove(bl.getBlRef() + "|Load|" + bl.getLoadingPort().getName());

							updateLoadParameter(table, 0, BLsize, oneTextField.getValue());
						}
					});

					if (!isSell) {
							List<Ladingbill> sellblList = blMappingService.findByParentBL(bl);
							for(Ladingbill sellbl:sellblList){
								List<BLDDMapping> blDDMapList = blDDMappingService.findByBl(sellbl);
								for(BLDDMapping blDDMap:blDDMapList){
									resourcecomponentEvent = resourceComponentService
											.findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(resourceItem, sellbl, blDDMap.getDisportDeclaration() ,
													BLsize);
									TextField oneblTextField = new TextField();
									if (resourcecomponentEvent != null && resourcecomponentEvent.getValue() != null)
										oneblTextField.setValue(df.format(resourcecomponentEvent.getValue()));
									else
										oneblTextField.setValue(df.format(blDDMap.getAmount()));
									titleListTypical.add(oneblTextField);
									
									for(ContractShipmentEvent resultevent : resulteventList){
										TextField oneResultTextField = new TextField();
										oneResultTextField.setEnabled(false);
										titleListTypical.add(oneResultTextField);
									}
								}
							}
						
					} else {
							List<BLDDMapping> blDDMapList = blDDMappingService.findByBl(bl);
							for(BLDDMapping blDDMap:blDDMapList){
								resourcecomponentEvent = resourceComponentService
										.findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(resourceItem,
												sellbl, blDDMap.getDisportDeclaration(), BLsize);
								TextField oneblTextField = new TextField();
								if (resourcecomponentEvent != null && resourcecomponentEvent.getValue() != null)
									oneblTextField.setValue(df.format(resourcecomponentEvent.getValue()));
								else
									oneblTextField.setValue(df.format(blDDMap.getAmount()));
								titleListTypical.add(oneblTextField);
								
								for(ContractShipmentEvent resultevent : resulteventList){
									TextField oneResultTextField = new TextField();
									oneResultTextField.setEnabled(false);
									titleListTypical.add(oneResultTextField);
								}
							}
						
					}
										
				}

				Object[] linesTypical = new Object[titleListTypical.size()];

				for (int k = 0; k < titleListTypical.size(); k++) {
					linesTypical[k] = titleListTypical.get(k);
				}
				table.addItem(linesTypical, new Integer(j));
				j++;

			}

			boolean Moisture = false;
			boolean WMT = false;
			boolean DMT = false;

			for (ResourceComponent typicalValue : typicalComponent) {
				if(typicalValue.getPriceComponent().getId() != ItemConstants.PRICE_COMPONENT_BL){
				BeanItemContainer<PriceIndex> elementName = new BeanItemContainer<PriceIndex>(PriceIndex.class);
				elementName.addAll(elementNameList);
				ComboBox ParameterNameTypical = new ComboBox();
				ParameterNameTypical.setContainerDataSource(elementName);
				ParameterNameTypical.setItemCaptionMode(ItemCaptionMode.PROPERTY);
				ParameterNameTypical.setItemCaptionPropertyId("componentCode");
				ParameterNameTypical.setValue(typicalValue.getPriceComponent());
				ParameterNameTypical.setEnabled(false);
				
				if (typicalValue.getPriceComponent() != null && !StringUtils.isTrimEmpty(typicalValue.getPriceComponent().getComponentCode()))
					if (typicalValue.getPriceComponent().getComponentCode().toLowerCase().equals("moisture")) {
						Moisture = true;
						WMT = false;
						DMT = false;
					} else if (typicalValue.getPriceComponent().getComponentCode().toLowerCase().equals("wmt")) {
						Moisture = false;
						WMT = true;
						DMT = false;
					} else if (typicalValue.getPriceComponent().getComponentCode().toLowerCase().equals("dmt")) {
						Moisture = false;
						WMT = false;
						DMT = true;
					} else {
						Moisture = false;
						WMT = false;
						DMT = false;
					}
				
				TextField TypicalValueTypical = new TextField();
				TypicalValueTypical.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
						"The Max Value is a Double and has 1-3 decimal places."));
				if (typicalValue.getValue() != null)
					TypicalValueTypical.setValue(df.format(typicalValue.getValue()));
				TypicalValueTypical.addValueChangeListener(e1 -> {
					try {
						String str = TypicalValueTypical.getValue();
						String newStr = TypicalValueTypical.getValue().trim().replaceAll(",", "");
						
						if(!str.equals(newStr)){
							TypicalValueTypical.setValue(newStr);
							return;
						}
						
						TypicalValueTypical.validate();
						save.setEnabled(true);

					if (typicalValue.getPriceComponent() != null
							&& !StringUtils.isTrimEmpty(typicalValue.getPriceComponent().getComponentCode()))
						if (typicalValue.getPriceComponent().getComponentCode().toLowerCase().equals("moisture")) {
							Moisture = true;
						} else if (typicalValue.getPriceComponent().getComponentCode().toLowerCase().equals("wmt")) {
							WMT = true;
						} /*
							 * else if (typicalValue.getPriceComponent().
							 * getComponentCode().toLowerCase().equals("dmt")) {
							 * DMT = true; }
							 */ else {
							Moisture = false;
							WMT = false;
							DMT = false;
						}

				TextField MaxValueTypical = new TextField();
				MaxValueTypical.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
						"The Max Value is a Double and has 1-3 decimal places."));
				MaxValueTypical.addValueChangeListener(e1 -> {
					try {
						String str = MaxValueTypical.getValue();
						String newStr = MaxValueTypical.getValue().trim().replaceAll(",", "");
						
						if(!str.equals(newStr)){
							MaxValueTypical.setValue(newStr);
							return;
						}
						MaxValueTypical.validate();
						save.setEnabled(true);

						} catch (InvalidValueException e2) {
							Notification.show(e2.getMessage());
							TypicalValueTypical.setValidationVisible(true);
							save.setEnabled(false);
						}
					});

				TextField MinValueTypical = new TextField();
				MinValueTypical.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
						"The Max Value is a Double and has 1-3 decimal places."));
				MinValueTypical.addValueChangeListener(e1 -> {
					try {
						String str = MinValueTypical.getValue();
						String newStr = MinValueTypical.getValue().trim().replaceAll(",", "");
						
						if(!str.equals(newStr)){
							MinValueTypical.setValue(newStr);
							return;
						}
						
						MinValueTypical.validate();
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

					if (Moisture || WMT) {
						TypicalValueTypical.addValueChangeListener(e1 -> {
							CountDWT(table, "TypicalValue");
						});

						MaxValueTypical.addValueChangeListener(e1 -> {
							CountDWT(table, "MaxValue");
						});

						MinValueTypical.addValueChangeListener(e1 -> {
							CountDWT(table, "MinValue");
						});
					}

					List<Object> titleListTypical = new Vector();
					titleListTypical.add(ParameterNameTypical);
					titleListTypical.add(TypicalValueTypical);
					titleListTypical.add(MaxValueTypical);
					titleListTypical.add(MinValueTypical);

					int col = 4;
					for (Ladingbill bl : blList) {
						ResourceComponent resourcecomponentEvent = resourceComponentService
								.findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(resourceItem, bl,
										null, typicalValue.getPriceComponent());
						TextField oneTextField = new TextField();
						if (resourcecomponentEvent != null && resourcecomponentEvent.getValue() != null) {
							oneTextField.setValue(df.format(resourcecomponentEvent.getValue()));
						} else if (typicalValue.getPriceComponent().getId() == ItemConstants.PRICE_INDEX_WMT) {
							oneTextField.setValue(df.format(bl.getWeight()));
						} else if (isSell) {

							ResourceComponent resourcecomponentBuyEvent = resourceComponentService
									.findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(
											resourceItem.getCounterpartyResource(), bl, null,
											typicalValue.getPriceComponent());
							if (resourcecomponentBuyEvent != null && resourcecomponentBuyEvent.getValue() != null) {
								oneTextField.setValue(df.format(resourcecomponentBuyEvent.getValue()));
							} else {
								Ladingbill pBLlist = blMappingService.findParentByChildBL(bl);
								if (pBLlist != null) {
									ResourceComponent resourcecomponentPBuyEvent = resourceComponentService
											.findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(
													resourceItem.getCounterpartyResource(), pBLlist, null,
													typicalValue.getPriceComponent());
									if (resourcecomponentPBuyEvent != null
											&& resourcecomponentPBuyEvent.getValue() != null)
										oneTextField.setValue(df.format(resourcecomponentPBuyEvent.getValue()));
								}
							}
					}
					titleListTypical.add(oneTextField);
					
					if (Moisture) {
						String itemProperty = (String) visableList.get(col);
						oneTextField.addValueChangeListener(e1 -> {
							if (updating) {
								if (updateCol.size() == 0) {
									updating = false;
								}
							} else {
								updating = true;
								
								updateCol.addAll(loadCol);
								updateCol.remove(bl.getBlRef()+"|Load|"+bl.getLoadingPort().getName());
								
								updateLoadParameter(table, 0, typicalValue.getPriceComponent(), oneTextField.getValue());
							}
							
							CountDWT(table, itemProperty);
						});
				    } else if (WMT) {
				    	String itemProperty = (String) visableList.get(col);
				    	oneTextField.addValueChangeListener(e1 -> {
							CountDWT(table, itemProperty);
						});
				    } else if (DMT) {
				    	/*自动计算*/
				    } else {
				    	oneTextField.addValueChangeListener(e2 -> {
							String title = bl.getBlRef()+"|Load|"+bl.getLoadingPort().getName();
							
							if (updating) {
								if (updateCol.size() == 0) {
									updating = false;
								}
							});
						} else {
							oneTextField.addValueChangeListener(e2 -> {
								String title = bl.getBlRef() + "|Load|" + bl.getLoadingPort().getName();

								if (updating) {
									if (updateCol.size() == 0) {
										updating = false;
									}
								} else {
									updating = true;

									updateCol.addAll(loadCol);
									updateCol.remove(bl.getBlRef() + "|Load|" + bl.getLoadingPort().getName());

									updateLoadParameter(table, 0, typicalValue.getPriceComponent(),
											oneTextField.getValue());
								}
							});
						}

						col++;

						if (!isSell) {
							List<Ladingbill> sellblList = blMappingService.findByParentBL(bl);
							for (Ladingbill sellbl : sellblList) {
								List<BLDDMapping> blDDMapList = blDDMappingService.findByBl(sellbl);
								for (BLDDMapping blDDMap : blDDMapList) {
									resourcecomponentEvent = resourceComponentService
											.findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(
													resourceItem, sellbl, blDDMap.getDisportDeclaration(),
													typicalValue.getPriceComponent());
									TextField oneblTextField = new TextField();
									if (resourcecomponentEvent != null && resourcecomponentEvent.getValue() != null) {
										oneblTextField.setValue(df.format(resourcecomponentEvent.getValue()));
									} else {
										BLResourceMapping sellresourceMapping = blResourceMappingService
												.findByLadingbill(sellbl);
										ResourceComponent resourcecomponentSellEvent = resourceComponentService
												.findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(
														sellresourceMapping.getContractResource(), sellbl,
														blDDMap.getDisportDeclaration(),
														typicalValue.getPriceComponent());
										if (resourcecomponentSellEvent != null
												&& resourcecomponentSellEvent.getValue() != null) {
											oneblTextField.setValue(df.format(resourcecomponentSellEvent.getValue()));
										}
									}
									titleListTypical.add(oneblTextField);

									if (Moisture || WMT) {
										String itemProperty = (String) visableList.get(col);
										oneblTextField.addValueChangeListener(e1 -> {
											CountDWT(table, itemProperty);
										});
									}

									col++;
									
									for(ContractShipmentEvent resultevent : resulteventList){
										 resourcecomponentEvent = resourceComponentService
												.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent
												(resourceItem,sellbl,blDDMap.getDisportDeclaration(),typicalValue.getPriceComponent(),resultevent);
										TextField oneResultTextField = new TextField();
										if (resourcecomponentEvent != null && resourcecomponentEvent.getValue() != null){
											oneResultTextField.setValue(df.format(resourcecomponentEvent.getValue()));
										}else{
											ResourceComponent resourcecomponentEventCIQ = resourceComponentService
													.findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(resourceItem, sellbl, blDDMap.getDisportDeclaration() ,
															typicalValue.getPriceComponent());
											if (resourcecomponentEventCIQ != null && resourcecomponentEventCIQ.getValue() != null){
												oneResultTextField.setValue(df.format(resourcecomponentEventCIQ.getValue()));
											}
										}
										titleListTypical.add(oneResultTextField);
										
										if (Moisture || WMT) {
											String itemProperty = (String) visableList.get(col);
											oneResultTextField.addValueChangeListener(e1 -> {
									    		CountDWT(table, itemProperty);
									    	});
									    }
										
										col ++;
									}
								}
							}
						} else {
							List<BLDDMapping> blDDMapList = blDDMappingService.findByBl(bl);
							for (BLDDMapping blDDMap : blDDMapList) {
								resourcecomponentEvent = resourceComponentService
										.findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(resourceItem,
												bl, blDDMap.getDisportDeclaration(), typicalValue.getPriceComponent());
								TextField oneblTextField = new TextField();
								if (resourcecomponentEvent != null && resourcecomponentEvent.getValue() != null) {
									oneblTextField.setValue(df.format(resourcecomponentEvent.getValue()));
								}
								titleListTypical.add(oneblTextField);

								if (Moisture || WMT) {
									String itemProperty = (String) visableList.get(col);
									oneblTextField.addValueChangeListener(e1 -> {
										CountDWT(table, itemProperty);
									});
								}
								
								for(ContractShipmentEvent resultevent : resulteventList){
									 resourcecomponentEvent = resourceComponentService
											.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent
											(resourceItem,bl,blDDMap.getDisportDeclaration(),typicalValue.getPriceComponent(),resultevent);
									TextField oneResultTextField = new TextField();
									if (resourcecomponentEvent != null && resourcecomponentEvent.getValue() != null){
										oneResultTextField.setValue(df.format(resourcecomponentEvent.getValue()));
									}else{
										ResourceComponent resourcecomponentEventCIQ = resourceComponentService
												.findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(resourceItem,
														bl, blDDMap.getDisportDeclaration(), typicalValue.getPriceComponent());
										if (resourcecomponentEventCIQ != null && resourcecomponentEventCIQ.getValue() != null){
											oneResultTextField.setValue(df.format(resourcecomponentEventCIQ.getValue()));
										}
									}
									titleListTypical.add(oneResultTextField);
									
									if (Moisture || WMT) {
										String itemProperty = (String) visableList.get(col);
										oneResultTextField.addValueChangeListener(e1 -> {
								    		CountDWT(table, itemProperty);
								    	});
								    }
									
									col ++;
								}
								
								col ++;
							}
						}
					


					Object[] linesTypical = new Object[titleListTypical.size()];

					for (int k = 0; k < titleListTypical.size(); k++) {
						linesTypical[k] = titleListTypical.get(k);
					}
					table.addItem(linesTypical, new Integer(j));
					j++;
				}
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

			// 临时关闭增加新Component的功能
			addOneRow.setVisible(false);

			addOneRow.addClickListener(e -> {
				ComboBox ParameterNameTypical = new ComboBox();
				BeanItemContainer<PriceIndex> elementName = new BeanItemContainer<PriceIndex>(PriceIndex.class);
				elementName.addAll(elementNameList);
				ParameterNameTypical.setContainerDataSource(elementName);
				ParameterNameTypical.setItemCaptionMode(ItemCaptionMode.PROPERTY);
				ParameterNameTypical.setItemCaptionPropertyId("componentCode");
				ParameterNameTypical.setNullSelectionAllowed(false);
				TextField TypicalValueTypical = new TextField();
				TextField MaxValueTypical = new TextField();

				MaxValueTypical.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
						"The Max Value is a Double and has 1-3 decimal places."));

				MaxValueTypical.addValueChangeListener(new Property.ValueChangeListener() {
					public void valueChange(ValueChangeEvent event) {
						try {
							String str = MaxValueTypical.getValue();
							String newStr = MaxValueTypical.getValue().trim().replaceAll(",", "");
							
							if(!str.equals(newStr)){
								MaxValueTypical.setValue(newStr);
								return;
							}
							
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
				MinValueTypical.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
						"The Min Value is a Double and has 1-3 decimal places."));
				MinValueTypical.addValueChangeListener(new Property.ValueChangeListener() {
					public void valueChange(ValueChangeEvent event) {
						try {
							String str = MinValueTypical.getValue();
							String newStr = MinValueTypical.getValue().trim().replaceAll(",", "");
							
							if(!str.equals(newStr)){
								MinValueTypical.setValue(newStr);
								return;
							}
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

					oneTextField.addValueChangeListener(e1 -> {
						if (updating) {
							if (updateCol.size() == 0) {
								updating = false;
							}
						} else {
							updating = true;

							updateCol.addAll(loadCol);
							updateCol.remove(bl.getBlRef()+"|Load|"+bl.getLoadingPort().getName());
							
							PriceIndex priceIndex = null;
							if (ParameterNameTypical.getValue() != null) {
								priceIndex = (PriceIndex) ParameterNameTypical.getValue();
							}
							updateLoadParameter(table, new Integer(table.getItemIds().size()) + 1, priceIndex, oneTextField.getValue());
						}
					});

					if (!isSell) {
						List<Ladingbill> sellblList = blMappingService.findByParentBL(bl);
						for (Ladingbill sellbl : sellblList) {
							List<BLDDMapping> blDDMapList = blDDMappingService.findByBl(sellbl);
							for (BLDDMapping blDDMap : blDDMapList) {
								TextField oneblTextField = new TextField();
								titleListTypical.add(oneblTextField);
							}
						}
					} else {
						List<BLDDMapping> blDDMapList = blDDMappingService.findByBl(bl);
						for (BLDDMapping blDDMap : blDDMapList) {
							TextField oneblTextField = new TextField();
							titleListTypical.add(oneblTextField);
						}

					}

					for (ContractShipmentEvent resultevent : resulteventList) {
						TextField oneResultTextField = new TextField();
						titleListTypical.add(oneResultTextField);
					}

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
							if (ContractValue.getValue() != null && !ContractValue.getValue().isEmpty()) {
								resourcecomponent.setValue(new Double(ContractValue.getValue()));
							} else {
								resourcecomponent.setValue(new Double("0"));
							}
							if (MaxValueValue.getValue() != null && !MaxValueValue.getValue().isEmpty())
								resourcecomponent.setMaxValue(new Double(MaxValueValue.getValue()));
							if (MinValueValue.getValue() != null && !MinValueValue.getValue().isEmpty())
								resourcecomponent.setMinValue(new Double(MinValueValue.getValue()));
							resourcecomponent.setComponentName("Contract Value");
							resourceComponentService.save(resourcecomponent);
						} else {
							ResourceComponent newresourcecomponent = new ResourceComponent();
							newresourcecomponent.setContractresource(resourceItem);
							newresourcecomponent.setPriceComponent(priceComponent);
							newresourcecomponent.setEvent(contractShipEvent);
							newresourcecomponent.setComponentName("Contract Value");
							if (ContractValue.getValue() != null && !ContractValue.getValue().isEmpty()) {
								newresourcecomponent.setValue(new Double(ContractValue.getValue()));
							} else {
								newresourcecomponent.setValue(0.0);
							}
							if (MaxValueValue.getValue() != null && !MaxValueValue.getValue().isEmpty())
								newresourcecomponent.setMaxValue(new Double(MaxValueValue.getValue()));
							if (MinValueValue.getValue() != null && !MinValueValue.getValue().isEmpty())
								newresourcecomponent.setMinValue(new Double(MinValueValue.getValue()));
							resourceComponentService.save(newresourcecomponent);
						}
					}

					for (Object visableName : visableList) {
						String name = (String) visableName;
						if (!name.equals("MinValue") && !name.equals("MaxValue") && !name.equals("TypicalValue")
								&& !name.equals("ParameterName")) {
							StringTokenizer st = new StringTokenizer(name, "|");
							Vector elements = new Vector();
							while (st.hasMoreElements()) {
								elements.addElement(st.nextToken().trim());
							}
							TextField ComponentValue = (TextField) (item.getItemProperty(visableName).getValue());
							if (elements.size() >= 3) {
								String flag = (String) elements.get(1);
								if (flag.equals("Load")) {
									Ladingbill bl = billLadingService.findByResourceAndBlRef(resourceItem,
											(String) elements.get(0));
									ResourceComponent resourcecomponentEvent = resourceComponentService
											.findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(
													resourceItem, bl, null, priceComponent);
									if (resourcecomponentEvent != null) {
										if (ComponentValue.getValue() != null && !ComponentValue.getValue().isEmpty()) {
											resourcecomponentEvent.setValue(new Double(ComponentValue.getValue()));
										} else {
											resourcecomponentEvent.setValue(null);
										}
										resourcecomponentEvent.setComponentName((String) visableName);
										resourceComponentService.save(resourcecomponentEvent);
									} else {
										ResourceComponent newresourcecomponentEvent = new ResourceComponent();
										newresourcecomponentEvent.setContractresource(resourceItem);
										newresourcecomponentEvent.setPriceComponent(priceComponent);
										newresourcecomponentEvent.setBl(bl);
										newresourcecomponentEvent.setComponentName((String) visableName);
										if (ComponentValue.getValue() != null && !ComponentValue.getValue().isEmpty()) {
											newresourcecomponentEvent.setValue(new Double(ComponentValue.getValue()));
											resourceComponentService.save(newresourcecomponentEvent);
										}
									}
								}

								if (flag.equals("Disport")) {
									Ladingbill bl;
									DisportDeclaration dd;
									if (!isSell) {
										bl = billLadingService.findByResourceCounterpartyResourceAndBlRef(resourceItem,
												(String) elements.get(0));
										dd = disportDeclarationService.findByResourceCounterpartyResourceAndPortName(
												resourceItem, (String) elements.get(2));
									} else {
										bl = billLadingService.findByResourceAndBlRef(resourceItem,
												(String) elements.get(0));
										dd = disportDeclarationService.findByResourceAndPortName(resourceItem,
												(String) elements.get(2));
									}

									ResourceComponent resourcecomponentEvent = resourceComponentService
											.findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(
													resourceItem, bl, dd, priceComponent);
									if (resourcecomponentEvent != null) {
										if (ComponentValue.getValue() != null && !ComponentValue.getValue().isEmpty()) {
											resourcecomponentEvent.setValue(new Double(ComponentValue.getValue()));
										} else {
											resourcecomponentEvent.setValue(null);
										}
										resourcecomponentEvent.setComponentName((String) visableName);
										resourceComponentService.save(resourcecomponentEvent);
									} else {
										ResourceComponent newresourcecomponentEvent = new ResourceComponent();
										newresourcecomponentEvent.setContractresource(resourceItem);
										newresourcecomponentEvent.setPriceComponent(priceComponent);
										newresourcecomponentEvent.setBl(bl);
										newresourcecomponentEvent.setDisportDeclaration(dd);
										newresourcecomponentEvent.setComponentName((String) visableName);
										if (ComponentValue.getValue() != null && !ComponentValue.getValue().isEmpty()) {
											newresourcecomponentEvent.setValue(new Double(ComponentValue.getValue()));
											resourceComponentService.save(newresourcecomponentEvent);
										}
									}
								}
								
								if(flag.equals("Actual Results")){
									ContractShipmentEvent resultEvent = contractShipmentEventService.findByContractresourceAndEventName(resourceItem, (String) elements.get(1));
									Ladingbill bl = billLadingService.findByResourceAndBlRef(resourceItem, (String) elements.get(0));
									DisportDeclaration dd ;
									if (!isSell) {
										 bl = billLadingService.findByResourceCounterpartyResourceAndBlRef(resourceItem, (String) elements.get(0));
										 dd = disportDeclarationService.findByResourceCounterpartyResourceAndPortName(resourceItem, (String) elements.get(2));
									} else {
										 bl = billLadingService.findByResourceAndBlRef(resourceItem, (String) elements.get(0));
										 dd = disportDeclarationService.findByResourceAndPortName(resourceItem, (String) elements.get(2));
									}
										
									ResourceComponent resourcecomponentEvent = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(resourceItem, bl,dd, priceComponent,resultEvent);
									if(resourcecomponentEvent!=null){
										if (ComponentValue.getValue() != null && !ComponentValue.getValue().isEmpty()){
											resourcecomponentEvent.setValue(new Double(ComponentValue.getValue()));
										}else{
											resourcecomponentEvent.setValue(null);
										}
										resourcecomponentEvent.setComponentName((String) visableName);
										resourceComponentService.save(resourcecomponentEvent);
									}else {
										ResourceComponent newresourcecomponentEvent = new ResourceComponent();
										newresourcecomponentEvent.setContractresource(resourceItem);
										newresourcecomponentEvent.setPriceComponent(priceComponent);
										newresourcecomponentEvent.setEvent(resultEvent);
										newresourcecomponentEvent.setDisportDeclaration(dd);
										newresourcecomponentEvent.setBl(bl);
										newresourcecomponentEvent.setComponentName((String) visableName);
										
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
				Notification success = new Notification("数据保存成功！");
				success.setDelayMsec(1000);
				success.setStyleName("bar success small");
				success.setPosition(Position.BOTTOM_CENTER);
				success.show(Page.getCurrent());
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

	@SuppressWarnings("rawtypes")
	private void CountDWT(Table table, String itemProperty) {
		int MoistureCol = 0;
		int WMTCol = 0;
		int DMTCol = 0;

		for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
			int iid = (Integer) ids.next();

			com.vaadin.data.Item item = table.getItem(iid);

			ComboBox ParameterName = (ComboBox) (item.getItemProperty("ParameterName").getValue());

			if (ParameterName.getValue() != null) {
				PriceIndex priceIndex = (PriceIndex) ParameterName.getValue();

				if (priceIndex.getComponentCode().toLowerCase().equals("moisture")) {
					MoistureCol = iid;
				} else if (priceIndex.getComponentCode().toLowerCase().equals("wmt")) {
					WMTCol = iid;
				} else if (priceIndex.getComponentCode().toLowerCase().equals("dmt")) {
					DMTCol = iid;
				}
			}
		}

		if (MoistureCol > 0 && WMTCol > 0 && DMTCol > 0) {
			BigDecimal MoistureValue = new BigDecimal(0);
			BigDecimal WMTValue = new BigDecimal(0);
			BigDecimal DMTValue = new BigDecimal(0);

			com.vaadin.data.Item DMTItemTmp = table.getItem(DMTCol);
			TextField DMTTmp = (TextField) (DMTItemTmp.getItemProperty(itemProperty).getValue());

			com.vaadin.data.Item TypicalItemTmp = table.getItem(WMTCol);
			TextField TypicalTmp = (TextField) (TypicalItemTmp.getItemProperty(itemProperty).getValue());
			if (!StringUtils.isTrimEmpty(TypicalTmp.getValue()) && TypicalTmp.getValue().matches("^\\d+(.\\d*)?$"))
				WMTValue = new BigDecimal(TypicalTmp.getValue().replaceAll(",", ""));

			com.vaadin.data.Item MoistureItemTmp = table.getItem(MoistureCol);
			TextField MoistureTmp = (TextField) (MoistureItemTmp.getItemProperty(itemProperty).getValue());
			if (!StringUtils.isTrimEmpty(MoistureTmp.getValue()) && MoistureTmp.getValue().matches("^\\d+(.\\d*)?$"))
				MoistureValue = new BigDecimal(MoistureTmp.getValue().replaceAll(",", ""));

			DMTValue = new BigDecimal(100).subtract(MoistureValue);
			DMTValue = WMTValue.multiply(DMTValue).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);

			DecimalFormat df = new DecimalFormat("######.###");
			DMTTmp.setValue(df.format(DMTValue.doubleValue()));
		}
	}

	@SuppressWarnings("rawtypes")
	private void updateLoadParameter(Table table, int col, PriceIndex priceIndex, String value) {
		if (ObjectUtils.isEmpty(updateCol)) {
			updating = false;
			return;
		}

		if (col == 0 && (priceIndex == null || priceIndex.getId() == null))
			return;

		PriceIndex tmp = priceComponentService.findById(priceIndex.getId());
		if (tmp.getComponentType() != null 
				&& tmp.getComponentType().getId().intValue() == ItemConstants.ITEM_QUANTITY_COMPONENT) {
			/*
			 * 添加事件时，同一个资源拆分多张提单的情况下，如果更新其中一张提单的指标，那么默认其他提单的指标同时更新成一样的值.
			 * 装港一般一样，卸港可能有不一样的情况.
			 * 重量不需要更新成一样的值，只需要带化学和物理指标值.
			 */
			
			return;
		}
		
		for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
			int iid = (Integer) ids.next();

			com.vaadin.data.Item item = table.getItem(iid);

			boolean update = false;
			if (priceIndex != null) {
				ComboBox priceComponentValue = (ComboBox) (item.getItemProperty("ParameterName").getValue());

				PriceIndex priceComponent = (PriceIndex) priceComponentValue.getValue();

				if (priceIndex.getId().intValue() == priceComponent.getId().intValue()) {
					update = true;
				}
			}

			if (col > 0 && col == iid) {
				update = true;
			}

			if (update) {
				Iterator<String> iterator = updateCol.iterator();
				while (iterator.hasNext()) {
					String title = iterator.next();
					updateCol.remove(title);

					if (item.getItemProperty(title) != null) {
						TextField oneblTextField = (TextField) (item.getItemProperty(title).getValue());
						oneblTextField.setValue(value);
					}
				}

				break;
			}
		}
	}
}
