package com.bpt.ui.view.physical.intention;

import java.text.SimpleDateFormat;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterTable;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.service.ContractService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ContractresourceService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.intention.detail.IntentionDetailAddView;
import com.bpt.ui.view.physical.intention.queryrespond.OfferRequest;
import com.bpt.ui.view.physical.intention.queryrespond.OfferRespond;
import com.bpt.ui.view.physical.intention.queryrespond.SearchOfferWindow;
import com.bpt.ui.view.report.OperationFilterDecorator;
import com.bpt.ui.view.report.OperationFilterGenerator;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.util.IndexedContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.CustomTable;
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.VerticalLayout;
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
	private OfferRequest requestOffer;
	private Button searchBtn;
	private ApplicationContext context;
	private OfferRespond offerRespond;
	
	public IntentionView(@Autowired ApplicationContext context) {
		this.context = context;
		contractService = context.getBean(ContractService.class);
		contractStatusService = context.getBean(ContractStatusService.class);
		contractresourceService=context.getBean(ContractresourceService.class);
		requestOffer = context.getBean(OfferRequest.class);
		offerRespond=new OfferRespond();
		initUI();
		initEvent();

	}

	public void initUI() {
		setSizeFull();
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
//		setCompositionRoot(mainLayout);

		// 工具条布局
		CssLayout barlayout = new CssLayout();
		barlayout.setWidth("100%");
		mainLayout.addComponent(barlayout);

		// 选项
		CssLayout menuBar = buildMenuBar();
		barlayout.addComponent(menuBar);

		// 搜索条件
//		searchBtn = new Button("Search By Condition");
//		searchBtn.addStyleName("erp-btn erp-primary");
//		mainLayout.addComponent(searchBtn);

		// 表格数据布局
		VerticalLayout contentLayout = new VerticalLayout();
		contentLayout.setSpacing(true);
		contentLayout.setSizeFull();
		mainLayout.addComponent(contentLayout);
		mainLayout.setExpandRatio(contentLayout, 1f);

		// 数据表
		VerticalLayout table = buildTable();
		table.setSizeFull();
		contentLayout.addComponent(table);
		contentLayout.setExpandRatio(table, 1.0f);

		// 添加
//		addIntention = new Button("New Offer");
//		addIntention.setIcon(FontAwesome.PLUS);
//		addIntention.addStyleName("erp-btn erp-primary erp-pull-right");
//		barlayout.addComponent(addIntention);

		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	private VerticalLayout buildTable() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
        
		PagedFilterTable<IndexedContainer> pagedFilterTable = buildPagedFilterTable();
		mainLayout.addComponent(pagedFilterTable);
		//mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
		return mainLayout;
	}

	private PagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		PagedFilterTable<IndexedContainer> filterTable = new PagedFilterTable<IndexedContainer>();
		filterTable.addStyleName("erp-table erp-table-striped");
		filterTable.setPageLength(10);
		filterTable.setWidth("100%");

		filterTable.setFilterDecorator(new OperationFilterDecorator());
		filterTable.setFilterGenerator(new OperationFilterGenerator());

		// 控制过滤框是否显示
		filterTable.setFilterBarVisible(true);

		filterTable.setRowHeaderMode(RowHeaderMode.INDEX);

		filterTable.setColumnCollapsingAllowed(true);

		filterTable.setColumnReorderingAllowed(true);
		List<OfferRespond> respondOfferList = requestOffer.queryOffer(null);
		container = new BeanItemContainer<OfferRespond>(OfferRespond.class);
		container.addAll(respondOfferList);
		filterTable.setContainerDataSource(container);

		filterTable.setColumnHeader("contractRef", "Ref #");
		filterTable.setColumnHeader("statusName", "Status");
		filterTable.setColumnHeader("roleName", "Contract Role");
		filterTable.setColumnHeader("offerCounterparty", "Offer Counterparty");
		filterTable.setColumnHeader("contractResourceRef", "Contract Resource Ref");
		filterTable.setColumnHeader("commodity", "Commodity");
		filterTable.setColumnHeader("quantity", "Quantity");
		filterTable.setColumnHeader("price", "Price");
		filterTable.setColumnHeader("offerDate", "OfferDate");
		filterTable.setColumnHeader("operationUser", "OperatorUser");
		filterTable.setColumnHeader("action", "Action");

		filterTable.addGeneratedColumn("offerDate", new ColumnGenerator() {
			
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				OfferRespond contractRespond =(OfferRespond) itemId;
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				if(contractRespond.getOfferDate()==null)
					return   new Label();
				else						
				   return   new Label(sdf.format(contractRespond.getOfferDate()));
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
				Button removeButton = new Button("Remove");
				removeButton.addStyleName("link erp-txt-blue");
				operationLayout.addComponent(removeButton);
				removeButton.addClickListener(e -> {
					if(respondOffer.getContractId()!=null){
						Contract contract=contractService.findById(respondOffer.getContractId());
						List<Contractresource> contractresourceList=contractresourceService.findByContract(contract);
						if(contractresourceList.size()>0){
							for(Contractresource contractresource:contractresourceList){
								contractresourceService.delete(contractresource);
							}
						}							
						contractService.delete(contract);
					}	
					refresh();
				});
				return operationLayout;
			}
		});
		
		filterTable.setVisibleColumns("contractRef", "statusName","roleName", "offerCounterparty", "contractResourceRef",
				"commodity", "quantity", "price", "operationUser", "offerDate","action");

		return filterTable;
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
		container.addAll(requestOffer.queryOffer(null));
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
        addIntention = new Button("New Offer");
        addIntention.setIcon(FontAwesome.PLUS);
        addIntention.addStyleName("erp-btn erp-primary erp-pull-right");
        mainLayout.addComponent(addIntention);
 
        searchBtn = new Button("Set Condition");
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
			if(contractStatus.getStatusName().equals(offerRespond.getStatusName())){
				selectedItem.setChecked(false);
				container.removeAllItems();
				offerRespond.setStatusName(null);
			}else{
				selectedItem.setChecked(true);
				container.removeAllItems();
				offerRespond.setStatusName(contractStatus.getStatusName());
			}
			container.addAll(requestOffer.queryOffer(offerRespond));
		}

	}

	public void search(OfferRespond offerRespond) {
		container.removeAllItems();
		container.addAll(requestOffer.queryOffer(offerRespond));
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
}
