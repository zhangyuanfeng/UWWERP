package com.bpt.ui.view.physical.Contract.Cost;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.Map.Entry;
import java.util.regex.Pattern;

import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.runtime.ProcessInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractCostDetail;
import com.bpt.entity.ContractCostPriceDetail;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.User;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.CommodityTypicalValueService;
import com.bpt.service.ContractCostDetailService;
import com.bpt.service.ContractCostPriceDetailService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.ResourceComponentService;
import com.bpt.ui.view.physical.Contract.PriceCenter.ViewPriceComponentDetailWindow;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.bpt.util.calculate.ExpressionCalculateService;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.OptionGroup;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;

import fr.expression4j.basic.MathematicalElement;

@SuppressWarnings("serial")
public class ComodityCostWindows extends Window {

	private ApplicationContext context;

	private ComboBox costTypeValue;

	private Label PriceDetailLayer;

	private OptionGroup costType;

	private ItemService itemService;

	private Table componenttable;

	private Table pricetable;
	private Table changedValueTable = new Table();

	private Label QuantityPeriodLabel;

	private Label ParameterPeriodLabel;

	private Label TotalPrice;

	private Button apply;

	private Double amount;

	private ContractresourceService contractresourceService;

	private CommodityTypicalValueService commodityTypicalValueService;

	private ContractShipmentEventService contractShipmentEventService;

	private ResourceComponentService resourceComponentService;

	private PriceIndexService priceComponentService;

	private ContractresourcePriceService contractresourcePriceService;

	private ExpressionCalculateService expressionCalculateService;

	private ContractCostService contractCostService;

	private ContractCostPriceDetailService contractCostPriceDetailService;
	
	private ContractCostDetailService contractCostDetailService;

	private BLResourceMappingService blResourceMappingService;
	@Autowired
	private RepositoryService repositoryService;

	@Autowired
	private FormService formService;

	private Label CostCenterLabel;
	private Label CommodityLabel;
	private Label CounterpartyLabel;
	private Label ChargeTimeLabel;
	private Label AmountLabel;
	private Label CurrencyLabel;
	private Label detailLabel;
	private Label paymentModeLabel;
	private Label paymentRoleLabel;

	public ComodityCostWindows(@Autowired ApplicationContext context) {
		super(); // Set window caption
		this.context = context;

		setModal(true);
		center();
		blResourceMappingService = context.getBean(BLResourceMappingService.class);
		contractresourceService = context.getBean(ContractresourceService.class);

		commodityTypicalValueService = context.getBean(CommodityTypicalValueService.class);

		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);

		priceComponentService = context.getBean(PriceIndexService.class);

		resourceComponentService = context.getBean(ResourceComponentService.class);

		contractresourcePriceService = context.getBean(ContractresourcePriceService.class);

		expressionCalculateService = context.getBean(ExpressionCalculateService.class);

		contractCostService = context.getBean(ContractCostService.class);

		contractCostDetailService = context.getBean(ContractCostDetailService.class);
		
		contractCostPriceDetailService = context.getBean(ContractCostPriceDetailService.class);

		repositoryService = context.getBean(RepositoryService.class);

		repositoryService = context.getBean(RepositoryService.class);

		formService = context.getBean(FormService.class);

		itemService = context.getBean(ItemService.class);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		PriceDetailLayer = new Label(StringConstants.Commodity_Cost_Detail);
		mainLayout.addComponent(PriceDetailLayer);
		mainLayout.setComponentAlignment(PriceDetailLayer, Alignment.BOTTOM_CENTER);

		// 表单布局放在垂直布局中
		GridLayout gridLayout = new GridLayout(4, 5);
		gridLayout.addStyleName("erp-form-view");
		gridLayout.setWidth("100%");
		gridLayout.setSpacing(false);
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

		Label detail = new Label(StringConstants.Detail);
		detail.addStyleName("erp-control-label");
		gridLayout.addComponent(detail, 0, 3);
		detailLabel = new Label();
		detailLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(detailLabel, 1, 3);

		Label paymentMode = new Label(StringConstants.Payment_Mode);
		paymentMode.addStyleName("erp-control-label");
		gridLayout.addComponent(paymentMode, 2, 3);
		paymentModeLabel = new Label();
		paymentModeLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(paymentModeLabel, 3, 3);

		Label paymentRole = new Label(StringConstants.Payment_Role);
		paymentRole.addStyleName("erp-control-label");
		gridLayout.addComponent(paymentRole, 0, 4);
		paymentRoleLabel = new Label();
		paymentRoleLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(paymentRoleLabel, 1, 4, 3, 4);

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
		pricetable.setCaption(StringConstants.Price_Detail);

		pricetable.addStyleName("erp-table erp-table-striped erp-mb-10");
		pricetable.setColumnHeader("componentName", StringConstants.COMPONENT_NAME);
		pricetable.setColumnHeader("componentDetail", StringConstants.Formula);
		pricetable.setColumnHeader("uom", StringConstants.UOM);
		pricetable.setColumnHeader("precision", StringConstants.PRECISION);
		pricetable.setColumnHeader("calculate", StringConstants.Calculate);
		pricetable.setColumnHeader("value", StringConstants.Unit_Value);
		pricetable.setColumnHeader("totalValue", StringConstants.Total_Value);
		pricetable.setColumnHeader("action", StringConstants.ACTION);
		pricetable.addStyleName("components-inside");

		pricetable.addContainerProperty("componentName", Label.class, null);
		pricetable.addContainerProperty("componentDetail", Label.class, null);
		pricetable.addContainerProperty("uom", Label.class, null);
		pricetable.addContainerProperty("precision", Label.class, null);
		pricetable.addContainerProperty("value", Label.class, null);
		pricetable.addContainerProperty("totalValue", Label.class, null);
		pricetable.addContainerProperty("calculate", Label.class, null);
		pricetable.addContainerProperty("action", Button.class, null);

		mainLayout.addComponent(pricetable);

		changedValueTable = new Table();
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

		setWidth("1000px");
		setContent(mainLayout);
	}

	private List<String> getQuantityPeriod(String QuantityPeriod, Contractresource resource) {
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
		changedValueTable.getContainerDataSource().removeAllItems();
		DecimalFormat df = new DecimalFormat("##,###.00");
		if (contractCost.getContractresource() != null)
			CostCenterLabel.setValue(contractCost.getContractresource().getResourceRef());
		else if (contractCost.getContract() != null)
			CostCenterLabel.setValue(contractCost.getContract().getContractId());
		if (contractCost.getCostType() != null)
			CommodityLabel.setValue(contractCost.getCostType().getName());
		if (contractCost.getCompany() != null)
			CounterpartyLabel.setValue(contractCost.getCompany().getCompanyName());
		if (contractCost.getDate() != null)
			ChargeTimeLabel.setValue(contractCost.getDate().toString());
		if (contractCost.getAmount() != null)
			AmountLabel.setValue(df.format(contractCost.getAmount()));
		if (contractCost.getCurrency() != null)
			CurrencyLabel.setValue(contractCost.getCurrency().getName());
		if (contractCost.getDetail() != null)
			detailLabel.setValue(contractCost.getDetail());
		if (contractCost.getPaymentTerm() != null)
			paymentModeLabel.setValue(contractCost.getPaymentTerm().getName());

		if (contractCost.getPaymentRole() != null)
			paymentRoleLabel.setValue(contractCost.getPaymentRole().getName());

		Contractresource contractResource = contractCost.getContractresource();

		String ParameterPeriod = contractCost.getParameterPeriodName();

		String QuantityPeriod = contractCost.getQuantityPeriodName();

		Item CostType = contractCost.getCostType();

		Item PriceType;

		if (CostType.getId() == ItemConstants.ITEM_Provisional_Price_Cost) {
			PriceType = itemService.findById(ItemConstants.ITEM_PROVISIONAL_PRICE);
		} else {
			PriceType = itemService.findById(ItemConstants.ITEM_FINAL_PRICE);
		}

		//这个地方可能有BUG，查询出的price跟cost对不上
		//List<ContractResourcePrice> provisionaltypicalValueList = contractresourcePriceService.findByContractResourceAndPriceType(contractResource, PriceType);
		//按照原计算过程显示
		List<ContractCostDetail> contractCostDetails = contractCostDetailService.findByCost(contractCost);

		int k = 1;

		if (contractCost.getCostType() != null
				&& (contractCost.getCostType().getId().intValue() == ItemConstants.ITEM_Provisional_Price_Cost
						|| contractCost.getCostType().getId().intValue() == ItemConstants.ITEM_Adjustment_Price_Cost
						|| contractCost.getCostType().getId().intValue() == ItemConstants.ITEM_Final_Price_Cost)) {
			QuantityPeriodLabel.setValue("Quantity Period:" + QuantityPeriod);

			ParameterPeriodLabel.setValue("Parameter Period:" + ParameterPeriod);

			if (!StringUtils.isTrimEmpty(QuantityPeriod) && !StringUtils.isTrimEmpty(ParameterPeriod)) {
				for (ContractCostDetail ContractCostDetail : contractCostDetails) {
					Object[] linesTypical = new Object[8];

					ContractResourcePrice contractResourcePrice = contractresourcePriceService.findByContractResourceAndComponentNameAndPriceType(
							contractCost.getContractresource(),ContractCostDetail.getComponentName(), ContractCostDetail.getPriceType());
					
					linesTypical[0] = new Label(ContractCostDetail.getComponentName());
					linesTypical[1] = new Label(ContractCostDetail.getComponentDetail());
					linesTypical[2] = new Label(ContractCostDetail.getUomType().getName());
					linesTypical[3] = new Label(ContractCostDetail.getPrecision().toString());
					linesTypical[4] = new Label(ContractCostDetail.getCalculateFormula());
					linesTypical[5] = new Label(df.format(ContractCostDetail.getCalculateUnitValue()));
					linesTypical[6] = new Label(df.format(ContractCostDetail.getCalculateTotalValue()));
					
					Button componentDetail = new Button(StringConstants.Detail);
					componentDetail.addStyleName("erp-txt-blue link");
					componentDetail.setEnabled(true);
					componentDetail.addClickListener(e -> {
						ViewPriceComponentDetailWindow viewPriceComponentDetailWindow = new ViewPriceComponentDetailWindow(
								context, false);
						viewPriceComponentDetailWindow.setWidth("1000");
						List<String> auantityPeriods = getQuantityPeriod(QuantityPeriod,
								contractCost.getContractresource());
						viewPriceComponentDetailWindow.initData(contractResourcePrice, ParameterPeriod, QuantityPeriod,
								auantityPeriods);
						UI.getCurrent().addWindow(viewPriceComponentDetailWindow);
					});
					linesTypical[7] = componentDetail;

					pricetable.addItem(linesTypical, new Integer(k));
					k++;

				}

				//UpdatePirce(QuantityPeriod, pricetable, contractResource, ParameterPeriod, TotalPrice, PriceType);

				pricetable.setPageLength(pricetable.getItemIds().size());

				int j = 0;
				for (ContractCostDetail contractCostDetail  : contractCostDetails) {

					String userexpression = contractCostDetail.getComponentDetail();
					StringTokenizer st = new StringTokenizer(userexpression, "(,)+-*/");
					
					ContractResourcePrice contractResourcePrice = contractresourcePriceService.findByContractResourceAndComponentNameAndPriceType(
							contractCost.getContractresource(),contractCostDetail.getComponentName(), contractCostDetail.getPriceType());
		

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

						linesTypical[0] = new Label(contractCostDetail.getComponentName());
						linesTypical[1] = new Label(priceIndex.getComponentCode());
						linesTypical[2] = new Label(NumberUtils.doubleToString(calValue));
						linesTypical[3] = new Label(NumberUtils.doubleToString(actualValue));

						changedValueTable.addItem(linesTypical, new Integer(j));
						j++;
					}
				}

				changedValueTable.setPageLength(changedValueTable.getItemIds().size());
			} else {
				pricetable.setPageLength(1);
				changedValueTable.setPageLength(1);
			}
		} else {
			pricetable.setVisible(false);
			changedValueTable.setVisible(false);
		}
	}

	private void UpdatePirce(String provisionalQuantityPeriod, Table provisionalPriceTable,
			Contractresource resourceItem, String provisionalparameterPeriod, Label provisionaltotalValueLabel,
			Item priceType) {

		Double totalValue = 0.0;

		DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");

		PriceIndex priceIndex = priceComponentService.findByComponentCode("WMT");
		// 获取选中的重量类型
		String componentName = provisionalQuantityPeriod;
		// 类型所对应的值，类型：湿吨值
		Map<String, ResourceComponent> resourceComponents = new HashMap<>();
		// All BL Value需要转换
		if (componentName.equals(StringConstants.ALL_BL_VALUE)) {
			List<String> quantityPeriods = getQuantityPeriod(provisionalQuantityPeriod, resourceItem);
			for (String quantityPeriod : quantityPeriods) {
				// 取所有提单
				if (quantityPeriod.contains("|Load|")) {
					ResourceComponent resourceComponent = resourceComponentService
							.findByContractresourceAndComponentNameAndPriceComponent(resourceItem, quantityPeriod,
									priceIndex);
					resourceComponents.put(quantityPeriod, resourceComponent);
				}
			}

		} else {
			ResourceComponent resourceComponent = resourceComponentService
					.findByContractresourceAndComponentNameAndPriceComponent(resourceItem, componentName, priceIndex);
			resourceComponents.put(componentName, resourceComponent);
		}

		// 声明总干吨、总湿吨
		BigDecimal WMTamount = new BigDecimal(0);
		BigDecimal DMTamount = new BigDecimal(0);

		PriceIndex moistureIndex = priceComponentService.findByComponentCode("Moisture");
		ResourceComponent moistureResourceComponent = resourceComponentService
				.findByContractresourceAndComponentNameAndPriceComponent(resourceItem, provisionalparameterPeriod,
						moistureIndex);

		// 计算总干吨、总湿吨
		for (Entry<String, ResourceComponent> entry : resourceComponents.entrySet()) {
			String componentNameKey = entry.getKey();
			ResourceComponent resourceComponentValue = entry.getValue();
			// 累计湿吨
			BigDecimal wmt = new BigDecimal(resourceComponentValue.getValue());
			WMTamount = WMTamount.add(wmt);

			// 根据水份计算干吨
			if (moistureResourceComponent != null) {
				BigDecimal moisture = new BigDecimal(100 - moistureResourceComponent.getValue());
				BigDecimal dmt = moisture.multiply(wmt).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
				DMTamount = DMTamount.add(dmt);
			}
		}

		for (Iterator ids = provisionalPriceTable.getItemIds().iterator(); ids.hasNext();) {
			int iid = (Integer) ids.next();

			com.vaadin.data.Item item = provisionalPriceTable.getItem(iid);

			Label ComponentDetail = (Label) (item.getItemProperty("componentDetail").getValue());
			Label ComponentName = (Label) (item.getItemProperty("componentName").getValue());
			Label value = (Label) (item.getItemProperty("value").getValue());
			Label totalvalue = (Label) (item.getItemProperty("totalValue").getValue());
			Label precision = (Label) (item.getItemProperty("precision").getValue());
			Label uom = (Label) (item.getItemProperty("uom").getValue());
			Button componentDetail = (Button) (item.getItemProperty("action").getValue());

			componentDetail.setEnabled(true);

			ContractResourcePrice contractResourcePrice = contractresourcePriceService
					.findByContractResourceAndComponentNameAndComponentDetailAndPriceType(resourceItem,
							ComponentName.getValue(), ComponentDetail.getValue(), priceType);

			Double unitvalue = expressionCalculateService.getPrice(contractResourcePrice, provisionalparameterPeriod);

			BigDecimal b = new BigDecimal(unitvalue);
			unitvalue = b.setScale(new Integer(precision.getValue()), BigDecimal.ROUND_HALF_UP).doubleValue();

			value.setValue(NumberUtils.doubleToString(unitvalue));

			Double quantity = 0.0;
			Double unit = 1.0;
			PriceIndex feIndex = priceComponentService.findByComponentCode("Fe");
			Double totalamount = 0.0;

			if (uom.getValue().toString().equals("Total")) {
				quantity = 1.0;
			} else {
				if (resourceComponents.size() > 0) {
					if (uom.getValue().toString().startsWith("WMT")) {
						for (Entry<String, ResourceComponent> entry : resourceComponents.entrySet()) {
							ResourceComponent resourceComponentValue = entry.getValue();
							// Freight 閲嶉噺濮嬬粓鍙栬娓垨鍚堝悓鍊�
							if (contractResourcePrice.getComponentName().contains("Freight")
									&& !provisionalQuantityPeriod.equals("Contract Value")) {
								quantity += resourceComponentValue.getBl().getWeight();
							} else {
								quantity += resourceComponentValue.getValue();
							}
						}
					} else {
						// 干吨情况取干吨值
						quantity = DMTamount.doubleValue();
					}
				}

				// DMTU or WMTU
				if (uom.getValue().toString().length() == 4) {
					ResourceComponent feComponent = resourceComponentService
							.findByContractresourceAndComponentNameAndPriceComponent(
									contractResourcePrice.getContractResource(), (String) provisionalparameterPeriod,
									feIndex);
					if (feComponent != null) {
						unit = feComponent.getValue();
					}
				}
			}

			totalamount = (new BigDecimal(unitvalue * quantity * unit))
					.setScale(new Integer(precision.getValue()), BigDecimal.ROUND_HALF_UP).doubleValue();
			totalValue += totalamount;
			totalvalue.setValue(decimalFormat.format(totalamount));

		}
		totalValue = (new BigDecimal(totalValue)).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
		provisionaltotalValueLabel.setValue(decimalFormat.format(totalValue));
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

}
