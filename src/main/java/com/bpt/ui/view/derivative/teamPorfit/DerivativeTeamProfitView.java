package com.bpt.ui.view.derivative.teamPorfit;

import java.math.BigDecimal;
import java.text.DecimalFormat;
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
import com.bpt.service.DerivativeAccountService;
import com.bpt.service.DerivativeBalanceService;
import com.bpt.service.DerivativeFutureGroupBalanceService;
import com.bpt.service.DerivativePositionService;
import com.bpt.service.DerivativeProductService;
import com.bpt.service.DerivativeStockBalanceDetailService;
import com.bpt.service.DerivativeStockBalanceService;
import com.bpt.service.DerivativeSwapService;
import com.bpt.service.DerivativeTrustDetailService;
import com.bpt.service.DerivativeTrustService;
import com.bpt.service.ItemService;
import com.bpt.service.ReportService;
import com.bpt.service.ScheduleService;
import com.bpt.ui.component.ErpIndexedContainer;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.derivative.DerivativeView;
import com.bpt.ui.view.derivative.trust.DerivativeTransactionWindow;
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
import com.vaadin.ui.UI;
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
	private DerivativeAccountService derivativeAccountService;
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
	@Autowired
	private DerivativeSwapService derivativeSwapService;
	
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
	
	private CompanyTeam companyTeam;
	
	private ComboBox teamValue;
	
	private VerticalLayout verticalLayout;
	
	@PostConstruct
	private void init() {
		initUI();
	}
	
	private Label futureDisportValue;
	
	private Label futureProfitValue;
	
	private Label futureQtyAmountValue;
	
	private Label futureTotalAmountValue;
	
	private Label swapProfitValue;
	
	private Label swapQtyAmountValue;
	
	private Label swapAmountValue;
	
	private Label physicalProfitValue;
	
	private Label physicalQtyAmountValue;
	
	private Label physicalAmountValue;
	
	private Label exchangeRateValue;
	
	private Label netProfitValue ;
	
	private void initUI() {
		setSizeFull();
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block erp-gridLayout v-scrollable erp-componentAutoHeight");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		
		setCompositionRoot(mainLayout);

		mainLayout.setCaption("团队损益表");
		
		CssLayout actionLayout = actionLayout();
		mainLayout.addComponent(actionLayout);
		
		GridLayout turstInfo = buildTrustGrid();
		mainLayout.addComponent(turstInfo);
		
		verticalLayout = new VerticalLayout();
		mainLayout.addComponent(verticalLayout);
	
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
		
		teamValue.addValueChangeListener(e->{
			refreshDate();
		});

		return actionLayout;
	}
	
	private void refreshDate(){
		verticalLayout.removeAllComponents();
		
		DecimalFormat decimalFormat = new DecimalFormat("#,##0.##");
		
		if(teamValue.getValue()!=null){
			
			companyTeam = (CompanyTeam) teamValue.getValue();
			account = derivativeAccountService.findByTeam(companyTeam);
			
			if(account !=null){
				GridLayout mainInfo = buildFutureGrid();
				verticalLayout.addComponent(mainInfo);
			
				Table futurePosTable = buildFuturePosTable();
				verticalLayout.addComponent(futurePosTable);
				
				DerivativeBalance balance = derivativeBalanceService.findLatestSetByAccount(account.getId());
				DerivativeTrust trust = derivativeTrustService.findByDerivativeAccount(account);
				if(balance!=null&&trust!=null){
					futureDisportValue.setValue(decimalFormat.format(balance.getDepositAmount()));
					futureProfitValue.setValue(decimalFormat.format(balance.getBalanceAmount().subtract(trust.getInitialFutureAmount())));
				}
				
			}
			
			BigDecimal swapProfit = derivativeSwapService.findSumProfitByTeamId(companyTeam.getId());
			if(swapProfit!=null)
				swapProfitValue.setValue(decimalFormat.format(swapProfit));
			BigDecimal swapAmount =derivativeSwapService.findSumMarketAmountByTeamId(companyTeam.getId());
			if(swapAmount!=null)
				swapAmountValue.setValue(decimalFormat.format(swapAmount));
			BigDecimal swapQtyAmount =derivativeSwapService.findTotalQtyByTeamId(companyTeam.getId());
			if(swapQtyAmount!=null)
				swapQtyAmountValue.setValue(decimalFormat.format(swapQtyAmount));
			
			ErpPagedFilterTable commodityPosTable = buildComodityPosTable();
			verticalLayout.addComponent(commodityPosTable);
			verticalLayout.setExpandRatio(commodityPosTable, 1.0f);
			verticalLayout.addComponent(commodityPosTable.createControls(new PagedFilterControlConfig()));
			
			ErpPagedFilterTable swapPosTable = buildSwapPosTable();
			verticalLayout.addComponent(swapPosTable);
			verticalLayout.setExpandRatio(swapPosTable, 1.0f);
			verticalLayout.addComponent(swapPosTable.createControls(new PagedFilterControlConfig()));

		}
	}

	private GridLayout buildTrustGrid(){
		GridLayout mainInfo = new GridLayout(8,5);
		mainInfo.setWidth("100%");
		mainInfo.setCaption("团队损益详情");
		mainInfo.setSpacing(true);
		mainInfo.addStyleName("erp-form-view");
		mainInfo.setWidth("100%");
		
		
		//期货信息
		Label futureDisport = new Label("期货占用保证金(RMB)");
		futureDisport.addStyleName("erp-control-label");
		
		futureDisportValue = new Label();
		futureDisportValue.addStyleName("erp-form-control");
		
		mainInfo.addComponent(futureDisport, 0, 0);
		mainInfo.addComponent(futureDisportValue, 1, 0);
		
		Label futureProfit = new Label("期货损益(RMB)");
		futureProfit.addStyleName("erp-control-label");
		
		futureProfitValue = new Label();
		futureProfitValue.addStyleName("erp-form-control");
		
		mainInfo.addComponent(futureProfit, 0, 1);
		mainInfo.addComponent(futureProfitValue, 1, 1);
		
		Label futureQtyAmount = new Label("期货总头寸");
		futureQtyAmount.addStyleName("erp-control-label");
		
		futureQtyAmountValue = new Label();
		futureQtyAmountValue.addStyleName("erp-form-control");	
		
		mainInfo.addComponent(futureQtyAmount, 0, 2);
		mainInfo.addComponent(futureQtyAmountValue, 1, 2);
		
		Label futureTotalAmount = new Label("期货总市值(RMB)");
		futureTotalAmount.addStyleName("erp-control-label");
		
		futureTotalAmountValue = new Label();
		futureTotalAmountValue.addStyleName("erp-form-control");	
		
		mainInfo.addComponent(futureTotalAmount, 0, 3);
		mainInfo.addComponent(futureTotalAmountValue, 1, 3);
		
	
		//掉期信息
		Label swapProfit = new Label("掉期损益");
		swapProfit.addStyleName("erp-control-label");
		
		swapProfitValue = new Label();
		swapProfitValue.addStyleName("erp-form-control");

		mainInfo.addComponent(swapProfit, 2, 0);
		mainInfo.addComponent(swapProfitValue, 3, 0);
		
		Label swapQtyAmount = new Label("掉期头寸");
		swapQtyAmount.addStyleName("erp-control-label");
		
		swapQtyAmountValue = new Label();
		swapQtyAmountValue.addStyleName("erp-form-control");

		mainInfo.addComponent(swapQtyAmount, 2, 1);
		mainInfo.addComponent(swapQtyAmountValue, 3, 1);
		
		Label swapAmount = new Label("掉期总市值");
		swapAmount.addStyleName("erp-control-label");
		
		swapAmountValue = new Label();
		swapAmountValue.addStyleName("erp-form-control");

		mainInfo.addComponent(swapAmount, 2, 2);
		mainInfo.addComponent(swapAmountValue, 3, 2);
		
		Label physicalProfit = new Label("现货净利润");
		physicalProfit.addStyleName("erp-control-label");
		
		physicalProfitValue = new Label("");
		physicalProfitValue.addStyleName("erp-form-control");
		
		mainInfo.addComponent(physicalProfit, 4, 0);
		mainInfo.addComponent(physicalProfitValue, 5, 0);
		
		Label physicalQtyAmount = new Label("现货净头寸");
		physicalQtyAmount.addStyleName("erp-control-label");
		
		physicalQtyAmountValue = new Label("");
		physicalQtyAmountValue.addStyleName("erp-form-control");

		mainInfo.addComponent(physicalQtyAmount, 4, 1);
		mainInfo.addComponent(physicalQtyAmountValue, 5, 1);
		
		Label physicalAmount = new Label("现货总市值");
		physicalAmount.addStyleName("erp-control-label");
		
		physicalAmountValue = new Label("");
		physicalAmountValue.addStyleName("erp-form-control");
		
		mainInfo.addComponent(physicalAmount, 4, 2);
		mainInfo.addComponent(physicalAmountValue, 5, 2);
		
		Label exchangeRate = new Label("汇率");
		exchangeRate.addStyleName("erp-control-label");
		
		exchangeRateValue = new Label();
		exchangeRateValue.addStyleName("erp-form-control");

		mainInfo.addComponent(exchangeRate, 6, 0);
		mainInfo.addComponent(exchangeRateValue, 7, 0);
		
		Label netProfit = new Label("总利润");
		netProfit.addStyleName("erp-control-label");
		
		netProfitValue = new Label("");
		netProfitValue.addStyleName("erp-form-control");

		mainInfo.addComponent(netProfit, 6, 1);
		mainInfo.addComponent(netProfitValue, 7, 1);
		
		return mainInfo;
	}
	
	private GridLayout buildFutureGrid(){
		List<Item> alltypeList = itemService.findByGroup(79);
				
		typeList = new Vector();
		
		for(Item type:alltypeList){
			DerivativeFutureGroupBalance balance = 
					derivativeFutureGroupBalanceService.findOneByTradeDateByAccountAndFutureGroup(validTradeDate, account.getId(), type.getId());
			if(balance!=null)
				typeList.add(type);
		}
		
		GridLayout mainInfo = new GridLayout(typeList.size()+2,6);

		mainInfo.setSpacing(true);
		mainInfo.setWidth("100%");
		mainInfo.addStyleName("erp-form-view");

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
					derivativeFutureGroupBalanceService.findOneByTradeDateByAccountAndFutureGroup(validTradeDate, account.getId(), type.getId());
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
		
		if(teamValue.getValue()!=null){
			sql += " AND contractall.profit_center_id = "+((CompanyTeam)teamValue.getValue()).getId();
			datas = reportService.findMapObjBySQL(sql);
			
			for (Entry<String, String> entry : headerEndatas.entrySet()) {
				comodityPosTable.setColumnHeader(entry.getKey(), entry.getValue());
			}
		}
		
		if(datas.size()<25){
			comodityPosTable.setPageLength(datas.size());
		}
			
		container.addAll(datas);
		return comodityPosTable;
	}
	
	private ErpPagedFilterTable buildSwapPosTable() {
		ErpPagedFilterTable swapPosTable = context.getBean(ErpPagedFilterTable.class,
				"b02842af-ca81-11e7-9a79-0894ef04d73c");
		Map<String, String> headerEndatas = new LinkedHashMap<String, String>();
		List<Map<String, Object>> datas = null;
		
		Map<String, Object> tabsMap = new LinkedHashMap<String, Object>();
		
		tabsMap.put("swap_type", String.class.getName());
		tabsMap.put("swap_contract", String.class.getName());
		tabsMap.put("qty", BigDecimal.class.getName());
		tabsMap.put("open_price", BigDecimal.class.getName());
		tabsMap.put("current_price", BigDecimal.class.getName());
		tabsMap.put("market_amount", BigDecimal.class.getName());
		tabsMap.put("profit", BigDecimal.class.getName());
		
		headerEndatas.put("swap_type", "掉期种类");
		headerEndatas.put("swap_contract", "掉期合约");
		headerEndatas.put("qty", "总头寸");
		headerEndatas.put("current_price", "当前价格");
		headerEndatas.put("market_amount", "当前市值");
		headerEndatas.put("open_price", "开仓成本");
		headerEndatas.put("profit", "浮动损益");
		
		ErpIndexedContainer container = new ErpIndexedContainer(tabsMap);
		swapPosTable.setContainerDataSource(container);
		
		String sql = reportService.getSQL(StringConstants.TeamSwapSummary);
		
		if(teamValue.getValue()!=null){
			sql += " team_id = "+((CompanyTeam)teamValue.getValue()).getId();
			datas = reportService.findMapObjBySQL(sql);
			
			for (Entry<String, String> entry : headerEndatas.entrySet()) {
				swapPosTable.setColumnHeader(entry.getKey(), entry.getValue());
			}
		}
		
		if(datas.size()<25){
			swapPosTable.setPageLength(datas.size());
		}
			
		container.addAll(datas);
		return swapPosTable;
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