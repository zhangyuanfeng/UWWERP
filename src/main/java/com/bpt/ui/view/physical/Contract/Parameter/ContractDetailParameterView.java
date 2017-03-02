package com.bpt.ui.view.physical.Contract.Parameter;

import java.text.DecimalFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractPayment;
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
import com.constant.ItemConstants;
import com.vaadin.data.Property;
import com.vaadin.data.Property.ValueChangeEvent;
import com.vaadin.data.Property.ValueChangeListener;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.NativeSelect;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Select;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class ContractDetailParameterView extends CustomComponent {

	private Contract contract;

	private ContractresourceService contractresourceService;

	private CommodityTypicalValueService commodityTypicalValueService;

	private ContractShipmentEventService contractShipmentEventService;

	private ResourceComponentService resourceComponentService;

	private PriceComponentService priceComponentService;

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

		setCaption("Parameter");
		setSizeFull();

		// 主布局
		mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block erp-gridLayout v-scrollable erp-componentAutoHeight");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);
	}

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

		// List<ContractShipmentEvent> shipeventList =
		// contractShipmentEventService.findByContractAndParamenterUpdateNeed(contract,1);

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
			// panel.addStyleName("erp-pull-left erp-mr-15");
			mainLayout.addComponent(panel);

			List<ContractShipmentEvent> resourceeventList = null;

			List<ContractShipmentEvent> shipeventList = contractShipmentEventService
					.findByContractResouceAndParamenterUpdateNeed(resourceItem, 1);

			if (resourceItem.getCounterpartyResource() != null) {
				resourceeventList = contractShipmentEventService
						.findByContractAndParamenterUpdateNeed(resourceItem.getCounterpartyResource().getContract(), 1);
			}

			// Label Commodity = new Label();
			// Commodity.addStyleName("erp-fs-14 erp-pull-left");
			if (!isSell) {
				// Commodity.setValue("Commodity "+i+" Resource
				// Id:"+resourceItem.getResourceRef());
				panel.setHeader("Commodity " + i + " Resource Id:" + resourceItem.getResourceRef());
			} else {
				if (resourceItem.getCounterpartyResource() != null) {
					// Commodity.setValue("Commodity "+i+" Batch
					// Id:"+resourceItem.getResourceRef()+" Resource
					// Id:"+resourceItem.getCounterpartyResource().getResourceRef());
					panel.setHeader("Commodity " + i + " Batch Id:" + resourceItem.getResourceRef() + " Resource Id:"
							+ resourceItem.getCounterpartyResource().getResourceRef());
				} else {
					// Commodity.setValue("Commodity "+i+" Batch
					// Id:"+resourceItem.getResourceRef()+" No Resource
					// Allocate.");
					panel.setHeader(
							"Commodity " + i + " Batch Id:" + resourceItem.getResourceRef() + " No Resource Allocate.");
				}
			}
			// operation.addComponent(Commodity);

			// List<CommodityTypicalValue> typicalValueList =
			// commodityTypicalValueService.findByCommodity(resourceItem.getCommodity());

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
					for (ContractShipmentEvent shipevent : resourceeventList) {
						if (contractShipEvent != null) {
							if (!shipevent.getEventId().equals(contractShipEvent.getEventId())) {
								visableList.add(shipevent.getEventName());
								table.addContainerProperty(shipevent.getEventName(), TextField.class, null);

								Select select = new Select(shipevent.getEventName());
								select.addItem("other loading");
								select.addItem("other first load");
								select.addItem("other unload");
								select.addValueChangeListener(new ValueChangeListener() {
									public void valueChange(ValueChangeEvent event) {
										// System.out.println(event.getProperty().getValue());
										// TextField newText = new TextField();
										// newText.addValidator(new
										// RegexpValidator("^\\d{1,10}(.\\d{0,3})?$",
										// "The newText is a Double and has 1-3
										// decimal places."));
										// newText.setValue(df.format(Double.valueOf("1111")));
										// table.getItem(3).getItemProperty(shipevent.getEventName()).setValue(newText);
										int rnum = 1;
										List<ContractShipmentEvent> resourceeventList2=contractShipmentEventService
										.findByContractAndParamenterUpdateNeed(resourceItem.getCounterpartyResource().getContract(), 1);
										for (ResourceComponent typicalValue : typicalComponent) {
											for (ContractShipmentEvent resource : resourceeventList2) {
												if (resource != null) {
													if (!resource.getEventId().equals(resource.getEventId())) {
														ResourceComponent resourcecomponentEvent = resourceComponentService
																.findByContractresourceAndEventAndPriceComponent(
																		resourceItem, resource,
																		typicalValue.getPriceComponent());
														TextField newText = new TextField();
														newText.addValidator(new RegexpValidator(
																"^\\d{1,10}(.\\d{0,3})?$",
																"The newText is a Double and has 1-3 decimal places."));
														newText.setValue(df.format(resourcecomponentEvent.getValue()));
														table.getItem(rnum).getItemProperty(resource.getEventName())
																.setValue(newText);
													}
												}
											}
										}
									}
								});
								mainLayout.addComponent(select);
							}
						}
					}
				}

			}

			System.out.println(typicalComponent.size());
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

				if (shipeventList.size() > 0) {
					for (ContractShipmentEvent shipevent : shipeventList) {
						if (contractShipEvent != null) {
							if (!shipevent.getEventId().equals(contractShipEvent.getEventId())) {
								ResourceComponent resourcecomponentEvent = resourceComponentService
										.findByContractresourceAndEventAndPriceComponent(resourceItem, shipevent,
												typicalValue.getPriceComponent());
								TextField oneTextField = new TextField();
								if (resourcecomponentEvent != null && resourcecomponentEvent.getValue() != null)
									oneTextField.setValue(df.format(resourcecomponentEvent.getValue()));
								titleListTypical.add(oneTextField);
							}
						}
					}
				}

				/*
				 * else{ if(resourceeventList !=null){ for(ContractShipmentEvent
				 * shipevent:resourceeventList){
				 * if(!shipevent.getEventId().equals(contractShipEvent.
				 * getEventId())){ ResourceComponent resourcecomponentEvent =
				 * resourceComponentService.
				 * findByContractresourceAndEventAndPriceComponent(resourceItem.
				 * getCounterpartyResource(),
				 * shipevent,typicalValue.getPriceComponent()); TextField
				 * oneTextField = new TextField();
				 * if(resourcecomponentEvent!=null &&
				 * resourcecomponentEvent.getValue()!=null)
				 * oneTextField.setValue(df.format(resourcecomponentEvent.
				 * getValue())); titleListTypical.add(oneTextField); } } }
				 */

				Object[] linesTypical = new Object[titleListTypical.size()];

				for (int k = 0; k < titleListTypical.size(); k++) {
					linesTypical[k] = titleListTypical.get(k);
				}
				table.addItem(linesTypical, new Integer(j));
				j++;
			}

			List<PriceIndex> addtionItemList;

			/*
			 * // addtionItemList =
			 * resourceComponentService.QueryDistinctCompontByContractresource(
			 * resourceItem.getCounterpartyResource(),resourceItem.getCommodity(
			 * ));
			 * 
			 * addtionItemList =
			 * resourceComponentService.QueryDistinctCompontByContractresource(
			 * resourceItem,resourceItem.getCommodity());
			 * 
			 * 
			 * for(PriceIndex addtionItem: addtionItemList){
			 * if(!addtionItem.getComponentCode().equals("WMT")&&!addtionItem.
			 * getComponentCode().equals("DMT")&&!addtionItem.getComponentCode()
			 * .equals("MT")){ ComboBox ParameterNameTypical = new ComboBox();
			 * ParameterNameTypical.setContainerDataSource(elementName);
			 * ParameterNameTypical.setItemCaptionMode(ItemCaptionMode.PROPERTY)
			 * ; ParameterNameTypical.setItemCaptionPropertyId("componentCode");
			 * ParameterNameTypical.setValue(addtionItem);
			 * ParameterNameTypical.setEnabled(false); TextField
			 * TypicalValueTypical = new TextField();
			 * 
			 * ResourceComponent resourcecomponent = resourceComponentService.
			 * findByContractresourceAndEventAndPriceComponent(resourceItem,
			 * contractShipEvent,addtionItem);
			 * 
			 * TextField MaxValueTypical = new TextField();
			 * MaxValueTypical.addValidator(new RegexpValidator(
			 * "^\\d{1,10}(.\\d{0,3})?$","The Max Value is a Double and has 1-3 decimal places."
			 * )); MaxValueTypical.addValueChangeListener(e1 -> { try {
			 * MaxValueTypical.validate(); save.setEnabled(true);
			 * 
			 * } catch (InvalidValueException e2) {
			 * Notification.show(e2.getMessage());
			 * MaxValueTypical.setValidationVisible(true);
			 * save.setEnabled(false); } }); if (resourcecomponent!=null &&
			 * resourcecomponent.getMaxValue()!=null)
			 * MaxValueTypical.setValue(df.format(resourcecomponent.getMaxValue(
			 * )));
			 * 
			 * TextField MinValueTypical = new TextField();
			 * MinValueTypical.addValidator(new RegexpValidator(
			 * "^\\d{1,10}(.\\d{0,3})?$","The Max Value is a Double and has 1-3 decimal places."
			 * )); MinValueTypical.addValueChangeListener(e1 -> { try {
			 * MinValueTypical.validate(); save.setEnabled(true);
			 * 
			 * } catch (InvalidValueException e2) {
			 * Notification.show(e2.getMessage());
			 * MinValueTypical.setValidationVisible(true);
			 * save.setEnabled(false); } }); if (resourcecomponent!=null &&
			 * resourcecomponent.getMinValue()!=null)
			 * MinValueTypical.setValue(df.format(resourcecomponent.getMinValue(
			 * )));
			 * 
			 * List<Object> titleListTypical = new Vector();
			 * titleListTypical.add(ParameterNameTypical);
			 * titleListTypical.add(TypicalValueTypical);
			 * titleListTypical.add(MaxValueTypical);
			 * titleListTypical.add(MinValueTypical);
			 * 
			 * if(!isSell){ if(shipeventList.size()>0){
			 * for(ContractShipmentEvent shipevent:shipeventList){
			 * ResourceComponent resourcecomponentEvent =
			 * resourceComponentService.
			 * findByContractresourceAndEventAndPriceComponent(resourceItem,
			 * shipevent,addtionItem); TextField oneTextField = new TextField();
			 * if(resourcecomponentEvent!=null &&
			 * resourcecomponentEvent.getValue()!=null)
			 * oneTextField.setValue(df.format(resourcecomponentEvent.getValue()
			 * )); titleListTypical.add(oneTextField); } } }else{
			 * if(resourceeventList !=null){ for(ContractShipmentEvent
			 * shipevent:resourceeventList){ ResourceComponent
			 * resourcecomponentEvent = resourceComponentService.
			 * findByContractresourceAndEventAndPriceComponent(resourceItem.
			 * getCounterpartyResource(), shipevent,addtionItem); TextField
			 * oneTextField = new TextField(); oneTextField.setEnabled(false);
			 * if(resourcecomponentEvent!=null &&
			 * resourcecomponentEvent.getValue()!=null)
			 * oneTextField.setValue(df.format(resourcecomponentEvent.getValue()
			 * )); titleListTypical.add(oneTextField); } } }
			 * 
			 * Object[] linesTypical = new Object[titleListTypical.size()] ;
			 * 
			 * for(int k = 0;k<titleListTypical.size();k++){ linesTypical[k] =
			 * titleListTypical.get(k); } table.addItem(linesTypical , new
			 * Integer(j)); j++; } }
			 */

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

				if (shipeventList.size() > 0) {
					for (ContractShipmentEvent shipevent : shipeventList) {
						TextField oneTextField = new TextField();
						titleListTypical.add(oneTextField);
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
							resourcecomponent.setValue(new Double(ContractValue.getValue()));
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
							newresourcecomponent.setValue(new Double(ContractValue.getValue()));
							if (MaxValueValue.getValue() != null && !MaxValueValue.getValue().isEmpty())
								newresourcecomponent.setMaxValue(new Double(MaxValueValue.getValue()));
							if (MinValueValue.getValue() != null && !MinValueValue.getValue().isEmpty())
								newresourcecomponent.setMinValue(new Double(MinValueValue.getValue()));
							resourceComponentService.save(newresourcecomponent);
						}
					}
					if (shipeventList.size() > 0) {
						for (ContractShipmentEvent shipevent : shipeventList) {
							if (contractShipEvent != null) {
								if (!shipevent.getEventId().equals(contractShipEvent.getEventId())) {
									ResourceComponent resourcecomponentEvent = resourceComponentService
											.findByContractresourceAndEventAndPriceComponent(resourceItem, shipevent,
													priceComponent);
									TextField ComponentValue = (TextField) (item
											.getItemProperty(shipevent.getEventName()).getValue());
									if (resourcecomponentEvent != null) {
										if (ComponentValue.getValue() != null && !ComponentValue.getValue().isEmpty())
											resourcecomponentEvent.setValue(new Double(ComponentValue.getValue()));
										resourceComponentService.save(resourcecomponentEvent);
									} else {
										ResourceComponent newresourcecomponentEvent = new ResourceComponent();
										newresourcecomponentEvent.setContractresource(resourceItem);
										newresourcecomponentEvent.setPriceComponent(priceComponent);
										newresourcecomponentEvent.setEvent(shipevent);
										if (ComponentValue.getValue() != null && !ComponentValue.getValue().isEmpty())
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
