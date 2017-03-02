package com.bpt.ui.view.physical.intention.detail;

import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Commodity;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.service.CommodityService;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.ui.view.physical.intention.IntentionDetail;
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
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class AddIntentionCommodityWindow extends Window {

	@Autowired
	private ItemService itemService;
	@Autowired
	private CommodityService commodityService;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private ContractresourcePriceService contractresourcePriceService;
	@Autowired
	private ApplicationContext context;

	private Contractresource resourceItem;
	private Contractresource counterpartyResource;

	private ComboBox CommodityValue;
	private ComboBox BrandValue;
	private TextField QuantityValue;
	private ComboBox unitValue;
	private TextField TolerPlusValue;
	private TextField TolerMinusValue;
	private TextField PriceShortFormValue;
	private TextField priceFormulaValue;
	private TextField CounterpartyResourceValue;
	private ComboBox currencyValue;
	private ComboBox incotermsValue;
	private Button EdidCounterparty;
	private Button submit;
	private Label ResourceRef;
	private Label AllcateAmount;
	private TextField AllcateAmountValue;
	private String ResourceOrBatch;
	private Label CounterParty;

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	private void initUI() {
		center();
		setModal(true);

		Panel panel = new Panel();
		setContent(panel);

		//
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		// 资源号
		ResourceOrBatch = "Resource Ref:";
		ResourceRef = new Label();
		ResourceRef.setValue(ResourceOrBatch);
		mainLayout.addComponent(ResourceRef);

		// 表单布局
		GridLayout gridLayout = new GridLayout(4, 6);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");
		mainLayout.addComponent(gridLayout);

		// 商品大类
		Label Commodity = new Label("Commodity");
		gridLayout.addComponent(Commodity, 0, 0);
		gridLayout.setComponentAlignment(Commodity, Alignment.MIDDLE_CENTER);
		CommodityValue = new ComboBox();
		CommodityValue.setRequired(true);
		CommodityValue.setRequiredError("Commodity can not be null.");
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

		// 商品
		Label Brand = new Label("Brand");
		gridLayout.addComponent(Brand, 2, 0);
		gridLayout.setComponentAlignment(Brand, Alignment.MIDDLE_CENTER);
		BrandValue = new ComboBox();
		BrandValue.setRequired(true);
		BrandValue.setRequiredError("Brand can not be null.");
		BrandValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(BrandValue, 3, 0);

		// 关联资源号
		CounterParty = new Label("Resource:");
		gridLayout.addComponent(CounterParty, 0, 1);
		gridLayout.setComponentAlignment(Commodity, Alignment.MIDDLE_CENTER);

		// 选择资源
		HorizontalLayout resouceLayout = new HorizontalLayout();
		gridLayout.addComponent(resouceLayout, 1, 1);

		CounterpartyResourceValue = new TextField();
		CounterpartyResourceValue.setEnabled(false);
		resouceLayout.addComponent(CounterpartyResourceValue);

		EdidCounterparty = new Button("Allocate");
		resouceLayout.addComponent(EdidCounterparty);

		// 设置选择资源的分配量
		AllcateAmount = new Label("Allocate Amount");
		gridLayout.addComponent(AllcateAmount, 2, 1);

		AllcateAmountValue = new TextField();
		AllcateAmountValue.addValidator(
				new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$", "The Quantity is a Double and has 1-3 decimal places."));
		gridLayout.addComponent(AllcateAmountValue, 3, 1);

		// 数量
		Label Quantity = new Label("Quantity");
		gridLayout.addComponent(Quantity, 0, 2);
		gridLayout.setComponentAlignment(Quantity, Alignment.MIDDLE_CENTER);
		QuantityValue = new TextField();
		QuantityValue.setRequired(true);
		QuantityValue.setRequiredError("Quantity can not be null.");
		QuantityValue.addValidator(
				new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$", "The Quantity is a Double and has 1-3 decimal places."));
		gridLayout.addComponent(QuantityValue, 1, 2);

		// 浮动
		HorizontalLayout ToleranceLayout = new HorizontalLayout();
		gridLayout.addComponent(ToleranceLayout, 2, 2);
		Label Tolerplus = new Label("+");
		TolerPlusValue = new TextField();
		TolerPlusValue.setRequired(true);
		TolerPlusValue.setRequiredError("Plus can not be null.");
		TolerPlusValue.addValidator(
				new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$", "The Plus is a Double and has 1-3 decimal places."));
		TolerPlusValue.setWidth("100");

		Label TolerMinus = new Label("%/-");
		TolerMinusValue = new TextField();
		TolerMinusValue.setRequired(true);
		TolerMinusValue.setRequiredError("Minus can not be null.");
		TolerMinusValue.addValidator(
				new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$", "The Minus is a Double and has 1-3 decimal places."));
		TolerMinusValue.setWidth("100");

		Label TolerEnd = new Label("%");

		ToleranceLayout.addComponent(Tolerplus);
		ToleranceLayout.addComponent(TolerPlusValue);
		ToleranceLayout.addComponent(TolerMinus);
		ToleranceLayout.addComponent(TolerMinusValue);
		ToleranceLayout.addComponent(TolerEnd);

		// 重量单位
		unitValue = new ComboBox();
		unitValue.setRequired(true);
		unitValue.setRequiredError("Unit can not be null.");
		ItemGroup unitValueGroup = new ItemGroup();
		unitValueGroup.setId(ItemConstants.GROUP_QUANTITY_TYPE);
		List<Item> unitValueList = itemService.findByItemGroup(unitValueGroup);
		BeanItemContainer<Item> unitValueContainer = new BeanItemContainer<Item>(Item.class);
		unitValueContainer.addAll(unitValueList);
		unitValue.setContainerDataSource(unitValueContainer);
		unitValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		unitValue.setItemCaptionPropertyId("name");
		unitValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(unitValue, 3, 2);

		// Price Short
		Label PriceShortForm = new Label("Price Short:");
		gridLayout.addComponent(PriceShortForm, 0, 3);
		gridLayout.setComponentAlignment(PriceShortForm, Alignment.MIDDLE_CENTER);
		PriceShortFormValue = new TextField();
		PriceShortFormValue.addValidator(
				new StringLengthValidator("The Price Short Form must be 0-250 characters.", 0, 250, true));
		gridLayout.addComponent(PriceShortFormValue, 1, 3);

		// Price Details
		Label priceFormulaLabel = new Label("Price Details:");
		gridLayout.addComponent(priceFormulaLabel, 2, 3);
		gridLayout.setComponentAlignment(priceFormulaLabel, Alignment.MIDDLE_CENTER);
		priceFormulaValue = new TextField();
		priceFormulaValue.addValidator(
				new StringLengthValidator("The Price Short Form must be 0-250 characters.", 0, 250, true));
		gridLayout.addComponent(priceFormulaValue, 3, 3);

		// Currency
		Label Currency = new Label("Currency");
		gridLayout.addComponent(Currency, 0, 4);
		gridLayout.setComponentAlignment(Currency, Alignment.MIDDLE_CENTER);
		currencyValue = new ComboBox();
		currencyValue.setRequired(true);
		currencyValue.setRequiredError("Currency can not be null.");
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

		// Incoterms
		Label incotermsLabel = new Label("Incoterms");
		gridLayout.addComponent(incotermsLabel, 2, 4);
		gridLayout.setComponentAlignment(incotermsLabel, Alignment.MIDDLE_CENTER);
		incotermsValue = new ComboBox();
		ItemGroup incotermsValueGroup = new ItemGroup();
		incotermsValueGroup.setId(ItemConstants.GROUP_CURRENCY_TYPE);
		List<Item> incotermsValueList = itemService.findByItemGroup(incotermsValueGroup);
		BeanItemContainer<Item> incotermsContainer = new BeanItemContainer<Item>(Item.class);
		incotermsContainer.addAll(incotermsValueList);
		incotermsValue.setContainerDataSource(incotermsContainer);
		incotermsValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		incotermsValue.setItemCaptionPropertyId("name");
		incotermsValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(incotermsValue, 3, 4);

		// Load Port

		// Discharging Port

		// Load port Laycan Start

		// Load port Laycan End

		// Latest shipment Date

		// Latest Arrival Period

		// Notes

		// 提交
		submit = new Button("Submit");
		submit.addStyleName("erp-btn erp-dark");
		//submit.setWidth("100px");

		mainLayout.addComponents(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

		panel.setContent(mainLayout);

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
		currencyValue.setValue(resourceItem.getCurrency());
		unitValue.setValue(resourceItem.getUint());
		if (resourceItem.getCounterpartyResource() != null) {
			CounterpartyResourceValue.setValue(resourceItem.getCounterpartyResource().getResourceRef());
			AllcateAmountValue.setValue(resourceItem.getQuantity().toString());
		}
	}

	private void initEvent() {
		EdidCounterparty.addClickListener(e -> {
			if (BrandValue.getValue() == null || BrandValue.getValue().equals("")) {
				Notification.show("Please select a Brand ");
				return;
			}
			EditIntentionCounterpartyResourceWindow editIntentionCounterpartyResourceWindow = new EditIntentionCounterpartyResourceWindow(
					context);
			editIntentionCounterpartyResourceWindow.setWidth("1000");
			UI.getCurrent().addWindow(editIntentionCounterpartyResourceWindow);
			editIntentionCounterpartyResourceWindow.inint((com.bpt.entity.Commodity) BrandValue.getValue());
			editIntentionCounterpartyResourceWindow.setTextField(CounterpartyResourceValue);
		});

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

		submit.addClickListener(e -> {
			if (resourceItem.getContract().getRoleId().getId() != 1) {
				if (contractresourceService.findByResourceRef(CounterpartyResourceValue.getValue()) != null) {
					Double allocateValue = new Double(
							AllcateAmountValue.getValue() == null || AllcateAmountValue.getValue().equals("") ? "0"
									: AllcateAmountValue.getValue());
					Double amount = new Double(QuantityValue.getValue() == null || QuantityValue.getValue().equals("")
							? "0" : QuantityValue.getValue());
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
						newbatch.setUint(resourceItem.getUint());
						newbatch.setTolerancePlus(resourceItem.getTolerancePlus());
						newbatch.setToleranceMinus(resourceItem.getToleranceMinus());
						newbatch.setPriceDetail(resourceItem.getPriceDetail());
						newbatch.setPriceFormula(resourceItem.getPriceFormula());
						newbatch.setCurrency(resourceItem.getCurrency());
						newbatch.setUint(resourceItem.getUint());
						newbatch.setContract(resourceItem.getContract());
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
		// submit.setEnabled(false);
		resourceItem.setCommodity((Commodity) BrandValue.getValue());
		resourceItem.setQuantity(new Double(QuantityValue.getValue() == null || QuantityValue.getValue().equals("")
				? "0" : QuantityValue.getValue()));
		resourceItem.setBalQty(new Double(QuantityValue.getValue() == null || QuantityValue.getValue().equals("") ? "0"
				: QuantityValue.getValue()));
		resourceItem.setTolerancePlus(new Double(TolerPlusValue.getValue() == null ? "0" : TolerPlusValue.getValue()));
		resourceItem
				.setToleranceMinus(new Double(TolerMinusValue.getValue() == null ? "0" : TolerMinusValue.getValue()));
		if (BrandValue.getValue() == null || BrandValue.getValue().equals("")) {
			Notification.show("BrandValue cannot be null");
			return;
		} else
			resourceItem.setResourceRef(contractresourceService.findResourceRef(resourceItem.getContract(),
					(Commodity) BrandValue.getValue()));
		resourceItem.setCurrency((Item) currencyValue.getValue());
		resourceItem.setUint((Item) unitValue.getValue());
		resourceItem.setCounterpartyResource(
				contractresourceService.findByResourceRef(CounterpartyResourceValue.getValue()));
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

	public void refreshCounterPartyResourceBal(Contractresource resource) {
		Double useAmount = contractresourceService.findCounterPartyAmnout(resource);
		if (useAmount != null) {
			resource.setBalQty(resource.getQuantity() - useAmount);
		} else {
			resource.setBalQty(resource.getQuantity());
		}
		contractresourceService.save(resource);
	}

	public void commitAfter() {
		close();
		IntentionDetail view = (IntentionDetail) UI.getCurrent().getNavigator().getCurrentView();
		view.getMainSheet().refreshCommodity();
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

		BrandValue.addValueChangeListener(e -> {
			if (BrandValue.getValue() != null) {
				ResourceRef.setValue(ResourceOrBatch + contractresourceService
						.findResourceRef(resourceItem.getContract(), (Commodity) BrandValue.getValue()));
			}
		});
	}

}
