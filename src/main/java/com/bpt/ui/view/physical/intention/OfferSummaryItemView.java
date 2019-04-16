package com.bpt.ui.view.physical.intention;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;

import org.activiti.engine.HistoryService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.User;
import com.bpt.service.ContractService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ContractresourceService;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.menu.MainMenu;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.log.LogWindow;
import com.bpt.ui.view.physical.intention.IntentionView.SearchCommand;
import com.bpt.ui.view.physical.intention.detail.IntentionDetailAddView;
import com.bpt.ui.view.physical.intention.queryrespond.OfferRequest;
import com.bpt.ui.view.physical.intention.queryrespond.OfferResponse;
import com.bpt.ui.view.physical.intention.queryrespond.OfferService;
import com.bpt.ui.view.physical.intention.queryrespond.SearchOfferWindow;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.ContractStatusEnum;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.event.ItemClickEvent;
import com.vaadin.v7.event.ItemClickEvent.ItemClickListener;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@Component
@Scope("prototype")
public class OfferSummaryItemView extends CustomComponent {

	private BeanItemContainer<OfferResponse> container;
	@Autowired
	private ContractService contractService;
	private Button addIntention;
	private MenuBar status;
	@Autowired
	private ContractStatusService contractStatusService;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private HistoryService historyService;
	@Autowired
	private OfferService offerService;
	private Button searchBtn;
	@Autowired
	private ApplicationContext context;
	private TableExport tableExport;
	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;

	private MainMenu mainMenu;

	private OfferRequest offerRequest = new OfferRequest();

	public OfferSummaryItemView(String caption, Item role, Date fromOfferDate, Date toOfferDate) {
		setCaption(caption);
		offerRequest.setCurrentUserId(getCurrentUser().getId());
		offerRequest.setRoleName(role.getName());
		offerRequest.setFromOfferDate(fromOfferDate);
		offerRequest.setToOfferDate(toOfferDate);
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	@PostConstruct
	public void initUI() {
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

		// 数据表
		pagedFilterTable = buildPagedFilterTable();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		mainLayout.addComponent(pagedFilterTable);
		mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(pagedFilterTable, 1.0f);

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
					OfferResponse contractRespond = (OfferResponse) event.getItemId();
					Contract contract = contractService.findByContractId(contractRespond.getContractRef());
					if (contract.getStatusId().getStatusName().startsWith("Offer")) {
						UI.getCurrent().getNavigator().navigateTo(IntentionDetail.INTENTION_DETAIL);
						IntentionDetail view = (IntentionDetail) UI.getCurrent().getNavigator().getCurrentView();
						view.initData(contract);
					} else {
						UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
						ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
						view.initData(contract);
					}
				}
			}
		});

		IntentionFilterGenerator intentionFilterGenerator = new IntentionFilterGenerator();
		intentionFilterGenerator.setSelectFilterColumns("contractRef","statusName", "contractResourceRef", "commodityNameCn",
				"commodity");
		filterTable.setFilterGenerator(intentionFilterGenerator);

		container = new BeanItemContainer<OfferResponse>(OfferResponse.class);
		filterTable.setContainerDataSource(container);

		filterTable.setColumnHeader("contractId", StringConstants.CONTRACT_ID);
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
		filterTable.setColumnHeader("createBy", StringConstants.Creat_By);
		filterTable.setColumnHeader("operationUser", StringConstants.OPERATION_USER);
		filterTable.setColumnHeader("action", StringConstants.ACTION);

		filterTable.addGeneratedColumn("contractRef", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				OfferResponse respondOffer = (OfferResponse) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				Button editButton = new Button(respondOffer.getContractRef());
				editButton.addStyleName("link erp-txt-blue");
				operationLayout.addComponent(editButton);
				editButton.addClickListener(e -> {
					Contract contract = contractService.findByContractId(respondOffer.getContractRef());
					if (contract.getStatusId().getStatusName().startsWith("Offer")) {
						UI.getCurrent().getNavigator().navigateTo(IntentionDetail.INTENTION_DETAIL);
						IntentionDetail view = (IntentionDetail) UI.getCurrent().getNavigator().getCurrentView();
						view.initData(contract);
					} else {
						UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
						ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
						view.initData(contract);
					}
				});
				return operationLayout;
			}
		});

		filterTable.setVisibleColumns("contractRef", "statusName", "roleName", "offerCounterparty",
				"regardCounterparty", "profitCenter", "contractResourceRef", "commodity", "commodityNameCn", "quantity",
				"price", "operationUser", "offerDate", "createDate", "createBy");

		return filterTable;
	}

	public void refresh() {
		container.removeAllItems();
		offerRequest.setCompanyTeamId(mainMenu.getCompanyTeamId());
		List<OfferResponse> offerResponses = offerService.queryOfferSummary(offerRequest);
		container.addAll(offerResponses);
	}

	private CssLayout buildMenuBar() {
		// 工具条布局
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");

		status = new MenuBar();
		status.addStyleName("erp-menubar");
		mainLayout.addComponent(status);
		List<ContractStatus> contractStatusList = new ArrayList<>();
		contractStatusList.add(ContractStatusEnum.getInstance().Offer_Posted.getStatus());
		contractStatusList.add(ContractStatusEnum.getInstance().Offer_Confirmed.getStatus());
		contractStatusList.add(ContractStatusEnum.getInstance().Offer_Rejected.getStatus());
		contractStatusList.add(ContractStatusEnum.getInstance().Contract_Draft.getStatus());
		contractStatusList.add(ContractStatusEnum.getInstance().Contract_Posted.getStatus());
		contractStatusList.add(ContractStatusEnum.getInstance().Contract_Confirmed.getStatus());
		contractStatusList.add(ContractStatusEnum.getInstance().Contract_Signed.getStatus());
		contractStatusList.add(ContractStatusEnum.getInstance().Contract_Delivered.getStatus());
		contractStatusList.add(ContractStatusEnum.getInstance().Contract_Closed.getStatus());
		contractStatusList.add(ContractStatusEnum.getInstance().Contract_Rejected.getStatus());
		contractStatusList.add(ContractStatusEnum.getInstance().Contract_Amend.getStatus());
		contractStatusList.add(ContractStatusEnum.getInstance().Contract_Amend_Posted.getStatus());
		contractStatusList.add(ContractStatusEnum.getInstance().Contract_Amend_Rejected.getStatus());
		contractStatusList.add(ContractStatusEnum.getInstance().Contract_Terminated.getStatus());
		contractStatusList.add(ContractStatusEnum.getInstance().Contract_Hedged.getStatus());
		
		for (ContractStatus contractStatus : contractStatusList) {
			String newName = contractStatus.getStatusName().replace("Contract", "Ctr");
			status.addItem(newName, new SearchCommand(contractStatus)).setCheckable(true);
		}

		Button refreshBtn = new Button(StringConstants.Refresh);
		refreshBtn.setIcon(FontAwesome.REFRESH);
		refreshBtn.addStyleName("erp-btn erp-primary erp-pull-right");
		refreshBtn.addClickListener(e -> {
			refresh();
		});
		mainLayout.addComponent(refreshBtn);
		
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
			if (contractStatus.getStatusName().equals(offerRequest.getStatusName())) {
				selectedItem.setChecked(false);
				offerRequest.setStatusName(null);
			} else {
				selectedItem.setChecked(true);
				offerRequest.setStatusName(contractStatus.getStatusName());
			}

			refresh();
		}

	}

}
