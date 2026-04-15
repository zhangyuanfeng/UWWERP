package com.bpt.ui.view.physical.Contract.PriceCenter;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.regex.Pattern;

import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.runtime.ProcessInstance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractCostDetail;
import com.bpt.entity.ContractCostIndexDetail;
import com.bpt.entity.ContractCostPriceDetail;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.User;
import com.bpt.service.BillLadingService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractCostDetailService;
import com.bpt.service.ContractCostIndexDetailService;
import com.bpt.service.ContractCostPriceDetailService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractService;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.ResourceComponentService;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.util.FormatUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.calculate.ExpressionCalculateService;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.server.VaadinSession;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

import fr.expression4j.basic.MathematicalElement;

import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class ApprovePriceViewWindow extends Window {

	private ComboBox costTypeValue;

	private ComboBox paymentModeValue;
	private ErpComboBox counterPartyValue;
	private Table pricetable;
	private BeanItemContainer<ContractResourcePrice> container;

	private Table changedValueTable;

	private String QuantityPeriod;
	private List<String> quantityPeriods;
	private Label QuantityPeriodLabel;

	private String ParameterPeriod;
	private Label ParameterPeriodLabel;

	private Label TotalPrice;

	private Button apply;

	private BigDecimal amount;

	private ItemService itemService;

	private ItemGroupService itemGroupService;

	private PriceIndexService priceComponentService;

	private ContractCostService contractCostService;
	
	private ContractService contractService;

	private ContractCostDetailService contractCostDetailService;

	private ContractCostPriceDetailService contractCostPriceDetailService;

	private ContractCostIndexDetailService contractCostIndexDetailService; 
	
	private BillLadingService billLadingService;

	private Ladingbill bl;

	private BigDecimal unitPrice;

	private BigDecimal unitAmount;
	
	private List<ContractCostIndexDetail> costIndexList;

	@Autowired
	private RepositoryService repositoryService;

	@Autowired
	private FormService formService;

	@Autowired
	private ResourceComponentService resourceComponentService;
	
	@Autowired
	private ExpressionCalculateService expressionCalculateService;

	private CompanyService companyService;
	
	private final Logger logger = LoggerFactory.getLogger(ApprovePriceViewWindow.class);

	public ApprovePriceViewWindow(@Autowired ApplicationContext context) {
		super(); // Set window caption
		center();

		priceComponentService = context.getBean(PriceIndexService.class);
		
		contractService = context.getBean(ContractService.class);
		
		contractCostService = context.getBean(ContractCostService.class);

		contractCostDetailService = context.getBean(ContractCostDetailService.class);

		contractCostPriceDetailService = context.getBean(ContractCostPriceDetailService.class);
		
		contractCostIndexDetailService = context.getBean(ContractCostIndexDetailService.class);

		repositoryService = context.getBean(RepositoryService.class);

		formService = context.getBean(FormService.class);

		itemService = context.getBean(ItemService.class);

		itemGroupService = context.getBean(ItemGroupService.class);

		billLadingService = context.getBean(BillLadingService.class);

		resourceComponentService = context.getBean(ResourceComponentService.class);
		
		companyService = context.getBean(CompanyService.class);
		
		expressionCalculateService = context.getBean(ExpressionCalculateService.class);
				
		costIndexList = new Vector();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		Label PriceDetailLayer = new Label(StringConstants.Commodity_Cost_Detail);
		mainLayout.addComponent(PriceDetailLayer);
		mainLayout.setComponentAlignment(PriceDetailLayer, Alignment.BOTTOM_CENTER);

		HorizontalLayout actionLayout = new HorizontalLayout();
		actionLayout.setWidth("300px");
		mainLayout.addComponent(actionLayout);

		Label newCost = new Label(StringConstants.Create_a_new);
		newCost.addStyleName("erp-form-label");

		actionLayout.addComponent(newCost);

		costTypeValue = new ComboBox();
		costTypeValue.setRequired(true);
		ItemGroup CommodityValueGroup = new ItemGroup();
		CommodityValueGroup.setId(ItemConstants.Group_COST_STAGE);
		List<Item> CommodityValueList = itemService.findByItemGroup(CommodityValueGroup);
		BeanItemContainer<Item> CommodityValueContainer = new BeanItemContainer<Item>(Item.class);
		CommodityValueContainer.addAll(CommodityValueList);
		costTypeValue.setContainerDataSource(CommodityValueContainer);
		costTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		costTypeValue.setItemCaptionPropertyId("name");
		costTypeValue.setNullSelectionAllowed(false);

		actionLayout.addComponent(costTypeValue);

		HorizontalLayout paymentModeLayout = new HorizontalLayout();
		mainLayout.addComponent(paymentModeLayout);
		paymentModeLayout.setWidth("300px");
		Label paymentMode = new Label(StringConstants.Payment_Mode);
		paymentMode.addStyleName("erp-form-label");
		paymentModeLayout.addComponent(paymentMode);

		paymentModeValue = new ComboBox();
		paymentModeValue.setRequired(true);
		ItemGroup paymentModeGroup = new ItemGroup();
		paymentModeGroup.setId(ItemConstants.GROUP_PAYMENT_TERM);
		List<Item> paymentModeList = itemService.findByItemGroup(paymentModeGroup);
		BeanItemContainer<Item> paymentModeGroupContainer = new BeanItemContainer<Item>(Item.class);
		paymentModeGroupContainer.addAll(paymentModeList);
		paymentModeValue.setContainerDataSource(paymentModeGroupContainer);
		paymentModeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		paymentModeValue.setItemCaptionPropertyId("name");
		paymentModeValue.setNullSelectionAllowed(false);
		paymentModeLayout.addComponent(paymentModeValue);

		HorizontalLayout counterPartyLayout = new HorizontalLayout();
		mainLayout.addComponent(counterPartyLayout);
		counterPartyLayout.setWidth("300px");

		Label counterPartyLabel = new Label(StringConstants.COUNTER_PARTY);
		counterPartyLabel.addStyleName("erp-form-label");
		counterPartyLayout.addComponent(counterPartyLabel);

		counterPartyValue = new ErpComboBox();
		counterPartyValue.setRequired(true);
		List<Company> counterPartyList = companyService.findActiveExcludeChinese();
		BeanItemContainer<Company> counterPartyContainer = new BeanItemContainer<Company>(Company.class);
		counterPartyContainer.addAll(counterPartyList);
		counterPartyValue.setContainerDataSource(counterPartyContainer);
		counterPartyValue.setNullSelectionAllowed(false);
		counterPartyLayout.addComponent(counterPartyValue);

		ParameterPeriodLabel = new Label();

		ParameterPeriodLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");

		QuantityPeriodLabel = new Label();

		QuantityPeriodLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");

		mainLayout.addComponent(QuantityPeriodLabel);

		mainLayout.addComponent(ParameterPeriodLabel);

		pricetable = new Table();
		pricetable.setWidth("100%");
		pricetable.setCaption(StringConstants.Price_Detail);

		pricetable.addStyleName("erp-table erp-table-striped erp-mb-10");
		pricetable.addStyleName("components-inside");

		pricetable.setColumnHeader("componentName", StringConstants.COMPONENT_NAME);
		pricetable.setColumnHeader("componentDetail", StringConstants.Formula);
		pricetable.setColumnHeader("uom", StringConstants.UOM);
		pricetable.setColumnHeader("precision", StringConstants.PRECISION);
		pricetable.setColumnHeader("value", "Cal." + StringConstants.Unit_Value);
		pricetable.setColumnHeader("totalValue", "Cal." + StringConstants.Total_Value);
		pricetable.setColumnHeader("action", StringConstants.ACTION);

		container = new BeanItemContainer<ContractResourcePrice>(ContractResourcePrice.class);
		pricetable.setContainerDataSource(container);

		pricetable.addGeneratedColumn("componentName", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractResourcePrice contractResourcePrice = (ContractResourcePrice) itemId;
				if (contractResourcePrice.getComponentName() == null) {
					return null;
				}
				return new Label(contractResourcePrice.getComponentName());
			}
		});

		pricetable.addGeneratedColumn("componentDetail", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractResourcePrice contractResourcePrice = (ContractResourcePrice) itemId;
				if (contractResourcePrice.getComponentDetail() == null) {
					return null;
				}
				return new Label(contractResourcePrice.getComponentDetail());
			}
		});

		pricetable.addGeneratedColumn("precision", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractResourcePrice contractResourcePrice = (ContractResourcePrice) itemId;
				if (contractResourcePrice.getPrecision() == null) {
					return null;
				}
				return new Label(contractResourcePrice.getPrecision().toString());
			}
		});

		pricetable.addGeneratedColumn("uom", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractResourcePrice contractResourcePrice = (ContractResourcePrice) itemId;
				if (contractResourcePrice.getUomType() == null)
					return null;
				return new Label(contractResourcePrice.getUomType().getName());
			}
		});

		pricetable.addGeneratedColumn("value", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractResourcePrice contractResourcePrice = (ContractResourcePrice) itemId;
				if (contractResourcePrice.getValue() == null) {
					return null;
				}

				BigDecimal price = contractResourcePrice.getValue().setScale(contractResourcePrice.getPrecision(),
						BigDecimal.ROUND_HALF_UP);
				return new Label(price.toString());
			}
		});

		pricetable.addGeneratedColumn("totalValue", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");
				ContractResourcePrice contractResourcePrice = (ContractResourcePrice) itemId;
				if (contractResourcePrice.getTotalValue() == null) {
					return null;
				}

				return new Label(decimalFormat.format(contractResourcePrice.getTotalValue()));
			}
		});

		pricetable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractResourcePrice contractResourcePrice = (ContractResourcePrice) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				Button componentDetail = new Button(StringConstants.Detail);
				operationLayout.addComponent(componentDetail);
				componentDetail.addClickListener(e -> {
					ViewPriceComponentDetailWindow viewPriceComponentDetailWindow = new ViewPriceComponentDetailWindow(
							context, false);
					viewPriceComponentDetailWindow.setWidth("1000");
					viewPriceComponentDetailWindow.initData(contractResourcePrice, ParameterPeriod, QuantityPeriod,
							quantityPeriods);
					UI.getCurrent().addWindow(viewPriceComponentDetailWindow);

				});
				return operationLayout;
			}
		});

		pricetable.setVisibleColumns("componentName", "componentDetail", "precision", "uom", "value", "totalValue",
				"action");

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
		mainLayout.addComponent(TotalPrice);

		apply = new Button(StringConstants.Apply);
		apply.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(apply);
		mainLayout.setComponentAlignment(apply, Alignment.MIDDLE_CENTER);

		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);
	}

	public void initData(Contractresource contractResource, String ParameterPeriod, String QuantityPeriod,
			List<ContractResourcePrice> typicalValueList, BigDecimal unitPrice, BigDecimal unitAmount,
			List<String> quantityPeriods,String type) {
		counterPartyValue.setValue(contractResource.getContract().getInvoiceCounterpartyId());

		this.QuantityPeriod = QuantityPeriod;
		this.quantityPeriods = quantityPeriods;
		QuantityPeriodLabel.setValue("Quantity Period:" + QuantityPeriod);
		changedValueTable.getContainerDataSource().removeAllItems();
		this.ParameterPeriod = ParameterPeriod;
		ParameterPeriodLabel.setValue("Parameter Period:" + ParameterPeriod);
		
		if(type.equalsIgnoreCase("freight")) {
			costTypeValue.setValue(ItemEnum.getInstance().ITEM_COSTSTAGE_FRE.getItem());
			costTypeValue.setEnabled(false);
		}

		this.unitPrice = unitPrice;
		this.unitAmount = unitAmount;
		container.removeAllItems();
		if (ObjectUtils.isEmpty(typicalValueList)) {
			apply.setEnabled(false);
		} else {
			container.addAll(typicalValueList);

			pricetable.setPageLength(pricetable.getItemIds().size());

			int j = 0;
			amount = new BigDecimal("0");
			for (ContractResourcePrice typicalValue : typicalValueList) {

				amount = amount.add(typicalValue.getTotalValue());

				String userexpression = typicalValue.getComponentDetail();
				StringTokenizer st = new StringTokenizer(userexpression, "(,)+-*/");

				Vector<String> elements = new Vector<String>();
				while (st.hasMoreElements()) {
					String element = st.nextToken().trim();
					if (!element.equals("Round")) {
						Pattern pattern = Pattern.compile("^(-?\\d+)(\\.\\d+)?");
						if (!pattern.matcher(element).matches()) {
							if (!elements.contains(element) && !elements.equals("WMT") && !elements.equals("DMT")
									&& !elements.equals("Fe")&& !elements.equals("FE")) {
								elements.addElement(element);
							}
						}
					}
				}
				
				PriceIndex priceIndexWMT = priceComponentService.findByComponentCode("WMT");
	
				ContractCostIndexDetail costIndexWMT = new ContractCostIndexDetail();
				
				costIndexWMT.setResourcePrice(typicalValue);
				
				costIndexWMT.setPriceIndex(priceIndexWMT);
				
				MathematicalElement indexValue =  expressionCalculateService.getValue(typicalValue, QuantityPeriod, "WMT");
				
				costIndexWMT.setPriceIndexValue(new BigDecimal(indexValue.getRealValue()));
				
				costIndexList.add(costIndexWMT);
				
				PriceIndex priceIndexDMT = priceComponentService.findByComponentCode("DMT");
				
				ContractCostIndexDetail costIndexDMT = new ContractCostIndexDetail();
				
				costIndexDMT.setResourcePrice(typicalValue);
				
				costIndexDMT.setPriceIndex(priceIndexDMT);
				
				indexValue =  expressionCalculateService.getValue(typicalValue, QuantityPeriod, "DMT");
				
				costIndexDMT.setPriceIndexValue(new BigDecimal(indexValue.getRealValue()));
				
				costIndexList.add(costIndexDMT);
				
				PriceIndex priceIndexFe = priceComponentService.findByComponentCode("Fe");
				
				ContractCostIndexDetail costIndexFe = new ContractCostIndexDetail();
				
				costIndexFe.setResourcePrice(typicalValue);
				
				costIndexFe.setPriceIndex(priceIndexFe);
				
				indexValue =  expressionCalculateService.getValue(typicalValue, ParameterPeriod, "Fe");
				
				costIndexFe.setPriceIndexValue(new BigDecimal(indexValue.getRealValue()));
				
				costIndexList.add(costIndexFe);
				

				for (String element : elements) {
					
					PriceIndex priceIndex = priceComponentService.findByComponentCode(element);

					if (priceIndex == null) {
						continue;
					}
					
					ContractCostIndexDetail costIndex = new ContractCostIndexDetail();
					
					costIndex.setResourcePrice(typicalValue);
					costIndex.setPriceIndex(priceIndex);
					
					indexValue =  expressionCalculateService.getValue(typicalValue, ParameterPeriod, element);
					
					BigDecimal calValue = expressionCalculateService.getCostPriceDetailValue(typicalValue, element);
					
					if(priceIndex.getPrecision() == null) {
						priceIndex.setPrecision(0);
					}
					
					if(calValue!=null&&indexValue!=null&& indexValue.getRealValue()!= 0
							&&calValue.setScale(priceIndex.getPrecision(), BigDecimal.ROUND_HALF_UP).compareTo(new BigDecimal(indexValue.getRealValue()).setScale(priceIndex.getPrecision(), BigDecimal.ROUND_HALF_UP)) !=0 ) {
						if(element.equalsIgnoreCase("C5")){
								costIndex.setPriceIndexValue(calValue);
						}else {
							apply.setEnabled(false);
							NotificationUtil.errorRedCenter("Cannot Change Index Value Except C5!!");
						}
						
					}else {
						costIndex.setPriceIndexValue(new BigDecimal(indexValue.getRealValue()));
						calValue = new BigDecimal(indexValue.getRealValue());
						continue;
					}
									
					costIndexList.add(costIndex);		
					
					if (priceIndex.getComponentType().getId() == ItemConstants.ITEM_COMMODITY_COMPONENT
							|| priceIndex.getComponentType().getId() == ItemConstants.ITEM_PHYSICAL_COMPONENT) {
						continue;
					}


					Object[] linesTypical = new Object[4];

					linesTypical[0] = new Label(typicalValue.getComponentName());
					linesTypical[1] = new Label(priceIndex.getComponentCode());
					linesTypical[2] = new Label(calValue.toString());
					linesTypical[3] = new Label((new BigDecimal(indexValue.getRealValue())).setScale(priceIndex.getPrecision(), BigDecimal.ROUND_HALF_UP).toString());

					changedValueTable.addItem(linesTypical, new Integer(j));
					j++;
				}
			}
			
			amount = amount.setScale(2, BigDecimal.ROUND_HALF_UP);
			TotalPrice.setValue("Total Price :" + FormatUtil.formatBigDecimal(amount));

			changedValueTable.setPageLength(changedValueTable.getItemIds().size());
		}

		apply.addClickListener(e -> {

			if (costTypeValue.getValue() == null) {
				NotificationUtil.errorrYellowCenter("Please select a cost");
				return;
			}
			if (paymentModeValue.getValue() == null) {
				NotificationUtil.errorrYellowCenter("Please select a Payment Mode");
				return;
			}

			if (counterPartyValue.getValue() == null) {
				NotificationUtil.errorrYellowCenter("Please select the CounterParty");
				return;
			}

			ContractCost contractCost = new ContractCost();
			contractCost.setContract(contractResource.getContract());

			Item costStage = (Item) costTypeValue.getValue();
			contractCost.setCostStage(costStage);

			if (costStage.getId().intValue() == ItemConstants.ITEM_COSTSTAGE_Provisional) {
				Item costType = itemService.findById(ItemConstants.ITEM_Provisional_Price_Cost);
				contractCost.setCostType(costType);
			} else if (costStage.getId().intValue() == ItemConstants.ITEM_COSTSTAGE_2ndProvisional) {
				Item costType = itemService.findById(ItemConstants.ITEM_2ndProvisional_Price_Cost);
				contractCost.setCostType(costType);
			} else if (costStage.getId().intValue() == ItemConstants.ITEM_COSTSTAGE_Advance) {
				Item costType = itemService.findById(ItemConstants.ITEM_Advance_Price_Cost);
				contractCost.setCostType(costType);
			} else if (costStage.getId().intValue() == ItemConstants.ITEM_COSTSTAGE_Adjustment) {
				Item costType = itemService.findById(ItemConstants.ITEM_Adjustment_Price_Cost);
				contractCost.setCostType(costType);
			} else if (costStage.getId().intValue() == ItemConstants.ITEM_COSTSTAGE_Final) {
				Item costType = itemService.findById(ItemConstants.ITEM_Final_Price_Cost);
				contractCost.setCostType(costType);
			} else if (costStage.getId().intValue() == ItemConstants.ITEM_COSTSTAGE_Other) {
				Item costType = itemService.findByItemGroupAndName(
				itemGroupService.findById(ItemConstants.GROUP_COMODITY_COST_TYPE), StringConstants.Others_Cost);
				contractCost.setCostType(costType);
			} else if (costStage.getId().intValue() == ItemEnum.getInstance().ITEM_COSTSTAGE_FRE.getId()) {
				Item costType = ItemEnum.getInstance().OTHER_COST_TYPE_FREIGHT.getItem();
				contractCost.setCostType(costType);
			} else if (costStage.getId().intValue() == ItemEnum.getInstance().ITEM_COSTSTAGE_COMM.getId()) {
				Item costType = ItemEnum.getInstance().OTHER_COST_TYPE_COMMISSION_FEE.getItem();
				contractCost.setCostType(costType);
			}


			contractCost.setQuantityPeriodName(QuantityPeriod);
			contractCost.setParameterPeriodName(ParameterPeriod);

			// 暂且对PA类型的不做控制
			if (contractCost.getCostStage().getId()
					.intValue() != ItemEnum.getInstance().CONTRACT_COST_STAGE_PRICE_ADJUSTMENT.getId()) {
				ContractCost costTemp = contractCostService
						.findByContractresourceAndCostTypeAndQuantityPeriodAndParameterPeriod(contractResource,
								contractCost.getCostType(), QuantityPeriod, ParameterPeriod);

				if (costTemp != null) {
					NotificationUtil.errorrYellowCenter("The same type of Cost already exists.");
					return;
				}
			}

			contractCost.setQuantityPeriodName(QuantityPeriod);
			contractCost.setParameterPeriodName(ParameterPeriod);

			contractCost.setCompany((Company) counterPartyValue.getValue());
			contractCost.setDate(new Date());
			// 产生金额
			contractCost.setAmount(amount);
			contractCost.setCurrency(contractResource.getCurrency());
			contractCost.setContractresource(contractResource);
			contractCost.setDetail(contractCost.getCostType().getName() + " base on " + QuantityPeriod
					+ " quantity and " + ParameterPeriod + " parameter");

			contractCost.setCreateBy(getCurrentUser());
			contractCost.setCreateTime(new Date());
			contractCost.setUpdateBy(getCurrentUser());
			contractCost.setUpdateTime(new Date());

			contractCost.setUnit_price(unitPrice);
			BigDecimal quantity = new BigDecimal(0);
			if (unitPrice.compareTo(new BigDecimal(0)) != 0) {
				quantity = amount.divide(unitPrice, 3, BigDecimal.ROUND_HALF_UP);
			}
			contractCost.setQuantity(quantity);

			contractCost.setPaymentTerm((Item) paymentModeValue.getValue());

			if (contractResource.getContract().getRoleId().getId() == ItemConstants.ITEM_BUYER) {
				Item AP = new Item();
				AP.setId(ItemConstants.ITEM_COST_AP);
				contractCost.setPaymentRole(AP);
			} else {
				Item AR = new Item();
				AR.setId(ItemConstants.ITEM_COST_AR);
				contractCost.setPaymentRole(AR);
			}

			String[] str_blRef = QuantityPeriod.split("\\|");
			if (str_blRef.length > 0) {
				String blRef = str_blRef[0];
				logger.debug("blRef:" + blRef);
				bl = billLadingService.findByResourceAndBlRef(contractResource, blRef);
				contractCost.setBl(bl);
			}

			contractCost.setQuantityPeriodName(QuantityPeriod);
			contractCost.setParameterPeriodName(ParameterPeriod);

			Item status = itemService.findById(ItemConstants.ITEM_COST_CONFIRM);
			contractCost.setStatus(status);

			contractCost = contractCostService.save(contractCost);

			for(ContractCostIndexDetail costIndex : costIndexList) {
				costIndex.setContractCost(contractCost);
				
				contractCostIndexDetailService.save(costIndex);
			}
			
			
			List<ContractCostDetail> detailList = new ArrayList<ContractCostDetail>();
			for (ContractResourcePrice contractResourcePrice : typicalValueList) {
				ContractCostDetail detail = new ContractCostDetail();
				detail.setCost(contractCost);
				detail.setPriceType(contractResourcePrice.getPriceType());
				detail.setUomType(contractResourcePrice.getUomType());
				detail.setPrecision(contractResourcePrice.getPrecision());
				detail.setComponentName(contractResourcePrice.getComponentName());
				detail.setComponentDetail(contractResourcePrice.getComponentDetail());
				detail.setCalculateFormula(contractResourcePrice.getCalculateExpress());
				detail.setCalculateUnitValue(contractResourcePrice.getValue());
				detail.setCalculateTotalValue(contractResourcePrice.getTotalValue());
				detailList.add(detail);
			}

			contractCostDetailService.save(detailList);
			
			//Reopen Close Contract
			if(contractResource.getContract().getStatusId().getId()==ItemConstants.CONTRACT_STATUS_ContractClose) {
				Contract contract = contractResource.getContract();
				ContractStatus deliverstatus = new ContractStatus();
				deliverstatus.setId(ItemConstants.CONTRACT_STATUS_ContractFulfill);
				contract.setStatusId(deliverstatus);
				
				contract.setUpdateTime(new Date());
				contract.setUpdateBy(getCurrentUser());
				
				contractService.save(contract);
			}

//			ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
//					.processDefinitionKey("ComodityCostConfirm").latestVersion().singleResult();
//
//			Map<String, String> variables = new HashMap<String, String>();
//			variables.put("costCenter", contractResource.getContract().getCostCenter().getCostCenterCode());
//			variables.put("eventType", "ComodityCost");
//			variables.put("eventAction", "Submit");
//			variables.put("eventUser", getCurrentUser().getUserid());
//			variables.put("eventUser", getCurrentUser().getUserid());
//			variables.put("eventId", new Integer(contractCost.getId()).toString());
//
//			ProcessInstance processInstance = formService.submitStartFormData(processDefintition.getId(), variables);

			close();
//			ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
//			view.setSelectedTab(view.getContractCostView());
		});
	}

	// 得到ContractCost中quantity的值
	private ResourceComponent getQuantity(Contractresource contractresource, String QuantityPeriod,
			PriceIndex priceIndexWMT) {
		ResourceComponent resourceComponent = resourceComponentService
				.findByContractresourceAndComponentNameAndPriceComponent(contractresource, QuantityPeriod,
						priceIndexWMT);

		return resourceComponent;
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

}
