package com.bpt.ui.view.physical.confirmPreInsurance;

import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Contractresource;
import com.bpt.entity.User;
import com.bpt.service.ContractresourceService;
import com.bpt.service.PreInsuranceSearchService;
import com.bpt.ui.component.CustFileDownloader;
import com.bpt.ui.component.ErpFilterGenerator;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.menu.MainMenu;
import com.bpt.ui.view.physical.Contract.Payment.PaymentDecorator;
import com.bpt.ui.view.physical.confirmPreInsurance.search.ConfirmPreInsuranceRequest;
import com.bpt.ui.view.physical.confirmPreInsurance.search.ConfirmPreInsuranceResponse;
import com.bpt.ui.view.physical.confirmPreInsurance.search.ConfirmPreInsuranceSearch;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class ConfirmPreInsuranceView extends CustomComponent {

	private BeanItemContainer<ConfirmPreInsuranceResponse> container;
	
	private Button searchBtn;
	
	private Button refreshBtn;
	
	@Autowired
	private ApplicationContext context;
	@Autowired
	private PreInsuranceSearchService preInsuranceSearchService;
	@Autowired
	private ContractresourceService contractResourceService;
	
	private ErpPagedFilterTable<IndexedContainer> table;
	
	private MainMenu mainMenu;
	
	private TableExport tableExport;
	
	private ConfirmPreInsuranceRequest confirmPreInsuranceRequest = new ConfirmPreInsuranceRequest();
	
	@PostConstruct
	private void init() {
		mainMenu = (MainMenu) UI.getCurrent().getData();
		confirmPreInsuranceRequest.setCurrentUserId(getCurrentUser().getId());
		initUI();
		initEvent();
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	public void initUI() {
		setSizeFull();
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setCompositionRoot(mainLayout);
		
		HorizontalLayout btnLayout = new HorizontalLayout();
		mainLayout.addComponent(btnLayout);
		btnLayout.setWidth("100%");
		
		refreshBtn = new Button(StringConstants.Refresh);
		refreshBtn.addStyleName("erp-btn erp-primary");
		btnLayout.addComponent(refreshBtn);

		// 表格
		table = buildPagedFilterTable();
		mainLayout.addComponent(table);
		mainLayout.addComponent(table.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(table, 1.0f);
		
		mainLayout.addComponent(buildActionLayout());
	}

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		table = context.getBean(ErpPagedFilterTable.class,"e72645b2-896d-11e7-8868-005056be5fdf");
		table.setWidth("100%");
		table.setSizeFull();
		table.setFilterBarVisible(true);
		
		table.setFilterDecorator(new PaymentDecorator());


		ErpFilterGenerator erpFilterGenerator = new ErpFilterGenerator();
		erpFilterGenerator.setSelectFilterColumns("resourceRef", "sellContractRef");
		table.setFilterGenerator(erpFilterGenerator);
		
		container = new BeanItemContainer<>(ConfirmPreInsuranceResponse.class);			
		table.setContainerDataSource(container);
		
		table.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ConfirmPreInsuranceResponse response = (ConfirmPreInsuranceResponse) itemId;
					HorizontalLayout operationLayout = new HorizontalLayout();
	
					if(response.getSumInsured110()!=null) {
					Button confirmButton = new Button(StringConstants.Buy_Insurance);
					confirmButton.addStyleName("link erp-txt-blue");
					
					if(response.getHasInsure().equalsIgnoreCase("N"))
						operationLayout.addComponents(confirmButton);
					
					Contractresource resource = contractResourceService.findByResourceRef(response.getResourceRef());
					
					confirmButton.addClickListener(e -> {
						BuyInsuranceWindow window = context.getBean(BuyInsuranceWindow.class);
						window.initData(response);
						
						window.addCloseListener(e2->{
							refresh();
						});
						
						UI.getCurrent().addWindow(window);
					});
				
				}
				return operationLayout;
			}
		});

		table.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		table.setColumnHeader("comodity", "DESCRIPTION OF GOODS");
		table.setColumnHeader("vesselName","VESSEL NAME");
		table.setColumnHeader("blDate", StringConstants.BL_Date);
		table.setColumnHeader("loadport", "VOYAGE FROM");
		table.setColumnHeader("disport", "VOYAGE TO");
		table.setColumnHeader("curr", "CURR");
		table.setColumnHeader("qpStart", "QP START");
		table.setColumnHeader("qpEnd", "QP END");
		table.setColumnHeader("sumInsured", "SUM INSURED");
		table.setColumnHeader("sumInsured110", "SUM INSURED 110%");
		table.setColumnHeader("rate", "RATE");
		table.setColumnHeader("premium", "PREMIUM");
		table.setColumnHeader("importIncoterm", "Import Incoterm");
		table.setColumnHeader("exportIncoterm", "Export Incoterm");
		table.setColumnHeader("interest", "INDICATE IF SELLERS INTEREST");
		table.setColumnHeader("action", StringConstants.ACTION);

		// 控制排序，与字段
		table.setVisibleColumns("resourceRef","counterParty", "comodity", "vesselName", "blDate", "loadport", "disport","curr","qpStart","qpEnd","sumInsured","sumInsured110","rate","premium","importIncoterm","exportIncoterm","interest", "action");

		return table;
	}

	public void initEvent() {
		refresh();
		
		refreshBtn.addClickListener(e->{
			refresh();
		});
	}

	public void refresh() {
		container.removeAllItems();
		confirmPreInsuranceRequest.setCompanyTeamId(mainMenu.getCompanyTeamId());
		container.addAll(preInsuranceSearchService.findConfirmPreInsuranceBySql(confirmPreInsuranceRequest));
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
		tableExport.initData("Insurance Report", table);

		CustFileDownloader xlsxDownloader = new CustFileDownloader(
				new StreamResource(tableExport, "Insurance_Report.xlsx"));
		xlsxDownloader.extend(export);

		container.addItemSetChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Insurance Report", table);

			CustFileDownloader downloader = new CustFileDownloader(
					new StreamResource(tableExport, "Contract_Report.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}

}
