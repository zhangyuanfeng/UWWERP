package com.bpt.ui.view.physical.Contract.returnbl;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.User;
import com.bpt.service.DisportDeclarationService;
import com.bpt.service.ReturnBLService;
import com.bpt.ui.component.ErpFilterGenerator;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.menu.MainMenu;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.Payment.PaymentDecorator;
import com.bpt.ui.view.physical.intention.IntentionDetail;
import com.bpt.ui.view.report.export.TableExport;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.event.ItemClickEvent;
import com.vaadin.v7.event.ItemClickEvent.ItemClickListener;
import com.vaadin.v7.shared.ui.label.ContentMode;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = ReturnBLView.RETURN_BL_VIEW)
public class ReturnBLView extends CustomComponent implements BaseView {

	public static final String RETURN_BL_VIEW = "returnBLView";

	@Autowired
	private ApplicationContext context;
	@Autowired
	private ReturnBLService returnBLService;
	@Autowired
	private DisportDeclarationService disportDeclarationService;

	private ReturnBLRequest request = new ReturnBLRequest();
	private BeanItemContainer<ReturnBLResponse> container;
	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;
	private MainMenu mainMenu;
	
	
	private TableExport tableExport;

	@PostConstruct
	private void init() {
		request.setCurrentUserId(getCurrentUser().getId());
		mainMenu = (MainMenu) UI.getCurrent().getData();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		// 工具条布局
		CssLayout barlayout = new CssLayout();
		barlayout.setWidth("100%");
		mainLayout.addComponent(barlayout);

		// 选项
		CssLayout menuBar = buildMenuBar();
		barlayout.addComponent(menuBar);

		// 表格数据布局
		pagedFilterTable = buildPagedFilterTable();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		mainLayout.addComponent(pagedFilterTable);
		mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(pagedFilterTable, 1.0f);
		
		mainLayout.addComponent(buildActionLayout());

		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	@Override
	public void enter(ViewChangeEvent event) {
		refresh();
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	private CssLayout buildMenuBar() {
		// 工具条布局
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");

		Button refreshBtn = new Button(StringConstants.Refresh);
		refreshBtn.setIcon(FontAwesome.REFRESH);
		refreshBtn.addStyleName("erp-btn erp-primary erp-pull-right");
		refreshBtn.addClickListener(e -> {
			refresh();
		});
		mainLayout.addComponent(refreshBtn);

		return mainLayout;
	}

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"18adb6c0-57ff-11e8-aa2c-005056be5fdf");
		filterTable.setWidth("100%");
		filterTable.setSizeFull();
		filterTable.setFilterBarVisible(true);

		filterTable.setFilterDecorator(new PaymentDecorator());

		ErpFilterGenerator contractFilterGenerator = new ErpFilterGenerator();
		contractFilterGenerator.setSelectFilterColumns("contractType", "counterparty","profitCenter", "oblStatus");
		filterTable.setFilterGenerator(contractFilterGenerator);

		container = new BeanItemContainer<>(ReturnBLResponse.class);
		filterTable.setContainerDataSource(container);

		filterTable.setColumnHeader("contractType", StringConstants.Contract_Type);
		filterTable.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
		filterTable.setColumnHeader("profitCenter", StringConstants.ProfitCenter);
		filterTable.setColumnHeader("operator", StringConstants.CONTRACT_OPERATOR);
		filterTable.setColumnHeader("oblStatus", StringConstants.OBL_STATUS);
		filterTable.setColumnHeader("commodityGrop", StringConstants.COMMODITY_DESC);
		filterTable.setColumnHeader("counterparty", StringConstants.COUNTERPARTY);
		filterTable.setColumnHeader("importCounterparty", StringConstants.IMPORT_COUNTERPARTY);
		filterTable.setColumnHeader("pendingDay", "Pending Days");
		filterTable.setColumnHeader("loiStatus", "LOI Status");
		filterTable.setColumnHeader("oblDueDay", "Return Due Date");
		filterTable.setColumnHeader("dueAfterNor", "Due Days After Nor");
		filterTable.setColumnHeader("norDate", StringConstants.NOR_DATE);
		filterTable.setColumnHeader("blDate", StringConstants.BL_Date);
		filterTable.setColumnHeader("vesselName", StringConstants.Vessel);
		filterTable.setColumnHeader("disport", StringConstants.DISPORT);
		filterTable.setColumnHeader("disportAgent", StringConstants.Disport_Agent);
		filterTable.setColumnHeader("loadingQuantity", StringConstants.Loading_Quantity);
		filterTable.setColumnHeader("disportDeclarationMemo", StringConstants.Comment);
		filterTable.setColumnHeader("action", StringConstants.ACTION);

		filterTable.addGeneratedColumn("oblDueDay", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ReturnBLResponse response = (ReturnBLResponse) itemId;
				StringBuffer buffer = new StringBuffer();
				SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
				Date dueDate = response.getOblDueDay();
				
				if (dueDate!=null&&dueDate.after(new Date())) {
					buffer.append("<font style=\"color:red;\">");
					buffer.append(format.format(dueDate));
					buffer.append("</font>");
				} else if(dueDate!=null){
					buffer.append(format.format(dueDate));
				}

				return new Label(buffer.toString(), ContentMode.HTML);
			}
		});
		
		filterTable.addGeneratedColumn("disportDeclarationMemo", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ReturnBLResponse response = (ReturnBLResponse) itemId;
				TextField textField = new TextField();
				if (response.getDisportDeclarationMemo() != null) {
					textField.setValue(response.getDisportDeclarationMemo());
				}
				textField.addValueChangeListener((e) -> {
					DisportDeclaration disportDeclaration = disportDeclarationService
							.findById(response.getDisportDeclarationId());
					disportDeclaration.setMemo(textField.getValue());
					disportDeclarationService.save(disportDeclaration);
					//NotificationUtil.success("Update DisportDeclaration Comment success!");
					response.setDisportDeclarationMemo(disportDeclaration.getMemo());
					//filterTable.refreshRowCache();
				});
				return textField;
			}
		});

		filterTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ReturnBLResponse response = (ReturnBLResponse) itemId;
				Button btn = new Button(StringConstants.ACTION);
				btn.addStyleName("link erp-txt-blue");
				btn.addClickListener((e) -> {
					ReturnBLWindow window = context.getBean(ReturnBLWindow.class);
					window.initData(response.getDisportDeclarationId());
					UI.getCurrent().addWindow(window);
					
					window.addCloseListener(e2->{
						refresh();
					});
				});
				return btn;
			}
		});

		filterTable.setVisibleColumns("contractType","resourceRef", "profitCenter","operator","commodityGrop", "oblStatus","loiStatus", "counterparty", "importCounterparty", "norDate","dueAfterNor","oblDueDay","pendingDay", 
				"disport", "disportAgent","blDate","vesselName", "loadingQuantity", "disportDeclarationMemo", "action");
		return filterTable;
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
		tableExport.initData("OBL Return Report", pagedFilterTable);

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "OBL Return Report.xlsx"));
		xlsxDownloader.extend(export);

		container.addItemSetChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("OBL Return Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "OBL Return Report.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}
	
	public void refresh() {
		container.removeAllItems();
		request.setCompanyTeamId(mainMenu.getCompanyTeamId());
		List<ReturnBLResponse> returnBLResponses = returnBLService.findReturnBLRequest(request);
		container.addAll(returnBLResponses);
	}

	@Override
	public String getPathName() {
		return StringConstants.OBL_RETURN;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return RETURN_BL_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PhysicalView.PHYSICAL_VIEW;
	}
}
