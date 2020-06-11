package com.bpt.ui.view.physical.Contract.Parameter;

import java.text.DecimalFormat;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.Vector;
import java.util.concurrent.CopyOnWriteArrayList;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.ResourceComponentPenalty;
import com.bpt.service.CommodityService;
import com.bpt.service.CommodityTypicalValueService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.ResourceComponentPenaltyService;
import com.bpt.service.ResourceComponentService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ERPPanel;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class ContractParameter extends CustomComponent {

	private ERPPanel panel;
	private Button save;
	private Button addOneRow;
	private Table table;
	// 资源参数界面
	private ResourceParameter resourceParameter;

	@Autowired
	private PriceIndexService priceIndexService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private ResourceComponentService resourceComponentService;
	@Autowired
	private CommodityTypicalValueService commodityTypicalValueService;
	@Autowired
	private ResourceComponentPenaltyService resourceComponentPenaltyService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private CommodityService commodityService;
	
	private BeanItemContainer<ResourceComponent> container;
	// 资源组成
	private List<ResourceComponent> resourceComponents = new ArrayList<>();

	// 新增时可能的指标元素
	private List<PriceIndex> priceIndexList = new CopyOnWriteArrayList<>();
	// 新增时已选的指标元素
	private List<PriceIndex> seletedPriceIndexList = new CopyOnWriteArrayList<>();
	// 当前资源
	private Contractresource resource;
	// 合同事件
	private ContractShipmentEvent contractShipEvent;

	private Map<ComboBox, BeanItemContainer<PriceIndex>> componts = new HashMap<>();
	private boolean isUpdating = false;

	//
	private Map<PriceIndex, ResourceComponent> rangeMap = new HashMap<>();

	public ContractParameter(ResourceParameter resourceParameter) {
		this.resourceParameter = resourceParameter;
	}
	
	private List<BLParameter> bLParameters = new ArrayList<>();

	@PostConstruct
	private void init() {
		initData();
		initUI();
		initEvent();
	}

	public void save() {
		for (ResourceComponent rresourceComponent : resourceComponents) {
			if (rresourceComponent.getValue() == null) {
				rresourceComponent.setValue(new BigDecimal("0"));
			}
			resourceComponentService.save(rresourceComponent);
		}
	}

	private void initEvent() {
		// 保存
		save.addClickListener(e -> {
//			for (ResourceComponent rresourceComponent : resourceComponents) {
//				if (rresourceComponent.getValue() == null) {
//					rresourceComponent.setValue(new BigDecimal("0"));
//				}
//				resourceComponentService.save(rresourceComponent);
//			}
			System.out.println("Contract Parameter Save.");
			resourceParameter.save();
			NotificationUtil.success("Resource Parameter has saved!");
			resourceParameter.refreshUI();
		});
		// 新增
		addOneRow.addClickListener(e -> {
			isUpdating = true;
			ResourceComponent resourceComponent = new ResourceComponent();
			resourceComponent.setComponentValueStage(StringConstants.Contract_Value);
			resourceComponent.setEvent(contractShipEvent);
			resourceComponent.setContractresource(resource);
			resourceComponent.setValue(new BigDecimal("0"));
			resourceComponents.add(resourceComponent);
			container.removeAllItems();
			container.addAll(resourceComponents);
			table.setPageLength(container.size());
			isUpdating = false;
		});
	}

	private void initData() {
		List<Item> groups = new Vector();
		Item componentQuantityGroup = new Item();
		componentQuantityGroup.setId(ItemConstants.ITEM_QUANTITY_COMPONENT);
		groups.add(componentQuantityGroup);
		Item componentCommdityGroup = new Item();
		componentCommdityGroup.setId(ItemConstants.ITEM_COMMODITY_COMPONENT);
		groups.add(componentCommdityGroup);
		Item componentPhysicalGroup = new Item();
		componentPhysicalGroup.setId(ItemConstants.ITEM_PHYSICAL_COMPONENT);
		groups.add(componentPhysicalGroup);
		
		priceIndexList.addAll(priceIndexService.findByComponentTypes(groups));
		// 去掉提单指标
		PriceIndex blPriceIndex = priceIndexService.findById(ItemConstants.PRICE_COMPONENT_BL);
		priceIndexList.remove(blPriceIndex);
	}

	private void initUI() {
		// 自定义容器
		panel = new ERPPanel();
		// panel.setPanelHeight("500");
		// panel.setWidth("100%");
		setCompositionRoot(panel);

		// 表格
		table = buildTable();
		panel.addBodyContent(table);

		// save按钮
		save = new Button(StringConstants.SAVE);
		save.addStyleName("erp-btn erp-dark erp-mr-5");
		panel.addHeaderComponents(save);

		// add按钮
		addOneRow = new Button(StringConstants.Add_Component);
		addOneRow.addStyleName("erp-btn erp-primary");
		panel.addBottomComponents(addOneRow, null);

	}

	private void deletExistPriceIndex(PriceIndex priceIndex) {
		for (PriceIndex pi : priceIndexList) {
			// 去掉已经存在的
			if (pi.getId().equals(priceIndex.getId())) {
				priceIndexList.remove(pi);
				break;
			}
		}
	}

	// 会在新增的时候调用
	private List<PriceIndex> getCanSeleteList() {
		List<PriceIndex> pis = new ArrayList<>();
		pis.addAll(priceIndexList);
		pis.removeAll(seletedPriceIndexList);
		return pis;
	}

	private void updateCombox() {
		isUpdating = true;
		List<PriceIndex> pis = getCanSeleteList();
		Set<Entry<ComboBox, BeanItemContainer<PriceIndex>>> entrys = componts.entrySet();
		for (Entry<ComboBox, BeanItemContainer<PriceIndex>> entry : entrys) {
			ComboBox comboBox = entry.getKey();
			PriceIndex pi = null;
			if (comboBox.getValue() != null) {
				pi = (PriceIndex) comboBox.getValue();
			}

			BeanItemContainer<PriceIndex> container = entry.getValue();
			container.removeAllItems();
			// 需要添加自己
			container.addBean(pi);
			container.addAll(pis);
			comboBox.setValue(pi);
		}
		isUpdating = false;
	}

	private Table buildTable() {
		// 表格
		Table table = new Table();
		table.setWidth("100%");
		table.addStyleName("erp-table erp-table-striped");
		table.addStyleName("components-inside");

		container = new BeanItemContainer<ResourceComponent>(ResourceComponent.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("priceIndex", StringConstants.Parameter_Name);
		table.setColumnHeader("value", StringConstants.Contract_Value);
		table.setColumnHeader("minValue", StringConstants.Min_Value);
		table.setColumnHeader("maxValue", StringConstants.Max_Value);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.addGeneratedColumn("priceIndex", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ResourceComponent resourceComponent = (ResourceComponent) itemId;
				BeanItemContainer<PriceIndex> priceIndexContainer = new BeanItemContainer<PriceIndex>(PriceIndex.class);
				ComboBox priceIndexComboBox = new ComboBox();
				priceIndexComboBox.setContainerDataSource(priceIndexContainer);
				priceIndexComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
				priceIndexComboBox.setItemCaptionPropertyId("componentCode");
				priceIndexComboBox.setNullSelectionAllowed(false);

				// 如果新增，则id为空，因为未持久化
				if (resourceComponent.getId() == null) {
					componts.put(priceIndexComboBox, priceIndexContainer);
					// 新增的时候根据已经选择的筛选出剩余的，以及自己的
					if (resourceComponent.getPriceComponent() != null) {
						priceIndexContainer.addBean(resourceComponent.getPriceComponent());
					}
					priceIndexContainer.addAll(getCanSeleteList());
					// 然后再设置值
					priceIndexComboBox.setValue(resourceComponent.getPriceComponent());
					priceIndexComboBox.addValueChangeListener(e -> {
						// 肯定有值，已经禁用了空选项
						if (isUpdating == false && priceIndexComboBox.getValue() != null) {
							PriceIndex priceIndex = (PriceIndex) priceIndexComboBox.getValue();
							// 先移除之前添加的，然后添加现在添加的
							if (resourceComponent.getPriceComponent() != null) {
								seletedPriceIndexList.remove(resourceComponent.getPriceComponent());
							}
							seletedPriceIndexList.add(priceIndex);
							resourceComponent.setPriceComponent(priceIndex);
							// 重新控制所有新增的选项
							updateCombox();
						}
					});

				} else {
					// 已经持久化的不可以修改
					priceIndexComboBox.setEnabled(false);
					priceIndexContainer.addBean(resourceComponent.getPriceComponent());
					deletExistPriceIndex(resourceComponent.getPriceComponent());
					priceIndexComboBox.setValue(resourceComponent.getPriceComponent());
				}
				return priceIndexComboBox;
			}
		});

		table.addGeneratedColumn("value", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ResourceComponent resourceComponent = (ResourceComponent) itemId;
				TextField valueTextField = new TextField();
				if (resourceComponent.getValue() != null) {
					DecimalFormat formater = new DecimalFormat("##0.###");
					valueTextField.setValue(formater.format(resourceComponent.getValue()));
				}
				valueTextField.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
						"The Contract Value is a BigDecimal and has 1-3 decimal places."));
				valueTextField.addValueChangeListener(e -> {
					try {
						valueTextField.validate();
						String text = valueTextField.getValue().trim();
						if (text.isEmpty()) {
							resourceComponent.setValue(new BigDecimal("0"));
						} else {
							resourceComponent.setValue(new BigDecimal(text));
						}
						save.setEnabled(true);
						updateDmt("value");
					} catch (InvalidValueException invalidValueException) {
						NotificationUtil.error(invalidValueException.getMessage());
						save.setEnabled(false);
					}

				});
				return valueTextField;
			}
		});
		table.addGeneratedColumn("minValue", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ResourceComponent resourceComponent = (ResourceComponent) itemId;
				TextField minValueTextField = new TextField();
				if (resourceComponent.getMinValue() != null) {
					DecimalFormat formater = new DecimalFormat("##0.###");
					minValueTextField.setValue(formater.format(resourceComponent.getMinValue()));
				}
				minValueTextField.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
						"The Min Value is a BigDecimal and has 1-3 decimal places."));

				minValueTextField.addValueChangeListener(e -> {
					try {
						minValueTextField.validate();
						String text = minValueTextField.getValue().trim();
						if (text.isEmpty()) {
							resourceComponent.setMinValue(null);
						} else {
							resourceComponent.setMinValue(new BigDecimal(text));
						}
						save.setEnabled(true);
						updateDmt("minValue");
						updateRange(resourceComponent.getPriceComponent());
					} catch (InvalidValueException invalidValueException) {
						NotificationUtil.error(invalidValueException.getMessage());
						save.setEnabled(false);
					}
				});
				return minValueTextField;
			}
		});
		table.addGeneratedColumn("maxValue", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ResourceComponent resourceComponent = (ResourceComponent) itemId;
				TextField maxValueTextField = new TextField();
				if (resourceComponent.getMaxValue() != null) {
					DecimalFormat formater = new DecimalFormat("##0.###");
					maxValueTextField.setValue(formater.format(resourceComponent.getMaxValue()));
				}
				maxValueTextField.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
						"The Max Value is a BigDecimal and has 1-3 decimal places."));

				maxValueTextField.addValueChangeListener(e -> {
					try {
						maxValueTextField.validate();
						String text = maxValueTextField.getValue().trim();
						if (text.isEmpty()) {
							resourceComponent.setMaxValue(null);
						} else {
							resourceComponent.setMaxValue(new BigDecimal(text));
						}
						save.setEnabled(true);
						updateDmt("maxValue");
						updateRange(resourceComponent.getPriceComponent());
					} catch (InvalidValueException invalidValueException) {
						NotificationUtil.error(invalidValueException.getMessage());
						save.setEnabled(false);
					}
				});
				return maxValueTextField;
			}

		});

		table.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ResourceComponent resourceComponent = (ResourceComponent) itemId;

				HorizontalLayout btnLayout = new HorizontalLayout();
				btnLayout.setSpacing(true);
				ConfirmButton deleteBtn = new ConfirmButton(StringConstants.DELETE, StringConstants.CONFIRM_DELETE);
				deleteBtn.addStyleName("erp-btn erp-dark");
				btnLayout.addComponent(deleteBtn);
				deleteBtn.addClickListener(e -> {
					deleteParameter(resourceComponent);
				});

				// 不是WMT和DMT的指标可以添加子项
				Button addBtn = new Button(StringConstants.EditPenalty);
				addBtn.addStyleName("erp-btn erp-dark");
				// 未实例化的不添加按钮
				if (resourceComponent.getId() != null) {
					if ((resourceComponent.getPriceComponent().getId() != ItemConstants.PRICE_INDEX_WMT
							&& resourceComponent.getPriceComponent().getId() != ItemConstants.PRICE_INDEX_DMT)) {
						btnLayout.addComponent(addBtn);

						addBtn.addClickListener(e -> {
							BrowseResourceComponentPenaltyWindow window = context
									.getBean(BrowseResourceComponentPenaltyWindow.class);
							window.initData(resourceComponent);
							UI.getCurrent().addWindow(window);
						});
					}
				}

				return btnLayout;
			}

		});

		table.setVisibleColumns("priceIndex", "value", "minValue", "maxValue", "action");

		return table;
	}

	//去检查提单中数值情况
	private void updateRange(PriceIndex priceIndex) {
		for(BLParameter bLParameter: bLParameters){
			bLParameter.checkRangeByPriceIndex(priceIndex);
		}		
	}

	public void deleteParameter(ResourceComponent resourceComponent) {
		/* 删除记录 */
		if (resourceComponent.getPriceComponent() != null) {
			String cpName = resourceComponent.getPriceComponent().getComponentName();
			if (resourceComponent.getId() != null) {
				// 判断此删除对象在典型值表中有无数据，存在即不能被删除
				CommodityTypicalValue commodityTypicalValue = commodityTypicalValueService
						.findByCommodityIdAndPriceComponent(resourceComponent.getContractresource().getCommodityId(),
								resourceComponent.getPriceComponent());
				if (commodityTypicalValue != null || cpName.equals("WMT") || cpName.equals("MT")
						|| cpName.equals("DMT")) {
					NotificationUtil.error("Contract initial value cannot be deleted");

					return;
				} else {// 删除前先删除该指标下的子项
					List<ResourceComponentPenalty> resourceComponentPenaltyList = resourceComponentPenaltyService
							.findByResourceComponent(resourceComponent);

					for (ResourceComponentPenalty resourceComponentPenalty : resourceComponentPenaltyList) {
						resourceComponentPenaltyService.delete(resourceComponentPenalty);
					}

					resourceComponentService.delete(resourceComponent);
					resourceParameter.refreshUI();

				}
			} else {
				resourceParameter.refreshUI();

			}

		} else {
			resourceParameter.refreshUI();

		}

	}

	public void initData(Contractresource resource) {
		this.resource = resource;
		setPanelCaption(resource);
		controlBtn(resource);
		initTableData(resource);
	}

	// 初始化数据
	private void initTableData(Contractresource resource) {
		bLParameters.clear();
		resourceComponents.clear();
		container.removeAllItems();

		// 获取合同事件
		Item contractEvent = new Item();
		contractEvent.setId(ItemConstants.ITEM_CONTRACT);
		contractShipEvent = contractShipmentEventService.findByContractAndEventId(resource.getContract(),
				contractEvent);

		// 根据合同事件，查询出合同事件的资源组成
		List<ResourceComponent> resourceComponents = resourceComponentService.findByContractresourceAndEvent(resource,
				contractShipEvent);
		for (ResourceComponent resourceComponent : resourceComponents) {
			if (resourceComponent.getPriceComponent()==null||resourceComponent.getPriceComponent().getId().equals(ItemConstants.PRICE_COMPONENT_BL)) {
				continue;
			}
			this.resourceComponents.add(resourceComponent);
			// 存放的集合中，用于处理超出范围的情况
			rangeMap.put(resourceComponent.getPriceComponent(), resourceComponent);
		}
		
		specialSort(this.resourceComponents);
		container.addAll(this.resourceComponents);
		table.setPageLength(container.size());
	}
	
	private static void specialSort(List<ResourceComponent> resourceComponents) {
		List<ResourceComponent> targetResourceComponents = new ArrayList<>();
		
		resourceComponents.stream().filter((resourceComponent) -> {
			return resourceComponent.getPriceComponent().getComponentCode().equals("DMT");
		}).findFirst().ifPresent((resourceComponent) -> {
			targetResourceComponents.add(resourceComponent);
		});
		
		resourceComponents.stream().filter((resourceComponent) -> {
			return resourceComponent.getPriceComponent().getComponentCode().equals("WMT");
		}).findFirst().ifPresent((resourceComponent) -> {
			targetResourceComponents.add(resourceComponent);
		});
		
		resourceComponents.removeAll(targetResourceComponents);
		targetResourceComponents.addAll(resourceComponents);
		resourceComponents.clear();
		resourceComponents.addAll(targetResourceComponents);
	}

	// 根据合同状态控制按钮操作
	private void controlBtn(Contractresource resource) {
		Contract contract = resource.getContract();
//		if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractPosted) {
//			save.setVisible(false);
//			addOneRow.setVisible(false);
//		}
	}

	// 根据合同类型显示标题
	private void setPanelCaption(Contractresource resource) {
		Contract contract = resource.getContract();
		boolean isSell = contract.getRoleId().getId().equals(ItemConstants.ITEM_ROLE_SELLER);
		String caption = "";
		// Panel的标题
		if (isSell) {
			if (resource.getCounterpartyResource() != null) {
				caption = "Batch Id:" + resource.getResourceRef() + " Resource Id:"
						+ resource.getCounterpartyResource().getResourceRef();
			} else {
				caption = "Batch Id:" + resource.getResourceRef() + " No Resource Allocate";
			}
		} else {
			caption = " Resource Id:" + resource.getResourceRef();
		}
		panel.setHeader(caption);
	}

	// 当湿吨、水份发生变化时，动态计算干吨；而干吨发生变化时，不会反过来影响湿吨、水份
	private void updateDmt(String columnId) {
		ResourceComponent wmtResourceComponent = null;
		ResourceComponent dmtResourceComponent = null;
		ResourceComponent moistureResourceComponent = null;
		for (ResourceComponent resourceComponent : resourceComponents) {
			PriceIndex priceIndex = resourceComponent.getPriceComponent();
			switch (priceIndex.getId()) {
			case ItemConstants.PRICE_INDEX_WMT:
				wmtResourceComponent = resourceComponent;
				break;
			case ItemConstants.PRICE_INDEX_DMT:
				dmtResourceComponent = resourceComponent;
				break;
			case ItemConstants.PRICE_INDEX_Moisture:
				moistureResourceComponent = resourceComponent;
				break;
			default:
				break;
			}
		}

		// 水份可能没有
		if (moistureResourceComponent == null)
			return;

		BigDecimal moistureValue = new BigDecimal(0);
		BigDecimal wmtValue = new BigDecimal(0);
		BigDecimal dmtValue = new BigDecimal(0);
		if (columnId.equals("value")) {
			if (moistureResourceComponent.getValue() != null) {
				moistureValue = moistureResourceComponent.getValue();
			}
			if (wmtResourceComponent.getValue() != null) {
				wmtValue = wmtResourceComponent.getValue();
			}
			dmtValue = new BigDecimal(100).subtract(moistureValue);
			dmtValue = wmtValue.multiply(dmtValue).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);

			dmtResourceComponent.setValue(dmtValue);
		} else if (columnId.equals("minValue")) {
			if (moistureResourceComponent.getMinValue() != null) {
				moistureValue = moistureResourceComponent.getMinValue();
			}
			if (wmtResourceComponent.getMinValue() != null) {
				wmtValue = wmtResourceComponent.getMinValue();
			}
			dmtValue = new BigDecimal(100).subtract(moistureValue);
			dmtValue = wmtValue.multiply(dmtValue).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);

			dmtResourceComponent.setMinValue(dmtValue);
		} else if (columnId.equals("maxValue")) {
			if (moistureResourceComponent.getMaxValue() != null) {
				moistureValue = moistureResourceComponent.getMaxValue();
			}
			if (wmtResourceComponent.getMaxValue() != null) {
				wmtValue = wmtResourceComponent.getMaxValue();
			}
			dmtValue = new BigDecimal(100).subtract(moistureValue);
			dmtValue = wmtValue.multiply(dmtValue).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);

			dmtResourceComponent.setMaxValue(dmtValue);
		}

		table.refreshRowCache();
	}

	public ResourceComponent getByPriceIndex(PriceIndex priceIndex) {
		return rangeMap.get(priceIndex);
	}
	
	public void addBLParameter(BLParameter bLParameter){
		bLParameters.add(bLParameter);
	}

}
