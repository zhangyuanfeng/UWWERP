package com.bpt.ui.view.physical.Contract.PriceCenter;

import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.PriceComponentDetail;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ItemService;
import com.bpt.service.PriceComponentDetailService;
import com.bpt.service.ResourcePriceQPService;
import com.constant.ItemConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.TextField;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class TempEditPriceComponentWindow extends Window {

	private ComboBox componentNameValue;
	private TextField componentDetailValue;
	private ComboBox uomTypeValue;
	private TextField precisionValue;
	private BeanItemContainer<PriceComponentDetail> componentNameValueContainer;
	private BeanItemContainer<Item> uomTypeValueContainer;
	private Table table;

	private BeanItemContainer<ResourcePriceQp> resourcePriceQpContainer;
	private ContractResourcePrice contractResourcePrice;
	@Autowired
	private PriceComponentDetailService priceComponentDetailService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private ResourcePriceQPService resourcePriceQPService;
	@Autowired
	private ContractresourcePriceService contractresourcePriceService;

	private Table priceTable;

	public TempEditPriceComponentWindow(Table priceTable) {
		this.priceTable = priceTable;
	}

	@PostConstruct
	private void init() {
		initUI();
	}

	public void initData(ContractResourcePrice contractResourcePrice) {
		this.contractResourcePrice = contractResourcePrice;
		// 初始化数据
		List<PriceComponentDetail> componentNames = priceComponentDetailService
				.findByComponentType(contractResourcePrice.getPriceType());
		componentNameValueContainer.addAll(componentNames);
		componentNameValue.setValue(priceComponentDetailService.findByComponentNameAndType(
				contractResourcePrice.getComponentName(), contractResourcePrice.getPriceType()));

		componentDetailValue.setValue(contractResourcePrice.getComponentDetail());

		ItemGroup uomTypeValueGroup = new ItemGroup();
		uomTypeValueGroup.setId(ItemConstants.GROUP_UOM_TYPE);
		List<Item> uomTypeValueList = itemService.findByItemGroup(uomTypeValueGroup);
		uomTypeValueContainer.addAll(uomTypeValueList);
		uomTypeValue.setValue(contractResourcePrice.getUomType());

		precisionValue.setValue(contractResourcePrice.getPrecision().toString());
		precisionValue.addValueChangeListener(e -> {
			contractResourcePrice.setPrecision(Integer.valueOf(precisionValue.getValue()));
		});

		refreshTable();
	}

	private void refreshTable() {
		// 初始化qp
		resourcePriceQpContainer.removeAllItems();
		resourcePriceQpContainer.addAll(contractResourcePrice.getResourcePriceQps());
		table.setPageLength(resourcePriceQpContainer.size());

	}

	private void initUI() {
		setCaption("Temp edit price compnent");
		setHeight("500px");
		center();
		setModal(true);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(true);
		mainLayout.setSpacing(true);
		setContent(mainLayout);

		GridLayout infoLayout = buildInfoLayout();
		mainLayout.addComponent(infoLayout);

		table = buildTable();
		mainLayout.addComponent(table);

		HorizontalLayout btnLayout = new HorizontalLayout();
		btnLayout.setSpacing(true);
		Button close = buildCloseBtn();
		btnLayout.addComponent(close);
		Button closeAndSave = buildCloseAndSaveBtn();
		btnLayout.addComponent(closeAndSave);
		mainLayout.addComponent(btnLayout);

	}

	private Table buildTable() {
		Table table = new Table();
		table.setCaption("QP Detail");
		table.setWidth("100%");
		table.addStyleName("erp-table erp-table-striped");
		table.addStyleName("components-inside");

		table.setColumnHeader("priceIndexName", "Index Name");
		table.setColumnHeader("precision", "Index Precision");
		table.setColumnHeader("periodType", "QP Type");
		table.setColumnHeader("referenceEvent", "QP Event");
		table.setColumnHeader("daysBefore", "Before Days");
		table.setColumnHeader("daysAfter", "After Days");
		table.setColumnHeader("dateStart", "Start Date");
		table.setColumnHeader("dateEnd", "End Date");

		table.addGeneratedColumn("priceIndexName", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ResourcePriceQp resourcePriceQp = (ResourcePriceQp) itemId;
				if (resourcePriceQp.getPriceIndexNameId() == null) {
					return null;
				}
				return new Label(resourcePriceQp.getPriceIndexNameId().getComponentCode());
			}
		});

		table.addGeneratedColumn("precision", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ResourcePriceQp resourcePriceQp = (ResourcePriceQp) itemId;
				TextField textField = new TextField();
				if (resourcePriceQp.getPrecisionValue() != null) {
					textField.setValue(resourcePriceQp.getPrecisionValue().toString());
				}
				textField.addValueChangeListener(e -> {
					resourcePriceQp.setPrecisionValue(Integer.parseInt(textField.getValue()));
				});
				return textField;
			}
		});

		ItemGroup periodTypeValueGroup = new ItemGroup();
		periodTypeValueGroup.setId(ItemConstants.GROUP_QUOTATION_PERIOD_TYPE);
		List<Item> periodTypeValueList = itemService.findByItemGroup(periodTypeValueGroup);
		table.addGeneratedColumn("periodType", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ResourcePriceQp resourcePriceQp = (ResourcePriceQp) itemId;
				BeanItemContainer<Item> periodTypeValueContainer = new BeanItemContainer<Item>(Item.class);
				periodTypeValueContainer.addAll(periodTypeValueList);

				ComboBox periodTypeValue = new ComboBox();
				periodTypeValue.setContainerDataSource(periodTypeValueContainer);
				periodTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
				periodTypeValue.setItemCaptionPropertyId("name");
				periodTypeValue.setValue(resourcePriceQp.getPeriodTypeId());
				if (resourcePriceQp.getContractResourcePrice().getPriceType().getId()
						.equals(ItemConstants.ITEM_PROVISIONAL_PRICE)) {
					periodTypeValue.setEnabled(true);
				} else {
					periodTypeValue.setEnabled(false);
				}

				periodTypeValue.addValueChangeListener(e -> {
					resourcePriceQp.setPeriodTypeId((Item) periodTypeValue.getValue());
					// resourcePriceQp.setDayAfter(null);
					// resourcePriceQp.setDayBefore(null);
					// resourcePriceQp.setEndDay(null);
					// resourcePriceQp.setStartDay(null);
					// 刷新表格，刷新时会根据类型控制组件的输入控制
					refreshTable();
				});
				return periodTypeValue;
			}
		});

		ItemGroup referenceEventValueGroup = new ItemGroup();
		referenceEventValueGroup.setId(ItemConstants.GROUP_QP_EVENT_TYPE);
		List<Item> referenceEventValueList = itemService.findByItemGroup(referenceEventValueGroup);
		table.addGeneratedColumn("referenceEvent", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ResourcePriceQp resourcePriceQp = (ResourcePriceQp) itemId;
				BeanItemContainer<Item> referenceEventValueContainer = new BeanItemContainer<Item>(Item.class);
				referenceEventValueContainer.addAll(referenceEventValueList);

				ComboBox referenceEventValue = new ComboBox();
				referenceEventValue.setContainerDataSource(referenceEventValueContainer);
				referenceEventValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
				referenceEventValue.setItemCaptionPropertyId("name");
				referenceEventValue.setValue(resourcePriceQp.getReferenceEventId());

				referenceEventValue.addValueChangeListener(e -> {
					resourcePriceQp.setReferenceEventId((Item) referenceEventValue.getValue());
				});
				if (resourcePriceQp.getContractResourcePrice().getPriceType().getId()
						.equals(ItemConstants.ITEM_PROVISIONAL_PRICE)) {
					int type = getEnableType(resourcePriceQp);
					if (type == 3) {
						referenceEventValue.setEnabled(false);
					} else {
						referenceEventValue.setEnabled(true);
					}
				} else {
					referenceEventValue.setEnabled(false);
				}
				return referenceEventValue;
			}
		});

		table.addGeneratedColumn("daysBefore", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ResourcePriceQp resourcePriceQp = (ResourcePriceQp) itemId;
				TextField textField = new TextField();

				if (resourcePriceQp.getDayBefore() != null) {
					textField.setValue(resourcePriceQp.getDayBefore().toString());
				}

				// 首款价可以修改，尾款价不可以
				if (resourcePriceQp.getContractResourcePrice().getPriceType().getId()
						.equals(ItemConstants.ITEM_PROVISIONAL_PRICE)) {
					int type = getEnableType(resourcePriceQp);
					if (type == 1) {
						textField.setEnabled(true);
					} else {
						textField.setEnabled(false);
					}
				} else {
					textField.setEnabled(false);
				}
				textField.addValueChangeListener(e -> {
					resourcePriceQp.setDayBefore(Integer.parseInt(textField.getValue()));
				});
				return textField;
			}
		});

		table.addGeneratedColumn("daysAfter", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ResourcePriceQp resourcePriceQp = (ResourcePriceQp) itemId;
				TextField textField = new TextField();
				if (resourcePriceQp.getDayAfter() != null) {
					textField.setValue(resourcePriceQp.getDayAfter().toString());
				}

				// 首款价可以修改，尾款价不可以
				if (resourcePriceQp.getContractResourcePrice().getPriceType().getId()
						.equals(ItemConstants.ITEM_PROVISIONAL_PRICE)) {
					int type = getEnableType(resourcePriceQp);
					if (type == 1) {
						textField.setEnabled(true);
					} else {
						textField.setEnabled(false);
					}
				} else {
					textField.setEnabled(false);
				}
				textField.addValueChangeListener(e -> {
					resourcePriceQp.setDayAfter(Integer.parseInt(textField.getValue()));
				});
				return textField;
			}
		});

		table.addGeneratedColumn("dateStart", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ResourcePriceQp resourcePriceQp = (ResourcePriceQp) itemId;
				DateField dateField = new DateField();
				dateField.setValue(resourcePriceQp.getStartDay());

				// 首款价可以修改，尾款价不可以
				if (resourcePriceQp.getContractResourcePrice().getPriceType().getId()
						.equals(ItemConstants.ITEM_PROVISIONAL_PRICE)) {
					int type = getEnableType(resourcePriceQp);
					if (type == 3) {
						dateField.setEnabled(true);
					} else {
						dateField.setEnabled(false);
					}
				} else {
					dateField.setEnabled(false);
				}
				dateField.addValueChangeListener(e -> {
					resourcePriceQp.setStartDay(dateField.getValue());
				});
				return dateField;
			}
		});

		table.addGeneratedColumn("dateEnd", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ResourcePriceQp resourcePriceQp = (ResourcePriceQp) itemId;
				DateField dateField = new DateField();
				dateField.setValue(resourcePriceQp.getEndDay());

				// 首款价可以修改，尾款价不可以
				if (resourcePriceQp.getContractResourcePrice().getPriceType().getId()
						.equals(ItemConstants.ITEM_PROVISIONAL_PRICE)) {
					int type = getEnableType(resourcePriceQp);
					if (type == 3) {
						dateField.setEnabled(true);
					} else {
						dateField.setEnabled(false);
					}
				} else {
					dateField.setEnabled(false);
				}
				dateField.addValueChangeListener(e -> {
					resourcePriceQp.setEndDay(dateField.getValue());
				});
				return dateField;
			}
		});

		resourcePriceQpContainer = new BeanItemContainer<>(ResourcePriceQp.class);
		table.setContainerDataSource(resourcePriceQpContainer);

		table.setVisibleColumns("priceIndexName", "precision", "periodType", "referenceEvent", "daysBefore",
				"daysAfter", "dateStart", "dateEnd");

		return table;
	}

	private int getEnableType(ResourcePriceQp resourcePriceQp) {
		Item item = resourcePriceQp.getPeriodTypeId();
		if (item.getId() == ItemConstants.ITEM_QP_Continue_Period
				|| item.getId() == ItemConstants.ITEM_QP_UnContinue_Period
				|| item.getId() == ItemConstants.ITEM_QP_Continue_Index
				|| item.getId() == ItemConstants.ITEM_QP_UnContinue_Index) {
			return 1;
		} else if (item.getId() == ItemConstants.ITEM_QP_Event_Month
				|| item.getId() == ItemConstants.ITEM_QP_Event_MonthPlus1
				|| item.getId() == ItemConstants.ITEM_QP_Event_MonthPlus2
				|| item.getId() == ItemConstants.ITEM_QP_Event_MonthPlus3
				|| item.getId() == ItemConstants.ITEM_QP_Event_MonthPlus4) {
			return 2;
		} else if (item.getId() == ItemConstants.ITEM_QP_Date_Range) {
			return 3;
		}
		return 0;
	}

	private GridLayout buildInfoLayout() {
		GridLayout gridLayout = new GridLayout(2, 4);
		gridLayout.setSpacing(true);

		// Component Name
		Label componentNameLabel = new Label("Component Name");
		gridLayout.addComponent(componentNameLabel, 0, 0);

		componentNameValueContainer = new BeanItemContainer<PriceComponentDetail>(PriceComponentDetail.class);
		componentNameValue = new ComboBox();
		componentNameValue.setEnabled(false);
		componentNameValue.setContainerDataSource(componentNameValueContainer);
		componentNameValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		componentNameValue.setItemCaptionPropertyId("componentName");
		componentNameValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(componentNameValue, 1, 0);

		// Component Detail
		Label componentDetailLabel = new Label("Component Detail");
		gridLayout.addComponent(componentDetailLabel, 0, 1);

		componentDetailValue = new TextField();
		componentDetailValue.setWidth("300px");
		componentDetailValue.setEnabled(false);
		gridLayout.addComponent(componentDetailValue, 1, 1);

		// UOM Type
		Label uomTypeLabel = new Label("UOM Type");
		gridLayout.addComponent(uomTypeLabel, 0, 2);
		uomTypeValue = new ComboBox();
		uomTypeValue.setEnabled(false);
		uomTypeValueContainer = new BeanItemContainer<Item>(Item.class);
		uomTypeValue.setContainerDataSource(uomTypeValueContainer);
		uomTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		uomTypeValue.setItemCaptionPropertyId("name");
		uomTypeValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(uomTypeValue, 1, 2);

		// Precision
		Label precisionLabel = new Label("Precision");
		gridLayout.addComponent(precisionLabel, 0, 3);
		precisionValue = new TextField();
		precisionValue.addValidator(new RegexpValidator("^\\d{1,10}$", "The Precision is a positive integer."));
		gridLayout.addComponent(precisionValue, 1, 3);

		return gridLayout;
	}

	private Button buildCloseBtn() {
		Button submit = new Button("Close");
		submit.addStyleName("erp-btn erp-dark");
		submit.addClickListener(e -> {
			priceTable.refreshRowCache();
			close();
		});
		return submit;
	}

	private Button buildCloseAndSaveBtn() {
		Button submit = new Button("CloseAndSave");
		submit.addStyleName("erp-btn erp-dark");
		submit.addClickListener(e -> {
			saveContractResourcePrice(this.contractResourcePrice);
			priceTable.refreshRowCache();
			close();
		});
		return submit;
	}

	private void saveContractResourcePrice(ContractResourcePrice contractResourcePrice) {
		contractresourcePriceService.save(contractResourcePrice);
		List<ResourcePriceQp> resourcePriceQps = contractResourcePrice.getResourcePriceQps();
		for (ResourcePriceQp resourcePriceQp : resourcePriceQps) {
			resourcePriceQPService.save(resourcePriceQp);
		}
	}
}
