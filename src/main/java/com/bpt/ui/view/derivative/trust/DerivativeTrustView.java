package com.bpt.ui.view.derivative.trust;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Vector;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.entity.DerivativeBalance;
import com.bpt.entity.DerivativeFutureGroupBalance;
import com.bpt.entity.Item;
import com.bpt.interfaces.SinaInterface;
import com.bpt.interfaces.derivative.BalanceInterface;
import com.bpt.interfaces.derivative.FutureGroupBalanceInterface;
import com.bpt.interfaces.derivative.FutureTransactionInterface;
import com.bpt.interfaces.derivative.StockInterface;
import com.bpt.interfaces.derivative.TransactionInterface;
import com.bpt.service.ContractresourceService;
import com.bpt.service.DerivativeBalanceService;
import com.bpt.service.DerivativeFutureGroupBalanceService;
import com.bpt.service.DerivativeStockBalanceService;
import com.bpt.service.ItemService;
import com.bpt.service.ScheduleServoce;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.derivative.DerivativeView;
import com.bpt.ui.view.excel.ExcelView;
import com.bpt.util.NumberUtils;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = DerivativeTrustView.DERIVATIVE_TRUST_VIEW)
public class DerivativeTrustView extends CustomComponent implements BaseView {

	public final static String DERIVATIVE_TRUST_VIEW = "derivativeTrustView";
	
	@Autowired
	private DerivativeBalanceService derivativeBalanceService;
	
	@Autowired
	private DerivativeFutureGroupBalanceService derivativeFutureGroupBalanceService;
	@Autowired
	private TransactionInterface transactionInterface;
	@Autowired
	private BalanceInterface balanceInterface;
	@Autowired
	private FutureGroupBalanceInterface futureGroupBalanceInterface;
	@Autowired
	private DerivativeStockBalanceService derivativeStockBalanceService;
	@Autowired
	private FutureTransactionInterface futureTransactionInterface;
	@Autowired
	private ItemService itemService;
	
	private List<Label> nameLabels = new Vector();
	private List<Label> yestProfitLabels= new Vector();
	private List<Label> todayProfitLabels= new Vector();
	private List<Label> gProfitLabels= new Vector();
	private List<Label> totalCostLabels= new Vector();
	private List<Label> totalProfitLabels= new Vector();
	
	private List<Item> typeList;
	
	private final Logger logger = LoggerFactory.getLogger(ScheduleServoce.class);
	
	@PostConstruct
	private void init() {
		initUI();
	}
	
	private void initUI() {
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);

		mainLayout.setCaption(StringConstants.Derivative_Trust);
			
		typeList = itemService.findByGroup(79);
		
		GridLayout mainInfo = new GridLayout(typeList.size()+1,6);
		mainLayout.addComponent(mainInfo);
		
		mainInfo.setSpacing(true);
		mainInfo.setWidth("100%");
		mainInfo.setCaption(StringConstants.Derivative_Trust_Future);
		
		int i = 1;
		for(Item type:typeList){
			Label nameLabel = new Label(type.getName());
			nameLabels.add(nameLabel);
			mainInfo.addComponent(nameLabel,i,0);
			
			DerivativeFutureGroupBalance balance = derivativeFutureGroupBalanceService.findLastTradeDateByAccountAndFutureGroup(2, type.getId());
			if(balance !=null){
				
				Label yestProfitLabel = new Label(NumberUtils.numberToString(balance.getTotalGrossProfit().subtract(balance.getTodayGrossProfit()), true));
				yestProfitLabels.add(yestProfitLabel);
				mainInfo.addComponent(yestProfitLabel,i,1);
				
				Label todayProfitLabel = new Label(NumberUtils.numberToString(balance.getTodayGrossProfit(), true));
				todayProfitLabels.add(todayProfitLabel);
				mainInfo.addComponent(todayProfitLabel,i,2);
				
				Label gProfitLabel = new Label(NumberUtils.numberToString(balance.getTotalGrossProfit(), true));
				gProfitLabels.add(gProfitLabel);
				mainInfo.addComponent(gProfitLabel,i,3);
				
				Label totalCostLabel = new Label(NumberUtils.numberToString(balance.getTotalCost(), true));
				totalCostLabels.add(totalCostLabel);
				mainInfo.addComponent(totalCostLabel,i,4);
				
				Label totalProfitLabel = new Label(NumberUtils.numberToString(balance.getTotalNetProfit(), true));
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
		
		setSizeFull();
		setCompositionRoot(mainLayout);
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