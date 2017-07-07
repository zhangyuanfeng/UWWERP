package com.bpt.ui.view.physical.Contract.MainDetail;

import java.util.List;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.regex.Pattern;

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
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ItemService;
import com.bpt.service.PriceComponentDetailService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.ResourcePriceQPService;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class ViewPriceComponentWindow extends Window {
	public final static String ADD_TradePriceComponent_VIEW = "addTradePriceCompnent";

	private PriceComponentDetailService priceComponentDetailService;

	private PriceIndexService priceComponentService;

	private ContractresourcePriceService contractresourcePriceService;

	private ItemService itemService;

	private ComboBox ComponentNameValue;

	private TextField PriceFormulaValue;

	private TextField PrecisionValue;

	private CheckBox isFloorPriceValue;

	private ComboBox uomTypeValue;

	private Item PriceType;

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

	public ViewPriceComponentWindow(@Autowired ApplicationContext context) {
		super(); // Set window caption
		center();

		this.context = context;
		priceComponentDetailService = context.getBean(PriceComponentDetailService.class);
		priceComponentService = context.getBean(PriceIndexService.class);
		contractresourcePriceService = context.getBean(ContractresourcePriceService.class);
		resourcePriceQPService = context.getBean(ResourcePriceQPService.class);
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		itemService = context.getBean(ItemService.class);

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
		gridLayout.addComponent(ComponentNameValue, 1, 0);

		Label PriceFormula = new Label(StringConstants.COMPONENT_DETAIL);
		gridLayout.addComponent(PriceFormula, 0, 1);
		PriceFormulaValue = new TextField();
		PriceFormulaValue.addValidator(
				new StringLengthValidator("The Component Detail Form must be 0-255 characters.", 0, 255, true));
		PriceFormulaValue.setEnabled(false);
		PriceFormulaValue.setWidth("500");
		gridLayout.addComponent(PriceFormulaValue, 1, 1);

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
		uomTypeValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(uomTypeValue, 1, 2);

		Label precision = new Label(StringConstants.PRECISION);
		gridLayout.addComponent(precision, 0, 3);
		PrecisionValue = new TextField();
		PrecisionValue.addValidator(new RegexpValidator("^\\d{1,10}$", "The Precision is a positive integer."));
		PrecisionValue.setWidth("300");
		gridLayout.addComponent(PrecisionValue, 1, 3);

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

		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);
	}

	public void initValue(ContractResourcePrice contractResourcePrice) {
		this.contractResourcePrice = contractResourcePrice;
		this.contractResource = contractResourcePrice.getContractResource();
		List<PriceComponentDetail> ComponentNameList = priceComponentDetailService
				.findByComponentType(contractResourcePrice.getPriceType());
		BeanItemContainer<PriceComponentDetail> ComponentNameContainer = new BeanItemContainer<PriceComponentDetail>(
				PriceComponentDetail.class);
		ComponentNameContainer.addAll(ComponentNameList);
		ComponentNameValue.setContainerDataSource(ComponentNameContainer);
		ComponentNameValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		ComponentNameValue.setItemCaptionPropertyId("componentName");
		ComponentNameValue.setNullSelectionAllowed(false);
		ComponentNameValue.setEnabled(false);

		ComponentNameValue.addValueChangeListener(e -> {
			PriceComponentDetail priceComponentDetail = (PriceComponentDetail) ComponentNameValue.getValue();
			PriceFormulaValue.setValue(priceComponentDetail.getComponentDetail());
		});

		ComponentNameValue.setValue(priceComponentDetailService.findByComponentNameAndType(
				contractResourcePrice.getComponentName(), contractResourcePrice.getPriceType()));
		uomTypeValue.setValue(contractResourcePrice.getUomType());
		uomTypeValue.setEnabled(false);
		if (contractResourcePrice.getPrecision() != null)
			PrecisionValue.setValue(contractResourcePrice.getPrecision().toString());
		PriceFormulaValue.setValue(contractResourcePrice.getComponentDetail());

		PrecisionValue.setEnabled(false);
		PriceFormulaValue.setEnabled(false);

		isFloorPriceValue.setValue(contractResourcePrice.getIsFloorPrice());
		isFloorPriceValue.setEnabled(false);

		container = resourcePriceQPService.findByContractResourcePrice(contractResourcePrice);

		List<ResourcePriceQp> qps = contractResourcePrice.getResourcePriceQps();

		if (qps != null && !qps.isEmpty()) {
			container = contractResourcePrice.getResourcePriceQps();
		}

		refreshQPTable();
	}

	private void refreshQPTable() {
		table.removeAllItems();
		for (int i = 0; i < container.size(); i++) {
			ResourcePriceQp elementData = container.get(i);
			Label priceIndexName = new Label(elementData.getPriceIndexNameId().getComponentCode());
			TextField precision = new TextField();
			precision.addValidator(new RegexpValidator("^\\d{1,10}$", "The Precision is a positive integer."));
			precision.setEnabled(false);
			if (elementData.getPrecisionValue() != null)
				precision.setValue(elementData.getPrecisionValue().toString());

			ComboBox periodTypeValue = new ComboBox();
			periodTypeValue.setEnabled(false);
			ItemGroup periodTypeValueGroup = new ItemGroup();
			periodTypeValueGroup.setId(ItemConstants.GROUP_QUOTATION_PERIOD_TYPE);
			List<Item> periodTypeValueList = itemService.findByItemGroup(periodTypeValueGroup);
			BeanItemContainer<Item> periodTypeValueContainer = new BeanItemContainer<Item>(Item.class);
			periodTypeValueContainer.addAll(periodTypeValueList);
			periodTypeValue.setContainerDataSource(periodTypeValueContainer);
			periodTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
			periodTypeValue.setItemCaptionPropertyId("name");
			periodTypeValue.setValue(elementData.getPeriodTypeId());

			ComboBox referenceEventValue = new ComboBox();
			referenceEventValue.setEnabled(false);
			ItemGroup referenceEventValueGroup = new ItemGroup();
			referenceEventValueGroup.setId(ItemConstants.GROUP_QP_EVENT_TYPE);
			List<Item> referenceEventValueList = itemService.findByItemGroup(referenceEventValueGroup);
			BeanItemContainer<Item> referenceEventValueContainer = new BeanItemContainer<Item>(Item.class);
			referenceEventValueContainer.addAll(referenceEventValueList);
			referenceEventValue.setContainerDataSource(referenceEventValueContainer);
			referenceEventValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
			referenceEventValue.setItemCaptionPropertyId("name");
			referenceEventValue.setValue(elementData.getReferenceEventId());

			TextField daysBefore= new TextField();
			if (elementData.getDayBefore() != null)
				daysBefore.setValue(elementData.getDayBefore().toString());			
			daysBefore.setEnabled(false);

			TextField daysAfter= new TextField();
			if (elementData.getDayAfter() != null)
				daysAfter.setValue(elementData.getDayAfter().toString());
			daysAfter.setEnabled(false);

			DateField startDate = new DateField();
			if (elementData.getStartDay() != null)
				startDate.setValue(elementData.getStartDay());
			startDate.setEnabled(false);

			DateField EndDay = new DateField();
			EndDay.setEnabled(false);
			if(elementData.getEndDay()!=null)
				EndDay.setValue(elementData.getEndDay());
			/*if (elementData.getPeriodTypeId() != null) {
				if (elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Continue_Period
						|| elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_UnContinue_Period) {
					daysBefore.setEnabled(false);
					daysAfter.setEnabled(false);
					startDate.setEnabled(false);
					EndDay.setEnabled(false);
					startDate.setValue(null);
					EndDay.setValue(null);
					if (elementData.getDayAfter() != null)
						daysAfter.setValue(elementData.getDayAfter().toString());
					if (elementData.getDayBefore() != null)
						daysBefore.setValue(elementData.getDayBefore().toString());
					referenceEventValue.setEnabled(false);
				} else if (elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_Month
						|| elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Event_MonthPlus1) {
					daysBefore.setValue("");
					daysAfter.setValue("");
					daysBefore.setEnabled(false);
					daysAfter.setEnabled(false);
					startDate.setEnabled(false);
					EndDay.setEnabled(false);
					startDate.setValue(null);
					EndDay.setValue(null);
					referenceEventValue.setEnabled(false);
				} else if (elementData.getPeriodTypeId().getId() == ItemConstants.ITEM_QP_Date_Range) {
					startDate.setEnabled(false);
					EndDay.setEnabled(false);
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
*/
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
		for (ResourcePriceQp qp : container) {
			boolean has = false;
			for (PriceIndex component : PriceComponentList) {
				if (qp.getPriceIndexNameId().equals(component)) {
					has = true;
					break;
				}
			}
			if (!has) {
				container.remove(qp);
				tableupdate = true;
			}
		}

		for (PriceIndex component : PriceComponentList) {
			boolean has = false;
			for (ResourcePriceQp qp : container) {
				if (qp.getPriceIndexNameId().equals(component)) {
					has = true;
					break;
				}
			}

			if (!has) {
				ResourcePriceQp newQP = new ResourcePriceQp();
				newQP.setPriceIndexNameId(component);
				newQP.setContractResourcePrice(contractResourcePrice);
				container.add(newQP);
				tableupdate = true;
			}
		}

		if (tableupdate) {
			updatePriceQP = true;
			refreshQPTable();
		}

	}

	public void refreshPriceFormula(String formula) {
		PriceFormulaValue.setValue(formula);
		;
	}
}
