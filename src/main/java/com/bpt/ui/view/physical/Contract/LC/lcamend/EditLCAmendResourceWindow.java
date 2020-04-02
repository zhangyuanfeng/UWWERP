package com.bpt.ui.view.physical.Contract.LC.lcamend;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.BLDDMapping;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.LCResourceService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.ResourceComponentService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.bpt.util.calculate.ExpressionCalculateService;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.data.validator.StringLengthValidator;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Component;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.Button.ClickEvent;

@SuppressWarnings("serial")
public class EditLCAmendResourceWindow extends Window {

	private Button submit;

	private ContractresourceService contractResourceService;

	private LCResourceService lcResourceService;

	private ContractresourcePriceService contractresourcePriceService;
	private ExpressionCalculateService expressionCalculateService;
	private PriceIndexService priceComponentService;
	private ResourceComponentService resourceComponentService;
	private ItemService itemService;
	private Table table;

	private int tableIds;

	private List<LcResourceMapping> LCDetailList;

	private Letterofcredit lc;

	// 2017-02-21 BE-49
	private Contract contract;

	public EditLCAmendResourceWindow(@Autowired ApplicationContext context, LCAmendWindow window) {
		super(); // Set window caption
		center();

		contractResourceService = context.getBean(ContractresourceService.class);
		lcResourceService = context.getBean(LCResourceService.class);

		contractresourcePriceService = context.getBean(ContractresourcePriceService.class);
		expressionCalculateService = context.getBean(ExpressionCalculateService.class);
		priceComponentService = context.getBean(PriceIndexService.class);
		resourceComponentService = context.getBean(ResourceComponentService.class);
		itemService = context.getBean(ItemService.class);

		LCDetailList = new Vector();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		Button add = new Button(StringConstants.Add_New_Resource);
		add.addStyleName("erp-btn erp-primary");

		add.addClickListener(e -> {
			Set<Integer> existSet = new HashSet<Integer>();

			int count = 0;
			for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
				int iid = (Integer) ids.next();
				com.vaadin.v7.data.Item item = table.getItem(iid);
				Label resourceRef = (Label) (item.getItemProperty("resourceRef").getValue());
				Contractresource resource = contractResourceService.findByResourceRef(resourceRef.getValue());
				existSet.add(resource.getId());

				if ((contract == null || contract.getId() == null) && count == 0) {
					contract = resource.getContract();
				}
				count++;
			}

			AddLCAmendResourceWindow addLCAmendResourceWindow = new AddLCAmendResourceWindow(context, contract, this);
			addLCAmendResourceWindow.setData(lc, existSet);
			addLCAmendResourceWindow.setWidth("1000");
			UI.getCurrent().addWindow(addLCAmendResourceWindow);
		});

		mainLayout.addComponent(add);

		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		mainLayout.addComponent(table);
		table.setWidth("100%");

		// 提交
		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-primary");
		submit.setWidth("100px");

		submit.addClickListener(e -> {
			submit.setEnabled(false);
			LCDetailList.clear();

			int count = 0;
			String contract = "";

			for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
				int iid = (Integer) ids.next();
				com.vaadin.v7.data.Item item = table.getItem(iid);

				Label contractRef = (Label) (item.getItemProperty("contractRef").getValue());
				if (count == 0) {
					contract = contractRef.getValue();
				} else {
					String tmp = contractRef.getValue();

					if (!StringUtils.equals(contract, tmp)) {
						count += 1;
						NotificationUtil.show("Please select the same Contract, error in line " + count + ".");
						return;
					}
				}

				Label resourceRef = (Label) (item.getItemProperty("resourceRef").getValue());

				HorizontalLayout quantityLayout = (HorizontalLayout) (item.getItemProperty("allquantity").getValue());

				BigDecimal quantity = new BigDecimal("0");
				BigDecimal negative = new BigDecimal("0");
				BigDecimal positive = new BigDecimal("0");

				Iterator<Component> iterator = quantityLayout.getComponentIterator();
				while (iterator.hasNext()) {
					Component component = iterator.next();
					if (component instanceof TextField) {
						TextField tmp = (TextField) component;

						BigDecimal d = StringUtils.isEmpty(tmp.getValue()) ? new BigDecimal("0")
								: new BigDecimal(tmp.getValue());

						switch (component.getId()) {
						case "quantity":
							quantity = d;
							break;
						case "negative":
							negative = d;
							break;
						case "positive":
							positive = d;
							break;
						default:
							break;
						}
					}
				}

				TextField price = (TextField) (item.getItemProperty("price").getValue());

				TextField ppCalculation = (TextField) (item.getItemProperty("ppCalculation").getValue());

				// DateField latestShipmentDate = (DateField)
				// (item.getItemProperty("latestShipmentDate").getValue());

				LcResourceMapping LCDetail = new LcResourceMapping();
				LCDetail.setProvisionalPrice(new BigDecimal(price.getValue()));
				LCDetail.setQunatity(quantity);
				LCDetail.setPositiveTolerance(positive);
				LCDetail.setNegativeTolerance(negative);
				LCDetail.setResource(contractResourceService.findByResourceRef(resourceRef.getValue()));
				LCDetail.setProvisionalPriceCalculation(ppCalculation.getValue());
				// LCDetail.setLatestShipmentDate(latestShipmentDate.getValue());

				// LCDetail.setLatestShipmentDate(LCDetail.getResource().getLatestShipmentDate());
				LCDetailList.add(LCDetail);
				count++;
			}

			if (window != null) {
				window.setLcResourceMappingList(LCDetailList);
				window.refreshEditData();
			}

			close();
		});

		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);
	}

	public void initData(List<LcResourceMapping> LCDetailList) {

		tableIds = 1;

		table.setColumnHeader("contractRef", StringConstants.CONTRACT_REFERENCE);
		table.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("quantity", StringConstants.Total_Quantity);
		table.setColumnHeader("balquantity", StringConstants.BAL_Quantity);
		table.setColumnHeader("allquantity", StringConstants.QUANTITY);
		table.setColumnHeader("price", StringConstants.Provisional_Price);
		table.setColumnHeader("ppCalculation", StringConstants.PPC);
		table.setColumnHeader("totalamount", StringConstants.Total_Amount);
		// table.setColumnHeader("latestShipmentDate","Latest Shipment Date");
		table.setColumnHeader("action", StringConstants.ACTION);

		table.addContainerProperty("contractRef", Label.class, null);
		table.addContainerProperty("resourceRef", Label.class, null);
		table.addContainerProperty("quantity", Label.class, null);
		table.addContainerProperty("balquantity", Label.class, null);
		table.addContainerProperty("allquantity", HorizontalLayout.class, null);
		table.addContainerProperty("price", TextField.class, null);
		table.addContainerProperty("ppCalculation", TextField.class, null);
		table.addContainerProperty("totalamount", Label.class, null);
		// table.addContainerProperty("latestShipmentDate",DateField.class,
		// null);
		table.addContainerProperty("action", Button.class, null);

		// table.setVisibleColumns("contractRef","resourceRef","quantity","balquantity",
		// "allquantity","price","ppCalculation","totalamount","latestShipmentDate","action");
		table.setVisibleColumns("contractRef", "resourceRef", "quantity", "balquantity", "allquantity", "price",
				"ppCalculation", "totalamount", "action");

		for (LcResourceMapping LCDetail : LCDetailList) {
			Label contractRef = new Label(LCDetail.getResource().getContract().getContractId());
			Label resourceRef = new Label(LCDetail.getResource().getResourceRef());
			DecimalFormat format = new DecimalFormat("#.00");
			Label quantity = new Label(format.format(LCDetail.getResource().getQuantity()));
			Item stausBank = itemService.findById(ItemConstants.ITEM_LC_BANK_REJECT);
			Item stausCancel = itemService.findById(ItemConstants.ITEM_LC_BANK_Cancel);

			List<Item> status = new Vector();
			status.add(stausBank);
			status.add(stausCancel);
			BigDecimal bal = LCDetail.getResource().getQuantity();
			BigDecimal used;
			if (lc != null) {
				used = lcResourceService.findTotalAmountByLCAndResourceAndLC(status, LCDetail.getResource(), lc);
			} else {
				used = lcResourceService.findTotalAmountByLCAndResource(status, LCDetail.getResource());
			}
			if (used != null)
				bal = bal.subtract(used);
			Label balquantity = new Label(format.format(bal));

			HorizontalLayout quantityLayout = new HorizontalLayout();

			TextField allquantity = new TextField();
			quantityLayout.addComponent(allquantity);
			allquantity.setId("quantity");
			allquantity.setValue(NumberUtils.bigDecimalToString(LCDetail.getQunatity()));
			allquantity.setRequired(true);
			allquantity.setRequiredError("Quantity can not be null.");
			allquantity.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,2})?$",
					"Quantity must be a decimal up to two places precision"));

			Label plus = new Label("+");
			quantityLayout.addComponent(plus);
			quantityLayout.setComponentAlignment(plus, Alignment.MIDDLE_RIGHT);

			TextField positive = new TextField();
			quantityLayout.addComponent(positive);
			positive.setId("positive");
			positive.setValue(
					LCDetail.getPositiveTolerance() == null ? "0" : LCDetail.getPositiveTolerance().toString());
			positive.setWidth("50px");
			positive.setRequired(true);
			positive.setRequiredError("Quantity Positive Tolerance can not be null.");
			positive.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
					"Quantity Positive Tolerance must be a decimal up to two places precision"));

			Label symbol = new Label("% / -");
			quantityLayout.addComponent(symbol);
			quantityLayout.setComponentAlignment(symbol, Alignment.MIDDLE_CENTER);

			TextField negative = new TextField();
			quantityLayout.addComponent(negative);
			negative.setId("negative");
			negative.setValue(
					LCDetail.getNegativeTolerance() == null ? "0" : LCDetail.getNegativeTolerance().toString());
			negative.setWidth("50px");
			negative.setRequired(true);
			negative.setRequiredError("Quantity Negative Tolerance can not be null.");
			negative.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,2})?$",
					"Quantity Negative Tolerance must be a decimal up to two places precision"));

			Label percent = new Label("%");
			quantityLayout.addComponent(percent);
			quantityLayout.setComponentAlignment(percent, Alignment.MIDDLE_LEFT);

			TextField price = new TextField();
			price.setValue(NumberUtils.bigDecimalToString(LCDetail.getProvisionalPrice()));
			price.setRequired(true);
			price.setRequiredError("Unit Price can not be null.");
			price.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,4})?$",
					"Unit Price must be a decimal up to four places precision"));

			BigDecimal totalAmount = LCDetail.getProvisionalPrice().multiply(LCDetail.getQunatity());
			Label totalamount = new Label(format.format(totalAmount));

			TextField ppCalculation = new TextField();
			ppCalculation.setRequired(true);
			ppCalculation.setRequiredError("Provisional Price Calculation can not be null.");
			ppCalculation.addValidator(new StringLengthValidator(
					"Provisional Price Calculation must be 1-250 characters.", 1, 250, false));
			if (LCDetail.getProvisionalPriceCalculation() != null)
				ppCalculation.setValue(LCDetail.getProvisionalPriceCalculation());

			DateField latestShipmentDate = new DateField();
			latestShipmentDate.setRequired(true);
			latestShipmentDate.setRequiredError("Latest Shipment Date can not be null.");
			latestShipmentDate.setDateFormat("yyyy-MM-dd");
			latestShipmentDate.setValue(LCDetail.getLatestShipmentDate());

			ConfirmButton remove = new ConfirmButton(StringConstants.DELETE, StringConstants.CONFIRM_DELETE);

			price.addValueChangeListener(e -> {
				if (price != null && allquantity != null) {
					if (!price.getValue().isEmpty() && !allquantity.getValue().isEmpty()) {
						BigDecimal newtotalAmount = new BigDecimal(price.getValue())
								.multiply(new BigDecimal(allquantity.getValue()));
						String sMoney = format.format(newtotalAmount);
						totalamount.setValue(sMoney);
					}
				}
				try {
					String value = price.getValue();
					String newstr = price.getValue().trim().replaceAll(",", "");

					if (!value.equals(newstr)) {
						price.setValue(newstr);
						return;
					}
					price.validate();
					submit.setEnabled(true);

				} catch (InvalidValueException e2) {
					NotificationUtil.show(e2.getMessage());
					price.setValidationVisible(true);
					submit.setEnabled(false);
				}
			});

			allquantity.addValueChangeListener(e -> {
				if (price != null && allquantity != null) {
					if (!price.getValue().isEmpty() && !allquantity.getValue().isEmpty()) {
						BigDecimal newtotalAmount = new BigDecimal(price.getValue())
								.multiply(new BigDecimal(allquantity.getValue()));
						String sMoney = format.format(newtotalAmount);
						totalamount.setValue(sMoney);
					}
				}
				try {
					String value = allquantity.getValue();
					String newstr = allquantity.getValue().trim().replaceAll(",", "");

					if (!value.equals(newstr)) {
						allquantity.setValue(newstr);
						return;
					}
					allquantity.validate();
					submit.setEnabled(true);

				} catch (InvalidValueException e2) {
					NotificationUtil.show(e2.getMessage());
					allquantity.setValidationVisible(true);
					submit.setEnabled(false);
				}
			});

			positive.addValueChangeListener(e -> {
				try {
					String value = positive.getValue();
					String newstr = positive.getValue().trim().replaceAll(",", "");

					if (!value.equals(newstr)) {
						positive.setValue(newstr);
						return;
					}

					positive.validate();
					submit.setEnabled(true);

				} catch (InvalidValueException e2) {
					NotificationUtil.show(e2.getMessage());
					positive.setValidationVisible(true);
					submit.setEnabled(false);
				}
			});

			negative.addValueChangeListener(e -> {
				try {
					String value = negative.getValue();
					String newstr = negative.getValue().trim().replaceAll(",", "");

					if (!value.equals(newstr)) {
						negative.setValue(newstr);
						return;
					}
					negative.validate();
					submit.setEnabled(true);

				} catch (InvalidValueException e2) {
					NotificationUtil.show(e2.getMessage());
					negative.setValidationVisible(true);
					submit.setEnabled(false);
				}
			});

			ppCalculation.addValueChangeListener(e -> {
				try {
					ppCalculation.validate();
					submit.setEnabled(true);

				} catch (InvalidValueException e2) {
					NotificationUtil.show(e2.getMessage());
					ppCalculation.setValidationVisible(true);
					submit.setEnabled(false);
				}
			});

			latestShipmentDate.addValueChangeListener(e -> {
				try {
					latestShipmentDate.validate();
					submit.setEnabled(true);

				} catch (InvalidValueException e2) {
					NotificationUtil.show(e2.getMessage());
					latestShipmentDate.setValidationVisible(true);
					submit.setEnabled(false);
				}
			});

			remove.addClickListener(new RowDeleteListener(new Integer(tableIds)));

			Object[] linesTypical = new Object[9];
			linesTypical[0] = contractRef;
			linesTypical[1] = resourceRef;
			linesTypical[2] = quantity;
			linesTypical[3] = balquantity;
			linesTypical[4] = quantityLayout;
			linesTypical[5] = price;
			linesTypical[6] = ppCalculation;
			linesTypical[7] = totalamount;
			// linesTypical[8] = latestShipmentDate;
			linesTypical[8] = remove;

			table.addItem(linesTypical, new Integer(tableIds));
			tableIds++;
		}
		table.setPageLength(table.getItemIds().size());
	}

	public void addOneRow(String resourceRef) {
		Contractresource contractResource = contractResourceService.findByResourceRef(resourceRef);
		Label LCresourceRef = new Label(resourceRef);
		Label LCcontractRef = new Label(contractResource.getContract().getContractId());
		DecimalFormat format = new DecimalFormat("#.00");
		Label quantity = new Label(format.format(contractResource.getQuantity()));
		Item stausBank = itemService.findById(ItemConstants.ITEM_LC_BANK_REJECT);
		Item stausCancel = itemService.findById(ItemConstants.ITEM_LC_BANK_Cancel);

		List<Item> status = new Vector();
		status.add(stausBank);
		status.add(stausCancel);

		BigDecimal bal = contractResource.getQuantity();
		BigDecimal used;
		if (lc != null) {
			used = lcResourceService.findTotalAmountByLCAndResourceAndLC(status, contractResource, lc);
		} else {
			used = lcResourceService.findTotalAmountByLCAndResource(status, contractResource);
		}
		if (used != null)
			bal = bal.subtract(used);
		Label balquantity = new Label(format.format(bal));

		HorizontalLayout quantityLayout = new HorizontalLayout();

		TextField allquantity = new TextField();
		quantityLayout.addComponent(allquantity);
		allquantity.setId("quantity");
		allquantity.setRequired(true);
		allquantity.setRequiredError("Quantity can not be null.");
		allquantity.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,2})?$",
				"Quantity must be a decimal up to two places precision"));

		Label plus = new Label("+");
		quantityLayout.addComponent(plus);
		quantityLayout.setComponentAlignment(plus, Alignment.MIDDLE_RIGHT);

		TextField positive = new TextField();
		quantityLayout.addComponent(positive);
		positive.setId("positive");
		positive.setWidth("50px");
		positive.setRequired(true);
		positive.setRequiredError("Quantity Positive Tolerance can not be null.");
		positive.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,2})?$",
				"Quantity Positive Tolerance must be a decimal up to two places precision"));

		Label symbol = new Label("% / -");
		quantityLayout.addComponent(symbol);
		quantityLayout.setComponentAlignment(symbol, Alignment.MIDDLE_CENTER);

		TextField negative = new TextField();
		quantityLayout.addComponent(negative);
		negative.setId("negative");
		negative.setWidth("50px");
		negative.setRequired(true);
		negative.setRequiredError("Quantity Negative Tolerance can not be null.");
		negative.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,2})?$",
				"Quantity Negative Tolerance must be a decimal up to two places precision"));

		Label percent = new Label("%");
		quantityLayout.addComponent(percent);
		quantityLayout.setComponentAlignment(percent, Alignment.MIDDLE_LEFT);

		TextField price = new TextField();
		price.setRequired(true);
		price.setRequiredError("Unit Price can not be null.");
		price.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,2})?$",
				"Unit Price must be a decimal up to two places precision"));
		price.setValue(countPrice(contractResource));

		Label totalamount = new Label();

		TextField ppCalculation = new TextField();
		ppCalculation.setRequired(true);
		ppCalculation.setRequiredError("Provisional Price Calculation can not be null.");
		ppCalculation.addValidator(
				new StringLengthValidator("Provisional Price Calculation must be 1-250 characters.", 1, 250, false));

		DateField latestShipmentDate = new DateField();
		latestShipmentDate.setRequired(true);
		latestShipmentDate.setRequiredError("Latest Shipment Date can not be null.");
		latestShipmentDate.setDateFormat("yyyy-MM-dd");

		ConfirmButton remove = new ConfirmButton(StringConstants.DELETE, StringConstants.CONFIRM_DELETE);

		price.addValueChangeListener(e -> {
			if (price != null && allquantity != null) {
				if (!price.getValue().isEmpty() && !allquantity.getValue().isEmpty()) {
					BigDecimal newtotalAmount = new BigDecimal(price.getValue())
							.multiply(new BigDecimal(allquantity.getValue()));
					String sMoney = format.format(newtotalAmount);
					totalamount.setValue(sMoney);
				}
			}

			try {
				String value = price.getValue();
				String newstr = price.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					price.setValue(newstr);
					return;
				}

				price.validate();
				submit.setEnabled(true);

			} catch (InvalidValueException e2) {
				NotificationUtil.show(e2.getMessage());
				allquantity.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		allquantity.addValueChangeListener(e -> {
			if (price != null && allquantity != null) {
				if (!price.getValue().isEmpty() && !allquantity.getValue().isEmpty()) {
					BigDecimal newtotalAmount = new BigDecimal(price.getValue())
							.multiply(new BigDecimal(allquantity.getValue()));
					String sMoney = format.format(newtotalAmount);
					totalamount.setValue(sMoney);
				}
			}
			try {
				String value = allquantity.getValue();
				String newstr = allquantity.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					allquantity.setValue(newstr);
					return;
				}

				allquantity.validate();
				submit.setEnabled(true);

			} catch (InvalidValueException e2) {
				NotificationUtil.show(e2.getMessage());
				allquantity.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		positive.addValueChangeListener(e -> {
			try {
				String value = positive.getValue();
				String newstr = positive.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					positive.setValue(newstr);
					return;
				}

				positive.validate();
				submit.setEnabled(true);

			} catch (InvalidValueException e2) {
				NotificationUtil.show(e2.getMessage());
				positive.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		negative.addValueChangeListener(e -> {
			try {
				String value = negative.getValue();
				String newstr = negative.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					negative.setValue(newstr);
					return;
				}

				negative.validate();
				submit.setEnabled(true);

			} catch (InvalidValueException e2) {
				NotificationUtil.show(e2.getMessage());
				negative.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		ppCalculation.addValueChangeListener(e -> {
			try {
				ppCalculation.validate();
				submit.setEnabled(true);

			} catch (InvalidValueException e2) {
				NotificationUtil.show(e2.getMessage());
				ppCalculation.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		latestShipmentDate.addValueChangeListener(e -> {
			try {
				latestShipmentDate.validate();
				submit.setEnabled(true);

			} catch (InvalidValueException e2) {
				NotificationUtil.show(e2.getMessage());
				latestShipmentDate.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		remove.addClickListener(new RowDeleteListener(new Integer(tableIds)));

		Object[] linesTypical = new Object[9];
		linesTypical[0] = LCcontractRef;
		linesTypical[1] = LCresourceRef;
		linesTypical[2] = quantity;
		linesTypical[3] = balquantity;
		linesTypical[4] = quantityLayout;
		linesTypical[5] = price;
		linesTypical[6] = ppCalculation;
		linesTypical[7] = totalamount;
		// linesTypical[8] = latestShipmentDate;
		linesTypical[8] = remove;

		table.addItem(linesTypical, new Integer(tableIds));
		tableIds++;

		table.setPageLength(table.getItemIds().size());

		if (contract == null) {
			contract = contractResource.getContract();
		}
	}

	public List<LcResourceMapping> getLCDetailList() {
		return LCDetailList;
	}

	public void setLCDetailList(List<LcResourceMapping> lCDetailList) {
		LCDetailList = lCDetailList;
	}

	public Table getTable() {
		return table;
	}

	public void setTable(Table table) {
		this.table = table;
	}

	public int getTableIds() {
		return tableIds;
	}

	public void setTableIds(int tableIds) {
		this.tableIds = tableIds;
	}

	public class RowDeleteListener implements Button.ClickListener {
		Object rowId;

		public RowDeleteListener(Object rowId) {
			this.rowId = rowId;
		}

		public void buttonClick(ClickEvent event) {
			table.removeItem(rowId);
		}
	}

	public Letterofcredit getLc() {
		return lc;
	}

	public void setLc(Letterofcredit lc, Contract contract) {
		this.lc = lc;
		this.contract = contract;
	}

	private String countPrice(Contractresource resourceItem) {
		DecimalFormat decimalFormat = new DecimalFormat("#########0.00");

		BigDecimal totalValue = new BigDecimal(0);
		BigDecimal priceValue = new BigDecimal(0);

		Item provisionalPriceType = new Item();
		provisionalPriceType.setId(ItemConstants.ITEM_PROVISIONAL_PRICE);
		List<ContractResourcePrice> provisionaltypicalValueList = contractresourcePriceService
				.findByContractResourceAndPriceType(resourceItem, provisionalPriceType);

		if (ObjectUtils.isEmpty(provisionaltypicalValueList))
			return "0.00";

		for (ContractResourcePrice crPrice : provisionaltypicalValueList) {
			String componentDetail = StringUtils.ObjectToString(crPrice.getComponentDetail());
			String componentName = StringUtils.ObjectToString(crPrice.getComponentName());
			String uomType = crPrice.getUomType() == null ? "" : crPrice.getUomType().getName();
			Integer precision = crPrice.getPrecision() == null ? 0 : crPrice.getPrecision();

			ContractResourcePrice contractResourcePrice = contractresourcePriceService
					.findByContractResourceAndComponentNameAndComponentDetailAndPriceType(resourceItem, componentName,
							componentDetail, provisionalPriceType);
			if (contractResourcePrice == null)
				continue;

			BigDecimal unitValue = expressionCalculateService.getPrice(contractResourcePrice, "Contract Value").getValue();

			BigDecimal price = new BigDecimal(0);
			if (unitValue != null)
				price = unitValue.setScale(precision, BigDecimal.ROUND_HALF_UP);

			BigDecimal amount = new BigDecimal(0);
			BigDecimal totalamount = new BigDecimal(0);
			BigDecimal unit = new BigDecimal(1);

			if (StringUtils.equals(uomType, "Total")) {
				amount = new BigDecimal(1);
			} else {
				PriceIndex priceIndex = priceComponentService.findByComponentCode("WMT");
				PriceIndex priceIndexDMT = priceComponentService.findByComponentCode("DMT");
				ResourceComponent resourceComponent = resourceComponentService
						.findByContractresourceAndComponentNameAndPriceComponent(
								contractResourcePrice.getContractResource(), "Contract Value", priceIndex);
				if (resourceComponent != null) {
					if (uomType.startsWith("WMT")) {
						if (resourceComponent.getValue() != null)
							amount = resourceComponent.getValue();
					}
					if (uomType.startsWith("BL WMT")) {
						if (resourceComponent.getBl() != null && resourceComponent.getBl().getWeight() != null)
							amount = resourceComponent.getBl().getWeight();
						else {
							ResourceComponent resourceContractComponent = resourceComponentService
									.findByContractresourceAndComponentNameAndPriceComponent(resourceItem,
											"Contract Value", priceIndex);
							amount = resourceContractComponent.getValue();
						}
					} else if (uomType.startsWith("BL DMT")) {
						PriceIndex unitIndex = priceComponentService.findByComponentCode("Moisture");
						
						if (resourceComponent != null && resourceComponent.getDisportDeclaration() != null
								&& resourceComponent.getBl() != null) {			
							ResourceComponent unitComponent = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent
									(resourceItem, resourceComponent.getBl() , null , unitIndex, null);
							amount = (new BigDecimal("100").subtract(unitComponent.getValue())).multiply(resourceComponent.getBl().getWeight()).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
						} else if (resourceComponent != null && resourceComponent.getBl() != null) {
							amount = resourceComponent.getBl().getWeight();
						} else {
							ResourceComponent resourceContractComponent = resourceComponentService
									.findByContractresourceAndComponentNameAndPriceComponent(resourceItem,
											"Contract Value", priceIndexDMT);
							amount = resourceContractComponent.getValue();

						}
					} else {
						PriceIndex unitIndex = priceComponentService.findByComponentCode("Moisture");
						ResourceComponent unitComponent = resourceComponentService
								.findByContractresourceAndComponentNameAndPriceComponent(
										contractResourcePrice.getContractResource(), "Contract Value", unitIndex);

						if (resourceComponent.getValue() != null)
							amount = resourceComponent.getValue();

						BigDecimal moisture = new BigDecimal(0);
						if (unitComponent.getValue() != null)
							moisture = unitComponent.getValue();

						moisture = new BigDecimal(100).subtract(moisture);
						amount = moisture.multiply(amount).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
					}
				}

				// DMTU or WMTU
				if (uomType.length() == 4) {
					PriceIndex unitIndex = priceComponentService.findByComponentCode("Fe");
					ResourceComponent unitComponent = resourceComponentService
							.findByContractresourceAndComponentNameAndPriceComponent(
									contractResourcePrice.getContractResource(), "Contract Value", unitIndex);

					if (unitComponent != null && unitComponent.getValue() != null) {
						unit = unitComponent.getValue();
					}
				}
			}

			totalamount = price.multiply(amount).multiply(unit).setScale(precision, BigDecimal.ROUND_HALF_UP);
			totalValue = totalValue.add(totalamount);
		}

		if (resourceItem.getQuantity() != null)
			priceValue = totalValue.divide(resourceItem.getQuantity(), 4, BigDecimal.ROUND_HALF_UP);

		return decimalFormat.format(priceValue);
	}
}
