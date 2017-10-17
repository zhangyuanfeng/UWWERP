package com.bpt.ui.view.physical.intention;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.activiti.engine.HistoryService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.util.ObjectUtils;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.entity.User;
import com.bpt.service.ContractService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ContractresourceService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.ExtendedBaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.Contract.log.LogWindow;
import com.bpt.ui.view.physical.intention.detail.IntentionDetailAddView;
import com.bpt.ui.view.physical.intention.queryrespond.OfferRequest;
import com.bpt.ui.view.physical.intention.queryrespond.OfferRespond;
import com.bpt.ui.view.physical.intention.queryrespond.SearchOfferWindow;
import com.bpt.ui.view.report.export.TableExport;
import com.bpt.util.NotificationUtil;
import com.constant.ContractStatusEnum;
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
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.event.ItemClickEvent;
import com.vaadin.v7.event.ItemClickEvent.ItemClickListener;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = IntentionView.INTENTION_VIEW)
public class IntentionView extends ExtendedBaseView {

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
	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;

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

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"87b51093-8971-11e7-8868-005056be5fdf");
		filterTable.setWidth("100%");
		filterTable.setSizeFull();
		filterTable.setFilterBarVisible(true);
		filterTable.addItemClickListener(new ItemClickListener() {

			@Override
			public void itemClick(ItemClickEvent event) {
				if (event.isDoubleClick()) {
					OfferRespond contractRespond = (OfferRespond) event.getItemId();
					UI.getCurrent().getNavigator().navigateTo(IntentionDetail.INTENTION_DETAIL);
					IntentionDetail view = (IntentionDetail) UI.getCurrent().getNavigator().getCurrentView();
					view.initData(contractService.findByContractId(contractRespond.getContractRef()));

				}
			}
		});

		IntentionFilterGenerator intentionFilterGenerator = new IntentionFilterGenerator();
		intentionFilterGenerator.setSelectFilterColumns("contractRef", "contractResourceRef","commodityNameCn","commodity");
		filterTable.setFilterGenerator(intentionFilterGenerator);

		container = new BeanItemContainer<OfferRespond>(OfferRespond.class);
		filterTable.setContainerDataSource(container);

		filterTable.setColumnHeader("contractRef", StringConstants.OFFER_REFERENCE);
		filterTable.setColumnHeader("statusName", StringConstants.STATUS);
		filterTable.setColumnHeader("roleName", StringConstants.Contract_Role);
		filterTable.setColumnHeader("offerCounterparty", StringConstants.Offer_Counterparty);
		filterTable.setColumnHeader("regardCounterparty", StringConstants.REGARD_AS_COUNTERPARY);
		filterTable.setColumnHeader("profitCenter", StringConstants.ProfitCenter);
		filterTable.setColumnHeader("contractResourceRef", StringConstants.RESOURCE_REF);
		filterTable.setColumnHeader("commodity", StringConstants.COMMODITY);
		filterTable.setColumnHeader("commodityNameCn", StringConstants.Commodity_CN);
		filterTable.setColumnHeader("quantity", StringConstants.QUANTITY);
		filterTable.setColumnHeader("price", StringConstants.PRICE);
		filterTable.setColumnHeader("offerDate", StringConstants.OFFER_DATE);
		filterTable.setColumnHeader("createDate", StringConstants.Creat_Date);
		filterTable.setColumnHeader("operationUser", StringConstants.OPERATION_USER);
		filterTable.setColumnHeader("action", StringConstants.ACTION);


		filterTable.addGeneratedColumn("contractRef", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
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
			public Object generateCell(Table source, Object itemId, Object columnId) {
				OfferRespond respondOffer = (OfferRespond) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				if (respondOffer.getStatusName().equals("Offer Posted")) {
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

						for (HistoricProcessInstance historicProcessInstance : contractHistoricProcessInstances) {
							Window window = context.getBean(LogWindow.class, historicProcessInstance);
							UI.getCurrent().addWindow(window);
						}

					});
				}
				
				/* 复制Offer */
				ConfirmButton copyBtn = new ConfirmButton(StringConstants.COPY, StringConstants.CONFIRM_COPY);
				operationLayout.addComponent(copyBtn);
				copyBtn.addStyleName("link erp-txt-blue");
				copyBtn.addClickListener(e -> {
					copyOffer(respondOffer);
					NotificationUtil.success("Cloning success!");
					UI.getCurrent().getNavigator().navigateTo(IntentionView.INTENTION_VIEW);
					IntentionView view = (IntentionView) UI.getCurrent().getNavigator().getCurrentView();

					ContractStatus contractStatus = ContractStatusEnum.getInstance().Offer_Draft.getStatus();
					view.searchOfferDraft(contractStatus);
				});
				
				return operationLayout;
			}
		});

		filterTable.setVisibleColumns("contractRef", "statusName", "roleName", "offerCounterparty",
				"regardCounterparty", "profitCenter", "contractResourceRef", "commodity", "commodityNameCn", "quantity",
				"price", "operationUser", "offerDate", "createDate", "action");
		
		return filterTable;
	}
	
	private void copyOffer(OfferRespond respondOffer) {
		Contract contract = contractService.findById(respondOffer.getContractId());
		
		/* 创建新草稿意向 */
		Contract newContract = new Contract();
		
		// 复制contract
		BeanUtils.copyProperties(contract, newContract, "id");
		
		newContract.setContractId(contractService.findContractSequeue(contract.getRoleId()));
		newContract.setStatusId(ContractStatusEnum.getInstance().Offer_Draft.getStatus());
		newContract.setOfferDate(new Date());
		newContract.setOperationUserId(getCurrentUser());
		newContract.setCreateBy(getCurrentUser());
		newContract.setCreateTime(new Date());
		
		newContract = contractService.save(newContract);
		
		// 复制resource
		List<Contractresource> resourceList = contractresourceService.findByContract(contract);
		if (!ObjectUtils.isEmpty(resourceList)) {
			for (Contractresource resource : resourceList) {
				Contractresource contractResource = new Contractresource();
				
				BeanUtils.copyProperties(resource, contractResource, "id");
				
				contractResource.setContract(newContract);
				contractResource.setResourceRef(contractresourceService.findResourceRef(newContract, resource.getCommodity()));
				
				contractresourceService.save(contractResource);
			}
		}
	}

	
	private void copyOffer(OfferRespond respondOffer) {
	      Contract contract = contractService.findById(respondOffer.getContractId());
			
	      /* 创建新草稿意向 */
	      Contract newContract = new Contract();
			
	      // 复制contract
	      BeanUtils.copyProperties(contract, newContract, "id");
			
	      newContract.setContractId(contractService.findContractSequeue(contract.getRoleId()));
	      newContract.setStatusId(ContractStatusEnum.getInstance().Offer_Draft.getStatus());
	      newContract.setOfferDate(new Date());
	      newContract.setOperationUserId(getCurrentUser());
	      newContract.setCreateBy(getCurrentUser());
	      newContract.setCreateTime(new Date());
			
	      newContract = contractService.save(newContract);
			
	      // 复制resource
	      List<Contractresource> resourceList = contractresourceService.findByContract(contract);
	      if (!ObjectUtils.isEmpty(resourceList)) {
	         for (Contractresource resource : resourceList) {
	            Contractresource contractResource = new Contractresource();
					
	            BeanUtils.copyProperties(resource, contractResource, "id");
					
	            contractResource.setContract(newContract);
	            contractResource.setResourceRef(contractresourceService.findResourceRef(newContract, resource.getCommodity()));
					
	            contractresourceService.save(contractResource);
	         }
	      }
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
		if (isAccessible()) {
			refresh();
		} else {
			setCompositionRoot(new Label("You have no access to this view."));
		}
	}

	public void refresh() {
		container.removeAllItems();
		List<OfferRespond> respondOfferList = requestOffer.queryOffer(offerRespond);
		container.addAll(respondOfferList);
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
				offerRespond.setStatusName(null);
			} else {
				selectedItem.setChecked(true);
				offerRespond.setStatusName(contractStatus.getStatusName());
			}

			refresh();
		}

	}

	public void searchOfferDraft(ContractStatus contractStatus) {
		for (MenuItem item : status.getItems()) {
			item.setChecked(false);
			if (item.getText().equals(contractStatus.getStatusName())) {
				item.setChecked(true);
			}
		}
		offerRespond.clear();
		offerRespond.setStatusName("Offer Draft");
		offerRespond.setCreateBy(getCurrentUser().getId());
		refresh();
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
		container.addAll(respondOfferList);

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

	public void tableSort() {
		pagedFilterTable.setVisibleColumns("contractRef", "statusName", "roleName", "offerCounterparty",
				"contractResourceRef", "commodity", "commodityNameCn", "quantity", "price", "operationUser",
				"offerDate", "createDate", "action");

	}

}
