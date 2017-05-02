package com.bpt.ui.view.physical.Contract.Parameter;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.BLDDMapping;
import com.bpt.entity.BLResourceMapping;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.service.BLDDMappingService;
import com.bpt.service.BLMappingService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ItemService;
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
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.TextField;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class BLParameter extends CustomComponent {

	private ERPPanel panel;
	private Button save;
	private Table table;

	@Autowired
	private PriceComponentService priceIndexService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private ResourceComponentService resourceComponentService;
	@Autowired
	private BLMappingService blMappingService;
	@Autowired
	private BLDDMappingService blDDMappingService;
	@Autowired
	private ItemService itemService;

	private BeanItemContainer<PriceIndex> container;
	// 价格指标组成
	private List<PriceIndex> priceIndexs = new ArrayList<>();
	// 资源组成
	private List<ResourceComponent> resourceComponents = new ArrayList<>();
	// 指标元素
	List<PriceIndex> priceIndexList = new ArrayList<>();
	List<ContractShipmentEvent> actualEvents = new ArrayList<>();
	List<String> columnNames = new ArrayList<>();
	private boolean isSell;

	@PostConstruct
	private void init() {
		initData();
		initUI();
		initEvent();
	}

	private void initEvent() {
		// 保存
		save.addClickListener(e -> {
			for (ResourceComponent resourceComponent : resourceComponents) {
				resourceComponentService.save(resourceComponent);
			}
			NotificationUtil.success("BL Parameter has saved!");
		});
	}

	private void initUI() {
		// 自定义容器
		panel = new ERPPanel();
		// panel.setWidth("100%");
		setCompositionRoot(panel);

		// 表格
		table = buildTable();
		panel.addBodyContent(table);

		// save按钮
		save = new Button(StringConstants.SAVE);
		save.addStyleName("erp-btn erp-dark erp-mr-5");
		panel.addHeaderComponents(save);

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

	private Table buildTable() {
		// 表格
		Table table = new Table();
		table.setWidth("100%");
		table.addStyleName("erp-table erp-table-striped");
		table.addStyleName("components-inside");

		container = new BeanItemContainer<PriceIndex>(PriceIndex.class);
		table.setContainerDataSource(container);

		return table;

	}

	private void initData(Contractresource resource) {
		actualEvents.clear();
		Item actualItem = itemService.findById(ItemConstants.ITEM_ACTUAL_RESULTS);
		actualEvents.addAll(contractShipmentEventService.findByContractresourceAndEventId(resource, actualItem));
	}

	public void initData(BLResourceMapping mapping) {
		// 获取资源与提单
		Contractresource resource = mapping.getContractResource();
		Ladingbill ladingbill = mapping.getBl();

		setPanelCaption(ladingbill);
		controlBtn(resource);
		initData(resource);
		initTable(resource, ladingbill);
		initTableData(resource, ladingbill);
	}

	// 创建输入框
	private TextField buildTextField(ResourceComponent resourceComponent) {
		resourceComponents.add(resourceComponent);
		TextField textField = new TextField();
		if (resourceComponent.getValue() != null) {
			textField.setValue(resourceComponent.getValue().toString());
		}
		ResourceComponent component = resourceComponents.get(resourceComponents.size() - 1);
		textField.addValueChangeListener(e -> {

			String text = textField.getValue().trim();
			if (text.isEmpty()) {
				component.setValue(null);
			} else {
				component.setValue(Double.parseDouble(text));
			}
		});
		return textField;
	}

	private TextField buildTextField(Double value) {
		TextField textField = new TextField();
		textField.setEnabled(false);
		if (value != null) {
			textField.setValue(value.toString());
		}
		return textField;
	}

	// 创建装港列
	private void createLoadColumn(Contractresource resource, Ladingbill ladingbill) {
		String propertyName = ladingbill.getBlRef() + "|Load|" + ladingbill.getLoadingPort().getName();
		columnNames.add(propertyName);
		table.addGeneratedColumn(propertyName, new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				PriceIndex priceIndex = (PriceIndex) itemId;

				ResourceComponent resourceComponent = resourceComponentService
						.findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(resource, ladingbill, null,
								priceIndex);

				if (resourceComponent == null) {
					resourceComponent = new ResourceComponent();
					resourceComponent.setContractresource(resource);
					resourceComponent.setBl(ladingbill);
					resourceComponent.setDisportDeclaration(null);
					resourceComponent.setPriceComponent(priceIndex);
					resourceComponent.setComponentName(propertyName);
				}

				// 根据PriceIndex是否是第一种做特殊处理
				if (priceIndex.getId().equals(ItemConstants.PRICE_COMPONENT_BL)) {
					if (resourceComponent.getId() == null || resourceComponent.getValue() == null) {
						// 取提单值
						resourceComponent.setValue(ladingbill.getWeight());
					}
				} else {
					if (resourceComponent.getId() == null || resourceComponent.getValue() == null) {
						if (priceIndex.getId().equals(ItemConstants.PRICE_INDEX_WMT)) {
							resourceComponent.setValue(ladingbill.getWeight());
						} else if (isSell) {
							ResourceComponent component = resourceComponentService
									.findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(
											resource.getCounterpartyResource(), ladingbill, null, priceIndex);
							if (component != null && component.getValue() != null) {
								resourceComponent.setValue(component.getValue());
							} else {
								Ladingbill pBLlist = blMappingService.findParentByChildBL(ladingbill);
								if (pBLlist != null) {
									ResourceComponent resourcecomponentPBuyEvent = resourceComponentService
											.findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(
													resource.getCounterpartyResource(), pBLlist, null, priceIndex);
									if (resourcecomponentPBuyEvent != null
											&& resourcecomponentPBuyEvent.getValue() != null)
										resourceComponent.setValue(resourcecomponentPBuyEvent.getValue());
								}
							}
						}

					}
				}

				return buildTextField(resourceComponent);
			}
		});
	}

	// 创建宣港列、结算列
	private void createDisportColumn(Contractresource resource, Ladingbill ladingbill) {
		// 这里使用提单中的资源
		// Contractresource contractResource =
		// blResourceMappingService.findByLadingbill(ladingbill).getContractResource();
		// 根据出口提单获取相应的宣港
		List<BLDDMapping> bLDDMappings = blDDMappingService.findByBl(ladingbill);
		String propertyName = "";
		for (BLDDMapping bLDDMapping : bLDDMappings) {
			propertyName = ladingbill.getBlRef() + "|Disport|"
					+ bLDDMapping.getDisportDeclaration().getPort().getName();
			columnNames.add(propertyName);
			String pName = columnNames.get(columnNames.size() - 1);
			table.addGeneratedColumn(propertyName, new ColumnGenerator() {

				@Override
				public Object generateCell(Table source, Object itemId, Object columnId) {
					PriceIndex priceIndex = (PriceIndex) itemId;
					if (priceIndex.getId().equals(ItemConstants.PRICE_COMPONENT_BL)) {
						return buildTextField(bLDDMapping.getAmount());
					}
					ResourceComponent resourceComponent = resourceComponentService
							.findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(resource, ladingbill,
									bLDDMapping.getDisportDeclaration(), priceIndex);

					if (resourceComponent == null) {
						resourceComponent = new ResourceComponent();
						resourceComponent.setContractresource(resource);
						resourceComponent.setBl(ladingbill);
						resourceComponent.setDisportDeclaration(bLDDMapping.getDisportDeclaration());
						resourceComponent.setPriceComponent(priceIndex);
						resourceComponent.setComponentName(pName);

					}

					return buildTextField(resourceComponent);
				}
			});

			for (ContractShipmentEvent actualEvent : actualEvents) {
				propertyName = ladingbill.getBlRef() + "|" + actualEvent.getEventName() + "|"
						+ bLDDMapping.getDisportDeclaration().getPort().getName();
				columnNames.add(propertyName);
				String ppName = columnNames.get(columnNames.size() - 1);
				table.addGeneratedColumn(propertyName, new ColumnGenerator() {
					@Override
					public Object generateCell(Table source, Object itemId, Object columnId) {
						PriceIndex priceIndex = (PriceIndex) itemId;

						if (priceIndex.getId().equals(ItemConstants.PRICE_COMPONENT_BL)) {
							buildTextField(bLDDMapping.getAmount());
						}
						ResourceComponent resourceComponent = resourceComponentService
								.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(resource,
										ladingbill, bLDDMapping.getDisportDeclaration(), priceIndex, actualEvent);
						if (resourceComponent == null) {
							resourceComponent = new ResourceComponent();
							resourceComponent.setContractresource(resource);
							resourceComponent.setBl(ladingbill);
							resourceComponent.setDisportDeclaration(bLDDMapping.getDisportDeclaration());
							resourceComponent.setPriceComponent(priceIndex);
							resourceComponent.setComponentName(ppName);
							resourceComponent.setEvent(actualEvent);
						}

						if (resourceComponent.getId() == null || resourceComponent.getValue() == null) {
							ResourceComponent resourcecomponentEventCIQ = resourceComponentService
									.findByContractresourceAndBlAndDisportDeclarationAndPriceComponent(resource,
											ladingbill, bLDDMapping.getDisportDeclaration(), priceIndex);
							if (resourcecomponentEventCIQ != null && resourcecomponentEventCIQ.getValue() != null) {
								resourceComponent.setValue(resourcecomponentEventCIQ.getValue());
							}
						}

						return buildTextField(resourceComponent);
					}
				});
			}
		}
	}

	private void createPriceIndex() {
		String propertyName = "priceIndex";
		columnNames.add(propertyName);
		table.setColumnHeader(propertyName, "Parameter Name");
		table.addGeneratedColumn(propertyName, new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				PriceIndex priceIndex = (PriceIndex) itemId;
				BeanItemContainer<PriceIndex> priceIndexContainer = new BeanItemContainer<PriceIndex>(PriceIndex.class);
				priceIndexContainer.addAll(priceIndexList);
				ComboBox priceIndexComboBox = new ComboBox();
				priceIndexComboBox.setEnabled(false);
				priceIndexComboBox.setContainerDataSource(priceIndexContainer);
				priceIndexComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
				priceIndexComboBox.setItemCaptionPropertyId("componentCode");
				priceIndexComboBox.setValue(priceIndex);
				return priceIndexComboBox;
			}
		});
	}

	// 动态生成表格的列
	private void initTable(Contractresource resource, Ladingbill ladingbill) {
		createPriceIndex();

		// 生成装港列
		createLoadColumn(resource, ladingbill);

		// 合同类型：买盘、卖盘
		isSell = resource.getContract().getRoleId().getId().equals(ItemConstants.ITEM_ROLE_SELLER);
		if (isSell) {// 卖盘
			createDisportColumn(resource, ladingbill);
		} else {// 买盘
			// 获取买盘提单对应的出口提单
			List<Ladingbill> ladingbills = blMappingService.findByParentBL(ladingbill);
			for (Ladingbill templadingbill : ladingbills) {

				createDisportColumn(resource, templadingbill);
			}
		}
		table.setVisibleColumns(columnNames.toArray());
	}

	// 初始化数据
	private void initTableData(Contractresource resource, Ladingbill ladingbill) {
		columnNames.clear();
		priceIndexs.clear();
		container.removeAllItems();

		// 获取合同事件
		Item contractEvent = new Item();
		contractEvent.setId(ItemConstants.ITEM_CONTRACT);
		ContractShipmentEvent contractShipEvent = contractShipmentEventService
				.findByContractAndEventId(resource.getContract(), contractEvent);
		List<ResourceComponent> resourceComponents = resourceComponentService.findByContractresourceAndEvent(resource,
				contractShipEvent);

		// 将提单类型的去掉
		for (ResourceComponent resourceComponent : resourceComponents) {
			if (resourceComponent.getPriceComponent().getId().equals(ItemConstants.PRICE_COMPONENT_BL)) {
				continue;
			}
			priceIndexs.add(resourceComponent.getPriceComponent());
		}
		// 找到提单的资源组成
		PriceIndex blPriceIndex = priceIndexService.findById(ItemConstants.PRICE_COMPONENT_BL);
		priceIndexs.add(0, blPriceIndex);
		container.addAll(this.priceIndexs);
		table.setPageLength(container.size());
	}

	// 根据合同状态控制按钮操作
	private void controlBtn(Contractresource resource) {
		Contract contract = resource.getContract();
		if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractPosted) {
			save.setVisible(false);
		}
	}

	// 根据合同类型显示标题
	private void setPanelCaption(Ladingbill ladingbill) {
		panel.setHeader("LadingBill:" + ladingbill.getBlRef());
	}
}
