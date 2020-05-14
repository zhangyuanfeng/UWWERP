package com.bpt.ui.view.finance.creditusage;

import java.text.DecimalFormat;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.LcCredit;
import com.bpt.service.LcCreditService;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.derivative.action.DerivativeActionView;
import com.bpt.ui.view.finance.FinanceView;
import com.bpt.ui.view.physical.Contract.Cost.ComodityCostWindows;
import com.bpt.ui.view.physical.Contract.Invoice.search.InvoiceResponse;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.UI;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = BankCreditView.BANKCREDIT_VIEW)
public class BankCreditView extends CustomComponent implements BaseView {
	
	private static final long serialVersionUID = 1L;
	public final static String BANKCREDIT_VIEW = "bankCreditView";

	@Autowired
	private LcCreditService lcCreditService;
	@Autowired
	private ApplicationContext context;

	
	private BeanItemContainer<LcCredit> container;
	

	@PostConstruct
	private void init() {
		initUI();
		updateData();
	}
	
	private void initUI() {
		setSizeFull();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		// 选项
		CssLayout menuBar = buildMenuBar();
		mainLayout.addComponent(menuBar);
		
		// 表格
		ErpPagedFilterTable<IndexedContainer> table = buildPagedFilterTable();
		mainLayout.addComponent(table);
		mainLayout.setExpandRatio(table, 1.0f);

	}
	
	private CssLayout buildMenuBar() {
		// 工具条布局
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");

		Button lcCreditValue = new Button("Update Credit");
		lcCreditValue.addStyleName("erp-btn erp-primary erp-pull-right");
		mainLayout.addComponent(lcCreditValue);
		
		lcCreditValue.addClickListener(e->{
			lcCreditService.updateLCCredit();
			updateData();
		});

		return mainLayout;
	}
	
	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> table = context.getBean(ErpPagedFilterTable.class, "34632693-896b-11e7-8868-005056be5fdf");
		table.setSizeFull();
		table.setFilterBarVisible(true);
		
		
		container = new BeanItemContainer<>(LcCredit.class);
		table.setContainerDataSource(container);

		DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");
		
		// 控制标题
		table.setColumnHeader("bank", StringConstants.Bank);
		table.setColumnHeader("totalCredit", "Total Credit");
		table.setColumnHeader("totalUsed", "Total Used Credit");
		table.setColumnHeader("ftbCredit", "FTB Credit");
		table.setColumnHeader("ftbUsed", "FTB Used Credit");
		table.setColumnHeader("btbCredit","BTB Credit");
		table.setColumnHeader("btbUsed", "BTB Used Credit");
		table.setColumnHeader("daCredit", "DA Credit");
		table.setColumnHeader("daUsed", "DA Used Credit");
		table.setColumnHeader("dpCredit", "DP Credit");
		table.setColumnHeader("dpUsed", "DP Used Credit");
		table.setColumnHeader("wcCredit", "Work Captial Credit");
		table.setColumnHeader("wcUsed", "Work Captial Used Credit");
		table.setColumnHeader("usCredit", "Unsold Credit");
		table.setColumnHeader("usUsed", "Unsold Used Credit");
		table.setColumnHeader("pendingIssue","Pending Issue LC");
		
		table.addGeneratedColumn("bank", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				LcCredit item = (LcCredit) itemId;				
				return item.getBank().getCompanyCode();
			}
		});
		
		table.addGeneratedColumn("totalUsed", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				LcCredit item = (LcCredit) itemId;			
				
				Button button = new Button(decimalFormat.format(item.getTotalUsed()));
				button.addStyleName("link erp-txt-blue");
				
				button.addClickListener(e->{
					BankCreditUsedWindows browseCreditUsedWindow = context.getBean(BankCreditUsedWindows.class);
					browseCreditUsedWindow.setWidth("1400");
					browseCreditUsedWindow.initData(item.getBank(),ItemEnum.getInstance().LC_CREDITTYPE_All.getItem());
					UI.getCurrent().addWindow(browseCreditUsedWindow);
				});
				
				return button;
			}
		});
		
		table.addGeneratedColumn("ftbUsed", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				LcCredit item = (LcCredit) itemId;			
				
				Button button = new Button(decimalFormat.format(item.getFtbUsed()));
				button.addStyleName("link erp-txt-blue");
				
				button.addClickListener(e->{
					BankCreditUsedWindows browseCreditUsedWindow = context.getBean(BankCreditUsedWindows.class);
					browseCreditUsedWindow.setWidth("1400");
					browseCreditUsedWindow.initData(item.getBank(),ItemEnum.getInstance().LC_CREDITTYPE_FTB.getItem());
					UI.getCurrent().addWindow(browseCreditUsedWindow);
				});
				
				return button;
			}
		});
		
		table.addGeneratedColumn("btbUsed", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				LcCredit item = (LcCredit) itemId;			
				
				Button button = new Button(decimalFormat.format(item.getBtbUsed()));
				button.addStyleName("link erp-txt-blue");
				
				button.addClickListener(e->{
					BankCreditUsedWindows browseCreditUsedWindow = context.getBean(BankCreditUsedWindows.class);
					browseCreditUsedWindow.setWidth("1400");
					browseCreditUsedWindow.initData(item.getBank(),ItemEnum.getInstance().LC_CREDITTYPE_BTB.getItem());
					UI.getCurrent().addWindow(browseCreditUsedWindow);
				});
				
				return button;
			}
		});
		
		table.addGeneratedColumn("daUsed", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				LcCredit item = (LcCredit) itemId;			
				
				Button button = new Button(decimalFormat.format(item.getDaUsed()));
				button.addStyleName("link erp-txt-blue");
				
				button.addClickListener(e->{
					BankCreditUsedWindows browseCreditUsedWindow = context.getBean(BankCreditUsedWindows.class);
					browseCreditUsedWindow.setWidth("1400");
					browseCreditUsedWindow.initData(item.getBank(),ItemEnum.getInstance().LC_CREDITTYPE_DA.getItem());
					UI.getCurrent().addWindow(browseCreditUsedWindow);
				});
				
				return button;
			}
		});
		
		table.addGeneratedColumn("dpUsed", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				LcCredit item = (LcCredit) itemId;			
				
				Button button = new Button(decimalFormat.format(item.getDpUsed()));
				button.addStyleName("link erp-txt-blue");
				
				button.addClickListener(e->{
					BankCreditUsedWindows browseCreditUsedWindow = context.getBean(BankCreditUsedWindows.class);
					browseCreditUsedWindow.setWidth("1400");
					browseCreditUsedWindow.initData(item.getBank(),ItemEnum.getInstance().LC_CREDITTYPE_DP.getItem());
					UI.getCurrent().addWindow(browseCreditUsedWindow);
				});
				
				return button;
			}
		});
		
		table.addGeneratedColumn("wcUsed", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				LcCredit item = (LcCredit) itemId;			
				
				Button button = new Button(decimalFormat.format(item.getWcUsed()));
				button.addStyleName("link erp-txt-blue");
				
				button.addClickListener(e->{
					BankCreditUsedWindows browseCreditUsedWindow = context.getBean(BankCreditUsedWindows.class);
					browseCreditUsedWindow.setWidth("1400");
					browseCreditUsedWindow.initData(item.getBank(),ItemEnum.getInstance().LC_CREDITTYPE_WC.getItem());
					UI.getCurrent().addWindow(browseCreditUsedWindow);
				});
				
				return button;
			}
		});
		
		table.addGeneratedColumn("usUsed", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				LcCredit item = (LcCredit) itemId;			
				
				Button button = new Button(decimalFormat.format(item.getUsUsed()));
				button.addStyleName("link erp-txt-blue");
				
				button.addClickListener(e->{
					BankCreditUsedWindows browseCreditUsedWindow = context.getBean(BankCreditUsedWindows.class);
					browseCreditUsedWindow.setWidth("1400");
					browseCreditUsedWindow.initData(item.getBank(),ItemEnum.getInstance().LC_CREDITTYPE_US.getItem());
					UI.getCurrent().addWindow(browseCreditUsedWindow);
				});
				
				return button;
			}
		});
		
		table.addGeneratedColumn("pendingIssue", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				LcCredit item = (LcCredit) itemId;			
				
				Button button = new Button(decimalFormat.format(item.getPendingIssue()));
				button.addStyleName("link erp-txt-blue");
				
				button.addClickListener(e->{
					BankCreditUsedWindows browseCreditUsedWindow = context.getBean(BankCreditUsedWindows.class);
					browseCreditUsedWindow.setWidth("1400");
					browseCreditUsedWindow.initData(item.getBank(),null);
					UI.getCurrent().addWindow(browseCreditUsedWindow);
				});
				
				return button;
			}
		});

		// 控制排序和字段
		table.setVisibleColumns("bank", "totalCredit", "totalUsed", "ftbCredit", "ftbUsed", "btbCredit","btbUsed",
				"daCredit","daUsed","dpCredit","dpUsed","wcCredit","wcUsed","usCredit","usUsed","pendingIssue");

		return table;
	}
	
	public void updateData() {
		container.removeAllItems();
		container.addAll(lcCreditService.findAll());
	}

	@Override
	public String getPathName() {
		// TODO Auto-generated method stub
		return "Bank Credit";
	}

	@Override
	public FontAwesome getPathIcon() {
		return null;
	}

	@Override
	public String getViewName() {
		return BANKCREDIT_VIEW;
	}

	@Override
	public String getParentViewName() {
		return FinanceView.FINANCE_VIEW;
	}
	
	@Override
	public void enter(ViewChangeEvent event) {
		updateData();
	}
}
