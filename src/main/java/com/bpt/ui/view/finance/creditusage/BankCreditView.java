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
@SpringView(name = BankCreditView.BANKCREDIT_VIEW)
public class BankCreditView extends CustomComponent implements BaseView {
	
	private static final long serialVersionUID = 1L;
	public final static String BANKCREDIT_VIEW = "bankCreditView";

	@Autowired
	private LcCreditService lcCreditService;
	@Autowired
	private ApplicationContext context;

	
	private BeanItemContainer<BnakCreditResponse> container;
	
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
		ErpPagedFilterTable<IndexedContainer> table = context.getBean(ErpPagedFilterTable.class, "34315193-831b-11e7-8868-005056be5fdf");
		table.setSizeFull();
		table.setWidth("100%");
		table.setFilterBarVisible(true);
		
		ContractFilterGenerator contractFilterGenerator = new ContractFilterGenerator();
		contractFilterGenerator.setSelectFilterColumns("bankName");
		table.setFilterGenerator(contractFilterGenerator);
		
		container = new BeanItemContainer<>(BnakCreditResponse.class);
		table.setContainerDataSource(container);

		DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");
		
		// 控制标题
		table.setColumnHeader("bankName", StringConstants.Bank);
		table.setColumnHeader("totalCredit", "Total Credit");
		table.setColumnHeader("totalUsed", "Total Used Credit");
		table.setColumnHeader("totalAva", "Total Available Credit");
		table.setColumnHeader("ftbCredit", "FTB Credit");
		table.setColumnHeader("ftbUsed", "FTB Used Credit");
		table.setColumnHeader("ftbAva", "FTB Available Credit");
		table.setColumnHeader("ftb3rdCredit", "FTB 3rd Credit");
		table.setColumnHeader("ftb3rdUsed", "FTB 3rd Used Credit");
		table.setColumnHeader("ftb3rdAva", "FTB 3rd Available Credit");
		table.setColumnHeader("ftbRGLCredit", "FTB RGL Credit");
		table.setColumnHeader("ftbRGLUsed", "FTB RGL Used Credit");
		table.setColumnHeader("ftbRGLAva", "FTB RGL Available Credit");
		table.setColumnHeader("btbCredit","BTB Credit");
		table.setColumnHeader("btbUsed", "BTB Used Credit");
		table.setColumnHeader("btbAva", "BTB Available Credit");
		table.setColumnHeader("daCredit", "DA Credit");
		table.setColumnHeader("daUsed", "DA Used Credit");
		table.setColumnHeader("daAva", "DA Available Credit");
		table.setColumnHeader("dpCredit", "DP Credit");
		table.setColumnHeader("dpUsed", "DP Used Credit");
		table.setColumnHeader("dpAva", "DP Available Credit");
		table.setColumnHeader("wcCredit", "Work Captial");
		table.setColumnHeader("usCredit", "Unsold Credit");
		table.setColumnHeader("usUsed", "Unsold Used Credit");
		table.setColumnHeader("usAva", "Unsold Available Credit");
		table.setColumnHeader("pendingIssue","Pending Issue LC");
		table.setColumnHeader("margin","Margin");
	
		
		table.addGeneratedColumn("totalUsed", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BnakCreditResponse item = (BnakCreditResponse) itemId;			
				
				Button button = new Button(item.getTotalUsed());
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
		
		table.addGeneratedColumn("totalAva", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BnakCreditResponse item = (BnakCreditResponse) itemId;	
				
				if(item.getTotalAva()==null) {
					return null;
				}
	
				StringBuffer buffer = new StringBuffer();

				buffer.append("<font style=\"color:red;\">");
				buffer.append(item.getTotalAva());
				buffer.append("</font>");

				return new Label(buffer.toString(), ContentMode.HTML);
			}
		});

		
		table.addGeneratedColumn("ftbUsed", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BnakCreditResponse item = (BnakCreditResponse) itemId;				
				
				Button button = new Button(item.getFtbUsed());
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
		
		table.addGeneratedColumn("ftbAva", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BnakCreditResponse item = (BnakCreditResponse) itemId;		
				
				if(item.getFtbAva()==null) {
					return null;
				}
				
				StringBuffer buffer = new StringBuffer();

				buffer.append("<font style=\"color:red;\">");
				buffer.append(item.getFtbAva());
				buffer.append("</font>");

				return new Label(buffer.toString(), ContentMode.HTML);
			}
		});
		
		table.addGeneratedColumn("ftbRGLUsed", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BnakCreditResponse item = (BnakCreditResponse) itemId;			
				
				Button button = new Button(item.getFtbRGLUsed());
				button.addStyleName("link erp-txt-blue");
				
				button.addClickListener(e->{
					BankCreditUsedWindows browseCreditUsedWindow = context.getBean(BankCreditUsedWindows.class);
					browseCreditUsedWindow.setWidth("1400");
					browseCreditUsedWindow.initData(item.getBank(),ItemEnum.getInstance().LC_CREDITTYPE_FTBRGL.getItem());
					UI.getCurrent().addWindow(browseCreditUsedWindow);
				});
				
				return button;
			}
		});
		
		table.addGeneratedColumn("ftb3rdAva", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BnakCreditResponse item = (BnakCreditResponse) itemId;		
				
				if(item.getFtb3rdAva()==null) {
					return null;
				}
				
				StringBuffer buffer = new StringBuffer();

				buffer.append("<font style=\"color:red;\">");
				buffer.append(item.getFtb3rdAva());
				buffer.append("</font>");

				return new Label(buffer.toString(), ContentMode.HTML);
			}
		});
		
		table.addGeneratedColumn("ftb3rdUsed", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BnakCreditResponse item = (BnakCreditResponse) itemId;			
				
				Button button = new Button(item.getFtb3rdUsed());
				button.addStyleName("link erp-txt-blue");
				
				button.addClickListener(e->{
					BankCreditUsedWindows browseCreditUsedWindow = context.getBean(BankCreditUsedWindows.class);
					browseCreditUsedWindow.setWidth("1400");
					browseCreditUsedWindow.initData(item.getBank(),ItemEnum.getInstance().LC_CREDITTYPE_FTB3RD.getItem());
					UI.getCurrent().addWindow(browseCreditUsedWindow);
				});
				
				return button;
			}
		});
		
		table.addGeneratedColumn("ftbRGLAva", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BnakCreditResponse item = (BnakCreditResponse) itemId;		
				
				if(item.getFtbRGLAva()==null) {
					return null;
				}
				
				StringBuffer buffer = new StringBuffer();

				buffer.append("<font style=\"color:red;\">");
				buffer.append(item.getFtbRGLAva());
				buffer.append("</font>");

				return new Label(buffer.toString(), ContentMode.HTML);
			}
		});
		
		table.addGeneratedColumn("btbUsed", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BnakCreditResponse item = (BnakCreditResponse) itemId;			
				
				Button button = new Button(item.getBtbUsed());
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
		
		table.addGeneratedColumn("btbAva", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BnakCreditResponse item = (BnakCreditResponse) itemId;		
				
				if(item.getBtbAva()==null) {
					return null;
				}
				
				StringBuffer buffer = new StringBuffer();

				buffer.append("<font style=\"color:red;\">");
				buffer.append(item.getBtbAva());
				buffer.append("</font>");

				return new Label(buffer.toString(), ContentMode.HTML);
			}
		});
		
		table.addGeneratedColumn("daUsed", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BnakCreditResponse item = (BnakCreditResponse) itemId;			
				
				Button button = new Button(item.getDaUsed());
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
		
		table.addGeneratedColumn("daAva", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BnakCreditResponse item = (BnakCreditResponse) itemId;		

				if(item.getDaAva()==null) {
					return null;
				}
				
				StringBuffer buffer = new StringBuffer();

				buffer.append("<font style=\"color:red;\">");
				buffer.append(item.getDaAva());
				buffer.append("</font>");

				return new Label(buffer.toString(), ContentMode.HTML);
			}
		});
		
		table.addGeneratedColumn("dpUsed", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BnakCreditResponse item = (BnakCreditResponse) itemId;			
				
				Button button = new Button(item.getDpUsed());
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
		
		table.addGeneratedColumn("dpAva", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BnakCreditResponse item = (BnakCreditResponse) itemId;		
				
				
				if(item.getDpAva()==null) {
					return null;
				}
				
				StringBuffer buffer = new StringBuffer();

				buffer.append("<font style=\"color:red;\">");
				buffer.append(item.getDpAva());
				buffer.append("</font>");

				return new Label(buffer.toString(), ContentMode.HTML);
			}
		});
		
		table.addGeneratedColumn("usUsed", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BnakCreditResponse item = (BnakCreditResponse) itemId;			
				
				Button button = new Button(item.getUsUsed());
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
		
		table.addGeneratedColumn("usAva", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BnakCreditResponse item = (BnakCreditResponse) itemId;		
				
				
				if(item.getUsAva()==null) {
					return null;
				}
				
				StringBuffer buffer = new StringBuffer();

				buffer.append("<font style=\"color:red;\">");
				buffer.append(item.getUsAva());
				buffer.append("</font>");

				return new Label(buffer.toString(), ContentMode.HTML);
			}
		});
		
		table.addGeneratedColumn("pendingIssue", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BnakCreditResponse item = (BnakCreditResponse) itemId;			
				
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
		});

		// 控制排序和字段
		table.setVisibleColumns("bankName", "totalCredit", "totalUsed", "totalAva","ftbCredit", "ftbUsed", "ftbAva","ftb3rdCredit", "ftb3rdUsed", "ftb3rdAva","ftbRGLCredit", "ftbRGLUsed", "ftbRGLAva", "btbCredit","btbUsed","btbAva",
				"daCredit","daUsed","daAva","dpCredit","dpUsed","dpAva","wcCredit","usCredit","usUsed","usAva","pendingIssue","margin");

		return table;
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

	
	public void updateData() {
		container.removeAllItems();
		container.addAll(lcCreditService.findBankCreditResponse());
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
