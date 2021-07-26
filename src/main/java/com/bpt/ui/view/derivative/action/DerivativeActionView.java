package com.bpt.ui.view.derivative.action;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.activiti.listener.MarketValueListinerInterface;
import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeBalance;
import com.bpt.entity.Item;
import com.bpt.interfaces.SinaInterface;
import com.bpt.interfaces.derivative.BalanceInterface;
import com.bpt.interfaces.derivative.FutureGroupBalanceInterface;
import com.bpt.interfaces.derivative.FutureTransactionInterface;
import com.bpt.interfaces.derivative.NewFutureBalanceInterface;
import com.bpt.interfaces.derivative.StockInterface;
import com.bpt.interfaces.derivative.TransactionInterface;
import com.bpt.interfaces.derivative.TrustDetailInterface;
import com.bpt.interfaces.derivative.UpdateFutureGroupBalanceInterface;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.DerivativeBalanceService;
import com.bpt.service.DerivativeMatrixVarService;
import com.bpt.service.DerivativeStockBalanceService;
import com.bpt.service.FinAuditFileService;
import com.bpt.service.IMOSFinaceDataService;
import com.bpt.service.IowfService;
import com.bpt.service.LcCreditService;
import com.bpt.service.MarketElementService;
import com.bpt.service.MarketElementTmpService;
import com.bpt.service.ScheduleService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.derivative.DerivativeView;
import com.bpt.ui.view.excel.ExcelView;
import com.bpt.util.NumberUtils;
import com.constant.ItemEnum;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = DerivativeActionView.DERIVATIVE_ACTION_VIEW)
public class DerivativeActionView extends CustomComponent implements BaseView {

	public final static String DERIVATIVE_ACTION_VIEW = "derivativeActionView";
	
	@Autowired
	private DerivativeBalanceService derivativeBalanceService;
	
	@Autowired
	private ScheduleService ScheduleServoce;
	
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
	@Autowired
	private NewFutureBalanceInterface newFutureBalanceInterface;
	@Autowired
	private MarketElementTmpService marketElementTmpService;
	@Autowired
	private ContractPaymentService contractPaymentService;
	@Autowired
	private ContractService contractService;
	@Autowired
	private DerivativeMatrixVarService derivativeMatrixVarService;
	@Autowired
	private FinAuditFileService finAuditFileService;
	@Autowired
	private MarketElementService marketElementService;
	@Autowired
	private LcCreditService lcCreditService;
	@Autowired
	private IowfService iowfService;
	@Autowired
	private IMOSFinaceDataService iMOSFinaceDataService;
	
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
		
		Item directory = ItemEnum.getInstance().STOCK_FOLDER.getItem();
		String path = directory.getDescription();
		
		Button trustaction = new Button("Trust Balance");
		contentLayout.addComponent(trustaction);
		trustaction.addClickListener(e->{
			try {
				ScheduleServoce.derivativeStockBalance();
			} catch (Exception e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		});
		
		Button action = new Button("Contract Remind");
		contentLayout.addComponent(action);
		action.addClickListener(e->{
			try {
				ScheduleServoce.contractRemind();
			} catch (Exception e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		});

		Button sinaaction = new Button("Sina Data");
		contentLayout.addComponent(sinaaction);
		sinaaction.addClickListener(e->{
			try {
				ScheduleServoce.sinaData();
			} catch (Exception e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		});
		
		Button mktdataaction = new Button("Market Data");
		contentLayout.addComponent(mktdataaction);
		mktdataaction.addClickListener(e->{
			try {
				marketValueListinerInterface.savefutureValue();
			} catch (Exception e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		});
		
		Button resourceaction = new Button("Resource Data");
		contentLayout.addComponent(resourceaction);
		resourceaction.addClickListener(e->{
			try {
				contractresourceService.resourceBalance();
			} catch (Exception e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		});
		
		Button paymentaction = new Button("Payment Data");
		contentLayout.addComponent(paymentaction);
		paymentaction.addClickListener(e->{
			try {
				contractPaymentService.autoLinkLCPayment();
			} catch (Exception e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		});
		
		Button shipaction = new Button("Shipment Data");
		contentLayout.addComponent(shipaction);
		shipaction.addClickListener(e->{
			try {
				marketElementTmpService.uploadTask();
			} catch (Exception e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		});
		
		Button productaction = new Button("DerivativeProduct");
		contentLayout.addComponent(productaction);
		productaction.addClickListener(e->{
			try {
				//ScheduleServoce.initDate();
				DateFormat formatter = new SimpleDateFormat("yyMMdd");
				
				//商品月份
				Date pmonth = formatter.parse("180206");
				DerivativeAccount account = new DerivativeAccount();
				account.setId(2);
				derivativeMatrixVarService.caulateVar(account,pmonth);
			} catch (Exception e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		});
		
		Button auditaction = new Button("AuditFile");
		contentLayout.addComponent(auditaction);
		auditaction.addClickListener(e->{
			try {
				finAuditFileService.downLoadFile();
			} catch (Exception e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		});
		
		Button closeaction = new Button("CloseContract");
		contentLayout.addComponent(closeaction);
		closeaction.addClickListener(e->{
			try {
				contractService.closeContract();
				//contractService.deliverdContract();
			} catch (Exception e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		});
		
		Button testValue = new Button("TestValue");
		contentLayout.addComponent(testValue);
		testValue.addClickListener(e->{
			try {
				contractresourceService.setLCDueDate();
				//contractService.deliverdContract();
			} catch (Exception e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		});
		
		Button qpValue = new Button("Update QP");
		contentLayout.addComponent(qpValue);
		qpValue.addClickListener(e->{
			try {
				contractresourceService.updatePriceQP();
				//contractService.deliverdContract();
			} catch (Exception e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		});
		
		Button mtdValue = new Button("Update MTD");
		contentLayout.addComponent(mtdValue);
		mtdValue.addClickListener(e->{
			try {
				contractresourceService.resourceMTDUpdate();
				//contractService.deliverdContract();
			} catch (Exception e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		});
		
		Button combineValue = new Button("Update Combine Index");
		contentLayout.addComponent(combineValue);
		combineValue.addClickListener(e->{
			try {
				marketElementService.combineIndexGen();
				//contractService.deliverdContract();
			} catch (Exception e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		});
		
		
		Button lcCreditValue = new Button("Update lcCreditValue");
		contentLayout.addComponent(lcCreditValue);
		lcCreditValue.addClickListener(e->{
			lcCreditService.updateLCCredit();
		});
		
		Button auditDataValue = new Button("Update auditData");
		contentLayout.addComponent(auditDataValue);
		auditDataValue.addClickListener(e->{
			contractresourceService.auditData();
		});
		
		Button iowfEmailValue = new Button("IOWF Email");
		contentLayout.addComponent(iowfEmailValue);
		iowfEmailValue.addClickListener(e->{
			iowfService.sendIOWFEmail();
		});
		
		Button imsoData = new Button("IMOS Data");
		contentLayout.addComponent(imsoData);
		imsoData.addClickListener(e->{
			iMOSFinaceDataService.exportIMOSData(new Date(),new Date());
		});
		
		Button noticeData = new Button("Inovice Notice");
		contentLayout.addComponent(noticeData);
		noticeData.addClickListener(e->{
			ScheduleServoce.invoiceNotice();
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