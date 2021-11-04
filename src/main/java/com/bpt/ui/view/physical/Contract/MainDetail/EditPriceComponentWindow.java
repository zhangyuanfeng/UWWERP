package com.bpt.ui.view.physical.Contract.MainDetail;

import java.util.Iterator;
import java.util.List;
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
import com.bpt.entity.PriceComponentIndex;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ItemService;
import com.bpt.service.PriceComponentDetailService;
import com.bpt.service.PriceComponentIndexService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.ResourcePriceQPService;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.data.validator.StringLengthValidator;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
public class EditPriceComponentWindow extends Window {
	public final static String ADD_TradePriceComponent_VIEW = "addTradePriceCompnent";

	private PriceComponentDetailService priceComponentDetailService;

	private PriceIndexService priceComponentService;

	private PriceComponentIndexService priceComponentIndexService;

	private boolean newItem;

	private ItemService itemService;

	private ComboBox ComponentNameValue;

	private TextField PriceFormulaValue;

	private TextField PrecisionValue;

	private CheckBox isFloorPriceValue;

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

	public EditPriceComponentWindow(@Autowired ApplicationContext context) {
		super(); // Set window caption
		center();

		this.context = context;
		priceComponentDetailService = context.getBean(PriceComponentDetailService.class);
		resourcePriceQPService = context.getBean(ResourcePriceQPService.class);
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		itemService = context.getBean(ItemService.class);
		priceComponentService = context.getBean(PriceIndexService.class);
		priceComponentIndexService = context.getBean(PriceComponentIndexService.class);

		Panel panel = new Panel();
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		GridLayout gridLayout = new GridLayout(3, 5);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");

		Label ComponentName = new Label(StringConstants.COMPONENT_NAME);
		gridLayout.addComponent(ComponentName, 0, 0);

		ComponentNameValue = new ComboBox();
		ComponentNameValue.setRequired(true);
		ComponentNameValue.setRequiredError("Component Name can not be null.");
		gridLayout.addComponent(ComponentNameValue, 1, 0);

		ComponentNameValue.addValueChangeListener(e -> {
			try {
				ComponentNameValue.validate();
				submitButton.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				ComponentNameValue.setValidationVisible(true);
				submitButton.setEnabled(false);
			}
		});

		Label PriceFormula = new Label(StringConstants.COMPONENT_DETAIL);
		gridLayout.addComponent(PriceFormula, 0, 1);
		PriceFormulaValue = new TextField();
		PriceFormulaValue.setRequired(true);
		PriceFormulaValue.setRequiredError("Component Detail can not be null.");
		PriceFormulaValue.addValidator(
				new StringLengthValidator("The Component Detail Form must be 0-255 characters.", 0, 255, true));
		PriceFormulaValue.setEnabled(false);
		PriceFormulaValue.setWidth("500");
		gridLayout.addComponent(PriceFormulaValue, 1, 1);
		// 价格公式的值改变事件
		PriceFormulaValue.addValueChangeListener(e -> {
			try {
				PriceFormulaValue.validate();
				submitButton.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				PriceFormulaValue.setValidationVisible(true);
				submitButton.setEnabled(false);
			}

			if(PriceFormulaValue.getValue().contains("%")) {
				NotificationUtil.show("Price Formula Cannot contain %!");
				submitButton.setEnabled(false);
			}
			
			if (PriceFormulaValue.getValue() != null) {
				// 1.解析价格公式。
				rebuildQPtable();

			}
		});

		Button EdidFormula = new Button(StringConstants.EDIT);
		EdidFormula.addStyleName("erp-btn erp-dark erp-mb-15");
		gridLayout.addComponent(EdidFormula, 2, 1);

		EdidFormula.addClickListener(e -> {
			EditPriceFormulaWindow addShipPartyWindow = new EditPriceFormulaWindow(context, PriceFormulaValue);
			addShipPartyWindow.initValue(PriceFormulaValue.getValue());
			addShipPartyWindow.setWidth("800");
			UI.getCurrent().addWindow(addShipPartyWindow);
		});

		Label uomType = new Label(StringConstants.UOM_TYPE);
		gridLayout.addComponent(uomType, 0, 2);

		uomTypeValue = new ComboBox();

		ItemGroup uomTypeValueGroup = new ItemGroup();
		uomTypeValueGroup.setId(ItemConstants.GROUP_UOM_TYPE);
		List<Item> uomTypeValueList = itemService.findByItemGroup(uomTypeValueGroup);
		BeanItemContainer<Item> uomTypeValueContainer = new BeanItemContainer<Item>(Item.class);
		uomTypeValueContainer.addAll(uomTypeValueList);
		uomTypeValue.setContainerDataSource(uomTypeValueContainer);
		uomTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		uomTypeValue.setItemCaptionPropertyId("name");
		uomTypeValue.setRequired(true);
		uomTypeValue.setRequiredError("UOM Type can not be null.");
		gridLayout.addComponent(uomTypeValue, 1, 2);

		Label precision = new Label(StringConstants.PRECISION);
		gridLayout.addComponent(precision, 0, 3);
		PrecisionValue = new TextField();

		PrecisionValue.setRequired(true);
		PrecisionValue.setRequiredError("Precision can not be null.");
		PrecisionValue.addValidator(new RegexpValidator("^\\d{1,10}$", "The Precision is a positive integer."));
		PrecisionValue.setWidth("300");
		gridLayout.addComponent(PrecisionValue, 1, 3);

		PrecisionValue.addValueChangeListener(e -> {
			PrecisionValue.setValue(PrecisionValue.getValue().trim());
			try {
				PrecisionValue.validate();
				submitButton.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				PrecisionValue.setValidationVisible(true);
				submitButton.setEnabled(false);
			}
		});

		Label isFloorPriceLabel = new Label(StringConstants.Floor_Price_Applicable);
		gridLayout.addComponent(isFloorPriceLabel, 0, 4);

		isFloorPriceValue = new CheckBox();
		gridLayout.addComponent(isFloorPriceValue, 1, 4);
		mainLayout.addComponent(gridLayout);

		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setCaption("QP Detail");

		table.setColumnHeader("priceIndexName", StringConstants.Index_Name);
		table.setColumnHeader("precision", StringConstants.Index_Precision);
		table.setColumnHeader("periodType", StringConstants.QP_Type);
		table.setColumnHeader("referenceEvent", StringConstants.QP_Event);
		table.setColumnHeader("daysBefore", StringConstants.Before_Days);
		table.setColumnHeader("daysAfter", StringConstants.After_Days);
		table.setColumnHeader("dateStart", StringConstants.Start_Date);
		table.setColumnHeader("dateEnd", StringConstants.End_Date);

		table.addStyleName("components-inside");

		table.addContainerProperty("priceIndexName", Label.class, null);
		table.addContainerProperty("precision", TextField.class, null);
		table.addContainerProperty("periodType", ComboBox.class, null);
		table.addContainerProperty("daysBefore", TextField.class, null);
		table.addContainerProperty("daysAfter", TextField.class, null);
		table.addContainerProperty("dateStart", DateField.class, null);
		table.addContainerProperty("dateEnd", DateField.class, null);
		table.addContainerProperty("referenceEvent", ComboBox.class, null);

		table.setVisibleColumns("priceIndexName", "precision", "periodType", "referenceEvent", "daysBefore",
				"daysAfter", "dateStart", "dateEnd");
		table.setPageLength(table.getItemIds().size());
		mainLayout.addComponent(table);
		// 提交
		submitButton = new Button(StringConstants.SUBMIT);
		submitButton.addStyleName("erp-btn erp-dark");

		mainLayout.addComponents(submitButton);
		mainLayout.setComponentAlignment(submitButton, Alignment.MIDDLE_CENTER);

		submitButton.addClickListener(e -> {

			submitButton.setEnabled(false);

			try {
				ComponentNameValue.validate();
				PriceFormulaValue.validate();
				uomTypeValue.validate();
				PrecisionValue.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				ComponentNameValue.setValidationVisible(true);
				PriceFormulaValue.setValidationVisible(true);
				uomTypeValue.setValidationVisible(true);
				PrecisionValue.setValidationVisible(true);

				submitButton.setEnabled(true);

				return;
			}

			PriceComponentDetail priceComponentDetail = (PriceComponentDetail) ComponentNameValue.getValue();
			if (priceComponentDetail != null)
				contractResourcePrice.setComponentName(priceComponentDetail.getComponentName());

			contractResourcePrice.setComponentDetail(PriceFormulaValue.getValue());

			if (uomTypeValue.getValue() != null)
				contractResourcePrice.setUomType((Item) uomTypeValue.getValue());

			contractResourcePrice.setPrecision(new Integer(PrecisionValue.getValue()));
			//
			contractResourcePrice.setIsFloorPrice(isFloorPriceValue.getValue());

			List<ResourcePriceQp> newQPList = new Vector();

			for (Iterator i = table.getItemIds().iterator(); i.hasNext();) {
				int iid = (Integer) i.next();

				com.vaadin.v7.data.Item item = table.getItem(iid);
				ComboBox periodTypeValue = (ComboBox) (item.getItemProperty("periodType").getValue());
				ComboBox referenceEventValue = (ComboBox) (item.getItemProperty("referenceEvent").getValue());
				TextField daysBefore = (TextField) (item.getItemProperty("daysBefore").getValue());
				TextField daysAfter = (TextField) (item.getItemProperty("daysAfter").getValue());
				Label indexName = (Label) (item.getItemProperty("priceIndexName").getValue());
				DateField startDate = (DateField) (item.getItemProperty("dateStart").getValue());
				DateField endDate = (DateField) (item.getItemProperty("dateEnd").getValue());
				TextField precisionValue = (TextField) (item.getItemProperty("precision").getValue());

				Item it = (Item) periodTypeValue.getValue();
				if (it != null) {
					if (!(it.getId() == ItemConstants.ITEM_QP_LAYCAN_BEFORE
							|| it.getId() == ItemConstants.ITEM_QP_Date_Range)
							&& referenceEventValue.getValue() == null) {
						NotificationUtil.error("QP Event can not be null.");
						submitButton.setEnabled(true);
						return;
					}
				}

				try {
					periodTypeValue.validate();
					precisionValue.validate();
					daysBefore.validate();
					daysAfter.validate();
				} catch (InvalidValueException invalidValueException) {
					NotificationUtil.show(invalidValueException.getMessage());
					periodTypeValue.setValidationVisible(true);
					precisionValue.setValidationVisible(true);
					submitButton.setEnabled(true);
					return;
				}

				PriceIndex priceIndex = priceComponentService.findByComponentCode(indexName.getValue());
				ResourcePriceQp resourcePriceQp = container.get(iid);
				if (periodTypeValue != null)
					resourcePriceQp.setPeriodTypeId((Item) periodTypeValue.getValue());
				if (referenceEventValue != null){
					resourcePriceQp.setReferenceEventId((Item) referenceEventValue.getValue());
				}else{
					resourcePriceQp.setReferenceEventId(null);
				}
				if (priceIndex != null)
					resourcePriceQp.setPriceIndexName(priceIndex.getComponentCode());
				resourcePriceQp.setPriceIndexNameId(priceIndex);
				if (precisionValue.getValue() != null) {
					resourcePriceQp.setPrecisionValue(NumberUtils.toInt(precisionValue.getValue()));
				}

				if (daysBefore.getValue() != null && !daysBefore.getValue().isEmpty()) {
					resourcePriceQp.setDayBefore(new Integer(daysBefore.getValue()));
				}else{
					resourcePriceQp.setDayBefore(null);
				}
				if (daysAfter.getValue() != null && !daysAfter.getValue().isEmpty()) {
					resourcePriceQp.setDayAfter(new Integer(daysAfter.getValue()));
				}else{
					resourcePriceQp.setDayAfter(null);
				}

				resourcePriceQp.setStartDay(startDate.getValue());
				resourcePriceQp.setEndDay(endDate.getValue());
				
				resourcePriceQp.setQpendDay(endDate.getValue());
				resourcePriceQp.setQpstartDay(startDate.getValue());
				
				// BE-252 数据不直接入库 存储在关联的price对象中
				newQPList.add(resourcePriceQp);
				// resourcePriceQPService.save(resourcePriceQp);
			}

			contractResourcePrice.setResourcePriceQps(newQPList);

			if (newItem)
				this.contractResource.addContractResourcePrice(contractResourcePrice);

			// 刷新父页面
			ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();

			if (contractResourcePrice.getPriceType().getName().equals("Provisional Price")) {
				view.getMainSheet().getAddShipPartyWindow()
						.refreshProvisionalPriceTable(contractResource.getContractResourcePrices());
			}
			//
			if (contractResourcePrice.getPriceType().getName().equals("Final Price")) {
				view.getMainSheet().getAddShipPartyWindow()
						.refreshFinalPriceTable(contractResource.getContractResourcePrices());
			}
			
			if (contractResourcePrice.getPriceType().getName().equals("Freight Price")) {
				view.getMainSheet().getAddShipPartyWindow()
						.refreshFreightPriceTable(contractResource.getContractResourcePrices());
			}

			if (contractResourcePrice.getPriceType().getName().equals("Commission Price")) {
				view.getMainSheet().getAddShipPartyWindow().refreshCommissionPriceTable(contractResource.getContractResourcePrices());
			}
			
			close();
		});

		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);
	}

	public void initValue(ContractResourcePrice contractResourcePrice, Contractresource resourceItem) {
		this.contractResourcePrice = contractResourcePrice;
		this.contractResource = resourceItem;// contractResourcePrice.getContractResource();
		newItem = false;
		List<PriceComponentDetail> ComponentNameList = priceComponentDetailService
				.findByComponentType(contractResourcePrice.getPriceType());
		BeanItemContainer<PriceComponentDetail> ComponentNameContainer = new BeanItemContainer<PriceComponentDetail>(
				PriceComponentDetail.class);
		ComponentNameContainer.addAll(ComponentNameList);
		ComponentNameValue.setContainerDataSource(ComponentNameContainer);
		ComponentNameValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		ComponentNameValue.setItemCaptionPropertyId("componentName");
		ComponentNameValue.setNullSelectionAllowed(false);
		ComponentNameValue.setEnabled(true);

		// 设置值与添加值改变事件的前后位置调整了一下
		ComponentNameValue.setValue(priceComponentDetailService.findByComponentNameAndType(
				contractResourcePrice.getComponentName(), contractResourcePrice.getPriceType()));

		ComponentNameValue.addValueChangeListener(e -> {
			PriceComponentDetail priceComponentDetail = (PriceComponentDetail) ComponentNameValue.getValue();
			PriceFormulaValue.setValue(priceComponentDetail.getComponentDetail());
		});

		uomTypeValue.setValue(contractResourcePrice.getUomType());
		if (contractResourcePrice.getPrecision() != null)
			PrecisionValue.setValue(contractResourcePrice.getPrecision().toString());
		PriceFormulaValue.setValue(contractResourcePrice.getComponentDetail());
		isFloorPriceValue.setValue(contractResourcePrice.getIsFloorPrice());
		// container =
		// resourcePriceQPService.findByContractResourcePrice(contractResourcePrice);
		// 改用从类里面取数据
		container = contractResourcePrice.getResourcePriceQps();
		if (container != null && container.size() > 0) {
			refreshQPTable();
		} else {
			rebuildQPtable();
		}
	}

	public void initNewValue(Item PriceType, Contractresource resourceItem) {
		this.contractResourcePrice = new ContractResourcePrice();
		contractResourcePrice.setPriceType(PriceType);
		this.contractResource = resourceItem;
		contractResourcePrice.setContractResource(resourceItem);
		this.PriceType = PriceType;
		newItem = true;
		List<PriceComponentDetail> ComponentNameList = priceComponentDetailService.findByComponentType(PriceType);
		BeanItemContainer<PriceComponentDetail> ComponentNameContainer = new BeanItemContainer<PriceComponentDetail>(
				PriceComponentDetail.class);
		for (ContractResourcePrice existPrice : resourceItem.getContractResourcePrices()) {
			ComponentNameList.remove(priceComponentDetailService
					.findByComponentNameAndType(existPrice.getComponentName(), existPrice.getPriceType()));
		}
		ComponentNameContainer.addAll(ComponentNameList);
		ComponentNameValue.setContainerDataSource(ComponentNameContainer);
		ComponentNameValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		ComponentNameValue.setItemCaptionPropertyId("componentName");
		ComponentNameValue.setNullSelectionAllowed(false);

		ComponentNameValue.addValueChangeListener(e -> {
			PriceComponentDetail priceComponentDetail = (PriceComponentDetail) ComponentNameValue.getValue();
			if (priceComponentDetail.getComponentDetail() != null) {
				PriceFormulaValue.setValue(priceComponentDetail.getComponentDetail());
			} else {
				PriceFormulaValue.setValue("");
			}
		});
	}

	private void refreshQPTable() {
		table.removeAllItems();
		for (int i = 0; i < container.size(); i++) {
			ResourcePriceQp elementData = container.get(i);
			Label priceIndexName = new Label(elementData.getPriceIndexNameId().getComponentCode());
			TextField precision = new TextField();
			precision.setRequired(true);
			precision.setRequiredError("The Precision can not be null.");
			precision.addValidator(new RegexpValidator("^\\d{1,10}$", "The Precision is a positive integer."));
			if (elementData.getPrecisionValue() != null)
				precision.setValue(elementData.getPrecisionValue().toString());
			precision.addValueChangeListener(e -> {
				try {
					String str = precision.getValue();
					String newStr = precision.getValue().trim().replaceAll(",", "");

					if (!str.equals(newStr)) {
						precision.setValue(newStr);
						return;
					}
					precision.validate();
					submitButton.setEnabled(true);
				} catch (InvalidValueException invalidValueException) {
					NotificationUtil.show(invalidValueException.getMessage());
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
					NotificationUtil.show(invalidValueException.getMessage());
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
			daysBefore.setRequiredError("The daysBefore can not be null.");
			daysBefore.addValidator(new RegexpValidator("^\\d{1,10}$", "The Before Days Value is a positive Integer"));
			daysBefore.addValueChangeListener(e -> {
				try {
					daysBefore.validate();
					submitButton.setEnabled(true);

				} catch (InvalidValueException e2) {
					NotificationUtil.show(e2.getMessage());
					daysBefore.setValidationVisible(true);
					submitButton.setEnabled(false);
				}
			});

			TextField daysAfter = new TextField();
			daysAfter.setRequiredError("The daysAfter can not be null.");
			daysAfter.addValidator(new RegexpValidator("^\\d{1,10}$", "The After Days Value is a positive Integer"));
			daysAfter.addValueChangeListener(e -> {
				try {
					daysAfter.validate();
					submitButton.setEnabled(true);
				} catch (InvalidValueException e2) {
					NotificationUtil.show(e2.getMessage());
					daysAfter.setValidationVisible(true);
					submitButton.setEnabled(false);
				}
			});

			DateField startDate = new DateField();

			DateField EndDay = new DateField();

			// 根据不同的QP Type设定可以录入的字段
			periodTypeValue.addValueChangeListener(e -> {
				daysBefore.setRequired(false);
				daysAfter.setRequired(false);
				
				Item item = (Item) periodTypeValue.getValue();
				if(item==null){
					daysBefore.setEnabled(false);
					daysAfter.setEnabled(false);
					startDate.setEnabled(false);
					EndDay.setEnabled(false);
					startDate.setValue(null);
					EndDay.setValue(null);
				}else if (item.getId() == ItemConstants.ITEM_QP_Continue_Period
						|| item.getId() == ItemConstants.ITEM_QP_UnContinue_Period
						|| item.getId() == ItemConstants.ITEM_QP_Continue_Index
						|| item.getId() == ItemConstants.ITEM_QP_UnContinue_Index) {
					daysBefore.setEnabled(true);
					daysAfter.setEnabled(true);
					startDate.setEnabled(false);
					EndDay.setEnabled(false);
					startDate.setValue(null);
					EndDay.setValue(null);
					if (elementData.getDayAfter() != null)
						daysAfter.setValue(elementData.getDayAfter().toString());
					if (elementData.getDayBefore() != null)
						daysBefore.setValue(elementData.getDayBefore().toString());
					referenceEventValue.setEnabled(true);
					//必填
					daysBefore.setRequired(true);
					daysAfter.setRequired(true);
				} else if (item.getId() == ItemConstants.ITEM_QP_Event_Month
						|| item.getId() == ItemConstants.ITEM_QP_Event_MonthPlus1
						|| item.getId() == ItemConstants.ITEM_QP_Event_MonthPlus2
						|| item.getId() == ItemConstants.ITEM_QP_Event_MonthPlus3
						|| item.getId() == ItemConstants.ITEM_QP_Event_MonthPlus4) {
					daysBefore.setValue("");
					daysAfter.setValue("");
					daysBefore.setEnabled(false);
					daysAfter.setEnabled(false);
					startDate.setEnabled(false);
					EndDay.setEnabled(false);
					startDate.setValue(null);
					EndDay.setValue(null);
					referenceEventValue.setEnabled(true);

				} else if (item.getId() == ItemConstants.ITEM_QP_Date_Range) {
					startDate.setEnabled(true);
					EndDay.setEnabled(true);
					startDate.setValue(elementData.getStartDay());
					EndDay.setValue(elementData.getEndDay());
					daysBefore.setEnabled(false);
					daysAfter.setEnabled(false);
					daysBefore.setValue("");
					daysAfter.setValue("");
					referenceEventValue.setValue(null);
					referenceEventValue.setEnabled(false);
				} else if (item.getId() == ItemConstants.ITEM_QP_LAYCAN_BEFORE) {
					startDate.setEnabled(false);
					EndDay.setEnabled(false);
					startDate.setValue(null);
					EndDay.setValue(null);
					daysBefore.setEnabled(true);
					daysAfter.setEnabled(false);
					daysAfter.setValue("");
					if (elementData.getDayBefore() != null)
						daysBefore.setValue(elementData.getDayBefore().toString());
					referenceEventValue.setValue(null);
					referenceEventValue.setEnabled(false);
				}
			});

			if (elementData.getPeriodTypeId() != null) {
				if (elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Continue_Period
						|| elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_UnContinue_Period
						|| elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Continue_Index
						|| elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_UnContinue_Index) {
					daysBefore.setEnabled(true);
					daysAfter.setEnabled(true);
					startDate.setEnabled(false);
					EndDay.setEnabled(false);
					startDate.setValue(null);
					EndDay.setValue(null);
					if (elementData.getDayAfter() != null)
						daysAfter.setValue(elementData.getDayAfter().toString());
					if (elementData.getDayBefore() != null)
						daysBefore.setValue(elementData.getDayBefore().toString());
					referenceEventValue.setEnabled(true);
					
					daysBefore.setRequired(true);
					daysAfter.setRequired(true);
				} else if (elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_Month
						|| elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus1
						|| elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus2
						|| elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus3
						|| elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus4) {
					daysBefore.setValue("");
					daysAfter.setValue("");
					daysBefore.setEnabled(false);
					daysAfter.setEnabled(false);
					startDate.setEnabled(false);
					EndDay.setEnabled(false);
					startDate.setValue(null);
					EndDay.setValue(null);
					referenceEventValue.setEnabled(true);
				} else if (elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Date_Range) {
					startDate.setEnabled(true);
					EndDay.setEnabled(true);
					startDate.setValue(elementData.getStartDay());
					EndDay.setValue(elementData.getEndDay());
					daysBefore.setEnabled(false);
					daysAfter.setEnabled(false);
					referenceEventValue.setValue(null);
					referenceEventValue.setEnabled(false);
				} else if (elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_LAYCAN_BEFORE) {
					startDate.setEnabled(false);
					EndDay.setEnabled(false);
					daysBefore.setEnabled(true);
					daysAfter.setEnabled(false);
					if (elementData.getDayBefore() != null)
						daysBefore.setValue(elementData.getDayBefore().toString());
					referenceEventValue.setValue(null);
					referenceEventValue.setEnabled(false);
				}
			}

			table.addItem(new Object[] { priceIndexName, precision, periodTypeValue, referenceEventValue, daysBefore,
					daysAfter, startDate, EndDay }, new Integer(i));

		}
		table.setPageLength(table.getItemIds().size());
	}

	private void rebuildQPtable() {
		// TODO Auto-generated method stub
		StringTokenizer st = new StringTokenizer(PriceFormulaValue.getValue(), "(,)+-*/");
		Vector elements = new Vector();
		List<PriceIndex> PriceComponentList = new Vector();
		while (st.hasMoreElements()) {
			String element = st.nextToken().trim();
			if (!element.equals("Round") && !element.equals("Max")) {
				Pattern pattern = Pattern.compile("^(-?\\d+)(\\.\\d+)?");
				if (!pattern.matcher(element).matches()) {
					PriceIndex component = priceComponentService.findByComponentCode(element);
					if (component != null) {
						if (component.getComponentType().getId() == 14) {
							if (!elements.contains(element)) {
								elements.addElement(element);
								PriceComponentList.add(component);
							}
						}
					}
				}
			}
		}

		boolean tableupdate = false;

		if (container == null) {
			container = new Vector();
		}

		List<ResourcePriceQp> newContainer = new Vector();
		
		for (PriceIndex component : PriceComponentList) {
			boolean has = false;
			for (ResourcePriceQp qp : container) {
				if (qp.getPriceIndexNameId().equals(component)) {
					has = true;
					newContainer.add(qp);
					break;
				}
			}

			if (!has) {
				ResourcePriceQp newQP = new ResourcePriceQp();
				newQP.setPriceIndexNameId(component);
				newQP.setContractResourcePrice(contractResourcePrice);
				newContainer.add(newQP);
				tableupdate = true;
			}
		}
		
		if(newContainer.size()!= container.size()){
			tableupdate = true;
		}


		container.clear();
		container.addAll(newContainer);

		/*
		 * BE-654 给 UOM 和 Precision 以及每一个Price Index的 Precision 赋默认值。
		 */
		List<PriceComponentDetail> list = priceComponentDetailService
				.findByComponentDetail(PriceFormulaValue.getValue());

		if (list.size() > 0) {
			PriceComponentDetail detail = list.get(0);
			// 给 UOM 和 Precision 赋默认值
			if (detail.getUom() != null) {
				uomTypeValue.setValue(detail.getUom());
			}
			if (detail.getPrecisionValue() != null) {
				PrecisionValue.setValue(detail.getPrecisionValue().toString());
			}
			// 给Price Index的 Precision 赋默认值
			for (ResourcePriceQp qp : container) {
				if (qp.getPrecisionValue() == null || qp.getPrecisionValue().equals("")) {
					List<PriceComponentIndex> Indexlist = priceComponentIndexService
							.findByPriceComponentAndPriceIndex(detail, qp.getPriceIndexNameId());
					if (Indexlist.size() > 0) {
						PriceComponentIndex index = Indexlist.get(0);
						qp.setPrecisionValue(index.getPrecisionValue());
					}

				}
			}
		}

		if (tableupdate) {
			updatePriceQP = true;
			refreshQPTable();
		}

	}

	public void refreshPriceFormula(String formula) {
		PriceFormulaValue.setValue(formula);
	}
}