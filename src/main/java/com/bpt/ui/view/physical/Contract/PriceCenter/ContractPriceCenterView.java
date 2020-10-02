package com.bpt.ui.view.physical.Contract.PriceCenter;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.StringJoiner;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.BLDDMapping;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.ContractResourcePriceForcast;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.entity.Ship;
import com.bpt.entity.User;
import com.bpt.service.BLDDMappingService;
import com.bpt.service.BLMappingService;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourcePriceForecastService;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.LCResourceService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.ResourceComponentService;
import com.bpt.service.ResourcePriceQPService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.util.FormatUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.bpt.util.calculate.ExpressionCalculateService;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.ui.Window.CloseEvent;
import com.vaadin.ui.Window.CloseListener;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;

import javafx.util.Pair;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class ContractPriceCenterView extends CustomComponent {
	@Autowired
	private ApplicationContext context;
	private Contract contract;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private ContractCostService contractCostService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private ResourceComponentService resourceComponentService;
	@Autowired
	private PriceIndexService priceComponentService;
	@Autowired
	private ContractresourcePriceService contractresourcePriceService;
	@Autowired
	private ExpressionCalculateService expressionCalculateService;
	@Autowired
	private BLResourceMappingService blResourceMappingService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private LCResourceService lcResourceService;
	@Autowired
	private ResourcePriceQPService resourcePriceQPService;
	@Autowired
	private BLDDMappingService blDDMappingService;
	@Autowired
	private BLMappingService blMappingService;
	@Autowired
	private ContractPaymentDetailService contractPaymentDetailService;
	@Autowired
	private ContractresourcePriceForecastService contractResourcePriceForecastservice;

	// 涓诲竷灞€
	private VerticalLayout mainLayout;

	@PostConstruct
	private void init() {
		initUI();
	}

	public ContractPriceCenterView() {
	}

	private void initUI() {
		setCaption(StringConstants.Price_Center);
		setSizeFull();

		// 涓诲竷灞€
		mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block erp-gridLayout v-scrollable erp-componentAutoHeight");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);
	}

	public void initDate(Contract contract, Boolean edit) {
		this.contract = contract;

		mainLayout.removeAllComponents();

		// 1.鏍规嵁鍚堝悓鏌ヨ鍑烘墍鏈夎祫婧�
		List<Contractresource> resourceList = contractresourceService.findByContract(contract);

		Item contractEvent = new Item();
		contractEvent.setId(ItemConstants.ITEM_CONTRACT);

		ContractShipmentEvent contractShipEvent = contractShipmentEventService.findByContractAndEventId(contract,
				contractEvent);

		// -----------------------鏄剧ず鎵€鏈夎祫婧愮殑鎻愬崟浠ュ強LC鐨勬眹鎬�-----------------------
		ERPPanel forcastpanel = new ERPPanel();
		forcastpanel.setHeight("");
		forcastpanel.setPanelHeight("200");

		forcastpanel.setHeader("B/L Price Forecast");
		mainLayout.addComponent(forcastpanel);

		// 琛ㄦ牸
		Table forecasPriceTable = new Table();
		forecasPriceTable.setFooterVisible(true);
		forecasPriceTable.addStyleName("components-inside");
		forcastpanel.addBodyContent(forecasPriceTable);

		forecasPriceTable.addStyleName("erp-table erp-table-striped erp-mb-10");
		forecasPriceTable.setColumnHeader("blRef", StringConstants.BL_No);
		forecasPriceTable.setColumnHeader("resource", StringConstants.Resource_Id);
		forecasPriceTable.setColumnHeader("blqty", StringConstants.BL_Qty);
		forecasPriceTable.setColumnHeader("bldate", StringConstants.BL_Date);
		forecasPriceTable.setColumnHeader("vessel", StringConstants.Vessel);
		if(contract.getRoleId().getId() == ItemConstants.ITEM_BUYER){
			forecasPriceTable.setColumnHeader("sellTo", StringConstants.Sell_To);
		}
		forecasPriceTable.setColumnHeader("proUnit", StringConstants.Provisional_Unit);
		forecasPriceTable.setColumnHeader("proTotal", StringConstants.Provisional_Total);
		forecasPriceTable.setColumnHeader("MTDUnit", StringConstants.MTD_Unit);
		forecasPriceTable.setColumnHeader("MTDTotal", StringConstants.MTD_Total);
		forecasPriceTable.setColumnHeader("finalUnit", StringConstants.Final_Unit);
		forecasPriceTable.setColumnHeader("finalTotal", StringConstants.Final_Total);

		forecasPriceTable.addContainerProperty("blRef", Label.class, null);
		forecasPriceTable.addContainerProperty("resource", Label.class, null);
		forecasPriceTable.addContainerProperty("blqty", Label.class, null);
		forecasPriceTable.addContainerProperty("bldate", Label.class, null);
		forecasPriceTable.addContainerProperty("vessel", Label.class, null);
		if(contract.getRoleId().getId() == ItemConstants.ITEM_BUYER){
			forecasPriceTable.addContainerProperty("sellTo", Label.class, null);
		}
		forecasPriceTable.addContainerProperty("proUnit", Label.class, null);
		forecasPriceTable.addContainerProperty("proTotal", Label.class, null);
		forecasPriceTable.addContainerProperty("MTDUnit", Label.class, null);
		forecasPriceTable.addContainerProperty("MTDTotal", Label.class, null);
		forecasPriceTable.addContainerProperty("finalUnit", Label.class, null);
		forecasPriceTable.addContainerProperty("finalTotal", Label.class, null);
		
		if(contract.getRoleId().getId() == ItemConstants.ITEM_BUYER){
			
		}
		
		// 定义四个变量来汇总相关的数值
		String currencyName = "";
		BigDecimal provisionalSum = new BigDecimal("0.00");
		BigDecimal mtdSum = new BigDecimal("0.00");
		BigDecimal finalSum = new BigDecimal("0.00");

		// 鏌ヨ鎵€鏈夎鍚堝悓涓婰C
		List<Letterofcredit> lclist = lcResourceService.findIssuedLCByContractOrderByRequestDate(contract);

		// lc鎬婚噾棰�
		BigDecimal lcAmount = new BigDecimal("0");
		// lc鏈€澶ч噾棰濓紝鏍规嵁娴姩姣旀潵璁＄畻鐨�
		BigDecimal lcMaxAmount = new BigDecimal("0");

		// 璁＄畻鎵€鏈塋C鐨勬渶澶у€�
		for (Letterofcredit lc : lclist) {
			lcAmount = lcAmount.add(lc.getLcAmount());
			lcMaxAmount = lcMaxAmount.add(lc.getLcAmount()
					.multiply(new BigDecimal("100").add(lc.getPositiveTolerance())).divide(new BigDecimal("100")));
		}

		BigDecimal settleAmount = contractPaymentDetailService.findSettleAmountByContract(contract);
		BigDecimal lcValueBalance = lcMaxAmount.subtract(settleAmount == null ? new BigDecimal("0") : settleAmount);

		DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");

		CssLayout slpLayout = new CssLayout();
		mainLayout.addComponent(slpLayout);
		slpLayout.addStyleName("erp-pr-100");
		slpLayout.setWidth("100%");

		Label lcValueBalanceValueLabel = new Label(decimalFormat.format(lcValueBalance));
		slpLayout.addComponent(lcValueBalanceValueLabel);
		lcValueBalanceValueLabel.setWidth("");
		lcValueBalanceValueLabel.addStyleName("erp-fs-14 erp-txt-red erp-pull-right");
		Label lcValueBalanceLabel = new Label("LC Value Balance: ");
		slpLayout.addComponent(lcValueBalanceLabel);
		lcValueBalanceLabel.setWidth("");
		lcValueBalanceLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");

		Label lcMaxAmountValueLabel = new Label(decimalFormat.format(lcMaxAmount));
		slpLayout.addComponent(lcMaxAmountValueLabel);
		lcMaxAmountValueLabel.setWidth("");
		lcMaxAmountValueLabel.addStyleName("erp-fs-14 erp-txt-red erp-pull-right erp-mr-10");
		Label lcMaxAmountLabel = new Label("Total LC Max Amount: ");
		slpLayout.addComponent(lcMaxAmountLabel);
		lcMaxAmountLabel.setWidth("");
		lcMaxAmountLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");

		Label lcAmountValueLabel = new Label(decimalFormat.format(lcAmount));
		slpLayout.addComponent(lcAmountValueLabel);
		lcAmountValueLabel.setWidth("");
		lcAmountValueLabel.addStyleName("erp-fs-14 erp-txt-red erp-pull-right erp-mr-10");
		Label lcAmountLabel = new Label("Total LC Amount: ");
		slpLayout.addComponent(lcAmountLabel);
		lcAmountLabel.setWidth("");
		lcAmountLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");

		CssLayout sfbLayout = new CssLayout();
		mainLayout.addComponent(sfbLayout);
		sfbLayout.addStyleName("erp-pr-100");
		sfbLayout.setWidth("100%");

		Label balanceValueLabel = new Label();
		sfbLayout.addComponent(balanceValueLabel);
		balanceValueLabel.setWidth("");
		balanceValueLabel.addStyleName("erp-fs-14 erp-txt-red erp-pull-right");
		Label balanceLabel = new Label("Balance: ");
		sfbLayout.addComponent(balanceLabel);
		balanceLabel.setWidth("");
		balanceLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");

		Label settleAmountValueLabel = new Label(
				decimalFormat.format(settleAmount == null ? new BigDecimal("0") : settleAmount));
		sfbLayout.addComponent(settleAmountValueLabel);
		settleAmountValueLabel.setWidth("");
		settleAmountValueLabel.addStyleName("erp-fs-14 erp-txt-red erp-pull-right erp-mr-10");
		Label settleAmountLabel = new Label("Settled Amount: ");
		sfbLayout.addComponent(settleAmountLabel);
		settleAmountLabel.setWidth("");
		settleAmountLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");

		int blindex = 0;
		BigDecimal finalTotal = new BigDecimal("0.0");

		forecasPriceTable.removeAllItems();

		// 鏌ヨ鎵€鏈夎祫婧愮殑鎻愬崟
		for (Contractresource resourceItem : resourceList) {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
			// 鎵€鏈塁omponent鐨凲P鍖洪棿,鏈€鍚庣殑鏃堕棿
			Date lastDate = resourcePriceQPService.findByContractResource(resourceItem);

			String date = sdf.format(new Date());

			boolean later = false;
			if (lastDate != null && date.compareTo(sdf.format(lastDate)) > 0)
				later = true;

			// 鏌ヨ鎵€鏈夋彁鍗�
			List<Ladingbill> blList = blResourceMappingService.findBLByResource(resourceItem);
			
			//调用系统程序自动计算出的数值
			ContractResourcePriceForcast priceForcast = contractResourcePriceForecastservice.findByContractresource(resourceItem);

			for (Ladingbill bl : blList) {
				StringJoiner regards = new StringJoiner("/");
				List<Contractresource> sellResources = contractresourceService.findByCounterpartyResource(resourceItem);
				for(Contractresource sellReource:sellResources){
					if(sellReource.getContract().getRegardCounterpartyId()!=null){
						regards.add(sellReource.getContract().getRegardCounterpartyId().getCompanyNameCn());
					}
				}
				regards.setEmptyValue("UnSold");
				
				String currency = resourceItem.getCurrency() == null ? "" : resourceItem.getCurrency().getName();
				String priceUint = resourceItem.getPriceUint() == null ? ""
						: "/" + resourceItem.getPriceUint().getName();
				
				Label totalValue = new Label("0");
				Label priceValue = new Label("0");
				Label MTDpriceValue = new Label("0");
				Label MTDtotalValue = new Label("0");
				Label finalpriceValue = new Label("0");
				Label finaltotalValue = new Label("0");
				
				PriceIndex priceIndexDMT = priceComponentService.findByComponentCode("DMT");
				ResourceComponent componet = resourceComponentService.findByContractresourceAndBlAndEventAndPriceComponent(resourceItem, bl, null, priceIndexDMT);
				
				if(priceForcast!=null){
					//调用系统程序自动计算出的数值计算单价和总价
					BigDecimal pricepro = priceForcast.getPricecenterPro()!=null?priceForcast.getPricecenterPro().setScale(2, BigDecimal.ROUND_HALF_UP):new BigDecimal(0);
					priceValue.setValue(currency + " "+ decimalFormat.format(pricepro) + priceUint);
					BigDecimal priceMTD = priceForcast.getPricecenterMTD()!=null?priceForcast.getPricecenterMTD().setScale(2, BigDecimal.ROUND_HALF_UP):new BigDecimal(0);
					MTDpriceValue.setValue(currency + " "+ decimalFormat.format(priceMTD) + priceUint);
					BigDecimal priceFinal = priceForcast.getPricecenterFinal()!=null?priceForcast.getPricecenterFinal().setScale(2, BigDecimal.ROUND_HALF_UP):new BigDecimal(0);
					finalpriceValue.setValue(currency + " "+ decimalFormat.format(priceFinal) + priceUint);
					if(resourceItem.getPriceUint()!=null&&resourceItem.getPriceUint().getName().equals("DMT")&&componet!=null&&componet.getValue()!=null){
						BigDecimal proTotal = pricepro.multiply(componet.getValue());
						BigDecimal MTDTotal = priceMTD.multiply(componet.getValue());
						BigDecimal FinalTotal = priceFinal.multiply(componet.getValue());
						totalValue.setValue(currency + " "+ decimalFormat.format(proTotal));
						MTDtotalValue.setValue(currency + " "+ decimalFormat.format(MTDTotal));
						finaltotalValue.setValue(currency + " "+ decimalFormat.format(FinalTotal));
					}else{
						BigDecimal proTotal = pricepro.multiply(bl.getWeight());
						BigDecimal MTDTotal = priceMTD.multiply(bl.getWeight());
						BigDecimal FinalTotal = priceFinal.multiply(bl.getWeight());
						totalValue.setValue(currency + " "+ decimalFormat.format(proTotal));
						MTDtotalValue.setValue(currency + " "+ decimalFormat.format(MTDTotal));
						finaltotalValue.setValue(currency + " "+ decimalFormat.format(FinalTotal));
					}
				}else{
				
					List<ResourceComponent> ComponentNamelist = resourceComponentService
							.findByContractresourceAndEventAndBlAndDisportDeclaration(resourceItem, null, bl, null);
	
					if (ComponentNamelist.size() >= 3) {
						countPrice(resourceItem, ComponentNamelist.get(0).getComponentValueStage(), totalValue, priceValue,
								ItemConstants.ITEM_PROVISIONAL_PRICE);
					} else {
						countPrice(resourceItem, "Contract Value", totalValue, priceValue,
								ItemConstants.ITEM_PROVISIONAL_PRICE);
					}
	
	
					// 濡傛灉褰撳墠鏃ユ湡鏅氫簬QP鏈€鍚庣殑鏃堕棿锛孎inalUnit鍜孎inalTotal鐨勫€艰窡MTD涓€鏍凤紝鍚﹁€匜inalUnit鍜孎inalTotal鐨勫€间负0
					finalpriceValue = new Label(currency + " 0.00" + priceUint);
					finaltotalValue = new Label(currency + " 0.00");
	
					BigDecimal finalTotalValue = new BigDecimal("0");
					BigDecimal finalUnitValue = new BigDecimal("0");
					
					List<ContractCost> costList = contractCostService.findByContractresourceAndBlAndCostType(resourceItem,
							bl, ItemEnum.getInstance().COST_TYPE_FINAL.getItem());
					
					for (ContractCost finalcost : costList) {
						if (finalcost.getStatus().getId() != ItemEnum.getInstance().COST_STATUS_CANCEL.getId()) {
							finalUnitValue = finalcost.getUnit_price();
						}
					}
					
					if(resourceItem.getPriceUint().getName().equals("DMT")&&componet!=null&&componet.getValue()!=null){
						finalTotalValue = finalUnitValue.multiply(componet.getValue());
					}else{
						finalTotalValue = finalUnitValue.multiply(bl.getWeight());
					}
	
					if (finalTotalValue.compareTo(new BigDecimal("0")) > 0) {
						finaltotalValue.setValue(
								resourceItem.getCurrency().getName() + " " + decimalFormat.format(finalTotalValue));
						finalpriceValue.setValue(resourceItem.getCurrency().getName() + " "
								+ decimalFormat.format(finalUnitValue) + "/" + resourceItem.getPriceUint().getName());
						MTDpriceValue.setValue(finalpriceValue.getValue());
						MTDtotalValue.setValue(finaltotalValue.getValue());
						finalTotal = finalTotal.add(finalTotalValue);
					} else {
						String[] arr = StringUtils.trimSpaces(MTDtotalValue.getValue()).split("\\s+");
						if (arr.length > 1) {
							finalTotal = finalTotal.add(new BigDecimal(arr[1].replaceAll(",", "")));
						}
						
						Item actualResult = itemService.findById(ItemConstants.ITEM_ACTUAL_RESULTS);
						List<BLDDMapping> ddMappingList =  blDDMappingService.findByBl(bl);
						List<ContractShipmentEvent> resulteventList = contractShipmentEventService
								.findByContractresourceAndEventId(resourceItem, actualResult);
						
						Boolean resultflag = false;
		
						if (resulteventList.size() > 0 && ddMappingList.size() > 0) {
							List<ResourceComponent> resultlist = resourceComponentService
									.findByContractresourceAndEventAndBlAndDisportDeclaration(resourceItem,
											resulteventList.get(0), bl, ddMappingList.get(0).getDisportDeclaration());
							if (resultlist.size() >= 3) {
								countPrice(resourceItem, resultlist.get(0).getComponentValueStage(), MTDtotalValue,
										MTDpriceValue, ItemConstants.ITEM_FINAL_PRICE);
								resultflag = true;
							}
						}  
						
						if( ddMappingList.size() > 0 && !resultflag){
							List<ResourceComponent> resultlist = resourceComponentService
									.findByContractresourceAndEventAndBlAndDisportDeclaration(resourceItem,
											null, bl, ddMappingList.get(0).getDisportDeclaration());
							if (resultlist.size() >= 3) {
								countPrice(resourceItem, resultlist.get(0).getComponentValueStage(), MTDtotalValue,
										MTDpriceValue, ItemConstants.ITEM_FINAL_PRICE);
								resultflag = true;
							}
						}
						
						if(!resultflag){
							List<ResourceComponent> bllist = resourceComponentService
									.findByContractresourceAndEventAndBlAndDisportDeclaration(resourceItem, null, bl, null);
							if (bllist.size() >= 3) {
								countPrice(resourceItem, bllist.get(0).getComponentValueStage(), MTDtotalValue, MTDpriceValue,
										ItemConstants.ITEM_FINAL_PRICE);
							} else {
								countPrice(resourceItem, "Contract Value", MTDtotalValue, MTDpriceValue,
										ItemConstants.ITEM_FINAL_PRICE);
							}
						}
					}
				}

				if(contract.getRoleId().getId() == ItemConstants.ITEM_BUYER){
					Object[] linesTypical = new Object[12];
					linesTypical[0] = new Label(bl.getBlRef());
					linesTypical[1] = new Label(resourceItem.getResourceRef());
					linesTypical[2] = new Label(NumberUtils.numberToString(bl.getWeight().setScale(3, BigDecimal.ROUND_HALF_UP),true));
					linesTypical[3] = new Label(bl.getIssueDate()!=null?sdf.format(bl.getIssueDate()):null);
					linesTypical[4] = new Label(resourceItem.getShipName());
					linesTypical[5] = new Label(regards.toString());
					linesTypical[6] = priceValue;
					linesTypical[7] = totalValue;
					linesTypical[8] = MTDpriceValue;
					linesTypical[9] = MTDtotalValue;
					linesTypical[10] = finalpriceValue;
					linesTypical[11] = finaltotalValue;
					forecasPriceTable.addItem(linesTypical, new Integer(blindex));
				}else{
					Object[] linesTypical = new Object[11];
					linesTypical[0] = new Label(bl.getBlRef());
					linesTypical[1] = new Label(resourceItem.getResourceRef());
					linesTypical[2] = new Label(NumberUtils.numberToString(bl.getWeight().setScale(3, BigDecimal.ROUND_HALF_UP),true));
					linesTypical[3] = new Label(bl.getIssueDate()!=null?sdf.format(bl.getIssueDate()):null);
					linesTypical[4] = new Label(resourceItem.getShipName());
					linesTypical[5] = priceValue;
					linesTypical[6] = totalValue;
					linesTypical[7] = MTDpriceValue;
					linesTypical[8] = MTDtotalValue;
					linesTypical[9] = finalpriceValue;
					linesTypical[10] = finaltotalValue;
					forecasPriceTable.addItem(linesTypical, new Integer(blindex));
				}
				

				blindex++;

				//
				provisionalSum = provisionalSum.add(getValueFromLabel(resourceItem, totalValue));
				mtdSum = mtdSum.add(getValueFromLabel(resourceItem, MTDtotalValue));
				finalSum = finalSum.add(getValueFromLabel(resourceItem, finaltotalValue));
				currencyName = resourceItem.getCurrency().getName();
			}


			BigDecimal balance = finalTotal.subtract(settleAmount == null ? new BigDecimal("0") : settleAmount);
			balanceValueLabel.setValue(decimalFormat.format(balance));
			// ----------------------

			/*--------------------------------------------------------------------------------*/
			// 鑷畾涔夊鍣�
			ERPPanel panel = new ERPPanel();
			panel.setHeight("");
			panel.setPanelHeight("200");

			panel.setHeader("Commodity:" + resourceItem.getResourceRef());
			mainLayout.addComponent(panel);

			List<String> ComponentNamelist = resourceComponentService.buildComponentList(resourceItem);

			List<String> ComponentDelearNamelist = resourceComponentService.buildDeclearComponentList(resourceItem);

			// 閫夋嫨
			CssLayout pppLayout = new CssLayout();
			pppLayout.addStyleName("erp-form-group erp-mb-0");
			panel.addHeaderComponents(pppLayout);

			ComboBox provisionalQuantityPeriod = new ComboBox("Choose Quantity Period: ");
			provisionalQuantityPeriod.setVisible(false);
			pppLayout.addComponent(provisionalQuantityPeriod);

			//
			Button provisionalQuantityPeriodSeletctBtn = new Button("Seletct Quantity Period");
			provisionalQuantityPeriodSeletctBtn.setWidth("400px");
			provisionalQuantityPeriodSeletctBtn.addStyleName("erp-btn erp-primary");
			pppLayout.addComponent(provisionalQuantityPeriodSeletctBtn);
			provisionalQuantityPeriodSeletctBtn.addClickListener((e) -> {
				QuantityPeriodSelectWindow window = new QuantityPeriodSelectWindow(provisionalQuantityPeriodSeletctBtn,
						provisionalQuantityPeriod, contract);
				UI.getCurrent().addWindow(window);
			});

			ComboBox provisionalparameterPeriod = new ComboBox("Choose Parameter Period: ");
			provisionalparameterPeriod.setVisible(false);
			pppLayout.addComponent(provisionalparameterPeriod);

			//
			Button provisionalparameterPeriodSeletctBtn = new Button("Seletct Parameter Period");
			provisionalparameterPeriodSeletctBtn.addStyleName("erp-btn erp-primary");
			provisionalparameterPeriodSeletctBtn.setWidth("400px");
			pppLayout.addComponent(provisionalparameterPeriodSeletctBtn);
			provisionalparameterPeriodSeletctBtn.addClickListener((e) -> {
				QuantityPeriodSelectWindow window = new QuantityPeriodSelectWindow(provisionalparameterPeriodSeletctBtn,
						provisionalparameterPeriod, contract);
				UI.getCurrent().addWindow(window);
			});

			for (String name : ComponentNamelist) {
				provisionalQuantityPeriod.addItem(name);
				provisionalparameterPeriod.addItem(name);
			}

			provisionalQuantityPeriod.addItem(StringConstants.ALL_ACTUAL);
			provisionalQuantityPeriod.addItem(StringConstants.ALL_LOAD);
			provisionalQuantityPeriod.addItem(StringConstants.ALL_DISPORT_CIQ);
			provisionalQuantityPeriod.addItem(StringConstants.ALL_DISPORT_SGS);

			for (String name : ComponentDelearNamelist) {
				provisionalQuantityPeriod.addItem(name);
			}
			// 在添加了所有的选择项之后，再处理Disport And Delear按Port分选
			provisionalQuantityPeriod
					.addItems(groupByPortForDeclareOrDisport((List<String>) provisionalQuantityPeriod.getItemIds()));

			// 棣栨浠锋牸
			Label provisionalPrice = new Label("Provisional Price");
			panel.addBodyContent(provisionalPrice);

			// 搴曢儴甯冨眬
			VerticalLayout provisionalsummaryLayout = new VerticalLayout();
			provisionalsummaryLayout.setWidth("100%");
			panel.addBottomComponents(provisionalsummaryLayout, "right");
			// 鎬讳环
			CssLayout ptsLayout = new CssLayout();
			ptsLayout.addStyleName("erp-pr-100");
			ptsLayout.setWidth("100%");
			provisionalsummaryLayout.addComponent(ptsLayout);

			Label provisionaltotalValueLabel = new Label("0.00");
			provisionaltotalValueLabel.setWidth("");
			provisionaltotalValueLabel.addStyleName("erp-fs-14 erp-txt-red erp-pull-right");
			ptsLayout.addComponent(provisionaltotalValueLabel);
			Label provisionaltotalLabel = new Label(StringConstants.Total_Price);
			provisionaltotalLabel.setWidth("");
			provisionaltotalLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");
			ptsLayout.addComponent(provisionaltotalLabel);

			Label provisionalunitValueLabel = new Label("0.00");
			provisionalunitValueLabel.setWidth("");
			provisionalunitValueLabel.addStyleName("erp-fs-14 erp-txt-red erp-pull-right erp-mr-10");
			ptsLayout.addComponent(provisionalunitValueLabel);
			Label provisionalunitLabel = new Label(StringConstants.Unit_Price);
			provisionalunitLabel.setWidth("");
			provisionalunitLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");
			ptsLayout.addComponent(provisionalunitLabel);

			String UOMValue = resourceItem.getPriceUint() == null ? "" : resourceItem.getPriceUint().getName();

			Label provisionalUOMValueLabel = new Label(UOMValue);
			provisionalUOMValueLabel.setWidth("");
			provisionalUOMValueLabel.addStyleName("erp-fs-14 erp-txt-red erp-pull-right erp-mr-10");
			ptsLayout.addComponent(provisionalUOMValueLabel);
			Label provisionalUOMLabel = new Label(StringConstants.UOM);
			provisionalUOMLabel.setWidth("");
			provisionalUOMLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");
			ptsLayout.addComponent(provisionalUOMLabel);

			// 鎸夐挳甯冨眬
			HorizontalLayout paLayout = new HorizontalLayout();
			paLayout.setSpacing(true);
			provisionalsummaryLayout.addComponent(paLayout);
			provisionalsummaryLayout.setComponentAlignment(paLayout, Alignment.MIDDLE_RIGHT);
			// 淇濆瓨鎸夐挳
			Button provisionalSave = new Button(StringConstants.Save_the_changes);
			provisionalSave.addStyleName("erp-btn erp-primary");
			paLayout.addComponent(provisionalSave);

			// 璐圭敤鎸夐挳
			Button provisionalapprove = new Button(StringConstants.Approve_Price);
			provisionalapprove.addStyleName("erp-btn erp-primary");
			paLayout.addComponent(provisionalapprove);
			if (edit) {
				provisionalapprove.setEnabled(true);
				provisionalSave.setEnabled(true);
			} else {
				provisionalapprove.setEnabled(false);
				provisionalSave.setEnabled(false);
			}

			// 鏁版嵁
			Item provisionalPriceType = new Item();
			provisionalPriceType.setId(ItemConstants.ITEM_PROVISIONAL_PRICE);
			List<ContractResourcePrice> provisionaltypicalValueList = contractresourcePriceService
					.findByContractResourceAndPriceType(resourceItem, provisionalPriceType);
			// 鏌ヨ鍑轰环鏍肩殑qp,骞朵复鏃跺瓨璧锋潵
			for (ContractResourcePrice contractResourcePrice : provisionaltypicalValueList) {
				contractResourcePrice
						.setResourcePriceQps(resourcePriceQPService.findByContractResourcePrice(contractResourcePrice));
			}

			// 琛ㄦ牸
			Table provisionalPriceTable = buildProvisionalPriceTable(resourceItem, provisionalparameterPeriod,
					provisionalQuantityPeriod, provisionaltypicalValueList, provisionaltotalValueLabel,
					provisionalunitValueLabel, provisionalPriceType);
			panel.addBodyContent(provisionalPriceTable);

			BeanItemContainer<ContractResourcePrice> provisionalPriceContainer = (BeanItemContainer<ContractResourcePrice>) provisionalPriceTable
					.getContainerDataSource();
			provisionalPriceContainer.addAll(provisionaltypicalValueList);

			// 璁剧疆琛ㄦ牸楂樺害
			provisionalPriceTable.setPageLength(provisionalPriceContainer.size());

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

				List<ContractResourcePrice> typicalValueList = new ArrayList<ContractResourcePrice>();

				for (Iterator<?> iterator = provisionalPriceTable.getItemIds().iterator(); iterator.hasNext();) {
					ContractResourcePrice contractResourcePrice = (ContractResourcePrice) iterator.next();
					typicalValueList.add(contractResourcePrice);
				}

				if (typicalValueList.size() == 0) {
					NotificationUtil.errorrYellowCenter("There is no data in this Provisional Price.");
					return;
				}

				BigDecimal unitPrice = new BigDecimal(provisionalunitValueLabel.getValue().replaceAll(",", ""));

				BigDecimal unitAmount = new BigDecimal(provisionalunitValueLabel.getValue().replaceAll(",", ""));

				//
				List<String> quantityPeriods = new ArrayList<>();
				String quantityComponent = provisionalQuantityPeriod.getValue().toString();

				//
				if (quantityComponent.equals(StringConstants.ALL_LOAD)
						|| quantityComponent.equals(StringConstants.ALL_ACTUAL)
						|| quantityComponent.equals(StringConstants.ALL_DISPORT_CIQ)
						|| quantityComponent.equals(StringConstants.ALL_DISPORT_SGS)) {
					String separator = resourceComponentService.getSeparatorByQuantityPeriod(quantityComponent);
					for (String quantityPeriod : (List<String>) provisionalQuantityPeriod.getItemIds()) {
						// 取所有提单
						if (quantityPeriod.contains(separator)) {
							quantityPeriods.add(quantityPeriod);
						}
					}
				} else if (quantityComponent.contains(StringConstants.ALL_DISPORT)) {
					String separator = "|Disport|" + quantityComponent.replace("All Disport ", "");
					for (String quantityPeriod : (List<String>) provisionalQuantityPeriod.getItemIds()) {
						// 取所有提单
						if (quantityPeriod.contains(separator)) {
							quantityPeriods.add(quantityPeriod);
						}
					}

				} else if (quantityComponent.contains(StringConstants.ALL_DECLARE)) {
					String separator = "|Declare|" + quantityComponent.replace("All Declare ", "");
					for (String quantityPeriod : (List<String>) provisionalQuantityPeriod.getItemIds()) {
						// 取所有提单
						if (quantityPeriod.contains(separator)) {
							quantityPeriods.add(quantityPeriod);
						}
					}

				} else {
					quantityPeriods.add(quantityComponent);
				}

				//
				ApprovePriceViewWindow approvePriceViewWindow = new ApprovePriceViewWindow(context);
				approvePriceViewWindow.initData(resourceItem, provisionalparameterPeriod.getValue().toString(),
						provisionalQuantityPeriod.getValue().toString(), typicalValueList, unitPrice, unitAmount,
						quantityPeriods);
				approvePriceViewWindow.setWidth("800px");
				UI.getCurrent().addWindow(approvePriceViewWindow);

			});

			// 涓嬫媺閫夋嫨浜嬩欢
			provisionalparameterPeriod.addValueChangeListener(e -> {
				UpdatePirce(provisionalQuantityPeriod, provisionalPriceContainer, provisionaltypicalValueList,
						resourceItem, provisionalparameterPeriod, provisionaltotalValueLabel, provisionalunitValueLabel,
						provisionalPriceType, UOMValue);
			});

			// 涓嬫媺閫夋嫨浜嬩欢
			provisionalQuantityPeriod.addValueChangeListener(e -> {
				UpdatePirce(provisionalQuantityPeriod, provisionalPriceContainer, provisionaltypicalValueList,
						resourceItem, provisionalparameterPeriod, provisionaltotalValueLabel, provisionalunitValueLabel,
						provisionalPriceType, UOMValue);
			});

			// 鑷畾涔夊鍣�
			ERPPanel Fppanel = new ERPPanel();
			Fppanel.setHeight("");
			Fppanel.setPanelHeight("200");

			Fppanel.setHeader("Commodity:" + resourceItem.getResourceRef());
			mainLayout.addComponent(Fppanel);

			// 鏈€缁堜环鏍�
			Label finalPrice = new Label(StringConstants.Final_Price);
			Fppanel.addBodyContent(finalPrice);

			// 閫夋嫨
			CssLayout fppLayout = new CssLayout();
			fppLayout.addStyleName("erp-form-group erp-mb-0");
			Fppanel.addHeaderComponents(fppLayout);

			ComboBox finalQuantityPeriod = new ComboBox("Choose Quantity Period: ");
			finalQuantityPeriod.setVisible(false);
			fppLayout.addComponent(finalQuantityPeriod);

			Button finalQuantityPeriodSeletctBtn = new Button("Seletct Quantity Period");
			finalQuantityPeriodSeletctBtn.addStyleName("erp-btn erp-primary");
			finalQuantityPeriodSeletctBtn.setWidth("400px");
			fppLayout.addComponent(finalQuantityPeriodSeletctBtn);
			finalQuantityPeriodSeletctBtn.addClickListener((e) -> {
				QuantityPeriodSelectWindow window = new QuantityPeriodSelectWindow(finalQuantityPeriodSeletctBtn,
						finalQuantityPeriod, contract);
				UI.getCurrent().addWindow(window);
			});

			ComboBox finalparameterPeriod = new ComboBox("Choose Parameter Period: ");
			finalparameterPeriod.setVisible(false);
			fppLayout.addComponent(finalparameterPeriod);

			//
			Button finalparameterPeriodSeletctBtn = new Button("Seletct Parameter Period");
			finalparameterPeriodSeletctBtn.addStyleName("erp-btn erp-primary");
			finalparameterPeriodSeletctBtn.setWidth("400px");
			fppLayout.addComponent(finalparameterPeriodSeletctBtn);
			finalparameterPeriodSeletctBtn.addClickListener((e) -> {
				QuantityPeriodSelectWindow window = new QuantityPeriodSelectWindow(finalparameterPeriodSeletctBtn,
						finalparameterPeriod, contract);
				UI.getCurrent().addWindow(window);
			});

			for (String name : ComponentNamelist) {
				finalQuantityPeriod.addItem(name);
				finalparameterPeriod.addItem(name);
			}

			//if (contract.getRoleId().getId() == ItemConstants.ITEM_ROLE_BUYER) {
				// 在数量类型上添加按总提单量类型
				finalQuantityPeriod.addItem(StringConstants.ALL_ACTUAL);
				finalQuantityPeriod.addItem(StringConstants.ALL_LOAD);
				finalQuantityPeriod.addItem(StringConstants.ALL_DISPORT_CIQ);
				finalQuantityPeriod.addItem(StringConstants.ALL_DISPORT_SGS);
			//}

			for (String name : ComponentDelearNamelist) {
				finalQuantityPeriod.addItem(name);
			}

			// 在添加了所有的选择项之后，再处理Disport And Delear按Port分选
			finalQuantityPeriod
					.addItems(groupByPortForDeclareOrDisport((List<String>) finalQuantityPeriod.getItemIds()));

			// 搴曢儴甯冨眬
			VerticalLayout finalsummaryLayout = new VerticalLayout();
			finalsummaryLayout.setWidth("100%");
			Fppanel.addBottomComponents(finalsummaryLayout, "right");

			// 鎬讳环
			CssLayout fptsLayout = new CssLayout();
			fptsLayout.addStyleName("erp-pr-100");
			fptsLayout.setWidth("100%");
			finalsummaryLayout.addComponent(fptsLayout);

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
			finalunitValueLabel.addStyleName("erp-fs-14 erp-txt-red erp-pull-right erp-mr-10");
			fptsLayout.addComponent(finalunitValueLabel);
			Label finalunitLabel = new Label(StringConstants.Unit_Price);
			finalunitLabel.setWidth("");
			finalunitLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");
			fptsLayout.addComponent(finalunitLabel);

			Label finalUOMValueLabel = new Label(UOMValue);
			finalUOMValueLabel.setWidth("");
			finalUOMValueLabel.addStyleName("erp-fs-14 erp-txt-red erp-pull-right erp-mr-10");
			fptsLayout.addComponent(finalUOMValueLabel);
			Label finalUOMLabel = new Label(StringConstants.UOM);
			finalUOMLabel.setWidth("");
			finalUOMLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");
			fptsLayout.addComponent(finalUOMLabel);

			// 鎸夐挳甯冨眬
			HorizontalLayout faLayout = new HorizontalLayout();
			faLayout.setSpacing(true);
			finalsummaryLayout.addComponent(faLayout);
			finalsummaryLayout.setComponentAlignment(faLayout, Alignment.MIDDLE_RIGHT);

			// 淇濆瓨鎸夐挳
			Button finalSave = new Button(StringConstants.Save_the_changes);
			finalSave.addStyleName("erp-btn erp-primary");
			faLayout.addComponent(finalSave);

			// 鏁版嵁
			Item finalPriceType = new Item();
			finalPriceType.setId(ItemConstants.ITEM_FINAL_PRICE);
			List<ContractResourcePrice> finaltypicalValueList = contractresourcePriceService
					.findByContractResourceAndPriceType(resourceItem, finalPriceType);

			// 鏌ヨ鍑轰环鏍肩殑qp,骞朵复鏃跺瓨璧锋潵
			for (ContractResourcePrice contractResourcePrice : finaltypicalValueList) {
				contractResourcePrice
						.setResourcePriceQps(resourcePriceQPService.findByContractResourcePrice(contractResourcePrice));
			}

			// 琛ㄦ牸
			Table finalPriceTable = buildProvisionalPriceTable(resourceItem, finalparameterPeriod, finalQuantityPeriod,
					finaltypicalValueList, finaltotalValueLabel, finalunitValueLabel, finalPriceType);
			Fppanel.addBodyContent(finalPriceTable);

			BeanItemContainer<ContractResourcePrice> finalPriceContainer = (BeanItemContainer<ContractResourcePrice>) finalPriceTable
					.getContainerDataSource();
			finalPriceContainer.addAll(finaltypicalValueList);
			// 璁剧疆琛ㄦ牸楂樺害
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

			// 璐圭敤 鎸夐挳
			Button finalapprove = new Button(StringConstants.Approve_Price);
			finalapprove.addStyleName("erp-btn erp-primary");
			faLayout.addComponent(finalapprove);

			if (edit) {
				finalapprove.setEnabled(true);
				finalSave.setEnabled(true);
			} else {
				finalapprove.setEnabled(false);
				finalSave.setEnabled(false);
			}

			finalapprove.addClickListener(e -> {
				if (finalparameterPeriod.getValue() == null) {
					NotificationUtil.errorrYellowCenter("Please select a parameter period");
					return;
				}
				if (finalQuantityPeriod.getValue() == null) {
					NotificationUtil.errorrYellowCenter("Please select a  quantity period");
					return;
				}

				List<ContractResourcePrice> typicalValueList = new ArrayList<ContractResourcePrice>();

				for (Iterator<?> iterator = finalPriceTable.getItemIds().iterator(); iterator.hasNext();) {
					ContractResourcePrice contractResourcePrice = (ContractResourcePrice) iterator.next();
					typicalValueList.add(contractResourcePrice);
				}

				if (typicalValueList.size() == 0) {
					NotificationUtil
							.errorrYellowCenter("There is no data in this " + StringConstants.Final_Price + ".");
					return;
				}

				BigDecimal unitPrice = new BigDecimal(finalunitValueLabel.getValue().replaceAll(",", ""));

				BigDecimal unitAmount = new BigDecimal(finaltotalValueLabel.getValue().replaceAll(",", ""));
				//
				//
				List<String> quantityPeriods = new ArrayList<>();
				String quantityComponent = finalQuantityPeriod.getValue().toString();

				//
				if (quantityComponent.equals(StringConstants.ALL_LOAD)
						|| quantityComponent.equals(StringConstants.ALL_ACTUAL)
						|| quantityComponent.equals(StringConstants.ALL_DISPORT_CIQ)
						|| quantityComponent.equals(StringConstants.ALL_DISPORT_SGS)) {
					String separator = resourceComponentService.getSeparatorByQuantityPeriod(quantityComponent);
					for (String quantityPeriod : (List<String>) finalQuantityPeriod.getItemIds()) {
						// 取所有提单
						if (quantityPeriod.contains(separator)) {
							quantityPeriods.add(quantityPeriod);
						}
					}
				} else if (quantityComponent.contains(StringConstants.ALL_DISPORT)) {
					String separator = "|Disport|" + quantityComponent.replace("All Disport ", "");
					for (String quantityPeriod : (List<String>) finalQuantityPeriod.getItemIds()) {
						// 取所有提单
						if (quantityPeriod.contains(separator)) {
							quantityPeriods.add(quantityPeriod);
						}
					}

				} else if (quantityComponent.contains(StringConstants.ALL_DECLARE)) {
					String separator = "|Declare|" + quantityComponent.replace("All Declare ", "");
					for (String quantityPeriod : (List<String>) finalQuantityPeriod.getItemIds()) {
						// 取所有提单
						if (quantityPeriod.contains(separator)) {
							quantityPeriods.add(quantityPeriod);
						}
					}

				} else {
					quantityPeriods.add(quantityComponent);
				}
				//
				ApprovePriceViewWindow approvePriceViewWindow = new ApprovePriceViewWindow(context);
				approvePriceViewWindow.initData(resourceItem, finalparameterPeriod.getValue().toString(),
						finalQuantityPeriod.getValue().toString(), typicalValueList, unitPrice, unitAmount,
						quantityPeriods);
				approvePriceViewWindow.setWidth("800px");
				UI.getCurrent().addWindow(approvePriceViewWindow);

			});

			finalparameterPeriod.addValueChangeListener(e -> {
				UpdatePirce(finalQuantityPeriod, finalPriceContainer, finaltypicalValueList, resourceItem,
						finalparameterPeriod, finaltotalValueLabel, finalunitValueLabel, finalPriceType, UOMValue);
			});

			finalQuantityPeriod.addValueChangeListener(e -> {
				UpdatePirce(finalQuantityPeriod, finalPriceContainer, finaltypicalValueList, resourceItem,
						finalparameterPeriod, finaltotalValueLabel, finalunitValueLabel, finalPriceType, UOMValue);
			});

			// freight 
			ERPPanel freightPanel = new ERPPanel();
			
			boolean freightIsVisible = false;
			if (resourceItem.getIncoterms() != null 
					&& resourceItem.getIncoterms().getId() == ItemEnum.getInstance().INCORTERM_TYPE_FOB.getId()) {
				freightIsVisible = true;
			}
			freightPanel.setVisible(freightIsVisible);
			
			freightPanel.setHeight("");
			freightPanel.setPanelHeight("200");

			freightPanel.setHeader("Commodity:" + resourceItem.getResourceRef());
			mainLayout.addComponent(freightPanel);

			// 鏈€缁堜环鏍�
			Label freightPrice = new Label(StringConstants.Freight_Price);
			freightPanel.addBodyContent(freightPrice);

			// 閫夋嫨
			CssLayout freightLayout = new CssLayout();
			freightLayout.addStyleName("erp-form-group erp-mb-0");
			freightPanel.addHeaderComponents(freightLayout);

			ComboBox freightQuantityPeriod = new ComboBox("Choose Quantity Period: ");
			freightQuantityPeriod.setVisible(false);
			freightLayout.addComponent(freightQuantityPeriod);

			Button freightQuantityPeriodSeletctBtn = new Button("Seletct Quantity Period");
			freightQuantityPeriodSeletctBtn.addStyleName("erp-btn erp-primary");
			freightQuantityPeriodSeletctBtn.setWidth("400px");
			freightLayout.addComponent(freightQuantityPeriodSeletctBtn);
			freightQuantityPeriodSeletctBtn.addClickListener((e) -> {
				QuantityPeriodSelectWindow window = new QuantityPeriodSelectWindow(freightQuantityPeriodSeletctBtn,
						freightQuantityPeriod, contract);
				UI.getCurrent().addWindow(window);
			});

			ComboBox freightparameterPeriod = new ComboBox("Choose Parameter Period: ");
			freightparameterPeriod.setVisible(false);
			freightLayout.addComponent(freightparameterPeriod);

			//
			Button freightparameterPeriodSeletctBtn = new Button("Seletct Parameter Period");
			freightparameterPeriodSeletctBtn.addStyleName("erp-btn erp-primary");
			freightparameterPeriodSeletctBtn.setWidth("400px");
			freightLayout.addComponent(freightparameterPeriodSeletctBtn);
			freightparameterPeriodSeletctBtn.addClickListener((e) -> {
				QuantityPeriodSelectWindow window = new QuantityPeriodSelectWindow(freightparameterPeriodSeletctBtn,
						freightparameterPeriod, contract);
				UI.getCurrent().addWindow(window);
			});

			for (String name : ComponentNamelist) {
				freightQuantityPeriod.addItem(name);
				freightparameterPeriod.addItem(name);
			}

			//if (contract.getRoleId().getId() == ItemConstants.ITEM_ROLE_BUYER) {
				// 在数量类型上添加按总提单量类型
				freightQuantityPeriod.addItem(StringConstants.ALL_ACTUAL);
				freightQuantityPeriod.addItem(StringConstants.ALL_LOAD);
				freightQuantityPeriod.addItem(StringConstants.ALL_DISPORT_CIQ);
				freightQuantityPeriod.addItem(StringConstants.ALL_DISPORT_SGS);
			//}

			for (String name : ComponentDelearNamelist) {
				freightQuantityPeriod.addItem(name);
			}

			// 在添加了所有的选择项之后，再处理Disport And Delear按Port分选
			freightQuantityPeriod
					.addItems(groupByPortForDeclareOrDisport((List<String>) freightQuantityPeriod.getItemIds()));

			// 搴曢儴甯冨眬
			VerticalLayout freightSummaryLayout = new VerticalLayout();
			freightSummaryLayout.setWidth("100%");
			freightPanel.addBottomComponents(freightSummaryLayout, "right");

			// 鎬讳环
			CssLayout freightTotalLayout = new CssLayout();
			freightTotalLayout.addStyleName("erp-pr-100");
			freightTotalLayout.setWidth("100%");
			freightSummaryLayout.addComponent(freightTotalLayout);

			Label freightTotalValueLabel = new Label("0.00");
			freightTotalValueLabel.setWidth("");
			freightTotalValueLabel.addStyleName("erp-fs-14 erp-txt-red erp-pull-right");
			freightTotalLayout.addComponent(freightTotalValueLabel);
			Label freightTotalLabel = new Label("Total Price: ");
			freightTotalLabel.setWidth("");
			freightTotalLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");
			freightTotalLayout.addComponent(freightTotalLabel);

			Label freightUnitValueLabel = new Label("0.00");
			freightUnitValueLabel.setWidth("");
			freightUnitValueLabel.addStyleName("erp-fs-14 erp-txt-red erp-pull-right erp-mr-10");
			freightTotalLayout.addComponent(freightUnitValueLabel);
			Label freightUnitLabel = new Label(StringConstants.Unit_Price);
			freightUnitLabel.setWidth("");
			freightUnitLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");
			freightTotalLayout.addComponent(freightUnitLabel);

			Label freightUOMValueLabel = new Label(UOMValue);
			freightUOMValueLabel.setWidth("");
			freightUOMValueLabel.addStyleName("erp-fs-14 erp-txt-red erp-pull-right erp-mr-10");
			freightTotalLayout.addComponent(freightUOMValueLabel);
			Label freightUOMLabel = new Label(StringConstants.UOM);
			freightUOMLabel.setWidth("");
			freightUOMLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");
			freightTotalLayout.addComponent(freightUOMLabel);

			// 鎸夐挳甯冨眬
			HorizontalLayout freightALayout = new HorizontalLayout();
			freightALayout.setSpacing(true);
			freightSummaryLayout.addComponent(freightALayout);
			freightSummaryLayout.setComponentAlignment(freightALayout, Alignment.MIDDLE_RIGHT);

			// 淇濆瓨鎸夐挳
			Button freightSave = new Button(StringConstants.Save_the_changes);
			freightSave.addStyleName("erp-btn erp-primary");
			freightALayout.addComponent(freightSave);

			// 鏁版嵁
			Item freightPriceType = ItemEnum.getInstance().FREIGHT_PRICE.getItem();
			List<ContractResourcePrice> freightTypicalValueList = contractresourcePriceService
					.findByContractResourceAndPriceType(resourceItem, freightPriceType);

			// 鏌ヨ鍑轰环鏍肩殑qp,骞朵复鏃跺瓨璧锋潵
			for (ContractResourcePrice contractResourcePrice : freightTypicalValueList) {
				contractResourcePrice
						.setResourcePriceQps(resourcePriceQPService.findByContractResourcePrice(contractResourcePrice));
			}

			// 琛ㄦ牸
			Table freightPriceTable = buildProvisionalPriceTable(resourceItem, freightparameterPeriod, freightQuantityPeriod,
					freightTypicalValueList, freightTotalValueLabel, freightUnitValueLabel, freightPriceType);
			freightPanel.addBodyContent(freightPriceTable);

			BeanItemContainer<ContractResourcePrice> freightPriceContainer = 
					(BeanItemContainer<ContractResourcePrice>) freightPriceTable.getContainerDataSource();
			
			freightPriceContainer.addAll(freightTypicalValueList);
			// 璁剧疆琛ㄦ牸楂樺害
			freightPriceTable.setPageLength(freightPriceContainer.size());

			freightSave.addClickListener(e -> {
				if (freightTypicalValueList.size() == 0) {
					return;
				}
				for (ContractResourcePrice contractResourcePrice : freightTypicalValueList) {
					saveContractResourcePrice(contractResourcePrice);
				}
				NotificationUtil.success("Save OK");
			});

			// 璐圭敤 鎸夐挳
			Button freightApprove = new Button(StringConstants.Approve_Price);
			freightApprove.addStyleName("erp-btn erp-primary");
			freightALayout.addComponent(freightApprove);

			if (edit) {
				freightApprove.setEnabled(true);
				freightSave.setEnabled(true);
			} else {
				freightApprove.setEnabled(false);
				freightSave.setEnabled(false);
			}

			freightApprove.addClickListener(e -> {
				if (freightparameterPeriod.getValue() == null) {
					NotificationUtil.errorrYellowCenter("Please select a parameter period");
					return;
				}
				if (freightQuantityPeriod.getValue() == null) {
					NotificationUtil.errorrYellowCenter("Please select a  quantity period");
					return;
				}

				List<ContractResourcePrice> typicalValueList = new ArrayList<ContractResourcePrice>();

				for (Iterator<?> iterator = freightPriceTable.getItemIds().iterator(); iterator.hasNext();) {
					ContractResourcePrice contractResourcePrice = (ContractResourcePrice) iterator.next();
					typicalValueList.add(contractResourcePrice);
				}

				if (typicalValueList.size() == 0) {
					NotificationUtil
							.errorrYellowCenter("There is no data in this " + StringConstants.Final_Price + ".");
					return;
				}

				BigDecimal unitPrice = new BigDecimal(freightUnitValueLabel.getValue().replaceAll(",", ""));

				BigDecimal unitAmount = new BigDecimal(freightTotalValueLabel.getValue().replaceAll(",", ""));
				//
				//
				List<String> quantityPeriods = new ArrayList<>();
				String quantityComponent = freightQuantityPeriod.getValue().toString();

				//
				if (quantityComponent.equals(StringConstants.ALL_LOAD)
						|| quantityComponent.equals(StringConstants.ALL_ACTUAL)
						|| quantityComponent.equals(StringConstants.ALL_DISPORT_CIQ)
						|| quantityComponent.equals(StringConstants.ALL_DISPORT_SGS)) {
					String separator = resourceComponentService.getSeparatorByQuantityPeriod(quantityComponent);
					for (String quantityPeriod : (List<String>) freightQuantityPeriod.getItemIds()) {
						// 取所有提单
						if (quantityPeriod.contains(separator)) {
							quantityPeriods.add(quantityPeriod);
						}
					}
				} else if (quantityComponent.contains(StringConstants.ALL_DISPORT)) {
					String separator = "|Disport|" + quantityComponent.replace("All Disport ", "");
					for (String quantityPeriod : (List<String>) freightQuantityPeriod.getItemIds()) {
						// 取所有提单
						if (quantityPeriod.contains(separator)) {
							quantityPeriods.add(quantityPeriod);
						}
					}

				} else if (quantityComponent.contains(StringConstants.ALL_DECLARE)) {
					String separator = "|Declare|" + quantityComponent.replace("All Declare ", "");
					for (String quantityPeriod : (List<String>) freightQuantityPeriod.getItemIds()) {
						// 取所有提单
						if (quantityPeriod.contains(separator)) {
							quantityPeriods.add(quantityPeriod);
						}
					}

				} else {
					quantityPeriods.add(quantityComponent);
				}
				//
				ApprovePriceViewWindow approvePriceViewWindow = new ApprovePriceViewWindow(context);
				approvePriceViewWindow.initData(resourceItem, freightparameterPeriod.getValue().toString(),
						freightQuantityPeriod.getValue().toString(), typicalValueList, unitPrice, unitAmount,
						quantityPeriods);
				approvePriceViewWindow.setWidth("800px");
				UI.getCurrent().addWindow(approvePriceViewWindow);

			});

			freightparameterPeriod.addValueChangeListener(e -> {
				UpdatePirce(freightQuantityPeriod, freightPriceContainer, freightTypicalValueList, resourceItem,
						freightparameterPeriod, freightTotalValueLabel, freightUnitValueLabel, freightPriceType, UOMValue);
			});

			freightQuantityPeriod.addValueChangeListener(e -> {
				UpdatePirce(freightQuantityPeriod, freightPriceContainer, freightTypicalValueList, resourceItem,
						freightparameterPeriod, freightTotalValueLabel, freightUnitValueLabel, freightPriceType, UOMValue);
			});
			
			//Commission 
			ERPPanel CommissionPanel = new ERPPanel();
				
			CommissionPanel.setHeight("");
			CommissionPanel.setPanelHeight("200");

			CommissionPanel.setHeader("Commodity:" + resourceItem.getResourceRef());
			mainLayout.addComponent(CommissionPanel);

			// 鏈€缁堜环鏍�
			Label commissionPrice = new Label(StringConstants.commission);
			CommissionPanel.addBodyContent(commissionPrice);

			// 閫夋嫨
			CssLayout commissionLayout = new CssLayout();
			commissionLayout.addStyleName("erp-form-group erp-mb-0");
			CommissionPanel.addHeaderComponents(commissionLayout);

			ComboBox commissionQuantityPeriod = new ComboBox("Choose Quantity Period: ");
			commissionQuantityPeriod.setVisible(false);
			commissionLayout.addComponent(commissionQuantityPeriod);

			Button commissionQuantityPeriodSeletctBtn = new Button("Seletct Quantity Period");
			commissionQuantityPeriodSeletctBtn.addStyleName("erp-btn erp-primary");
			commissionQuantityPeriodSeletctBtn.setWidth("400px");
			commissionLayout.addComponent(commissionQuantityPeriodSeletctBtn);
			commissionQuantityPeriodSeletctBtn.addClickListener((e) -> {
				QuantityPeriodSelectWindow window = new QuantityPeriodSelectWindow(commissionQuantityPeriodSeletctBtn,
						commissionQuantityPeriod, contract);
				UI.getCurrent().addWindow(window);
			});

			ComboBox commissionparameterPeriod = new ComboBox("Choose Parameter Period: ");
			commissionparameterPeriod.setVisible(false);
			commissionLayout.addComponent(commissionparameterPeriod);

			//
			Button commissionparameterPeriodSeletctBtn = new Button("Seletct Parameter Period");
			commissionparameterPeriodSeletctBtn.addStyleName("erp-btn erp-primary");
			commissionparameterPeriodSeletctBtn.setWidth("400px");
			commissionLayout.addComponent(commissionparameterPeriodSeletctBtn);
			commissionparameterPeriodSeletctBtn.addClickListener((e) -> {
				QuantityPeriodSelectWindow window = new QuantityPeriodSelectWindow(commissionparameterPeriodSeletctBtn,
						commissionparameterPeriod, contract);
				UI.getCurrent().addWindow(window);
			});

			for (String name : ComponentNamelist) {
				commissionQuantityPeriod.addItem(name);
				commissionparameterPeriod.addItem(name);
			}

			//if (contract.getRoleId().getId() == ItemConstants.ITEM_ROLE_BUYER) {
				// 在数量类型上添加按总提单量类型
				commissionQuantityPeriod.addItem(StringConstants.ALL_ACTUAL);
				commissionQuantityPeriod.addItem(StringConstants.ALL_LOAD);
				commissionQuantityPeriod.addItem(StringConstants.ALL_DISPORT_CIQ);
				commissionQuantityPeriod.addItem(StringConstants.ALL_DISPORT_SGS);
			//}

			for (String name : ComponentDelearNamelist) {
				commissionQuantityPeriod.addItem(name);
			}

			// 在添加了所有的选择项之后，再处理Disport And Delear按Port分选
			commissionQuantityPeriod
					.addItems(groupByPortForDeclareOrDisport((List<String>) commissionQuantityPeriod.getItemIds()));

			// 搴曢儴甯冨眬
			VerticalLayout commissionSummaryLayout = new VerticalLayout();
			commissionSummaryLayout.setWidth("100%");
			CommissionPanel.addBottomComponents(commissionSummaryLayout, "right");

			// 鎬讳环
			CssLayout commissionTotalLayout = new CssLayout();
			commissionTotalLayout.addStyleName("erp-pr-100");
			commissionTotalLayout.setWidth("100%");
			commissionSummaryLayout.addComponent(commissionTotalLayout);

			Label commissionTotalValueLabel = new Label("0.00");
			commissionTotalValueLabel.setWidth("");
			commissionTotalValueLabel.addStyleName("erp-fs-14 erp-txt-red erp-pull-right");
			commissionTotalLayout.addComponent(commissionTotalValueLabel);
			Label commissionTotalLabel = new Label("Total Price: ");
			commissionTotalLabel.setWidth("");
			commissionTotalLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");
			commissionTotalLayout.addComponent(commissionTotalLabel);

			Label commissionUnitValueLabel = new Label("0.00");
			commissionUnitValueLabel.setWidth("");
			commissionUnitValueLabel.addStyleName("erp-fs-14 erp-txt-red erp-pull-right erp-mr-10");
			commissionTotalLayout.addComponent(commissionUnitValueLabel);
			Label commissionUnitLabel = new Label(StringConstants.Unit_Price);
			commissionUnitLabel.setWidth("");
			commissionUnitLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");
			commissionTotalLayout.addComponent(commissionUnitLabel);

			Label commissionUOMValueLabel = new Label(UOMValue);
			commissionUOMValueLabel.setWidth("");
			commissionUOMValueLabel.addStyleName("erp-fs-14 erp-txt-red erp-pull-right erp-mr-10");
			commissionTotalLayout.addComponent(commissionUOMValueLabel);
			Label commissionUOMLabel = new Label(StringConstants.UOM);
			commissionUOMLabel.setWidth("");
			commissionUOMLabel.addStyleName("erp-fs-14 erp-pull-right erp-mr-10");
			commissionTotalLayout.addComponent(commissionUOMLabel);

			// 鎸夐挳甯冨眬
			HorizontalLayout commissionALayout = new HorizontalLayout();
			commissionALayout.setSpacing(true);
			commissionSummaryLayout.addComponent(commissionALayout);
			commissionSummaryLayout.setComponentAlignment(commissionALayout, Alignment.MIDDLE_RIGHT);

			// 淇濆瓨鎸夐挳
			Button commissionSave = new Button(StringConstants.Save_the_changes);
			commissionSave.addStyleName("erp-btn erp-primary");
			commissionALayout.addComponent(commissionSave);

			// 鏁版嵁
			Item commissionPriceType = ItemEnum.getInstance().COMMISION_PRICE.getItem();
			List<ContractResourcePrice> commissionTypicalValueList = contractresourcePriceService
					.findByContractResourceAndPriceType(resourceItem, commissionPriceType);

			// 鏌ヨ鍑轰环鏍肩殑qp,骞朵复鏃跺瓨璧锋潵
			for (ContractResourcePrice contractResourcePrice : commissionTypicalValueList) {
				contractResourcePrice
						.setResourcePriceQps(resourcePriceQPService.findByContractResourcePrice(contractResourcePrice));
			}

			// 琛ㄦ牸
			Table commissionPriceTable = buildProvisionalPriceTable(resourceItem, commissionparameterPeriod, commissionQuantityPeriod,
					commissionTypicalValueList, commissionTotalValueLabel, commissionUnitValueLabel, commissionPriceType);
			CommissionPanel.addBodyContent(commissionPriceTable);

			BeanItemContainer<ContractResourcePrice> commissionPriceContainer = 
					(BeanItemContainer<ContractResourcePrice>) commissionPriceTable.getContainerDataSource();
			
			commissionPriceContainer.addAll(commissionTypicalValueList);
			// 璁剧疆琛ㄦ牸楂樺害
			commissionPriceTable.setPageLength(freightPriceContainer.size());

			commissionSave.addClickListener(e -> {
				if (commissionTypicalValueList.size() == 0) {
					return;
				}
				for (ContractResourcePrice contractResourcePrice : commissionTypicalValueList) {
					saveContractResourcePrice(contractResourcePrice);
				}
				NotificationUtil.success("Save OK");
			});

			// 璐圭敤 鎸夐挳
			Button commissionApprove = new Button(StringConstants.Approve_Price);
			commissionApprove.addStyleName("erp-btn erp-primary");
			commissionALayout.addComponent(commissionApprove);

			if (edit) {
				commissionApprove.setEnabled(true);
				commissionSave.setEnabled(true);
			} else {
				commissionApprove.setEnabled(false);
				commissionSave.setEnabled(false);
			}

			commissionApprove.addClickListener(e -> {
				if (commissionparameterPeriod.getValue() == null) {
					NotificationUtil.errorrYellowCenter("Please select a parameter period");
					return;
				}
				if (commissionQuantityPeriod.getValue() == null) {
					NotificationUtil.errorrYellowCenter("Please select a  quantity period");
					return;
				}

				List<ContractResourcePrice> typicalValueList = new ArrayList<ContractResourcePrice>();

				for (Iterator<?> iterator = commissionPriceTable.getItemIds().iterator(); iterator.hasNext();) {
					ContractResourcePrice contractResourcePrice = (ContractResourcePrice) iterator.next();
					typicalValueList.add(contractResourcePrice);
				}

				if (typicalValueList.size() == 0) {
					NotificationUtil
							.errorrYellowCenter("There is no data in this " + StringConstants.Final_Price + ".");
					return;
				}

				BigDecimal unitPrice = new BigDecimal(commissionUnitValueLabel.getValue().replaceAll(",", ""));

				BigDecimal unitAmount = new BigDecimal(commissionTotalValueLabel.getValue().replaceAll(",", ""));
				//
				//
				List<String> quantityPeriods = new ArrayList<>();
				String quantityComponent = commissionQuantityPeriod.getValue().toString();

				//
				if (quantityComponent.equals(StringConstants.ALL_LOAD)
						|| quantityComponent.equals(StringConstants.ALL_ACTUAL)
						|| quantityComponent.equals(StringConstants.ALL_DISPORT_CIQ)
						|| quantityComponent.equals(StringConstants.ALL_DISPORT_SGS)) {
					String separator = resourceComponentService.getSeparatorByQuantityPeriod(quantityComponent);
					for (String quantityPeriod : (List<String>) commissionQuantityPeriod.getItemIds()) {
						// 取所有提单
						if (quantityPeriod.contains(separator)) {
							quantityPeriods.add(quantityPeriod);
						}
					}
				} else if (quantityComponent.contains(StringConstants.ALL_DISPORT)) {
					String separator = "|Disport|" + quantityComponent.replace("All Disport ", "");
					for (String quantityPeriod : (List<String>) commissionQuantityPeriod.getItemIds()) {
						// 取所有提单
						if (quantityPeriod.contains(separator)) {
							quantityPeriods.add(quantityPeriod);
						}
					}

				} else if (quantityComponent.contains(StringConstants.ALL_DECLARE)) {
					String separator = "|Declare|" + quantityComponent.replace("All Declare ", "");
					for (String quantityPeriod : (List<String>) commissionQuantityPeriod.getItemIds()) {
						// 取所有提单
						if (quantityPeriod.contains(separator)) {
							quantityPeriods.add(quantityPeriod);
						}
					}

				} else {
					quantityPeriods.add(quantityComponent);
				}
				//
				ApprovePriceViewWindow approvePriceViewWindow = new ApprovePriceViewWindow(context);
				approvePriceViewWindow.initData(resourceItem, commissionparameterPeriod.getValue().toString(),
						commissionQuantityPeriod.getValue().toString(), typicalValueList, unitPrice, unitAmount,
						quantityPeriods);
				approvePriceViewWindow.setWidth("800px");
				UI.getCurrent().addWindow(approvePriceViewWindow);

			});

			commissionparameterPeriod.addValueChangeListener(e -> {
				UpdatePirce(commissionQuantityPeriod, commissionPriceContainer, commissionTypicalValueList, resourceItem,
						commissionparameterPeriod, commissionTotalValueLabel, commissionUnitValueLabel, commissionPriceType, UOMValue);
			});

			commissionQuantityPeriod.addValueChangeListener(e -> {
				UpdatePirce(commissionQuantityPeriod, commissionPriceContainer, commissionTypicalValueList, resourceItem,
						commissionparameterPeriod, commissionTotalValueLabel, commissionUnitValueLabel, commissionPriceType, UOMValue);
			});
			
		}
		

		forecasPriceTable.setPageLength(forecasPriceTable.getItemIds().size());

		// 设置列脚的汇总值
		forecasPriceTable.setColumnFooter("blRef", "SUM");
		forecasPriceTable.setColumnFooter("proTotal", currencyName + " " + FormatUtil.formatBigDecimal(provisionalSum));
		forecasPriceTable.setColumnFooter("MTDTotal", currencyName + " " + FormatUtil.formatBigDecimal(mtdSum));
		forecasPriceTable.setColumnFooter("finalTotal", currencyName + " " + FormatUtil.formatBigDecimal(finalSum));

	}

	// 从重量指标选项中解析出相应的Declare, Disport的港口，such as: All Declare HuangChengGang
	private List<String> groupByPortForDeclareOrDisport(List<String> componentNamelist) {
		String declare = "Declare";
		String disport = "Disport";
		Map<String, Set<String>> stageMap = new HashMap<>();

		for (String componentName : componentNamelist) {
			String stage = null;
			if (componentName.contains(declare)) {
				stage = declare;
			} else if (componentName.contains(disport)) {
				stage = disport;
			} else {
				continue;
			}

			int index = componentName.lastIndexOf("|");
			// 排除掉类似All Disport SGS的情况
			if (index == -1)
				continue;

			if (!stageMap.containsKey(stage)) {
				stageMap.put(stage, new HashSet<>());
			}
			Set<String> set = stageMap.get(stage);

			set.add(componentName.substring(index + 1));
		}

		List<String> items = new ArrayList<>();
		for (Entry<String, Set<String>> entry : stageMap.entrySet()) {
			for (String port : entry.getValue()) {
				items.add("All " + entry.getKey() + " " + port);
			}
		}
		return items;
	}

	private Table buildProvisionalPriceTable(Contractresource resource, ComboBox parameterPeriod,
			ComboBox quantityPeriod, List<ContractResourcePrice> contractResourcePrices, Label totalValueLabel,
			Label unitValueLabel, Item priceType) {

		Table table = new Table();
		table.setWidth("100%");
		table.addStyleName("erp-table erp-table-striped erp-mb-10");
		table.addStyleName("components-inside");

		table.setColumnHeader("componentName", StringConstants.COMPONENT_NAME);
		table.setColumnHeader("componentDetail", StringConstants.Formula);
		table.setColumnHeader("precision", StringConstants.PRECISION);
		table.setColumnHeader("uom", StringConstants.UOM);
		table.setColumnHeader("calculate", StringConstants.Calculate);
		table.setColumnHeader("value", StringConstants.Unit_Value);
		table.setColumnHeader("totalValue", StringConstants.Total_Value);
		table.setColumnHeader("action", StringConstants.ACTION);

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

		table.addGeneratedColumn("calculate", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractResourcePrice contractResourcePrice = (ContractResourcePrice) itemId;
				return new Label(contractResourcePrice.getCalculateExpress());
			}
		});

		table.addGeneratedColumn("value", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				DecimalFormat decimalFormat = new DecimalFormat("#,##0.0000");
				ContractResourcePrice contractResourcePrice = (ContractResourcePrice) itemId;
				if (contractResourcePrice.getValue() == null) {
					return null;
				}

				BigDecimal price = contractResourcePrice.getValue().setScale(contractResourcePrice.getPrecision(),
						BigDecimal.ROUND_HALF_UP);
				return new Label(price.toString());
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

					List<String> quantityPeriods = new ArrayList<>();
					String quantityComponent = quantityPeriod.getValue().toString();

					if (quantityComponent.equals(StringConstants.ALL_LOAD)
							|| quantityComponent.equals(StringConstants.ALL_ACTUAL)
							|| quantityComponent.equals(StringConstants.ALL_DISPORT_CIQ)
							|| quantityComponent.equals(StringConstants.ALL_DISPORT_SGS)) {
						String separator = resourceComponentService.getSeparatorByQuantityPeriod(quantityComponent);
						for (String quantityPeriod : (List<String>) quantityPeriod.getItemIds()) {
							// 取所有提单
							if (quantityPeriod.contains(separator)) {
								quantityPeriods.add(quantityPeriod);
							}
						}
					} else if (quantityComponent.contains(StringConstants.ALL_DISPORT)) {
						String separator = "|Disport|" + quantityComponent.replace("All Disport ", "");
						for (String quantityPeriod : (List<String>) quantityPeriod.getItemIds()) {
							// 取所有提单
							if (quantityPeriod.contains(separator)) {
								quantityPeriods.add(quantityPeriod);
							}
						}

					} else if (quantityComponent.contains(StringConstants.ALL_DECLARE)) {
						String separator = "|Declare|" + quantityComponent.replace("All Declare ", "");
						for (String quantityPeriod : (List<String>) quantityPeriod.getItemIds()) {
							// 取所有提单
							if (quantityPeriod.contains(separator)) {
								quantityPeriods.add(quantityPeriod);
							}
						}

					} else {
						quantityPeriods.add(quantityComponent);
					}

					ViewPriceComponentDetailWindow viewPriceComponentDetailWindow = new ViewPriceComponentDetailWindow(
							context, true);
					viewPriceComponentDetailWindow.initData(contractResourcePrice,
							parameterPeriod.getValue().toString(), quantityPeriod.getValue().toString(),
							quantityPeriods);
					UI.getCurrent().addWindow(viewPriceComponentDetailWindow);
					viewPriceComponentDetailWindow.addCloseListener(new CloseListener() {
						@Override
						public void windowClose(CloseEvent e) {
							String UOMValue = resource.getPriceUint() == null ? "" : resource.getPriceUint().getName();
							UpdatePirce(quantityPeriod, container, contractResourcePrices, resource, parameterPeriod,
									totalValueLabel, unitValueLabel, priceType, UOMValue);
						}
					});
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
							String UOMValue = resource.getPriceUint() == null ? "" : resource.getPriceUint().getName();
							UpdatePirce(quantityPeriod, container, contractResourcePrices, resource, parameterPeriod,
									totalValueLabel, unitValueLabel, priceType, UOMValue);
						}
					});

				});
				return operationLayout;
			}
		});

		table.setVisibleColumns("componentName", "componentDetail", "precision", "uom", "calculate", "value",
				"totalValue", "action");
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

	// Declare Quantity
	private void handleDeclareQuantity(ComboBox provisionalparameterPeriod, String componentName,
			Contractresource resourceItem, PriceIndex priceIndex, PriceIndex priceIndexDMT, PriceIndex priceIndexWater,
			Map<String, ResourceComponent> resourceComponents, Map<String, ResourceComponent> resourceDMTComponents) {
		List<Ladingbill> bllist = blResourceMappingService.findBLByResource(resourceItem);
		ResourceComponent resourceComponent = new ResourceComponent();
		for (Ladingbill ladingbill : bllist) {
			Boolean get = false;
			// 合同类型：买盘、卖盘
			Boolean isSell = resourceItem.getContract().getRoleId().getId().equals(ItemConstants.ITEM_ROLE_SELLER);
			if (isSell) {// 卖盘
				List<BLDDMapping> bLDDMappings = blDDMappingService.findByBl(ladingbill);
				for (BLDDMapping bLDDMapping : bLDDMappings) {
					String DDpropertyName = ladingbill.getBlRef() + "|Declare|"
							+ bLDDMapping.getDisportDeclaration().getPort().getName();
					if (componentName.contains(ladingbill.getBlRef())
							&& componentName.contains(bLDDMapping.getDisportDeclaration().getPort().getName())) {
						resourceComponent.setContractresource(resourceItem);
						resourceComponent.setPriceComponent(priceIndex);
						resourceComponent.setValue(bLDDMapping.getAmount());
						resourceComponent.setDisportDeclaration(bLDDMapping.getDisportDeclaration());
						resourceComponent.setBl(ladingbill);
						get = true;
						break;
					}
				}
			} else {// 买盘
				// 获取买盘提单对应的出口提单
				List<Ladingbill> ladingbills = blMappingService.findByParentBL(ladingbill);
				for (Ladingbill templadingbill : ladingbills) {
					List<BLDDMapping> bLDDMappings = blDDMappingService.findByBl(templadingbill);
					for (BLDDMapping bLDDMapping : bLDDMappings) {
						if (componentName.contains(templadingbill.getBlRef())
								&& componentName.contains(bLDDMapping.getDisportDeclaration().getPort().getName())) {
							resourceComponent.setContractresource(resourceItem);
							resourceComponent.setPriceComponent(priceIndex);
							resourceComponent.setValue(bLDDMapping.getAmount());
							resourceComponent.setDisportDeclaration(bLDDMapping.getDisportDeclaration());
							resourceComponent.setBl(ladingbill);
							get = true;
							break;
						}
					}
					if (get) {
						break;
					}
				}
			}
			if (get) {
				break;
			}
		}

		if (resourceComponent.getValue() != null) {
			resourceComponents.put(componentName, resourceComponent);
			ResourceComponent resourceWaterComponent = resourceComponentService
					.findByContractresourceAndComponentNameAndPriceComponent(resourceItem,
							provisionalparameterPeriod.getValue().toString(), priceIndexWater);
			BigDecimal DMTTemp = new BigDecimal("0");
			DMTTemp = resourceComponent.getValue()
					.multiply(new BigDecimal("100").subtract(resourceWaterComponent.getValue()))
					.divide(new BigDecimal("100"), 3, BigDecimal.ROUND_HALF_UP);
			ResourceComponent resourceDMTComponent = new ResourceComponent();
			resourceDMTComponent.setContractresource(resourceItem);
			resourceDMTComponent.setPriceComponent(priceIndexDMT);
			resourceDMTComponent.setValue(DMTTemp);
			resourceDMTComponents.put(componentName, resourceDMTComponent);
		}
	}

	// 褰撻€夋嫨浜哖eriod锛屼細瑙﹀彂璇ュ嚱鏁拌繘琛岃绠梫alue銆乼otalValue
	private void UpdatePirce(ComboBox provisionalQuantityPeriod, BeanItemContainer<ContractResourcePrice> container,
			List<ContractResourcePrice> contractResourcePrices, Contractresource resourceItem,
			ComboBox provisionalparameterPeriod, Label totalValueLabel, Label unitValueLabel, Item priceType,
			String uintSettlement) {
		// 绌哄垽鏂�
		if (provisionalQuantityPeriod.getValue() == null || provisionalparameterPeriod.getValue() == null) {
			return;
		}

		// -----------------------璁＄畻WMTamount銆丏MTamount-----------------

		// 总额（所有价格公式的总额）
		BigDecimal totalValue = new BigDecimal("0.0");
		// 单价（所有价格公司的总单价）
		BigDecimal unitPrice = new BigDecimal("0.0");

		DecimalFormat decimalFormat = new DecimalFormat("###,###,###,###,##0.00###");

		PriceIndex priceIndex = priceComponentService.findByComponentCode("WMT");

		PriceIndex priceIndexDMT = priceComponentService.findByComponentCode("DMT");

		PriceIndex priceIndexWater = priceComponentService.findByComponentCode("Moisture");

		// 获取选中的重量类型
		String componentName = (String) provisionalQuantityPeriod.getValue();

		// 类型所对应的值，类型：湿吨值
		Map<String, ResourceComponent> resourceComponents = new HashMap<>();

		Map<String, ResourceComponent> resourceDMTComponents = new HashMap<>();
		
		System.out.println("componentName:"+componentName);

		if (componentName.equals(StringConstants.ALL_LOAD) || componentName.equals(StringConstants.ALL_ACTUAL)
				|| componentName.equals(StringConstants.ALL_DISPORT_CIQ)
				|| componentName.equals(StringConstants.ALL_DISPORT_SGS)) {

			String separator = resourceComponentService.getSeparatorByQuantityPeriod(componentName);
			List<String> quantityPeriods = (List<String>) provisionalQuantityPeriod.getItemIds();
			for (String quantityPeriod : quantityPeriods) {
				// 取所有提单
				if (quantityPeriod.contains(separator)) {
					ResourceComponent resourceComponent = resourceComponentService
							.findByContractresourceAndComponentNameAndPriceComponent(resourceItem, quantityPeriod,
									priceIndex);
					if(resourceComponent!=null){
						resourceComponents.put(quantityPeriod, resourceComponent);
					}
					ResourceComponent resourceDMTComponent = resourceComponentService
							.findByContractresourceAndComponentNameAndPriceComponent(resourceItem, quantityPeriod,
									priceIndexDMT);
					if(resourceDMTComponent!=null){
						resourceDMTComponents.put(quantityPeriod, resourceDMTComponent);
					}
				}
			}
		} else if (componentName.contains(StringConstants.ALL_DISPORT)) {
			// separator = "|Declare|portName"
			String separator = "|Disport|" + componentName.replace("All Disport ", "");
			List<String> quantityPeriods = (List<String>) provisionalQuantityPeriod.getItemIds();
			for (String quantityPeriod : quantityPeriods) {
				// 取所有提单
				if (quantityPeriod.contains(separator)) {
					ResourceComponent resourceComponent = resourceComponentService
							.findByContractresourceAndComponentNameAndPriceComponent(resourceItem, quantityPeriod,
									priceIndex);
					resourceComponents.put(quantityPeriod, resourceComponent);
					ResourceComponent resourceDMTComponent = resourceComponentService
							.findByContractresourceAndComponentNameAndPriceComponent(resourceItem, quantityPeriod,
									priceIndexDMT);
					resourceDMTComponents.put(quantityPeriod, resourceDMTComponent);
				}
			}

		} else if (componentName.contains(StringConstants.ALL_DECLARE)) {
			String separator = "|Declare|" + componentName.replace("All Declare ", "");
			List<String> quantityPeriods = (List<String>) provisionalQuantityPeriod.getItemIds();
			for (String quantityPeriod : quantityPeriods) {
				if (quantityPeriod.contains(separator)) {
					handleDeclareQuantity(provisionalparameterPeriod, quantityPeriod, resourceItem, priceIndex,
							priceIndexDMT, priceIndexWater, resourceComponents, resourceDMTComponents);
				}
			}

		} else if (componentName.contains("|Declare|")) {
			handleDeclareQuantity(provisionalparameterPeriod, componentName, resourceItem, priceIndex, priceIndexDMT,
					priceIndexWater, resourceComponents, resourceDMTComponents);
		} else {
			ResourceComponent resourceComponent = resourceComponentService
					.findByContractresourceAndComponentNameAndPriceComponent(resourceItem, componentName, priceIndex);
			System.out.println("resourceComponent"+resourceComponent.getComponentValueStage()+"|"+resourceComponent.getPriceComponent().getComponentCode());
			resourceComponents.put(componentName, resourceComponent);
			ResourceComponent resourceDMTComponent = resourceComponentService
					.findByContractresourceAndComponentNameAndPriceComponent(resourceItem, componentName,
							priceIndexDMT);
			resourceDMTComponents.put(componentName, resourceDMTComponent);

		}

		// 声明总干吨、总湿吨
		BigDecimal WMTamount = new BigDecimal(0);
		BigDecimal DMTamount = new BigDecimal(0);

		for (Entry<String, ResourceComponent> entry : resourceComponents.entrySet()) {
			ResourceComponent resourceComponentValue = entry.getValue();
			if (resourceComponentValue != null && resourceComponentValue.getValue() != null)
				WMTamount = WMTamount.add(resourceComponentValue.getValue());
		}

		for (Entry<String, ResourceComponent> entry : resourceDMTComponents.entrySet()) {
			ResourceComponent resourceComponentValue = entry.getValue();
			if (resourceComponentValue != null && resourceComponentValue.getValue() != null)
				DMTamount = DMTamount.add(resourceComponentValue.getValue());
		}

		// -----------------------
		for (ContractResourcePrice contractResourcePrice : contractResourcePrices) {

			// 计算单价
			Pair returnValue = expressionCalculateService.getPrice(contractResourcePrice,provisionalparameterPeriod.getValue().toString());
			BigDecimal unitvalue = (BigDecimal) returnValue.getValue();
			contractResourcePrice.setCalculateExpress((String) returnValue.getKey());
			Integer precision = contractResourcePrice.getPrecision() == null ? 0 : contractResourcePrice.getPrecision();
			// 对单价进行精度调整

			unitvalue = unitvalue.setScale(precision, BigDecimal.ROUND_HALF_UP);
			// 设置单价value
			contractResourcePrice.setValue(unitvalue);

			BigDecimal quantity = new BigDecimal("0.0");
			// 铁指标（系数）
			BigDecimal unit = new BigDecimal("1.0");
			BigDecimal totalamount = new BigDecimal("0.0");
			PriceIndex feIndex = priceComponentService.findByComponentCode("Fe");

			if (contractResourcePrice.getUomType().getName().equals("Total")) {
				quantity = new BigDecimal("1");
			} else {
				if (resourceComponents.size() > 0) {
					if (contractResourcePrice.getUomType().getName().startsWith("WMT")) {
						for (Entry<String, ResourceComponent> entry : resourceComponents.entrySet()) {
							ResourceComponent resourceComponentValue = entry.getValue();
							quantity = quantity.add(resourceComponentValue.getValue());
						}
					} else if (contractResourcePrice.getUomType().getName().startsWith("BL WMT")) {
						for (Entry<String, ResourceComponent> entry : resourceComponents.entrySet()) {
							ResourceComponent resourceComponent = entry.getValue();
							if (resourceComponent != null && resourceComponent.getDisportDeclaration() != null
									&& resourceComponent.getBl() != null) {
								BLDDMapping blDD = blDDMappingService.findByBlAndDisportDeclaration(
										resourceComponent.getBl(), resourceComponent.getDisportDeclaration());
								if (blDD != null) {
									quantity = quantity.add(blDD.getAmount());
								} else {
									quantity = quantity.add(resourceComponent.getBl().getWeight());
								}
							} else if (resourceComponent != null && resourceComponent.getBl() != null) {
								quantity = quantity.add(resourceComponent.getBl().getWeight());
							} else {
								ResourceComponent resourceContractComponent = resourceComponentService
										.findByContractresourceAndComponentNameAndPriceComponent(resourceItem,
												"Contract Value", priceIndex);
								quantity = resourceContractComponent.getValue();
	
							}
						}
					} else if (contractResourcePrice.getUomType().getName().startsWith("BL DMT")) {
						PriceIndex unitIndex = priceComponentService.findByComponentCode("Moisture");
						for (Entry<String, ResourceComponent> entry : resourceComponents.entrySet()) {
							ResourceComponent resourceComponent = entry.getValue();
							if (resourceComponent != null && resourceComponent.getDisportDeclaration() != null
									&& resourceComponent.getBl() != null) {
								BLDDMapping blDD = blDDMappingService.findByBlAndDisportDeclaration(
										resourceComponent.getBl(), resourceComponent.getDisportDeclaration());
								
								ResourceComponent unitComponent = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent
										(resourceItem, resourceComponent.getBl() , null , unitIndex, null);
								if (blDD != null) {
									quantity = quantity.add((new BigDecimal("100").subtract(unitComponent.getValue())).multiply(blDD.getAmount()).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP));
								} else {
									quantity = quantity.add((new BigDecimal("100").subtract(unitComponent.getValue())).multiply(resourceComponent.getBl().getWeight()).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP));
								}
							} else if (resourceComponent != null && resourceComponent.getBl() != null) {
								ResourceComponent unitComponent = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent
										(resourceItem, resourceComponent.getBl() , null , unitIndex, null);
								quantity = quantity.add((new BigDecimal("100").subtract(unitComponent.getValue())).multiply(resourceComponent.getBl().getWeight()).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP));
							} else {
								ResourceComponent resourceContractComponent = resourceComponentService
										.findByContractresourceAndComponentNameAndPriceComponent(resourceItem,
												"Contract Value", priceIndexDMT);
								quantity = resourceContractComponent.getValue();
							}
						}
					} else {
						// 干吨情况取干吨值
						for (Entry<String, ResourceComponent> entry : resourceDMTComponents.entrySet()) {
							ResourceComponent resourceComponentValue = entry.getValue();
							if (resourceComponentValue != null && resourceComponentValue.getValue() != null)
								quantity = quantity.add(resourceComponentValue.getValue());
						}
					}
				}

				// Fe指标
				if (contractResourcePrice.getUomType().getName().length() == 4) {
					ResourceComponent feComponent = resourceComponentService
							.findByContractresourceAndComponentNameAndPriceComponent(
									contractResourcePrice.getContractResource(),
									(String) provisionalparameterPeriod.getValue(), feIndex);
					if (feComponent != null) {
						unit = feComponent.getValue();
					}
				}
			}

			// 计算出单个价格的总额
			totalamount = unitvalue.multiply(quantity).multiply(unit).setScale(2, BigDecimal.ROUND_HALF_UP);
			contractResourcePrice.setTotalValue(totalamount);
			totalValue = totalValue.add(totalamount);
		}

		totalValue = totalValue.setScale(2, BigDecimal.ROUND_HALF_UP);
		totalValueLabel.setValue(decimalFormat.format(totalValue));

		if (uintSettlement==null || uintSettlement.equals("DMT")) {
			if (DMTamount.compareTo(new BigDecimal(0)) > 0)
				unitPrice = totalValue.divide(DMTamount, 4, BigDecimal.ROUND_HALF_UP);
		} else {
			if (WMTamount.compareTo(new BigDecimal(0)) > 0)
				unitPrice = totalValue.divide(WMTamount, 4, BigDecimal.ROUND_HALF_UP);
		}

		unitValueLabel.setValue(decimalFormat.format(unitPrice));

		container.removeAllItems();
		container.addAll(contractResourcePrices);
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

		PriceIndex priceIndexDMT = priceComponentService.findByComponentCode("DMT");
		ResourceComponent resourceComponentDMT = null;
		if (priceIndex != null)
			resourceComponentDMT = resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(
					resourceItem, parameterPeriod, priceIndexDMT);

		if (resourceComponent != null) {
			if (resourceComponent.getValue() == null) {
				return;
			}
			WMTamount = resourceComponent.getValue();
			if (resourceComponentDMT != null && resourceComponentDMT.getValue() != null) {
				DMTamount = resourceComponentDMT.getValue();
			} else {
				PriceIndex unitIndex = priceComponentService.findByComponentCode("Moisture");
				ResourceComponent unitComponent = resourceComponentService
						.findByContractresourceAndComponentNameAndPriceComponent(resourceItem, parameterPeriod,
								unitIndex);
				if (unitComponent != null && unitComponent.getValue() != null) {
					BigDecimal moisture = new BigDecimal(100).subtract(unitComponent.getValue());
					DMTamount = moisture.multiply(WMTamount).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
				}
			}
		}

		if (!ObjectUtils.isEmpty(provisionaltypicalValueList))
			for (ContractResourcePrice crPrice : provisionaltypicalValueList) {
				String componentName = StringUtils.ObjectToString(crPrice.getComponentName());
				String uomType = crPrice.getUomType() == null ? "" : crPrice.getUomType().getName();
				Integer precision = crPrice.getPrecision() == null ? 0 : crPrice.getPrecision();

				BigDecimal unitValue = expressionCalculateService.getPrice(crPrice, parameterPeriod).getValue();

				BigDecimal price = new BigDecimal(0);
				if (unitValue != null)
					price = unitValue.setScale(precision, BigDecimal.ROUND_HALF_UP);

				BigDecimal amount = new BigDecimal(0);
				BigDecimal totalamount = new BigDecimal(0);
				BigDecimal unit = new BigDecimal(1);

				if (StringUtils.equals(uomType, "Total")) {
					amount = new BigDecimal(1);
				} else {
					// Get Amount
					if (uomType.startsWith("WMT")) {
						if (resourceComponent != null && resourceComponent.getValue() != null)
							amount = WMTamount;
					} else if (uomType.startsWith("BL WMT")) {
						if (resourceComponent != null && resourceComponent.getDisportDeclaration() != null
								&& resourceComponent.getBl() != null) {
							BLDDMapping blDD = blDDMappingService.findByBlAndDisportDeclaration(
									resourceComponent.getBl(), resourceComponent.getDisportDeclaration());
							if (blDD != null) {
								amount = amount.add(blDD.getAmount());
							} else {
								amount = amount.add(resourceComponent.getBl().getWeight());
							}
						} else if (resourceComponent != null && resourceComponent.getBl() != null) {
							amount = amount.add(resourceComponent.getBl().getWeight());
						} else {
							ResourceComponent resourceContractComponent = resourceComponentService
									.findByContractresourceAndComponentNameAndPriceComponent(resourceItem,
											"Contract Value", priceIndex);
							amount = resourceContractComponent.getValue();

						}

					} else if (uomType.startsWith("BL DMT")) {
						PriceIndex unitIndex = priceComponentService.findByComponentCode("Moisture");
						
						if (resourceComponent != null && resourceComponent.getDisportDeclaration() != null
								&& resourceComponent.getBl() != null) {
							BLDDMapping blDD = blDDMappingService.findByBlAndDisportDeclaration(
									resourceComponent.getBl(), resourceComponent.getDisportDeclaration());
							
							ResourceComponent unitComponent = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent
									(resourceItem, resourceComponent.getBl() , null , unitIndex, null);
							if (blDD != null) {
								amount = amount.add((new BigDecimal("100").subtract(unitComponent.getValue())).multiply(blDD.getAmount()).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP));
							} else {
								amount = amount.add((new BigDecimal("100").subtract(unitComponent.getValue())).multiply(resourceComponent.getBl().getWeight()).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP));
							}
						} else if (resourceComponent != null && resourceComponent.getBl() != null) {
							ResourceComponent unitComponent = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent
									(resourceItem, resourceComponent.getBl() , null , unitIndex, null);
							amount = amount.add(unitComponent.getValue().multiply(resourceComponent.getBl().getWeight()).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP));
						} else {
							ResourceComponent resourceContractComponent = resourceComponentService
									.findByContractresourceAndComponentNameAndPriceComponent(resourceItem,
											"Contract Value", priceIndexDMT);
							amount = resourceContractComponent.getValue();

						}

					}  else {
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
							unit = unitComponent.getValue();
						}
					}
				}

				totalamount = price.multiply(amount).multiply(unit).setScale(2, BigDecimal.ROUND_HALF_UP);
				totalValue = totalValue.add(totalamount);
			}

		if (resourceItem.getPriceUint()!=null&&resourceItem.getPriceUint().getId() == ItemConstants.ITEM_DMT) {
			if (DMTamount.compareTo(new BigDecimal(0)) > 0)
				priceValue = totalValue.divide(DMTamount, 4, BigDecimal.ROUND_HALF_UP);
		} else {
			if (WMTamount.compareTo(new BigDecimal(0)) > 0)
				priceValue = totalValue.divide(WMTamount, 4, BigDecimal.ROUND_HALF_UP);
		}

		totalValue = totalValue.setScale(2, BigDecimal.ROUND_HALF_UP);

		totalValueLabel.setValue(resourceItem.getCurrency().getName() + " " + decimalFormat.format(totalValue));
		priceValueLabel.setValue(resourceItem.getCurrency().getName() + " " + decimalFormat.format(priceValue) + "/"
				+ resourceItem.getPriceUint()!=null?resourceItem.getPriceUint().getName():"");
	}

	private void countMKTPrice(Contractresource resourceItem, String parameterPeriod, Label totalValueLabel,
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
			if (resourceComponent.getValue() == null) {
				return;
			}
			WMTamount = resourceComponent.getValue();
			PriceIndex unitIndex = priceComponentService.findByComponentCode("Moisture");
			ResourceComponent unitComponent = resourceComponentService
					.findByContractresourceAndComponentNameAndPriceComponent(resourceItem, parameterPeriod, unitIndex);
			if (unitComponent != null && unitComponent.getValue() != null) {
				BigDecimal moisture = new BigDecimal(100).subtract(unitComponent.getValue());
				DMTamount = moisture.multiply(WMTamount).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
			}
		}

		if (!ObjectUtils.isEmpty(provisionaltypicalValueList))
			for (ContractResourcePrice crPrice : provisionaltypicalValueList) {
				String componentName = StringUtils.ObjectToString(crPrice.getComponentName());
				String uomType = crPrice.getUomType() == null ? "" : crPrice.getUomType().getName();
				Integer precision = crPrice.getPrecision() == null ? 0 : crPrice.getPrecision();

				// BigDecimal unitValue = expressionCalculateService.getMKTPrice(crPrice,
				// parameterPeriod);
				BigDecimal unitValue = new BigDecimal(0);
				BigDecimal price = new BigDecimal(0);
				if (unitValue != null)
					price = unitValue.setScale(precision, BigDecimal.ROUND_HALF_UP);

				BigDecimal amount = new BigDecimal(0);
				BigDecimal totalamount = new BigDecimal(0);
				BigDecimal unit = new BigDecimal(1);
				
				PriceIndex priceIndexDMT = priceComponentService.findByComponentCode("DMT");

				if (StringUtils.equals(uomType, "Total")) {
					amount = new BigDecimal(1);
				} else {
					// Get Amount
					if (uomType.startsWith("WMT")) {
						if (resourceComponent != null && resourceComponent.getValue() != null)
							amount = WMTamount;
					}else if (uomType.startsWith("BL WMT")) {
						if (resourceComponent != null && resourceComponent.getDisportDeclaration() != null
								&& resourceComponent.getBl() != null) {
							BLDDMapping blDD = blDDMappingService.findByBlAndDisportDeclaration(
									resourceComponent.getBl(), resourceComponent.getDisportDeclaration());
							if (blDD != null) {
								amount = amount.add(blDD.getAmount());
							} else {
								amount = amount.add(resourceComponent.getBl().getWeight());
							}
						} else if (resourceComponent != null && resourceComponent.getBl() != null) {
							amount = amount.add(resourceComponent.getBl().getWeight());
						} else {
							ResourceComponent resourceContractComponent = resourceComponentService
									.findByContractresourceAndComponentNameAndPriceComponent(resourceItem,
											"Contract Value", priceIndex);
							amount = resourceContractComponent.getValue();

						}

					} else if (uomType.startsWith("BL DMT")) {
						PriceIndex unitIndex = priceComponentService.findByComponentCode("Moisture");
						
						if (resourceComponent != null && resourceComponent.getDisportDeclaration() != null
								&& resourceComponent.getBl() != null) {
							BLDDMapping blDD = blDDMappingService.findByBlAndDisportDeclaration(
									resourceComponent.getBl(), resourceComponent.getDisportDeclaration());
							
							ResourceComponent unitComponent = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent
									(resourceItem, resourceComponent.getBl() , null , unitIndex, null);
							if (blDD != null) {
								amount = amount.add((new BigDecimal("100").subtract(unitComponent.getValue())).multiply(blDD.getAmount()).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP));
							} else {
								amount = amount.add((new BigDecimal("100").subtract(unitComponent.getValue())).multiply(resourceComponent.getBl().getWeight()).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP));
							}
						} else if (resourceComponent != null && resourceComponent.getBl() != null) {
							ResourceComponent unitComponent = resourceComponentService.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent
									(resourceItem, resourceComponent.getBl() , null , unitIndex, null);
							amount = amount.add(unitComponent.getValue().multiply(resourceComponent.getBl().getWeight()).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP));
						} else {
							ResourceComponent resourceContractComponent = resourceComponentService
									.findByContractresourceAndComponentNameAndPriceComponent(resourceItem,
											"Contract Value", priceIndexDMT);
							amount = resourceContractComponent.getValue();

						}

					}  else {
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
							unit = unitComponent.getValue();
						}
					}
				}

				totalamount = price.multiply(amount).multiply(unit).setScale(2, BigDecimal.ROUND_HALF_UP);
				totalValue = totalValue.add(totalamount);
			}

		if (resourceItem.getPriceUint().getId() == ItemConstants.ITEM_DMT) {
			if (DMTamount.compareTo(new BigDecimal(0)) > 0)
				priceValue = totalValue.divide(DMTamount, 4, BigDecimal.ROUND_HALF_UP);
		} else {
			if (WMTamount.compareTo(new BigDecimal(0)) > 0)
				priceValue = totalValue.divide(WMTamount, 4, BigDecimal.ROUND_HALF_UP);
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

	// 从Label取出相应的数值
	private BigDecimal getValueFromLabel(Contractresource resource, Label label) {
		BigDecimal value = new BigDecimal("0");
		try {
			value = new BigDecimal(
					label.getValue().replaceAll(resource.getCurrency().getName(), "").trim().replaceAll(",", ""));
		} catch (Exception e) {
			e.printStackTrace();
		}

		return value;
	}

}