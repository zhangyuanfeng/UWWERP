package com.bpt.ui.view.physical.intention;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import org.activiti.engine.HistoryService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;
import org.tepi.filtertable.paged.PagedFilterTable;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.entity.User;
import com.bpt.service.ContractService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ContractresourceService;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.Contract.log.LogWindow;
import com.bpt.ui.view.physical.intention.detail.IntentionDetailAddView;
import com.bpt.ui.view.physical.intention.queryrespond.OfferRequest;
import com.bpt.ui.view.physical.intention.queryrespond.OfferRespond;
import com.bpt.ui.view.physical.intention.queryrespond.SearchOfferWindow;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.util.IndexedContainer;
import com.vaadin.event.ItemClickEvent;
import com.vaadin.event.ItemClickEvent.ItemClickListener;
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
import com.vaadin.ui.CustomTable;
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.CustomTable.ColumnGenerator;
import com.vaadin.ui.CustomTable.RowHeaderMode;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;
import com.vaadin.ui.UI;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = IntentionView.INTENTION_VIEW)
public class IntentionView extends CustomComponent implements BaseView {

	public final static String INTENTION_VIEW = "IntentionView";

	private BeanItemContainer<OfferRespond> container;
	private ContractService contractService;
	private Button addIntention;
	private MenuBar status;
	private ContractStatusService contractStatusService;
	private ContractresourceService contractresourceService;
	private HistoryService historyService;
	private OfferRequest requestOffer;
	private Button searchBtn;
	private ApplicationContext context;
	private OfferRespond offerRespond = new OfferRespond();
	private TableExport tableExport;
	/**
	 * 给过滤器传参
	 */
	private List<String> filterItems;
	
	private PagedFilterTable<IndexedContainer> pagedFilterTable;

	public IntentionView(@Autowired ApplicationContext context) {
		this.context = context;
		contractService = context.getBean(ContractService.class);
		contractStatusService = context.getBean(ContractStatusService.class);
		contractresourceService = context.getBean(ContractresourceService.class);
		historyService = context.getBean(HistoryService.class);
		requestOffer = context.getBean(OfferRequest.class);
		offerRespond.setCreateBy(getCurrentUser().getId());
		initUI();
		initEvent();

		// 设置当前登录人员，用于查询出当前登录人的Draf状态下的单据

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

		// 工具条布局
		CssLayout barlayout = new CssLayout();
		barlayout.setWidth("100%");
		mainLayout.addComponent(barlayout);

		// 选项
		CssLayout menuBar = buildMenuBar();
		barlayout.addComponent(menuBar);

		// 数据表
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

	private PagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		PagedFilterTable<IndexedContainer> filterTable = new PagedFilterTable<IndexedContainer>();
		filterTable.setWidth("100%");
		filterTable.setSizeFull();
		filterTable.setFilterBarVisible(true);
		filterTable.addStyleName("erp-table erp-table-striped");

		filterTable.addItemClickListener(new ItemClickListener() {

			@Override
			public void itemClick(ItemClickEvent event) {
				if(event.isDoubleClick()){
					OfferRespond contractRespond = (OfferRespond) event.getItemId();
					UI.getCurrent().getNavigator().navigateTo(IntentionDetail.INTENTION_DETAIL);
					IntentionDetail view = (IntentionDetail) UI.getCurrent().getNavigator().getCurrentView();
					view.initData(contractService.findByContractId(contractRespond.getContractRef()));

				}
			}
		});

		filterTable.setSelectable(true);
		filterTable.setImmediate(true);
		filterTable.setMultiSelect(true);

		filterTable.setRowHeaderMode(RowHeaderMode.INDEX);
		filterTable.setColumnReorderingAllowed(true);
		filterTable.setColumnCollapsingAllowed(true);

		List<OfferRespond> respondOfferList = requestOffer.queryOffer(offerRespond);
		filterTable.setFilterGenerator(offerFG(respondOfferList));
		container = new BeanItemContainer<OfferRespond>(OfferRespond.class);
		container.addAll(respondOfferList);
		filterTable.setContainerDataSource(container);

		filterTable.setColumnHeader("contractRef", StringConstants.OFFER_REFERENCE);
		filterTable.setColumnHeader("statusName", StringConstants.STATUS);
		filterTable.setColumnHeader("roleName", StringConstants.Contract_Role);
		filterTable.setColumnHeader("offerCounterparty", StringConstants.Offer_Counterparty);
		filterTable.setColumnHeader("contractResourceRef", StringConstants.RESOURCE_REF);
		filterTable.setColumnHeader("commodity",StringConstants.COMMODITY);
		filterTable.setColumnHeader("commodityNameCn", StringConstants.Commodity_CN);
		filterTable.setColumnHeader("quantity", StringConstants.QUANTITY);
		filterTable.setColumnHeader("price", StringConstants.PRICE);
		filterTable.setColumnHeader("offerDate", StringConstants.OFFER_DATE);
		filterTable.setColumnHeader("operationUser",StringConstants.OPERATION_USER);
		filterTable.setColumnHeader("action",StringConstants.ACTION);

		filterTable.addGeneratedColumn("offerDate", new ColumnGenerator() {

			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				OfferRespond contractRespond = (OfferRespond) itemId;
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				if (contractRespond.getOfferDate() == null)
					return new Label();
				else
					return new Label(sdf.format(contractRespond.getOfferDate()));
			}
		});

		filterTable.addGeneratedColumn("contractRef", new ColumnGenerator() {

			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				OfferRespond respondOffer = (OfferRespond) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				Button editButton = new Button(respondOffer.getContractRef());
				editButton.addStyleName("link erp-txt-blue");
				operationLayout.addComponent(editButton);
				editButton.addClickListener(e -> {
					UI.getCurrent().getNavigator().navigateTo(IntentionDetail.INTENTION_DETAIL);
					IntentionDetail view = (IntentionDetail) UI.getCurrent().getNavigator().getCurrentView();
					view.initData(contractService.findByContractId(respondOffer.getContractRef()));
				});
				return operationLayout;
			}
		});
		
		
		filterTable.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				OfferRespond respondOffer = (OfferRespond) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				if(respondOffer.getStatusName().equals("Offer Posted")){
					Button queryBtn = new Button("Query");
					queryBtn.addStyleName("link erp-txt-blue");
					operationLayout.addComponent(queryBtn);
					queryBtn.addClickListener(e -> {
						List<HistoricProcessInstance> contractHistoricProcessInstances = historyService
								.createHistoricProcessInstanceQuery()
								// 流程定义名称
								.processDefinitionKey("IntentionConfirm")
								// 数据类型
								.variableValueEquals("eventType", "Contract")
								// 数据主键
								.variableValueEquals("eventId", respondOffer.getContractId().toString()).list();
						
						for(HistoricProcessInstance historicProcessInstance : contractHistoricProcessInstances){
							Window window = context.getBean(LogWindow.class, historicProcessInstance);
							UI.getCurrent().addWindow(window);
						}
					
					});
				}
				return operationLayout;
			}
		});

		filterTable.setVisibleColumns("contractRef", "statusName", "roleName", "offerCounterparty",
				"contractResourceRef", "commodity","commodityNameCn", "quantity", "price", "operationUser", "offerDate","action");

		return filterTable;
	}

	public MessageBox buildDeleteOfferMessageBox(OfferRespond respondOffer) {
		// Offer删除提示框
		MessageBox box = new MessageBox();
		box.setBtnDeleteIcon();
		box.setInfo("Are you sure you want to delete？");
		box.setYesBtnEvent(e -> {
			box.close();
			// 删除
			deleteOffer(respondOffer);
		});
		box.setNoBtnEvent(e -> {
			box.close();
		});
		return box;
	}

	public void deleteOffer(OfferRespond respondOffer) {

		if (respondOffer.getContractId() != null) {
			Contract contract = contractService.findById(respondOffer.getContractId());
			List<Contractresource> contractresourceList = contractresourceService.findByContract(contract);
			if (contractresourceList.size() > 0) {
				for (Contractresource contractresource : contractresourceList) {
					contractresourceService.delete(contractresource);
				}
			}
			contractService.delete(contract);
		}
		refresh();

	}

	public void initEvent() {
		addIntention.addClickListener(e -> {
			UI.getCurrent().getNavigator().navigateTo(IntentionDetailAddView.INTENTION_ADD);
		});

		searchBtn.addClickListener(e -> {
			SearchOfferWindow window = context.getBean(SearchOfferWindow.class);
			window.initData(offerRespond);
			UI.getCurrent().addWindow(window);
		});
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	public void refresh() {
		container.removeAllItems();
		List<OfferRespond> respondOfferList = requestOffer.queryOffer(offerRespond);
		pagedFilterTable.setFilterGenerator(offerFG(respondOfferList));
		container.addAll(respondOfferList);
		pagedFilterTable.setPageLength(StringConstants.PAGE_LENGTH);
		pagedFilterTable.setContainerDataSource(container);
		tableSort();
	}

	private CssLayout buildMenuBar() {
		// 工具条布局
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");

		status = new MenuBar();
		status.addStyleName("erp-menubar");
		mainLayout.addComponent(status);
		List<ContractStatus> contractStatusList = contractStatusService.findStatusName("Offer");
		for (ContractStatus contractStatus : contractStatusList) {
			status.addItem(contractStatus.getStatusName(), new SearchCommand(contractStatus)).setCheckable(true);
		}

		// 按钮
		addIntention = new Button(StringConstants.New_Offer);
		addIntention.setIcon(FontAwesome.PLUS);
		addIntention.addStyleName("erp-btn erp-primary erp-pull-right");
		mainLayout.addComponent(addIntention);

		searchBtn = new Button(StringConstants.Set_Condition);
		searchBtn.setIcon(FontAwesome.SEARCH);
		searchBtn.addStyleName("erp-btn erp-primary erp-pull-right");
		mainLayout.addComponent(searchBtn);

		return mainLayout;
	}

	class SearchCommand implements Command {

		private ContractStatus contractStatus;

		public SearchCommand(ContractStatus contractStatus) {
			this.contractStatus = contractStatus;
		}

		@Override
		public void menuSelected(MenuItem selectedItem) {

			for (MenuItem item : status.getItems()) {
				item.setChecked(false);
			}
			if (contractStatus.getStatusName().equals(offerRespond.getStatusName())) {
				selectedItem.setChecked(false);
				container.removeAllItems();
				offerRespond.setStatusName(null);
			} else {
				selectedItem.setChecked(true);
				container.removeAllItems();
				offerRespond.setStatusName(contractStatus.getStatusName());
			}
			List<OfferRespond> respondOfferList = requestOffer.queryOffer(offerRespond);
			pagedFilterTable.setFilterGenerator(offerFG(respondOfferList));
			container.addAll(respondOfferList);
			pagedFilterTable.setPageLength(StringConstants.PAGE_LENGTH);
			pagedFilterTable.setContainerDataSource(container);
			tableSort();
		}

	}
	
	public void searchOfferDraft(ContractStatus contractStatus){
		for (MenuItem item : status.getItems()) {
			item.setChecked(false);
			if(item.getText().equals(contractStatus.getStatusName())){
				item.setChecked(true);
			}
		}
		offerRespond.clear();
		offerRespond.setStatusName("Offer Draft");
		offerRespond.setCreateBy(getCurrentUser().getId());
		container.removeAllItems();
		List<OfferRespond> respondOfferList = requestOffer.queryOffer(offerRespond);
		pagedFilterTable.setFilterGenerator(offerFG(respondOfferList));
		container.addAll(respondOfferList);
		pagedFilterTable.setPageLength(StringConstants.PAGE_LENGTH);
		pagedFilterTable.setContainerDataSource(container);
		tableSort();
	}
	
	/**
	 * 导出按钮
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
		tableExport.initData("Offer Report", pagedFilterTable);
		
		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "Offer_Report.xlsx"));
		xlsxDownloader.extend(export);
		
		pagedFilterTable.addValueChangeListener(e -> {
			ActionLayout.removeAllComponents();
			
			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");
			
			tableExport.clear();
			tableExport.initData("Offer Report", pagedFilterTable);
			
			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "Offer_Report.xlsx"));
			downloader.extend(exportBT);
		});
		
		return ActionLayout;
	}

	public void search(OfferRespond offerRespond) {
		container.removeAllItems();
		List<OfferRespond> respondOfferList = requestOffer.queryOffer(offerRespond);
		pagedFilterTable.setFilterGenerator(offerFG(respondOfferList));
		container.addAll(respondOfferList);
		pagedFilterTable.setPageLength(StringConstants.PAGE_LENGTH);
		pagedFilterTable.setContainerDataSource(container);
		tableSort();
	}

	@Override
	public String getPathName() {
		return "Offer Book";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return INTENTION_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PhysicalView.PHYSICAL_VIEW;
	}
	
	public void tableSort(){
		pagedFilterTable.setVisibleColumns("contractRef", "statusName", "roleName", "offerCounterparty",
				"contractResourceRef", "commodity","commodityNameCn", "quantity", "price", "operationUser", "offerDate","action");
	}
	//设置过滤器
	public IntentionFilterGenerator offerFG(List<OfferRespond> respondOfferList){
		//设置过滤器
		IntentionFilterGenerator ifg=new IntentionFilterGenerator();
		filterItems=new ArrayList<String>();
		for(OfferRespond offer:respondOfferList){
			if(offer.getContractRef()!=null&&!"".equals(offer.getContractRef())){
				filterItems.add(offer.getContractRef());
			}
		}
		ifg.setFilterItems(filterItems);
		return ifg;
	}
}
