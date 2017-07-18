package com.bpt.activiti.view;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractCostDetail;
import com.bpt.entity.ContractCostPriceDetail;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.PriceIndex;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.ContractCostDetailService;
import com.bpt.service.ContractCostPriceDetailService;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.PriceIndexService;
import com.bpt.ui.view.physical.Contract.BrowContractDetailWindow;
import com.bpt.ui.view.physical.Contract.PriceCenter.ViewPriceComponentDetailWindow;
import com.bpt.util.NumberUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class ComodityCostConfirmView extends CustomComponent {

	private String QuantityPeriod;
	private Label QuantityPeriodLabel;

	private String ParameterPeriod;
	private Label ParameterPeriodLabel;

	private Table pricetable;
	private BeanItemContainer<ContractCostDetail> container;
	private Table changedValueTable = new Table();

	private Label TotalPrice;

	private Button btnChain;

	private ContractCost contractCost;

	private ContractCostPriceDetailService contractCostPriceDetailService;

	private PriceIndexService priceComponentService;

	private ContractCostDetailService contractCostDetailService;
	private BLResourceMappingService blResourceMappingService;

	private ContractresourcePriceService contractresourcePriceService;

	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	private Label CostCenterLabel;
	private Label CommodityLabel;
	private Label CounterpartyLabel;
	private Label ChargeTimeLabel;
	private Label AmountLabel;
	private Label CurrencyLabel;
	private Label detailLabel;
	private Label unitPriceLabel;
	private Label quantityLabel;
	private Label paymentModeLabel;
	private Label resourceRefVal;
	private Label vesselVal;
	private Label commidityVal;

	public ComodityCostConfirmView(@Autowired ApplicationContext context) {
		super(); // Set window caption
		blResourceMappingService = context.getBean(BLResourceMappingService.class);
		priceComponentService = context.getBean(PriceIndexService.class);

		contractCostDetailService = context.getBean(ContractCostDetailService.class);

		contractCostPriceDetailService = context.getBean(ContractCostPriceDetailService.class);

		contractCostPriceDetailService = context.getBean(ContractCostPriceDetailService.class);
		contractresourcePriceService = context.getBean(ContractresourcePriceService.class);
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		Label PriceDetailLayer = new Label(StringConstants.Commodity_Cost_Detail);
		HorizontalLayout headerLayout = new HorizontalLayout();
		headerLayout.setSizeFull();
		btnChain = new Button("Contract Information");
		btnChain.addStyleName("erp-btn erp-primary");
		btnChain.setIcon(FontAwesome.CHAIN);
		headerLayout.addComponents(PriceDetailLayer, btnChain);
		headerLayout.setComponentAlignment(PriceDetailLayer, Alignment.MIDDLE_LEFT);
		headerLayout.setComponentAlignment(btnChain, Alignment.MIDDLE_RIGHT);
		mainLayout.addComponent(headerLayout);
		// 查看合同
		btnChain.addClickListener(e -> {
			BrowContractDetailWindow window = context.getBean(BrowContractDetailWindow.class);
			window.initBrowseData(contractCost.getContract());
			window.setWidth("1200px");
			UI.getCurrent().addWindow(window);
		});
		/**
		 * 显示资源号，船名，货物的布局
		 */
		GridLayout headgridLayout = new GridLayout(6, 1);
		headgridLayout.addStyleName("erp-form-view");
		headgridLayout.setWidth("100%");
		Label resourceRef = new Label(StringConstants.RESOURCE_REF + ":");
		resourceRef.addStyleName("erp-control-label erp-txt-orange erp-fb");
		resourceRefVal = new Label();
		resourceRefVal.addStyleName("erp-form-control");

		Label vessel = new Label(StringConstants.Vessel + ":");
		vessel.addStyleName("erp-control-label erp-txt-orange erp-fb");
		vesselVal = new Label();
		vesselVal.addStyleName("erp-form-control");

		Label commidity = new Label(StringConstants.COMMODITY + ":");
		commidity.addStyleName("erp-control-label erp-txt-orange erp-fb");
		commidityVal = new Label();
		commidityVal.addStyleName("erp-form-control");

		headgridLayout.addComponent(resourceRef, 0, 0);
		headgridLayout.addComponent(resourceRefVal, 1, 0);
		headgridLayout.addComponent(vessel, 2, 0);
		headgridLayout.addComponent(vesselVal, 3, 0);
		headgridLayout.addComponent(commidity, 4, 0);
		headgridLayout.addComponent(commidityVal, 5, 0);
		mainLayout.addComponent(headgridLayout);
		// 表单布局放在垂直布局中
		GridLayout gridLayout = new GridLayout(4, 5);
		gridLayout.addStyleName("erp-form-view");
		gridLayout.setSpacing(false);
		gridLayout.setWidth("100%");
		mainLayout.addComponent(gridLayout);

		Label CostCenter = new Label(StringConstants.Commodity_Ref);
		CostCenter.addStyleName("erp-control-label");
		gridLayout.addComponent(CostCenter, 0, 0);
		CostCenterLabel = new Label();
		CostCenterLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(CostCenterLabel, 1, 0);

		Label Commodity = new Label(StringConstants.Cost_Type);
		Commodity.addStyleName("erp-control-label");
		gridLayout.addComponent(Commodity, 2, 0);
		CommodityLabel = new Label();
		CommodityLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(CommodityLabel, 3, 0);

		Label Counterparty = new Label(StringConstants.COUNTER_PARTY);
		gridLayout.addComponent(Counterparty, 0, 1);
		Counterparty.addStyleName("erp-control-label");
		CounterpartyLabel = new Label();
		CounterpartyLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(CounterpartyLabel, 1, 1);

		Label ChargeTime = new Label(StringConstants.Charge_Time);
		ChargeTime.addStyleName("erp-control-label");
		gridLayout.addComponent(ChargeTime, 2, 1);
		ChargeTimeLabel = new Label();
		ChargeTimeLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(ChargeTimeLabel, 3, 1);

		Label Amount = new Label(StringConstants.AMOUNT);
		Amount.addStyleName("erp-control-label");
		gridLayout.addComponent(Amount, 0, 2);
		AmountLabel = new Label();
		AmountLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(AmountLabel, 1, 2);

		Label Currency = new Label(StringConstants.Currency);
		Currency.addStyleName("erp-control-label");
		gridLayout.addComponent(Currency, 2, 2);
		CurrencyLabel = new Label();
		CurrencyLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(CurrencyLabel, 3, 2);

		Label unitPrice = new Label("Unit Price");
		unitPrice.addStyleName("erp-control-label");
		gridLayout.addComponent(unitPrice, 0, 3);
		unitPriceLabel = new Label();
		unitPriceLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(unitPriceLabel, 1, 3);

		Label quantity = new Label("Quantity");
		quantity.addStyleName("erp-control-label");
		gridLayout.addComponent(quantity, 2, 3);
		quantityLabel = new Label();
		quantityLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(quantityLabel, 3, 3);

		Label detail = new Label("Detail");
		detail.addStyleName("erp-control-label");
		gridLayout.addComponent(detail, 0, 4);
		detailLabel = new Label();
		detailLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(detailLabel, 1, 4);

		Label paymentMode = new Label("Payment Mode");
		paymentMode.addStyleName("erp-control-label");
		gridLayout.addComponent(paymentMode, 2, 4);
		paymentModeLabel = new Label();
		paymentModeLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(paymentModeLabel, 3, 4);

		HorizontalLayout periodLayout = new HorizontalLayout();
		periodLayout.setWidth("100%");
		mainLayout.addComponent(periodLayout);

		ParameterPeriodLabel = new Label();
		ParameterPeriodLabel.addStyleName("erp-fs-14");
		periodLayout.addComponent(ParameterPeriodLabel);

		QuantityPeriodLabel = new Label();
		QuantityPeriodLabel.addStyleName("erp-fs-14");
		periodLayout.addComponent(QuantityPeriodLabel);

		pricetable = new Table();
		pricetable.setWidth("100%");
		pricetable.setCaption("Price Detail");
		pricetable.addStyleName("erp-table erp-table-striped erp-mb-10");
		pricetable.addStyleName("components-inside");

		pricetable.setColumnHeader("componentName", StringConstants.COMPONENT_NAME);
		pricetable.setColumnHeader("componentDetail", StringConstants.Formula);
		pricetable.setColumnHeader("uom", StringConstants.UOM);
		pricetable.setColumnHeader("precision", StringConstants.PRECISION);
		pricetable.setColumnHeader("calculateFormula", "Cal." + StringConstants.Formula);
		pricetable.setColumnHeader("calculateUnitValue", "Cal." + StringConstants.Unit_Value);
		pricetable.setColumnHeader("calculateTotalValue", "Cal." + StringConstants.Total_Value);
		pricetable.setColumnHeader("calculateTotalValue", "Cal." + StringConstants.Total_Value);
		pricetable.setColumnHeader("action", StringConstants.ACTION);

		container = new BeanItemContainer<ContractCostDetail>(ContractCostDetail.class);
		pricetable.setContainerDataSource(container);

		pricetable.addGeneratedColumn("componentName", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractCostDetail costDetail = (ContractCostDetail) itemId;
				if (costDetail.getComponentName() == null) {
					return null;
				}
				return new Label(costDetail.getComponentName());
			}
		});

		pricetable.addGeneratedColumn("componentDetail", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractCostDetail costDetail = (ContractCostDetail) itemId;
				if (costDetail.getComponentDetail() == null) {
					return null;
				}
				return new Label(costDetail.getComponentDetail());
			}
		});

		pricetable.addGeneratedColumn("precision", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractCostDetail costDetail = (ContractCostDetail) itemId;
				if (costDetail.getPrecision() == null) {
					return null;
				}
				return new Label(costDetail.getPrecision().toString());
			}
		});

		pricetable.addGeneratedColumn("uom", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractCostDetail costDetail = (ContractCostDetail) itemId;
				if (costDetail.getUomType() == null)
					return null;
				return new Label(costDetail.getUomType().getName());
			}
		});

		pricetable.addGeneratedColumn("calculateFormula", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractCostDetail costDetail = (ContractCostDetail) itemId;
				if (costDetail.getCalculateFormula() == null) {
					return null;
				}
				return new Label(costDetail.getCalculateFormula());
			}
		});

		pricetable.addGeneratedColumn("calculateUnitValue", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractCostDetail costDetail = (ContractCostDetail) itemId;
				return source.getItem(itemId).getItemProperty(columnId).getValue();

			}
		});

		pricetable.addGeneratedColumn("calculateTotalValue", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				DecimalFormat decimalFormat = new DecimalFormat("###,###,##0.00");
				ContractCostDetail costDetail = (ContractCostDetail) itemId;
				if (costDetail.getCalculateTotalValue() == null) {
					return null;
				}
				return new Label(decimalFormat.format(costDetail.getCalculateTotalValue()));
			}
		});

		pricetable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractCostDetail costDetail = (ContractCostDetail) itemId;

				// 先查询出资源价格
				ContractResourcePrice contractResourcePrice = contractresourcePriceService
						.findByContractResourceAndComponentNameAndComponentDetailAndPriceType(
								costDetail.getCost().getContractresource(), costDetail.getComponentName(),
								costDetail.getComponentDetail(), costDetail.getPriceType());

				if (contractResourcePrice == null)
					return null;
				String QuantityPeriod = contractCost.getQuantityPeriodName();
				
				HorizontalLayout operationLayout = new HorizontalLayout();
				Button componentDetail = new Button(StringConstants.Detail);
				componentDetail.addStyleName("link erp-txt-blue");
				operationLayout.addComponent(componentDetail);
				componentDetail.addClickListener(e -> {
					ViewPriceComponentDetailWindow viewPriceComponentDetailWindow = new ViewPriceComponentDetailWindow(
							context, false);
					viewPriceComponentDetailWindow.setWidth("1000");
					List<String> auantityPeriods = getQuantityPeriod(QuantityPeriod, contractResourcePrice.getContractResource());
					viewPriceComponentDetailWindow.initData(contractResourcePrice, ParameterPeriod, QuantityPeriod,
							auantityPeriods);
					UI.getCurrent().addWindow(viewPriceComponentDetailWindow);

				});
				return operationLayout;
			}
		});

		pricetable.setVisibleColumns("componentName", "componentDetail", "precision", "uom", "calculateFormula",
				"calculateUnitValue", "calculateTotalValue", "action");

		mainLayout.addComponent(pricetable);

		changedValueTable.setWidth("100%");
		changedValueTable.setCaption("The changed value of Price Index");

		changedValueTable.addStyleName("erp-table erp-table-striped erp-mb-10");

		changedValueTable.setColumnHeader("ComponentName", StringConstants.COMPONENT_NAME);
		changedValueTable.setColumnHeader("IndexName", StringConstants.Index_Name);
		changedValueTable.setColumnHeader("IndexValue", "Cal. Value");
		changedValueTable.setColumnHeader("ActualValue", "Actual Value");

		changedValueTable.addStyleName("components-inside");

		changedValueTable.addContainerProperty("ComponentName", Label.class, null);
		changedValueTable.addContainerProperty("IndexName", Label.class, null);
		changedValueTable.addContainerProperty("IndexValue", Label.class, null);
		changedValueTable.addContainerProperty("ActualValue", Label.class, null);

		changedValueTable.setVisibleColumns("ComponentName", "IndexName", "IndexValue", "ActualValue");

		mainLayout.addComponent(changedValueTable);

		TotalPrice = new Label();
		TotalPrice.setWidth("100%");
		TotalPrice.addStyleName("erp-txt-red erp-fs-22 txt-right");
		mainLayout.addComponent(TotalPrice);

		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setCompositionRoot(panel);
	}

	private List<String> getQuantityPeriod(String QuantityPeriod,Contractresource resource) {
		List<String> quantityPeriods = new ArrayList<>();
		if (QuantityPeriod.equals(StringConstants.ALL_BL_VALUE)) {
			List<Ladingbill> bllist = blResourceMappingService.findBLByResource(resource);
			for (Ladingbill ladingbill : bllist) {
				String propertyName = ladingbill.getBlRef() + "|Load|" + ladingbill.getLoadingPort().getName();
				quantityPeriods.add(propertyName);
			}
		} else {
			quantityPeriods.add(QuantityPeriod);
		}
		return quantityPeriods;
	}

	public void initData(ContractCost contractCost) {

		this.contractCost = contractCost;
		changedValueTable.getContainerDataSource().removeAllItems();
		DecimalFormat df = new DecimalFormat("###,###,##0.00");

		// 资源编号
		String resourceRefNo = "";
		// 船名
		String vesselName = "";
		// 货种
		String commidityName = "";
		// 资源编号-LC
		if (contractCost != null) {
			// 资源编号-Cost
			resourceRefNo = contractCost.getContractresource().getResourceRef();
			// 货 种 -Cost
			commidityName = contractCost.getContractresource().getCommodity().getShortName();
			// 船 名-Cost
			ContractShipmentEvent contractShipmentEvent = contractShipmentEventService
					.findByContractresourceAndEventName(contractCost.getContractresource(), "Vessel Nomination");
			if (contractShipmentEvent != null && contractShipmentEvent.getVessel() != null) {
				vesselName = contractShipmentEvent.getVessel().getName();
			}
		}
		resourceRefVal.setValue(resourceRefNo);
		vesselVal.setValue(vesselName);
		commidityVal.setValue(commidityName);

		if (contractCost.getContractresource() != null)
			CostCenterLabel.setValue(contractCost.getContractresource().getResourceRef());
		else if (contractCost.getContract() != null)
			CostCenterLabel.setValue(contractCost.getContract().getContractId());
		else
			CostCenterLabel.setValue("");

		if (contractCost.getCostType() != null)
			CommodityLabel.setValue(contractCost.getCostType().getName());

		else
			CommodityLabel.setValue("");

		if (contractCost.getCompany() != null)
			CounterpartyLabel.setValue(contractCost.getCompany().getCompanyName());
		else
			CounterpartyLabel.setValue("");

		if (contractCost.getDate() != null)
			ChargeTimeLabel.setValue(contractCost.getDate().toString());
		else
			ChargeTimeLabel.setValue("");

		if (contractCost.getAmount() != null)
			AmountLabel.setValue(df.format(contractCost.getAmount()));
		else
			AmountLabel.setValue("");

		if (contractCost.getCurrency() != null)
			CurrencyLabel.setValue(contractCost.getCurrency().getName());

		else
			quantityLabel.setValue("");

		if (contractCost.getUnit_price() != null)
			unitPriceLabel.setValue(df.format(contractCost.getUnit_price()));
		else
			quantityLabel.setValue("");

		if (contractCost.getQuantity() != null)
			quantityLabel.setValue(df.format(contractCost.getQuantity()));
		else
			quantityLabel.setValue("");

		if (contractCost.getDetail() != null)
			detailLabel.setValue(contractCost.getDetail());
		else
			detailLabel.setValue("");

		if (contractCost.getPaymentTerm() != null)
			paymentModeLabel.setValue(contractCost.getPaymentTerm().getName());
		else
			paymentModeLabel.setValue("");

		QuantityPeriod = contractCost.getQuantityPeriodName();
		QuantityPeriodLabel.setValue("Quantity Period:" + QuantityPeriod);

		ParameterPeriod = contractCost.getParameterPeriodName();
		ParameterPeriodLabel.setValue("Parameter Period:" + ParameterPeriod);

		List<ContractCostDetail> costDetailList = contractCostDetailService.findByCost(contractCost);

		container.removeAllItems();
		if (ObjectUtils.isEmpty(costDetailList)) {
		} else {
			container.addAll(costDetailList);

			pricetable.setPageLength(pricetable.getItemIds().size());

			int j = 0;
			for (ContractCostDetail costDetail : costDetailList) {

				String userexpression = costDetail.getComponentDetail();
				StringTokenizer st = new StringTokenizer(userexpression, "(,)+-*/");

				Vector<String> elements = new Vector<String>();
				while (st.hasMoreElements()) {
					String element = st.nextToken().trim();
					if (!element.equals("Round")) {
						Pattern pattern = Pattern.compile("^(-?\\d+)(\\.\\d+)?");
						if (!pattern.matcher(element).matches()) {
							if (!elements.contains(element) && !elements.equals("WMT") && !elements.equals("DMT")
									&& !elements.equals("Fe")) {
								elements.addElement(element);
							}
						}
					}
				}

				for (String element : elements) {
					PriceIndex priceIndex = priceComponentService.findByComponentCode(element);

					if (priceIndex == null) {
						continue;
					}

					if (priceIndex.getComponentType().getId() == ItemConstants.ITEM_COMMODITY_COMPONENT
							|| priceIndex.getComponentType().getId() == ItemConstants.ITEM_PHYSICAL_COMPONENT) {
						continue;
					}

					// 先查询出资源价格
					ContractResourcePrice contractResourcePrice = contractresourcePriceService
							.findByContractResourceAndComponentNameAndComponentDetailAndPriceType(
									costDetail.getCost().getContractresource(), costDetail.getComponentName(),
									costDetail.getComponentDetail(), costDetail.getPriceType());

					ContractCostPriceDetail contractCostPriceDetail = contractCostPriceDetailService
							.findByResourcePriceAndPriceIndex(contractResourcePrice, priceIndex);

					if (contractCostPriceDetail == null) {
						continue;
					}

					Double calValue = contractCostPriceDetail.getPriceIndexCalValue();

					Double actualValue = contractCostPriceDetail.getPriceIndexValue();

					if (calValue.equals(actualValue)) {
						continue;
					}

					Object[] linesTypical = new Object[4];

					linesTypical[0] = new Label(costDetail.getComponentName());
					linesTypical[1] = new Label(priceIndex.getComponentCode());

					linesTypical[2] = new Label(df.format(calValue));
					linesTypical[3] = new Label(df.format(actualValue));

					changedValueTable.addItem(linesTypical, new Integer(j));
					j++;
				}
			}

			changedValueTable.setPageLength(changedValueTable.getItemIds().size());
		}
	}
}
