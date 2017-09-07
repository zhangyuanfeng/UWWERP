package com.bpt.ui.view.derivative.action;

import java.text.SimpleDateFormat;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.activiti.listener.MarketValueListinerInterface;
import com.bpt.entity.DerivativeBalance;
import com.bpt.entity.Item;
import com.bpt.interfaces.SinaInterface;
import com.bpt.interfaces.derivative.BalanceInterface;
import com.bpt.interfaces.derivative.FutureGroupBalanceInterface;
import com.bpt.interfaces.derivative.FutureTransactionInterface;
import com.bpt.interfaces.derivative.StockInterface;
import com.bpt.interfaces.derivative.TransactionInterface;
import com.bpt.interfaces.derivative.TrustDetailInterface;
import com.bpt.interfaces.derivative.UpdateFutureGroupBalanceInterface;
import com.bpt.service.ContractresourceService;
import com.bpt.service.DerivativeBalanceService;
import com.bpt.service.DerivativeStockBalanceService;
import com.bpt.service.ScheduleServoce;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.derivative.DerivativeView;
import com.bpt.ui.view.excel.ExcelView;
import com.bpt.util.NumberUtils;
import com.constant.ItemEnum;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = DerivativeActionView.DERIVATIVE_ACTION_VIEW)
public class DerivativeActionView extends CustomComponent implements BaseView {

	public final static String DERIVATIVE_ACTION_VIEW = "derivativeActionView";
	
	@Autowired
	private DerivativeBalanceService derivativeBalanceService;
	
	@Autowired
	private ScheduleServoce ScheduleServoce;
	
	@Autowired
	private SinaInterface sinaInterface;
	
	@Autowired
	private StockInterface stockInterface;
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
	private ContractresourceService contractresourceService;
	@Autowired
	private MarketValueListinerInterface marketValueListinerInterface;
	@Autowired
	private TrustDetailInterface trustDetailInterface;
	@Autowired
	private UpdateFutureGroupBalanceInterface updateFutureGroupBalanceInterface;
	
	private final Logger logger = LoggerFactory.getLogger(DerivativeActionView.class);
	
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

		// 表格数据布局
		VerticalLayout contentLayout = new VerticalLayout();
		contentLayout.setSpacing(true);
		contentLayout.setSizeFull();
		mainLayout.addComponent(contentLayout);
		mainLayout.setExpandRatio(contentLayout, 1f);
		
		Button action = new Button("Get Account Balance");
		
		contentLayout.addComponent(action);
		
		action.addClickListener(e->{
			//derivativeBalanceService.dailyBalance();
			
			Item directory = ItemEnum.getInstance().STOCK_FOLDER.getItem();
			String path = directory.getDescription();
				
			logger.info("FutureGroupBalanceInterface...start");
			updateFutureGroupBalanceInterface.readData(path);
			logger.info("FutureGroupBalanceInterface...end");
			
			logger.info("trustDetailInterface...start");
			trustDetailInterface.readData(path);
			logger.info("trustDetailInterface...end");
				
			logger.info("BalanceInterface...start");
			balanceInterface.readData(path);
			logger.info("BalanceInterface...end");
			
			logger.info("FutureTransactionInterface...start");
			futureTransactionInterface.readData(path);
			logger.info("FutureTransactionInterface...end");
			
			logger.info("FutureGroupBalanceInterface...start");
			futureGroupBalanceInterface.readData(path);
			logger.info("FutureGroupBalanceInterface...end");
			
			logger.info("DerivativeBalance...start");
			derivativeBalanceService.dailyFutureBalance();
			logger.info("DerivativeBalance...end");
				
			logger.info("StockInterface...start");
			stockInterface.readData(path);
			logger.info("StockInterface...end");
			
			logger.info("TransactionInterface...start");
			transactionInterface.readData(path);
			logger.info("TransactionInterface...end");
		
			logger.info("StockSetteface...start");
			derivativeStockBalanceService.SetDerivativeStockBalance();
			logger.info("StockSetteface...end");
		});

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
		return DERIVATIVE_ACTION_VIEW;
	}

	@Override
	public String getParentViewName() {
		return DerivativeView.DERIVATIVE_VIEW;
	}
}