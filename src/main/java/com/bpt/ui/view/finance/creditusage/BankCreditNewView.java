package com.bpt.ui.view.finance.creditusage;

import java.math.BigDecimal;
import java.text.DecimalFormat;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.LcCredit;
import com.bpt.service.LcCreditService;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.derivative.action.DerivativeActionView;
import com.bpt.ui.view.finance.FinanceView;
import com.bpt.ui.view.physical.Contract.ContractFilterGenerator;
import com.bpt.ui.view.physical.Contract.Cost.ComodityCostWindows;
import com.bpt.ui.view.physical.Contract.Invoice.search.InvoiceResponse;
import com.bpt.ui.view.physical.Contract.MainDetail.respondrequest.ContractRespond;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.shared.ui.label.ContentMode;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = BankCreditNewView.BANKCREDIT_VIEW)
public class BankCreditNewView extends CustomComponent implements BaseView {
	
	private static final long serialVersionUID = 1L;
	public final static String BANKCREDIT_VIEW = "bankCreditwView";

	@Autowired
	private LcCreditService lcCreditService;
	@Autowired
	private ApplicationContext context;

	
	private BeanItemContainer<LCCreditResponse> container;
	
	private TableExport tableExport;

	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;
	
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
		pagedFilterTable = buildPagedFilterTable();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		mainLayout.addComponent(pagedFilterTable);
		mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(pagedFilterTable, 1.0f);
		
		mainLayout.addComponent(buildActionLayout());
		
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
		ErpPagedFilterTable<IndexedContainer> table = context.getBean(ErpPagedFilterTable.class, "32131233-414b-11e7-8868-032056be5fdf");
		table.setSizeFull();
		table.setWidth("100%");
		table.setFilterBarVisible(true);
		
		ContractFilterGenerator contractFilterGenerator = new ContractFilterGenerator();
		contractFilterGenerator.setSelectFilterColumns("bankName", "creditType");
		table.setFilterGenerator(contractFilterGenerator);
		
		container = new BeanItemContainer<>(LCCreditResponse.class);
		table.setContainerDataSource(container);
		
		// 控制标题
		table.setColumnHeader("bankName", StringConstants.Bank);
		table.setColumnHeader("creditType", "Credit Type");
		table.setColumnHeader("totalCredit", "Credit Amount (million)");
		table.setColumnHeader("availLimit", "Avail Limit (million)");
		table.setColumnHeader("totalUtilized", "Total Utilized (million)");
		table.setColumnHeader("pendingIssue", "Pending Issue (million)");
		table.setColumnHeader("finalAvaLimit", "Final Ava Limit(million)");
		table.setColumnHeader("margin", "Margin");
		
		table.addGeneratedColumn("totalCredit", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				LCCreditResponse item = (LCCreditResponse) itemId;			
				if(item.getCreditType().equalsIgnoreCase("FTB+DP")||item.getCreditType().equalsIgnoreCase("DP+UnSold")) {
					return new Label(item.getTotalCredit());
				}else if(item.getTotalCredit()!=null) {
				
					Button button = new Button(item.getTotalCredit());
					button.addStyleName("link erp-txt-blue");
					

					LcCredit lcCredit = lcCreditService.findByBank(item.getBank());
									
					button.addClickListener(e->{
						Window window = context.getBean(UpdateLCCreditLimitWindow.class, lcCredit, item.getCreditType() , button);
						UI.getCurrent().addWindow(window);
						
						window.addCloseListener(e2->{
							updateData();
						});
					});
				
					return button;
				}else {
					return null;
				}
			}
		});
		
	
		table.addGeneratedColumn("totalUtilized", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				LCCreditResponse item = (LCCreditResponse) itemId;			
				
				if(item.getCreditType().equalsIgnoreCase("FTB+DP")||item.getCreditType().equalsIgnoreCase("DP+UnSold")) {
					return new Label(item.getTotalUtilized());
				}else {
					Button button = new Button(item.getTotalUtilized());
					button.addStyleName("link erp-txt-blue");
				
					button.addClickListener(e->{
						BankCreditUsedWindows browseCreditUsedWindow = context.getBean(BankCreditUsedWindows.class);
						browseCreditUsedWindow.setWidth("1400");
						browseCreditUsedWindow.initData(item.getBank(),item.getType());
						UI.getCurrent().addWindow(browseCreditUsedWindow);
					});
				
					return button;
				}
			}
		});
		
		table.addGeneratedColumn("pendingIssue", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				LCCreditResponse item = (LCCreditResponse) itemId;			
				
				if(item.getCreditType().equalsIgnoreCase("FTB+DP")||item.getCreditType().equalsIgnoreCase("DP+UnSold")) {
					return new Label(item.getTotalUtilized());
				}else {
					Button button = new Button(item.getPendingIssue());
					button.addStyleName("link erp-txt-blue");
					
					button.addClickListener(e->{
						BankCreditUsedWindows browseCreditUsedWindow = context.getBean(BankCreditUsedWindows.class);
						browseCreditUsedWindow.setWidth("1400");
						browseCreditUsedWindow.initData(item.getBank(),null);
						UI.getCurrent().addWindow(browseCreditUsedWindow);
					});
					
					return button;
				}
			}
		});
		
		table.addGeneratedColumn("availLimit", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				LCCreditResponse item = (LCCreditResponse) itemId;			
				
				String total = item.getAvailLimit();
				if (total == null)
					return null;

				StringBuffer buffer = new StringBuffer();

				buffer.append("<font style=\"color:red;\">");
				buffer.append(total);
				buffer.append("</font>");

				return new Label(buffer.toString(), ContentMode.HTML);
			}
		});
		

		// 控制排序和字段
		table.setVisibleColumns("bankName", "creditType", "totalCredit", "totalUtilized", "availLimit", "pendingIssue","finalAvaLimit","margin");

		return table;
	}
	
	public void updateData() {
		container.removeAllItems();
		container.addAll(lcCreditService.findAllBankCredit());
	}
	
	private HorizontalLayout buildActionLayout() {
		HorizontalLayout ActionLayout = new HorizontalLayout();
		ActionLayout.addStyleName("erp-mb-15");
		ActionLayout.setWidth("100%");

		Button export = new Button(StringConstants.Export);
		ActionLayout.addComponent(export);
		ActionLayout.setComponentAlignment(export, Alignment.MIDDLE_RIGHT);
		export.addStyleName("erp-btn erp-primary erp-mr-5");

		TableExport tableExport = context.getBean(TableExport.class);
		tableExport.initData("Market Element", pagedFilterTable );

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "Bank_Credit.xlsx"));
		xlsxDownloader.extend(export);

		pagedFilterTable.addValueChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Bank Credit", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "Bank_Credit.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}

	@Override
	public String getPathName() {
		// TODO Auto-generated method stub
		return "Bank Credit New";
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
