package com.bpt.ui.view.derivative.teamPorfit;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import java.util.Map.Entry;
import java.util.regex.Pattern;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeBalance;
import com.bpt.entity.DerivativeFutureGroupBalance;
import com.bpt.entity.DerivativePosition;
import com.bpt.entity.DerivativeProduct;
import com.bpt.entity.DerivativeStockBalance;
import com.bpt.entity.DerivativeStockBalanceDetail;
import com.bpt.entity.DerivativeTrust;
import com.bpt.entity.DerivativeTrustDetail;
import com.bpt.entity.Item;
import com.bpt.service.CompanyService;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.DerivativeBalanceService;
import com.bpt.service.DerivativeFutureGroupBalanceService;
import com.bpt.service.DerivativePositionService;
import com.bpt.service.DerivativeProductService;
import com.bpt.service.DerivativeStockBalanceDetailService;
import com.bpt.service.DerivativeStockBalanceService;
import com.bpt.service.DerivativeTrustDetailService;
import com.bpt.service.DerivativeTrustService;
import com.bpt.service.ItemService;
import com.bpt.service.ReportService;
import com.bpt.service.ScheduleService;
import com.bpt.ui.component.ErpIndexedContainer;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.derivative.DerivativeView;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.addon.charts.Chart;
import com.vaadin.addon.charts.model.AxisTitle;
import com.vaadin.addon.charts.model.AxisType;
import com.vaadin.addon.charts.model.ChartType;
import com.vaadin.addon.charts.model.Configuration;
import com.vaadin.addon.charts.model.DataSeries;
import com.vaadin.addon.charts.model.DataSeriesItem;
import com.vaadin.addon.charts.model.DateTimeLabelFormats;
import com.vaadin.addon.charts.model.HorizontalAlign;
import com.vaadin.addon.charts.model.Legend;
import com.vaadin.addon.charts.model.PlotOptionsColumn;
import com.vaadin.addon.charts.model.PlotOptionsSpline;
import com.vaadin.addon.charts.model.Stacking;
import com.vaadin.addon.charts.model.VerticalAlign;
import com.vaadin.addon.charts.model.XAxis;
import com.vaadin.addon.charts.model.YAxis;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = DerivativeTeamProfitView.DERIVATIVE_TRUST_VIEW)
public class DerivativeTeamProfitView extends CustomComponent implements BaseView {
	public final static String DERIVATIVE_TRUST_VIEW = "derivativeTeamView";
	
	@Autowired
	private ApplicationContext context;
	
	@Autowired
	private DerivativeBalanceService derivativeBalanceService;
	@Autowired
	private DerivativePositionService derivativePositionService;
	@Autowired
	private DerivativeProductService derivativeProductService;
	@Autowired
	private DerivativeStockBalanceService derivativeStockBalanceService;
	@Autowired
	private DerivativeStockBalanceDetailService derivativeStockBalanceDetailService;
	@Autowired
	private DerivativeFutureGroupBalanceService derivativeFutureGroupBalanceService;
	@Autowired
	private DerivativeTrustService derivativeTrustService;
	@Autowired
	private DerivativeTrustDetailService derivativeTrustDetailService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private CompanyService comanyService;
	@Autowired
	private ReportService reportService;
	@Autowired
	private CompanyTeamService companyTeamService;
	
	private List<Label> nameLabels = new Vector();
	private List<Label> yestProfitLabels= new Vector();
	private List<Label> todayProfitLabels= new Vector();
	private List<Label> gProfitLabels= new Vector();
	private List<Label> totalCostLabels= new Vector();
	private List<Label> totalProfitLabels= new Vector();
	
	private List<Item> typeList;
	
	private final Logger logger = LoggerFactory.getLogger(ScheduleService.class);
	
	private Date tradeDate;
	private Date validTradeDate;
	
	private DerivativeAccount account;
	
	private ComboBox teamValue;
	
	private VerticalLayout verticalLayout;
	
	@PostConstruct
	private void init() {
		tradeDate = new Date();
		
		initUI();
	}
	
	private void initUI() {
		setSizeFull();
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block erp-gridLayout v-scrollable erp-componentAutoHeight");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		
		setCompositionRoot(mainLayout);

		mainLayout.setCaption(StringConstants.Derivative_Trust);
		
		CssLayout actionLayout = actionLayout();
		mainLayout.addComponent(actionLayout);
		
		verticalLayout = new VerticalLayout();
		mainLayout.addComponent(verticalLayout);
		
		GridLayout turstInfo = buildTrustGrid();
		verticalLayout.addComponent(turstInfo);

		GridLayout mainInfo = buildFutureGrid();
		verticalLayout.addComponent(mainInfo);
		
		Table futurePosTable = buildFuturePosTable();
		verticalLayout.addComponent(futurePosTable);
		
		Table stockPosTable = buildStockPosTable();
		verticalLayout.addComponent(stockPosTable);
		
		ErpPagedFilterTable commodityPosTable = buildComodityPosTable();
		verticalLayout.addComponent(commodityPosTable);
		verticalLayout.setExpandRatio(commodityPosTable, 1.0f);
		verticalLayout.addComponent(commodityPosTable.createControls(new PagedFilterControlConfig()));
		
		HorizontalLayout charttableLayout = new HorizontalLayout();
		verticalLayout.addComponent(charttableLayout);
		
		Chart leverageChart = leverageChart();
		charttableLayout.addComponent(leverageChart);
		Chart unitPriceChart = unitPriceChart();
		charttableLayout.addComponent(unitPriceChart);
		
		HorizontalLayout charttableLayout2 = new HorizontalLayout();
		verticalLayout.addComponent(charttableLayout2);
		
		Chart profitChart = profitChart();
		charttableLayout2.addComponent(profitChart);
		Chart profitDetailChart = profitDetailChart();
		charttableLayout2.addComponent(profitDetailChart);
	}
	
	private CssLayout actionLayout() {
		CssLayout actionLayout = new CssLayout();
		actionLayout.addStyleName("erp-pr-100");
		actionLayout.setWidth("100%");
		
		Button export = new Button("刷新");
		actionLayout.addComponent(export);
		export.addStyleName("erp-btn erp-primary erp-pull-right erp-mr-5");
		
		teamValue = new ComboBox();
		actionLayout.addComponent(teamValue);

		teamValue.addStyleName("erp-pull-right erp-mr-10");
		teamValue.addStyleName("erp-form-control");
		CompanyDepartment department = new CompanyDepartment();
		department.setId(ItemConstants.Business_Department);
		List<CompanyTeam> priceCenterValueList = companyTeamService.findByDepartment(department);
		BeanItemContainer<CompanyTeam> priceCenterValueContainer = new BeanItemContainer<CompanyTeam>(
				CompanyTeam.class);
		priceCenterValueContainer.addAll(priceCenterValueList);
		teamValue.setNullSelectionAllowed(false);
		teamValue.setContainerDataSource(priceCenterValueContainer);
		teamValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		teamValue.setItemCaptionPropertyId("name");

		return actionLayout;
	}

	private GridLayout buildTrustGrid(){
		GridLayout mainInfo = new GridLayout(8,5);
		mainInfo.setWidth("100%");
		mainInfo.setCaption("团队损益详情");
		mainInfo.setSpacing(true);
		mainInfo.addStyleName("erp-form-view");
		mainInfo.setWidth("100%");
		
		account = new DerivativeAccount();// futureBalance.getAccount();
		account.setId(2);
		
		DerivativeTrust trust = derivativeTrustService.findByDerivativeAccount(account);
		
		validTradeDate = 
				derivativeTrustDetailService.findValidDateByTradeDateAndTrust(tradeDate, trust.getId());
		
		DerivativeBalance futureBalance = 
				derivativeBalanceService.findOneByTradeDateAndAccountAndBalanceAmount(validTradeDate, 2);
		
		DerivativeStockBalance stockBalance = 
				derivativeStockBalanceService.findOneByTradeDateAndAccountAndRealProfitAmount(validTradeDate, 2);
		
		DerivativeTrustDetail trustDetail = 
				derivativeTrustDetailService.findOneByTradeDateAndTrustAndTotalAmount(validTradeDate, trust.getId());
		
		DerivativeTrustDetail leverageDetail = 
				derivativeTrustDetailService.findOneByTradeDateAndTrustAndLeverage(validTradeDate, trust.getId());

		BigDecimal totalMagFee = derivativeTrustDetailService.findSumManageFeeByTrust(trust.getId());
		if (totalMagFee == null)
			totalMagFee = new BigDecimal(0);
		
		BigDecimal totalTrustFee = derivativeTrustDetailService.findSumTrustFeeByTrust(trust.getId());
		if (totalTrustFee == null)
			totalTrustFee = new BigDecimal(0);
		
		BigDecimal totalOSFee = derivativeTrustDetailService.findSumOutsourcingFeeByTrust(trust.getId());
		if (totalOSFee == null)
			totalOSFee = new BigDecimal(0);
		
		Label futureDisport = new Label("期货占用保证金");
		futureDisport.addStyleName("erp-control-label");
		
		Label futureDisportValue = new Label();
		futureDisportValue.addStyleName("erp-form-control");
		if(futureBalance != null && futureBalance.getDepositAmount()!=null)
			futureDisportValue.setValue(NumberUtils.numberToMoneryString(futureBalance.getDepositAmount(), true));
		
		formatLabel(futureDisportValue);
		
		mainInfo.addComponent(futureDisport, 0, 0);
		mainInfo.addComponent(futureDisportValue, 1, 0);
		
		Label futureProfit = new Label("期货损益");
		futureProfit.addStyleName("erp-control-label");
		
		Label futureProfitValue = new Label();
		futureProfitValue.addStyleName("erp-form-control");
		if(futureBalance != null && futureBalance.getBalanceAmount() != null 
				&& trust != null && trust.getInitialFutureAmount()!=null)
			futureProfitValue.setValue(NumberUtils.numberToMoneryString(futureBalance.getBalanceAmount()
					.subtract(trust.getInitialFutureAmount().setScale(2,BigDecimal.ROUND_HALF_UP)), true));
		
		formatLabel(futureProfitValue);
		
		mainInfo.addComponent(futureProfit, 0, 1);
		mainInfo.addComponent(futureProfitValue, 1, 1);
		
		Label futureInitalAmount = new Label("期货账户初始金额");
		futureInitalAmount.addStyleName("erp-control-label");
		
		Label futureInitalAmountValue = new Label();
		futureInitalAmountValue.addStyleName("erp-form-control");
		if(trust != null && trust.getInitialFutureAmount()!=null)
			futureInitalAmountValue.setValue(NumberUtils.numberToMoneryString(trust.getInitialFutureAmount(), true));
		
		formatLabel(futureInitalAmountValue);
		
		mainInfo.addComponent(futureInitalAmount, 0, 2);
		mainInfo.addComponent(futureInitalAmountValue, 1, 2);
		
		Label futureTotalAmount = new Label("期货账户金额");
		futureTotalAmount.addStyleName("erp-control-label");
		
		Label futureTotalAmountValue = new Label();
		futureTotalAmountValue.addStyleName("erp-form-control");
		if(futureBalance != null && futureBalance.getBalanceAmount()!=null)
			futureTotalAmountValue.setValue(NumberUtils.numberToMoneryString(futureBalance.getBalanceAmount(), true));
		
		formatLabel(futureTotalAmountValue);
		
		mainInfo.addComponent(futureTotalAmount, 0, 3);
		mainInfo.addComponent(futureTotalAmountValue, 1, 3);
		
		Label otherInitalAmount = new Label("期货账户初始金额");
		otherInitalAmount.addStyleName("erp-control-label");
		
		Label otherInitalAmountValue = new Label();
		otherInitalAmountValue.addStyleName("erp-form-control");
		if(trust != null && trust.getInitialFutureAmount()!=null)
			otherInitalAmountValue.setValue(NumberUtils.numberToMoneryString(trust.getInitialOtherAmount(), true));
		
		formatLabel(otherInitalAmountValue);
		
		mainInfo.addComponent(otherInitalAmount, 0, 4);
		mainInfo.addComponent(otherInitalAmountValue, 1, 4);
		
		Label stockAmount = new Label("账户资产");
		stockAmount.addStyleName("erp-control-label");
		
		Label stockAmountValue = new Label();
		stockAmountValue.addStyleName("erp-form-control");
		if(stockBalance != null && stockBalance.getTotalAmount()!=null)
			stockAmountValue.setValue(NumberUtils.numberToMoneryString(stockBalance.getTotalAmount().setScale(2,BigDecimal.ROUND_HALF_UP), true));
		
		formatLabel(stockAmountValue);
		
		mainInfo.addComponent(stockAmount, 2, 0);
		mainInfo.addComponent(stockAmountValue, 3, 0);
		
		Label stockProfitAmount = new Label("股票损益");
		stockProfitAmount.addStyleName("erp-control-label");
		
		Label stockProfitAmountValue = new Label();
		stockProfitAmountValue.addStyleName("erp-form-control");
		if(stockBalance != null && stockBalance.getRealProfitAmount()!=null)
			stockProfitAmountValue.setValue(NumberUtils.numberToMoneryString(stockBalance.getRealProfitAmount()
					.add(stockBalance.getUnrealProfitAmount()).setScale(2,BigDecimal.ROUND_HALF_UP), true));
		
		formatLabel(stockProfitAmountValue);
		
		mainInfo.addComponent(stockProfitAmount, 2, 1);
		mainInfo.addComponent(stockProfitAmountValue, 3, 1);
		
		Label stockCashAmount = new Label("可用资金");
		stockCashAmount.addStyleName("erp-control-label");
		
		Label stockCashAmountValue = new Label();
		stockCashAmountValue.addStyleName("erp-form-control");
		if(stockBalance != null && stockBalance.getTotalAmount()!=null)
			stockCashAmountValue.setValue(NumberUtils.numberToMoneryString(stockBalance.getCashAmount(), true));
		
		formatLabel(stockCashAmountValue);
		
		mainInfo.addComponent(stockCashAmount, 2, 2);
		mainInfo.addComponent(stockCashAmountValue, 3, 2);
		
		Label stockMarketAmount = new Label("股票市值");
		stockMarketAmount.addStyleName("erp-control-label");
		
		Label stockMarketAmountValue = new Label();
		stockMarketAmountValue.addStyleName("erp-form-control");
		if(stockBalance != null && stockBalance.getTotalAmount()!=null)
			stockMarketAmountValue.setValue(NumberUtils.numberToMoneryString(stockBalance.getStockAmount(), true));
		
		formatLabel(stockMarketAmountValue);
		
		mainInfo.addComponent(stockMarketAmount, 2, 3);
		mainInfo.addComponent(stockMarketAmountValue, 3, 3);
		
		Label gcAmount = new Label("人民币利润");
		gcAmount.addStyleName("erp-control-label");
		
		BigDecimal gc = new BigDecimal("0");
		Label gcAmountValue = new Label();
		gcAmountValue.addStyleName("erp-form-control");
		if (trustDetail != null && trustDetail.getGcAmount() != null) {
			gc = trustDetail.getGcAmount();
			gcAmountValue.setValue(NumberUtils.numberToMoneryString(gc.setScale(2,BigDecimal.ROUND_HALF_UP), true));
		}
		
		formatLabel(gcAmountValue);
		
		mainInfo.addComponent(gcAmount, 2, 4);
		mainInfo.addComponent(gcAmountValue, 3, 4);
		
		Label trustRemain = new Label("现货总市值");
		trustRemain.addStyleName("erp-control-label");
		
		Label trustRemainValue = new Label("123,132,141.13");
		trustRemainValue.addStyleName("erp-form-control");
		
		mainInfo.addComponent(trustRemain, 4, 0);
		mainInfo.addComponent(trustRemainValue, 5, 0);
		
		Label mgrFee = new Label("现货净头寸");
		mgrFee.addStyleName("erp-control-label");
		
		Label mgrFeeValue = new Label("1,134,000");
		mgrFeeValue.addStyleName("erp-form-control");
		mgrFeeValue.setValue(NumberUtils.numberToMoneryString(totalMagFee.setScale(2,BigDecimal.ROUND_HALF_UP),true));
		
		formatLabel(mgrFeeValue);
		
		mainInfo.addComponent(mgrFee, 4, 1);
		mainInfo.addComponent(mgrFeeValue, 5, 1);
		
		Label otherFee = new Label("现货净利润");
		otherFee.addStyleName("erp-control-label");
		
		Label otherFeeValue = new Label("123,131,000");
		otherFeeValue.addStyleName("erp-form-control");
		otherFeeValue.setValue(NumberUtils.numberToMoneryString(totalTrustFee.add(totalOSFee).setScale(2,BigDecimal.ROUND_HALF_UP),true));
		
		formatLabel(otherFeeValue);
		
		mainInfo.addComponent(otherFee, 4, 2);
		mainInfo.addComponent(otherFeeValue, 5, 2);
		
		Label initalAmount = new Label("账户初始值");
		initalAmount.addStyleName("erp-control-label");
		
		Label initalAmountValue = new Label();
		initalAmountValue.addStyleName("erp-form-control");
		if (trust != null) {
			initalAmountValue.setValue(NumberUtils.numberToMoneryString(trust.getInitialAmount(),true));
		}
		
		formatLabel(initalAmountValue);
		
		mainInfo.addComponent(initalAmount, 6, 0);
		mainInfo.addComponent(initalAmountValue, 7, 0);
		
		Label netProfit = new Label("总利润");
		netProfit.addStyleName("erp-control-label");
		
		
		Label netProfitValue = new Label("");
		netProfitValue.addStyleName("erp-form-control");
		BigDecimal netValue = new BigDecimal("0");
		if (futureBalance != null && trust != null && stockBalance != null) {
			netValue = futureBalance.getBalanceAmount().subtract(trust.getInitialFutureAmount()).add(stockBalance.getRealProfitAmount()
					.add(stockBalance.getUnrealProfitAmount())).subtract(totalMagFee).subtract(totalTrustFee).subtract(totalOSFee);
			
			netProfitValue.setValue(NumberUtils.numberToMoneryString(netValue.setScale(2,BigDecimal.ROUND_HALF_UP),true));
		}
		
		formatLabel(netProfitValue);
		
		mainInfo.addComponent(netProfit, 6, 1);
		mainInfo.addComponent(netProfitValue, 7, 1);
		
		Label netPrice = new Label("汇率");
		netPrice.addStyleName("erp-control-label");
		
		Label netPriceValue = new Label();
		netPriceValue.addStyleName("erp-form-control");
		if (trustDetail != null && trust != null && trust.getIntitalQuantity().compareTo(new BigDecimal(0)) != 0) {
			netPriceValue.setValue(NumberUtils.numberToMoneryString(trustDetail.getTrustTotalAmount()
					.divide(trust.getIntitalQuantity(),2,BigDecimal.ROUND_HALF_UP).setScale(2,BigDecimal.ROUND_HALF_UP),true));
		}
		
		formatLabel(netPriceValue);
		
		mainInfo.addComponent(netPrice, 6, 2);
		mainInfo.addComponent(netPriceValue, 7, 2);
		
		Label deport = new Label("保证金比率");
		deport.addStyleName("erp-control-label");
		
		Label deportValue = new Label();
		deportValue.addStyleName("erp-form-control");
		if (futureBalance != null && trustDetail != null && trustDetail.getTrustTotalAmount().compareTo(new BigDecimal(0)) != 0) {
			deportValue.setValue(NumberUtils.numberToMoneryString(futureBalance.getDepositAmount().multiply(new BigDecimal("100"))
					.divide(trustDetail.getTrustTotalAmount(),2,BigDecimal.ROUND_HALF_UP).setScale(2,BigDecimal.ROUND_HALF_UP),true)+"%");
		}
		
		formatLabel(deportValue);
		
		mainInfo.addComponent(deport, 6, 3);
		mainInfo.addComponent(deportValue, 7, 3);
		
		Label leverage = new Label("杠杆率");
		leverage.addStyleName("erp-control-label");
		
		Label leverageValue = new Label();
		leverageValue.addStyleName("erp-form-control");
		if (leverageDetail != null) {
			leverageValue.setValue(NumberUtils.numberToString(leverageDetail.getLeverage(), false , 4));
		}
		
		formatLabel(leverageValue);

		mainInfo.addComponent(leverage, 6, 4);
		mainInfo.addComponent(leverageValue, 7, 4);
		return mainInfo;
	}
	
	private GridLayout buildFutureGrid(){
		typeList = itemService.findByGroup(79);
		
		GridLayout mainInfo = new GridLayout(typeList.size()+1,6);

		mainInfo.setSpacing(true);
		mainInfo.setWidth("100%");
		mainInfo.addStyleName("erp-form-view");
		mainInfo.setCaption(StringConstants.Derivative_Trust_Future);
		
		int i = 1;
		for(Item type:typeList){
			Label nameLabel = new Label(type.getName());
			nameLabels.add(nameLabel);
			mainInfo.addComponent(nameLabel,i,0);
			
			DerivativeFutureGroupBalance balance = 
					derivativeFutureGroupBalanceService.findOneByTradeDateByAccountAndFutureGroup(validTradeDate, 2, type.getId());
			
			if(balance == null) {
				Label yestProfitLabel = new Label("-");
				
				formatLabel(yestProfitLabel);
				
				yestProfitLabels.add(yestProfitLabel);
				mainInfo.addComponent(yestProfitLabel,i,1);
				
				Label todayProfitLabel = new Label("-");
				
				formatLabel(todayProfitLabel);
				
				todayProfitLabels.add(todayProfitLabel);
				mainInfo.addComponent(todayProfitLabel,i,2);
				
				Label gProfitLabel = new Label("-");
				
				formatLabel(gProfitLabel);
				
				gProfitLabels.add(gProfitLabel);
				mainInfo.addComponent(gProfitLabel,i,3);
				
				Label totalCostLabel = new Label("-");
				
				formatLabel(totalCostLabel);
				
				totalCostLabels.add(totalCostLabel);
				mainInfo.addComponent(totalCostLabel,i,4);
				
				Label totalProfitLabel = new Label("-");
				
				formatLabel(totalProfitLabel);
				
				totalProfitLabels.add(totalProfitLabel);
				mainInfo.addComponent(totalProfitLabel,i,5);
			} else {
				BigDecimal subtract = new BigDecimal(0);
				if (balance.getTotalGrossProfit() != null) 
					subtract = balance.getTotalGrossProfit();
				if (balance.getTodayGrossProfit() != null)
					subtract = subtract.subtract(balance.getTodayGrossProfit()).setScale(2,BigDecimal.ROUND_HALF_UP);
				
				Label yestProfitLabel = new Label(NumberUtils.numberToMoneryString(subtract, true));

				formatLabel(yestProfitLabel);
				
				yestProfitLabels.add(yestProfitLabel);
				mainInfo.addComponent(yestProfitLabel,i,1);
				
				Label todayProfitLabel = new Label(NumberUtils.numberToMoneryString(balance.getTodayGrossProfit().setScale(2,BigDecimal.ROUND_HALF_UP), true));
				
				formatLabel(todayProfitLabel);
				
				todayProfitLabels.add(todayProfitLabel);
				mainInfo.addComponent(todayProfitLabel,i,2);
				
				Label gProfitLabel = new Label(NumberUtils.numberToMoneryString(balance.getTotalGrossProfit().setScale(2,BigDecimal.ROUND_HALF_UP), true));
				
				formatLabel(gProfitLabel);
				
				gProfitLabels.add(gProfitLabel);
				mainInfo.addComponent(gProfitLabel,i,3);
				
				Label totalCostLabel = new Label(NumberUtils.numberToMoneryString(balance.getTotalCost().setScale(2,BigDecimal.ROUND_HALF_UP), true));
				
				formatLabel(totalCostLabel);
				
				totalCostLabels.add(totalCostLabel);
				mainInfo.addComponent(totalCostLabel,i,4);
				
				Label totalProfitLabel = new Label(NumberUtils.numberToMoneryString(balance.getTotalNetProfit().setScale(2,BigDecimal.ROUND_HALF_UP), true));
				
				formatLabel(totalProfitLabel);
				
				totalProfitLabels.add(totalProfitLabel);
				mainInfo.addComponent(totalProfitLabel,i,5);
			}
			
			i++;
		}
		
		Label yestProfitNameLabel = new Label("昨日总利润");
		mainInfo.addComponent(yestProfitNameLabel,0,1);
		
		Label todayProfitNameLabel = new Label("当日利润");
		mainInfo.addComponent(todayProfitNameLabel,0,2);
		
		Label gProfitNameLabel = new Label("总利润(YTD)");
		mainInfo.addComponent(gProfitNameLabel,0,3);
		
		Label totalCostNameLabel = new Label("费用(YTD)");
		mainInfo.addComponent(totalCostNameLabel,0,4);
		
		Label totalProfitNameLabel = new Label("净利润(YTD)");
		mainInfo.addComponent(totalProfitNameLabel,0,5);
		
		return mainInfo;
	}

	private Table buildFuturePosTable() {
		Table futurePosTable = new Table();
		futurePosTable.setWidth("100%");
		futurePosTable.addStyleName("erp-table erp-table-striped");
		futurePosTable.setSelectable(true);
		
		Map<Integer, Integer> lot = new HashMap<Integer, Integer>();
		Map<Integer, Integer> title = new HashMap<Integer, Integer>();
		
		for(Item type : typeList) {
			DerivativePosition elementData = 
					derivativePositionService.findByTradeDateAndAccountAndFutureType(validTradeDate, account, type.getId());
			
			if (elementData == null)
				continue;
			
			if (elementData.getLot() != null) {
				lot.put(type.getId(), elementData.getLot());
			}
			
			if (elementData.getLot() != null && elementData.getLot().intValue() != 0 
					&& elementData.getProduct() != null && elementData.getProduct().getLotVolume() != 0) {
				Integer qty = new BigDecimal(elementData.getLot()).multiply(new BigDecimal(elementData.getProduct().getLotVolume())).intValue();
				
				title.put(type.getId(), qty);
			}
		}
		
		List<String> visible = new ArrayList<>();
		visible.add("month");
		
		futurePosTable.setColumnHeader("month", "净持仓(干吨)");
		futurePosTable.addContainerProperty("month", Label.class, null);
		futurePosTable.setColumnExpandRatio("month", 1.0f);
		
		for(Item type : typeList) {
			visible.add(type.getId().toString());
			
			Integer data = title.containsKey(type.getId()) ? title.get(type.getId()) : null;
			String str = data == null ? "-" : (data.intValue() < 0 ? "("+ Math.abs(data) +")" : data.toString());
			
			futurePosTable.setColumnHeader(type.getId().toString(), str);
			futurePosTable.addContainerProperty(type.getId().toString(), Label.class, null);
			futurePosTable.setColumnExpandRatio(type.getId().toString(), 1.0f);
		}
		
		futurePosTable.setVisibleColumns(visible.toArray());
		
		List<String> monthList = derivativePositionService.getMonthList(tradeDate);
		for (int j = 0; j < monthList.size(); j ++) {
			Object[] linesTypical = new Object[visible.size()];
			
			String month = monthList.get(j);
			Label monthLabel = new Label(month);
			linesTypical[0] = monthLabel;
			
			int i = 1;
			for(Item type : typeList) {
				month = month.replace("年", "").replace("月", "");
				DerivativeProduct product = derivativeProductService.findByDateAndFutureGroup(month.substring(2), type.getId());
				
				BigDecimal qty  = null;
				if (lot.get(type.getId()) != null 
						&& product != null && product.getLotVolume() != 0) {
					qty = new BigDecimal(lot.get(type.getId())).multiply(new BigDecimal(product.getLotVolume()));
				}
				
				Label label = new Label("-");
				
				if (qty != null) {
					label.setValue(qty.toString());
					formatLabel(label);
				}
				
				linesTypical[i] = label;
				
				i ++;
			}
			
			futurePosTable.addItem(linesTypical, new Integer(j + 1));
		}
		
		futurePosTable.setPageLength(monthList.size());
		
		return futurePosTable;
	}
	
	private ErpPagedFilterTable buildComodityPosTable() {
		ErpPagedFilterTable comodityPosTable = context.getBean(ErpPagedFilterTable.class,
				"b02842af-ca81-11e7-9a79-0894ef04d72b");
		comodityPosTable.setCaption("待处理现货");	
		comodityPosTable.setWidth("100%");
		comodityPosTable.addStyleName("erp-table erp-table-striped");
		comodityPosTable.setFilterBarVisible(false);
		Map<String, String> headerEndatas = new LinkedHashMap<String, String>();
		List<Map<String, Object>> datas = null;
		
		Map<String, Object> tabsMap = new LinkedHashMap<String, Object>();
		
		tabsMap.put("ResourceRef", String.class.getName());
		tabsMap.put("VESSEL_NAME", String.class.getName());
		tabsMap.put("Buy", String.class.getName());
		tabsMap.put("IMPORT_QTY", BigDecimal.class.getName());
		tabsMap.put("SellQty", BigDecimal.class.getName());
		tabsMap.put("ResourceName", String.class.getName());
		tabsMap.put("Laycan_Date", String.class.getName());
		tabsMap.put("BuyPrice", BigDecimal.class.getName());
		tabsMap.put("MktPrice", BigDecimal.class.getName());
		tabsMap.put("Sell", String.class.getName());
		tabsMap.put("SellPrice", String.class.getName());
		tabsMap.put("SellLC", String.class.getName());
		
		headerEndatas.put("Buy", "上家");
		headerEndatas.put("ResourceRef", "资源号");
		headerEndatas.put("ResourceName", "品名");
		headerEndatas.put("VESSEL_NAME", "船名");
		headerEndatas.put("ResourceGrp", "资源类型");
		headerEndatas.put("Laycan_Date", "船期");
		headerEndatas.put("BuyPrice", "采购价");
		headerEndatas.put("MktPrice", "市值");
		headerEndatas.put("SellLC", "下家开证");
		headerEndatas.put("SellPrice", "销售价");
		headerEndatas.put("Sell", "下家");
		headerEndatas.put("SellQty", "可销售量");
		headerEndatas.put("Disport", "卸港");
		headerEndatas.put("IMPORT_QTY", "总量");
		
		ErpIndexedContainer container = new ErpIndexedContainer(tabsMap);
		comodityPosTable.setContainerDataSource(container);
		
		String sql = reportService.getSQL(StringConstants.RiskResource);
		
		sql += " AND contractall.profit_center_id = 15 ";
		datas = reportService.findMapObjBySQL(sql);
		
		for (Entry<String, String> entry : headerEndatas.entrySet()) {
			comodityPosTable.setColumnHeader(entry.getKey(), entry.getValue());
		}
		
		container.addAll(datas);
		comodityPosTable.setPageLength(datas.size());
		return comodityPosTable;
	}
	
	private Table buildStockPosTable() {
		Table futurePosTable = new Table();
		futurePosTable.setCaption("股票信息");	
		futurePosTable.setWidth("100%");
		futurePosTable.addStyleName("erp-table erp-table-striped");
		BeanItemContainer<DerivativeStockBalanceDetail> container = new BeanItemContainer<DerivativeStockBalanceDetail>(DerivativeStockBalanceDetail.class);
		container.removeAllItems();
		
		futurePosTable.setContainerDataSource(container);
		futurePosTable.setSelectable(true);

		futurePosTable.setColumnHeader("productCode", "证券代码");
		futurePosTable.setColumnHeader("productName", "证券名称");
		futurePosTable.setColumnHeader("lot", "当前持仓");
		futurePosTable.setColumnHeader("porfit", "盈亏");
		futurePosTable.setColumnHeader("porfitPercent", "盈亏比例(%)");
		futurePosTable.setColumnHeader("marketValue", "市值");
		futurePosTable.setColumnHeader("costPrice", "成本价");
		futurePosTable.setColumnHeader("marketPrice", "市场价");
		futurePosTable.setColumnHeader("market", "交易市场");
		
		futurePosTable.addGeneratedColumn("productCode", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativeStockBalanceDetail elementData = (DerivativeStockBalanceDetail) itemId;
				return new Label(elementData.getProduct().getProductCode());
			}
		});
		
		futurePosTable.addGeneratedColumn("productName", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativeStockBalanceDetail elementData = (DerivativeStockBalanceDetail) itemId;
				return new Label(elementData.getProduct().getProductName());
			}
		});
		

		futurePosTable.addGeneratedColumn("lot", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativeStockBalanceDetail elementData = (DerivativeStockBalanceDetail) itemId;
				
				Label label = new Label(elementData.getLot().toString());
				formatLabel(label);
				
				return label;
			}
		});
		
		futurePosTable.addGeneratedColumn("porfit", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativeStockBalanceDetail elementData = (DerivativeStockBalanceDetail) itemId;
				
				Label label = new Label(elementData.getProfitAmount().toString());
				formatLabel(label);
				
				return label;
			}
		});
		
		futurePosTable.addGeneratedColumn("porfitPercent", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativeStockBalanceDetail elementData = (DerivativeStockBalanceDetail) itemId;
				
				Label label = new Label(elementData.getProfitPercent().toString());
				formatLabel(label);
				
				return label;
			}
		});
		
		futurePosTable.addGeneratedColumn("marketValue", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativeStockBalanceDetail elementData = (DerivativeStockBalanceDetail) itemId;
				
				Label label = new Label(elementData.getMarketAmount().toString());
				formatLabel(label);
				
				return label;
			}
		});
		
		futurePosTable.addGeneratedColumn("market", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativeStockBalanceDetail elementData = (DerivativeStockBalanceDetail) itemId;
				Company exchange = comanyService.findById(elementData.getProduct().getExchangeId());
				if(exchange!=null)
					return new Label(exchange.getCompanyNameCn());
				else
					return new Label();
			}
		});
		
		futurePosTable.addGeneratedColumn("costPrice", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativeStockBalanceDetail elementData = (DerivativeStockBalanceDetail) itemId;
				
				Label label = new Label(elementData.getCostPrice().toString());
				formatLabel(label);
				
				return label;
			}
		});
		
		
		futurePosTable.addGeneratedColumn("marketPrice", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativeStockBalanceDetail elementData = (DerivativeStockBalanceDetail) itemId;
				
				Label label = new Label(elementData.getMarketPrice().toString());
				formatLabel(label);
				
				return label;
			}
		});
		
		futurePosTable.setVisibleColumns("productCode", "productName", "lot","porfit","porfitPercent","marketValue", "costPrice" , "marketPrice","market" );
		
		container.addAll(derivativeStockBalanceDetailService.findByTradeDateAndAccount(validTradeDate, account));
		futurePosTable.setPageLength(container.size());
		return futurePosTable;
	}
	
	private void formatLabel(Label label) {
		if (StringUtils.isTrimEmpty(label.getValue())) {
			label.setValue("-");
			
			return ;
		}
		
		String sPattern = "^-(\\d+,)*\\d+(\\.\\d*)?$";
		String txt = label.getValue();
		
		if (Pattern.matches(sPattern, txt)) {
			label.setValue("(" + txt.substring(1) + ")");
		}
	}
	

	private Chart profitDetailChart(){
		Chart chart = new Chart(ChartType.COLUMN);
		chart.setHeight("450px");
		chart.setWidth("50%");
		
		Configuration configuration = chart.getConfiguration();
        configuration.getTitle().setText("损益结构");
        
        XAxis xAxis = new XAxis();
        xAxis.setCategories(new String[] { "期货", "股票", "现货"});
        configuration.addxAxis(xAxis);

        configuration.getLegend().setEnabled(false);

        YAxis yAxis = configuration.getyAxis();
        yAxis.setTitle(new AxisTitle("万元"));
        yAxis.setMin(0);
        yAxis.setStartOnTick(false);
        yAxis.setShowFirstLabel(false);
        
        Legend legend = new Legend();
        legend.setAlign(HorizontalAlign.RIGHT);
        legend.setFloating(true);
        legend.setVerticalAlign(VerticalAlign.TOP);
        legend.setX(-100);
        legend.setY(20);
        configuration.setLegend(legend);
        
        DataSeries ls = new DataSeries();
        PlotOptionsColumn plotOptions = new PlotOptionsColumn();
        plotOptions.setStacking(Stacking.NORMAL);
        ls.setPlotOptions(plotOptions);

        DerivativeTrust trust = derivativeTrustService.findById(1);
        ls.setName(trust.getTrustName());
        
        DerivativeTrustDetail trustDetail = 
        		derivativeTrustDetailService.findOneByTradeDateAndTrustAndTotalAmount(validTradeDate, trust.getId());
        DerivativeStockBalance stockBalance = 
        		derivativeStockBalanceService.findOneByTradeDateAndAccountAndRealProfitAmount(validTradeDate, 2);
        DerivativeBalance futureBalance = 
        		derivativeBalanceService.findOneByTradeDateAndAccountAndBalanceAmount(validTradeDate, 2);
        
        BigDecimal subtract = new BigDecimal(0);
        if (futureBalance != null && futureBalance.getBalanceAmount() != null 
	    		&& trust.getInitialFutureAmount() != null)
	    	subtract = futureBalance.getBalanceAmount().subtract(trust.getInitialFutureAmount()).divide(new BigDecimal("10000"),2,BigDecimal.ROUND_HALF_UP);
        DataSeriesItem futureItem = new DataSeriesItem("期货", subtract);
        ls.add(futureItem);
        
        BigDecimal add = new BigDecimal(0);
	    if (stockBalance != null && stockBalance.getRealProfitAmount() != null 
	    		&& stockBalance.getUnrealProfitAmount() != null)
	    	add = stockBalance.getRealProfitAmount().add(stockBalance.getUnrealProfitAmount()).divide(new BigDecimal("10000"),2,BigDecimal.ROUND_HALF_UP);
        DataSeriesItem stockItem = new DataSeriesItem("股票", add);
        ls.add(stockItem);
        
        BigDecimal divide = new BigDecimal(0);
	    divide = new BigDecimal("12313");
        DataSeriesItem gcItem = new DataSeriesItem("现货", divide);
        ls.add(gcItem);
        
        configuration.addSeries(ls);
        
		return chart;
	}
	
	private Chart profitChart(){
		Chart chart = new Chart();
		chart.setHeight("450px");
		chart.setWidth("50%");
		
		Configuration configuration = chart.getConfiguration();
        configuration.getChart().setType(ChartType.LINE);
        configuration.getChart().setMarginRight(130);
        configuration.getChart().setMarginBottom(25);
        
        configuration.getTitle().setText("净利润(YTD)");
        
        configuration.getxAxis().setType(AxisType.DATETIME);
        configuration.getxAxis().setMinRange(24*3600*1000);
        configuration.getxAxis().setDateTimeLabelFormats(new DateTimeLabelFormats("%e. %b", "%b"));

        configuration.getLegend().setEnabled(false);

        YAxis yAxis = configuration.getyAxis();
        yAxis.setTitle(new AxisTitle("万元"));
        yAxis.setMin(-100);
        yAxis.setStartOnTick(false);
        yAxis.setShowFirstLabel(false);
        
        DataSeries ls = new DataSeries();
        ls.setPlotOptions(new PlotOptionsSpline());

        DerivativeTrust trust = derivativeTrustService.findById(1);
        List<DerivativeTrustDetail> trustDetailList = derivativeTrustDetailService.findByDerivativeTrust(tradeDate, trust);
        ls.setName(trust.getTrustName());
        for (DerivativeTrustDetail trustDetail:trustDetailList) {
        	if(trustDetail.getTrustTotalAmount()!=null){
	            DataSeriesItem item = new DataSeriesItem(trustDetail.getTradeDate(),
	            		trustDetail.getTrustTotalAmount().subtract(trustDetail.getDerivativeTrust().getInitialAmount())
	            		.divide(new BigDecimal("10000"),4,BigDecimal.ROUND_HALF_UP));
	            
	            ls.add(item);
        	}
        }

        configuration.addSeries(ls);   
		return chart;
	}
	
	private Chart leverageChart(){
		Chart chart = new Chart();
		chart.setHeight("450px");
		chart.setWidth("50%");
		
		Configuration configuration = chart.getConfiguration();
        configuration.getChart().setType(ChartType.LINE);
        configuration.getChart().setMarginRight(130);
        configuration.getChart().setMarginBottom(25);
        
        configuration.getTitle().setText("杠杆率");
        
        configuration.getxAxis().setType(AxisType.DATETIME);
        configuration.getxAxis().setMinRange(24*3600*1000);
        configuration.getxAxis().setDateTimeLabelFormats(new DateTimeLabelFormats("%e. %b", "%b"));

        configuration.getLegend().setEnabled(false);

        YAxis yAxis = configuration.getyAxis();
        yAxis.setTitle(new AxisTitle("Leverage rate"));
        yAxis.setMin(0);
        yAxis.setStartOnTick(false);
        yAxis.setShowFirstLabel(false);
        
        DataSeries ls = new DataSeries();
        ls.setPlotOptions(new PlotOptionsSpline());

        DerivativeTrust trust = derivativeTrustService.findById(1);
        ls.setName(trust.getTrustName());
        List<DerivativeTrustDetail> trustDetailList = derivativeTrustDetailService.findByDerivativeTrust(tradeDate, trust);
        
        for (DerivativeTrustDetail trustDetail:trustDetailList) {
            DataSeriesItem item = new DataSeriesItem(trustDetail.getTradeDate(),
            		trustDetail.getLeverage()==null?null:trustDetail.getLeverage().setScale(3,BigDecimal.ROUND_HALF_UP));
            ls.add(item);
        }

        configuration.addSeries(ls);   
		return chart;
	}
	
	private Chart unitPriceChart(){
		Chart chart = new Chart();
		chart.setHeight("450px");
		chart.setWidth("50%");
		
		Configuration configuration = chart.getConfiguration();
        configuration.getChart().setType(ChartType.LINE);
        configuration.getChart().setMarginRight(130);
        configuration.getChart().setMarginBottom(25);
        
        configuration.getTitle().setText("净值");
        
        configuration.getxAxis().setType(AxisType.DATETIME);
        configuration.getxAxis().setMinRange(24*3600*1000);
        configuration.getxAxis().setDateTimeLabelFormats(new DateTimeLabelFormats("%e. %b", "%b"));

        configuration.getLegend().setEnabled(false);

        YAxis yAxis = configuration.getyAxis();
        yAxis.setTitle(new AxisTitle("Unit Price"));
        yAxis.setMin(0.9);
        yAxis.setStartOnTick(false);
        yAxis.setShowFirstLabel(false);
        
        DataSeries ls = new DataSeries();
        ls.setPlotOptions(new PlotOptionsSpline());

        DerivativeTrust trust = derivativeTrustService.findById(1);
        ls.setName(trust.getTrustName());
        List<DerivativeTrustDetail> trustDetailList = derivativeTrustDetailService.findByDerivativeTrust(tradeDate, trust);
        
        for (DerivativeTrustDetail trustDetail:trustDetailList) {
        	if(trustDetail.getTrustTotalAmount()!=null 
        			&& trustDetail.getDerivativeTrust() != null && trustDetail.getDerivativeTrust().getIntitalQuantity() != null
        			&& trustDetail.getDerivativeTrust().getIntitalQuantity().compareTo(new BigDecimal(0)) != 0){
	            DataSeriesItem item = new DataSeriesItem(trustDetail.getTradeDate(),
	            		trustDetail.getTrustTotalAmount().divide(trustDetail.getDerivativeTrust().getIntitalQuantity(),3,BigDecimal.ROUND_HALF_UP));
	            ls.add(item);
        	}
        }

        configuration.addSeries(ls);   
		return chart;
	}

	@Override
	public void enter(ViewChangeEvent event) {
		init();
	}

	@Override
	public String getPathName() {
		return "Derivative Balance list";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_EXCEL_O;
	}

	@Override
	public String getViewName() {
		return DERIVATIVE_TRUST_VIEW;
	}

	@Override
	public String getParentViewName() {
		return DerivativeView.DERIVATIVE_VIEW;
	}
}