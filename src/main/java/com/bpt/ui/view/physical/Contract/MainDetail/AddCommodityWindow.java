package com.bpt.ui.view.physical.Contract.MainDetail;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.service.CommodityService;
import com.bpt.service.CommodityTypicalValueService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.PriceComponentService;
import com.bpt.service.ResourceComponentService;
import com.bpt.service.ResourcePriceQPService;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.constant.ItemConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.TextArea;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class AddCommodityWindow extends Window {

	private ComboBox CommodityValue;
	private ComboBox BrandValue;
	private ComboBox unitValue;
	private TextField QuantityValue;
	private TextField TolerPlusValue;
	private TextField TolerMinusValue;
	private TextField PriceShortFormValue;
	private TextArea PriceFormulaValue;
	private TextField CounterpartyResourceValue;
	private TextField ProvisionalQPRemarksValue;
	private TextField FinalQPRemarksValue;
	private ComboBox currencyValue;
	private Label CounterpartyBal;
	private Button EdidCounterparty;
	private Button submit;

	private ItemService itemService;

	private CommodityService commodityService;

	private ContractresourceService contractresourceService;

	private PriceComponentService priceComponentService;

	private ContractresourcePriceService contractresourcePriceService;

	private Contractresource resourceItem;

	private Table provisionalPriceTable;

	private Table finalPriceTable;

	private BeanItemContainer<ContractResourcePrice> provisionalPriceContainer;

	private BeanItemContainer<ContractResourcePrice> finalPriceContainer;

	private Contractresource counterpartyResource;

	private ResourcePriceQPService resourcePriceQPService;
	
	private CommodityTypicalValueService commodityTypicalValueService;
	
	private ContractShipmentEventService contractShipmentEventService;
	
	private ResourceComponentService resourceComponentService;

	private Label ResourceRef;

	private Label AllcateAmount;

	private TextField AllcateAmountValue;

	private String ResourceOrBatch;

	private Label CounterParty;
	private EditPriceComponentWindow editPriceComponentWindow;

	public AddCommodityWindow(@Autowired ApplicationContext context) {
		super(); // Set window caption
		center();

		itemService = context.getBean(ItemService.class);

		commodityService = context.getBean(CommodityService.class);

		contractresourceService = context.getBean(ContractresourceService.class);

		priceComponentService = context.getBean(PriceComponentService.class);

		contractresourcePriceService = context.getBean(ContractresourcePriceService.class);

		resourcePriceQPService = context.getBean(ResourcePriceQPService.class);
		
		commodityTypicalValueService = context.getBean(CommodityTypicalValueService.class);
		
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		
		resourceComponentService = context.getBean(ResourceComponentService.class);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		ResourceRef = new Label();
		mainLayout.addComponent(ResourceRef);
		ResourceOrBatch = "Resource Ref.:";
		ResourceRef.setValue(ResourceOrBatch);
		// 表单布局
		GridLayout gridLayout = new GridLayout(4, 7);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");

		Label Commodity = new Label("Commodity");
		gridLayout.addComponent(Commodity, 0, 0);
		gridLayout.setComponentAlignment(Commodity, Alignment.MIDDLE_CENTER);
		CommodityValue = new ComboBox();
		ItemGroup CommodityValueGroup = new ItemGroup();
		CommodityValueGroup.setId(ItemConstants.GROUP_COMMODITY_TYPE);
		List<Item> CommodityValueList = itemService.findByItemGroup(CommodityValueGroup);
		BeanItemContainer<Item> CommodityValueContainer = new BeanItemContainer<Item>(Item.class);
		CommodityValueContainer.addAll(CommodityValueList);
		CommodityValue.setContainerDataSource(CommodityValueContainer);
		CommodityValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		CommodityValue.setItemCaptionPropertyId("name");
		CommodityValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(CommodityValue, 1, 0);

		Label Brand = new Label("Brand");
		gridLayout.addComponent(Brand, 2, 0);
		gridLayout.setComponentAlignment(Brand, Alignment.MIDDLE_CENTER);
		BrandValue = new ComboBox();
		BrandValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(BrandValue, 3, 0);

		CounterParty = new Label("Resource:");
		gridLayout.addComponent(CounterParty, 0, 1);
		gridLayout.setComponentAlignment(Commodity, Alignment.MIDDLE_CENTER);
		CounterpartyResourceValue = new TextField();
		CounterpartyResourceValue.setEnabled(false);

		EdidCounterparty = new Button("Allocate");

		HorizontalLayout resouceLayout = new HorizontalLayout();
		resouceLayout.addComponent(CounterpartyResourceValue);
		resouceLayout.addComponent(EdidCounterparty);

		gridLayout.addComponent(resouceLayout, 1, 1);

		EdidCounterparty.addClickListener(e -> {
			EditCounterpartyResourceWindow editCounterpartyResourceWindow = new EditCounterpartyResourceWindow(context);
			editCounterpartyResourceWindow.setWidth("1000");
			UI.getCurrent().addWindow(editCounterpartyResourceWindow);
			editCounterpartyResourceWindow.inint((com.bpt.entity.Commodity) BrandValue.getValue());
		});

		AllcateAmount = new Label("Allocate Amount");
		gridLayout.addComponent(AllcateAmount, 2, 1);

		AllcateAmountValue = new TextField();

		AllcateAmountValue.addValidator(
				new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$", "The Quantity is a Double and has 1-3 decimal places."));
		gridLayout.addComponent(AllcateAmountValue, 3, 1);

		AllcateAmountValue.addValueChangeListener(e -> {
			try {
				AllcateAmountValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				AllcateAmountValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		Label Quantity = new Label("Quantity");
		gridLayout.addComponent(Quantity, 0, 2);
		gridLayout.setComponentAlignment(Quantity, Alignment.MIDDLE_CENTER);
		QuantityValue = new TextField();
		QuantityValue.addValidator(
				new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$", "The Quantity is a Double and has 1-3 decimal places."));
		gridLayout.addComponent(QuantityValue, 1, 2);
		

		QuantityValue.addValueChangeListener(e -> {
			try {
				QuantityValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				QuantityValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		HorizontalLayout ToleranceLayout = new HorizontalLayout();

		Label Tolerplus = new Label("+");
		TolerPlusValue = new TextField();
		TolerPlusValue.addValidator(
				new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$", "The Plus is a Double and has 1-3 decimal places."));
		TolerPlusValue.setWidth("100");

		TolerPlusValue.addValueChangeListener(e -> {
			try {
				TolerPlusValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				TolerPlusValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		Label TolerMinus = new Label("%/-");
		TolerMinusValue = new TextField();
		TolerMinusValue.addValidator(
				new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$", "The Minus is a Double and has 1-3 decimal places."));
		TolerMinusValue.setWidth("100");

		TolerMinusValue.addValueChangeListener(e -> {
			try {
				TolerMinusValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				TolerMinusValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		Label TolerEnd = new Label("%");

		ToleranceLayout.addComponent(Tolerplus);
		ToleranceLayout.addComponent(TolerPlusValue);
		ToleranceLayout.addComponent(TolerMinus);
		ToleranceLayout.addComponent(TolerMinusValue);
		ToleranceLayout.addComponent(TolerEnd);

		gridLayout.addComponent(ToleranceLayout, 2, 2);
		
		unitValue = new ComboBox();
		ItemGroup unitValueGroup = new ItemGroup();
		unitValueGroup.setId(ItemConstants.GROUP_QUANTITY_TYPE);
		List<Item> unitValueList = itemService.findByItemGroup(unitValueGroup);
		BeanItemContainer<Item> unitValueContainer = new BeanItemContainer<Item>(Item.class);
		unitValueContainer.addAll(unitValueList);
		unitValue.setContainerDataSource(unitValueContainer);
		unitValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		unitValue.setItemCaptionPropertyId("name");
		unitValue.setNullSelectionAllowed(false);
		Item WMTItem = new Item();
		WMTItem.setId(ItemConstants.ITEM_WMT);
		unitValue.setValue(WMTItem);
		gridLayout.addComponent(unitValue, 3, 2);

		Label PriceShortForm = new Label("Price Short Form:");
		gridLayout.addComponent(PriceShortForm, 0, 3);
		gridLayout.setComponentAlignment(Commodity, Alignment.MIDDLE_CENTER);
		PriceShortFormValue = new TextField();
		PriceShortFormValue.addValidator(
				new StringLengthValidator("The Price Short Form must be 0-250 characters.", 0, 250, true));
		PriceShortFormValue.setWidth("300");
		gridLayout.addComponent(PriceShortFormValue, 1, 3, 2, 3);

		PriceShortFormValue.addValueChangeListener(e -> {
			try {
				PriceShortFormValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				PriceShortFormValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		Label Currency = new Label("Currency");
		gridLayout.addComponent(Currency, 0, 4);
		gridLayout.setComponentAlignment(Currency, Alignment.MIDDLE_CENTER);
		currencyValue = new ComboBox();
		ItemGroup currencyValueGroup = new ItemGroup();
		currencyValueGroup.setId(ItemConstants.GROUP_CURRENCY_TYPE);
		List<Item> currencyValueList = itemService.findByItemGroup(currencyValueGroup);
		BeanItemContainer<Item> currencyValueContainer = new BeanItemContainer<Item>(Item.class);
		currencyValueContainer.addAll(currencyValueList);
		currencyValue.setContainerDataSource(currencyValueContainer);
		currencyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		currencyValue.setItemCaptionPropertyId("name");
		currencyValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(currencyValue, 1, 4);
		
		// 2017-02-12 BE-63
		Label ProvisionalQPRemarks = new Label("Provisional QP Remarks:");
		gridLayout.addComponent(ProvisionalQPRemarks, 0, 5);
		gridLayout.setComponentAlignment(ProvisionalQPRemarks, Alignment.MIDDLE_CENTER);
		ProvisionalQPRemarksValue = new TextField();
		ProvisionalQPRemarksValue.addValidator(
				new StringLengthValidator("The Provisional QP Remarks must be 0-250 characters.", 0, 250, true));
		ProvisionalQPRemarksValue.setWidth("250px");
		gridLayout.addComponent(ProvisionalQPRemarksValue, 1, 5);
		
		ProvisionalQPRemarksValue.addValueChangeListener(e -> {
			try {
				ProvisionalQPRemarksValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				ProvisionalQPRemarksValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		// 2017-02-12 BE-63
		Label FinalQPRemarks = new Label("Final QP Remarks:");
		gridLayout.addComponent(FinalQPRemarks, 2, 5);
		gridLayout.setComponentAlignment(FinalQPRemarks, Alignment.MIDDLE_CENTER);
		FinalQPRemarksValue = new TextField();
		FinalQPRemarksValue.addValidator(
				new StringLengthValidator("The Final QP Remarks must be 0-250 characters.", 0, 250, true));
		FinalQPRemarksValue.setWidth("250px");
		gridLayout.addComponent(FinalQPRemarksValue, 3, 5);

		FinalQPRemarksValue.addValueChangeListener(e -> {
			try {
				FinalQPRemarksValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				FinalQPRemarksValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		provisionalPriceTable = new Table();
        provisionalPriceTable.addStyleName("erp-table erp-table-striped");
		provisionalPriceTable.setCaption("Provisional Price");
		provisionalPriceTable.setWidth("90%");
		provisionalPriceContainer = new BeanItemContainer<ContractResourcePrice>(ContractResourcePrice.class);
		provisionalPriceTable.setContainerDataSource(provisionalPriceContainer);
		provisionalPriceTable.setColumnHeader("componentName", "Component Name");
		provisionalPriceTable.setColumnHeader("componentDetail", "Detail");
		provisionalPriceTable.setColumnHeader("uom", "UOM");
		provisionalPriceTable.setColumnHeader("precision", "Precision");
		provisionalPriceTable.setColumnHeader("action", "Action");

		provisionalPriceTable.addGeneratedColumn("uom", new ColumnGenerator() { 
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractResourcePrice elementData = (ContractResourcePrice) itemId;
				return new Label(elementData.getUomType().getName());
			}
		});

		provisionalPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractResourcePrice elementData = (ContractResourcePrice) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				Button editButton = new Button("Edit");
				editButton.addClickListener(e -> {
					editPriceComponentWindow = new EditPriceComponentWindow(context);
					editPriceComponentWindow.initValue(elementData);
					editPriceComponentWindow.setWidth("1000");
					UI.getCurrent().addWindow(editPriceComponentWindow);
				});

				editButton.setStyleName("link");
				operationLayout.addComponents(editButton);

				Button deleteButton = new Button("Delete");
				deleteButton.addClickListener(e -> {
					resourcePriceQPService.deleteByContractResourcePrice(elementData);
					contractresourcePriceService.delete(elementData);
					provisionalPriceContainer.removeAllItems();
					Item provisionalPriceType = new Item();
					provisionalPriceType.setId(ItemConstants.ITEM_PROVISIONAL_PRICE);
					provisionalPriceContainer.addAll(contractresourcePriceService
							.findByContractResourceAndPriceType(resourceItem, provisionalPriceType));
					provisionalPriceTable.setPageLength(provisionalPriceTable.getItemIds().size());
				});

				deleteButton.setStyleName("link");
				operationLayout.addComponents(deleteButton);
				return operationLayout;
			}
		});
		provisionalPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision", "action");

		HorizontalLayout proBtnLayout = new HorizontalLayout();
		proBtnLayout.setSpacing(true);

		Button addProvisional = new Button("Add New Component");
		proBtnLayout.addComponent(addProvisional);
		addProvisional.addClickListener(e -> {
			editPriceComponentWindow = new EditPriceComponentWindow(context);
			Item priceType = itemService.findById(ItemConstants.ITEM_PROVISIONAL_PRICE);
			editPriceComponentWindow.initNewValue(priceType,resourceItem);
			editPriceComponentWindow.setWidth("1000");
			UI.getCurrent().addWindow(editPriceComponentWindow);
		});

		Button selectProvisional = new Button("Select Price Temple");
		proBtnLayout.addComponent(selectProvisional);
		selectProvisional.addClickListener(e -> {
			AfterSelectPriceTemplate prvAfter = new AfterSelectPriceTemplate() {
				@Override
				public void afterSelected(List<ContractResourcePrice> contractResourcePrices) {
					provisionalPriceContainer.addAll(contractResourcePrices);
					provisionalPriceTable.setPageLength(provisionalPriceContainer.size());
				}
			};
			Item priceType = itemService.findById(49);
			SelectPriceTempleWindow window = context.getBean(SelectPriceTempleWindow.class, priceType, resourceItem,
					prvAfter);
			UI.getCurrent().addWindow(window);
		});

		mainLayout.addComponents(gridLayout, provisionalPriceTable);
		mainLayout.addComponent(proBtnLayout);

		finalPriceTable = new Table();
        finalPriceTable.addStyleName("erp-table erp-table-striped");
		finalPriceTable.setCaption("Final Price");
		finalPriceTable.setWidth("90%");
		finalPriceContainer = new BeanItemContainer<ContractResourcePrice>(ContractResourcePrice.class);
		finalPriceTable.setContainerDataSource(finalPriceContainer);
		finalPriceTable.setColumnHeader("componentName", "Component Name");
		finalPriceTable.setColumnHeader("componentDetail", "Detail");
		finalPriceTable.setColumnHeader("uom", "UOM");
		finalPriceTable.setColumnHeader("precision", "Precision");
		finalPriceTable.setColumnHeader("action", "Action");

		finalPriceTable.addGeneratedColumn("uom", new ColumnGenerator() { // or
																			// instead
																			// of
																			// "Action"
																			// you
																			// can
																			// add
																			// ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractResourcePrice elementData = (ContractResourcePrice) itemId;
				return new Label(elementData.getUomType().getName());
			}
		});

		finalPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractResourcePrice elementData = (ContractResourcePrice) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				Button editButton = new Button("Edit");
				editButton.addClickListener(e -> {
					editPriceComponentWindow = new EditPriceComponentWindow(context);
					editPriceComponentWindow.initValue(elementData);
					editPriceComponentWindow.setWidth("1000");
					UI.getCurrent().addWindow(editPriceComponentWindow);
				});

				editButton.setStyleName("link");
				operationLayout.addComponents(editButton);

				Button deleteButton = new Button("Delete");
				deleteButton.addClickListener(e -> {
					resourcePriceQPService.deleteByContractResourcePrice(elementData);
					contractresourcePriceService.delete(elementData);
					finalPriceContainer.removeAllItems();
					Item finalPriceType = itemService.findById(ItemConstants.ITEM_FINAL_PRICE);
					finalPriceContainer.addAll(contractresourcePriceService
							.findByContractResourceAndPriceType(resourceItem, finalPriceType));
					finalPriceTable.setPageLength(provisionalPriceTable.getItemIds().size());
				});

				deleteButton.setStyleName("link");
				operationLayout.addComponents(deleteButton);
				return operationLayout;
			}
		});
		finalPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision", "action");

		HorizontalLayout finalBtnLayout = new HorizontalLayout();
		finalBtnLayout.setSpacing(true);

		Button addFinal = new Button("Add New Component");
		finalBtnLayout.addComponent(addFinal);
		addFinal.addClickListener(e -> {
			editPriceComponentWindow = new EditPriceComponentWindow(context);
			editPriceComponentWindow.setWidth("1000");
			Item priceType = itemService.findById(ItemConstants.ITEM_FINAL_PRICE);;
			editPriceComponentWindow.initNewValue(priceType,resourceItem);
            UI.getCurrent().addWindow(editPriceComponentWindow);
		});

		Button selectFinal = new Button("Select Price Temple");
		finalBtnLayout.addComponent(selectFinal);

		selectFinal.addClickListener(e -> {
			AfterSelectPriceTemplate prvAfter = new AfterSelectPriceTemplate() {
				@Override
				public void afterSelected(List<ContractResourcePrice> contractResourcePrices) {
					finalPriceContainer.addAll(contractResourcePrices);
					finalPriceTable.setPageLength(finalPriceContainer.size());
				}
			};
			Item priceType = itemService.findById(50);
			SelectPriceTempleWindow window = context.getBean(SelectPriceTempleWindow.class, priceType, resourceItem,
					prvAfter);
			UI.getCurrent().addWindow(window);
		});

		mainLayout.addComponents(finalPriceTable);
		mainLayout.addComponent(finalBtnLayout);

		PriceFormulaValue = new TextArea("Price Detail");
		PriceFormulaValue.addValidator(
				new StringLengthValidator("The Price Detail Form must be 0-500 characters.", 0, 500, true));
		PriceFormulaValue.setHeight("200");
		PriceFormulaValue.setWidth("500");
		mainLayout.addComponent(PriceFormulaValue);

		PriceFormulaValue.addValueChangeListener(e -> {
			try {
				PriceFormulaValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				PriceFormulaValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		// 提交
		submit = new Button("Submit");
		submit.addStyleName("erp-btn erp-dark");
		//submit.setWidth("100px");

		mainLayout.addComponents(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);

		initEvent();
	}

	private void initEvent() {
		submit.addClickListener(e -> {
			if (resourceItem.getContract().getRoleId().getId() != 1) {
				if (contractresourceService.findByResourceRef(CounterpartyResourceValue.getValue()) != null) {
					Double allocateValue = new Double(
							AllcateAmountValue.getValue() == null ? "0" : AllcateAmountValue.getValue());
					Double amount = new Double(QuantityValue.getValue() == null ? "0" : QuantityValue.getValue());
					if (allocateValue > amount) {
						Notification.show("Allocate Amount Cannot Greater Than Batch Amount");
					} else if (allocateValue < amount) {
						Notification
								.show("Allocate Amount Less Than Batch Amount, Balance Amount will create a new Batch");
						QuantityValue.setValue(AllcateAmountValue.getValue());
						save();
						Contractresource newbatch = new Contractresource();
						newbatch.setCommodity(resourceItem.getCommodity());
						newbatch.setQuantity(amount - allocateValue);
						newbatch.setTolerancePlus(resourceItem.getTolerancePlus());
						newbatch.setToleranceMinus(resourceItem.getToleranceMinus());
						newbatch.setPriceDetail(resourceItem.getPriceDetail());
						newbatch.setPriceFormula(resourceItem.getPriceFormula());
						newbatch.setCurrency(resourceItem.getCurrency());
						newbatch.setContract(resourceItem.getContract());
						
						// 2017-02-12 BE-63
						newbatch.setProvisionalQPRemarks(resourceItem.getProvisionalQPRemarks());
						newbatch.setFinalQPRemarks(resourceItem.getFinalQPRemarks());
						
						newbatch = contractresourceService.save(newbatch);

						contractresourcePriceService.copyPrice(resourceItem, newbatch);
					} else {
						save();
					}
				} else {
					save();
				}
			} else {
				save();
			}
		});

		CommodityValue.addValueChangeListener(e -> {
			List<Commodity> CommodityValueList = commodityService.findByGroupId((Item) CommodityValue.getValue());
			BeanItemContainer<Commodity> CommodityValueContainer = new BeanItemContainer<Commodity>(Commodity.class);
			CommodityValueContainer.addAll(CommodityValueList);
			BrandValue.setContainerDataSource(CommodityValueContainer);
			BrandValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
			BrandValue.setItemCaptionPropertyId("name");
		});
	}

	private void save() {
		submit.setEnabled(false);
		resourceItem.setCommodity((Commodity) BrandValue.getValue());
		resourceItem.setQuantity(new Double(QuantityValue.getValue() == null ? "0" : QuantityValue.getValue()));
		resourceItem.setBalQty(new Double(QuantityValue.getValue() == null ? "0" : QuantityValue.getValue()));
		resourceItem.setTolerancePlus(new Double(TolerPlusValue.getValue() == null ? "0" : TolerPlusValue.getValue()));
		resourceItem
				.setToleranceMinus(new Double(TolerMinusValue.getValue() == null ? "0" : TolerMinusValue.getValue()));
		resourceItem.setPriceDetail(PriceShortFormValue.getValue());
		resourceItem.setPriceFormula(PriceFormulaValue.getValue());
		resourceItem.setResourceRef(
				contractresourceService.findResourceRef(resourceItem.getContract(), (Commodity) BrandValue.getValue()));
		resourceItem.setCurrency((Item) currencyValue.getValue());
		resourceItem.setUint((Item) unitValue.getValue());
		resourceItem.setCounterpartyResource(
				contractresourceService.findByResourceRef(CounterpartyResourceValue.getValue()));
		
		// 2017-02-12 BE-63
		resourceItem.setProvisionalQPRemarks(ProvisionalQPRemarksValue.getValue());
		resourceItem.setFinalQPRemarks(FinalQPRemarksValue.getValue());

		if (resourceItem.getId() == null) {
			resourceItem = contractresourceService.save(resourceItem);

			for (ContractResourcePrice provisionalPriceItem : provisionalPriceContainer.getItemIds()) {
				provisionalPriceItem.setContractResource(resourceItem);
				contractresourcePriceService.save(provisionalPriceItem);
			}

			for (ContractResourcePrice finalPriceItem : finalPriceContainer.getItemIds()) {
				finalPriceItem.setContractResource(resourceItem);
				contractresourcePriceService.save(finalPriceItem);
			}
			
			List<CommodityTypicalValue> typicalValueList = commodityTypicalValueService.findByCommodity(resourceItem.getCommodity());
			
			boolean water = false;
			Double waterValue = 0.0;
			
			for(CommodityTypicalValue typicalValue:typicalValueList){
				ResourceComponent resourcecomponent = new ResourceComponent();
				resourcecomponent.setContractresource(resourceItem);
				Item contractEvent = new Item();
				contractEvent.setId(ItemConstants.ITEM_CONTRACT); 
				ContractShipmentEvent contractShipEvent  = contractShipmentEventService.findByContractAndEventId(resourceItem.getContract(),contractEvent);
				resourcecomponent.setEvent(contractShipEvent);
				resourcecomponent.setPriceComponent(typicalValue.getPriceComponent());
				resourcecomponent.setValue(new Double(typicalValue.getStandardValue()));
				resourceComponentService.save(resourcecomponent);
				if(typicalValue.getPriceComponent().getId() == ItemConstants.PRICE_INDEX_Moisture){
					water = true;
					waterValue = new Double(typicalValue.getStandardValue());
				}
			}
			
			if(((Item)unitValue.getValue()).getName().equals("DMT")){
				ResourceComponent resourcecomponentDMT = new ResourceComponent();
				resourcecomponentDMT.setContractresource(resourceItem);
				Item contractEvent = new Item();
				contractEvent.setId(ItemConstants.ITEM_CONTRACT);
				ContractShipmentEvent contractShipEvent  = contractShipmentEventService.findByContractAndEventId(resourceItem.getContract(),contractEvent);
				PriceIndex WMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_WMT);
				PriceIndex DMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_DMT);
				resourcecomponentDMT.setEvent(contractShipEvent);
				resourcecomponentDMT.setPriceComponent(DMT);
				Double DMTValue = resourceItem.getQuantity();
				resourcecomponentDMT.setValue(DMTValue);
				resourcecomponentDMT.setMaxValue(DMTValue * (100 + resourceItem.getTolerancePlus())/100);
				resourcecomponentDMT.setMinValue(DMTValue * (100 - resourceItem.getToleranceMinus())/100);
				resourceComponentService.save(resourcecomponentDMT);
				
				Double WMTValue = DMTValue * 100/(100 - waterValue);
				ResourceComponent resourcecomponentWMT = new ResourceComponent();
				resourcecomponentWMT.setContractresource(resourceItem);
				resourcecomponentWMT.setEvent(contractShipEvent);
				resourcecomponentWMT.setPriceComponent(WMT);
				resourcecomponentWMT.setValue(WMTValue);
				resourcecomponentWMT.setMaxValue(WMTValue * (100 + resourceItem.getTolerancePlus())/100);
				resourcecomponentWMT.setMinValue(WMTValue * (100 - resourceItem.getToleranceMinus())/100);
				resourceComponentService.save(resourcecomponentWMT);
				
			}else if(((Item)unitValue.getValue()).getName().equals("WMT")){
				ResourceComponent resourcecomponentDMT = new ResourceComponent();
				resourcecomponentDMT.setContractresource(resourceItem);
				Item contractEvent = new Item();
				contractEvent.setId(ItemConstants.ITEM_CONTRACT);
				ContractShipmentEvent contractShipEvent  = contractShipmentEventService.findByContractAndEventId(resourceItem.getContract(),contractEvent);
				PriceIndex WMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_WMT);
				PriceIndex DMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_DMT);
				resourcecomponentDMT.setEvent(contractShipEvent);
				resourcecomponentDMT.setPriceComponent(DMT);
				Double WMTValue = resourceItem.getQuantity();
				Double DMTValue = WMTValue * (100 - waterValue)/100;
				resourcecomponentDMT.setValue(DMTValue);
				resourcecomponentDMT.setMaxValue(DMTValue * (100 + resourceItem.getTolerancePlus())/100);
				resourcecomponentDMT.setMinValue(DMTValue * (100 - resourceItem.getToleranceMinus())/100);
				resourceComponentService.save(resourcecomponentDMT);
				
				ResourceComponent resourcecomponentWMT = new ResourceComponent();
				resourcecomponentWMT.setContractresource(resourceItem);
				resourcecomponentWMT.setEvent(contractShipEvent);
				resourcecomponentWMT.setPriceComponent(WMT);
				resourcecomponentWMT.setValue(WMTValue);
				resourcecomponentWMT.setMaxValue(WMTValue * (100 + resourceItem.getTolerancePlus())/100);
				resourcecomponentWMT.setMinValue(WMTValue * (100 - resourceItem.getToleranceMinus())/100);
				resourceComponentService.save(resourcecomponentWMT);
			}
			
		} else {
			resourceItem = contractresourceService.save(resourceItem);
			Item contractEvent = new Item();
			contractEvent.setId(ItemConstants.ITEM_CONTRACT);
			ContractShipmentEvent contractShipEvent  = contractShipmentEventService.findByContractAndEventId(resourceItem.getContract(),contractEvent);
						
			PriceIndex WATER = priceComponentService.findById(ItemConstants.PRICE_INDEX_Moisture); 
			
			ResourceComponent resourcecomponentWater = resourceComponentService.findByContractresourceAndEventAndPriceComponent(resourceItem, contractShipEvent, WATER);
			
			PriceIndex WMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_WMT);
			PriceIndex DMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_DMT);
			
			if(resourcecomponentWater!=null){
			
				Double waterValue = resourcecomponentWater.getValue();

				ResourceComponent resourcecomponentDMT = resourceComponentService.findByContractresourceAndEventAndPriceComponent(resourceItem, contractShipEvent, DMT);
				if(resourcecomponentDMT == null){
					resourcecomponentDMT = new ResourceComponent();
					resourcecomponentDMT.setContractresource(resourceItem);
					resourcecomponentDMT.setEvent(contractShipEvent);
					resourcecomponentDMT.setPriceComponent(DMT);
				}
				
				ResourceComponent resourcecomponentWMT = resourceComponentService.findByContractresourceAndEventAndPriceComponent(resourceItem, contractShipEvent, WMT);
				if(resourcecomponentWMT == null){
					resourcecomponentWMT = new ResourceComponent();
					resourcecomponentWMT.setContractresource(resourceItem);
					resourcecomponentWMT.setEvent(contractShipEvent);
					resourcecomponentWMT.setPriceComponent(WMT);
				}
		
				if(((Item)unitValue.getValue()).getName().equals("DMT")){
				
					Double DMTValue = resourceItem.getQuantity();
					resourcecomponentDMT.setValue(DMTValue);
					resourcecomponentDMT.setMaxValue(DMTValue * (100 + resourceItem.getTolerancePlus())/100);
					resourcecomponentDMT.setMinValue(DMTValue * (100 - resourceItem.getToleranceMinus())/100);
					resourceComponentService.save(resourcecomponentDMT);		
					Double WMTValue = DMTValue * 100/(100 - waterValue);
	
					resourcecomponentWMT.setValue(WMTValue);
					resourcecomponentWMT.setMaxValue(WMTValue * (100 + resourceItem.getTolerancePlus())/100);
					resourcecomponentWMT.setMinValue(WMTValue * (100 - resourceItem.getToleranceMinus())/100);
					resourceComponentService.save(resourcecomponentWMT);
					
				}else if(((Item)unitValue.getValue()).getName().equals("WMT")){
	
					Double WMTValue = resourceItem.getQuantity();
					Double DMTValue = WMTValue * (100 - waterValue)/100;
					resourcecomponentDMT.setValue(DMTValue);
					resourcecomponentDMT.setMaxValue(DMTValue * (100 + resourceItem.getTolerancePlus())/100);
					resourcecomponentDMT.setMinValue(DMTValue * (100 - resourceItem.getToleranceMinus())/100);
					resourceComponentService.save(resourcecomponentDMT);
			
					resourcecomponentWMT.setValue(WMTValue);
					resourcecomponentWMT.setMaxValue(WMTValue * (100 + resourceItem.getTolerancePlus())/100);
					resourcecomponentWMT.setMinValue(WMTValue * (100 - resourceItem.getToleranceMinus())/100);
					resourceComponentService.save(resourcecomponentWMT);
				}
			}
		}

		resourceItem = contractresourceService.save(resourceItem);

		refreshCounterPartyResourceBal(resourceItem);

		if (resourceItem.getCounterpartyResource() != null) {
			refreshCounterPartyResourceBal(resourceItem.getCounterpartyResource());
		}

		if (counterpartyResource != null) {
			refreshCounterPartyResourceBal(counterpartyResource);
		}

		commitAfter();
	}

	public void initData(Contractresource resourceItem) {
		this.resourceItem = resourceItem;
		if (resourceItem.getContract().getRoleId().getId() == 1) {
			EdidCounterparty.setEnabled(false);
			CounterParty.setVisible(false);
			EdidCounterparty.setVisible(false);
			CounterpartyResourceValue.setVisible(false);
			AllcateAmount.setVisible(false);
			AllcateAmountValue.setVisible(false);
		} else {
			ResourceOrBatch = "Batch Ref.: ";
		}
		if (resourceItem.getCommodity() != null)
			CommodityValue.setValue(resourceItem.getCommodity().getGroup());
		if (resourceItem.getResourceRef() != null) {
			ResourceRef.setValue(ResourceOrBatch + resourceItem.getResourceRef());
		} else {
			ResourceRef.setValue(ResourceOrBatch + resourceItem.getContract().getContractId());
		}
		BrandValue.setValue(resourceItem.getCommodity());
		QuantityValue.setValue(resourceItem.getQuantity().toString());
		if (resourceItem.getTolerancePlus() != null)
			TolerPlusValue.setValue(resourceItem.getTolerancePlus().toString());
		if (resourceItem.getToleranceMinus() != null)
			TolerMinusValue.setValue(resourceItem.getToleranceMinus().toString());
		PriceShortFormValue.setValue(resourceItem.getPriceDetail());
		;
		PriceFormulaValue.setValue(resourceItem.getPriceFormula());
		;
		currencyValue.setValue(resourceItem.getCurrency());
		unitValue.setValue(resourceItem.getUint());
		if (resourceItem.getCounterpartyResource() != null) {
			CounterpartyResourceValue.setValue(resourceItem.getCounterpartyResource().getResourceRef());
			AllcateAmountValue.setValue(resourceItem.getQuantity().toString());
		}
		counterpartyResource = resourceItem.getCounterpartyResource();

		BrandValue.addValueChangeListener(e -> {
			if (BrandValue.getValue() != null) {
				ResourceRef.setValue(ResourceOrBatch + contractresourceService
						.findResourceRef(resourceItem.getContract(), (Commodity) BrandValue.getValue()));
			}
		});
		
		// 2017-02-12 BE-63
		ProvisionalQPRemarksValue.setValue(resourceItem.getProvisionalQPRemarks());
		FinalQPRemarksValue.setValue(resourceItem.getFinalQPRemarks());

		Item provisionalPriceType = new Item();
		provisionalPriceType.setId(ItemConstants.ITEM_PROVISIONAL_PRICE);
		provisionalPriceContainer.addAll(
				contractresourcePriceService.findByContractResourceAndPriceType(resourceItem, provisionalPriceType));
		provisionalPriceTable.setPageLength(provisionalPriceTable.getItemIds().size());

		Item finalPriceType = new Item();
		finalPriceType.setId(ItemConstants.ITEM_FINAL_PRICE);
		finalPriceContainer
				.addAll(contractresourcePriceService.findByContractResourceAndPriceType(resourceItem, finalPriceType));
		finalPriceTable.setPageLength(finalPriceTable.getItemIds().size());

	}

	public void initNewData(Contractresource resourceItem) {
		this.resourceItem = resourceItem;
		if (resourceItem.getContract().getRoleId().getId() == 1) {
			EdidCounterparty.setEnabled(false);
			CounterParty.setVisible(false);
			EdidCounterparty.setVisible(false);
			CounterpartyResourceValue.setVisible(false);
			AllcateAmount.setVisible(false);
			AllcateAmountValue.setVisible(false);
		} else {
			ResourceOrBatch = "Batch Ref.: ";
		}
		TolerPlusValue.setValue(resourceItem.getTolerancePlus().toString());
		TolerMinusValue.setValue(resourceItem.getToleranceMinus().toString());
		ResourceRef.setValue(ResourceOrBatch + resourceItem.getContract().getContractId());
		provisionalPriceTable.setPageLength(provisionalPriceTable.getItemIds().size());
		finalPriceTable.setPageLength(finalPriceTable.getItemIds().size());

		BrandValue.addValueChangeListener(e -> {
			if (BrandValue.getValue() != null) {
				ResourceRef.setValue(ResourceOrBatch + contractresourceService
						.findResourceRef(resourceItem.getContract(), (Commodity) BrandValue.getValue()));
			}
		});
	}

	public void refreshCounterPartyResourceBal(Contractresource resource) {
		Double useAmount = contractresourceService.findCounterPartyAmnout(resource);
		if (useAmount != null) {
			resource.setBalQty(resource.getQuantity() - useAmount);
		} else {
			resource.setBalQty(resource.getQuantity());
		}
		contractresourceService.save(resource);
	}

	// 提交后关闭
	public void commitAfter() {
		close();
		ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
		view.getMainSheet().refreshCommodity();
	}

	public void addProvisionalPrice(ContractResourcePrice contractResourcePrice) {
		provisionalPriceContainer.addBean(contractResourcePrice);
	}

	public void addFinalPrice(ContractResourcePrice contractResourcePrice) {
		finalPriceContainer.addBean(contractResourcePrice);
	}

	public TextField getCounterpartyResourceValue() {
		return CounterpartyResourceValue;
	}

	public void setCounterpartyResourceValue(TextField counterpartyResourceValue) {
		CounterpartyResourceValue = counterpartyResourceValue;
	}

	public Label getCounterpartyBal() {
		return CounterpartyBal;
	}

	public void setCounterpartyBal(Label counterpartyBal) {
		CounterpartyBal = counterpartyBal;
	}

	public EditPriceComponentWindow getEditPriceComponentWindow() {
		return editPriceComponentWindow;
	}

	public void setEditPriceComponentWindow(EditPriceComponentWindow editPriceComponentWindow) {
		this.editPriceComponentWindow = editPriceComponentWindow;
	}

}
