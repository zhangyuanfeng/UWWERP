package com.bpt.ui.view.physical.insurance.requestrespond;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Contractresource;
import com.bpt.entity.Insurance;
import com.bpt.entity.User;
import com.bpt.service.ContractresourceService;
import com.bpt.service.InsuranceService;
import com.bpt.ui.component.ErpFilterGenerator;
import com.bpt.ui.component.ErpIndexedContainer;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.menu.MainMenu;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.insurance.EditInsuranceMainWindow;
import com.bpt.ui.view.physical.intention.IntentionDetail;
import com.bpt.ui.view.report.export.ResourceTableExport;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.event.ItemClickEvent;
import com.vaadin.v7.event.ItemClickEvent.ItemClickListener;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class InsuranceSearch extends CustomComponent {

	@Autowired
	private InsurqnceRequest insurqnceRequest;
	
	private InsuranceRespond insuranceRespond= new InsuranceRespond();

	private BeanItemContainer<InsuranceRespond> insuranceRespondContainer;

	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private InsuranceService insuranceService;

	// private Button addBtn;
	private Button searchBtn;
	
	private Button refreshBtn;

	@Autowired
	private ApplicationContext context;
	
	private MainMenu mainMenu;
	
	private TableExport tableExport;
	
	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;
	
	@PostConstruct
	public void init() {
		mainMenu = (MainMenu) UI.getCurrent().getData();
		insuranceRespond.setCurrentUserId(getCurrentUser().getId());
		initUI();
		initEvent();
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
	
	
	public void initUI() {
		setSizeFull();
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		HorizontalLayout btnLayout = new HorizontalLayout();
		mainLayout.addComponent(btnLayout);
		btnLayout.setWidth("100%");
		btnLayout.addStyleName("erp-pull-right");

		CssLayout cppLayout = new CssLayout();
		btnLayout.addComponent(cppLayout);
		cppLayout.addStyleName("erp-form-group erp-mb-0");
		cppLayout.addStyleName("erp-pull-right");

		refreshBtn = new Button(StringConstants.Refresh);
		refreshBtn.addStyleName("erp-btn erp-primary");
		cppLayout.addComponent(refreshBtn);
		
		searchBtn = new Button(StringConstants.SRAHCR_BY_CONDITION);
		searchBtn.addStyleName("erp-btn erp-primary");
		cppLayout.addComponent(searchBtn);

		// 数据表
		pagedFilterTable = buildPagedFilterTable();
		pagedFilterTable.setSizeFull();
		mainLayout.addComponent(pagedFilterTable);
		mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(pagedFilterTable, 1.0f);
		
		mainLayout.addComponent(buildActionLayout());

		setSizeFull();
		setCompositionRoot(mainLayout);
	}


	/**
	 * 导出按钮
	 * 
	 * @return
	 */
	private HorizontalLayout buildActionLayout() {
		HorizontalLayout ActionLayout = new HorizontalLayout();
		ActionLayout.addStyleName("erp-mb-15");
		ActionLayout.setWidth("100%");

		Button export = new Button(StringConstants.Export);
		ActionLayout.addComponent(export);
		ActionLayout.setComponentAlignment(export, Alignment.MIDDLE_RIGHT);
		export.addStyleName("erp-btn erp-primary erp-mr-5");

		tableExport = context.getBean(TableExport.class);
		tableExport.initData("Insurance Report", pagedFilterTable);
		
		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "Insurance_Report.xlsx"));
		xlsxDownloader.extend(export);
		

		insuranceRespondContainer.addItemSetChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Insurance Report", pagedFilterTable);
		
			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "Insurance_Report.xlsx"));
			downloader.extend(exportBT);
			
		});

		return ActionLayout;
	}
	
	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"04e396d9-8971-11e7-8868-005056be5fdf");
		filterTable.setSizeFull();
		filterTable.setFilterBarVisible(true);
		ErpFilterGenerator erpFilterGenerator = new ErpFilterGenerator();
		erpFilterGenerator.setSelectFilterColumns("resourceRef", "insuranceRef");
		filterTable.setFilterGenerator(erpFilterGenerator);

		insuranceRespondContainer = new BeanItemContainer<InsuranceRespond>(InsuranceRespond.class);
		filterTable.setContainerDataSource(insuranceRespondContainer);

		filterTable.setColumnHeader("resourceRef", StringConstants.Contract);
		filterTable.setColumnHeader("resource", StringConstants.RESOURCE_REF);
		filterTable.setColumnHeader("preInsurance", StringConstants.PreInsurance);
		filterTable.setColumnHeader("status", StringConstants.STATUS);
		filterTable.setColumnHeader("insuranceOver", StringConstants.Insurance_Coverage);
		filterTable.setColumnHeader("userName", StringConstants.OPERATION_USER);
		filterTable.setColumnHeader("shipName", StringConstants.NAMEA_OF_VESSEL);
		filterTable.setColumnHeader("traderTerms", StringConstants.Trader_Terms);
		filterTable.setColumnHeader("sellTerms", StringConstants.Sell_Terms);
		filterTable.setColumnHeader("counteryParty", StringConstants.COUNTER_PARTY);
		filterTable.setColumnHeader("issueDate", StringConstants.ISSUE_DATE);
		filterTable.setColumnHeader("insuranceRef", StringConstants.INSURANCE_REF);
		filterTable.setColumnHeader("insuranceRatio", StringConstants.InsuranceRatio);
		filterTable.setColumnHeader("insuranceFee", StringConstants.Insurance_Fee);
		filterTable.setColumnHeader("amount", StringConstants.Insurance_Amount);
		filterTable.setColumnHeader("payDate", StringConstants.Payment_Date);
		filterTable.setColumnHeader("compensateRecord", StringConstants.compensateRecord);
		filterTable.setColumnHeader("action", StringConstants.ACTION);

		filterTable.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				InsuranceRespond insuranceRespond = (InsuranceRespond) itemId;
				Contractresource contractresource = contractresourceService.findById(insuranceRespond.getResourceId());
				Insurance insurance = insuranceService.findById(insuranceRespond.getInsuranceId());
				HorizontalLayout editBtnLayout = new HorizontalLayout();
				Button editBtn = new Button(StringConstants.EDIT);
				editBtn.addStyleName("link erp-txt-blue");
				editBtnLayout.addComponent(editBtn);
				editBtn.addClickListener(e -> {
					EditInsuranceMainWindow window = context.getBean(EditInsuranceMainWindow.class);
					window.initEditData(insurance, contractresource.getContract());
					UI.getCurrent().addWindow(window);
				});
				return editBtnLayout;
			}
		});

		filterTable.setVisibleColumns("resourceRef","resource",  "preInsurance","status", "insuranceOver", "userName", "shipName",
				"traderTerms","sellTerms",  "counteryParty", "issueDate", "insuranceRef", "insuranceRatio", "insuranceFee", "amount",
				"payDate", "compensateRecord","action");

	
		return filterTable;
	}

	public void initEvent() {
		searchBtn.addClickListener(e -> {
			SearchInsuranceWindow window = context.getBean(SearchInsuranceWindow.class);
			window.initData(insuranceRespond);
			UI.getCurrent().addWindow(window);
		});
		
		refreshBtn.addClickListener(e->{
			refresh();
		});

		// addBtn.addClickListener(e->{
		// AddInsuranceMainWindow
		// window=context.getBean(AddInsuranceMainWindow.class);
		// UI.getCurrent().addWindow(window);
		// });
	}

	public void refresh() {
		insuranceRespondContainer.removeAllItems();
		insuranceRespond.setCompanyTeamId(mainMenu.getCompanyTeamId());
		insuranceRespondContainer.addAll(insurqnceRequest.queryInsurance(insuranceRespond));
	}
}