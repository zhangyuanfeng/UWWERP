package com.bpt.ui.view.physical.Contract.LC.search;

import java.text.DecimalFormat;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterTable;

import com.bpt.entity.ContractPayment;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Letterofcredit;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ItemService;
import com.bpt.service.LCService;
import com.bpt.service.PaymentSearchService;
import com.bpt.ui.view.physical.Contract.LC.AddLCWindow;
import com.bpt.ui.view.physical.Contract.LC.BrowseLCWindow;
import com.bpt.ui.view.physical.Contract.LC.IssueLCWindow;
import com.bpt.ui.view.physical.Contract.LC.LCView;
import com.bpt.ui.view.physical.Contract.LC.lcamend.LCAmendWindow;
import com.bpt.ui.view.physical.Contract.Payment.AddContractPaymentWindow;
import com.bpt.ui.view.physical.Contract.Payment.BrowsePaymentWindow;
import com.bpt.ui.view.physical.Contract.Payment.PaymentDecorator;
import com.bpt.ui.view.physical.Contract.Payment.PaymentView;
import com.bpt.util.ERPPanel;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.util.IndexedContainer;
import com.vaadin.server.FontAwesome;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.CustomTable;
import com.vaadin.ui.CustomTable.ColumnGenerator;
import com.vaadin.ui.CustomTable.RowHeaderMode;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class LCPanel extends CustomComponent {
	@Autowired
	private ApplicationContext context;
	@Autowired
	private LCService lcService;
	@Autowired
	private ItemService itemService;
	private BeanItemContainer<LCResponse> container;

	private LCRequest lcRequest = new LCRequest();
	private Button setLCRequest;
	private Button addLC;
	private LCView lcView;
	private MenuBar statusMenuBar;

	public LCPanel(Item lcRole,LCView lcView) {
		if(lcRole!=null){
			if(lcRole.getId()==272){
				lcRequest.setLcstatus("Import");
			}
			if(lcRole.getId()==273){
				lcRequest.setLcstatus("Export");
			}
		}
		lcRequest.setLcRole(lcRole);
		this.lcView = lcView;
	}

	public LCRequest getLcRequest() {
		return lcRequest;
	}

	public void updateData() {
		List<LCResponse> lcResponses=lcService.findLCBySql(lcRequest);
//		if(lcRequest.getStatus()!=null){
//			lcResponses = lcService.findByStatus(lcRequest.getStatus());
//		}else{
//			lcResponses = lcService.findByImported(lcRequest.getLcRole().getName());
//		}
		

		container.removeAllItems();
		container.addAll(lcResponses);
	}

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	private void initEvent() {
		setLCRequest.addClickListener(e -> {
			Window window = context.getBean(LCRequestWindow.class, this);
			UI.getCurrent().addWindow(window);
		});
		addLC.addClickListener(e -> {
			AddLCWindow addLCWindow = new AddLCWindow(context, lcView);
			addLCWindow.setWidth("1200");
            UI.getCurrent().addWindow(addLCWindow);
		});
	}

	private void initUI() {
		setSizeFull();
		
		VerticalLayout mainLayout = new VerticalLayout();
        mainLayout.addStyleName("erp-box-block");
        mainLayout.setSizeFull();
        mainLayout.setSpacing(true);
        setCompositionRoot(mainLayout);
 
        // 选项
        CssLayout menuBar = buildMenuBar();
        mainLayout.addComponent(menuBar);
        
        // 表格
        PagedFilterTable<IndexedContainer> table = buildPagedFilterTable();
        mainLayout.addComponent(table);
        mainLayout.setExpandRatio(table, 1.0f);
	}

	private PagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		PagedFilterTable<IndexedContainer> table = new PagedFilterTable<IndexedContainer>();

		table.setSizeFull();
		table.setFilterBarVisible(true);
		table.addStyleName("erp-table erp-table-striped");

		table.setSelectable(true);
		table.setImmediate(true);
		table.setMultiSelect(true);

		table.setRowHeaderMode(RowHeaderMode.INDEX);
		table.setColumnReorderingAllowed(true);
		table.setColumnCollapsingAllowed(true);
		table.setFilterDecorator(new PaymentDecorator());

//		table.addGeneratedColumn("status", new ColumnGenerator() {
//			@Override
//			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
//				Letterofcredit elementData = (Letterofcredit) itemId;
//				return new Label(elementData.getStatus() == null ? null : elementData.getStatus().getName());
//			}
//		});
//
//		table.addGeneratedColumn("lcAmount", new ColumnGenerator() {
//			@Override
//			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
//				Letterofcredit elementData = (Letterofcredit) itemId;
//				DecimalFormat format = new DecimalFormat("#.00");
//				String sMoney = format.format(elementData.getLcAmount());
//				return new Label(sMoney);
//
//			}
//		});
//
//		table.addGeneratedColumn("issuingBank", new ColumnGenerator() {
//			@Override
//			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
//				Letterofcredit elementData = (Letterofcredit) itemId;
//				if (elementData.getIssueBank() != null) {
//					return new Label(elementData.getIssueBank().getCompanyCode());
//				} else {
//					return new Label();
//				}
//
//			}
//		});
//
//		table.addGeneratedColumn("currency", new ColumnGenerator() {
//			@Override
//			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
//				Letterofcredit elementData = (Letterofcredit) itemId;
//				if (elementData.getLcCurrency() != null) {
//					return new Label(elementData.getLcCurrency().getName());
//				} else {
//					return new Label();
//				}
//
//			}
//		});
//
//		table.addGeneratedColumn("type", new ColumnGenerator() {
//			@Override
//			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
//				Letterofcredit elementData = (Letterofcredit) itemId;
//				if (elementData.getLcType() != null) {
//					return new Label(elementData.getLcType().getName());
//				} else {
//					return new Label();
//				}
//
//			}
//		});

		table.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				LCResponse lc = (LCResponse) itemId;
				Letterofcredit elementData = lcService.findById(lc.getLcId());
				
				HorizontalLayout horLayout = new HorizontalLayout();

				Button BrowseBtn = new Button("Browse");
				horLayout.addComponents(BrowseBtn);
				BrowseBtn.addStyleName("link erp-txt-blue");
				BrowseBtn.addClickListener(e -> {
					BrowseLCWindow browseLCWindow = new BrowseLCWindow(context);
					browseLCWindow.initBrowseData(elementData);
					browseLCWindow.setWidth("1200px");
					UI.getCurrent().addWindow(browseLCWindow);
				});
				if(elementData.getStatus()!=null){
					if (elementData.getStatus().getId() == ItemConstants.ITEM_LC_DRAFT) {
						Button EditBtn = new Button("Edit");
						horLayout.addComponents(EditBtn);
						EditBtn.addStyleName("link erp-txt-blue");
						EditBtn.addClickListener(e -> {
							AddLCWindow addLCWindow = new AddLCWindow(context, lcView);
							addLCWindow.initEditLCData(elementData, null);
							addLCWindow.setWidth("1200");
							UI.getCurrent().addWindow(addLCWindow);
						});
					}
					if (elementData.getStatus().getId() == ItemConstants.ITEM_Bank_Issued) {
						Button amendBtn = new Button("Amend");
						amendBtn.addStyleName("link erp-txt-blue");
						horLayout.addComponents(amendBtn);
						if (elementData.getStatus() != null) {
							if (elementData.getStatus().getName().startsWith("Issued"))
								amendBtn.setVisible(true);
							else
								amendBtn.setVisible(false);
						} else
							amendBtn.setVisible(false);
						amendBtn.addClickListener(e -> {
							LCAmendWindow window = context.getBean(LCAmendWindow.class);
							window.initEditLCData(elementData, null);
							UI.getCurrent().addWindow(window);
						});
					}
					if (elementData.getStatus().getId() == ItemConstants.ITEM_LC_Approved) {
						Button EditBtn = new Button("Request Issue");
						horLayout.addComponents(EditBtn);
						EditBtn.addStyleName("link");
						EditBtn.addClickListener(e -> {
							IssueLCWindow issueLCWindow = new IssueLCWindow(context, lcView);
							issueLCWindow.initBrowseData(elementData);
							issueLCWindow.setWidth("1200");
							UI.getCurrent().addWindow(issueLCWindow);
						});
					}
				}
				return horLayout;
			}
		});

		container = new BeanItemContainer<>(LCResponse.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("lxStatus", "Status");
		table.setColumnHeader("resourceRef", "ResourceRef");
		table.setColumnHeader("contractRef", "ContractRef");
		table.setColumnHeader("lcNo", "L/C No.");
		table.setColumnHeader("lcDate", "L/C Date");
		table.setColumnHeader("beneficiary", "Beneficiary");
		table.setColumnHeader("counterCompanyCode", "CounterCompanyCode");
		table.setColumnHeader("commodity", "Commodity");
		table.setColumnHeader("price", "L/C Price");
		table.setColumnHeader("qunatity", "L/C Qunatity");
		table.setColumnHeader("amount", "L/C Amount");
		table.setColumnHeader("issuingBank", "Issuing Bank");
		table.setColumnHeader("expiryDate", "Expiry Date");
		table.setColumnHeader("dueDate", "Due Date");
		table.setColumnHeader("documentsPresentationDate", "Documents presentation date");
		table.setColumnHeader("finaceOperater", "FinaceOperater");
		table.setColumnHeader("group", "Group");
		table.setColumnHeader("action", "Action");

		table.setVisibleColumns("lxStatus", "resourceRef", "contractRef", "lcNo", "lcDate","beneficiary","counterCompanyCode", "commodity","price","qunatity", "amount","issuingBank",
				"expiryDate", "dueDate", "documentsPresentationDate","finaceOperater", "group", "action");
		table.setSizeFull();
		return table;
	}

	private CssLayout buildMenuBar() {
		// 工具条布局
        CssLayout mainLayout = new CssLayout();
        mainLayout.setWidth("100%");
        statusMenuBar = new MenuBar();
        statusMenuBar.addStyleName("erp-menubar");
        mainLayout.addComponent(statusMenuBar);
        List<Item> lcStatusList = itemService.findByGroup(ItemConstants.GROUP_LC_STATUS);
        for (Item lcStatus : lcStatusList) {
        	statusMenuBar.addItem(lcStatus.getName(), new SearchCommand(lcStatus)).setCheckable(true);
        }
        addLC = new Button("New L/C");
        addLC.setIcon(FontAwesome.PLUS);
        addLC.addStyleName("erp-btn erp-primary erp-pull-right");
        mainLayout.addComponent(addLC);
 
        setLCRequest = new Button("Set Condition");
        setLCRequest.setIcon(FontAwesome.SEARCH);
        setLCRequest.addStyleName("erp-btn erp-primary erp-pull-right");
        mainLayout.addComponent(setLCRequest);
        return mainLayout;

	}

	// 根据状态搜索lc列表
	class SearchCommand implements Command {
		private Item lcStatus;

		public SearchCommand(Item lcStatus) {
			this.lcStatus = lcStatus;
		}
		
		@Override
		public void menuSelected(MenuItem selectedItem) {
			for (MenuItem it : statusMenuBar.getItems()) {
				it.setChecked(false);
			}
			selectedItem.setChecked(true);
			lcRequest.setStatus(lcStatus);
			updateData();
		}

	}
}
