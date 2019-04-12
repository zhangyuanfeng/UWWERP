package com.bpt.ui.view.derivative.trust;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Company;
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
import com.bpt.service.DerivativeBalanceService;
import com.bpt.service.DerivativeFutureGroupBalanceService;
import com.bpt.service.DerivativeMatrixVarService;
import com.bpt.service.DerivativePositionService;
import com.bpt.service.DerivativeProductService;
import com.bpt.service.DerivativeStockBalanceDetailService;
import com.bpt.service.DerivativeStockBalanceService;
import com.bpt.service.DerivativeTrustDetailService;
import com.bpt.service.DerivativeTrustService;
import com.bpt.service.ItemService;
import com.bpt.service.ScheduleService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.derivative.DerivativeView;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.addon.charts.Chart;
import com.vaadin.addon.charts.model.AxisTitle;
import com.vaadin.addon.charts.model.AxisType;
import com.vaadin.addon.charts.model.ChartType;
import com.vaadin.addon.charts.model.Configuration;
import com.vaadin.addon.charts.model.Cursor;
import com.vaadin.addon.charts.model.DataLabels;
import com.vaadin.addon.charts.model.DataSeries;
import com.vaadin.addon.charts.model.DataSeriesItem;
import com.vaadin.addon.charts.model.DateTimeLabelFormats;
import com.vaadin.addon.charts.model.HorizontalAlign;
import com.vaadin.addon.charts.model.Legend;
import com.vaadin.addon.charts.model.PlotOptionsColumn;
import com.vaadin.addon.charts.model.PlotOptionsSpline;
import com.vaadin.addon.charts.model.Shape;
import com.vaadin.addon.charts.model.Stacking;
import com.vaadin.addon.charts.model.VerticalAlign;
import com.vaadin.addon.charts.model.XAxis;
import com.vaadin.addon.charts.model.YAxis;
import com.vaadin.addon.charts.model.style.SolidColor;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.UI;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = DerivativeTrustView.DERIVATIVE_TRUST_VIEW)
public class DerivativeTrustView extends CustomComponent implements BaseView {
	public final static String DERIVATIVE_TRUST_VIEW = "derivativeTrustView";
	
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
	private DerivativeMatrixVarService derivativeMatrixVarService;
	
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
	
	private DateField tradeDateValue;
	
	private VerticalLayout verticalLayout;
	
	private ComboBox accountList;
	
	private DerivativeTrust trustAccount;
	
	@PostConstruct
	private void init() {
		tradeDate = new Date();
		trustAccount = derivativeTrustService.findById(1);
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
		
		CssLayout btLayout = new CssLayout();
		verticalLayout.addComponent(btLayout);
		btLayout.setWidth("100%");
		
		Button searchBtn = new Button("Transaction Search");
		searchBtn.setIcon(FontAwesome.SEARCH);
		searchBtn.addStyleName("erp-btn erp-primary erp-pull-right");
		btLayout.addComponent(searchBtn);
		
		searchBtn.addClickListener(e -> {
			DerivativeTransactionWindow window = new DerivativeTransactionWindow(context);
			window.initData(tradeDate, account.getId(), ItemEnum.getInstance().DERIVATIVE_TYPE_STOCK.getId(), null);
			window.setWidth("1200px");
			UI.getCurrent().addWindow(window);
		});
		
		Table stockPosTable = buildStockPosTable();
		verticalLayout.addComponent(stockPosTable);
		
		VerticalLayout charttableLayout = new VerticalLayout();
		verticalLayout.addComponent(charttableLayout);
		
		Chart leverageChart = leverageChart();
		charttableLayout.addComponent(leverageChart);
		Chart unitPriceChart = unitPriceChart();
		charttableLayout.addComponent(unitPriceChart);
		
		Chart profitChart = profitChart();
		charttableLayout.addComponent(profitChart);
		Chart profitDetailChart = profitDetailChart();
		charttableLayout.addComponent(profitDetailChart);
	}
	
	private CssLayout actionLayout() {
		CssLayout actionLayout = new CssLayout();
		actionLayout.addStyleName("erp-pr-100");
		actionLayout.setWidth("100%");
		
		Button export = new Button("刷新");
		actionLayout.addComponent(export);
		export.addStyleName("erp-btn erp-primary erp-pull-right erp-mr-5");
		
		tradeDateValue = new DateField();
		actionLayout.addComponent(tradeDateValue);
		tradeDateValue.setDateFormat("yyyy-MM-dd");
		tradeDateValue.setValue(new Date());
		tradeDateValue.addStyleName("erp-pull-right erp-mr-10");

		tradeDateValue.addValueChangeListener(e -> {
			if (tradeDateValue.getValue() != null) {
				tradeDate = tradeDateValue.getValue();
			}
		});
		
		accountList = new ComboBox();
		actionLayout.addComponent(accountList);
		accountList.addStyleName("erp-form-control erp-pull-right erp-mr-10");
		accountList.setRequired(true);
		accountList.setRequiredError("Trust Account can not be null.");
		List<DerivativeTrust> trustList = derivativeTrustService.findAll();
		BeanItemContainer<DerivativeTrust> accountListContainer = new BeanItemContainer<DerivativeTrust>(DerivativeTrust.class);
		accountListContainer.addAll(trustList);
		accountList.setContainerDataSource(accountListContainer);
		accountList.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		accountList.setItemCaptionPropertyId("trustName");
		accountList.setNullSelectionAllowed(false);
		
		accountList.setValue(trustAccount);
		
		accountList.addValueChangeListener(e -> {
			if (accountList.getValue() != null) {
				trustAccount = (DerivativeTrust) accountList.getValue();
			}
		});
		
		
		export.addClickListener(e -> {
			if (tradeDateValue.getValue() != null) {
				verticalLayout.removeAllComponents();
				
				GridLayout turstInfo = buildTrustGrid();
				verticalLayout.addComponent(turstInfo);

				GridLayout mainInfo = buildFutureGrid();
				verticalLayout.addComponent(mainInfo);
				
				Table futurePosTable = buildFuturePosTable();
				verticalLayout.addComponent(futurePosTable);
				
				Table stockPosTable = buildStockPosTable();
				verticalLayout.addComponent(stockPosTable);
				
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
		});
/*		
		Button export = new Button(StringConstants.Export);
		actionLayout.addComponent(export);
		export.addStyleName("erp-btn erp-primary erp-pull-right erp-mr-5");
		
		DerivativeTrustReport report = context.getBean(DerivativeTrustReport.class);
		report.initData(new Date());

		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
		tradeDate = new Date();
		
		FileDownloader exportDownloader = new FileDownloader(
				new StreamResource(report, "Derivative_Trust_Report_Export_"+ sdf.format(tradeDate) +".xlsx"));
		exportDownloader.extend(export);
		
		tradeDateValue = new DateField();
		actionLayout.addComponent(tradeDateValue);
		tradeDateValue.setDateFormat("yyyy-MM-dd");
		tradeDateValue.setValue(new Date());
		tradeDateValue.addStyleName("erp-pull-right erp-mr-10");

		tradeDateValue.addValueChangeListener(e -> {
			if (tradeDateValue.getValue() != null) {
				tradeDate = tradeDateValue.getValue();
				
				report.initData(tradeDate);
			}
		});
*/		
		return actionLayout;
	}

	private GridLayout buildTrustGrid(){
		GridLayout mainInfo = new GridLayout(8,5);
		mainInfo.setWidth("100%");
		mainInfo.setSpacing(true);
		mainInfo.addStyleName("erp-form-view");
		mainInfo.setWidth("100%");
		
		account = trustAccount.getDerivativeAccount();
		
		DerivativeTrust trust = trustAccount;
		
		validTradeDate = 
				derivativeTrustDetailService.findValidDateByTradeDateAndTrust(tradeDate, trust.getId());
		
		DerivativeBalance futureBalance = 
				derivativeBalanceService.findOneByTradeDateAndAccountAndBalanceAmount(validTradeDate, trustAccount.getDerivativeAccount().getId());
		
		DerivativeStockBalance stockBalance = 
				derivativeStockBalanceService.findOneByTradeDateAndAccountAndRealProfitAmount(validTradeDate, trustAccount.getDerivativeAccount().getId());
		
		DerivativeTrustDetail trustDetail = 
				derivativeTrustDetailService.findOneByTradeDateAndTrustAndTotalAmount(validTradeDate, trust.getId());
		
		DerivativeTrustDetail leverageDetail = 
				derivativeTrustDetailService.findOneByTradeDateAndTrustAndLeverage(validTradeDate, trust.getId());

		BigDecimal totalMagFee = derivativeTrustDetailService.findSumManageFeeByDateAndTrust(validTradeDate, trust.getId());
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
		
		Label otherInitalAmount = new Label("股票账户初始金额");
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
		
		Label gcAmount = new Label("逆回购及利息收益");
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
		
		Label trustRemain = new Label("托管账户余额");
		trustRemain.addStyleName("erp-control-label");
		
		Label trustRemainValue = new Label("-");
		trustRemainValue.addStyleName("erp-form-control");
		
		mainInfo.addComponent(trustRemain, 4, 0);
		mainInfo.addComponent(trustRemainValue, 5, 0);
		
		Label mgrFee = new Label("已扣管理费");
		mgrFee.addStyleName("erp-control-label");
		
		Label mgrFeeValue = new Label();
		mgrFeeValue.addStyleName("erp-form-control");
		mgrFeeValue.setValue(NumberUtils.numberToMoneryString(totalMagFee.setScale(2,BigDecimal.ROUND_HALF_UP),true));
		
		formatLabel(mgrFeeValue);
		
		mainInfo.addComponent(mgrFee, 4, 1);
		mainInfo.addComponent(mgrFeeValue, 5, 1);
		
		Label otherFee = new Label("已扣外包服务费");
		otherFee.addStyleName("erp-control-label");
		
		Label otherFeeValue = new Label();
		otherFeeValue.addStyleName("erp-form-control");
		otherFeeValue.setValue(NumberUtils.numberToMoneryString(totalTrustFee.add(totalOSFee).setScale(2,BigDecimal.ROUND_HALF_UP),true));
		
		formatLabel(otherFeeValue);
		
		mainInfo.addComponent(otherFee, 4, 2);
		mainInfo.addComponent(otherFeeValue, 5, 2);
		
		Label var = new Label("VaR");
		var.addStyleName("erp-control-label");
		
		Label varValue = new Label();
		varValue.addStyleName("erp-form-control");
		varValue.setValue(NumberUtils.numberToMoneryString(derivativeMatrixVarService.caulateVar(account, validTradeDate),true));
		
		formatLabel(varValue);
		
		mainInfo.addComponent(var, 4, 3);
		mainInfo.addComponent(varValue, 5, 3);
		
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
//			netValue = futureBalance.getBalanceAmount().subtract(trust.getInitialFutureAmount()).add(stockBalance.getRealProfitAmount()
//					.add(stockBalance.getUnrealProfitAmount())).add(gc).subtract(totalMagFee).subtract(totalTrustFee).subtract(totalOSFee);
			netValue = trustDetail.getTrustTotalAmount().subtract(trust.getIntitalQuantity());
			netProfitValue.setValue(NumberUtils.numberToMoneryString(netValue.setScale(2,BigDecimal.ROUND_HALF_UP),true));
		}
		
		formatLabel(netProfitValue);
		
		mainInfo.addComponent(netProfit, 6, 1);
		mainInfo.addComponent(netProfitValue, 7, 1);
		
		Label netPrice = new Label("净值");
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
		List<Item> alltypeList = itemService.findByGroup(79);
		typeList = new Vector();
		
		for(Item type:alltypeList){
			DerivativeFutureGroupBalance balance = 
					derivativeFutureGroupBalanceService.findOneByTradeDateByAccountAndFutureGroup(validTradeDate, trustAccount.getDerivativeAccount().getId(), type.getId());
			if(balance!=null)
				typeList.add(type);
		}
		
		GridLayout mainInfo = new GridLayout(typeList.size()+2,6);

		mainInfo.setSpacing(true);
		mainInfo.setWidth("100%");
		mainInfo.addStyleName("erp-form-view");
		account = trustAccount.getDerivativeAccount();
		DerivativeTrust trust = trustAccount;
		
		List<BigDecimal> numList = new ArrayList<>();
		for (int j = 0; j < 6; j ++) {
			numList.add(new BigDecimal(0));
		}
		
		int i = 1;
		BigDecimal num = null;
		for(Item type:typeList){
			DerivativeFutureGroupBalance balance = 
					derivativeFutureGroupBalanceService.findOneByTradeDateByAccountAndFutureGroup(validTradeDate, account.getId(), type.getId());
			
			if(balance != null) {
				Button BrowseBtn = new Button(type.getName());
				BrowseBtn.addStyleName("link erp-txt-blue");
				BrowseBtn.addClickListener(e -> {
					DerivativeTransactionWindow window = new DerivativeTransactionWindow(context);
					window.initData(tradeDate, account.getId(), type.getId(), null);
					window.setWidth("1200px");
					UI.getCurrent().addWindow(window);
				});
				Label nameLabel = new Label(type.getName());
				nameLabels.add(nameLabel);
				mainInfo.addComponent(BrowseBtn,i,0);
				
 				BigDecimal subtract = new BigDecimal(0);
				if (balance.getTotalGrossProfit() != null) 
					subtract = balance.getTotalGrossProfit();
				if (balance.getTodayGrossProfit() != null)
					subtract = subtract.subtract(balance.getTodayGrossProfit()).setScale(2,BigDecimal.ROUND_HALF_UP);
				
				num = numList.get(1).add(subtract);
				numList.set(1, num);
				Label yestProfitLabel = new Label(NumberUtils.numberToMoneryString(subtract, true));
				yestProfitLabel.setWidth("");

				formatLabel(yestProfitLabel);
				
				yestProfitLabels.add(yestProfitLabel);
				mainInfo.addComponent(yestProfitLabel,i,1);
				
				num = numList.get(2).add(balance.getTodayGrossProfit().setScale(2,BigDecimal.ROUND_HALF_UP));
				numList.set(2, num);
				Label todayProfitLabel = new Label(NumberUtils.numberToMoneryString(balance.getTodayGrossProfit().setScale(2,BigDecimal.ROUND_HALF_UP), true));
				todayProfitLabel.setWidth("");
				
				formatLabel(todayProfitLabel);
				
				todayProfitLabels.add(todayProfitLabel);
				mainInfo.addComponent(todayProfitLabel,i,2);
				
				num = numList.get(3).add(balance.getTotalGrossProfit().setScale(2,BigDecimal.ROUND_HALF_UP));
				numList.set(3, num);
				Label gProfitLabel = new Label(NumberUtils.numberToMoneryString(balance.getTotalGrossProfit().setScale(2,BigDecimal.ROUND_HALF_UP), true));
				gProfitLabel.setWidth("");
				
				formatLabel(gProfitLabel);
				
				gProfitLabels.add(gProfitLabel);
				mainInfo.addComponent(gProfitLabel,i,3);
				
				num = numList.get(4).add(balance.getTotalCost().setScale(2,BigDecimal.ROUND_HALF_UP));
				numList.set(4, num);
				Label totalCostLabel = new Label(NumberUtils.numberToMoneryString(balance.getTotalCost().setScale(2,BigDecimal.ROUND_HALF_UP), true));
				totalCostLabel.setWidth("");
				
				formatLabel(totalCostLabel);
				
				totalCostLabels.add(totalCostLabel);
				mainInfo.addComponent(totalCostLabel,i,4);
				
				num = numList.get(5).add(balance.getTotalNetProfit().setScale(2,BigDecimal.ROUND_HALF_UP));
				numList.set(5, num);
				Label totalProfitLabel = new Label(NumberUtils.numberToMoneryString(balance.getTotalNetProfit().setScale(2,BigDecimal.ROUND_HALF_UP), true));
				totalProfitLabel.setWidth("");
				
				formatLabel(totalProfitLabel);
				
				totalProfitLabels.add(totalProfitLabel);
				mainInfo.addComponent(totalProfitLabel,i,5);
			}
			
			i++;
		}
		
		for (int j = 1; j < 6; j ++) {
			Label numLabel = new Label(NumberUtils.numberToMoneryString(numList.get(j), true));
			numLabel.setWidth("");
			
			formatLabel(numLabel);
			
			totalProfitLabels.add(numLabel);
			mainInfo.addComponent(numLabel,i,j);
		}
		
		Label totalLabel = new Label("总计");
		totalLabel.setWidth("");
		mainInfo.addComponent(totalLabel,i,0);
		
		Label yestProfitNameLabel = new Label("昨日总利润");
		yestProfitNameLabel.setWidth("");
		mainInfo.addComponent(yestProfitNameLabel,0,1);
		
		Label todayProfitNameLabel = new Label("当日利润");
		todayProfitNameLabel.setWidth("");
		mainInfo.addComponent(todayProfitNameLabel,0,2);
		
		Label gProfitNameLabel = new Label("总利润(YTD)");
		gProfitNameLabel.setWidth("");
		mainInfo.addComponent(gProfitNameLabel,0,3);
		
		Label totalCostNameLabel = new Label("费用(YTD)");
		totalCostNameLabel.setWidth("");
		mainInfo.addComponent(totalCostNameLabel,0,4);
		
		Label totalProfitNameLabel = new Label("净利润(YTD)");
		totalProfitNameLabel.setWidth("");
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
			//按期货种类查找头寸
			List<DerivativePosition> elementDataList = 
					derivativePositionService.findListByTradeDateAndAccountAndFutureType(validTradeDate, account, type.getId());
			
			Integer qty = 0;
			
			//logger.info("ListSize:"+elementDataList.size()+"|TypeId:"+type.getId());
			
			for(DerivativePosition elementData:elementDataList){
				//单个品种头寸
				//logger.info("Product:"+elementData.getProduct().getProductName());
				if (elementData.getLot() != null) {
					lot.put(elementData.getProduct().getId(), elementData.getLot());
				}
				
				if (elementData.getLot() != null && elementData.getLot().intValue() != 0 
						&& elementData.getProduct() != null && elementData.getProduct().getLotVolume() != 0) {
					qty = qty + new BigDecimal(elementData.getLot()).multiply(new BigDecimal(elementData.getProduct().getLotVolume())).intValue();
				}
			}
			
			if(elementDataList.size() > 0){
				title.put(type.getId(), qty);
			}
		}
		
		List<String> visible = new ArrayList<>();
		visible.add("month");
		
		futurePosTable.setColumnHeader("month", "净持仓");
		futurePosTable.addContainerProperty("month", Label.class, null);
		futurePosTable.setColumnExpandRatio("month", 1.0f);
		
		BigDecimal num = null;
		for(Item type : typeList) {
				visible.add(type.getId().toString());
				
				Integer data = title.containsKey(type.getId()) ? title.get(type.getId()) : null;
				String str = data == null ? "-" : (data.intValue() < 0 ? "("+ Math.abs(data) +")" : data.toString());
				
				futurePosTable.setColumnHeader(type.getId().toString(), str);
				futurePosTable.addContainerProperty(type.getId().toString(), Label.class, null);
				futurePosTable.setColumnExpandRatio(type.getId().toString(), 1.0f);
				
				if (data != null) {
					if (num == null) {
						num = new BigDecimal(data);
					} else {
						num = num.add(new BigDecimal(data));
					}
				}
				
		}
		
		visible.add("-");
		String str = num == null ? "-" : (num.compareTo(new BigDecimal(0)) == -1 ? "("+ Math.abs(num.intValue()) +")" : num.toString());
		
		futurePosTable.setColumnHeader("-", str);
		futurePosTable.addContainerProperty("-", Label.class, null);
		futurePosTable.setColumnExpandRatio("-", 1.0f);
		
		futurePosTable.setVisibleColumns(visible.toArray());
		
		logger.info("LotData:"+lot.toString());
		
		List<String> monthList = derivativePositionService.getMonthList(tradeDate);
		for (int j = 0; j < monthList.size(); j ++) {
			Object[] linesTypical = new Object[visible.size()];
			
			String month = monthList.get(j);
			Label monthLabel = new Label(month);
			linesTypical[0] = monthLabel;
			
			int i = 1;
			num = new BigDecimal(0);
			for(Item type : typeList) {
				DerivativeFutureGroupBalance balance = 
						derivativeFutureGroupBalanceService.findOneByTradeDateByAccountAndFutureGroup(validTradeDate, trustAccount.getDerivativeAccount().getId(), type.getId());
				if(balance!=null){
					month = month.replace("年", "").replace("月", "").replace("-", "");
	//				logger.info("Code:"+month.substring(1)+"Type:"+type.getId());
					DerivativeProduct product = derivativeProductService.findByDateAndFutureGroup(month, type.getId());
					
					BigDecimal qty  = null;
	
					if (product!=null&&lot.get(product.getId()) != null 
							&& product != null && product.getLotVolume() != 0) {
						qty = new BigDecimal(lot.get(product.getId())).multiply(new BigDecimal(product.getLotVolume()));
					}
					
					Label label = new Label("-");
					
					if (qty != null) {
						label.setValue(qty.toString());
						formatLabel(label);
						
						num = num.add(qty);
					}
					
					linesTypical[i] = label;
					
					i ++;
				}
			}
			
			Label label = new Label("-");
			
			if (num.compareTo(new BigDecimal(0)) != 0) {
				label.setValue(num.toString());
				label.setStyleName("bold");
				formatLabel(label);
			}
			
			linesTypical[i] = label;
			
			futurePosTable.addItem(linesTypical, new Integer(j + 1));
		}
		
		futurePosTable.setPageLength(monthList.size());
		
		return futurePosTable;
	}
	
	private Table buildStockPosTable() {
		Table futurePosTable = new Table();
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
				
				Button browseBtn = new Button(elementData.getProduct().getProductName());
				browseBtn.addStyleName("link erp-txt-blue");
				browseBtn.addClickListener(e -> {
					DerivativeTransactionWindow window = new DerivativeTransactionWindow(context);
					window.initData(tradeDate, account.getId(), elementData.getProduct().getFutureGroup(), elementData.getProduct().getId());
					window.setWidth("1200px");
					UI.getCurrent().addWindow(window);
				});
				
				return browseBtn;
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
		
		if (txt.startsWith("-")) {
			label.setValue("(" + txt.substring(1) + ")");
		}
	}
	
	private Chart leverageChart(){
		Chart leverage = new Chart();
		leverage.setHeight("450px");
		leverage.setWidth("100%");
		
		Configuration configuration = leverage.getConfiguration();
        configuration.getChart().setType(ChartType.LINE);
        configuration.getChart().setMarginRight(130);
        configuration.getChart().setMarginBottom(25);
        
        
        configuration.getTitle().setText("杠杆率");
        
        configuration.getxAxis().setType(AxisType.DATETIME);
        configuration.getxAxis().setMinRange(24*3600*1000*30);
        DateTimeLabelFormats dataformate = new DateTimeLabelFormats("%b \'%y", "%Y");
        dataformate.setDay("%e. %b \'%y");
        dataformate.setWeek("%e. %b \'%y");
        configuration.getxAxis().setDateTimeLabelFormats(dataformate);


        configuration.getLegend().setEnabled(false);

        YAxis yAxis = configuration.getyAxis();
        yAxis.setTitle(new AxisTitle("Leverage rate"));
        yAxis.setMin(0);
        yAxis.setStartOnTick(false);
        yAxis.setShowFirstLabel(false);
        
        DataSeries ls = new DataSeries();
        ls.setPlotOptions(new PlotOptionsSpline());

		account = trustAccount.getDerivativeAccount();
		DerivativeTrust trust = trustAccount;
		
        ls.setName(trust.getTrustName());
        List<DerivativeTrustDetail> trustDetailList = derivativeTrustDetailService.findByDerivativeTrust(tradeDate, trust);
        
        for (DerivativeTrustDetail trustDetail:trustDetailList) {
            DataSeriesItem item = new DataSeriesItem(trustDetail.getTradeDate(),
            		trustDetail.getLeverage()==null?null:trustDetail.getLeverage().setScale(3,BigDecimal.ROUND_HALF_UP));
            ls.add(item);
        }
        
        DataLabels callout = new DataLabels(true);
        callout.setShape(Shape.CALLOUT);
        callout.setBackgroundColor(SolidColor.BLANCHEDALMOND);
        callout.setY(-10);
        ls.get(0).setDataLabels(callout);

        configuration.addSeries(ls); 
		return leverage;
	}
	
	private Chart unitPriceChart(){
		Chart unitPrice = new Chart();
		unitPrice.setHeight("450px");
		unitPrice.setWidth("100%");
		
		Configuration configuration = unitPrice.getConfiguration();
        configuration.getChart().setType(ChartType.LINE);
        configuration.getChart().setMarginRight(130);
        configuration.getChart().setMarginBottom(25);
        
        configuration.getTitle().setText("净值");
        
        configuration.getxAxis().setType(AxisType.DATETIME);
        configuration.getxAxis().setMinRange(24*3600*1000*30);
        DateTimeLabelFormats dataformate = new DateTimeLabelFormats("%b \'%y", "%Y");
        dataformate.setDay("%e. %b \'%y");
        dataformate.setWeek("%e. %b \'%y");
        configuration.getxAxis().setDateTimeLabelFormats(dataformate);

        configuration.getLegend().setEnabled(false);

        YAxis yAxis = configuration.getyAxis();
        yAxis.setTitle(new AxisTitle("Unit Price"));
        yAxis.setMin(0.9);
        yAxis.setStartOnTick(false);
        yAxis.setShowFirstLabel(false);
        
        DataSeries ls = new DataSeries();
        ls.setPlotOptions(new PlotOptionsSpline());

		account = trustAccount.getDerivativeAccount();
		DerivativeTrust trust = trustAccount;
		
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
        
        DataLabels callout = new DataLabels(true);
        callout.setShape(Shape.CALLOUT);
        callout.setBackgroundColor(SolidColor.BLANCHEDALMOND);
        callout.setY(-10);
        ls.get(0).setDataLabels(callout);

        configuration.addSeries(ls);   
		return unitPrice;
	}
	
	private Chart profitChart(){
		Chart profit = new Chart();
		profit.setHeight("450px");
		profit.setWidth("100%");
		
		Configuration configuration = profit.getConfiguration();
        configuration.getChart().setType(ChartType.LINE);
        configuration.getChart().setMarginRight(130);
        configuration.getChart().setMarginBottom(25);
        
        configuration.getTitle().setText("净利润(YTD)");
        
        configuration.getxAxis().setType(AxisType.DATETIME);
        configuration.getxAxis().setMinRange(24*3600*1000*30);
        DateTimeLabelFormats dataformate = new DateTimeLabelFormats("%b \'%y", "%Y");
        dataformate.setDay("%e. %b \'%y");
        dataformate.setWeek("%e. %b \'%y");
        configuration.getxAxis().setDateTimeLabelFormats(dataformate);

        configuration.getLegend().setEnabled(false);

        YAxis yAxis = configuration.getyAxis();
        yAxis.setTitle(new AxisTitle("万元"));
        yAxis.setMin(-100);
        yAxis.setStartOnTick(false);
        yAxis.setShowFirstLabel(false);
        
        DataSeries ls = new DataSeries();
        ls.setPlotOptions(new PlotOptionsSpline());

		account = trustAccount.getDerivativeAccount();
		DerivativeTrust trust = trustAccount;
		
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
        
        DataLabels callout = new DataLabels(true);
        callout.setShape(Shape.CALLOUT);
        callout.setBackgroundColor(SolidColor.BLANCHEDALMOND);
        callout.setY(-10);
        ls.get(0).setDataLabels(callout);

        configuration.addSeries(ls);   
		return profit;
	}
	
	private Chart profitDetailChart(){
		Chart profitDetail = new Chart(ChartType.COLUMN);
		profitDetail.setHeight("450px");
		profitDetail.setWidth("100%");
		
		Configuration configuration = profitDetail.getConfiguration();
        configuration.getTitle().setText("损益结构");
        
        XAxis xAxis = new XAxis();
        xAxis.setCategories(new String[] { "期货", "股票", "逆回购"});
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
        plotOptions.setCursor(Cursor.POINTER);
        plotOptions.setDataLabels(new DataLabels(true));

        ls.setPlotOptions(plotOptions);

        DerivativeTrust trust = derivativeTrustService.findById(1);
        ls.setName(trust.getTrustName());
        
        DerivativeTrustDetail trustDetail = 
        		derivativeTrustDetailService.findOneByTradeDateAndTrustAndTotalAmount(validTradeDate, trust.getId());
        DerivativeStockBalance stockBalance = 
        		derivativeStockBalanceService.findOneByTradeDateAndAccountAndRealProfitAmount(validTradeDate, trustAccount.getDerivativeAccount().getId());
        DerivativeBalance futureBalance = 
        		derivativeBalanceService.findOneByTradeDateAndAccountAndBalanceAmount(validTradeDate, trustAccount.getDerivativeAccount().getId());
        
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
	    if (trustDetail != null && trustDetail.getGcAmount() != null 
	    		&& stockBalance != null && stockBalance.getUnrealProfitAmount() != null)
	    	divide = trustDetail.getGcAmount().divide(new BigDecimal("10000"),2,BigDecimal.ROUND_HALF_UP);
        DataSeriesItem gcItem = new DataSeriesItem("逆回购", divide);
        ls.add(gcItem);
        
        configuration.addSeries(ls);
        
		return profitDetail;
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