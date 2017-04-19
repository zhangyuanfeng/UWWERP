package com.bpt.ui.view.physical.Contract.PriceCenter;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.entity.User;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.LCResourceService;
import com.bpt.service.PriceComponentService;
import com.bpt.service.ResourceComponentService;
import com.bpt.service.ResourcePriceQPService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.bpt.util.calculate.ExpressionCalculateService;
import com.constant.ItemConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.Window.CloseEvent;
import com.vaadin.ui.Window.CloseListener;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class ContractPriceCenterView extends CustomComponent {

	private ApplicationContext context;

	private Contract contract;

	private ContractresourceService contractresourceService;

	private ContractShipmentEventService contractShipmentEventService;

	private ResourceComponentService resourceComponentService;

	private PriceComponentService priceComponentService;

	private ContractresourcePriceService contractresourcePriceService;

	private ExpressionCalculateService expressionCalculateService;

	private BLResourceMappingService blResourceMappingService;

	private ItemService itemService;

	private LCResourceService lcResourceService;

	private ResourcePriceQPService resourcePriceQPService;

	// 主布局
	private VerticalLayout mainLayout;

	public ContractPriceCenterView(@Autowired ApplicationContext context) {
		this.context = context;
		contract = new Contract();

		contractresourceService = context.getBean(ContractresourceService.class);

		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);

		priceComponentService = context.getBean(PriceComponentService.class);

		resourceComponentService = context.getBean(ResourceComponentService.class);

		contractresourcePriceService = context.getBean(ContractresourcePriceService.class);

		expressionCalculateService = context.getBean(ExpressionCalculateService.class);

		blResourceMappingService = context.getBean(BLResourceMappingService.class);

		itemService = context.getBean(ItemService.class);

		lcResourceService = context.getBean(LCResourceService.class);

		resourcePriceQPService = context.getBean(ResourcePriceQPService.class);

		setCaption("Price Center");
		setSizeFull();

		// 主布局
		mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block erp-gridLayout v-scrollable erp-componentAutoHeight");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);
	}

	@SuppressWarnings("unchecked")
	public void initDate(Contract contract) {

		DecimalFormat df = new DecimalFormat("#.000");

		this.contract = contract;

		mainLayout.removeAllComponents();

		// 1.根据合同查询出所有资源
		List<Contractresource> resourceList = contractresourceService.findByContract(contract);

		Item contractEvent = new Item();
		contractEvent.setId(ItemConstants.ITEM_CONTRACT);

		ContractShipmentEvent contractShipEvent = contractShipmentEventService.findByContractAndEventId(contract,
				contractEvent);

		// -----------------------显示所有资源的提单以及LC的汇总-----------------------
		ERPPanel forcastpanel = new ERPPanel();
		forcastpanel.setHeight("");
		forcastpanel.setPanelHeight("200");

		forcastpanel.setHeader("B/L Price Forecast");
		mainLayout.addComponent(forcastpanel);

		// 表格
		Table forecasPriceTable = new Table();
		forcastpanel.addBodyContent(forecasPriceTable);
		forecasPriceTable.addStyleName("erp-table erp-table-striped erp-mb-10");
		forecasPriceTable.setColumnHeader("blRef", "B/L No");
		forecasPriceTable.setColumnHeader("resource", "Resource Id");
		forecasPriceTable.setColumnHeader("proUnit", "Provisional Unit");
		forecasPriceTable.setColumnHeader("proTotal", "Provisional Total");
		forecasPriceTable.setColumnHeader("finalUnit", "Final Unit");
		forecasPriceTable.setColumnHeader("finalTotal", "Final Total");
		forecasPriceTable.setColumnHeader("MTDUnit", "MTD Unit");
		forecasPriceTable.setColumnHeader("MTDTotal", "MTD Total");

		forecasPriceTable.addStyleName("components-inside");

		forecasPriceTable.addContainerProperty("blRef", Label.class, null);
		forecasPriceTable.addContainerProperty("resource", Label.class, null);
		forecasPriceTable.addContainerProperty("proUnit", Label.class, null);
		forecasPriceTable.addContainerProperty("proTotal", Label.class, null);
		forecasPriceTable.addContainerProperty("finalUnit", Label.class, null);
		forecasPriceTable.addContainerProperty("finalTotal", Label.class, null);
		forecasPriceTable.addContainerProperty("MTDUnit", Label.class, null);
		forecasPriceTable.addContainerProperty("MTDTotal", Label.class, null);

		// 查询所有该合同下LC
		List<Letterofcredit> lclist = lcResourceService.findIssuedLCByContract(contract);

		// lc总金额
		Double lcAmount = 0D;
		// lc最大金额，根据浮动比来计算的
		Double lcMaxAmount = 0D;

		// 计算所有LC的最大值
		for (Letterofcredit lc : lclist) {
			lcAmount = lcAmount + lc.getLcAmount();
			lcMaxAmount = lcMaxAmount + lc.getLcAmount() * (100 + lc.getPositiveTolerance()) / 100;
		}

		DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");

		Label LCAmountLabel = new Label("Total LC Amount: " + decimalFormat.format(lcAmount));
		Label LCMaxAmountLabel = new Label("Total LC Max Amount: " + decimalFormat.format(lcMaxAmount));

		mainLayout.addComponent(LCAmountLabel);
		mainLayout.addComponent(LCMaxAmountLabel);

		int blindex = 0;

		forecasPriceTable.removeAllItems();

		// 查询所有资源的提单
		for (Contractresource resourceItem : resourceList) {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");

			// 所有Component的QP区间,最后的时间
			Date lastDate = resourcePriceQPService.findByContractResource(resourceItem);

			String date = sdf.format(new Date());

			boolean later = false;
			if (lastDate != null && date.compareTo(sdf.format(lastDate)) > 0)
				later = true;

			// 查询所有提单
			List<Ladingbill> blList = blResourceMappingService.findBLByResource(resourceItem);

			for (Ladingbill bl : blList) {
				Object[] linesTypical = new Object[8];
				linesTypical[0] = new Label(bl.getBlRef());
				linesTypical[1] = new Label(resourceItem.getResourceRef());

				List<ResourceComponent> ComponentNamelist = resourceComponentService
						.findByContractresourceAndEventAndBlAndDisportDeclaration(resourceItem, null, bl, null);

				Label totalValue = new Label("0");
				Label priceValue = new Label("0");

				if (ComponentNamelist.size() >= 3) {
					countPrice(resourceItem, ComponentNamelist.get(0).getComponentName(), totalValue, priceValue,
							ItemConstants.ITEM_PROVISIONAL_PRICE);
				} else {
					countPrice(resourceItem, "Contract Value", totalValue, priceValue,
							ItemConstants.ITEM_PROVISIONAL_PRICE);
				}
				linesTypical[2] = priceValue;
				linesTypical[3] = totalValue;

				Item actualResult = itemService.findById(ItemConstants.ITEM_ACTUAL_RESULTS);

				List<ContractShipmentEvent> resulteventList = contractShipmentEventService
						.findByContractresourceAndEventId(resourceItem, actualResult);

				Label MTDpriceValue = new Label("0");
				Label MTDtotalValue = new Label("0");

				if (resulteventList.size() > 0) {
					List<ResourceComponent> resultlist = resourceComponentService
							.findByContractresourceAndEventAndBlAndDisportDeclaration(resourceItem,
									resulteventList.get(0), bl, null);
					if (resultlist.size() >= 3) {
						countPrice(resourceItem, resultlist.get(0).getComponentName(), MTDtotalValue, MTDpriceValue,
								ItemConstants.ITEM_FINAL_PRICE);
					} else {
						List<ResourceComponent> bllist = resourceComponentService
								.findByContractresourceAndEventAndBlAndDisportDeclaration(resourceItem, null, bl, null);
						if (bllist.size() >= 3) {
							countPrice(resourceItem, bllist.get(0).getComponentName(), MTDtotalValue, MTDpriceValue,
									ItemConstants.ITEM_FINAL_PRICE);
						} else {
							countPrice(resourceItem, "Contract Value", MTDtotalValue, MTDpriceValue,
									ItemConstants.ITEM_FINAL_PRICE);
						}
					}
				} else {
					List<ResourceComponent> bllist = resourceComponentService
							.findByContractresourceAndEventAndBlAndDisportDeclaration(resourceItem, null, bl, null);
					if (bllist.size() >= 3) {
						countPrice(resourceItem, bllist.get(0).getComponentName(), MTDtotalValue, MTDpriceValue,
								ItemConstants.ITEM_FINAL_PRICE);
					} else {
						countPrice(resourceItem, "Contract Value", MTDtotalValue, MTDpriceValue,
								ItemConstants.ITEM_FINAL_PRICE);
					}
				}

				linesTypical[6] = MTDpriceValue;
				linesTypical[7] = MTDtotalValue;

				String currency = resourceItem.getCurrency() == null ? "" : resourceItem.getCurrency().getName();
				String priceUint = resourceItem.getPriceUint() == null ? "" : "/" + resourceItem.getPriceUint().getName();

				// 如果当前日期晚于QP最后的时间，FinalUnit和FinalTotal的值跟MTD一样，否者FinalUnit和FinalTotal的值为0
				Label finalpriceValue = new Label(currency + " 0.00" + priceUint);
				Label finaltotalValue = new Label(currency + " 0.00");

				if (later) {
					finalpriceValue.setValue(MTDpriceValue.getValue());
					finaltotalValue.setValue(MTDtotalValue.getValue());
				}

				linesTypical[4] = finalpriceValue;
				linesTypical[5] = finaltotalValue;

				forecasPriceTable.addItem(linesTypical, new Integer(blindex));
				blindex++;
			}
			// ----------------------

			/*--------------------------------------------------------------------------------*/
			// 自定义容器
			ERPPanel panel = new ERPPanel();
			panel.setHeight("");
			panel.setPanelHeight("200");

			panel.setHeader("Commodity:" + resourceItem.getResourceRef());
			mainLayout.addComponent(panel);

			List<String> ComponentNamelist = resourceComponentService
					.QueryDistinctComponetNameByContractresource(resourceItem);
			// 选择
			CssLayout pppLayout = new CssLayout();
			pppLayout.addStyleName("erp-form-group erp-mb-0");
			ComboBox provisionalQuantityPeriod = new ComboBox("Choose Quantity Period: ");
			pppLayout.addComponent(provisionalQuantityPeriod);
			ComboBox provisionalparameterPeriod = new ComboBox("Choose Parameter Period: ");
			for (String name : ComponentNamelist) {
				provisionalQuantityPeriod.addItem(name);
				provisionalparameterPeriod.addItem(name);
			}

			pppLayout.addComponent(provisionalparameterPeriod);
			panel.addHeaderComponents(pppLayout);

			// 首款价格
			Label provisionalPrice = new Label("Provisional Price");
			panel.addBodyContent(provisionalPrice);

			// 表格
			Table provisionalPriceTable = new Table();
			provisionalPriceTable.setWidth("100%");
			panel.addBodyContent(provisionalPriceTable);
			provisionalPriceTable.addStyleName("erp-table erp-table-striped erp-mb-10");
			provisionalPriceTable.setColumnHeader("componentName", "Component Name");
			provisionalPriceTable.setColumnHeader("componentDetail", "Formula");
			provisionalPriceTable.setColumnHeader("uom", "UOM");
			provisionalPriceTable.setColumnHeader("precision", "Precision");
			provisionalPriceTable.setColumnHeader("value", "Unit Value");
			provisionalPriceTable.setColumnHeader("totalValue", "Total Value");
			provisionalPriceTable.setColumnHeader("action", "Action");
			provisionalPriceTable.setColumnWidth("action", 100); // 设置操作栏宽度

			provisionalPriceTable.addStyleName("components-inside");

			provisionalPriceTable.addContainerProperty("componentName", Label.class, null);
			provisionalPriceTable.addContainerProperty("componentDetail", Label.class, null);
			provisionalPriceTable.addContainerProperty("uom", Label.class, null);
			provisionalPriceTable.addContainerProperty("precision", Label.class, null);
			provisionalPriceTable.addContainerProperty("value", Label.class, null);
			provisionalPriceTable.addContainerProperty("totalValue", Label.class, null);
			provisionalPriceTable.addContainerProperty("action", Button.class, null);

			Item provisionalPriceType = new Item();
			provisionalPriceType.setId(ItemConstants.ITEM_PROVISIONAL_PRICE);
			List<ContractResourcePrice> provisionaltypicalValueList = contractresourcePriceService
					.findByContractResourceAndPriceType(resourceItem, provisionalPriceType);
			provisionalPriceTable.setPageLength(provisionalPriceTable.getItemIds().size());

			DecimalFormat decimalFormat1 = new DecimalFormat("#,##0.00");

			int j = 1;

			for (ContractResourcePrice typicalValue : provisionaltypicalValueList) {
				Object[] linesTypical = new Object[7];

				linesTypical[0] = new Label(typicalValue.getComponentName());
				linesTypical[1] = new Label(typicalValue.getComponentDetail());
				linesTypical[2] = new Label(
						typicalValue.getUomType() != null ? typicalValue.getUomType().getName() : null);
				linesTypical[3] = new Label(
						typicalValue.getPrecision() != null ? typicalValue.getPrecision().toString() : null);
				linesTypical[4] = new Label();
				linesTypical[5] = new Label();
				Button componentDetail = new Button("Detail");
				linesTypical[6] = componentDetail;
				componentDetail.setEnabled(false);
				componentDetail.addClickListener(e -> {
					ViewPriceComponentDetailWindow viewPriceComponentDetailWindow = new ViewPriceComponentDetailWindow(
							context);
					viewPriceComponentDetailWindow.setWidth("1000");
					viewPriceComponentDetailWindow.initData(typicalValue,
							provisionalparameterPeriod.getValue().toString(),
							provisionalQuantityPeriod.getValue().toString());
					UI.getCurrent().addWindow(viewPriceComponentDetailWindow);
				});
				provisionalPriceTable.addItem(linesTypical, new Integer(j));
				j++;
			}
			provisionalPriceTable.setPageLength(provisionalPriceTable.getItemIds().size());
			
			HorizontalLayout sumPlLayout = new HorizontalLayout();
			
			Label UOM = new Label();
			String priceUint = resourceItem.getPriceUint() == null ? "" : resourceItem.getPriceUint().getName();
			UOM.setValue(priceUint);
			
			

			// 底部布局
			VerticalLayout provisionalsummaryLayout = new VerticalLayout();
			provisionalsummaryLayout.setWidth("100%");
			panel.addBottomComponents(provisionalsummaryLayout, "right");
			// 总价
			CssLayout ptsLayout = new CssLayout();
			ptsLayout.addStyleName("erp-pr-100");
			ptsLayout.setWidth("100%");
			provisionalsummaryLayout.addComponent(ptsLayout);

			Label provisionaltotalValueLabel = new Label("0.00");
			provisionaltotalValueLabel.setWidth("");
			provisionaltotalValueLabel.addStyleName("erp-fs-14 erp-txt-red erp-pull-right");
			ptsLayout.addComponent(provisionaltotalValueLabel);
			Label provisionaltotalLabel = new Label("Total Price: ");
			provisionaltotalLabel.setWidth("");
			provisionaltotalLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");
			ptsLayout.addComponent(provisionaltotalLabel);
			
			Label provisionalunitValueLabel = new Label("0.00");
			provisionalunitValueLabel.setWidth("");
			provisionalunitValueLabel.addStyleName("erp-fs-14 erp-txt-red erp-pull-right");
			ptsLayout.addComponent(provisionalunitValueLabel);
			Label provisionalunitLabel = new Label("Unit Price: ");
			provisionalunitLabel.setWidth("");
			provisionalunitLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");
			ptsLayout.addComponent(provisionalunitLabel);
			
			String UOMValue = resourceItem.getPriceUint() == null ? "" : resourceItem.getPriceUint().getName();
			
			Label provisionalUOMValueLabel = new Label(UOMValue);
			provisionalUOMValueLabel.setWidth("");
			provisionalUOMValueLabel.addStyleName("erp-fs-14 erp-txt-red erp-pull-right");
			ptsLayout.addComponent(provisionalUOMValueLabel);
			Label provisionalUOMLabel = new Label("UOM: ");
			provisionalUOMLabel.setWidth("");
			provisionalUOMLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");
			ptsLayout.addComponent(provisionalUOMLabel);

			// 按钮布局
			HorizontalLayout paLayout = new HorizontalLayout();
			paLayout.setSpacing(true);
			provisionalsummaryLayout.addComponent(paLayout);
			provisionalsummaryLayout.setComponentAlignment(paLayout, Alignment.MIDDLE_RIGHT);
			// 保存按钮
			Button provisionalSave = new Button("Save the changes");
			provisionalSave.addStyleName("erp-btn erp-primary");
			paLayout.addComponent(provisionalSave);

			// 费用按钮
			Button provisionalapprove = new Button("Approve Price");
			provisionalapprove.addStyleName("erp-btn erp-primary");
			paLayout.addComponent(provisionalapprove);

			// 数据
			Item provisionalPriceType = new Item();
			provisionalPriceType.setId(ItemConstants.ITEM_PROVISIONAL_PRICE);
			List<ContractResourcePrice> provisionaltypicalValueList = contractresourcePriceService
					.findByContractResourceAndPriceType(resourceItem, provisionalPriceType);
			// 查询出价格的qp,并临时存起来
			for (ContractResourcePrice contractResourcePrice : provisionaltypicalValueList) {
				contractResourcePrice
						.setResourcePriceQps(resourcePriceQPService.findByContractResourcePrice(contractResourcePrice));
			}

			// 表格
			Table provisionalPriceTable = buildProvisionalPriceTable(resourceItem, provisionalparameterPeriod,
					provisionalQuantityPeriod, provisionaltypicalValueList, provisionaltotalValueLabel,
					provisionalPriceType);
			panel.addBodyContent(provisionalPriceTable);

			BeanItemContainer<ContractResourcePrice> provisionalPriceContainer = (BeanItemContainer<ContractResourcePrice>) provisionalPriceTable
					.getContainerDataSource();
			provisionalPriceContainer.addAll(provisionaltypicalValueList);

			// 设置表格高度
			provisionalPriceTable.setPageLength(provisionalPriceContainer.size());

			DecimalFormat decimalFormat1 = new DecimalFormat("#,##0.00");

			provisionalSave.addClickListener(e -> {
				if (provisionaltypicalValueList.size() == 0) {
					return;
				}
				for (ContractResourcePrice contractResourcePrice : provisionaltypicalValueList) {
					saveContractResourcePrice(contractResourcePrice);
				}
				NotificationUtil.success("Save OK");
			});

			provisionalapprove.addClickListener(e -> {
				if (provisionalparameterPeriod.getValue() == null) {
					NotificationUtil.errorrYellowCenter("Please select a parameter period");
					return;
				}
				if (provisionalQuantityPeriod.getValue() == null) {
					NotificationUtil.errorrYellowCenter("Please select a  quantity period");
					return;
				}

				ApprovePriceViewWindow approvePriceViewWindow = new ApprovePriceViewWindow(context);
				approvePriceViewWindow.initData(resourceItem, provisionalparameterPeriod.getValue().toString(),
						provisionalQuantityPeriod.getValue().toString(), ItemConstants.ITEM_PROVISIONAL_PRICE);
				approvePriceViewWindow.setWidth("800px");
				UI.getCurrent().addWindow(approvePriceViewWindow);

			});

			// 下拉选择事件
			provisionalparameterPeriod.addValueChangeListener(e -> {
				if (provisionalQuantityPeriod.getValue() == null || provisionalparameterPeriod.getValue() == null) {
				} else {
					UpdatePirce(provisionalQuantityPeriod, provisionalPriceTable, resourceItem,
							provisionalparameterPeriod, provisionaltotalValueLabel,
							provisionalunitValueLabel, provisionalPriceType);
				}
			});

			// 下拉选择事件
			provisionalQuantityPeriod.addValueChangeListener(e -> {
				if (provisionalQuantityPeriod.getValue() == null || provisionalparameterPeriod.getValue() == null) {

				} else {
					UpdatePirce(provisionalQuantityPeriod, provisionalPriceTable, resourceItem,
							provisionalparameterPeriod, provisionaltotalValueLabel,
							provisionalunitValueLabel, provisionalPriceType);
				}
			});

			// 自定义容器
			ERPPanel Fppanel = new ERPPanel();
			Fppanel.setHeight("");
			Fppanel.setPanelHeight("200");

			Fppanel.setHeader("Commodity:" + resourceItem.getResourceRef());
			mainLayout.addComponent(Fppanel);

			// 最终价格
			Label finalPrice = new Label("Final Price");
			Fppanel.addBodyContent(finalPrice);

			// 选择
			CssLayout fppLayout = new CssLayout();
			fppLayout.addStyleName("erp-form-group erp-mb-0");
			ComboBox finalQuantityPeriod = new ComboBox("Choose Quantity Period: ");
			fppLayout.addComponent(finalQuantityPeriod);
			ComboBox finalparameterPeriod = new ComboBox("Choose Parameter Period: ");
			for (String name : ComponentNamelist) {
				finalQuantityPeriod.addItem(name);
				finalparameterPeriod.addItem(name);
			}
			fppLayout.addComponent(finalparameterPeriod);
			Fppanel.addHeaderComponents(fppLayout);

			// 底部布局
			VerticalLayout finalsummaryLayout = new VerticalLayout();
			finalsummaryLayout.setWidth("100%");
			Fppanel.addBottomComponents(finalsummaryLayout, "right");

			// 总价
			CssLayout fptsLayout = new CssLayout();
			fptsLayout.addStyleName("erp-pr-100");
			fptsLayout.setWidth("100%");
			finalsummaryLayout.addComponent(fptsLayout);

			Label finaltotalValueLabel = new Label("0.0");
			finaltotalValueLabel.setWidth("");
			finaltotalValueLabel.addStyleName("erp-fs-14 erp-txt-red erp-pull-right");
			fptsLayout.addComponent(finaltotalValueLabel);
			Label finaltotalLabel = new Label("Total Price: ");
			finaltotalLabel.setWidth("");
			finaltotalLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");
			fptsLayout.addComponent(finaltotalLabel);

			// 按钮布局
			HorizontalLayout faLayout = new HorizontalLayout();
			faLayout.setSpacing(true);
			finalsummaryLayout.addComponent(faLayout);
			finalsummaryLayout.setComponentAlignment(faLayout, Alignment.MIDDLE_RIGHT);

			// 保存按钮
			Button finalSave = new Button("Save the changes");
			finalSave.addStyleName("erp-btn erp-primary");
			faLayout.addComponent(finalSave);

			// 数据
			Item finalPriceType = new Item();
			finalPriceType.setId(ItemConstants.ITEM_FINAL_PRICE);
			List<ContractResourcePrice> finaltypicalValueList = contractresourcePriceService
					.findByContractResourceAndPriceType(resourceItem, finalPriceType);

			// 查询出价格的qp,并临时存起来
			for (ContractResourcePrice contractResourcePrice : finaltypicalValueList) {
				contractResourcePrice
						.setResourcePriceQps(resourcePriceQPService.findByContractResourcePrice(contractResourcePrice));
			}

			// 表格
			Table finalPriceTable = buildProvisionalPriceTable(resourceItem, finalparameterPeriod, finalQuantityPeriod,
					finaltypicalValueList, finaltotalValueLabel, finalPriceType);
			Fppanel.addBodyContent(finalPriceTable);

			BeanItemContainer<ContractResourcePrice> finalPriceContainer = (BeanItemContainer<ContractResourcePrice>) finalPriceTable
					.getContainerDataSource();
			finalPriceContainer.addAll(finaltypicalValueList);
			// 设置表格高度
			finalPriceTable.setPageLength(finalPriceContainer.size());

			finalSave.addClickListener(e -> {
				if (finaltypicalValueList.size() == 0) {
					return;
				}
				for (ContractResourcePrice contractResourcePrice : finaltypicalValueList) {
					saveContractResourcePrice(contractResourcePrice);
				}
				NotificationUtil.success("Save OK");
			});

			// 费用 按钮
			Button finalapprove = new Button("Approve Price");
			finalapprove.addStyleName("erp-btn erp-primary");
			faLayout.addComponent(finalapprove);

			Label finaltotalValueLabel = new Label("0.00");
			finaltotalValueLabel.setWidth("");
			finaltotalValueLabel.addStyleName("erp-fs-14 erp-txt-red erp-pull-right");
			fptsLayout.addComponent(finaltotalValueLabel);
			Label finaltotalLabel = new Label("Total Price: ");
			finaltotalLabel.setWidth("");
			finaltotalLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");
			fptsLayout.addComponent(finaltotalLabel);
			
			Label finalunitValueLabel = new Label("0.00");
			finalunitValueLabel.setWidth("");
			finalunitValueLabel.addStyleName("erp-fs-14 erp-txt-red erp-pull-right");
			fptsLayout.addComponent(finalunitValueLabel);
			Label finalunitLabel = new Label("Unit Price: ");
			finalunitLabel.setWidth("");
			finalunitLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");
			fptsLayout.addComponent(finalunitLabel);
			
			Label finalUOMValueLabel = new Label(UOMValue);
			finalUOMValueLabel.setWidth("");
			finalUOMValueLabel.addStyleName("erp-fs-14 erp-txt-red erp-pull-right");
			fptsLayout.addComponent(finalUOMValueLabel);
			Label finalUOMLabel = new Label("UOM: ");
			finalUOMLabel.setWidth("");
			finalUOMLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");
			fptsLayout.addComponent(finalUOMLabel);

			finalapprove.addClickListener(e -> {
				if (finalparameterPeriod.getValue() == null) {
					NotificationUtil.errorrYellowCenter("Please select a parameter period");
					return;
				}
				if (finalQuantityPeriod.getValue() == null) {
					NotificationUtil.errorrYellowCenter("Please select a  quantity period");
					return;
				}
				ApprovePriceViewWindow approvePriceViewWindow = new ApprovePriceViewWindow(context);
				approvePriceViewWindow.initData(resourceItem, finalparameterPeriod.getValue().toString(),
						finalQuantityPeriod.getValue().toString(), ItemConstants.ITEM_FINAL_PRICE);
				approvePriceViewWindow.setWidth("800px");
				UI.getCurrent().addWindow(approvePriceViewWindow);

			});

			finalparameterPeriod.addValueChangeListener(e -> {
				if (finalQuantityPeriod.getValue() == null || finalparameterPeriod.getValue() == null) {

				} else {
					UpdatePirce(finalQuantityPeriod, finalPriceTable, resourceItem, finalparameterPeriod,
							finaltotalValueLabel, finalunitValueLabel, finalPriceType);
				}
			});

			finalQuantityPeriod.addValueChangeListener(e -> {
				if (finalQuantityPeriod.getValue() == null || finalparameterPeriod.getValue() == null) {

				} else {
					UpdatePirce(finalQuantityPeriod, finalPriceTable, resourceItem, finalparameterPeriod,
							finaltotalValueLabel, finalunitValueLabel, finalPriceType);
				}
			});

		}

		forecasPriceTable.setPageLength(forecasPriceTable.getItemIds().size());
	}

	private Table buildProvisionalPriceTable(Contractresource resource, ComboBox parameterPeriod,
			ComboBox quantityPeriod, List<ContractResourcePrice> contractResourcePrices, Label totalValueLabel,
			Item priceType) {

		Table table = new Table();
		table.setWidth("100%");
		table.addStyleName("erp-table erp-table-striped erp-mb-10");
		table.addStyleName("components-inside");

		table.setColumnHeader("componentName", "Component Name");
		table.setColumnHeader("componentDetail", "Formula");
		table.setColumnHeader("precision", "Precision");
		table.setColumnHeader("uom", "UOM");
		table.setColumnHeader("value", "Unit Value");
		table.setColumnHeader("totalValue", "Total Value");
		table.setColumnHeader("action", "Action");

		BeanItemContainer<ContractResourcePrice> container = new BeanItemContainer<>(ContractResourcePrice.class);
		table.setContainerDataSource(container);

		table.addGeneratedColumn("componentName", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractResourcePrice contractResourcePrice = (ContractResourcePrice) itemId;
				if (contractResourcePrice.getComponentName() == null) {
					return null;
				}
				return new Label(contractResourcePrice.getComponentName());
			}
		});

		table.addGeneratedColumn("componentDetail", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractResourcePrice contractResourcePrice = (ContractResourcePrice) itemId;
				if (contractResourcePrice.getComponentDetail() == null) {
					return null;
				}
				return new Label(contractResourcePrice.getComponentDetail());
			}
		});

		table.addGeneratedColumn("precision", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractResourcePrice contractResourcePrice = (ContractResourcePrice) itemId;
				if (contractResourcePrice.getPrecision() == null) {
					return null;
				}
				return new Label(contractResourcePrice.getPrecision().toString());
			}
		});

		table.addGeneratedColumn("uom", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractResourcePrice contractResourcePrice = (ContractResourcePrice) itemId;
				if (contractResourcePrice.getUomType() == null)
					return null;
				return new Label(contractResourcePrice.getUomType().getName());
			}
		});

		table.addGeneratedColumn("value", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");
				ContractResourcePrice contractResourcePrice = (ContractResourcePrice) itemId;
				if (contractResourcePrice.getValue() == null) {
					return null;
				}
				return new Label(decimalFormat.format(contractResourcePrice.getValue()));
			}
		});

		table.addGeneratedColumn("totalValue", new ColumnGenerator() {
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

		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractResourcePrice contractResourcePrice = (ContractResourcePrice) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				Button detailButton = new Button("Detail");
				detailButton.addStyleName("link");
				operationLayout.addComponent(detailButton);
				detailButton.addClickListener(e -> {
					if (parameterPeriod.getValue() == null || quantityPeriod.getValue() == null) {
						return;
					}
					ViewPriceComponentDetailWindow viewPriceComponentDetailWindow = new ViewPriceComponentDetailWindow(
							context);
					viewPriceComponentDetailWindow.initData(contractResourcePrice,
							parameterPeriod.getValue().toString(), quantityPeriod.getValue().toString());
					UI.getCurrent().addWindow(viewPriceComponentDetailWindow);
				});
				Button editButton = new Button("Temp Edit");
				editButton.addStyleName("link");
				operationLayout.addComponent(editButton);
				editButton.addClickListener(e -> {
					TempEditPriceComponentWindow window = context.getBean(TempEditPriceComponentWindow.class, table);
					// window.setHeight("800px");
					window.initData(contractResourcePrice);
					UI.getCurrent().addWindow(window);
					window.addCloseListener(new CloseListener() {
						@Override
						public void windowClose(CloseEvent e) {
							UpdatePirce(quantityPeriod, container, contractResourcePrices, resource, parameterPeriod,
									totalValueLabel, priceType);
						}
					});

				});
				return operationLayout;
			}
		});

		table.setVisibleColumns("componentName", "componentDetail", "precision", "uom", "value", "totalValue",
				"action");
		return table;
	}

	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	private void UpdatePirce(ComboBox provisionalQuantityPeriod, Table provisionalPriceTable,
			Contractresource resourceItem, ComboBox provisionalparameterPeriod,
			Label provisionaltotalValueLabel, Label provisionalunitValueLabel, Item priceType) {

		// -----------------------计算WMTamount、DMTamount-----------------
		Double totalValue = 0.0;
		Double totalQty = 0.0;
		Double unitPrice = 0.0;

		DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");

		PriceIndex priceIndex = priceComponentService.findByComponentCode("WMT");
		ResourceComponent resourceComponent = resourceComponentService
				.findByContractresourceAndComponentNameAndPriceComponent(resourceItem,
						(String) provisionalQuantityPeriod.getValue(), priceIndex);

		BigDecimal WMTamount = new BigDecimal(0);
		BigDecimal DMTamount = new BigDecimal(0);

		if (resourceComponent != null) {
			WMTamount = new BigDecimal(resourceComponent.getValue());
			PriceIndex unitIndex = priceComponentService.findByComponentCode("Moisture");
			ResourceComponent unitComponent = resourceComponentService
					.findByContractresourceAndComponentNameAndPriceComponent(resourceItem,
							(String) provisionalparameterPeriod.getValue(), unitIndex);
			if (unitComponent != null) {
				BigDecimal moisture = new BigDecimal(100 - unitComponent.getValue());
				DMTamount = moisture.multiply(WMTamount).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
			}
		}
		// -----------------------

		for (ContractResourcePrice contractResourcePrice : contractResourcePrices) {

			// 根据价格公式计算value
			Double unitvalue = expressionCalculateService.getPrice(contractResourcePrice,
					provisionalparameterPeriod.getValue().toString());

			BigDecimal b = new BigDecimal(unitvalue);
			unitvalue = b.setScale(contractResourcePrice.getPrecision(), BigDecimal.ROUND_HALF_UP).doubleValue();
			// 设置value
			contractResourcePrice.setValue(unitvalue);

			//value.setValue(NumberUtils.doubleToString(unitvalue));

			Double amount = 0.0;
			Double totalamount = 0.0;
			Double unit = 1.0;
			if (contractResourcePrice.getUomType().getName().equals("Total")) {
				amount = 1.0;
			} else {
				if (resourceComponent != null) {
					if (contractResourcePrice.getUomType().getName().startsWith("WMT")) {
						// Freight 重量始终取装港或合同值
						if (contractResourcePrice.getComponentName().contains("Freight")
								&& !provisionalQuantityPeriod.getValue().equals("Contract Value")) {
							amount = resourceComponent.getBl().getWeight();
						} else {
							amount = resourceComponent.getValue();
						}
					} else {
						amount = DMTamount.doubleValue();
					}
				}

				// DMTU or WMTU
				if (contractResourcePrice.getUomType().getName().length() == 4) {
					PriceIndex unitIndex = priceComponentService.findByComponentCode("Fe");
					ResourceComponent unitComponent = resourceComponentService
							.findByContractresourceAndComponentNameAndPriceComponent(
									contractResourcePrice.getContractResource(),
									(String) provisionalparameterPeriod.getValue(), unitIndex);
					if (unitComponent != null) {
						unit = unitComponent.getValue();
					}
				}
			}

			totalamount = (new BigDecimal(unitvalue * amount * unit))
					.setScale(contractResourcePrice.getPrecision(), BigDecimal.ROUND_HALF_UP).doubleValue();
			totalvalue.setValue(decimalFormat.format(totalamount));
			
			totalQty = new BigDecimal(totalQty).add(new BigDecimal(amount)).doubleValue();
			
			totalValue = new BigDecimal(totalValue).add(new BigDecimal(totalamount)).doubleValue();
		}
		
		totalValue = (new BigDecimal(totalValue)).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
		
		if (totalQty > 0)
			unitPrice = (new BigDecimal(totalValue).divide(new BigDecimal(totalQty),2, BigDecimal.ROUND_HALF_UP)).doubleValue();
		
		provisionaltotalValueLabel.setValue(decimalFormat.format(totalValue));
		provisionalunitValueLabel.setValue(decimalFormat.format(unitPrice));
	}

	private void countPrice(Contractresource resourceItem, String parameterPeriod, Label totalValueLabel,
			Label priceValueLabel, int PriceType) {
		DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");

		Item provisionalPriceType = new Item();
		provisionalPriceType.setId(PriceType);
		List<ContractResourcePrice> provisionaltypicalValueList = contractresourcePriceService
				.findByContractResourceAndPriceType(resourceItem, provisionalPriceType);

		BigDecimal totalValue = new BigDecimal(0);
		BigDecimal priceValue = new BigDecimal(0);
		BigDecimal WMTamount = new BigDecimal(0);
		BigDecimal DMTamount = new BigDecimal(0);

		PriceIndex priceIndex = priceComponentService.findByComponentCode("WMT");
		ResourceComponent resourceComponent = null;
		if (priceIndex != null)
			resourceComponent = resourceComponentService
					.findByContractresourceAndComponentNameAndPriceComponent(resourceItem, parameterPeriod, priceIndex);

		if (resourceComponent != null) {
			WMTamount = new BigDecimal(resourceComponent.getValue());
			PriceIndex unitIndex = priceComponentService.findByComponentCode("Moisture");
			ResourceComponent unitComponent = resourceComponentService
					.findByContractresourceAndComponentNameAndPriceComponent(resourceItem, parameterPeriod, unitIndex);
			if (unitComponent != null) {
				BigDecimal moisture = new BigDecimal(100 - unitComponent.getValue());
				DMTamount = moisture.multiply(WMTamount).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
			}
		}

		if (!ObjectUtils.isEmpty(provisionaltypicalValueList))
			for (ContractResourcePrice crPrice : provisionaltypicalValueList) {
				String componentName = StringUtils.ObjectToString(crPrice.getComponentName());
				String uomType = crPrice.getUomType() == null ? "" : crPrice.getUomType().getName();
				Integer precision = crPrice.getPrecision() == null ? 0 : crPrice.getPrecision();

				Double unitValue = expressionCalculateService.getPrice(crPrice, parameterPeriod);

				BigDecimal price = new BigDecimal(0);
				if (unitValue != null)
					price = new BigDecimal(unitValue).setScale(precision, BigDecimal.ROUND_HALF_UP);

				BigDecimal amount = new BigDecimal(0);
				BigDecimal totalamount = new BigDecimal(0);
				BigDecimal unit = new BigDecimal(1);

				if (StringUtils.equals(uomType, "Total")) {
					amount = new BigDecimal(1);
				} else {
					// Get Amount
					if (uomType.startsWith("WMT")) {
						// Freight 重量始终取装港或合同值
						if (componentName.contains("Freight") && resourceComponent != null) {
							if (resourceComponent.getBl() != null && resourceComponent.getBl().getWeight() != null)
								amount = new BigDecimal(resourceComponent.getBl().getWeight());
							else if (resourceComponent.getValue() != null)
								amount = WMTamount;
						} else {
							if (resourceComponent != null && resourceComponent.getValue() != null)
								amount = WMTamount;
						}
					} else {
						amount = DMTamount;
					}

					// DMTU or WMTU
					if (uomType.length() == 4) {
						PriceIndex unitIndex = priceComponentService.findByComponentCode("Fe");
						ResourceComponent unitComponent = null;
						if (unitIndex != null)
							unitComponent = resourceComponentService
									.findByContractresourceAndComponentNameAndPriceComponent(
											crPrice.getContractResource(), parameterPeriod, unitIndex);

						if (unitComponent != null && unitComponent.getValue() != null) {
							unit = new BigDecimal(unitComponent.getValue());
						}
					}
				}

				totalamount = price.multiply(amount).multiply(unit).setScale(precision, BigDecimal.ROUND_HALF_UP);
				totalValue = totalValue.add(totalamount);
			}

		if (resourceItem.getPriceUint().getId() == ItemConstants.ITEM_DMT) {
			if (DMTamount.compareTo(new BigDecimal(0)) > 0)
				priceValue = totalValue.divide(DMTamount, 2, BigDecimal.ROUND_HALF_UP);
		} else {
			if (WMTamount.compareTo(new BigDecimal(0)) > 0)
				priceValue = totalValue.divide(WMTamount, 2, BigDecimal.ROUND_HALF_UP);
		}

		totalValue = totalValue.setScale(2, BigDecimal.ROUND_HALF_UP);

		totalValueLabel.setValue(resourceItem.getCurrency().getName() + " " + decimalFormat.format(totalValue));
		priceValueLabel.setValue(resourceItem.getCurrency().getName() + " " + decimalFormat.format(priceValue) + "/"
				+ resourceItem.getPriceUint().getName());
	}

	private void saveContractResourcePrice(ContractResourcePrice contractResourcePrice) {
		contractresourcePriceService.save(contractResourcePrice);
		List<ResourcePriceQp> resourcePriceQps = contractResourcePrice.getResourcePriceQps();
		for (ResourcePriceQp resourcePriceQp : resourcePriceQps) {
			resourcePriceQPService.save(resourcePriceQp);
		}
	}
}
