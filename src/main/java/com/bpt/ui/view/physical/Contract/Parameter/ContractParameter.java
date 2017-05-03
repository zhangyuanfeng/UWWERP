package com.bpt.ui.view.physical.Contract.Parameter;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.PriceComponentService;
import com.bpt.service.ResourceComponentService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Table;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.TextField;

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
	private PriceComponentService priceIndexService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private ResourceComponentService resourceComponentService;

	private BeanItemContainer<ResourceComponent> container;
	// 资源组成
	private List<ResourceComponent> resourceComponents = new ArrayList<>();

	// 指标元素
	private List<PriceIndex> priceIndexList = new ArrayList<>();
	// 当前资源
	private Contractresource resource;
	// 合同事件
	private ContractShipmentEvent contractShipEvent;

	public ContractParameter(ResourceParameter resourceParameter) {
		this.resourceParameter = resourceParameter;
	}

	@PostConstruct
	private void init() {
		initData();
		initUI();
		initEvent();
	}

	private void initEvent() {
		// 保存
		save.addClickListener(e -> {
			for (ResourceComponent rresourceComponent : resourceComponents) {
				if (rresourceComponent.getValue() == null) {
					rresourceComponent.setValue(0D);
				}
				resourceComponentService.save(rresourceComponent);
			}
			NotificationUtil.success("Contract Parameter has saved!");
			resourceParameter.initData(resource);
		});
		// 新增
		addOneRow.addClickListener(e -> {
			ResourceComponent resourceComponent = new ResourceComponent();
			resourceComponent.setComponentName(StringConstants.Contract_Value);
			resourceComponent.setEvent(contractShipEvent);
			resourceComponent.setContractresource(resource);
			resourceComponent.setValue(0D);
			resourceComponents.add(resourceComponent);
			container.removeAllItems();
			container.addAll(resourceComponents);
			table.setPageLength(container.size());
		});
	}

	private void initData() {
		Item componentGroup = new Item();
		componentGroup.setId(ItemConstants.ITEM_QUANTITY_COMPONENT);
		priceIndexList.addAll(priceIndexService.findByComponentType(componentGroup));
		componentGroup.setId(ItemConstants.ITEM_COMMODITY_COMPONENT);
		priceIndexList.addAll(priceIndexService.findByComponentType(componentGroup));
		componentGroup.setId(ItemConstants.ITEM_PHYSICAL_COMPONENT);
		priceIndexList.addAll(priceIndexService.findByComponentType(componentGroup));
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
		addOneRow = new Button(StringConstants.ADD_COMPANY);
		addOneRow.addStyleName("erp-btn erp-primary");
		panel.addBottomComponents(addOneRow, null);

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

		table.addGeneratedColumn("priceIndex", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ResourceComponent resourceComponent = (ResourceComponent) itemId;
				BeanItemContainer<PriceIndex> priceIndexContainer = new BeanItemContainer<PriceIndex>(PriceIndex.class);
				priceIndexContainer.addAll(priceIndexList);
				ComboBox priceIndexComboBox = new ComboBox();
				priceIndexComboBox.setContainerDataSource(priceIndexContainer);
				priceIndexComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
				priceIndexComboBox.setItemCaptionPropertyId("componentCode");

				priceIndexComboBox.setValue(resourceComponent.getPriceComponent());

				// 如果新增，则id为空，因为未持久化
				if (resourceComponent.getId() == null) {
					priceIndexComboBox.addValueChangeListener(e -> {
						if ((PriceIndex) priceIndexComboBox.getValue() != null) {
							resourceComponent.setPriceComponent((PriceIndex) priceIndexComboBox.getValue());
						}
					});
				} else {
					// 已经持久化的不可以修改
					priceIndexComboBox.setEnabled(false);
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
					valueTextField.setValue(resourceComponent.getValue().toString());
				}
				valueTextField.addValueChangeListener(e -> {
					String text = valueTextField.getValue().trim();
					if (text.isEmpty()) {
						resourceComponent.setValue(0D);
					} else {
						resourceComponent.setValue(Double.parseDouble(text));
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
					minValueTextField.setValue(resourceComponent.getMinValue().toString());
				}
				minValueTextField.addValueChangeListener(e -> {
					String text = minValueTextField.getValue().trim();
					if (text.isEmpty()) {
						resourceComponent.setMinValue(null);
					} else {
						resourceComponent.setMinValue(Double.parseDouble(text));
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
					maxValueTextField.setValue(resourceComponent.getMaxValue().toString());
				}
				maxValueTextField.addValueChangeListener(e -> {
					String text = maxValueTextField.getValue().trim();
					if (text.isEmpty()) {
						resourceComponent.setMaxValue(null);
					} else {
						resourceComponent.setMaxValue(Double.parseDouble(text));
					}
				});
				return maxValueTextField;
			}
		});

		table.setVisibleColumns("priceIndex", "value", "minValue", "maxValue");

		return table;
	}

	public void initData(Contractresource resource) {
		this.resource = resource;
		setPanelCaption(resource);
		controlBtn(resource);
		initTableData(resource);
	}

	// 初始化数据
	private void initTableData(Contractresource resource) {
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
			if (resourceComponent.getPriceComponent().getId().equals(ItemConstants.PRICE_COMPONENT_BL)) {
				continue;
			}
			this.resourceComponents.add(resourceComponent);
		}
		container.addAll(this.resourceComponents);
		table.setPageLength(container.size());
	}

	// 根据合同状态控制按钮操作
	private void controlBtn(Contractresource resource) {
		Contract contract = resource.getContract();
		if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractPosted) {
			save.setVisible(false);
			addOneRow.setVisible(false);
		}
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

}
